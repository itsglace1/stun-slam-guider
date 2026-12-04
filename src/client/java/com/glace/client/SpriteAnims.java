package com.glace.client;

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

}
