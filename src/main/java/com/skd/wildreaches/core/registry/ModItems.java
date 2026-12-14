// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.core.registry;

import com.skd.wildreaches.WRConfig;
import com.skd.wildreaches.WildReaches;
import com.skd.wildreaches.common.entity.butterfly.Butterfly;
import com.skd.wildreaches.common.item.BottledEntityItem;
import com.skd.wildreaches.common.item.BowlFoodItem;
import com.skd.wildreaches.common.item.JamItem;
import com.skd.wildreaches.common.item.NotchCarrotItem;
import com.skd.wildreaches.common.item.TaffyItem;
import com.skd.wildreaches.common.item.WreathItem;
import com.skd.wildreaches.common.woodtype.WRWoodType;
import com.skd.wildreaches.core.registry.ModEntities;
import com.skd.wildreaches.lib.common.data.FuelHandler;
import com.skd.wildreaches.lib.registry.ItemEntry;
import com.skd.wildreaches.lib.util.DataUtil;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.level.block.entity.BannerPattern;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.List;

public class ModItems {
    public static class Foods {
        public static final FoodProperties TAFFY = new FoodProperties.Builder().nutrition(3).saturationModifier(0.3f).alwaysEdible().build();

        public static final FoodProperties NOTCH_CARROT = new FoodProperties.Builder().nutrition(6).saturationModifier(1.2f)
                .alwaysEdible()
                .build();

        public static final FoodProperties FIDDLEHEAD = new FoodProperties.Builder().nutrition(3).saturationModifier(0.3f).build();
        public static final FoodProperties KELP_SOUP = new FoodProperties.Builder().nutrition(6).saturationModifier(0.6f).build();
        public static final FoodProperties BERRY_SORBET = new FoodProperties.Builder().nutrition(5).saturationModifier(0.5f).build();

        public static final FoodProperties SOUR_BERRIES = new FoodProperties.Builder().nutrition(2).saturationModifier(0.1f).build();
        public static final FoodProperties SOUR_BERRY_PIE = new FoodProperties.Builder().nutrition(6).saturationModifier(0.3f).build();
        public static final FoodProperties SOUR_BERRY_JAM = new FoodProperties.Builder().nutrition(4).saturationModifier(0.2f).build();

        public static final FoodProperties HAZELNUT = new FoodProperties.Builder().nutrition(2).saturationModifier(0.1f).build();
        public static final FoodProperties CANDIED_HAZELNUT = new FoodProperties.Builder().nutrition(4).saturationModifier(0.4f).build();
        public static final FoodProperties HAZELNUT_COOKIE = new FoodProperties.Builder().nutrition(2).saturationModifier(0.3f).build();

        public static final Consumable NOTCH_CARROT_CONSUMABLE = Consumables.defaultFood()
                .onConsume(new ApplyStatusEffectsConsumeEffect(List.of(
                        new MobEffectInstance(MobEffects.ABSORPTION, 120 * 20, 3),
                        new MobEffectInstance(MobEffects.REGENERATION, 20 * 20, 1),
                        new MobEffectInstance(MobEffects.NIGHT_VISION, 600 * 20),
                        new MobEffectInstance(MobEffects.SPEED, 300 * 20, 1))))
                .build();

        public static final Consumable FAST_CONSUMABLE = Consumables.defaultFood().consumeSeconds(0.8F).build();

        public static final Consumable JAM_CONSUMABLE = Consumables.defaultDrink().sound(SoundEvents.HONEY_DRINK).build();
    }

    public static final DeferredRegister<Item> ITEMS = WildReaches.REGISTRY_HELPER.getOrCreateRegistry(ForgeRegistries.ITEMS);

    public static final ItemEntry<TaffyItem> TAFFY = WildReaches.REGISTRY_HELPER.createItem("taffy", TaffyItem::new, new Item.Properties().food(Foods.TAFFY).stacksTo(16).rarity(net.minecraft.world.item.Rarity.UNCOMMON));
    public static final ItemEntry<NotchCarrotItem> NOTCH_CARROT = WildReaches.REGISTRY_HELPER.createItem("notch_carrot", NotchCarrotItem::new, new Item.Properties().food(Foods.NOTCH_CARROT, Foods.NOTCH_CARROT_CONSUMABLE).rarity(net.minecraft.world.item.Rarity.EPIC));
    public static final ItemEntry<Item> FIDDLEHEAD = WildReaches.REGISTRY_HELPER.createItem("fiddlehead", new Item.Properties().food(Foods.FIDDLEHEAD, Foods.FAST_CONSUMABLE));
    public static final ItemEntry<BowlFoodItem> KELP_SOUP = WildReaches.REGISTRY_HELPER.createItem("kelp_soup", BowlFoodItem::new, new Item.Properties().food(Foods.KELP_SOUP).stacksTo(1));
    public static final ItemEntry<BowlFoodItem> BERRY_SORBET = WildReaches.REGISTRY_HELPER.createItem("berry_sorbet", BowlFoodItem::new, new Item.Properties().food(Foods.BERRY_SORBET).stacksTo(1));

    public static final ItemEntry<Item> SOUR_BERRIES = WildReaches.REGISTRY_HELPER.createItem("sour_berries", new Item.Properties().food(Foods.SOUR_BERRIES));
    public static final ItemEntry<Item> SOUR_BERRY_PIE = WildReaches.REGISTRY_HELPER.createItem("sour_berry_pie", new Item.Properties().food(Foods.SOUR_BERRY_PIE));
    public static final ItemEntry<JamItem> SOUR_BERRY_JAM = WildReaches.REGISTRY_HELPER.createItem("sour_berry_jam", JamItem::new, new Item.Properties().food(Foods.SOUR_BERRY_JAM, Foods.JAM_CONSUMABLE).stacksTo(16));

