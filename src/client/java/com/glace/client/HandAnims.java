package com.glace.client;

import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;

public class HandAnims {
    float angle = 0;
    long lastMillis = 0;
    float speed = 0.6f;
    float hold = 50f;
    float holdLeft = 0;

    private static final Identifier MACE_FIGURE = Identifier.fromNamespaceAndPath("stun-slam-guider", "textures/gui/figures/mace.png");
    private static final Identifier AXE_FIGURE = Identifier.fromNamespaceAndPath("stun-slam-guider", "textures/gui/figures/axe.png");

    Identifier shown;


    public HandAnims() {

    }

    public void update(Identifier wanted) {
        long timeSince = Util.getMillis() - lastMillis;
        if(timeSince > 50) {
            timeSince = 50;
        }
        if(shown != wanted) {
            angle -= speed * timeSince;
            if(angle < 0) {
                angle = 0;
            }
            if(angle == 0) {
                if(shown != null && wanted != null) {
                    holdLeft = hold;
                } else {
                    holdLeft = 0;
                }
                shown = wanted;

            }

        } else if(shown != null) {
            if(holdLeft > 0) {
                holdLeft -= timeSince;
            } else {
                angle += speed * timeSince;
                if(angle > 90) {
                    angle = 90;
                }
            }


        }
        lastMillis = Util.getMillis();

    }

    public float getAngle() {
        return angle;
    }

    public Identifier getTool() {
        if(shown == PracticeHotbar.AXE) {
            return AXE_FIGURE;
        } else if (shown == PracticeHotbar.MACE) {
            return MACE_FIGURE;
        } else {
            return null;
        }
    }
}
