package com.shinoow.abyssalcraft.content.guide.client;

import com.shinoow.abyssalcraft.content.guide.network.NecronomiconPageActionMessage;
import com.shinoow.abyssalcraft.core.network.ACNetwork;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.client.Canvas;
import com.shinoow.abyssalcraft.platform.client.guide.PageComponentCompat;
import vazkii.patchouli.api.IComponentRenderContext;

import java.util.function.UnaryOperator;

/** Puts a page of {@link SubjectPages} into a book of Patchouli and tells the server when the player has seen it. */
public final class PatchouliSubjectComponent extends PageComponentCompat {

    private String kind = "";
    private String id = "";
    private String page = "";
    private boolean layout;
    private transient int x;
    private transient int y;
    private transient boolean dispatched;

    @Override
    public void build(int componentX, int componentY, int pageNum) {
        x = componentX;
        y = componentY;
    }

    @Override
    protected void draw(Canvas canvas, IComponentRenderContext context, int mouseX, int mouseY) {
        PagePen pen = new PagePen(canvas, x, y, (left, top, width, height) ->
            context.isAreaHovered(mouseX, mouseY, x + left, y + top, width, height), context::setHoverTooltipComponents);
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
