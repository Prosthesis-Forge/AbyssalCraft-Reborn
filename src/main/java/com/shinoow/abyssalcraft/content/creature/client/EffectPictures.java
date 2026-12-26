package com.shinoow.abyssalcraft.content.creature.client;

import com.google.common.base.Suppliers;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.shinoow.abyssalcraft.content.creature.client.look.ChagarothEffects;
import com.shinoow.abyssalcraft.content.creature.client.look.DreadTentacle;
import com.shinoow.abyssalcraft.content.creature.misc.BlackHole;
import com.shinoow.abyssalcraft.content.creature.misc.DimensionPortal;
import com.shinoow.abyssalcraft.content.creature.misc.Implosion;
import com.shinoow.abyssalcraft.content.creature.misc.MiscEntities;
import com.shinoow.abyssalcraft.content.creature.misc.Omen;
import com.shinoow.abyssalcraft.content.creature.misc.PrimedODB;
import com.shinoow.abyssalcraft.content.creature.misc.Quake;
import com.shinoow.abyssalcraft.content.creature.projectile.GateShard;
import com.shinoow.abyssalcraft.content.creature.projectile.ProjectileEntities;
import com.shinoow.abyssalcraft.core.client.ClientColors;
import com.shinoow.abyssalcraft.core.world.DimensionData;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.client.EntityRendererCompat;
import com.shinoow.abyssalcraft.platform.client.Picture;
import com.shinoow.abyssalcraft.platform.client.ShaderCompat;
import com.shinoow.abyssalcraft.platform.client.VanillaSkins;
import com.shinoow.abyssalcraft.platform.client.WorldCanvas;
import net.minecraft.client.renderer.entity.ItemEntityRenderer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.Vec3;

import java.util.function.Supplier;

/** What portals, black holes, bombs, projectiles and other entities look like that are no creatures. */
public final class EffectPictures {

    private static final ResourceLocation BLACK_HOLE = ACRef.id("textures/model/black_hole.png");
    private static final ResourceLocation OMEN = ACRef.id("textures/model/omen.png");
    private static final ResourceLocation GATE_SHARD = ACRef.id("textures/model/gate_shard.png");
    private static final ResourceLocation PORTAL = ACRef.id("textures/model/portal.png");
    /** Large effects grow to their full size within this many ticks. */
    private static final float APPEARING = 30.0F;
    private static final float TENTACLE_SCALE = 2.4F;
    private static final float ABOVE_GROUND = 0.04F;
    /** The width in blocks of a black hole with its disc. */
    private static final float BLACK_HOLE_SIZE = 6.0F;
    /** The colour of what J'zahar does, and how much of the picture of an omen its circle takes up. */
    private static final int JZAHAR = 0x9A5CF0;
    private static final float OMEN_FRONT = 0.88F;
    /** How far behind its front the ring of an earthquake glows, in blocks. */
    private static final float QUAKE_TAIL = 2.5F;
    /** The ticks in which the gate of a shard closes again, and its size in blocks. */
    private static final float GATE_CLOSING = 10.0F;
    private static final float GATE_SIZE = 1.1F;

    private EffectPictures() {}

