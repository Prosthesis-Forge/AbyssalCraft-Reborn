package com.shinoow.abyssalcraft.platform.client;

import com.mojang.authlib.GameProfile;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;

import java.util.UUID;

//? if >=26.1 {
/*import net.minecraft.world.item.component.ResolvableProfile;
*///?} else {
import net.minecraft.world.level.block.entity.SkullBlockEntity;
import java.util.HashMap;
import java.util.Map;
//?}

/** The skins of players, who need not be in the game. */
public final class PlayerSkinCompat {

    private PlayerSkinCompat() {}

    /** The skin of the player, or a default one until it has been loaded. */
    public static ResourceLocation skin(UUID id, String name) {
        //? if >=26.1 {
        /*return Minecraft.getInstance().playerSkinRenderCache().getOrDefault(ResolvableProfile.createUnresolved(id))
            .playerSkin().body().texturePath();
        *///?} else {
        GameProfile profile = PROFILES.get(id);
        if (profile == null) {
            profile = new GameProfile(id, name);
            PROFILES.put(id, profile);
            load(profile);
        }
        return Minecraft.getInstance().getSkinManager()
            ./*? if >=1.21 {*//*getInsecureSkin(profile).texture()*//*?} else {*/getInsecureSkinLocation(profile)/*?}*/;
        //?}
    }

    //? if <26.1 {
    /** Only the profiles in here know their skins, once they have been loaded. */
    private static final Map<UUID, GameProfile> PROFILES = new HashMap<>();

    private static void load(GameProfile profile) {
        //? if >=1.21 {
        /*SkullBlockEntity.fetchGameProfile(profile.getId()).thenAcceptAsync(
            loaded -> loaded.ifPresent(full -> PROFILES.put(profile.getId(), full)), Minecraft.getInstance());
        *///?} else {
        SkullBlockEntity.updateGameprofile(profile, full -> PROFILES.put(profile.getId(), full));
        //?}
    }
    //?}
}
