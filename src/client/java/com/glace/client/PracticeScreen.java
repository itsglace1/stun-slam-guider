package com.glace.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Util;

public class PracticeScreen extends Screen {
    private static final Identifier GUI_TEXTURE = Identifier.fromNamespaceAndPath("stun-slam-guider", "textures/gui/practicemenu.png");
    private static final Identifier GUI_BACKGROUND = Identifier.fromNamespaceAndPath("stun-slam-guider", "textures/gui/background.png");
    private static final Identifier DEFENDER_SHADOW = Identifier.fromNamespaceAndPath("stun-slam-guider", "textures/gui/figures/defender_shadow_layer.png");
    private static final Identifier DEFENDER_LAYER = Identifier.fromNamespaceAndPath("stun-slam-guider", "textures/gui/figures/defender_grass_layer.png");
    private static final Identifier ATTACKER_SHADOW = Identifier.fromNamespaceAndPath("stun-slam-guider", "textures/gui/figures/attacker_shadow_layer.png");
    private static final Identifier ATTACKER_LAYER = Identifier.fromNamespaceAndPath("stun-slam-guider", "textures/gui/figures/attacker_leaf_layer.png");
    private SkinSprite sprite;

    private final PracticeHotbar hotbar = new PracticeHotbar();
    private boolean startHeld = false;
    private boolean resetHeld = false;
    private final PracticeTimeline timeline = new PracticeTimeline();
    private final PracticeRange practiceRange = new PracticeRange();
    private final SkinSearch skinSearch = new SkinSearch();
    private final HandAnims handAnims = new HandAnims();
    private final HandAnims defenderHand = new HandAnims();

    float shadowOpacity = 1f;
    long lastShadowMillis = 0;

    boolean poofPlayed = false;
    boolean deathPlayed = false;

    private static final Identifier[] RANGE_RINGS = new Identifier[11];

    static {
        for (int i = 0; i < 11; i++) {
            RANGE_RINGS[i] = Identifier.fromNamespaceAndPath("stun-slam-guider", "textures/gui/figures/range/range_" + (i + 1) + ".png");
        }
    }



    public PracticeScreen() {
        super(Component.literal("Stun Slam Practice"));
        StunSlamConfig config = StunSlamConfig.HANDLER.instance();
        PracticeTimeline.difficulty = config.practiceDifficulty;
        if(PracticeTimeline.difficulty < 1) {
            PracticeTimeline.difficulty = 1;
        }
        if(PracticeTimeline.difficulty > 4) {
            PracticeTimeline.difficulty = 4;
        }
        PracticeRange.rangeState = config.practiceRange;
        if(PracticeRange.rangeState < 0) {
            PracticeRange.rangeState = 0;
        }
        if(PracticeRange.rangeState > 1) {
            PracticeRange.rangeState = 1;
        }
        timeline.rollDots();
    }

