package com.glace.client;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.Util;

public class PracticeMessage {
    public static String currentMessage = null;
    public static long millisecond = Util.getMillis();
    static  int currentColor = 0;

    public PracticeMessage() {

    }

    public static void show(String msg, int color) {
        millisecond = Util.getMillis();
        currentMessage = msg;
        currentColor = color;
    }

    public static void draw(GuiGraphicsExtractor graphics, Font font, int guiLeft, int guiTop) {
        long age = Util.getMillis() - millisecond;
        if(currentMessage == null || age >= 2000) {
            return;
        }
        float progress = age / 2000f;
        float offset = (16 * (1 - progress));
        long fade = age - 1500;
        if(fade < 0) {
            fade = 0;
        }
        int alpha = (int)(255 * (1 - fade / 500f));
        int color = alpha << 24 | currentColor;
        graphics.pose().pushMatrix();
        graphics.pose().translate(0, offset);
        graphics.centeredText(font, currentMessage, guiLeft + 80, guiTop + 14, color);
        graphics.pose().popMatrix();

    }

}
