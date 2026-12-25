package com.shinoow.abyssalcraft.platform.client.guide;

import com.shinoow.abyssalcraft.platform.client.Canvas;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Style;
import vazkii.patchouli.api.IComponentRenderContext;
import vazkii.patchouli.api.ICustomComponent;
import vazkii.patchouli.api.IVariable;

import java.util.function.UnaryOperator;

//? if >=1.21 {
/*import net.minecraft.core.HolderLookup;
*///?}

//? if >=26.1 {
/*import net.minecraft.client.input.MouseButtonEvent;
*///?}

/** A Patchouli page component whose template variables are plain texts. */
public abstract class PageComponentCompat implements ICustomComponent {

    /** Replaces every field read from the template with the value {@code lookup} gives for it. */
    protected abstract void resolve(UnaryOperator<String> lookup);

    protected abstract void draw(Canvas canvas, IComponentRenderContext context, int mouseX, int mouseY);

    /** Whether the component did something on a click with the left button. */
    protected boolean click(IComponentRenderContext context, int mouseX, int mouseY) {
        return false;
    }

    /** The font of the book. */
    protected static Style font(IComponentRenderContext context) {
        return context./*? if >=26.1 {*//*getFontStyle*//*?} else {*/getFont/*?}*/();
    }

    //? if >=26.1 {
    /*@Override
    public final boolean mouseClicked(IComponentRenderContext context, MouseButtonEvent click, boolean isDouble) {
        return click.button() == 0 && click(context, (int) click.x(), (int) click.y());
    }
    *///?} else {
    @Override
    public final boolean mouseClicked(IComponentRenderContext context, double mouseX, double mouseY, int button) {
        return button == 0 && click(context, (int) mouseX, (int) mouseY);
    }
    //?}

    @Override
    public final void /*? if >=26.1 {*//*extractRenderState*//*?} else {*/render/*?}*/(GuiGraphics graphics, IComponentRenderContext context,
                             float partialTick, int mouseX, int mouseY) {
        draw(new Canvas(graphics), context, mouseX, mouseY);
    }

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