    @Override
    public void extractRenderState(final GuiGraphicsExtractor graphics, final int mouseX, final int mouseY, final float a) {
        super.extractRenderState(graphics, mouseX, mouseY, a);
        drawLayer(graphics, GUI_BACKGROUND, 1f);




        float deathTicks = SpriteAnims.ticks(timeline.maceHitMillis);
        float failTicks = SpriteAnims.ticks(timeline.failMillis);
        boolean attackerRespawned = failTicks >= 50;
        double failTilt = SpriteAnims.fallTilt(Math.max(timeline.runEndTime - timeline.jumpStart, 23.8f));
        boolean respawned = deathTicks >= 50;
        float deathAngle = 0;
        float deathLift = 0;
        int deathColor = -1;
        double attackerAngle = 0;
        float attackerLift = 0;
        int attackerColor = -1;
        if(failTicks >= 0 && !attackerRespawned) {

            float progress = (float) SpriteAnims.angle(failTicks) / 90;
            attackerAngle = failTilt + (-90 - failTilt) * progress;
            attackerLift = (float) SpriteAnims.lift(failTicks);
            attackerColor = 0xFFFFB2B2;
        }

        if(deathTicks >= 0 && !respawned) {
            deathAngle = (float) SpriteAnims.angle(deathTicks);
            deathLift = (float) SpriteAnims.lift(deathTicks);
            deathColor = 0xFFFFB2B2;
        }
        if(failTicks >= 0 && !deathPlayed) {
            deathPlayed = true;
            soundEffects(SoundEvents.PLAYER_HURT, 1.0f, 1.0f, StunSlamConfig.HANDLER.instance().weaponVolume);
        }
        if((deathTicks >= 20 || failTicks >= 20) && !poofPlayed) {
            poofPlayed = true;
            soundEffects(SoundEvents.BUNDLE_REMOVE_ONE, 0.5f, 1.0f, StunSlamConfig.HANDLER.instance().weaponVolume);
        }
        if(failTicks < 0) {
            deathPlayed = false;
        }
        if(deathTicks < 0 && failTicks < 0) {
            poofPlayed = false;
        }
        if(timeline.maceHitMillis == 0 || respawned) {
            drawLayer(graphics, DEFENDER_SHADOW, 1f);
        }
        Identifier defenderTool;
        if(timeline.stage == 0 || respawned) {
            defenderHand.reset();
            defenderTool = HandAnims.SHIELD;
        } else {
            defenderHand.update(null);
            defenderTool = null;
        }
        float defenderAngle = defenderHand.getAngle() * 100 / 90;

        if(deathTicks < 0 || !SpriteAnims.finished(deathTicks) || respawned) {
            skinSearch.drawTarget(graphics, guiLeft() + 105, guiTop() + 112, deathAngle, deathLift, deathColor, defenderAngle, defenderTool);
        }
        drawLayer(graphics, DEFENDER_LAYER, 1f);

        graphics.enableScissor(guiLeft() + 10, guiTop() + 10, guiLeft() + 151, guiTop() + 176);
        PracticeParticles.drawCrumbs(graphics,guiLeft() + 105,guiTop() + 112, timeline.axeHitMillis);
        PracticeParticles.drawPoof(graphics, guiLeft() + 105, guiTop() + 112, timeline.maceHitMillis);
        PracticeParticles.drawPoof(graphics, guiLeft() + 56 + (int) SpriteAnims.jumpSide(100), guiTop() + 16 - (int) SpriteAnims.jumpUp(100), timeline.failMillis);
        graphics.disableScissor();

        long now = Util.getMillis();
        long timeSince = now - lastShadowMillis;
        if(lastShadowMillis == 0) {
            timeSince = 0;
        }
        if(failTicks >= 0 && !attackerRespawned) {
            shadowOpacity = 0;
        } else if(!timeline.jumpStarted()) {
            shadowOpacity = 1f;
        }
        else {
            shadowOpacity -= timeSince / 200f;
            if(shadowOpacity < 0) {
                shadowOpacity = 0;
            }
        }
        lastShadowMillis = now;
        drawLayer(graphics, ATTACKER_SHADOW, shadowOpacity);
        double landingOpacity = 0;
        if(timeline.jumpTicks() >= 0) {
            double heightAbove = 96 + SpriteAnims.jumpUp(timeline.jumpTicks());
            landingOpacity = 1 - heightAbove / 32;
            if(landingOpacity < 0) {
                landingOpacity = 0;
            } else if( landingOpacity > 1) {
                landingOpacity = 1;
            }
        }
        if(failTicks >= 0 && !attackerRespawned && !SpriteAnims.finished(failTicks)) {
            landingOpacity = 1;
        }
        if(landingOpacity > 0) { //down here is attackher shadow not defender
            graphics.blit(RenderPipelines.GUI_TEXTURED, DEFENDER_SHADOW, guiLeft() + 75, guiTop() + 133, 96, 123, 25, 9, 25, 9, 141, 166, (int)(landingOpacity * 255) << 24 | 0xFFFFFF); //this is for attackers second shadow on the ground
        }
        handAnims.update(hotbar.get());

        if (this.sprite != null) {
            if(!(failTicks >= 0 && !attackerRespawned)) {
                graphics.enableScissor(guiLeft() + 10, guiTop() + 10, guiLeft() + 151, guiTop() + 176);
                graphics.pose().pushMatrix();
                float ringShiftX = 0;
                float ringShiftY = 0;
                if(timeline.jumpTicks() >= 0) {
                    ringShiftX = (float) SpriteAnims.jumpSide(timeline.jumpTicks());
                    ringShiftY = (float) -SpriteAnims.jumpUp(timeline.jumpTicks());
                }
                graphics.pose().translate(ringShiftX, ringShiftY);
                graphics.blit(RenderPipelines.GUI_TEXTURED, RANGE_RINGS[practiceRange.rangeStep()], guiLeft() + -36, guiTop() - 79, 0, 0, 219, 219, 219, 219, 219, 219, 128 << 24 | 0xFFFFFF);
                graphics.pose().popMatrix();
                graphics.disableScissor();
            }
            if(failTicks >= 0 && !attackerRespawned) {
                if(!SpriteAnims.finished(failTicks)) {
                    graphics.pose().pushMatrix();
                    graphics.pose().translate((float) SpriteAnims.jumpSide(100), (float) -SpriteAnims.jumpUp(100));
                    sprite.drawParts(graphics, guiLeft() + 60, guiTop() + 16, 1, handAnims.getAngle(), handAnims.getTool(), true, (float) attackerAngle, attackerLift, attackerColor);
                    graphics.pose().popMatrix();
                }
            } else if(timeline.jumpTicks() >= 0) {
                graphics.pose().pushMatrix();
                    graphics.pose().translate((float) SpriteAnims.jumpSide(timeline.jumpTicks()), (float)-SpriteAnims.jumpUp(timeline.jumpTicks()));
                    this.sprite.drawParts(graphics, guiLeft() + 60, guiTop() + 16, 1, handAnims.getAngle(), handAnims.getTool(), true, (float) SpriteAnims.fallTilt(timeline.jumpTicks()), 0, -1);
                graphics.pose().popMatrix();
            } else {
                this.sprite.drawParts(graphics, guiLeft() + 60, guiTop() + 16, 1, handAnims.getAngle(), handAnims.getTool(), true, 0, 0, -1);

            }
        }
        drawLayer(graphics, ATTACKER_LAYER, 1f);
        drawTexture(graphics,GUI_TEXTURE, 0, 0, 290, 208);
        skinSearch.render(graphics, guiLeft(), guiTop(), mouseX, mouseY, a);
        timeline.render(graphics, guiLeft(), guiTop(), practiceRange);

        PracticeButtons.render(graphics, guiLeft(), guiTop(), PracticeButtons.EASY_X, PracticeButtons.EASY_Y, PracticeButtons.DIFFICULTY_W, PracticeButtons.DIFFICULTY_H, PracticeButtons.EASY_BUTTON, PracticeButtons.EASY_BUTTON_PRESSED, PracticeTimeline.difficulty == 1);
        PracticeButtons.render(graphics, guiLeft(), guiTop(), PracticeButtons.MEDIUM_X, PracticeButtons.MEDIUM_Y, PracticeButtons.DIFFICULTY_W, PracticeButtons.DIFFICULTY_H, PracticeButtons.MEDIUM_BUTTON, PracticeButtons.MEDIUM_BUTTON_PRESSED, PracticeTimeline.difficulty == 2);
        PracticeButtons.render(graphics, guiLeft(), guiTop(), PracticeButtons.HARD_X, PracticeButtons.HARD_Y, PracticeButtons.DIFFICULTY_W, PracticeButtons.DIFFICULTY_H, PracticeButtons.HARD_BUTTON, PracticeButtons.HARD_BUTTON_PRESSED, PracticeTimeline.difficulty == 3);
        PracticeButtons.render(graphics, guiLeft(), guiTop(), PracticeButtons.INSANE_X, PracticeButtons.INSANE_Y, PracticeButtons.DIFFICULTY_W, PracticeButtons.DIFFICULTY_H, PracticeButtons.INSANE_BUTTON, PracticeButtons.INSANE_BUTTON_PRESSED, PracticeTimeline.difficulty == 4);
        PracticeButtons.render(graphics, guiLeft(), guiTop(), PracticeButtons.GUIDE_X, PracticeButtons.GUIDE_Y, PracticeButtons.GUIDE_W, PracticeButtons.GUIDE_H, PracticeButtons.GUIDE_BUTTON, PracticeButtons.GUIDE_BUTTON_PRESSED, PracticeTimeline.guideMode);
        PracticeButtons.render(graphics, guiLeft(), guiTop(), PracticeButtons.LOOP_X, PracticeButtons.LOOP_Y, PracticeButtons.LOOP_W, PracticeButtons.LOOP_H, PracticeButtons.LOOP_BUTTON, PracticeButtons.LOOP_BUTTON_PRESSED, PracticeTimeline.loopMode);
        PracticeButtons.render(graphics, guiLeft(), guiTop(), PracticeButtons.START_X, PracticeButtons.START_Y, PracticeButtons.START_W, PracticeButtons.START_H, PracticeButtons.START_BUTTON, PracticeButtons.START_BUTTON_PRESSED, startHeld);
        PracticeButtons.render(graphics, guiLeft(), guiTop(), PracticeButtons.RESET_X, PracticeButtons.RESET_Y, PracticeButtons.RESET_W, PracticeButtons.RESET_H, PracticeButtons.RESET_BUTTON, PracticeButtons.RESET_PRESSED, resetHeld);
        practiceRange.render(graphics, guiLeft(), guiTop(), mouseX, mouseY);

        hotbar.render(graphics, guiLeft(), guiTop(), mouseX, mouseY);
        PracticeMessage.draw(graphics, this.font, guiLeft(), guiTop());
        PracticeStats.draw(graphics, font, guiLeft() + 169, guiTop() + 108);


    }

