package com.glace.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

import java.util.Random;

public class PracticeParticles {
    private static int pixPerBlock = 16;
    private static final Identifier[] poof = new Identifier[8];

    static {
        for(int i = 0; i < 8; i++) {
            poof[i] = Identifier.fromNamespaceAndPath("minecraft", "textures/particle/generic_" + (7 - i) + ".png");
        }
    }



    public static void drawCrumbs(GuiGraphicsExtractor graphics, int x, int y, long startMillis) {
        Random randomizer = new Random(startMillis);
        float ticks = SpriteAnims.ticks(startMillis);
        if(ticks < 0) {
            return;
        }
        for(int i = 0; i < 5; i++) {
            double spawnX = x + 0.65 - 2.5 + randomizer.nextFloat() * 5;
            double spawnY = y + 21.3 - 8 + randomizer.nextFloat() * 16;
            double sideSpeed = (randomizer.nextFloat() - 0.5) * 0.1;
            double upSpeed = randomizer.nextFloat() * 0.1 + 0.16;
            int lifetime = (int)(4 / (randomizer.nextFloat() * 0.9 + 0.1));
            int cropLeft = 2 + (int)(randomizer.nextFloat() * 8);
            int cropTop = (int)(randomizer.nextFloat() * 12);
            double crumbSize = 0.2 * (randomizer.nextFloat() * 0.5 + 0.5);

            if(ticks >= lifetime) {
                continue;
            }
            double offsetSide = 0;
            double offsetUp = 0;
            for(int e = 0; e < (int) ticks; e++) {
                upSpeed -= 0.04;
                offsetUp += upSpeed;
                offsetSide += sideSpeed;
                upSpeed *= 0.98;
                sideSpeed *= 0.98;
            }
            offsetUp += (upSpeed - 0.04) * (ticks - (int) ticks);

            offsetSide += sideSpeed * (ticks - (int) ticks);
            int cropSize;
            if(crumbSize < 0.15) {
                cropSize = 2;
            } else {
                cropSize = 3;
            }

            graphics.pose().pushMatrix();
            graphics.pose().translate((float) (spawnX + offsetSide * pixPerBlock), (float) (spawnY - offsetUp * pixPerBlock));
            graphics.blit(RenderPipelines.GUI_TEXTURED, HandAnims.SHIELD, 0, 0, cropLeft, cropTop, cropSize, cropSize, cropSize, cropSize, 16, 16);
            graphics.pose().popMatrix();
        }


    }

    public static void drawPoof(GuiGraphicsExtractor graphics, int x, int y, long startMillis) {
        float ticks = SpriteAnims.ticks(startMillis) - 20;
        if(ticks < 0) {
            return;
        }
        Random randomizer = new Random(startMillis);
        for(int i = 0; i < 14; i++) {
            double driftSide = randomizer.nextGaussian() * 0.02;
            double driftUp = randomizer.nextGaussian() * 0.02;
            double spawnX = x + 13.5 - 16 + randomizer.nextFloat() * 32 - driftSide * 10 * pixPerBlock;
            double spawnY = y + 5 + randomizer.nextFloat() * 23 + driftUp * 10 * pixPerBlock;
            double sideSpeed = driftSide + (randomizer.nextFloat() * 2 - 1) * 0.05;
            double upSpeed = driftUp + (randomizer.nextFloat() * 2 - 1) * 0.05;
            double grayLevel = randomizer.nextFloat() * 0.3 + 0.7;
            double size = 0.2 * (randomizer.nextFloat() * randomizer.nextFloat() * 6 + 1);
            int lifetime = (int)(16 / (randomizer.nextFloat() * 0.8 + 0.2)) + 2;
            if(ticks >= lifetime) {
                continue;
            }
            int frame = (int) ticks * 7 / lifetime;
            double edgeInPixels = size * pixPerBlock;
            int scale;
            if(edgeInPixels < 12) {
                scale = 1;
            } else {
                scale = 2;
            }

            double offsetSide = 0;
            double offsetUp = 0;
            for(int e = 0; e < (int) ticks; e++) {
                upSpeed += 0.004;
                offsetUp += upSpeed;
                offsetSide += sideSpeed;
                upSpeed *= 0.9;
                sideSpeed *= 0.9;

            }
            offsetUp += (upSpeed + 0.004) * (ticks - (int) ticks);
            offsetSide += sideSpeed * (ticks - (int) ticks);

            graphics.pose().pushMatrix();
            graphics.pose().translate((float) (spawnX + offsetSide * pixPerBlock), (float) (spawnY - offsetUp * pixPerBlock));
            graphics.pose().scale(scale, scale);
            graphics.blit(RenderPipelines.GUI_TEXTURED, poof[frame], -4, -4, 0, 0, 8, 8, 8, 8, 8, 8, 0xFF000000 | (int)(grayLevel * 255) << 16 | (int)(grayLevel * 255) << 8 | (int)(grayLevel * 255));
            graphics.pose().popMatrix();
        }

    }
}
