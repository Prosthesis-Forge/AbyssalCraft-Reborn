package com.shinoow.abyssalcraft.dev.validation.server;

import com.shinoow.abyssalcraft.content.food.FoodItems;
import com.shinoow.abyssalcraft.content.food.MiscItems;
import com.shinoow.abyssalcraft.content.plague.ACEffects;
import com.shinoow.abyssalcraft.platform.dev.PlayerDevCompat;
import com.shinoow.abyssalcraft.platform.entity.MobEffectCompat;
import com.shinoow.abyssalcraft.platform.entity.MobSpawnCompat;
import com.shinoow.abyssalcraft.platform.item.ItemDataCompat;
import com.shinoow.abyssalcraft.platform.machine.MachineItemCompat;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;

/** Eats the food and drinks the antidotes, and checks what they do and what they leave behind. */
public final class FoodInteractionFixture {

    private static final String ANTIDOTE_USES = "AbyssalCraftAntidoteUses";

    private FoodInteractionFixture() {}

    public static void run(ServerLevel level) {
        Mob consumer = consumer(level);
        FoodItems.CORALIUM_PLAGUED_FLESH.get().finishUsingItem(
            new ItemStack(FoodItems.CORALIUM_PLAGUED_FLESH.get()), level, consumer);
        requireEffect(consumer.getEffect(MobEffects.HUNGER), 600, 1, "plagued flesh hunger");
        requireEffect(consumer.getEffect(MobEffects.CONFUSION), 600, 0, "plagued flesh confusion");
        requireEffect(MobEffectCompat.getEffect(consumer, ACEffects.CORALIUM_PLAGUE),
            600, 0, "plagued flesh coralium plague");

        consumer = consumer(level);
        consume(FoodItems.ANTI_PLAGUED_FLESH.get(), level, consumer);
        requireEffect(consumer.getEffect(MobEffects.SATURATION), 600, 1, "anti-plagued flesh saturation");
        requireEffect(consumer.getEffect(MobEffects.REGENERATION), 600, 0, "anti-plagued flesh regeneration");

        consumer = consumer(level);
        consume(FoodItems.GHOUL_FLESH.get(), level, consumer);
        requireEffect(consumer.getEffect(MobEffects.HUNGER), 600, 1, "ghoul flesh hunger");
        requireEffect(consumer.getEffect(MobEffects.CONFUSION), 600, 0, "ghoul flesh confusion");

        consumer = consumer(level);
        consume(FoodItems.ABYSSAL_GHOUL_FLESH.get(), level, consumer);
        requireEffect(consumer.getEffect(MobEffects.HUNGER), 600, 1, "abyssal ghoul flesh hunger");
        requireEffect(consumer.getEffect(MobEffects.CONFUSION), 600, 0, "abyssal ghoul flesh confusion");
        requireEffect(MobEffectCompat.getEffect(consumer, ACEffects.CORALIUM_PLAGUE),
            600, 0, "abyssal ghoul flesh coralium plague");

        consumer = consumer(level);
        consume(FoodItems.DREADED_GHOUL_FLESH.get(), level, consumer);
        requireEffect(consumer.getEffect(MobEffects.HUNGER), 600, 1, "dreaded ghoul flesh hunger");
        requireEffect(consumer.getEffect(MobEffects.CONFUSION), 600, 0, "dreaded ghoul flesh confusion");
        requireEffect(MobEffectCompat.getEffect(consumer, ACEffects.DREAD_PLAGUE),
            600, 0, "dreaded ghoul flesh dread plague");

        consumer = consumer(level);
        consume(FoodItems.OMOTHOL_GHOUL_FLESH.get(), level, consumer);
        requireEffect(consumer.getEffect(MobEffects.WEAKNESS), 100, 0, "Omothol ghoul flesh weakness");
        requireEffect(consumer.getEffect(MobEffects.HUNGER), 400, 1, "Omothol ghoul flesh hunger");
        requireEffect(consumer.getEffect(MobEffects.CONFUSION), 300, 0, "Omothol ghoul flesh confusion");
        consumer = consumer(level);
        consume(FoodItems.SHADOW_GHOUL_FLESH.get(), level, consumer);
        requireEffect(consumer.getEffect(MobEffects.HUNGER), 600, 1, "shadow ghoul flesh hunger");
        requireEffect(consumer.getEffect(MobEffects.CONFUSION), 600, 0, "shadow ghoul flesh confusion");
        requireEffect(consumer.getEffect(MobEffects.BLINDNESS), 600, 0, "shadow ghoul flesh blindness");
        requireEffect(consumer.getEffect(MobEffects.NIGHT_VISION), 600, 0, "shadow ghoul flesh night vision");

        consumer = consumer(level);
        consume(FoodItems.ANTI_GHOUL_FLESH.get(), level, consumer);
        requireEffect(consumer.getEffect(MobEffects.SATURATION), 600, 1, "anti-ghoul flesh saturation");
        requireEffect(consumer.getEffect(MobEffects.REGENERATION), 600, 0, "anti-ghoul flesh regeneration");

        for (var meat : List.of(FoodItems.ANTI_BEEF, FoodItems.ANTI_CHICKEN, FoodItems.ANTI_PORK)) {
            consumer = consumer(level);
            consume(meat.get(), level, consumer);
            requireEffect(consumer.getEffect(MobEffects.HUNGER), 600, 1, "fresh antimatter meat");
        }
        consumer = consumer(level);
        consume(FoodItems.ANTI_SPIDER_EYE.get(), level, consumer);
        requireEffect(consumer.getEffect(MobEffects.REGENERATION), 400, 0, "antimatter spider eye");

        requireLeftover(level, FoodItems.CORALIUM_PLAGUED_FLESH_ON_A_BONE.get(), Items.BONE);
        requireLeftover(level, FoodItems.ROTTEN_ANTI_FLESH_ON_A_BONE.get(), MiscItems.ANTI_BONE.get());
        requireLeftover(level, FoodItems.MRE.get(), FoodItems.DIRTY_PLATE.get());
        washing(level);

        consumer = consumer(level);
        consumer.addEffect(MobEffectCompat.effectInstance(ACEffects.CORALIUM_PLAGUE, 600, 0));
        ItemStack coralium = new ItemStack(FoodItems.CORALIUM_ANTIDOTE.get());
        for (int remaining = 9; remaining >= 1; remaining--) {
            coralium = FoodItems.CORALIUM_ANTIDOTE.get().finishUsingItem(coralium, level, consumer);
            require(coralium.is(FoodItems.CORALIUM_ANTIDOTE.get()),
                "coralium antidote returned the wrong container before its final dose");
            require(ItemDataCompat.getInt(coralium, ANTIDOTE_USES, 10) == remaining,
                "coralium antidote dose count changed");
        }
        coralium = FoodItems.CORALIUM_ANTIDOTE.get().finishUsingItem(coralium, level, consumer);
        require(coralium.is(Items.GLASS_BOTTLE), "coralium antidote did not return its glass bottle");
        require(!MobEffectCompat.hasEffect(consumer, ACEffects.CORALIUM_PLAGUE),
            "coralium antidote did not clear coralium plague");
        requireEffect(MobEffectCompat.getEffect(consumer, ACEffects.CORALIUM_ANTIDOTE),
            1200, 0, "coralium antidote effect");

        consumer.addEffect(MobEffectCompat.effectInstance(ACEffects.DREAD_PLAGUE, 600, 1));
        ItemStack dread = new ItemStack(FoodItems.DREAD_ANTIDOTE.get());
        dread = FoodItems.DREAD_ANTIDOTE.get().finishUsingItem(dread, level, consumer);
        require(ItemDataCompat.getInt(dread, ANTIDOTE_USES, 10) == 9,
            "dread antidote did not consume exactly one dose");
        require(!MobEffectCompat.hasEffect(consumer, ACEffects.DREAD_PLAGUE),
            "dread antidote did not clear dread plague");
        requireEffect(MobEffectCompat.getEffect(consumer, ACEffects.DREAD_ANTIDOTE),
            1200, 0, "dread antidote effect");

        System.out.println("RR_FOOD_INTERACTION_OK");
    }

