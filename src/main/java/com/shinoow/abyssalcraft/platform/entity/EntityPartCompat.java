package com.shinoow.abyssalcraft.platform.entity;

import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.item.ItemStack;

//? if <1.21 {
import net.minecraftforge.entity.PartEntity;
//?} else {
/*import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerEntity;
import net.neoforged.neoforge.entity.PartEntity;
*///?}

//? if >=26.1 {
/*import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
*///?} else {
import net.minecraft.nbt.CompoundTag;
//?}

/** Loader-neutral multipart entity boundary for Shoggoths and dragons. */
public final class EntityPartCompat {

    private EntityPartCompat() {}

    /** The entity that something is a part of, or the entity itself. */
    public static Entity whole(Entity entity) {
        return entity instanceof PartEntity<?> part ? part.getParent() : entity;
    }

    /** Gives the parts of an entity the numbers after its own. By them the server knows which part a player has hit. */
    static void number(Entity whole) {
        if (!whole.isMultipartEntity()) return;
        PartEntity<?>[] parts = whole.getParts();
        for (int index = 0; index < parts.length; index++) parts[index].setId(whole.getId() + index + 1);
    }

    public interface Parent {
        /** Damages the whole by a blow against one part, on the server. */
        boolean hurtPart(Part<?> part, DamageSource source, float amount);
    }

    public static final class Part<T extends Entity & Parent> extends PartEntity<T> {

        private final String name;
        private final EntityDimensions dimensions;

        public Part(T parent, String name, float width, float height) {
            super(parent);
            this.name = name;
            dimensions = EntityDimensions.scalable(width, height);
            refreshDimensions();
        }

        public String name() {
            return name;
        }

        //? if <1.21 {
        @Override
        protected void defineSynchedData() {}
        //?} else {
        /*@Override
        protected void defineSynchedData(SynchedEntityData.Builder builder) {}
        *///?}

        //? if >=26.1 {
        /*@Override
        protected void readAdditionalSaveData(ValueInput input) {}

        @Override
        protected void addAdditionalSaveData(ValueOutput output) {}

        @Override
        public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
            return !isInvulnerableToBase(source) && getParent().hurtPart(this, source, amount);
        }
        *///?} else {
        @Override
        protected void readAdditionalSaveData(CompoundTag tag) {}

        @Override
        protected void addAdditionalSaveData(CompoundTag tag) {}

        @Override
        public boolean hurt(DamageSource source, float amount) {
            return !level().isClientSide() && !isInvulnerableTo(source) && getParent().hurtPart(this, source, amount);
        }
        //?}

        @Override
        public boolean isPickable() {
            return true;
        }

        @Override
        public ItemStack getPickResult() {
            return getParent().getPickResult();
        }

        //? if >=26.4 {
        /*@Override
        public Entity getGraphRoot() {
            return getParent().getGraphRoot();
        }
        *///?} else {
        @Override
        public boolean is(Entity entity) {
            return this == entity || getParent() == entity;
        }
        //?}

        //? if <1.21 {
        @Override
        public Packet<ClientGamePacketListener> getAddEntityPacket() {
            throw new UnsupportedOperationException();
        }
        //?} else {
        /*@Override
        public Packet<ClientGamePacketListener> getAddEntityPacket(ServerEntity serverEntity) {
            throw new UnsupportedOperationException();
        }
        *///?}

        @Override
        public EntityDimensions getDimensions(Pose pose) {
            return dimensions;
        }

        @Override
        public boolean shouldBeSaved() {
            return false;
        }
    }
}
