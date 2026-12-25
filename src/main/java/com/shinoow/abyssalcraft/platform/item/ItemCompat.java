package com.shinoow.abyssalcraft.platform.item;

import com.shinoow.abyssalcraft.platform.ModRegistrar;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

import java.util.List;

//? if >=26.1 {
/*import net.minecraft.world.item.component.TooltipDisplay;
import java.util.ArrayList;
import java.util.function.Consumer;
*///?} else {
import net.minecraft.world.InteractionResultHolder;
//?}

/** An item whose right click, use time and tooltip are written the same way on every Minecraft version. */
public class ItemCompat extends Item {

    //? if <26.1 {
    private final String nameKey;
    private final int enchantability;
    //?}

    protected ItemCompat(Properties properties) {
        super(properties);
        //? if <26.1 {
        nameKey = null;
        enchantability = enchantability(properties);
        //?}
    }

    /** An item that shares its name, given by the translation key, with others. */
    protected ItemCompat(Properties properties, String nameKey) {
        super(/*? if >=26.1 {*//*properties.overrideDescription(nameKey)*//*?} else {*/properties/*?}*/);
        //? if <26.1 {
        this.nameKey = nameKey;
        enchantability = enchantability(properties);
        //?}
    }

    //? if <26.1 {
    /** Properties that also say how well the item takes enchantments. */
    private static final class EnchantableProperties extends Properties {

        private final int enchantability;

        private EnchantableProperties(int enchantability) {
            this.enchantability = enchantability;
        }
    }

    private static int enchantability(Properties properties) {
        return properties instanceof EnchantableProperties enchantable ? enchantable.enchantability : 0;
    }

    @Override
    public int getEnchantmentValue() {
        return enchantability;
    }

    @Override
    public boolean isEnchantable(ItemStack stack) {
        return enchantability > 0;
    }

    @Override
    public final String getDescriptionId() {
        return nameKey == null ? super.getDescriptionId() : nameKey;
    }
    //?}

    /** The properties of the item that is being registered. */
    public static Properties properties() {
        //? if >=26.1 {
        /*ResourceLocation id = ModRegistrar.current();
        Properties properties = new Properties().setId(ResourceKey.create(Registries.ITEM, id));
        return BuiltInRegistries.BLOCK.containsKey(id) ? properties.useBlockDescriptionPrefix() : properties;
        *///?} else {
        return new Properties();
        //?}
    }

    /** The properties of an {@code ItemCompat} that takes enchantments, the higher the number the better ones. */
    public static Properties enchantable(int enchantability) {
        return /*? if >=26.1 {*//*properties().enchantable(enchantability)*//*?} else {*/new EnchantableProperties(enchantability)/*?}*/;
    }

    /** Right click that is not used on a block, on both sides. {@code null} leaves it to the vanilla item. */
    protected InteractionResult onUse(Level level, Player player, InteractionHand hand) {
        return null;
    }

    /** Right click on a block, on both sides and before the block itself. {@code PASS} leaves it to the block. */
    protected InteractionResult onUseFirst(UseOnContext context) {
        return InteractionResult.PASS;
    }

    @Override
    public final InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        return onUseFirst(context);
    }

    /** How long the button is held until the use is finished, or 0 to leave it to the vanilla item. */
    protected int useTicks(ItemStack stack) {
        return 0;
    }

    protected void appendTooltip(ItemStack stack, List<Component> tooltip, TooltipFlag flag) {}

    /** For a tooltip that depends on the data packs. {@code level} may be null. */
    protected void appendTooltip(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        appendTooltip(stack, tooltip, flag);
    }

    //? if >=26.1 {
    /*@Override
    public final InteractionResult use(Level level, Player player, InteractionHand hand) {
        InteractionResult result = onUse(level, player, hand);
        return result == null ? super.use(level, player, hand) : result;
    }

    @Override
    public final void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip,
                                      TooltipFlag flag) {
        List<Component> lines = new ArrayList<>();
        appendTooltip(stack, context.level(), lines, flag);
        lines.forEach(tooltip);
    }
    *///?} else {
    @Override
    public final InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        InteractionResult result = onUse(level, player, hand);
        return result == null ? super.use(level, player, hand)
            : new InteractionResultHolder<>(result, player.getItemInHand(hand));
    }

    @Override
    public final void appendHoverText(ItemStack stack, /*? if >=1.21 {*//*Item.TooltipContext context*//*?} else {*/Level level/*?}*/,
                                      List<Component> tooltip, TooltipFlag flag) {
        appendTooltip(stack, /*? if >=1.21 {*//*context.level()*//*?} else {*/level/*?}*/, tooltip, flag);
    }
    //?}

    //? if >=1.21 {
    /*@Override
    public final int getUseDuration(ItemStack stack, LivingEntity entity) {
        int ticks = useTicks(stack);
        return ticks > 0 ? ticks : super.getUseDuration(stack, entity);
    }
    *///?} else {
    @Override
    public final int getUseDuration(ItemStack stack) {
        int ticks = useTicks(stack);
        return ticks > 0 ? ticks : super.getUseDuration(stack);
    }
    //?}
}
