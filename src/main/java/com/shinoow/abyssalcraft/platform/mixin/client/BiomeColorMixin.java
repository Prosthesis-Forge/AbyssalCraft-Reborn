package com.shinoow.abyssalcraft.platform.mixin.client;

import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.shinoow.abyssalcraft.core.client.BiomeColors;
import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.core.client.ClientColors;
import com.shinoow.abyssalcraft.platform.data.RegistryCompat;

/**
 * Gives the mod's biomes the colours of the resource packs. The game asks for them many times for every block it draws,
 * from several threads, so each biome remembers its colours until the packs change.
 */
@Mixin(Biome.class)
public abstract class BiomeColorMixin {

    @Unique
    private static final BiomeColors abyssalcraft$UNKNOWN = BiomeColors.of(null, null);

    @Unique
    private volatile BiomeColors abyssalcraft$colors;

    @Inject(method = "getGrassColor", at = @At("HEAD"), cancellable = true)
    private void abyssalcraft$grass(double x, double z, CallbackInfoReturnable<Integer> callback) {
        abyssalcraft$replace(callback, abyssalcraft$colors().grass());
    }

    @Inject(method = "getFoliageColor", at = @At("HEAD"), cancellable = true)
    private void abyssalcraft$foliage(CallbackInfoReturnable<Integer> callback) {
        abyssalcraft$replace(callback, abyssalcraft$colors().foliage());
    }

    @Inject(method = "getWaterColor", at = @At("HEAD"), cancellable = true)
    private void abyssalcraft$water(CallbackInfoReturnable<Integer> callback) {
        abyssalcraft$replace(callback, abyssalcraft$colors().water());
    }

    @Inject(method = "getSkyColor", at = @At("HEAD"), cancellable = true)
    private void abyssalcraft$sky(CallbackInfoReturnable<Integer> callback) {
        abyssalcraft$replace(callback, abyssalcraft$colors().sky());
    }

    @Unique
    private static void abyssalcraft$replace(CallbackInfoReturnable<Integer> callback, int color) {
        if (color != ClientColors.NONE) callback.setReturnValue(color);
    }

    @Unique
    private BiomeColors abyssalcraft$colors() {
        ClientColors source = ClientColors.current();
        BiomeColors colors = abyssalcraft$colors;
        if (colors != null && colors.source() == source) return colors;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) return abyssalcraft$UNKNOWN;
        ResourceLocation id = RegistryCompat.registry(minecraft.level, Registries.BIOME).getKey((Biome) (Object) this);
        colors = BiomeColors.of(source, id != null && id.getNamespace().equals(ModInfo.MOD_ID) ? id.getPath() : null);
        abyssalcraft$colors = colors;
        return colors;
    }
}
