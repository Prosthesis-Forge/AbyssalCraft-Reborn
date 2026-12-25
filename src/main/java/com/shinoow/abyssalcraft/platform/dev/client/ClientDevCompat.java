package com.shinoow.abyssalcraft.platform.dev.client;

import com.shinoow.abyssalcraft.platform.client.Canvas;
import com.shinoow.abyssalcraft.platform.client.ScreenCompat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPreset;

//? if >=26.1 {
/*import net.minecraft.client.renderer.entity.state.EntityRenderState;
import org.joml.Quaternionf;
import org.joml.Vector3f;
*///?} else {
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.level.GameRules;
//?}

/** What the development tools need from the client. */
public final class ClientDevCompat {

    private ClientDevCompat() {}

    /** Creates a creative world and joins it. */
    public static void createWorld(String name, ResourceKey<WorldPreset> preset) {
        Minecraft minecraft = Minecraft.getInstance();
        //? if >=26.1 {
        /*LevelSettings settings = new LevelSettings(name, GameType.CREATIVE,
            new LevelSettings.DifficultySettings(Difficulty.NORMAL, false, false), true, WorldDataConfiguration.DEFAULT);
        *///?} else {
        LevelSettings settings = new LevelSettings(name, GameType.CREATIVE, false, Difficulty.NORMAL, true,
            new GameRules(), WorldDataConfiguration.DEFAULT);
        //?}
        minecraft.createWorldOpenFlows().createFreshLevel(name, settings, new WorldOptions(0L, true, false),
            registries -> registries.lookup(Registries.WORLD_PRESET).orElseThrow().getOrThrow(preset)
                .value().createWorldDimensions()/*? if >=1.21 {*//*, ScreenCompat.current()*//*?}*/);
    }

    /** Takes the hotbar and the hand out of the picture. */
    public static void hideHud() {
        //? if >=26.4 {
        /*if (!Minecraft.getInstance().gui.hud.isHidden()) Minecraft.getInstance().gui.hud.toggle();
        *///?} else {
        Minecraft.getInstance().options.hideGui = true;
        //?}
    }

    /** Saves what is on the screen among the screenshots. */
    public static void savePicture(String name) {
        Minecraft minecraft = Minecraft.getInstance();
        Screenshot.grab(minecraft.gameDirectory, name,
            minecraft./*? if >=26.4 {*//*gameRenderer.mainRenderTarget()*//*?} else {*/getMainRenderTarget()/*?}*//*? if >=26.1 {*//*, 1*//*?}*/, message -> {});
    }

    /** Draws an entity on a screen with its feet at the given place. */
    public static void draw(Canvas canvas, Entity entity, int x, int y, float pixelsPerBlock, float pitch) {
        //? if >=26.1 {
        /*EntityRenderState state = Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(entity).createRenderState(entity, 1.0F);
        state.shadowPieces.clear();
        int reach = Math.round(pixelsPerBlock * 2.0F * Math.max(entity.getBbHeight(), entity.getBbWidth()));
        Quaternionf turn = new Quaternionf().rotateZ((float) Math.PI).rotateX((float) Math.toRadians(pitch));
        canvas.graphics().entity(state, pixelsPerBlock, new Vector3f(), turn, null, x - reach, y - reach, x + reach, y + reach);
        *///?} else {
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
        //?}
    }
}
