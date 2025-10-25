package com.srp.hardcorezombies.ai;

import com.srp.hardcorezombies.SRPHardcoreZombies;
import com.srp.hardcorezombies.config.ModConfigs;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;

@Mod.EventBusSubscriber(modid = SRPHardcoreZombies.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ZombieAwarenessHandler {
    @SubscribeEvent
    public static void onEntityJoin(EntityJoinLevelEvent event) {
        if (!(event.getEntity() instanceof Zombie zombie)) {
            return;
        }

        Level level = event.getLevel();
        if (level.isClientSide()) {
            return;
        }

        AttributeInstance followRange = zombie.getAttribute(Attributes.FOLLOW_RANGE);
        if (followRange != null) {
            double configuredRange = Math.max(ModConfigs.COMMON.visionRange.get(), 16.0D);
            followRange.setBaseValue(configuredRange);
        }
    }

    @SubscribeEvent
    public static void onZombieTick(LivingEvent.LivingTickEvent event) {
        if (!(event.getEntity() instanceof Zombie zombie)) {
            return;
        }

        Level level = zombie.level();
        if (level.isClientSide()) {
            return;
        }

        LivingEntity currentTarget = zombie.getTarget();
        double maxDetectionRange = Math.max(ModConfigs.COMMON.visionRange.get(), ModConfigs.COMMON.noiseRange.get());
        if (currentTarget instanceof Player targetPlayer) {
            if (!targetPlayer.isAlive() || targetPlayer.isCreative() || targetPlayer.isSpectator() ||
                    zombie.distanceToSqr(targetPlayer) > maxDetectionRange * maxDetectionRange) {
                zombie.setTarget(null);
                currentTarget = null;
            }
        } else if (currentTarget != null && !currentTarget.isAlive()) {
            zombie.setTarget(null);
            currentTarget = null;
        }

        if (currentTarget != null) {
            return;
        }

        Player candidate = findDetectablePlayer(zombie, maxDetectionRange);
        if (candidate != null) {
            zombie.setTarget(candidate);
            zombie.setAggressive(true);
        }
    }

    private static Player findDetectablePlayer(Zombie zombie, double searchRange) {
        Level level = zombie.level();
        if (searchRange <= 0.0D) {
            return null;
        }

        double visionRange = Math.max(ModConfigs.COMMON.visionRange.get(), 1.0D);
        double noiseRange = Math.max(ModConfigs.COMMON.noiseRange.get(), 0.0D);
        double maxRange = Math.max(visionRange, noiseRange);
        AABB box = zombie.getBoundingBox().inflate(maxRange, 4.0D, maxRange);

        List<Player> players = level.getEntitiesOfClass(Player.class, box, EntitySelector.NO_CREATIVE_OR_SPECTATOR);
        Player bestPlayer = null;
        double bestDistance = Double.MAX_VALUE;

        for (Player player : players) {
            double distanceSq = zombie.distanceToSqr(player);
            if (distanceSq > maxRange * maxRange) {
                continue;
            }

            boolean canSee = zombie.hasLineOfSight(player);
            boolean withinVision = distanceSq <= visionRange * visionRange;
            boolean withinNoise = noiseRange > 0.0D && distanceSq <= noiseRange * noiseRange;

            boolean detectedByLight = evaluateLightDetection(level, player, canSee, withinVision);
            boolean detectedByNoise = evaluateNoiseDetection(player, canSee, withinNoise);

            if (!detectedByLight && !detectedByNoise) {
                continue;
            }

            if (!zombie.canAttack(player)) {
                continue;
            }

            if (distanceSq < bestDistance) {
                bestDistance = distanceSq;
                bestPlayer = player;
            }
        }

        return bestPlayer;
    }

    private static boolean evaluateLightDetection(Level level, Player player, boolean canSee, boolean withinVision) {
        if (!withinVision) {
            return false;
        }

        if (!ModConfigs.COMMON.respondToLight.get()) {
            return canSee;
        }

        if (!canSee) {
            return false;
        }

        int lightLevel = level.getMaxLocalRawBrightness(player.blockPosition());
        return lightLevel >= ModConfigs.COMMON.lightThreshold.get();
    }

    private static boolean evaluateNoiseDetection(Player player, boolean canSee, boolean withinNoise) {
        if (!ModConfigs.COMMON.respondToNoise.get() || !withinNoise) {
            return false;
        }

        double movementThreshold = ModConfigs.COMMON.noiseSpeedThreshold.get();
        double movementSq = player.getDeltaMovement().horizontalDistanceSqr();
        boolean isMovingFast = movementSq >= movementThreshold * movementThreshold;

        boolean isNoisy = player.isSprinting() || player.isSwimming() || player.swinging || player.isUsingItem() || isMovingFast;
        if (player.isShiftKeyDown() && !player.isSprinting()) {
            isNoisy = false;
        }

        if (!isNoisy) {
            return false;
        }

        return ModConfigs.COMMON.noiseIgnoresLineOfSight.get() || canSee;
    }
}
