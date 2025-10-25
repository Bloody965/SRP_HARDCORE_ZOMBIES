package com.srp.hardcorezombies;

import com.srp.hardcorezombies.config.ModConfigs;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;

@Mod(SRPHardcoreZombies.MOD_ID)
public class SRPHardcoreZombies {
    public static final String MOD_ID = "srp_hardcore_zombies";

    public SRPHardcoreZombies() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, ModConfigs.COMMON_SPEC);
        MinecraftForge.EVENT_BUS.register(this);
    }
}