    private void drawTexture(GuiGraphicsExtractor graphics, Identifier texture, int xOffset, int yOffset, int width, int height) {
        int left = (this.width - 290) / 2; // THE 290 AND 208 ARE THE SIZE OF THE MENU I JUST DONT WANNA DO A VARIABLE FOR THEM BC IM A BUM
        int top = (this.height - 208) / 2;

        graphics.blit(RenderPipelines.GUI_TEXTURED, texture, left + xOffset, top + yOffset, 0, 0, width, height, width, height);
    }

    private void drawTexture(GuiGraphicsExtractor graphics, Identifier texture, int xOffset, int yOffset, int width, int height, float opacity) {
        int alpha = (int)(opacity * 255);
        int color = 0;
        if(alpha == 0) {
            return;
        } else {
            color = (alpha << 24) | 0xFFFFFF;
        }
        int left = (this.width - 290) / 2; // THE 290 AND 208 ARE THE SIZE OF THE MENU I JUST DONT WANNA DO A VARIABLE FOR THEM BC IM A BUM
        int top = (this.height - 208) / 2;

        graphics.blit(RenderPipelines.GUI_TEXTURED, texture, left + xOffset, top + yOffset, 0, 0, width, height, width, height, color);
    }

    @Override
    protected void init() {
        this.sprite = SkinSprite.create(this.minecraft.player.getSkin().body().texturePath(), "self");
        addWidget(skinSearch.build(this.font, guiLeft(), guiTop()));
    }

