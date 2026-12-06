package com.example.wavyoceans;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.tag.BiomeTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Box;

import java.util.HashSet;
import java.util.Set;

public class WavyOceans implements ModInitializer {
    public static final String MOD_ID = "wavyoceans";

    @Override
    public void onInitialize() {
        ServerTickEvents.END_WORLD_TICK.register(WavyOceans::tickWorld);
    }

    private static void tickWorld(ServerWorld world) {
        double time = world.getTime();
        Set<Entity> seen = new HashSet<>();

        for (ServerPlayerEntity player : world.getPlayers()) {
            Box area = player.getBoundingBox().expand(48);
            for (Entity e : world.getOtherEntities(null, area)) {
                if (seen.add(e)) affect(world, e, time);
            }
            if (seen.add(player)) affect(world, player, time);
        }
    }

    private static void affect(ServerWorld world, Entity e, double time) {
        if (!e.isTouchingWater()) return;
        if (!(e instanceof LivingEntity || e instanceof BoatEntity || e instanceof ItemEntity)) return;
        if (e instanceof PlayerEntity p && (p.isSpectator() || p.getAbilities().flying)) return;
        if (!world.getBiome(e.getBlockPos()).isIn(BiomeTags.IS_OCEAN)) return;

        double swell = WaveMath.swell(e.getX(), e.getZ(), time);
        double k = WaveMath.STRENGTH;

        // Bob up and down with the swell, and get shoved along with the crests.
        double lift  = swell * 0.03 * k;
        double shove = (swell + 1.0) * 0.5 * 0.012 * k;
        e.addVelocity(WaveMath.DIR_X * shove, lift, WaveMath.DIR_Z * shove);
        e.velocityModified = true;

        // Splashes: kick up spray when moving fast or riding a crest.
        double speedSq = e.getVelocity().horizontalLengthSquared();
        if (speedSq > 0.01 || swell > 0.75) {
            int count = swell > 0.75 ? 8 : 4;
            world.spawnParticles(ParticleTypes.SPLASH,
                    e.getX(), e.getY() + e.getHeight() * 0.6, e.getZ(),
                    count, e.getWidth() * 0.5, 0.1, e.getWidth() * 0.5, 0.2);
            if (swell > 0.75 && world.random.nextInt(4) == 0) {
                world.spawnParticles(ParticleTypes.CLOUD,
                        e.getX(), e.getY() + e.getHeight(), e.getZ(),
                        2, 0.3, 0.1, 0.3, 0.02);
            }
        }
    }
}
