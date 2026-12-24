package com.shinoow.abyssalcraft.core.energy.place;

import net.minecraft.core.BlockPos;

/** A block entity that can belong to a Place of Power. */
public interface IStructureComponent {

    /** Where the core of its Place of Power is, or null if it stands alone. */
    BlockPos getBasePosition();

    void setBasePosition(BlockPos pos);
}
