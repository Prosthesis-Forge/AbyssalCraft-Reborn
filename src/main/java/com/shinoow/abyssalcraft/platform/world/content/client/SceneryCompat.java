package com.shinoow.abyssalcraft.platform.world.content.client;

import com.shinoow.abyssalcraft.platform.client.ShaderCompat;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

import java.util.Map;

//? if >=26.4 {
/*import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.pipeline.CompiledRenderPipeline;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import net.minecraft.client.renderer.SkyRenderer;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.texture.TextureHandle;
import net.neoforged.neoforge.client.event.ExtractLevelRenderStateEvent;
import net.neoforged.neoforge.client.registries.NeoForgeClientRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;
*///?} else if >=26.1 {
/*import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.RenderPass;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.neoforged.neoforge.client.event.RegisterCustomEnvironmentEffectRendererEvent;
import java.util.OptionalDouble;
import java.util.OptionalInt;
*///?}

//? if forge {
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraftforge.client.event.RegisterDimensionSpecialEffectsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
//?} else {
/*import net.neoforged.bus.api.IEventBus;
*///?}

//? if neoforge && <26.1 {
/*import net.neoforged.neoforge.client.event.RegisterDimensionSpecialEffectsEvent;
*///?}

//? if >=26.1 {
/*import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.EventBuses;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.client.renderer.state.level.SkyRenderState;
import net.minecraft.world.level.material.FogType;
import net.neoforged.neoforge.client.CustomSkyboxRenderer;
import net.neoforged.neoforge.client.event.ViewportEvent;
import org.joml.Matrix4fc;
*///?} else {
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexBuffer;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.world.phys.Vec3;
//?}

/**
 * Gives dimensions a fog and a sky of their own instead of the sun, moon and stars: a cube around the viewer, which a shader
 * program or else a tinted picture covers.
 */
public final class SceneryCompat {

    /** The fog and the sky of a dimension. The game asks for them every frame. */
    public interface Scenery {

        /** The dimension whose program draws the sky, see {@link ShaderCompat}. */
        String skyProgram();

        /** How bright the program draws, from 0 to 1. */
        float light();

        /** The picture on all six sides of the sky, if no program can draw it. */
        ResourceLocation skyTexture();

        /** The tint of the sky. */
        Vector3f skyColor();

        Vector3f fogColor(Vector3f biomeFog);

        /** Whether the fog begins close to the player and hides everything beyond half the view. */
        boolean thickFog();
    }

    private static final float FAR = 100.0F;
    /** How often the picture repeats on a side. */
    private static final float REPEATS = 16.0F;

    private SceneryCompat() {}

    /** Builds the six sides of the cube. */
    private static void build(BufferBuilder buffer, Matrix4f view) {
        float quarter = (float) Math.PI / 2.0F;
        for (int number = 0; number < 6; number++) {
            Matrix4f side = new Matrix4f(view);
            if (number < 4) side.rotateX(number * quarter);
            else side.rotateZ(number == 4 ? quarter : -quarter);
            corner(buffer, side, -FAR, -FAR, 0.0F, 0.0F);
            corner(buffer, side, -FAR, FAR, 0.0F, REPEATS);
            corner(buffer, side, FAR, FAR, REPEATS, REPEATS);
            corner(buffer, side, FAR, -FAR, REPEATS, 0.0F);
        }
    }

    private static void corner(BufferBuilder buffer, Matrix4f side, float x, float z, float u, float v) {
        //? if >=1.21 {
        /*buffer.addVertex(side, x, -FAR, z).setUv(u, v).setColor(0xFFFFFFFF);
        *///?} else {
        buffer.vertex(side, x, -FAR, z).uv(u, v).color(0xFFFFFFFF).endVertex();
        //?}
    }