    public static final ItemEntry<Item> HAZELNUT = WildReaches.REGISTRY_HELPER.createItem("hazelnut", new Item.Properties().food(Foods.HAZELNUT, Foods.FAST_CONSUMABLE));
    public static final ItemEntry<Item> CANDIED_HAZELNUT = WildReaches.REGISTRY_HELPER.createItem("candied_hazelnut", new Item.Properties().food(Foods.CANDIED_HAZELNUT, Foods.FAST_CONSUMABLE));
    public static final ItemEntry<Item> HAZELNUT_COOKIE = WildReaches.REGISTRY_HELPER.createItem("hazelnut_cookie", new Item.Properties().food(Foods.HAZELNUT_COOKIE));

    public static final ItemEntry<Item> CACTUS_NEEDLE = WildReaches.REGISTRY_HELPER.createItem("cactus_needle");

    public static final ItemEntry<WreathItem> WREATH = WildReaches.REGISTRY_HELPER.createItem("wreath", WreathItem::new, new Item.Properties());

    public static final ItemEntry<BottledEntityItem<Butterfly>> BOTTLED_BUTTERFLY =
            WildReaches.REGISTRY_HELPER.createItem("bottled_butterfly", props -> new BottledEntityItem<>(() -> ModEntities.BUTTERFLY.get(), Butterfly::addBottleTooltip, props), new Item.Properties());

    public static final ItemEntry<Item> FLEUR_DE_LIS_BANNER_PATTERN = createBannerPattern("fleur_de_lis");
    public static final ItemEntry<Item> FERN_BANNER_PATTERN = createBannerPattern("fern");
    public static final ItemEntry<Item> BUTTERFLY_BANNER_PATTERN = createBannerPattern("butterfly");

    private static ItemEntry<Item> createBannerPattern(String name) {
        TagKey<BannerPattern> patternTag = TagKey.create(Registries.BANNER_PATTERN,
                Identifier.fromNamespaceAndPath(WildReaches.MOD_ID, "pattern_item/" + name));
        return WildReaches.REGISTRY_HELPER.createItem(name + "_banner_pattern",
                new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)
                        .delayedComponent(DataComponents.PROVIDES_BANNER_PATTERNS, provider -> provider.getOrThrow(patternTag)));
    }

    public static void initFuelValues() {
        for (WRWoodType woodType : ModWoodTypes.VALUES) {
            FuelHandler.registerFuel(1.5f, woodType.LOG, woodType.STRIPPED_LOG, woodType.WOOD, woodType.STRIPPED_WOOD);
            FuelHandler.registerFuel(1.5f, woodType.PLANKS);
            FuelHandler.registerFuel(1.5f, woodType.STAIRS);
            FuelHandler.registerFuel(0.75f, woodType.SLAB);
            FuelHandler.registerFuel(1.5f, woodType.FENCE, woodType.FENCE_GATE);
            FuelHandler.registerFuel(1, woodType.SIGN, woodType.DOOR);
            FuelHandler.registerFuel(1.5f, woodType.TRAPDOOR);
        }

        FuelHandler.registerFuel(8, ModBlocks.PEAT);
    }

    public static void initCompostables() {
        if (WRConfig.Misc.additionalCompostables.get()) {
            DataUtil.registerCompostable(Items.DEAD_BUSH, 0.3f);
            DataUtil.registerCompostable(Items.BAMBOO, 0.65f);
            DataUtil.registerCompostable(Items.CHORUS_FRUIT, 1.0f);
            DataUtil.registerCompostable(Items.POPPED_CHORUS_FRUIT, 1.0f);
            DataUtil.registerCompostable(Items.CHORUS_FLOWER, 1.0f);
        }

        for (var flower : ModBlocks.FLOWERS) {
            DataUtil.registerCompostable(flower, 0.65f);
        }

        for (var lotus : ModBlocks.LOTUSES) {
            DataUtil.registerCompostable(lotus, 0.65f);
        }

        for (var sweetPea : ModBlocks.SWEET_PEAS) {
            DataUtil.registerCompostable(sweetPea, 0.65f);
        }

        for (var woodType : ModWoodTypes.VALUES) {
            DataUtil.registerCompostable(woodType.SAPLING, 0.3f);
            DataUtil.registerCompostable(woodType.LEAVES, 0.3f);
        }

        DataUtil.registerCompostable(ModWoodTypes.APPLE.BLOSSOMING_LEAVES, 0.3f);

        DataUtil.registerCompostable(ModBlocks.SMALL_LILY_PAD, 0.3f);
        DataUtil.registerCompostable(ModBlocks.HANGING_MOSS, 0.3f);
        DataUtil.registerCompostable(ModBlocks.CARIBOU_MOSS, 0.3f);
        DataUtil.registerCompostable(SOUR_BERRIES, 0.3f);
        DataUtil.registerCompostable(ModBlocks.SOUR_BERRY_SPROUTS, 0.3f);
        DataUtil.registerCompostable(CACTUS_NEEDLE, 0.3f);
        DataUtil.registerCompostable(ModBlocks.SWAMP_REEDS, 0.5f);
        DataUtil.registerCompostable(ModBlocks.SMOOTH_CACTUS, 0.5f);
        DataUtil.registerCompostable(FIDDLEHEAD, 0.65f);
        DataUtil.registerCompostable(WREATH, 1.0f);

        DataUtil.registerCompostable(HAZELNUT, 0.3f);
        DataUtil.registerCompostable(HAZELNUT_COOKIE, 0.85f);

        DataUtil.registerCompostable(ModBlocks.HAZELNUT_SACK, 1.0f);
        DataUtil.registerCompostable(ModBlocks.SOUR_BERRY_SACK, 1.0f);
    }
}
