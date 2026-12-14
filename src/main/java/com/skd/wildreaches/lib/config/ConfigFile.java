// Adapted from Cuneiform by Azmalent (GPL-3.0), https://github.com/Azmalent/cuneiform
package com.skd.wildreaches.lib.config;

import com.electronwill.nightconfig.core.file.CommentedFileConfig;
import com.electronwill.nightconfig.core.io.WritingMode;
import com.mojang.logging.LogUtils;
import com.skd.wildreaches.lib.common.data.conditions.ConfigFlagManager;
import com.skd.wildreaches.lib.config.options.AbstractConfigOption;
import com.skd.wildreaches.lib.config.options.BooleanOption;
import com.skd.wildreaches.lib.config.options.IParseableOption;
import com.skd.wildreaches.lib.util.StringUtil;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.fml.loading.FMLPaths;
import org.slf4j.Logger;

import java.lang.reflect.Field;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

@SuppressWarnings("unused")
public abstract class ConfigFile {
    private static final Logger LOGGER = LogUtils.getLogger();

    private final List<IParseableOption> parseableCache = new ArrayList<>();

    protected final String modid;
    protected final ModConfig.Type configType;
    protected ModConfigSpec spec;

    protected ConfigFile(String modid, ModConfig.Type configType) {
        this.modid = modid;
        this.configType = configType;
    }

    protected String getConfigFilename() {
        return "%s-%s.toml".formatted(modid, configType.toString().toLowerCase());
    }

    protected final void initOptions(Class<?> clazz, ModConfigSpec.Builder builder) {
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

    protected final void initCategory(Class<?> clazz, ModConfigSpec.Builder builder) {
        Name name = clazz.getAnnotation(Name.class);
        String categoryName = (name != null) ? name.value() : StringUtil.splitCamelCase(clazz.getSimpleName());

        Comment comment = clazz.getAnnotation(Comment.class);
        if (comment != null) {
            builder.comment(comment.value());
        }

        builder.push(categoryName);

        initOptions(clazz, builder);
        for (Class<?> innerClass : clazz.getDeclaredClasses()) {
            initCategory(innerClass, builder);
        }

        builder.pop();
    }

    public final void buildSpec() {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

        Class<?> clazz = this.getClass();
        initOptions(clazz, builder);
        for (Class<?> innerClass : clazz.getDeclaredClasses()) {
            initCategory(innerClass, builder);
        }

        spec = builder.build();
    }

    public final void register(ModContainer container, IEventBus modBus) {
        container.registerConfig(configType, spec, getConfigFilename());

        modBus.addListener((ModConfigEvent.Loading event) -> {
            if (event.getConfig().getSpec() == this.spec) {
                this.onLoad();
            }
        });

        modBus.addListener((ModConfigEvent.Reloading event) -> {
            if (event.getConfig().getSpec() == this.spec) {
                this.onFileChange();
            }
        });
    }

    protected void onLoad() {
        LOGGER.info("Loading config file {}", getConfigFilename());
    }

    protected void onFileChange() {
        LOGGER.info("Reloading config file {}", getConfigFilename());
        parseableCache.forEach(IParseableOption::invalidate);
    }

    public void sync() {
        if (configType == ModConfig.Type.SERVER) {
            LOGGER.warn("sync() called on a server config");
            return;
        }

        String filename = getConfigFilename();
        Path configPath = FMLPaths.CONFIGDIR.get().resolve(filename);

        CommentedFileConfig configData = CommentedFileConfig.builder(configPath)
            .sync()
            .autosave()
            .preserveInsertionOrder()
            .writingMode(WritingMode.REPLACE)
            .build();

        configData.load();
        configData.save();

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
}
