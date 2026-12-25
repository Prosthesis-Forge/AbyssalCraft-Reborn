package com.shinoow.abyssalcraft.content.knowledge.client;

import java.util.function.IntConsumer;

/** Opens the Necronomicons that a player uses. The guide says how. */
public final class NecronomiconScreens {

    private static IntConsumer opener = bookType -> {};

    private NecronomiconScreens() {}

    /** @param opener takes the tier of the book */
    public static void openWith(IntConsumer opener) {
        NecronomiconScreens.opener = opener;
    }

    public static void open(int bookType) {
        opener.accept(bookType);
    }
}
