package com.gunmu.northeast_china_delight.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;

/** 锅内没有水方块，原版气泡会立即消失，开启碰撞还会让气泡卡在灶内。 */
public class PotBubbleParticle extends TextureSheetParticle {
    PotBubbleParticle(ClientLevel level, double x, double y, double z, SpriteSet sprites) {
        super(level, x, y, z);
        pickSprite(sprites);
        setSize(0.02F, 0.02F);
        quadSize *= random.nextFloat() * 0.4F + 0.4F;
        lifetime = 10 + random.nextInt(16);
        gravity = 0.0F;
        hasPhysics = false;
        xd = (random.nextDouble() - 0.5) * 0.004;
        yd = 0.0;
        zd = (random.nextDouble() - 0.5) * 0.004;
    }

    @Override
    public void tick() {
        xo = x;
        yo = y;
        zo = z;
        if (age++ >= lifetime) {
            remove();
            level.addParticle(ParticleTypes.BUBBLE_POP, x, y, z, 0.0, 0.0, 0.0);
            return;
        }
        move(xd, yd, zd);
        xd *= 0.9;
        zd *= 0.9;
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
    }

    public static class Provider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;

        public Provider(SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z,
                double xSpeed, double ySpeed, double zSpeed) {
            return new PotBubbleParticle(level, x, y, z, sprites);
        }
    }
}
