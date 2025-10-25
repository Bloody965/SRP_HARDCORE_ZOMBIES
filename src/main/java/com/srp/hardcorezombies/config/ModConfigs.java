package com.srp.hardcorezombies.config;

import net.minecraftforge.common.ForgeConfigSpec;

public class ModConfigs {
    public static final ForgeConfigSpec COMMON_SPEC;
    public static final Common COMMON;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        COMMON = new Common(builder);
        COMMON_SPEC = builder.build();
    }

    public static class Common {
        public final ForgeConfigSpec.DoubleValue visionRange;
        public final ForgeConfigSpec.BooleanValue respondToLight;
        public final ForgeConfigSpec.IntValue lightThreshold;
        public final ForgeConfigSpec.BooleanValue respondToNoise;
        public final ForgeConfigSpec.DoubleValue noiseRange;
        public final ForgeConfigSpec.DoubleValue noiseSpeedThreshold;
        public final ForgeConfigSpec.BooleanValue noiseIgnoresLineOfSight;

        Common(ForgeConfigSpec.Builder builder) {
            builder.push("zombie_ai");

            visionRange = builder
                    .comment("Maximum distance (in blocks) zombies can see players when conditions are met.")
                    .defineInRange("visionRange", 48.0D, 16.0D, 128.0D);

            respondToLight = builder
                    .comment("Enable zombies reacting to players standing in bright light.")
                    .define("respondToLight", true);

            lightThreshold = builder
                    .comment("Minimum block light level (0-15) required for light-based detection.")
                    .defineInRange("lightThreshold", 7, 0, 15);

            respondToNoise = builder
                    .comment("Enable zombies reacting to noisy players.")
                    .define("respondToNoise", true);

            noiseRange = builder
                    .comment("Maximum distance (in blocks) zombies can hear noisy players.")
                    .defineInRange("noiseRange", 32.0D, 0.0D, 128.0D);

            noiseSpeedThreshold = builder
                    .comment("Horizontal movement speed threshold that counts as noise (blocks per tick).")
                    .defineInRange("noiseSpeedThreshold", 0.1D, 0.0D, 1.0D);

            noiseIgnoresLineOfSight = builder
                    .comment("If true, zombies can track noisy players even without line of sight.")
                    .define("noiseIgnoresLineOfSight", true);

            builder.pop();
        }
    }
}
