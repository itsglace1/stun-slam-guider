package com.glace.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Util;

public class PracticeTimeline {
    public static boolean guideMode = false;
    public static boolean loopMode = false;
    public static int difficulty = 1; //1 = easy, 2 = medium, 3 = hard, 4 = insane
    static final int TOTAL_TICKS = 40;
    public static boolean startClicked = false;
    long lastMillis = 0;
    float time = 0;
    int axeTick = 20 + (int) (Math.random() * 11);
    long[] ghostMillis = new long[8];
    float[] ghostPos = new float[8];
    int next = 0;
    int stage = 0;
    long axeHitMillis = 0;
    long maceHitMillis = 0;
    float[] pendingClick = new float[8];
    int counter = 0;
    String failReason = null;
    int lead = 20;
    float jumpStart = 0;
    long runEndMillis = 0;
    float runEndTime = 0;
    long failMillis = 0;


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
                PracticeStats.recordRun(false);
                if(failReason != null) {
                    PracticeMessage.show(failReason, 0xFF5555);
                    soundEffects(SoundEvents.NOTE_BLOCK_BASS.value(), 0.6f, 2.5f, StunSlamConfig.HANDLER.instance().judgeVolume);
                } else if(stage == 1) {
                    PracticeMessage.show("Didn't switch to Mace!", 0xFF5555);
                    soundEffects(SoundEvents.NOTE_BLOCK_BASS.value(), 0.6f, 2.5f, StunSlamConfig.HANDLER.instance().judgeVolume);
                } else {
                    PracticeMessage.show("Missed the axe!", 0xFF5555);
                    soundEffects(SoundEvents.NOTE_BLOCK_BASS.value(), 0.6f, 2.5f, StunSlamConfig.HANDLER.instance().judgeVolume);
                }
                failReason = null;
                runEndMillis = Util.getMillis();
                float ticksIntoJump = time - jumpStart;
                if(ticksIntoJump >= 23.8) {
                    failMillis = Util.getMillis();
                } else {
                    failMillis = Util.getMillis() + (long)((23.8 - ticksIntoJump) * 50);
                }
                runEndTime = time;
                startClicked = false;
                rollDots();
                range.resetBlink();
            }

            if (startClicked && time >= TOTAL_TICKS) {
                runEndTime = time;
                runEndMillis = Util.getMillis();
                startClicked = false;
                if(stage == 2) {
                    soundEffects(SoundEvents.PLAYER_LEVELUP, 1.0f, 1.5f, StunSlamConfig.HANDLER.instance().judgeVolume);
                }

                rollDots();
                range.resetBlink();
            }
        }
    }

    public void render(GuiGraphicsExtractor graphics, int guiLeft, int guiTop, PracticeRange practiceRange) {
        playheadPos();
        float progress = time / TOTAL_TICKS;
        int offset = Math.round(progress * 138);
        float floatPos = progress * 138;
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
            drawEcho(graphics, dotX(guiLeft, axeTick), guiTop + 188, axeHitMillis);
        }
        if(maceDone) {
            maceColor = PracticeRange.fader(128);
            drawEcho(graphics, dotX(guiLeft, axeTick + dotGap()), guiTop + 188, maceHitMillis);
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
        for(int i = 0; i < 8; i++) {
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
        graphics.pose().pushMatrix();
        graphics.pose().translate(floatPos, 0);
        graphics.blit(RenderPipelines.GUI_TEXTURED, TIMEHAND, guiLeft + 11, guiTop + 185, 0, 0, 1, 13, 1, 13);
        graphics.pose().popMatrix();
    }

    public void start() {
        failMillis = 0;
        failReason = null;
        time = 0;
        counter = 0;
        stage = 0;
        axeHitMillis = 0;
        maceHitMillis = 0;
        runEndMillis = 0;
        for(int i = 0; i < 8; i++) {
            ghostMillis[i] = 0;
        }
        lastMillis = Util.getMillis();
        jumpStart = axeTick - lead;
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
            long now = Util.getMillis();
            float speed = 1;
            if(guideMode) {
                if(stage == 0) {
                    if(time < axeTick && time > axeTick - 4* dotHalf()) {
                        speed = 0.25f;
                    }
                } else if(stage ==1) {
                    if(time < maceTick() && time > maceTick() - 4* dotHalf()) {
                        speed = 0.25f;
                    }
                }
                }
                time += (now - lastMillis) / 50f * speed;
                lastMillis = now;
                if(time > TOTAL_TICKS) {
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
        next = (next + 1) %8;
        if(counter < 8) {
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

        boolean isAxeRange = clickTime + range.rangeInTicks() >= axeStart() && clickTime - range.backwardsTick() <= axeEnd() && clickTime <= maceEnd();
        if(stage == 0 && holdingAxe) {
            PracticeStats.recordClick(clickTime - axeTick);
            if(clickTime - range.backwardsTick() > axeEnd() || clickTime > maceEnd()) {
                setFailReason("Clicked too late!");
                soundEffects(SoundEvents.PLAYER_ATTACK_NODAMAGE, 1.0f, 1.0f, StunSlamConfig.HANDLER.instance().weaponVolume);
            }
            if(isAxeRange) {
                stage = 1;
                soundEffects(SoundEvents.SHIELD_BLOCK.value(), 1.0f, 1.0f, StunSlamConfig.HANDLER.instance().weaponVolume);
                soundEffects(SoundEvents.SHIELD_BREAK.value(), 1.0f, 1.0f, StunSlamConfig.HANDLER.instance().weaponVolume);
                soundEffects(SoundEvents.NOTE_BLOCK_PLING.value(), 1.0f, 1.0f, StunSlamConfig.HANDLER.instance().taskVolume);
                axeHitMillis = Util.getMillis();
                failReason = null;
            }
            if(clickTime + range.rangeInTicks() < axeStart()) {
                setFailReason("Clicked too early!");
                soundEffects(SoundEvents.PLAYER_ATTACK_NODAMAGE, 1.0f, 1.0f, StunSlamConfig.HANDLER.instance().weaponVolume);
            }

        } else if (stage == 1 && holdingMace) {
            PracticeStats.recordClick( clickTime - maceTick());
            if(clickTime + range.rangeInTicks() >= maceStart() && clickTime <= maceEnd()) {
                stage = 2;
                PracticeStats.recordRun(true);
                soundEffects(SoundEvents.MACE_SMASH_GROUND_HEAVY, 1.0f, 1.0f, StunSlamConfig.HANDLER.instance().weaponVolume);
                soundEffects(SoundEvents.PLAYER_ATTACK_CRIT, 1.0f, 1.0f, StunSlamConfig.HANDLER.instance().weaponVolume);
                soundEffects(SoundEvents.PLAYER_HURT, 1.0f, 1.0f, StunSlamConfig.HANDLER.instance().weaponVolume);
                soundEffects(SoundEvents.NOTE_BLOCK_PLING.value(), 1.5f, 1.0f, StunSlamConfig.HANDLER.instance().taskVolume);
                maceHitMillis = Util.getMillis();
                PracticeMessage.show("Successful Stun Slam!", 0x55FF55);
                failReason = null;
            }
            if(clickTime + range.rangeInTicks() < maceStart()) {
                setFailReason("Clicked too early!");
                soundEffects(SoundEvents.PLAYER_ATTACK_NODAMAGE, 1.0f, 1.0f, StunSlamConfig.HANDLER.instance().weaponVolume);
            }
            if(clickTime > maceEnd()) {
                setFailReason("Clicked too late!");
                soundEffects(SoundEvents.PLAYER_ATTACK_NODAMAGE, 1.0f, 1.0f, StunSlamConfig.HANDLER.instance().weaponVolume);
            }
        }
        if(stage == 0 && !holdingAxe) {
            if(isAxeRange) {
                soundEffects(SoundEvents.SHIELD_BLOCK.value(), 1.0f, 1.0f, StunSlamConfig.HANDLER.instance().weaponVolume);
            } else {
                soundEffects(SoundEvents.PLAYER_ATTACK_NODAMAGE, 1.0f, 1.0f, StunSlamConfig.HANDLER.instance().weaponVolume);
            }
        }
        if(stage == 0 && holdingMace) {
            setFailReason("Switched to Mace too early!");
        }
    }

    public int dotX(int guiLeft, int tick) {
        return guiLeft + 11 + Math.round(138f * tick / TOTAL_TICKS) - 3;
    }

    public void drawEcho(GuiGraphicsExtractor graphics, int dotX, int dotY, long hitMillis) {
        long age = Util.getMillis() - hitMillis;
        if(age < 400) {
            float progress = age / 400f;
            int grow = Math.round(4 * progress);
            int alpha = (int)(128 * (1 - progress));
            graphics.outline(dotX - grow, dotY - grow, 6 + 2 * grow, 7 + 2 * grow, PracticeRange.fader(alpha));
        }
    }

    public void setFailReason(String reason) {
        if(failReason == null) {
            failReason = reason;
        }
    }

    private static void soundEffects(SoundEvent soundEvent, float pitch, float volume, int guiVolume) {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(soundEvent, pitch, volume * guiVolume / 50f));
    }

    public boolean jumpStarted() {
        return jumpTicks() >= 0;
    }

    public float jumpTicks() {
        float iAmReturnMan;

        if(startClicked) {
            iAmReturnMan = time - jumpStart;
        } else if(runEndMillis != 0) {
            iAmReturnMan = runEndTime - jumpStart + SpriteAnims.ticks(runEndMillis);

        } else {
            iAmReturnMan = -1;
        }

        if(iAmReturnMan > 33.8) {
            iAmReturnMan = -1;
        }

        return  iAmReturnMan;

    }
}
