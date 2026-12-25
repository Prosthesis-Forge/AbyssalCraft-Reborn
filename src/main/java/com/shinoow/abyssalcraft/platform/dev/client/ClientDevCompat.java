package com.shinoow.abyssalcraft.platform.dev.client;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.shinoow.abyssalcraft.platform.client.Canvas;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPreset;

/** What the development tools need from the client. */
public final class ClientDevCompat {

    private ClientDevCompat() {}

    /** Creates a creative world and joins it. */
    public static void createWorld(String name, ResourceKey<WorldPreset> preset) {
        Minecraft minecraft = Minecraft.getInstance();
        LevelSettings settings = new LevelSettings(name, GameType.CREATIVE, false, Difficulty.NORMAL, true,
            new GameRules(), WorldDataConfiguration.DEFAULT);
        minecraft.createWorldOpenFlows().createFreshLevel(name, settings, new WorldOptions(0L, true, false),
            registries -> registries.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(preset)
                .value().createWorldDimensions()/*? if >=1.21 {*//*, minecraft.screen*//*?}*/);
    }

    /** Saves what is on the screen among the screenshots. */
    public static void savePicture(String name) {
        Minecraft minecraft = Minecraft.getInstance();
        Screenshot.grab(minecraft.gameDirectory, name,
            minecraft./*? if >=26.4 {*//*gameRenderer.mainRenderTarget()*//*?} else {*/getMainRenderTarget()/*?}*//*? if >=26.1 {*//*, 1*//*?}*/, message -> {});
    }

    /** Draws an entity on a screen with its feet at the given place. */
    public static void draw(Canvas canvas, Entity entity, int x, int y, float pixelsPerBlock, float pitch) {
        GuiGraphics graphics = canvas.graphics();
        PoseStack poseStack = graphics.pose();
        poseStack.pushPose();
        poseStack.translate(x, y, 500.0F);
        // The light for entities on screens expects mirrored normals from 1.21 on, and the usual ones before.
        //? if >=1.21 {
        /*poseStack.scale(pixelsPerBlock, pixelsPerBlock, -pixelsPerBlock);
        *///?} else {
        poseStack.last().pose().scale(pixelsPerBlock, pixelsPerBlock, -pixelsPerBlock);
        //?}
        poseStack.mulPose(Axis.ZP.rotationDegrees(180.0F));
        poseStack.mulPose(Axis.XP.rotationDegrees(pitch));
        Lighting.setupForEntityInInventory();
        EntityRenderDispatcher dispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
        dispatcher.setRenderShadow(false);
        dispatcher.render(entity, 0.0D, 0.0D, 0.0D, 0.0F, 1.0F, poseStack, graphics.bufferSource(),
            LightTexture.FULL_BRIGHT);
        graphics.flush();
        dispatcher.setRenderShadow(true);
        poseStack.popPose();
        Lighting.setupFor3DItems();
    }
}
