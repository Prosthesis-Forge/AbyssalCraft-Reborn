package com.shinoow.abyssalcraft.content.transfer.data;

import com.shinoow.abyssalcraft.core.datagen.Tags;

/** The tags of the spirit altar. */
public final class TransferBlockData {

    private TransferBlockData() {}

    public static void tags(Tags tags) {
        tags.pickaxe(0, "spirit_altar");
    }
}
