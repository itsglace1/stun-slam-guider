package com.glace.client;

import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;

public class HandAnims {
    float angle = 0;
    long lastMillis = 0;
    float speed = 0.6f;
    float hitSpeed = 1.2f;
    float hold = 50f;
    float holdLeft = 0;
    int phase = 0; //phase smp reference seal pls release new ver (NOBODY is getting ts ball reference)
    int direction = 0;



    private static final Identifier MACE_FIGURE = Identifier.fromNamespaceAndPath("stun-slam-guider", "textures/gui/figures/mace.png");
    private static final Identifier AXE_FIGURE = Identifier.fromNamespaceAndPath("stun-slam-guider", "textures/gui/figures/axe.png");
    public static final Identifier SHIELD = Identifier.fromNamespaceAndPath("stun-slam-guider", "textures/gui/figures/shield.png");

    Identifier shown;


    public HandAnims() {

    }

    public void update(Identifier wanted) {
        long timeSince = Util.getMillis() - lastMillis;
        if (timeSince > 50) {
            timeSince = 50;
        }
        if(phase != 0 && shown != wanted) {
            phase = 0;
        }
        if (phase != 0) {
            angle += direction * hitSpeed * timeSince;
            if(direction == -1 && angle <= 0) {
                angle = 0;
                if(phase == 1) {
                    phase = 2;
                    direction = -direction;
                } else {
                    phase = 0;
                }
            } else if(direction == 1 && angle >= 90) {
                angle = 90;
                if(phase == 1) {
                    phase = 2;
                    direction = -direction;
                } else {
                    phase = 0;
                }



            }
        } else if(shown != wanted) {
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

    public void swing(Identifier wanted) {
        shown = wanted;
        holdLeft = 0;
        if(wanted != null ) {
            direction = -1;
            angle = 90;
        } else {
            direction = 1;
            angle = 0;
        }
        phase = 1;

    }

    public void reset() {
        shown = SHIELD;
        angle = 90;
        holdLeft = 0;
        phase = 0;
        lastMillis = Util.getMillis();

    }
}
