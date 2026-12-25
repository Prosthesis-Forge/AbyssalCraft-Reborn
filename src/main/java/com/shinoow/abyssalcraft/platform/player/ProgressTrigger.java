package com.shinoow.abyssalcraft.platform.player;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

import java.util.List;
import java.util.Map;

//? if >=26.4 {
/*import net.minecraft.advancements.triggers.SimpleCriterionTrigger;
import net.minecraft.core.Holder;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
*///?} else if >=26.1 {
/*import net.minecraft.advancements.criterion.ContextAwarePredicate;
import net.minecraft.advancements.criterion.EntityPredicate;
import net.minecraft.advancements.criterion.SimpleCriterionTrigger;
*///?} else {
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
//?}

//? if >=1.21 {
/*import java.util.Optional;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.RegisterEvent;
*///?} else {
import java.util.HashMap;
import com.google.gson.JsonObject;
import com.shinoow.abyssalcraft.platform.LifecycleCompat;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.advancements.critereon.AbstractCriterionTriggerInstance;
import net.minecraft.advancements.critereon.DeserializationContext;
import net.minecraft.advancements.critereon.SerializationContext;
import net.minecraft.util.GsonHelper;
import net.minecraftforge.eventbus.api.IEventBus;
//?}

/**
 * An advancement trigger of the mod. The condition {@code event} of an advancement names the details that it asks
 * for, and what happened must have all of them.
 */
public final class ProgressTrigger extends SimpleCriterionTrigger<ProgressTrigger.Wanted> {

    private final ResourceLocation id;

    public ProgressTrigger(ResourceLocation id) {
        this.id = id;
    }

    public static void register(IEventBus modBus, List<ProgressTrigger> triggers) {
        //? if >=1.21 {
        /*modBus.addListener((RegisterEvent event) -> event.register(Registries.TRIGGER_TYPE,
            helper -> triggers.forEach(trigger -> helper.register(trigger.id, trigger))));
        *///?} else {
        LifecycleCompat.onSetup(modBus, () -> triggers.forEach(CriteriaTriggers::register));
        //?}
    }

    public ResourceLocation id() {
        return id;
    }

    /** Tells the advancements of the player what happened. */
    public void trigger(Player player, Map<String, String> event) {
        if (player instanceof ServerPlayer server) {
            trigger(server, wanted -> event.entrySet().containsAll(wanted.event().entrySet()));
        }
    }

    //? if >=1.21 {
    /*@Override
    public Codec<Wanted> codec() {
        return Wanted.CODEC;
    }

    public record Wanted(Optional</^? if >=26.4 {^//^Holder<LootItemCondition>^//^?} else {^/ContextAwarePredicate/^?}^/> player, Map<String, String> event)
        implements SimpleCriterionTrigger.SimpleInstance {

        static final Codec<Wanted> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            /^? if >=26.4 {^//^LootItemCondition.CODEC^//^?} else {^/EntityPredicate.ADVANCEMENT_CODEC/^?}^/.optionalFieldOf("player").forGetter(Wanted::player),
            Codec.unboundedMap(Codec.STRING, Codec.STRING).optionalFieldOf("event", Map.of()).forGetter(Wanted::event)
        ).apply(instance, Wanted::new));
    }
    *///?} else {
    @Override
    public ResourceLocation getId() {
        return id;
    }

    @Override
    protected Wanted createInstance(JsonObject json, ContextAwarePredicate player, DeserializationContext context) {
        Map<String, String> event = new HashMap<>();
        if (json.has("event")) {
            GsonHelper.getAsJsonObject(json, "event").asMap()
                .forEach((name, value) -> event.put(name, GsonHelper.convertToString(value, name)));
        }
        return new Wanted(id, player, event);
    }

    public static final class Wanted extends AbstractCriterionTriggerInstance {

        private final Map<String, String> event;

        Wanted(ResourceLocation id, ContextAwarePredicate player, Map<String, String> event) {
            super(id, player);
            this.event = Map.copyOf(event);
        }

        Map<String, String> event() {
            return event;
        }

        @Override
        public JsonObject serializeToJson(SerializationContext context) {
            JsonObject json = super.serializeToJson(context);
            JsonObject details = new JsonObject();
            event.forEach(details::addProperty);
            json.add("event", details);
            return json;
        }
    }
    //?}
}