    public static void register(EntityRendererCompat.Renderers renderers) {
        renderers.picture(MiscEntities.BLACK_HOLE.get(), 0.0F, EffectPictures::blackHole);
        renderers.picture(MiscEntities.IMPLOSION.get(), 0.0F, EffectPictures::implosion);
        renderers.picture(MiscEntities.OMEN.get(), 0.0F, EffectPictures::omen);
        renderers.picture(MiscEntities.QUAKE.get(), 0.0F, EffectPictures::quake);
        renderers.picture(MiscEntities.CHAGAROTH_TENTACLE.get(), 0.0F, ChagarothEffects::tentacle);
        renderers.picture(MiscEntities.PLAGUE_FOG.get(), 0.0F, ChagarothEffects::fog);
        renderers.picture(MiscEntities.PORTAL.get(), 0.0F, EffectPictures::portal);
        renderers.picture(MiscEntities.SINGLE_PORTAL.get(), 0.0F, EffectPictures::portal);
        renderers.picture(MiscEntities.POWERSTONE_TRACKER.get(), 0.0F, flat("powerstone_tracker", 0.5F));
        renderers.picture(MiscEntities.COMPASS_TENTACLE.get(), 0.25F, (tentacle, partialTick, canvas) -> {
            canvas.pose().mulPose(Axis.YP.rotationDegrees(-tentacle.getYRot()));
            canvas.pose().scale(TENTACLE_SCALE, TENTACLE_SCALE, TENTACLE_SCALE);
            DreadTentacle.COMPASS.draw(canvas, tentacle, partialTick);
        });
        renderers.register(MiscEntities.SPIRIT_ITEM.get(), ItemEntityRenderer::new);
        renderers.register(MiscEntities.GATEKEEPER_ESSENCE.get(), ItemEntityRenderer::new);
        renderers.register(ProjectileEntities.CORALIUM_ARROW.get(), VanillaSkins.arrow(ACRef.id("textures/model/corarrow.png")));
        renderers.picture(ProjectileEntities.ACID_PROJECTILE.get(), 0.0F, flat("coralium_fireball", 0.75F));
        renderers.picture(ProjectileEntities.DREADED_CHARGE.get(), 0.0F, flat("dreaded_fireball", 2.0F));
        renderers.picture(ProjectileEntities.DREAD_SLUG.get(), 0.0F,
            thrown(BuiltInRegistries.ITEM.get(ACRef.id("dread_fragment"))));
        renderers.picture(ProjectileEntities.INK_PROJECTILE.get(), 0.0F, thrown(Items.INK_SAC));
        renderers.picture(ProjectileEntities.GATE_SHARD.get(), 0.0F, EffectPictures::gateShard);
    }

    private static float age(Entity entity, float partialTick) {
        return entity.tickCount + partialTick;
    }

    private static void toMiddle(Entity entity, WorldCanvas canvas) {
        canvas.pose().translate(0.0F, entity.getBbHeight() * 0.5F, 0.0F);
    }

    /** A texture that always faces the viewer. */
    private static Picture<Entity> flat(String texture, float size) {
        ResourceLocation id = ACRef.id("textures/model/" + texture + ".png");
        return (entity, partialTick, canvas) -> {
            toMiddle(entity, canvas);
            canvas.faceCamera();
            canvas.pose().scale(size, size, size);
            canvas.picture(id, canvas.light(), WorldCanvas.WHITE);
        };
    }

    /** An item that always faces the viewer. */
    private static Picture<Entity> thrown(Item item) {
        // Renderers are made before items know their components.
        Supplier<ItemStack> stack = Suppliers.memoize(item::getDefaultInstance);
        return (entity, partialTick, canvas) -> {
            toMiddle(entity, canvas);
            canvas.faceCamera();
            canvas.pose().scale(0.5F, 0.5F, 0.5F);
            canvas.item(stack.get(), ItemDisplayContext.GROUND, WorldCanvas.FULL_LIGHT, null, entity.level(), entity.getId());
        };
    }

    /** The block that a lit bomb was. It swells before it blows up. */
    public static Picture<PrimedODB> litBomb(Supplier<? extends Block> block) {
        return (bomb, partialTick, canvas) -> {
            float remaining = bomb.getFuse() - partialTick + 1.0F;
            float swelling = 1.0F - Mth.clamp(remaining / 10.0F, 0.0F, 1.0F);
            float scale = 1.0F + swelling * swelling * swelling * swelling * 0.3F;
            canvas.pose().translate(0.0F, 0.5F, 0.0F);
            canvas.pose().scale(scale, scale, scale);
            canvas.pose().translate(-0.5F, -0.5F, -0.5F);
            canvas.block(block.get().defaultBlockState(), bomb.getFuse() / 5 % 2 == 0);
        };
    }

