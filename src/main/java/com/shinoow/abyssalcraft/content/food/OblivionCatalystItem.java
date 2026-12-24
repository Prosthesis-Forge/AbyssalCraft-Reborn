package com.shinoow.abyssalcraft.content.food;

import java.util.List;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

import com.shinoow.abyssalcraft.core.knowledge.KnowledgeGate;
import com.shinoow.abyssalcraft.core.knowledge.NecroData;
import com.shinoow.abyssalcraft.core.knowledge.ResearchRegistry;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.InteractionCompat;
import com.shinoow.abyssalcraft.platform.entity.MobEffectCompat;
import com.shinoow.abyssalcraft.platform.item.ItemCompat;

/** A crafting material that lends whoever defeated all four bosses their strength for a while. */
public final class OblivionCatalystItem extends ItemCompat {

    private static final ResourceLocation ALL_BOSSES = ACRef.id("kill_all_bosses");
    private static final int DURATION = 600;
    private static final int STRONG = 6;

    private static final List<MobEffectInstance> EFFECTS = List.of(
        MobEffectCompat.quiet(MobEffects.DAMAGE_BOOST, DURATION, STRONG),
        MobEffectCompat.quiet(MobEffects.MOVEMENT_SPEED, DURATION, STRONG),
        MobEffectCompat.quiet(MobEffects.DIG_SPEED, DURATION, STRONG),
        MobEffectCompat.quiet(MobEffects.JUMP, DURATION, STRONG),
        MobEffectCompat.quiet(MobEffects.DAMAGE_RESISTANCE, DURATION, STRONG),
        MobEffectCompat.quiet(MobEffects.REGENERATION, DURATION, STRONG),
        MobEffectCompat.quiet(MobEffects.NIGHT_VISION, DURATION, 0),
        MobEffectCompat.quiet(MobEffects.INVISIBILITY, DURATION, 0),
        MobEffectCompat.quiet(MobEffects.FIRE_RESISTANCE, DURATION, 0),
        MobEffectCompat.quiet(MobEffects.WATER_BREATHING, DURATION, 0),
        MobEffectCompat.quiet(MobEffects.GLOWING, DURATION, 0));

    public OblivionCatalystItem() {
        super(new Item.Properties());
    }

    @Override
    protected InteractionResult onUse(Level level, Player player, InteractionHand hand) {
        if (!KnowledgeGate.isUnlocked(NecroData.of(player),
            ResearchRegistry.instance().getResearchItemById(ALL_BOSSES), player)) return InteractionResult.PASS;
        if (!level.isClientSide()) {
            for (MobEffectInstance effect : EFFECTS) player.addEffect(new MobEffectInstance(effect));
            if (!player.getAbilities().instabuild) player.getItemInHand(hand).shrink(1);
        }
        return InteractionCompat.success(level);
    }
}
