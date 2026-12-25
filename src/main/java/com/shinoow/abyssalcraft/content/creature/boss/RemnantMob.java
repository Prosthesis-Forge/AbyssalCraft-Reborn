package com.shinoow.abyssalcraft.content.creature.boss;

import com.shinoow.abyssalcraft.content.creature.ai.WorshipGoal;
import com.shinoow.abyssalcraft.content.creature.behavior.Hunting;
import com.shinoow.abyssalcraft.content.creature.boss.RemnantTrades.Profession;
import com.shinoow.abyssalcraft.content.knowledge.BookItems;
import com.shinoow.abyssalcraft.core.registry.ModSounds;
import com.shinoow.abyssalcraft.core.save.DataReader;
import com.shinoow.abyssalcraft.core.save.DataWriter;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.InteractionCompat;
import com.shinoow.abyssalcraft.platform.entity.MerchantOfferCompat;
import com.shinoow.abyssalcraft.platform.entity.ShearableCompat;
import com.shinoow.abyssalcraft.platform.entity.SyncedData;
import com.shinoow.abyssalcraft.platform.item.DurabilityCompat;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.OpenDoorGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.Merchant;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

/** A citizen of Omothol who trades with the owner of a necronomicon, and fights back together with its neighbours. */
public class RemnantMob extends EliteMob implements Merchant, ShearableCompat {

    private static final int ANGER = 600;
    private static final int RESTOCK_DELAY = 40;
    private static final int RESTOCK_REGEN_DURATION = 200;

    private static final EntityDataAccessor<Integer> PROFESSION =
        SynchedEntityData.defineId(RemnantMob.class, EntityDataSerializers.INT);

    /** What the remnant is angry at. It attacks everything of that type until it calms down. */
    @Nullable
    private EntityType<?> enemy;
    private int angerTime;
    @Nullable
    private Player tradingPlayer;
    @Nullable
    private MerchantOffers offers;
    private int restockTime;
    private boolean sheared;

    public RemnantMob(EntityType<? extends Monster> type, Level level) {
        super(type, level, EliteKind.REMNANT);
    }

    @Override
    protected void defineSyncedData(SyncedData data) {
        super.defineSyncedData(data);
        data.define(PROFESSION, 0);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        goalSelector.addGoal(4, new OpenDoorGoal(this, true));
        goalSelector.addGoal(8, new WorshipGoal(this));
    }

    @Override
    protected void registerPrey() {
        Hunting.hunt(this, 20, other -> other.getType() == enemy);
    }

    /** The victim of an attack screams, and all remnants that hear it turn against the attacker. */
    static void callForHelp(Mob victim, LivingEntity attacker) {
        for (RemnantMob remnant : victim.level().getEntitiesOfClass(RemnantMob.class, victim.getBoundingBox().inflate(16.0D))) {
            remnant.enemy = attacker.getType();
            remnant.angerTime = ANGER;
            remnant.setTarget(attacker);
        }
        victim.playSound(ModSounds.event("remnant.scream"), 3.0F, 1.0F);
    }

    public boolean isAngry() {
        return angerTime > 0;
    }

    public Profession getProfession() {
        return Profession.values()[Mth.clamp(entityData.get(PROFESSION), 0, Profession.values().length - 1)];
    }

    public void setProfession(Profession profession) {
        entityData.set(PROFESSION, profession.ordinal());
        offers = null;
    }

    @Override
    protected void serverStep() {
        super.serverStep();
        tickRestock();
        if (angerTime > 0 && --angerTime == 0) {
            enemy = null;
            setTarget(null);
        }
    }

    /** Fills the shelves again some time after the newest offer was accepted, and adds something new to them. */
    private void tickRestock() {
        if (tradingPlayer != null || restockTime <= 0 || --restockTime > 0) return;
        MerchantOffers stock = getOffers();
        for (int index = 0; stock.size() > 1 && index < stock.size(); index++) {
            MerchantOffer offer = stock.get(index);
            if (offer.isOutOfStock() && offer.getMaxUses() > 1) {
                stock.set(index, MerchantOfferCompat.increaseMaxUses(offer, getRandom().nextInt(6) + getRandom().nextInt(6) + 2));
            }
        }
        addOffer(stock);
        addEffect(new MobEffectInstance(MobEffects.REGENERATION, RESTOCK_REGEN_DURATION));
    }

    /** Whether the player may go on trading. Only later versions of the game ask. */
    public boolean stillValid(Player player) {
        return getTradingPlayer() == player && isAlive() && distanceToSqr(player) <= 64.0D;
    }

    private void addOffer(MerchantOffers stock) {
        if (!(level() instanceof ServerLevel server)) return;
        MerchantOffer offer = RemnantTrades.next(getProfession(), stock, server, getRandom());
        if (offer != null) stock.add(offer);
    }