    private static void blackHole(BlackHole hole, float partialTick, WorldCanvas canvas) {
        float age = age(hole, partialTick);
        toMiddle(hole, canvas);
        canvas.faceCamera();
        float size = Math.max(hole.size(partialTick), 0.05F);
        canvas.pose().pushPose();
        canvas.pose().scale(BLACK_HOLE_SIZE * size, BLACK_HOLE_SIZE * size, 1.0F);
        boolean drawn = canvas.effect(ShaderCompat.BLACK_HOLE, WorldCanvas.WHITE);
        canvas.pose().popPose();
        if (drawn) return;
        breathe(canvas.pose(), age, 4.0F * size, 1.0F);
        canvas.pose().mulPose(Axis.ZP.rotationDegrees(age * 2.0F));
        canvas.picture(BLACK_HOLE, canvas.light(), WorldCanvas.WHITE);
    }

    /** An area on the ground, or without shaders a ring in which a second one grows. */
    private static void omen(Omen omen, float partialTick, WorldCanvas canvas) {
        float filled = omen.filled(partialTick);
        canvas.pose().translate(0.0F, ABOVE_GROUND, 0.0F);
        if (canvas.ground(ShaderCompat.OMEN, Math.round(filled * 255.0F) << 24 | omen.color(), omen.radius(), squares ->
            omen.tiles().forEach(tile -> squares.add(tile.west(), tile.north(), tile.east(), tile.south(), tile.height())))) return;
        canvas.pose().mulPose(Axis.XP.rotationDegrees(-90.0F));
        for (float size : new float[] {1.0F, filled}) {
            canvas.pose().pushPose();
            canvas.pose().scale(omen.radius() * 2.0F * size, omen.radius() * 2.0F * size, 1.0F);
            canvas.picture(OMEN, WorldCanvas.FULL_LIGHT, 0xFF000000 | omen.color());
            canvas.pose().popPose();
        }
    }

    /**
     * A ring that runs over the ground: the front of an omen that is as large as the way of the ring, of which only the
     * blocks close to that front are drawn.
     */
    private static void quake(Quake quake, float partialTick, WorldCanvas canvas) {
        float front = (float) quake.front(partialTick);
        float radius = Quake.RADIUS / OMEN_FRONT;
        int filled = Math.min(Math.round(front / Quake.RADIUS * 255.0F), 255);
        canvas.pose().translate(0.0F, ABOVE_GROUND, 0.0F);
        if (canvas.ground(ShaderCompat.OMEN, filled << 24 | JZAHAR, radius, squares -> {
            for (int x = -Quake.RADIUS; x <= Quake.RADIUS; x++) {
                for (int z = -Quake.RADIUS; z <= Quake.RADIUS; z++) {
                    float distance = Mth.sqrt(x * x + z * z);
                    if (distance > front + 1.0F || distance < front - QUAKE_TAIL) continue;
                    squares.add(x - 0.5F, z - 0.5F, x + 0.5F, z + 0.5F, quake.height(x, z));
                }
            }
        })) return;
        canvas.pose().mulPose(Axis.XP.rotationDegrees(-90.0F));
        canvas.pose().scale(front * 2.0F, front * 2.0F, 1.0F);
        canvas.picture(OMEN, WorldCanvas.FULL_LIGHT, 0xFF000000 | JZAHAR);
    }

    /** A shard that points where it flies, and behind it the small gate out of which it has come. */
    private static void gateShard(GateShard shard, float partialTick, WorldCanvas canvas) {
        float age = age(shard, partialTick);
        float open = Math.min(age / GateShard.OPENING, (GateShard.OPENING + GATE_CLOSING - age) / GATE_CLOSING);
        toMiddle(shard, canvas);
        if (shard.gate() != null && open > 0.0F) {
            Vec3 behind = shard.gate().subtract(shard.getPosition(partialTick));
            canvas.pose().pushPose();
            canvas.pose().translate(behind.x, behind.y, behind.z);
            canvas.faceCamera();
            canvas.pose().scale(GATE_SIZE * open, GATE_SIZE * open, 1.0F);
            if (!canvas.effect(ShaderCompat.portal(null), 0xFF000000 | JZAHAR)) {
                canvas.picture(PORTAL, WorldCanvas.FULL_LIGHT, 0xFF000000 | JZAHAR);
            }
            canvas.pose().popPose();
        }
        Vec3 way = shard.getDeltaMovement();
        if (age < GateShard.OPENING || way.lengthSqr() < 1.0E-4D) return;
        canvas.pose().mulPose(Axis.YP.rotationDegrees((float) Mth.atan2(way.x, way.z) * Mth.RAD_TO_DEG - 90.0F));
        canvas.pose().mulPose(Axis.ZP.rotationDegrees((float) Mth.atan2(way.y, way.horizontalDistance()) * Mth.RAD_TO_DEG));
        canvas.pose().mulPose(Axis.XP.rotationDegrees(age * 12.0F));
        for (int side = 0; side < 2; side++) {
            canvas.pose().mulPose(Axis.XP.rotationDegrees(90.0F));
            canvas.picture(GATE_SHARD, WorldCanvas.FULL_LIGHT, WorldCanvas.WHITE);
        }
    }

