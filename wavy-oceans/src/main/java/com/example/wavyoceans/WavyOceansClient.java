package com.example.wavyoceans;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.tag.BiomeTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;

/** Spawns whitecap spray on wave crests all around the player. */
public class WavyOceansClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(WavyOceansClient::tick);
    }

    private static void tick(MinecraftClient client) {
        ClientWorld world = client.world;
        if (world == null || client.player == null || client.isPaused()) return;

        Random rng = world.random;
        double time = world.getTime();
        BlockPos center = client.player.getBlockPos();
        int surfaceY = world.getSeaLevel() - 1; // top water block in oceans

        for (int i = 0; i < 40; i++) {
            int x = center.getX() + rng.nextBetween(-32, 32);
            int z = center.getZ() + rng.nextBetween(-32, 32);
            BlockPos water = new BlockPos(x, surfaceY, z);

            if (!world.getFluidState(water).isStill() && !world.getFluidState(water).isIn(net.minecraft.registry.tag.FluidTags.WATER)) continue;
            if (!world.getBlockState(water.up()).isAir()) continue;
            if (!world.getBiome(water).isIn(BiomeTags.IS_OCEAN)) continue;

            double swell = WaveMath.swell(x + 0.5, z + 0.5, time);
            if (swell < 0.55) continue; // only crests get spray

            double px = x + rng.nextDouble();
            double pz = z + rng.nextDouble();
            double py = surfaceY + 0.9 + swell * 0.15;
            double up = 0.08 + swell * 0.12 * WaveMath.STRENGTH;

            world.addParticle(ParticleTypes.SPLASH, px, py, pz,
                    WaveMath.DIR_X * 0.05, up, WaveMath.DIR_Z * 0.05);
            if (swell > 0.8 && rng.nextInt(3) == 0) {
                world.addParticle(ParticleTypes.CLOUD, px, py + 0.2, pz,
                        WaveMath.DIR_X * 0.03, 0.03, WaveMath.DIR_Z * 0.03);
            }
            if (swell > 0.9 && rng.nextInt(6) == 0) {
                world.addParticle(ParticleTypes.BUBBLE_POP, px, py, pz, 0, 0.05, 0);
            }
        }
    }
}