    //? if >=26.1 {
    /*/^* Takes the scenery of dimension types, which name it as their custom skybox. ^/
    public static void attach(IEventBus modBus, Map<ResourceLocation, Scenery> sceneries) {
        /^? if >=26.4 {^/
        /^modBus.addListener((RegisterEvent event) -> event.register(NeoForgeClientRegistries.Keys.CUSTOM_SKYBOX_RENDERER, registry ->
            sceneries.forEach((dimensionType, scenery) -> registry.register(dimensionType, new Sky(scenery)))));
        EventBuses.game().addListener((ExtractLevelRenderStateEvent event) -> {
            if (event.getRenderState().customSkyboxRenderer instanceof Sky sky) sky.prepare();
        });
        ^//^?} else {^/
        modBus.addListener((RegisterCustomEnvironmentEffectRendererEvent event) ->
            sceneries.forEach((dimensionType, scenery) -> event.registerSkyboxRenderer(dimensionType, new Sky(scenery))));
        /^?}^/
        EventBuses.game().addListener((ViewportEvent.ComputeFogColor event) -> {
            Scenery scenery = around(event, sceneries);
            if (scenery == null) return;
            Vector3f color = scenery.fogColor(new Vector3f(event.getRed(), event.getGreen(), event.getBlue()));
            event.setRed(color.x);
            event.setGreen(color.y);
            event.setBlue(color.z);
        });
        EventBuses.game().addListener((ViewportEvent.RenderFog event) -> {
            Scenery scenery = around(event, sceneries);
            if (scenery == null || !scenery.thickFog()) return;
            float view = event.getFogData().renderDistanceEnd;
            // Blindness may have brought the fog closer than this.
            event.setNearPlaneDistance(Math.min(event.getNearPlaneDistance(), view * 0.05F));
            event.setFarPlaneDistance(Math.min(event.getFarPlaneDistance(), Math.min(view, 192.0F) * 0.5F));
        });
    }

    /^* The scenery that the camera sees, or none inside a fluid. ^/
    private static Scenery around(ViewportEvent event, Map<ResourceLocation, Scenery> sceneries) {
        if (event.getCamera()./^? if >=26.4 {^//^getFogType^//^?} else {^/getFluidInCamera/^?}^/() != FogType.NONE) return null;
        return Minecraft.getInstance().level.dimensionTypeRegistration().unwrapKey()
            .map(key -> sceneries.get(ACRef.of(key))).orElse(null);
    }

    private static final class Sky implements CustomSkyboxRenderer {

        private static final int INDICES = 6 * 6;
        /^* The same cube for all dimensions. ^/
        private static GpuBuffer cube;

        private final Scenery scenery;

        private Sky(Scenery scenery) {
            this.scenery = scenery;
        }

        private static GpuBuffer cube() {
            if (cube != null) return cube;
            VertexFormat format = DefaultVertexFormat.POSITION_TEX_COLOR;
            try (ByteBufferBuilder bytes = ByteBufferBuilder.exactlySized(6 * 4 * format.getVertexSize())) {
                BufferBuilder buffer = new BufferBuilder(bytes, /^? if >=26.4 {^//^PrimitiveTopology^//^?} else {^/VertexFormat.Mode/^?}^/.QUADS, format);
                build(buffer, new Matrix4f());
                try (MeshData mesh = buffer.buildOrThrow()) {
                    cube = RenderSystem.getDevice().createBuffer(() -> "AbyssalCraft sky", GpuBuffer.USAGE_VERTEX, mesh.vertexBuffer());
                }
            }
            return cube;
        }

        /^? if >=26.4 {^/
        /^private TextureHandle texture;

        // Nothing may be loaded any more once the sky is being drawn.
        private void prepare() {
            texture = Minecraft.getInstance().getTextureManager().getTexture(scenery.skyTexture());
            cube();
        }

        @Override
        public boolean renderSky(RenderPass pass, LevelRenderState level, SkyRenderState sky, Matrix4fc view) {
            RenderSystem.AutoStorageIndexBuffer indices = RenderSystem.getSequentialBuffer(PrimitiveTopology.QUADS);
            GpuBuffer indexBuffer = indices.getBuffer(INDICES);
            CompiledRenderPipeline program = ShaderCompat.sky(scenery.skyProgram(), pass);
            pass.setPipeline(program != null ? program : RenderSystem.getCompiledPipeline(
                RenderPipelines.sky(new RenderPipelines.SkyParameters(SkyRenderer.SkyElement.END_SKY)), pass.activeSubpass()));
            RenderSystem.bindDefaultUniforms(pass);
            pass.setUniform("DynamicTransforms", transforms(view, program != null));
            if (program == null) pass.setUniform("Sampler0", texture.textureView(), texture.sampler());
            pass.setVertexBuffer(0, cube().slice());
            pass.setIndexBuffer(indexBuffer, indices.type());
            pass.drawIndexed(INDICES, 1, 0, 0, 0);
            return true;
        }
        ^//^?} else {^/
        @Override
        public boolean renderSky(LevelRenderState level, SkyRenderState sky, Matrix4fc view, Runnable setupFog) {
            RenderPipeline program = ShaderCompat.sky(scenery.skyProgram());
            GpuBufferSlice transforms = transforms(view, program != null);
            RenderSystem.AutoStorageIndexBuffer indices = RenderSystem.getSequentialBuffer(VertexFormat.Mode.QUADS);
            GpuBuffer indexBuffer = indices.getBuffer(INDICES);
            GpuBuffer vertices = cube();
            AbstractTexture texture = Minecraft.getInstance().getTextureManager().getTexture(scenery.skyTexture());
            var screen = Minecraft.getInstance().getMainRenderTarget();
            try (RenderPass pass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(() -> "AbyssalCraft sky",
                    screen.getColorTextureView(), OptionalInt.empty(), screen.getDepthTextureView(), OptionalDouble.empty())) {
                pass.setPipeline(program != null ? program : RenderPipelines.END_SKY);
                RenderSystem.bindDefaultUniforms(pass);
                pass.setUniform("DynamicTransforms", transforms);
                if (program == null) pass.bindTexture("Sampler0", texture.getTextureView(), texture.getSampler());
                pass.setVertexBuffer(0, vertices);
                pass.setIndexBuffer(indexBuffer, indices.type());
                pass.drawIndexed(0, 0, INDICES, 1);
            }
            return true;
        }
        /^?}^/

        /^* The view and the tint of the sky. A program has colours of its own. ^/
        private GpuBufferSlice transforms(Matrix4fc view, boolean byProgram) {
            Vector3f color = byProgram ? new Vector3f(scenery.light()) : scenery.skyColor();
            return RenderSystem.getDynamicUniforms().writeTransform(new Matrix4f(view),
                new Vector4f(color, 1.0F), new Vector3f(), new Matrix4f());
        }
    }
    *///?} else {
    /** Takes the scenery of dimension types, which name it as their effects. */
    public static void attach(IEventBus modBus, Map<ResourceLocation, Scenery> sceneries) {
        ShaderCompat.attach(modBus);
        modBus.addListener((RegisterDimensionSpecialEffectsEvent event) ->
            sceneries.forEach((dimensionType, scenery) -> event.register(dimensionType, new Effects(scenery))));
    }

