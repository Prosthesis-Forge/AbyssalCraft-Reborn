package com.shinoow.abyssalcraft.content.guide.client.patchouli;

import com.shinoow.abyssalcraft.content.guide.client.PagePen;
import com.shinoow.abyssalcraft.content.guide.client.SubjectPages;
import com.shinoow.abyssalcraft.content.guide.network.NecronomiconPageActionMessage;
import com.shinoow.abyssalcraft.content.spell.network.OpenSpellbookMessage;
import com.shinoow.abyssalcraft.core.network.ACNetwork;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.client.guide.patchouli.PageComponentCompat;
import vazkii.patchouli.api.IComponentRenderContext;

import java.util.function.UnaryOperator;

/** Tells the server that the player has read a page, or draws the button that opens the Spellbook. */
public final class ActionComponent extends PageComponentCompat {

    private String action = "";
    private String page = "";
    private transient boolean dispatched;

    @Override
    protected void draw(PagePen pen, IComponentRenderContext context) {
        if (isSpellbook()) pen.button(SubjectPages.SPELLBOOK.copy().withStyle(font(context)), 0, 0);
    }

    @Override
    public void onDisplayed(IComponentRenderContext context) {
        if (!dispatched && "study".equals(action) && !page.isBlank()) {
            ACNetwork.sendToServer(new NecronomiconPageActionMessage(ACRef.parse(page)));
            dispatched = true;
        }
    }

    @Override
    protected boolean click(PagePen pen) {
        if (!isSpellbook() || !pen.isOverButton(0, 0)) return false;
        ACNetwork.sendToServer(new OpenSpellbookMessage());
        return true;
    }

    private boolean isSpellbook() {
        return "spellbook".equals(action);
    }

    @Override
    protected void resolve(UnaryOperator<String> lookup) {
        action = lookup.apply(action);
        page = lookup.apply(page);
        dispatched = false;
    }
}