    private static void requireLeftover(ServerLevel level, Item food, Item leftover) {
        ItemStack left = food.finishUsingItem(new ItemStack(food), level, consumer(level));
        require(left.is(leftover), food + " leaves " + left);
        ServerPlayer player = PlayerDevCompat.player(level);
        player.getInventory().clearContent();
        require(food.finishUsingItem(new ItemStack(food, 2), level, player).getCount() == 1
            && player.getInventory().countItem(leftover) == 1, food + " leaves nothing beside the rest of the stack");
        player.getInventory().clearContent();
        player.removeAllEffects();
    }

    private static void washing(ServerLevel level) {
        ItemStack plate = new ItemStack(FoodItems.DIRTY_PLATE.get());
        ItemStack cloth = new ItemStack(FoodItems.WASHCLOTH.get());
        for (int use = 1; use <= cloth.getMaxDamage(); use++) {
            require(PlayerDevCompat.craft(level, plate, cloth).is(FoodItems.IRON_PLATE.get()), "a plate stays dirty");
            ItemStack left = MachineItemCompat.craftingRemainder(cloth);
            require(left.isEmpty() == (use == cloth.getMaxDamage()), "the washcloth ends after " + use + " uses");
            if (!left.isEmpty()) cloth = left;
        }
    }

    private static Mob consumer(ServerLevel level) {
        Mob consumer = MobSpawnCompat.create(EntityType.PIG, level);
        if (consumer == null) throw new IllegalStateException("RR_SERVER_MATRIX_FAIL could not create food fixture consumer");
        return consumer;
    }

    private static void consume(Item item, ServerLevel level, Mob consumer) {
        item.finishUsingItem(new ItemStack(item), level, consumer);
    }

    private static void requireEffect(MobEffectInstance effect, int minimumDuration,
                                      int amplifier, String label) {
        require(effect != null && effect.getDuration() >= minimumDuration
            && effect.getAmplifier() == amplifier, label + " mismatch");
    }

    private static void require(boolean condition, String reason) {
        if (!condition) throw new IllegalStateException("RR_SERVER_MATRIX_FAIL " + reason);
    }
}
