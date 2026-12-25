package com.shinoow.abyssalcraft.platform.client.guide.patchouli;

import com.shinoow.abyssalcraft.content.guide.NecronomiconBook;
import com.shinoow.abyssalcraft.content.guide.client.BookColors;
import com.shinoow.abyssalcraft.content.guide.client.PagePen;
import com.shinoow.abyssalcraft.platform.client.Canvas;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Style;
import net.minecraft.world.item.ItemStack;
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

    private transient int x;
    private transient int y;

    /** Replaces every field read from the template with the value {@code lookup} gives for it. */
    protected abstract void resolve(UnaryOperator<String> lookup);

    /** Draws the component, whose place is the corner of the pen. */
    protected abstract void draw(PagePen pen, IComponentRenderContext context);

    /** Whether the component did something on a click with the left button. */
    protected boolean click(PagePen pen) {
        return false;
    }

    @Override
    public final void build(int componentX, int componentY, int pageNum) {
        x = componentX;
        y = componentY;
    }

    private PagePen pen(Canvas canvas, IComponentRenderContext context, int mouseX, int mouseY) {
        return new PagePen(canvas, x, y, new PagePen.Book() {
            @Override
            public boolean isMouseOver(int left, int top, int width, int height) {
                return context.isAreaHovered(mouseX, mouseY, left, top, width, height);
            }

            @Override
            public void showItem(ItemStack stack) {
                context.setHoverTooltipComponents(Screen.getTooltipFromItem(Minecraft.getInstance(), stack));
            }

            @Override
            public BookColors colors() {
                // All books have the same brown pages here.
                return BookColors.of(NecronomiconBook.NECRONOMICON);
            }
        });
    }

    /** The font of the book. */
    protected static Style font(IComponentRenderContext context) {
        return context./*? if >=26.1 {*//*getFontStyle*//*?} else {*/getFont/*?}*/();
    }

    //? if >=26.1 {
    /*@Override
    public final boolean mouseClicked(IComponentRenderContext context, MouseButtonEvent click, boolean isDouble) {
        return click.button() == 0 && click(pen(null, context, (int) click.x(), (int) click.y()));
    }
    *///?} else {
    @Override
    public final boolean mouseClicked(IComponentRenderContext context, double mouseX, double mouseY, int button) {
        return button == 0 && click(pen(null, context, (int) mouseX, (int) mouseY));
    }
    //?}

    @Override
    public final void /*? if >=26.1 {*//*extractRenderState*//*?} else {*/render/*?}*/(GuiGraphics graphics, IComponentRenderContext context,
                             float partialTick, int mouseX, int mouseY) {
        draw(pen(new Canvas(graphics), context, mouseX, mouseY), context);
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
