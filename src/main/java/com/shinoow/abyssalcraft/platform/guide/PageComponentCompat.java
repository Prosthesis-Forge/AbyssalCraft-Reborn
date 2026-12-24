package com.shinoow.abyssalcraft.platform.guide;

import vazkii.patchouli.api.ICustomComponent;
import vazkii.patchouli.api.IVariable;

import java.util.function.UnaryOperator;

//? if >=1.21 {
/*import net.minecraft.core.HolderLookup;
*///?}

/** A Patchouli page component whose template variables are plain texts. */
public abstract class PageComponentCompat implements ICustomComponent {

    /** Replaces every field read from the template with the value {@code lookup} gives for it. */
    protected abstract void resolve(UnaryOperator<String> lookup);

    //? if >=1.21 {
    /*@Override
    public final void onVariablesAvailable(UnaryOperator<IVariable> lookup, HolderLookup.Provider registries) {
        resolve(value -> lookup.apply(IVariable.wrap(value, registries)).asString());
    }
    *///?} else {
    @Override
    public final void onVariablesAvailable(UnaryOperator<IVariable> lookup) {
        resolve(value -> lookup.apply(IVariable.wrap(value)).asString());
    }
    //?}
}
