package com.glace.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Util;

public class SpriteAnims {

    public SpriteAnims() {

    }

    public static float ticks(long startMillis) {
        if(startMillis == 0) {
            return -1;
        } else {
            return (Util.getMillis() - startMillis) / 50f;
        }
    }

    public static double angle(float ticks) {

        double sqrt = 90 * Math.sqrt(ticks / 20 * 2.2);
        if(sqrt > 90) {
            sqrt = 90;
        }
        return sqrt;
    }

    public static double lift(float ticks) {
        double result = 3.58 * ticks - 0.32 * ticks * ticks;
        if(ticks > 11.2) {
            result = 0;
        }
        return result;
    }

    public static boolean finished(float ticks) {
        return ticks >= 20;
    }

    public static double jumpUp(float jumpTicks) {
        double jumpHeight = 3.58 * jumpTicks - 0.32 * jumpTicks * jumpTicks;
        if(jumpHeight < -96) {
            return -96;
        } else {
            return jumpHeight;
        }
    }
    public static double jumpSide(float jumpTicks) {
        if(jumpTicks > 23.8) {
            jumpTicks = 23.8f;
        }
        return 0.59 * jumpTicks;
    }

    public static double fallTilt(float jumpTicks) {
        if(jumpTicks <= 23.8) {
            return 10 * jumpTicks / 23.8;
        } else {
            double swing = jumpTicks - 23.8;
            return 10 * Math.exp(-swing/4) * Math.cos(Math.PI * swing / 6);
        }
    }

}
