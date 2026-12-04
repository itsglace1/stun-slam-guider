package com.glace.client;

import com.mojang.authlib.GameProfile;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.players.ProfileResolver;
import net.minecraft.util.Util;
import net.minecraft.world.entity.player.PlayerSkin;

import java.util.Optional;
import java.util.concurrent.CompletableFuture;

public class SkinSearch {
    public static final Identifier SEARCH = Identifier.fromNamespaceAndPath("stun-slam-guider", "textures/gui/buttons/search_box.png");
    public static final Identifier SEARCH_HIGHLIGHTED = Identifier.fromNamespaceAndPath("stun-slam-guider", "textures/gui/buttons/search_box_highlighted.png");

    public static final int SEARCH_W = 112;
    public static final int SEARCH_H = 18;
    public static final int SEARCH_X = 165;
    public static final int SEARCH_Y = 12;

    boolean searching = false;

    private static String nameCache;

    public EditBox editBox;
    private SkinSprite targetSprite;
    private static SkinSprite spriteCache;

    public SkinSearch() {

    }

    public EditBox build(Font font, int guiLeft, int guiTop) {

        boolean firstBuild = editBox == null;
        editBox = new EditBox(font, guiLeft + SEARCH_X + 4, guiTop + SEARCH_Y + 5, SEARCH_W - 8, 8, editBox, Component.empty());
        editBox.setMaxLength(16);
        editBox.setBordered(false);
        if (firstBuild) {
            editBox.setValue(StunSlamConfig.HANDLER.instance().searchText);
            if(spriteCache != null && nameCache.equalsIgnoreCase(editBox.getValue())) {
                targetSprite = spriteCache;
            } else if(!editBox.getValue().isEmpty()) {
                search();
            }
        }
        if(targetSprite == null) {
            this.targetSprite = SkinSprite.create(SkinSprite.VIRTUE, "target");
        }
        return editBox;
    }

    public void render(GuiGraphicsExtractor graphics, int guiLeft, int guiTop, int mouseX, int mouseY, float tick) {
        if (editBox.isFocused()) {
            graphics.blit(RenderPipelines.GUI_TEXTURED, SEARCH_HIGHLIGHTED, guiLeft + SEARCH_X, guiTop + SEARCH_Y, 0, 0, SEARCH_W, SEARCH_H, SEARCH_W, SEARCH_H);
        } else {
            graphics.blit(RenderPipelines.GUI_TEXTURED, SEARCH, guiLeft + SEARCH_X, guiTop + SEARCH_Y, 0, 0, SEARCH_W, SEARCH_H, SEARCH_W, SEARCH_H);
        }
        editBox.extractRenderState(graphics, mouseX, mouseY, tick);

    }

    public void search() {

        if (!editBox.getValue().isEmpty() && (!editBox.getValue().matches("[A-Za-z0-9_]+") || editBox.getValue().length() < 3)) {
            SkinSprite.warn("toast.stun-slam-guider.invalid_name");
            editBox.setValue("");
            return;
        } else if (searching && !editBox.getValue().isEmpty()) {
            SkinSprite.warn("toast.stun-slam-guider.already_searching");
            return;
        } else if (!editBox.getValue().isEmpty()) {
            String name = editBox.getValue();
            searching = true;
            ProfileResolver profileResolver = Minecraft.getInstance().services().profileResolver();

            CompletableFuture.supplyAsync(() -> profileResolver.fetchByName(name), Util.backgroundExecutor().forName(name)).<Optional<PlayerSkin>>thenCompose((result) -> {
                if(result.isEmpty()) {
                    return CompletableFuture.<Optional<PlayerSkin>>completedFuture(Optional.empty());
                } else {
                    return Minecraft.getInstance().getSkinManager().get(result.get());
                }
            }).whenComplete((result, error) -> {
                Minecraft.getInstance().execute(() -> {
                    searching = false;
                    if(error != null || result.isEmpty()) {
                        SkinSprite.warn("toast.stun-slam-guider.player_not_found");
                    } else {
                        SkinSprite skin = SkinSprite.create(result.get().body().texturePath(), "target");
                        if(skin != null) {
                            targetSprite = skin;
                            nameCache = name;
                            spriteCache = skin;
                        }
                    }
                });
            });

        } else {
            if(searching) {
                SkinSprite.warn("toast.stun-slam-guider.already_searching");
                return;
            }
            this.targetSprite = SkinSprite.create(SkinSprite.VIRTUE, "target");
            nameCache = null;
            spriteCache = null;
        }
    }
    public void drawTarget(GuiGraphicsExtractor graphics, int x, int y, float deathAngle, float lift, int color, float armAngle, Identifier tool) {
        if(targetSprite != null) {
            targetSprite.drawParts(graphics, x, y, 1, armAngle, tool, false, deathAngle, lift, color);
        }
    }
}