    @Override
    protected boolean takeDamage(DamageSource source, float amount) {
        if (source.getEntity() instanceof LivingEntity attacker && attacker != this
            && (attacker != getTarget() || getRandom().nextInt(10) == 0)) callForHelp(this, attacker);
        return super.takeDamage(source, amount);
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        return effect.getEffect() != MobEffects.POISON && super.canBeAffected(effect);
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (!isAlive() || isAngry() || player.isSecondaryUseActive()) return super.mobInteract(player, hand);
        if (!hasNecronomicon(player)) {
            playSound(ModSounds.event("remnant.no"), 1.0F, 1.0F);
            return InteractionCompat.success(level());
        }
        if (!level().isClientSide()) {
            setTradingPlayer(player);
            openTradingScreen(player, getDisplayName(), 1);
        }
        return InteractionCompat.success(level());
    }

    @Override
    protected void onSpawn(ServerLevelAccessor level, DifficultyInstance difficulty) {
        super.onSpawn(level, difficulty);
        setProfession(Util.getRandom(Profession.values(), getRandom()));
    }

    @Override
    protected void saveData(DataWriter out) {
        super.saveData(out);
        out.putInt("AngerTime", angerTime);
        if (enemy != null) out.putString("Enemy", EntityType.getKey(enemy).toString());
        out.putString("Profession", getProfession().name());
        out.putInt("RestockTime", restockTime);
        out.putBoolean("Sheared", sheared);
        if (offers != null) SavedOffers.write(out.child("Offers"), offers);
    }

    @Override
    protected void loadData(DataReader in) {
        super.loadData(in);
        angerTime = Math.max(0, in.getInt("AngerTime"));
        enemy = BuiltInRegistries.ENTITY_TYPE.getOptional(ACRef.parse(in.getString("Enemy"))).orElse(null);
        String profession = in.getString("Profession");
        for (Profession candidate : Profession.values()) if (candidate.name().equals(profession)) setProfession(candidate);
        restockTime = Math.max(0, in.getInt("RestockTime"));
        sheared = in.getBoolean("Sheared");
        offers = in.has("Offers") ? SavedOffers.read(in.child("Offers")) : null;
    }

    @Override
    public void setTradingPlayer(@Nullable Player player) {
        tradingPlayer = player;
    }

    @Override
    @Nullable
    public Player getTradingPlayer() {
        return tradingPlayer;
    }

    @Override
    public MerchantOffers getOffers() {
        if (offers == null) offers = new MerchantOffers();
        if (offers.isEmpty()) addOffer(offers);
        return offers;
    }

    @Override
    public void overrideOffers(MerchantOffers offers) {
        this.offers = offers;
    }

    @Override
    public void notifyTrade(MerchantOffer offer) {
        offer.increaseUses();
        ItemStack result = offer.getResult();
        if (result.isDamageableItem()) {
            offer.increaseUses();
            offer.increaseUses();
            offer.increaseUses();
        }
        if (offers != null && RemnantTrades.isSameTrade(offer, offers.get(offers.size() - 1))) restockTime = RESTOCK_DELAY;
        playSound(ModSounds.event("remnant.yes"), 1.0F, getVoicePitch());
    }

    @Override
    public void notifyTradeUpdated(ItemStack stack) {
        playSound(ModSounds.event(stack.isEmpty() ? "remnant.no" : "remnant.yes"), 1.0F, getVoicePitch());
    }

    @Override
    public int getVillagerXp() {
        return 0;
    }

    @Override
    public void overrideXp(int xp) {}

    @Override
    public boolean showProgressBar() {
        return false;
    }

    @Override
    public SoundEvent getNotifyTradeSound() {
        return ModSounds.event("remnant.yes");
    }

    @Override
    public boolean isClientSide() {
        return level().isClientSide();
    }

    @Override
    public boolean canRestock() {
        return true;
    }

    @Override
    public boolean acIsShearable(Player player, ItemStack stack, Level level, BlockPos pos) {
        return isAlive() && !sheared;
    }

    @Override
    public List<ItemStack> acOnSheared(Player player, ItemStack stack, Level level, BlockPos pos) {
        return shear(player, stack);
    }

    private List<ItemStack> shear(Player player, ItemStack shears) {
        int count = 1 + getRandom().nextInt(3);
        List<ItemStack> drops = new ArrayList<>(count);
        for (int index = 0; index < count; index++) drops.add(new ItemStack(BuiltInRegistries.ITEM.get(ACRef.id("eldritch_scale"))));
        playSound(SoundEvents.SHEEP_SHEAR, 1.0F, 1.0F);
        playSound(ModSounds.vanilla("entity.item.break"), 1.0F, 1.0F);
        InteractionHand hand = player.getMainHandItem() == shears ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
        DurabilityCompat.damageHeld(shears, 5, player, hand);
        sheared = true;
        return drops;
    }

    private static boolean hasNecronomicon(Player player) {
        for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
            Item item = player.getInventory().getItem(slot).getItem();
            if (BookItems.ALL.stream().anyMatch(book -> book.get() == item)) return true;
        }
        return false;
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        return getProfession() == Profession.PRIEST && getRandom().nextBoolean()
            ? ModSounds.event("remnant.priest.chant") : null;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.event("shadow.death");
    }

    @Override
    protected SoundEvent stepSound() {
        return SoundEvents.SPIDER_STEP;
    }
}
