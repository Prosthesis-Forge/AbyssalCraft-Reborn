package com.shinoow.abyssalcraft.platform.datagen;

//? if forge {
import net.minecraftforge.client.model.generators.ItemModelProvider;
//?} else {
/*import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
*///?}

import com.shinoow.abyssalcraft.core.ModInfo;

/** Writes item models. */
public abstract class ItemModelGen extends ItemModelProvider {

    protected ItemModelGen(DataGenCompat.Gen gen) {
        super(gen.packOutput, ModInfo.MOD_ID, gen.existingFiles);
    }

    @Override
    protected void registerModels() {
        generate();
    }

    /** Business hook: define item models here (typically iterate the item registry). */
    protected abstract void generate();
}