    private static final class Effects extends DimensionSpecialEffects {

        /** The same cube for all programs. */
        private static VertexBuffer cube;

        private final Scenery scenery;

        private Effects(Scenery scenery) {
            super(Float.NaN, false, SkyType.NONE, false, false);
            this.scenery = scenery;
        }

        @Override
        public Vec3 getBrightnessDependentFogColor(Vec3 biomeFog, float sunHeight) {
            return new Vec3(scenery.fogColor(biomeFog.toVector3f()));
        }

        @Override
        public boolean isFoggyAt(int x, int y) {
            return scenery.thickFog();
        }

        //? if forge {
        @Override
        public boolean renderSky(ClientLevel level, int ticks, float partialTick, PoseStack pose, Camera camera,
                                 Matrix4f projection, boolean isFoggy, Runnable setupFog) {
            return drawSky(pose.last().pose(), setupFog);
        }
        //?} else {
        /*@Override
        public boolean renderSky(ClientLevel level, int ticks, float partialTick, Matrix4f view, Camera camera,
                                 Matrix4f projection, boolean isFoggy, Runnable setupFog) {
            return drawSky(view, setupFog);
        }
        *///?}

        private boolean drawSky(Matrix4f view, Runnable setupFog) {
            setupFog.run();
            ShaderInstance program = ShaderCompat.sky(scenery.skyProgram());
            if (program == null) drawPicture(view);
            else drawProgram(view, program);
            return true;
        }

        private void drawProgram(Matrix4f view, ShaderInstance program) {
            float light = scenery.light();
            RenderSystem.disableBlend();
            RenderSystem.depthMask(false);
            RenderSystem.setShaderColor(light, light, light, 1.0F);
            if (cube == null) {
                cube = new VertexBuffer(VertexBuffer.Usage.STATIC);
                cube.bind();
                BufferBuilder buffer = begin();
                build(buffer, new Matrix4f());
                cube.upload(buffer./*? if >=1.21 {*//*buildOrThrow*//*?} else {*/end/*?}*/());
            }
            cube.bind();
            cube.drawWithShader(view, RenderSystem.getProjectionMatrix(), program);
            VertexBuffer.unbind();
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            RenderSystem.depthMask(true);
        }

        private static BufferBuilder begin() {
            //? if >=1.21 {
            /*return Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
            *///?} else {
            BufferBuilder buffer = Tesselator.getInstance().getBuilder();
            buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
            return buffer;
            //?}
        }

        private void drawPicture(Matrix4f view) {
            Vector3f color = scenery.skyColor();
            BufferBuilder buffer = begin();
            build(buffer, view);
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.depthMask(false);
            RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
            RenderSystem.setShaderTexture(0, scenery.skyTexture());
            RenderSystem.setShaderColor(color.x, color.y, color.z, 1.0F);
            BufferUploader.drawWithShader(buffer./*? if >=1.21 {*//*buildOrThrow*//*?} else {*/end/*?}*/());
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            RenderSystem.depthMask(true);
            RenderSystem.disableBlend();
        }
    }
    //?}
}
