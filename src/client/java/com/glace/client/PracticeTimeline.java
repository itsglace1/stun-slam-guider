package com.glace.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;

public class PracticeTimeline {
    public static boolean guideMode = false;
    public static boolean loopMode = false;
    public static int difficulty = 1; //1 = easy, 2 = medium, 3 = hard, 4 = insane
    static final int TOTAL_TICKS = 40;
    public static boolean startClicked = false;
    long minecraftTicksSuck = 0; //i lowkey forgot what ts does lmao
    float time = 0;
    int axeTick = 20 + (int) (Math.random() * 11);
    long[] ghostMillis = new long[4];
    float[] ghostPos = new float[4];
    int next = 0;
    int stage = 0;
    long axeHitMillis = 0;
    long maceHitMillis = 0;
    float[] pendingClick = new float[4];
    int counter = 0;


    public static final Identifier TIMEHAND = Identifier.fromNamespaceAndPath("stun-slam-guider", "textures/gui/timeline/playhead.png");
    public static final Identifier AXE_DOT = Identifier.fromNamespaceAndPath("stun-slam-guider", "textures/gui/timeline/axe_dot.png");
    public static final Identifier MACE_DOT = Identifier.fromNamespaceAndPath("stun-slam-guider", "textures/gui/timeline/mace_dot.png");
    public static final Identifier INSANE_DOT = Identifier.fromNamespaceAndPath("stun-slam-guider", "textures/gui/timeline/insane_dot.png");
    public static final Identifier INSANE_AXE = Identifier.fromNamespaceAndPath("stun-slam-guider", "textures/gui/timeline/insane_axe.png");

    public PracticeTimeline() {
        rollDots();
    }

    public void tick(PracticeRange range, boolean holdingAxe, boolean holdingMace) {
        if (loopMode && !startClicked) {
            start();
        }
        if (startClicked) {
            playheadPos();
            for(int i = 0; i < counter; i++) {
                judge(pendingClick[i], holdingAxe, holdingMace, range);
            }
            counter = 0;

            if(stage == 0 && (time - range.backwardsTick() > axeEnd() || time > maceEnd()) || (stage == 1 && time > maceEnd())) {
                System.out.println("Failed");
                startClicked = false;
                rollDots();
                range.resetBlink();
            }

            if (time >= TOTAL_TICKS) {
                startClicked = false;
                rollDots();
                range.resetBlink();
            }
        }
    }

    public void render(GuiGraphicsExtractor graphics, int guiLeft, int guiTop, PracticeRange practiceRange) {
        playheadPos();
        float progress = time / TOTAL_TICKS;
        int offset = Math.round(progress * 138);
        practiceRange.highlight(graphics, guiLeft, guiTop, offset, !isLocked());
        float backEdge = time - practiceRange.backwardsTick();
        if (backEdge < axeTick) {
            backEdge = axeTick;
        }
        float frontEdge = time;
        if (frontEdge > axeTick + dotGap()) {
            frontEdge = axeTick + dotGap();
        }
        if (backEdge < frontEdge) {
            graphics.fill(guiLeft + 11 + Math.round(138f * backEdge / TOTAL_TICKS), guiTop + 190, guiLeft + 11 + Math.round(138f * frontEdge / TOTAL_TICKS), guiTop + 193, 0x20FFFFFF);
        }
        boolean axeDone = startClicked && stage >= 1;
        boolean maceDone = startClicked && stage >= 2;
        int axeColor = -1;
        int maceColor = -1;
        if(axeDone) {
            axeColor = PracticeRange.fader(128);
        }
        if(maceDone) {
            maceColor = PracticeRange.fader(128);
        }

        if (difficulty == 4) {
            if(maceDone) {
                graphics.blit(RenderPipelines.GUI_TEXTURED, INSANE_DOT, dotX(guiLeft, axeTick), guiTop + 188, 0, 0, 6, 7, 6, 7, maceColor);
            } else if(axeDone) {
                graphics.blit(RenderPipelines.GUI_TEXTURED, INSANE_AXE, dotX(guiLeft, axeTick), guiTop + 188, 0, 0, 6, 7, 6, 7, -1);
            } else {
                graphics.blit(RenderPipelines.GUI_TEXTURED, INSANE_DOT, dotX(guiLeft, axeTick), guiTop + 188, 0, 0, 6, 7, 6, 7, -1);
            }
        } else {
            graphics.blit(RenderPipelines.GUI_TEXTURED, MACE_DOT, dotX(guiLeft, axeTick + dotGap()), guiTop + 188, 0, 0, 6, 7, 6, 7, maceColor);
            graphics.blit(RenderPipelines.GUI_TEXTURED, AXE_DOT, dotX(guiLeft, axeTick), guiTop + 188, 0, 0, 6, 7, 6, 7, axeColor);
        }
        for(int i = 0; i <= 3; i++) {
            long age = Util.getMillis() - ghostMillis[i];
            long fade = age - 500;
            if(fade < 0) {
                fade = 0;
            }
            if(age <= 1000) {
            int position = guiLeft + 11 + Math.round(138f * ghostPos[i] / TOTAL_TICKS);

            int color = (int)(255 * (1 - fade / 500f)) << 24 | 0xFFFFFF;

            graphics.fill(position, guiTop + 185, position + 1, guiTop + 198, color);
            }
        }
        graphics.blit(RenderPipelines.GUI_TEXTURED, TIMEHAND, guiLeft + 11 + offset, guiTop + 185, 0, 0, 1, 13, 1, 13);
    }

