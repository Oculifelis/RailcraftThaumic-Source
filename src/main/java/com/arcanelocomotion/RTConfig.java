package com.arcanelocomotion;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class RTConfig {
    public static final ModConfigSpec SPEC;
    private static final ModConfigSpec.BooleanValue METALLURGY_TINT;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        METALLURGY_TINT = b.comment("Use Metallurgy's colours for the banded bricks and plating of metals both mods make (needs Metallurgy).")
                .define("metallurgyTint", true);
        SPEC = b.build();
    }

    private RTConfig() {
    }

    public static boolean metallurgyTint() {
        try {
            return METALLURGY_TINT.get();
        } catch (IllegalStateException notLoadedYet) {
            return true;
        }
    }
}
