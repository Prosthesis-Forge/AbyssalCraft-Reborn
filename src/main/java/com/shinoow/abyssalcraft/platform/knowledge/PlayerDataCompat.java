package com.shinoow.abyssalcraft.platform.knowledge;

import com.shinoow.abyssalcraft.core.knowledge.NecroData;
import com.shinoow.abyssalcraft.platform.data.DataCompat;
import net.minecraft.world.entity.player.Player;

//? if forge {
import com.shinoow.abyssalcraft.platform.ACRef;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.IEventBus;
//?} else {
/*import java.util.function.Supplier;
import com.shinoow.abyssalcraft.core.ModInfo;
import net.minecraft.core.HolderLookup;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.attachment.IAttachmentHolder;
import net.neoforged.neoforge.attachment.IAttachmentSerializer;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
*///?}
//? if >=26.1 {
/*import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
*///?} else {
import net.minecraft.nbt.CompoundTag;
//?}

/** Keeps the {@link NecroData} of every player: saved with the player and kept through death. */
public final class PlayerDataCompat {

    private PlayerDataCompat() {}

    //? if forge {
    private static final Capability<NecroData> NECRO_DATA = CapabilityManager.get(new CapabilityToken<>() {});

    private static final class Provider implements ICapabilitySerializable<CompoundTag> {

        private final NecroData data = new NecroData();
        private final LazyOptional<NecroData> optional = LazyOptional.of(() -> data);

        @Override
        public <T> LazyOptional<T> getCapability(Capability<T> capability, Direction side) {
            return NECRO_DATA.orEmpty(capability, optional);
        }

        @Override
        public CompoundTag serializeNBT() {
            return DataCompat.write(null, data::save);
        }

        @Override
        public void deserializeNBT(CompoundTag tag) {
            data.load(DataCompat.read(tag, null));
        }
    }

    public static void bootstrap(IEventBus modBus) {
        modBus.addListener((RegisterCapabilitiesEvent event) -> event.register(NecroData.class));
        MinecraftForge.EVENT_BUS.addGenericListener(Entity.class, (AttachCapabilitiesEvent<Entity> event) -> {
            if (event.getObject() instanceof Player) event.addCapability(ACRef.id("necrodata"), new Provider());
        });
        MinecraftForge.EVENT_BUS.addListener((PlayerEvent.Clone event) -> {
            event.getOriginal().reviveCaps();
            get(event.getEntity()).copyFrom(get(event.getOriginal()));
            event.getOriginal().invalidateCaps();
        });
    }

    public static NecroData get(Player player) {
        return player.getCapability(NECRO_DATA).orElseGet(NecroData::new);
    }
    //?} else {
    /*private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
        DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, ModInfo.MOD_ID);
    private static final Supplier<AttachmentType<NecroData>> NECRO_DATA = ATTACHMENTS.register("necrodata",
        () -> AttachmentType.builder(NecroData::new).serialize(new Serializer()).copyOnDeath().build());

    //? if >=26.1 {
    /^private static final class Serializer implements IAttachmentSerializer<NecroData> {

        @Override
        public NecroData read(IAttachmentHolder holder, ValueInput input) {
            NecroData data = new NecroData();
            data.load(DataCompat.reader(input));
            return data;
        }

        @Override
        public boolean write(NecroData data, ValueOutput output) {
            data.save(DataCompat.writer(output));
            return true;
        }
    }
    ^///?} else {
    private static final class Serializer implements IAttachmentSerializer<CompoundTag, NecroData> {

        @Override
        public NecroData read(IAttachmentHolder holder, CompoundTag tag, HolderLookup.Provider registries) {
            NecroData data = new NecroData();
            data.load(DataCompat.read(tag, registries));
            return data;
        }

        @Override
        public CompoundTag write(NecroData data, HolderLookup.Provider registries) {
            return DataCompat.write(registries, data::save);
        }
    }
    //?}

    public static void bootstrap(IEventBus modBus) {
        ATTACHMENTS.register(modBus);
    }

    public static NecroData get(Player player) {
        return player.getData(NECRO_DATA);
    }
    *///?}
}