    public void start() {
        time = 0;
        counter = 0;
        stage = 0;
        axeHitMillis = 0;
        maceHitMillis = 0;
        for(int i = 0; i < 4; i++) {
            ghostMillis[i] = 0;
        }
        minecraftTicksSuck = Util.getMillis();
        startClicked = true;
    }

    public boolean isLocked() {
        return startClicked || loopMode;
    }

    public int dotGap() {
        if (difficulty == 4) {
            return 0;
        } else if (difficulty == 2) {
            return 4;
        } else if (difficulty == 3) {
            return 2;
        } else {
            return 6;
        }
    }

    public void rollDots() {
        int min = TOTAL_TICKS / 2;
        int max = TOTAL_TICKS - dotGap() - 1;
        axeTick = min + (int) (Math.random() * (max - min + 1));
    }

    public void playheadPos() {
        if (startClicked) {
            time = (Util.getMillis() - minecraftTicksSuck) / 50f;
            if (time > TOTAL_TICKS) {
                time = TOTAL_TICKS;
            }
        } else {
            time = 0;
        }
    }

    public void swing() {

        playheadPos();
        ghostMillis[next] = Util.getMillis();
        ghostPos[next] = time;
        next = (next + 1) %4;
        if(counter < 4) {
            pendingClick[counter] = time;
            counter++;
        }
    }

    public int maceTick() {
        return axeTick + dotGap();
    }

    public float dotHalf() {
        return 3 * TOTAL_TICKS / 138f;
    }

    public float axeStart() {
        return axeTick - dotHalf();
    }

    public float axeEnd() {
        if(difficulty == 4) {
            return axeTick;
        } else {
            return axeTick + dotHalf();
        }
    }

    public float maceStart() {
        if(difficulty == 4) {
            return axeTick;
        } else {
            return maceTick() - dotHalf();
        }
    }

    public float maceEnd() {
        if(difficulty == 4) {
            return axeTick + dotHalf();
        } else {
            return maceTick() + dotHalf();
        }
    }

    public void judge(float clickTime, boolean holdingAxe, boolean holdingMace, PracticeRange range) {
        System.out.println(clickTime + " " + holdingAxe + holdingMace);
        if(stage == 0 && holdingAxe) {
            if(clickTime + range.rangeInTicks() >= axeStart() && clickTime - range.backwardsTick() <= axeEnd() && clickTime <= maceEnd()) {
                stage = 1;
                axeHitMillis = Util.getMillis();
                System.out.println("axe hit");
            }
        } else if (stage == 1 && holdingMace) {
            if(clickTime + range.rangeInTicks() >= maceStart() && clickTime <= maceEnd()) {
                stage = 2;
                maceHitMillis = Util.getMillis();
                System.out.println("success");
            }
        }
    }

    public int dotX(int guiLeft, int tick) {
        return guiLeft + 11 + Math.round(138f * tick / TOTAL_TICKS) - 3;
    }

    public void drawEcho(GuiGraphicsExtractor graphics, int dotX, int dotY, long hitMillis) {

    }

}
