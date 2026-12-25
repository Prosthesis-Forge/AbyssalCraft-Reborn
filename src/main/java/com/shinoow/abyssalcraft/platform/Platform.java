package com.shinoow.abyssalcraft.platform;

//? if forge {
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.loading.FMLEnvironment;
//?} else {
/*import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLEnvironment;
*///?}

/** What the mod is running on. */
public final class Platform {

    /** Whether Patchouli has a release for this version. Where it has none, all packages called {@code patchouli} are left out. */
    public static final boolean HAS_PATCHOULI = /*? if >=26.4 {*//*false*//*?} else {*/true/*?}*/;

    private Platform() {}

    /**
     * Whether this is a game client, with or without an integrated server, and not a dedicated server. Code that
     * names a client class outside a client package must be inside an {@code if} with this condition.
     */
    public static boolean isPhysicalClient() {
        return FMLEnvironment./*? if >=26.1 {*//*getDist()*//*?} else {*/dist/*?}*/.isClient();
    }

    public static boolean isModLoaded(String modId) {
        return ModList.get().isLoaded(modId);
    }
}
