// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches;

import com.skd.wildreaches.lib.config.Comment;
import com.skd.wildreaches.lib.config.ConfigFile;
import com.skd.wildreaches.lib.config.options.BooleanOption;
import com.skd.wildreaches.lib.config.options.DoubleOption;
import com.skd.wildreaches.lib.config.options.IntOption;
import net.minecraftforge.fml.config.ModConfig;

@SuppressWarnings("unused")
public class WRServerConfig extends ConfigFile {
    public static WRServerConfig INSTANCE = new WRServerConfig();

    private WRServerConfig() {
        super(WildReaches.MOD_ID, ModConfig.Type.SERVER);
    }

    public static final class Peat {
        public static final DoubleOption growthRateBonus = DoubleOption.inUnitRange(0.25);
        public static final BooleanOption particlesEnabled = BooleanOption.of(true);
    }

    @Comment("Adds height variation to cacti, sugarcane and swamp reeds.")
    public static final BooleanOption plantHeightVariation = BooleanOption.of(true);

    @Comment("Allows growing lily pads by using bonemeal in shallow water pools.")
    public static final BooleanOption bonemealLilypadGrowing = BooleanOption.of(true);

    public static final IntOption taffyHealingAmount = IntOption.inRange(3, 0, 8);

    public static final DoubleOption fiddleheadDropChance = DoubleOption.inUnitRange(0.2);

    public static final DoubleOption caltropsBreakChance = DoubleOption.inUnitRange(0.125);
}