    private int guiLeft() {
        return (this.width - 290) / 2;
    }

    private int guiTop() {
        return (this.height - 208) / 2;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if(skinSearch.editBox.isFocused()) {
            if(event.key() == InputConstants.KEY_RETURN) {
                skinSearch.search();
                return true;
            }
            return super.keyPressed(event);
        }
        for(int i = 0; i < 9; i++) {
            if(this.minecraft.options.keyHotbarSlots[i].matches(event)) {
                hotbar.select(i);

                return true;
            }
        }
        if(event.key() == InputConstants.KEY_SPACE) {
            timeline.start();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
        hotbar.scroll(scrollY);
        return true;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if(event.button() == 0 && !timeline.isLocked() && PracticeButtons.contains(event.x(), event.y(), guiLeft(), guiTop(), SkinSearch.SEARCH_X, SkinSearch.SEARCH_Y, SkinSearch.SEARCH_W, SkinSearch.SEARCH_H)) {
            this.setFocused(skinSearch.editBox);
            skinSearch.editBox.mouseClicked(event, doubleClick);
            return true;
        } else {
            this.setFocused(null);
        }
        if (event.button() == 0 && !timeline.isLocked() && hotbar.click(event.x(), event.y(), guiLeft(), guiTop())) {
            return true;
        }
        if (event.button() == 0 && !timeline.isLocked() && PracticeButtons.contains(event.x(), event.y(), guiLeft(), guiTop(), PracticeButtons.EASY_X, PracticeButtons.EASY_Y, PracticeButtons.DIFFICULTY_W, PracticeButtons.DIFFICULTY_H)) {
            PracticeTimeline.difficulty = 1;
            timeline.rollDots();
            if(!timeline.isLocked()) {
                soundEffects(SoundEvents.UI_BUTTON_CLICK.value(), 1.0f, 1.0f, 1);
            }
            return true;
        }
        if (event.button() == 0 && !timeline.isLocked() && PracticeButtons.contains(event.x(), event.y(), guiLeft(), guiTop(), PracticeButtons.MEDIUM_X, PracticeButtons.MEDIUM_Y, PracticeButtons.DIFFICULTY_W, PracticeButtons.DIFFICULTY_H)) {
            PracticeTimeline.difficulty = 2;
            timeline.rollDots();
            if(!timeline.isLocked()) {
                soundEffects(SoundEvents.UI_BUTTON_CLICK.value(), 1.0f, 1.0f, 1);
            }
            return true;
        }
        if (event.button() == 0 && !timeline.isLocked() && PracticeButtons.contains(event.x(), event.y(), guiLeft(), guiTop(), PracticeButtons.HARD_X, PracticeButtons.HARD_Y, PracticeButtons.DIFFICULTY_W, PracticeButtons.DIFFICULTY_H)) {
            PracticeTimeline.difficulty = 3;
            timeline.rollDots();
            if(!timeline.isLocked()) {
                soundEffects(SoundEvents.UI_BUTTON_CLICK.value(), 1.0f, 1.0f, 1);
            }
            return true;
        }
        if (event.button() == 0 && !timeline.isLocked() && PracticeButtons.contains(event.x(), event.y(), guiLeft(), guiTop(), PracticeButtons.INSANE_X, PracticeButtons.INSANE_Y, PracticeButtons.DIFFICULTY_W, PracticeButtons.DIFFICULTY_H)) {
            PracticeTimeline.difficulty = 4;
            timeline.rollDots();
            if(!timeline.isLocked()) {
                soundEffects(SoundEvents.UI_BUTTON_CLICK.value(), 1.0f, 1.0f, 1);
            }
            return true;
        }
        if (event.button() == 0 && !timeline.isLocked() && PracticeButtons.contains(event.x(), event.y(), guiLeft(), guiTop(), PracticeButtons.GUIDE_X, PracticeButtons.GUIDE_Y, PracticeButtons.GUIDE_W, PracticeButtons.GUIDE_H)) {
            PracticeTimeline.guideMode = !PracticeTimeline.guideMode;
            if(!timeline.isLocked()) {
                soundEffects(SoundEvents.UI_BUTTON_CLICK.value(), 1.0f, 1.0f, 1);
            }
                return true;
        }
        if (event.button() == 0 && (PracticeTimeline.loopMode || !PracticeTimeline.startClicked) && PracticeButtons.contains(event.x(), event.y(), guiLeft(), guiTop(), PracticeButtons.LOOP_X, PracticeButtons.LOOP_Y, PracticeButtons.LOOP_W, PracticeButtons.LOOP_H)) {
            if(!timeline.isLocked()) {
                soundEffects(SoundEvents.UI_BUTTON_CLICK.value(), 1.0f, 1.0f, 1);
            }
            PracticeTimeline.loopMode = !PracticeTimeline.loopMode;
            practiceRange.resetBlink();

            return true;
        }
        if (event.button() == 0 && !timeline.isLocked() && PracticeButtons.contains(event.x(), event.y(), guiLeft(), guiTop(), PracticeButtons.RESET_X, PracticeButtons.RESET_Y, PracticeButtons.RESET_W, PracticeButtons.RESET_H)) {
            resetHeld = true;
            if(!timeline.isLocked()) {
                soundEffects(SoundEvents.UI_BUTTON_CLICK.value(), 1.0f, 1.0f, 1);
            }
            PracticeStats.reset();
            return true;
        }


            if(event.button() == 0 && !timeline.isLocked() && PracticeButtons.contains(event.x(), event.y(), guiLeft(), guiTop(), PracticeButtons.START_X, PracticeButtons.START_Y, PracticeButtons.START_W, PracticeButtons.START_H)) {
            startHeld = true;
            if(!timeline.isLocked()) {
                soundEffects(SoundEvents.UI_BUTTON_CLICK.value(), 1.0f, 1.0f, 1);
            }
            timeline.start();
            return true;
        }

        if (event.button() == 0 && !timeline.isLocked() && practiceRange.click(event.x(), event.y(), guiLeft(), guiTop())) {
            return true;
        }

        if (event.button() == 0 && PracticeTimeline.startClicked) {
            if(!timeline.isLocked()) {
                soundEffects(SoundEvents.UI_BUTTON_CLICK.value(), 1.0f, 1.0f, 1);
            }
            timeline.swing();
            handAnims.swing(hotbar.get());
            return true;
        }

        return false;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if(event.button() == 0) {
            startHeld = false;
            resetHeld = false;
            practiceRange.release();
            return true;
        }
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        timeline.tick(practiceRange, hotbar.isHoldingAxe(), hotbar.isHoldingMace());
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void removed() {
        super.removed();
        PracticeTimeline.startClicked = false;
        PracticeTimeline.loopMode = false;
        StunSlamConfig config = StunSlamConfig.HANDLER.instance();
        config.practiceDifficulty = PracticeTimeline.difficulty;
        config.practiceRange = PracticeRange.rangeState;
        config.searchText = skinSearch.editBox.getValue();
        StunSlamConfig.HANDLER.save();
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        practiceRange.drag(guiLeft(), (int)event.x());
        return true;
    }

    private static void soundEffects(SoundEvent soundEvent, float pitch, float volume, int guiVolume) {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(soundEvent, pitch, volume * guiVolume / 50f));
    }

    private void drawLayer(GuiGraphicsExtractor graphics, Identifier texture, float opacity) {
        drawTexture(graphics, texture, 10, 10, 141, 166, opacity);
    }
}
