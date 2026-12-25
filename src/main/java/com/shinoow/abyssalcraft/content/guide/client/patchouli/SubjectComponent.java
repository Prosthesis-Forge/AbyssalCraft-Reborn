package com.shinoow.abyssalcraft.content.guide.client.patchouli;

import com.shinoow.abyssalcraft.content.guide.client.PagePen;
import com.shinoow.abyssalcraft.content.guide.client.SubjectPages;
import com.shinoow.abyssalcraft.content.guide.network.NecronomiconPageActionMessage;
import com.shinoow.abyssalcraft.core.network.ACNetwork;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.client.guide.patchouli.PageComponentCompat;
import vazkii.patchouli.api.IComponentRenderContext;

import java.util.function.UnaryOperator;

/** Shows a page of {@link SubjectPages} and tells the server when the player has read it. */
public final class SubjectComponent extends PageComponentCompat {

    private String kind = "";
    private String id = "";
    private String page = "";
    private boolean layout;
    private transient boolean dispatched;

    @Override
    protected void draw(PagePen pen, IComponentRenderContext context) {
        if (layout) SubjectPages.layout(kind, id, pen);
        else SubjectPages.facts(kind, id, pen);
    }

    @Override
    public void onDisplayed(IComponentRenderContext context) {
        if (!dispatched && !page.isBlank()) {
            ACNetwork.sendToServer(new NecronomiconPageActionMessage(ACRef.parse(page)));
            dispatched = true;
        }
    }

    @Override
    protected void resolve(UnaryOperator<String> lookup) {
        kind = lookup.apply(kind);
        id = lookup.apply(id);
        page = lookup.apply(page);
        dispatched = false;
    }
}
