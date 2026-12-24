package com.shinoow.abyssalcraft.dev.data;

import net.minecraft.core.HolderLookup;

import com.shinoow.abyssalcraft.content.creature.mob.EntityCatalogInvariant;
import com.shinoow.abyssalcraft.dev.command.CommandSelfTest;
import com.shinoow.abyssalcraft.dev.data.client.ClientColorsSelfTest;
import com.shinoow.abyssalcraft.dev.data.client.JEIHeadlessAudit;
import com.shinoow.abyssalcraft.dev.validation.ACPluginSelfTest;
import com.shinoow.abyssalcraft.dev.validation.BookOfManyFacesSelfTest;
import com.shinoow.abyssalcraft.dev.validation.ConfigSelfTest;
import com.shinoow.abyssalcraft.dev.validation.ContentSelfTest;
import com.shinoow.abyssalcraft.dev.validation.EnchantmentSelfTest;
import com.shinoow.abyssalcraft.dev.validation.EnergyGuiSelfTest;
import com.shinoow.abyssalcraft.dev.validation.EnergySelfTest;
import com.shinoow.abyssalcraft.dev.validation.EntityBehaviorSelfTest;
import com.shinoow.abyssalcraft.dev.validation.KnowledgeSystemSelfTest;
import com.shinoow.abyssalcraft.dev.validation.MachineSelfTest;
import com.shinoow.abyssalcraft.dev.validation.MenuHostSelfTest;
import com.shinoow.abyssalcraft.dev.validation.NetworkSelfTest;
import com.shinoow.abyssalcraft.dev.validation.PortalSelfTest;
import com.shinoow.abyssalcraft.dev.validation.RendingPedestalSelfTest;
import com.shinoow.abyssalcraft.dev.validation.ResurrectionMatrixSelfTest;
import com.shinoow.abyssalcraft.dev.validation.RitualAltarSyncSelfTest;
import com.shinoow.abyssalcraft.dev.validation.RitualManifestSelfTest;
import com.shinoow.abyssalcraft.dev.validation.RitualPedestalSyncSelfTest;
import com.shinoow.abyssalcraft.dev.validation.SpellManifestSelfTest;
import com.shinoow.abyssalcraft.dev.validation.StateTransformerSelfTest;
import com.shinoow.abyssalcraft.dev.validation.world.StructureContentSelfTest;
import com.shinoow.abyssalcraft.dev.validation.world.WorldgenInvariant;
import com.shinoow.abyssalcraft.platform.Platform;
import com.shinoow.abyssalcraft.platform.datagen.Datagen;

/** Tests the content once it is registered, and the data files once they are written. */
public final class SelfTests {

    private SelfTests() {}

    /** Adds the tests to the data run, after every generator. */
    public static void register() {
        Datagen.add("Content tests", sink -> content(sink.registries()));
        Datagen.add("Resource checks", sink -> resources(new ResourceFiles(sink.output())));
    }

    private static void content(HolderLookup.Provider registries) {
        EntityCatalogInvariant.validate();
        WorldgenInvariant.validate();
        StructureContentSelfTest.run();
        ContentSelfTest.run();
        MachineSelfTest.run(registries);
        MenuHostSelfTest.run(registries);
        StateTransformerSelfTest.run(registries);
        RendingPedestalSelfTest.run(registries);
        BookOfManyFacesSelfTest.run();
        KnowledgeSystemSelfTest.run();
        EnergySelfTest.run();
        EnergyGuiSelfTest.run(registries);
        PortalSelfTest.run();
        RitualAltarSyncSelfTest.run();
        RitualPedestalSyncSelfTest.run();
        RitualManifestSelfTest.run();
        SpellManifestSelfTest.run();
        EnchantmentSelfTest.run();
        ResurrectionMatrixSelfTest.run();
        EntityBehaviorSelfTest.run();
        NetworkSelfTest.run();
        ACPluginSelfTest.run();
        CommandSelfTest.run();
        ConfigSelfTest.run();
        if (Platform.isPhysicalClient()) {
            ClientColorsSelfTest.run();
            JEIHeadlessAudit.run();
        }
    }

    private static void resources(ResourceFiles files) {
        AssetCheck.run(files);
        DataCheck.run(files);
        LanguageCheck.run(files);
    }
}
