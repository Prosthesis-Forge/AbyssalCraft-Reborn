package com.shinoow.abyssalcraft.core.energy.place;


import net.minecraft.core.BlockPos;

/** A block entity that can be part of a Place of Power. */
public interface IStructureComponent {

    boolean isInMultiblock();

    void setInMultiblock(boolean inMultiblock);

    /** The base block position of the Place of Power this component belongs to, or {@code null}. */
    BlockPos getBasePosition();

    void setBasePosition(BlockPos pos);
}
