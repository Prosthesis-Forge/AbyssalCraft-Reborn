package com.shinoow.abyssalcraft.core.menu;

import java.util.function.IntSupplier;
import java.util.stream.IntStream;

import net.minecraft.world.inventory.ContainerData;

/** The numbers that a menu shows. The game carries 16 bits at a time, so every number travels in two halves. */
public final class MenuValues implements ContainerData {

    private final IntSupplier[] sources;
    /** What has arrived from the server, or null on the server itself. */
    private final int[] received;

    /** The numbers as the server knows them. */
    public MenuValues(IntSupplier... sources) {
        this.sources = sources;
        this.received = null;
    }

    /** Room for the numbers on the side of the player, which the server fills. */
    public MenuValues(int count) {
        int[] values = new int[count];
        this.sources = IntStream.range(0, count).<IntSupplier>mapToObj(index -> () -> values[index]).toArray(IntSupplier[]::new);
        this.received = values;
    }

    public int value(int index) {
        return sources[index].getAsInt();
    }

    @Override
    public int get(int half) {
        int value = value(half / 2);
        return half % 2 == 0 ? (short) value : value >> 16;
    }

    @Override
    public void set(int half, int bits) {
        if (received == null) return;
        int value = received[half / 2];
        received[half / 2] = half % 2 == 0 ? value & 0xFFFF0000 | bits & 0xFFFF : bits << 16 | value & 0xFFFF;
    }

    @Override
    public int getCount() {
        return sources.length * 2;
    }
}
