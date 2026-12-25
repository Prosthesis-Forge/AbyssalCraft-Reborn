package com.shinoow.abyssalcraft.content.food;

import com.shinoow.abyssalcraft.platform.entity.EntityCompat;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;

import java.util.function.Consumer;

/** Food that does something to whoever eats it, and may leave something behind. */
public final class FoodItem extends Item {

    private final Consumer<LivingEntity> effect;
    private final ItemLike leftover;

    /** {@code leftover} is asked for its item only once the food is eaten. */
    public FoodItem(Properties properties, Consumer<LivingEntity> effect, ItemLike leftover) {
        super(properties);
        this.effect = effect;
        this.leftover = leftover;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity consumer) {
        ItemStack rest = super.finishUsingItem(stack, level, consumer);
        if (level.isClientSide()) return rest;
        effect.accept(consumer);
        Item left = leftover.asItem();
        if (left == Items.AIR || consumer instanceof Player player && player.getAbilities().instabuild) return rest;
        if (rest.isEmpty()) return new ItemStack(left);
        if (!(consumer instanceof Player player) || !player.getInventory().add(new ItemStack(left))) {
            EntityCompat.drop(consumer, new ItemStack(left));
        }
        return rest;
    }
}
