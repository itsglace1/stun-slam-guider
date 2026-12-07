package com.glace.client;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public class PracticeStats {
    public static int runs, wins, streak, bestStreak;
    public static float offsetSum;
    public static int clicks;
    public static float lastOffset;


    public static void recordClick(float offsetTicks) {
        offsetSum += offsetTicks;
        clicks++;
        lastOffset = offsetTicks;

    }

    public static void recordRun(boolean win) {
        runs++;
        if (win) {
            wins++;
            streak++;
            if (streak > bestStreak) {
                bestStreak = streak;
            }
        } else {
            streak = 0;
        }
    }

    public static void draw(GuiGraphicsExtractor graphics, Font font, int x, int y) {
        if(runs == 0) { //i know this is a terrible way to make this, im miserable.
            graphics.text(font, "Acc: ", x, y, 0xFFB9FFFF);
            graphics.text(font, "--", x + font.width("Acc: "), y, 0xFFFFFFFF);
        } else {
            graphics.text(font, "Acc: " , x, y, 0xFFB9FFFF);

            if(Math.round(100f * wins / runs) >= 80) {
                graphics.text(font, Math.round(100f * wins / runs) + "%", x + font.width("Acc: "), y, 0xFF55FF55);
            } else if(Math.round(100f * wins / runs) >= 50) {
                graphics.text(font, Math.round(100f * wins / runs) + "%", x + font.width("Acc: "), y, 0xFFFFFF55);
            } else {
                graphics.text(font, Math.round(100f * wins / runs) + "%", x + font.width("Acc: "), y, 0xFFFF5555);
            }

            graphics.text(font, " (" + wins + "/" + runs + ")", x + font.width("Acc: " + Math.round(100f * wins / runs) + "%"), y, 0xFFFFFFFF);

            //graphics.text(font, "Acc: " + Math.round(100f * wins / runs) + " (" + wins + "/" + runs + ")", x, y, 0xFFFFFFFF);
        }

        graphics.text(font, "Streak: ", x, y + 10, 0xFFB9FFFF);
        graphics.text(font, "" + streak, x + font.width("Streak: "), y + 10, 0xFFFFFFFF);
        graphics.text(font, "  Best: ", x + font.width("Streak: " + streak), y + 10, 0xFFB9FFFF);
        graphics.text(font, "" + bestStreak, x + font.width("Streak: " + streak + "  Best: " ), y + 10, 0xFFFFFFFF);



        if(clicks == 0) {
            graphics.text(font, "Avg: ", x, y + 20, 0xFFB9FFFF);
            graphics.text(font, "--", x + font.width("Avg: "), y + 20, 0xFFFFFFFF);
        } else {
            if(Math.round(offsetSum / clicks * 50) > 0) {
                graphics.text(font, "Avg: ", x, y + 20, 0xFFB9FFFF);
                graphics.text(font, "+" + Math.round(offsetSum / clicks * 50) + " ms", x + font.width("Avg: "), y + 20, 0xFFFFFFFF);
            } else {
                graphics.text(font, "Avg: ", x, y + 20, 0xFFB9FFFF);
                graphics.text(font, Math.round(offsetSum / clicks * 50) + " ms", x + font.width("Avg: "), y + 20, 0xFFFFFFFF);
            }
        }

        if(clicks == 0) {
            graphics.text(font, "Last: ", x, y + 30, 0xFFB9FFFF);
            graphics.text(font, "--", x + font.width("Last: "), y + 30, 0xFFFFFFFF);
        } else {
            if(Math.round(lastOffset * 50) > 0) {
                graphics.text(font, "Last: ", x, y + 30, 0xFFB9FFFF);
                graphics.text(font,  "+" + Math.round(lastOffset * 50) + " ms" , x + font.width("Last: "), y + 30, 0xFFFFFFFF);
            } else {
                graphics.text(font, "Last: ", x, y + 30, 0xFFB9FFFF);
                graphics.text(font,  Math.round(lastOffset * 50) + " ms" , x + font.width("Last: "), y + 30, 0xFFFFFFFF);
            }
        }
    }


    public static void reset() {
        clicks = 0;
        lastOffset = 0;
        offsetSum = 0;
        runs = 0;
        wins = 0;
        streak = 0;
        bestStreak = 0;
    }

}
