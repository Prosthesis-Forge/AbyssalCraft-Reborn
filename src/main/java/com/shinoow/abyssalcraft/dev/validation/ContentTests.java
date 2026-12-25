package com.shinoow.abyssalcraft.dev.validation;

import com.shinoow.abyssalcraft.dev.validation.world.WorldgenInvariant;
import net.minecraft.core.HolderLookup;

/** Every test that needs the registered content, but no world. */
public final class ContentTests {

    private ContentTests() {}

    public static void run(HolderLookup.Provider registries) {
        WorldgenInvariant.validate();
        ContentSelfTest.run();
        MachineSelfTest.run(registries);
        MenuHostSelfTest.run(registries);
        StateTransformerSelfTest.run(registries);
        RendingPedestalSelfTest.run(registries);
        BookOfManyFacesSelfTest.run();
        KnowledgeSystemSelfTest.run();
        PortalSelfTest.run();
        RitualAltarSyncSelfTest.run();
        RitualPedestalSyncSelfTest.run();
        RitualSelfTest.run();
        SpellSelfTest.run();
        EnchantmentSelfTest.run();
        ResurrectionMatrixSelfTest.run();
        EntityBehaviorSelfTest.run();
        NetworkSelfTest.run();
        ACPluginSelfTest.run();
        ConfigSelfTest.run();
    }
}
