package com.shinoow.abyssalcraft.dev.data;

import com.shinoow.abyssalcraft.content.creature.mob.EntityCatalogInvariant;
import com.shinoow.abyssalcraft.content.data.ACBlockLoot;
import com.shinoow.abyssalcraft.content.data.ACTagData;
import com.shinoow.abyssalcraft.content.data.AnvilForgingRecipeData;
import com.shinoow.abyssalcraft.content.data.BaseBlockData;
import com.shinoow.abyssalcraft.content.data.CookingRecipeData;
import com.shinoow.abyssalcraft.content.data.CrystalClusterRecipeData;
import com.shinoow.abyssalcraft.content.data.DecoBlockData;
import com.shinoow.abyssalcraft.content.data.EnergyBlockData;
import com.shinoow.abyssalcraft.content.data.EnergyItemData;
import com.shinoow.abyssalcraft.content.data.EntityLootData;
import com.shinoow.abyssalcraft.content.data.LegacyCraftingRecipeData;
import com.shinoow.abyssalcraft.content.data.MachineRecipeData;
import com.shinoow.abyssalcraft.content.data.ModelItemData;
import com.shinoow.abyssalcraft.content.data.OreLootData;
import com.shinoow.abyssalcraft.content.data.PatchouliBookData;
import com.shinoow.abyssalcraft.dev.data.client.ClientFxValidationData;
import com.shinoow.abyssalcraft.dev.data.client.JEIAutomationValidationData;
import com.shinoow.abyssalcraft.dev.validation.world.WorldgenInvariant;
import com.shinoow.abyssalcraft.platform.Platform;
import com.shinoow.abyssalcraft.platform.datagen.DataGenCompat;

/** Adds everything that writes or checks data files. */
public final class ACDataGenerators {

    private ACDataGenerators() {}

    /** Called during {@code runData}. Registers every mod {@code DataProvider} on the generator. */
    public static void gather(DataGenCompat.Gen gen) {
        EntityCatalogInvariant.validate();
        WorldgenInvariant.validate();
        gen.generator.addProvider(gen.includeClient, new BaseBlockData(gen));
        gen.generator.addProvider(gen.includeClient, new DecoBlockData(gen));
        gen.generator.addProvider(gen.includeClient, new EnergyBlockData(gen));
        gen.generator.addProvider(gen.includeClient, new EnergyItemData(gen));
        gen.generator.addProvider(gen.includeClient, new ModelItemData(gen));
        gen.generator.addProvider(gen.includeServer, new ACBlockLoot(gen));
        gen.generator.addProvider(gen.includeServer, new OreLootData(gen));
        gen.generator.addProvider(gen.includeServer, new ContentValidationData(gen));
        gen.generator.addProvider(gen.includeServer, new EntityLootData(gen));
        gen.generator.addProvider(gen.includeServer, new LegacyCraftingRecipeData(gen));
        gen.generator.addProvider(gen.includeServer, new CookingRecipeData(gen));
        gen.generator.addProvider(gen.includeServer, new ACTagData(gen));
        gen.generator.addProvider(gen.includeServer, new CrystalClusterRecipeData(gen));
        gen.generator.addProvider(gen.includeServer, new MachineRecipeData(gen));
        gen.generator.addProvider(gen.includeServer, new AnvilForgingRecipeData(gen));
        gen.generator.addProvider(gen.includeServer, new MenuHostValidationData(gen));
        gen.generator.addProvider(gen.includeServer, new StateTransformerValidationData(gen));
        gen.generator.addProvider(gen.includeServer, new RendingPedestalValidationData(gen));
        gen.generator.addProvider(gen.includeServer, new KnowledgeValidationData(gen));
        gen.generator.addProvider(gen.includeServer || gen.includeClient,
            new PatchouliBookData(gen));
        gen.generator.addProvider(gen.includeServer, new R2GateValidationData());
        gen.generator.addProvider(gen.includeServer, new EnergyValidationData(gen));
        gen.generator.addProvider(gen.includeServer, new PortalValidationData());
        gen.generator.addProvider(gen.includeServer, new RitualSpellPortalValidationData());
        gen.generator.addProvider(gen.includeServer, new SystemMatrixValidationData());
        gen.generator.addProvider(gen.includeServer, new EntityBehaviorValidationData());
        gen.generator.addProvider(gen.includeServer, new NetworkValidationData());
        gen.generator.addProvider(gen.includeServer, new LangValidationData());
        gen.generator.addProvider(gen.includeServer, new AdvApiValidationData());
        gen.generator.addProvider(gen.includeServer, new ConfigValidationData());
        gen.generator.addProvider(gen.includeServer, new AssetBlockValidationData());
        gen.generator.addProvider(gen.includeServer, new AssetCatalogValidationData());
        gen.generator.addProvider(gen.includeServer, new BlockEntityRendererHostValidationData());
        gen.generator.addProvider(gen.includeServer, new WorldgenValidationData(gen.packOutput));
        gen.generator.addProvider(gen.includeServer, new DatagenClosureValidationData(gen));
        if (Platform.isPhysicalClient()) {
            gen.generator.addProvider(gen.includeServer, new ClientFxValidationData(gen));
            gen.generator.addProvider(gen.includeServer, new JEIAutomationValidationData());
        }
    }
}