    /** A small black hole, or without shaders three crossed pictures that turn around each other. */
    private static void implosion(Implosion implosion, float partialTick, WorldCanvas canvas) {
        float age = age(implosion, partialTick);
        float scale = 1.0F + implosion.progress(partialTick) * 2.0F;
        int color = 0xFF000000 | ClientColors.current().get("lights/implosion");
        toMiddle(implosion, canvas);
        canvas.pose().pushPose();
        canvas.faceCamera();
        canvas.pose().scale(scale * 1.5F, scale * 1.5F, 1.0F);
        boolean drawn = canvas.effect(ShaderCompat.BLACK_HOLE, color);
        canvas.pose().popPose();
        if (drawn) return;
        canvas.pose().mulPose(Axis.YP.rotationDegrees(age * 2.0F));
        for (int index = 0; index < 3; index++) {
            canvas.pose().pushPose();
            canvas.pose().mulPose(Axis.YP.rotationDegrees(index * 60.0F));
            canvas.pose().mulPose(Axis.ZP.rotationDegrees(index * 37.0F + age));
            canvas.pose().scale(scale, scale, scale);
            canvas.picture(BLACK_HOLE, WorldCanvas.FULL_LIGHT, color);
            canvas.pose().popPose();
        }
    }

    /**
     * An upright tear with a rim in the colour of the dimension behind it. Through it one sees the sky of the other side.
     * Without shaders it is a picture in this colour, to which the dimension can add another one.
     */
    private static void portal(DimensionPortal portal, float partialTick, WorldCanvas canvas) {
        float age = age(portal, partialTick);
        float scale = portal.isSingleUse() ? 1.2F * appeared(age, 45.0F) : 2.0F * appeared(age, APPEARING);
        DimensionData destination = portal.getDestination();
        toMiddle(portal, canvas);
        canvas.faceCameraUpright();
        breathe(canvas.pose(), age, scale, 1.5F);
        canvas.pose().pushPose();
        canvas.pose().scale(1.25F, 1.25F, 1.0F);
        boolean drawn = canvas.effect(ShaderCompat.portal(destination == null ? null : destination.dimension()),
            destination == null ? WorldCanvas.WHITE : destination.color());
        canvas.pose().popPose();
        if (drawn) return;
        canvas.pose().mulPose(Axis.ZP.rotationDegrees(age));
        canvas.picture(PORTAL, WorldCanvas.FULL_LIGHT, destination == null ? WorldCanvas.WHITE : destination.color());
        if (destination != null && destination.overlay().isPresent()) {
            canvas.nextLayer();
            canvas.pose().translate(0.0F, 0.0F, 0.01F);
            canvas.picture(destination.overlay().get(), WorldCanvas.FULL_LIGHT, WorldCanvas.WHITE);
        }
    }

    private static float appeared(float age, float duration) {
        return Mth.clamp(age / duration, 0.05F, 1.0F);
    }

    /** Sets the size, and makes the width and the height swing against each other. */
    private static void breathe(PoseStack pose, float age, float scale, float height) {
        float wave = Mth.sin(age / 10.0F) * 0.05F;
        pose.scale(scale * (1.0F + wave), scale * height * (1.0F - wave), scale);
    }
}
