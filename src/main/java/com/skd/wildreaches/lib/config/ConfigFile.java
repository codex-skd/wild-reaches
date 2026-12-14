// Adapted from Cuneiform by Azmalent (GPL-3.0), https://github.com/Azmalent/cuneiform
package com.skd.wildreaches.lib.config;

import com.google.common.collect.Maps;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.mojang.logging.LogUtils;
import com.skd.wildreaches.lib.common.data.conditions.ConfigFlagManager;
import com.skd.wildreaches.lib.config.options.AbstractConfigOption;
import com.skd.wildreaches.lib.config.options.BooleanOption;
import com.skd.wildreaches.lib.config.options.IParseableOption;
import com.skd.wildreaches.lib.util.StringUtil;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@SuppressWarnings("unused")
public abstract class ConfigFile {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private final List<IParseableOption> parseableCache = new ArrayList<>();

    protected final String modid;
    protected final ConfigType configType;
    protected ConfigSpec spec;

    protected ConfigFile(String modid, ConfigType configType) {
        this.modid = modid;
        this.configType = configType;
    }

    protected String getConfigFilename() {
        return "%s-%s.json".formatted(modid, configType.name().toLowerCase());
    }

    protected final void initOptions(Class<?> clazz, ConfigSpec.Builder builder) {
        Object instance = getInstanceOrNull(clazz);

        for (Field field : clazz.getFields()) {
            try {
                if (AbstractConfigOption.class.isAssignableFrom(field.getType())) {
                    AbstractConfigOption<?, ?> option = (AbstractConfigOption<?, ?>) field.get(instance);
                    option.init(builder, field);

                    if (option instanceof BooleanOption booleanOption && booleanOption.hasFlag()) {
                        ConfigFlagManager.putFlag(modid, booleanOption.getConfigFlag(), booleanOption);
                    }

                    if (option instanceof IParseableOption parseable) {
                        parseableCache.add(parseable);
                    }
                }
            } catch (IllegalAccessException | IllegalArgumentException e) {
                LOGGER.error("Failed to initialise config option {}", field.getName(), e);
            }
        }
    }

    protected final void initCategory(Class<?> clazz, ConfigSpec.Builder builder) {
        Name name = clazz.getAnnotation(Name.class);
        String categoryName = (name != null) ? name.value() : StringUtil.splitCamelCase(clazz.getSimpleName());

        builder.push(categoryName);

        initOptions(clazz, builder);
        for (Class<?> innerClass : clazz.getDeclaredClasses()) {
            initCategory(innerClass, builder);
        }

        builder.pop();
    }

    public final void buildSpec() {
        ConfigSpec.Builder builder = new ConfigSpec.Builder();

        Class<?> clazz = this.getClass();
        initOptions(clazz, builder);
        for (Class<?> innerClass : clazz.getDeclaredClasses()) {
            initCategory(innerClass, builder);
        }

        spec = builder.build();
    }

    public final void register() {
        load();
    }

    private Path getConfigPath() {
        return FabricLoader.getInstance().getConfigDir().resolve(getConfigFilename());
    }

    private void load() {
        Path path = getConfigPath();

        try {
            if (!Files.exists(path)) {
                Files.createDirectories(path.getParent());
                save();
                onLoad();
                return;
            }

            try (Reader reader = Files.newBufferedReader(path)) {
                Map<String, Object> data = GSON.fromJson(reader, new TypeToken<Map<String, Object>>() {
                }.getType());
                if (data != null) {
                    for (Map.Entry<String, Object> entry : data.entrySet()) {
                        ConfigSpec.ConfigValue<?> value = spec.getValues().get(entry.getKey());
                        if (value != null) {
                            value.setRaw(entry.getValue());
                        }
                    }
                }
            }

            save();
            onLoad();
        } catch (IOException e) {
            LOGGER.error("Failed to load config file {}", getConfigFilename(), e);
        }
    }

    private void save() throws IOException {
        Map<String, Object> data = Maps.newLinkedHashMap();
        spec.getValues().forEach((key, value) -> data.put(key, value.get()));

        Path path = getConfigPath();
        Files.createDirectories(path.getParent());
        try (Writer writer = Files.newBufferedWriter(path)) {
            GSON.toJson(data, writer);
        }
    }

    protected void onLoad() {
        LOGGER.info("Loading config file {}", getConfigFilename());
    }

    protected void onFileChange() {
        LOGGER.info("Reloading config file {}", getConfigFilename());
        parseableCache.forEach(IParseableOption::invalidate);
    }

    public void sync() {
        if (configType == ConfigType.SERVER) {
            LOGGER.warn("sync() called on a server config");
            return;
        }

        try {
            save();
        } catch (IOException e) {
            LOGGER.error("Failed to save config file {}", getConfigFilename(), e);
        }
    }

    private static Object getInstanceOrNull(Class<?> clazz) {
        try {
            var constructor = clazz.getDeclaredConstructor();
            constructor.setAccessible(true);
            return constructor.newInstance();
        } catch (ReflectiveOperationException e) {
            return null;
        }
    }

    public enum ConfigType {
        COMMON, CLIENT, SERVER
    }
}
