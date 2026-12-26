package com.shinoow.abyssalcraft.content.creature.boss;

import com.shinoow.abyssalcraft.content.creature.behavior.Hunting;
import com.shinoow.abyssalcraft.content.creature.boss.RemnantTrades.Profession;
import com.shinoow.abyssalcraft.content.creature.misc.Omen;
import com.shinoow.abyssalcraft.content.creature.move.Blows;
import com.shinoow.abyssalcraft.content.creature.move.Body;
import com.shinoow.abyssalcraft.content.creature.move.Fighting;
import com.shinoow.abyssalcraft.content.creature.move.Reach;
import com.shinoow.abyssalcraft.content.creature.move.RestGoal;
import com.shinoow.abyssalcraft.content.knowledge.BookItems;
import com.shinoow.abyssalcraft.content.plague.Faction;
import com.shinoow.abyssalcraft.core.registry.ModSounds;
import com.shinoow.abyssalcraft.core.save.DataReader;
import com.shinoow.abyssalcraft.core.save.DataWriter;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.InteractionCompat;
import com.shinoow.abyssalcraft.platform.entity.CreatureAnimations;
import com.shinoow.abyssalcraft.platform.entity.DamageCompat;
import com.shinoow.abyssalcraft.platform.entity.MerchantOfferCompat;
import com.shinoow.abyssalcraft.platform.entity.ShearableCompat;
import com.shinoow.abyssalcraft.platform.entity.SyncedData;
import com.shinoow.abyssalcraft.platform.item.DurabilityCompat;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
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
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.OpenDoorGoal;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.Merchant;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.core.animation.AnimatableManager;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

/**
 * A citizen of Omothol who trades with the owner of a necronomicon. It works, visits its neighbours and prays at the
 * statue of its city. If one of them is hurt, the smiths and the priests fight back together, and the others run away.
 */
public class RemnantMob extends EliteMob implements Merchant, ShearableCompat {

    /** What the remnants do at a time of the day. */
    enum Part { PRAYER, WORK, VISIT, HOME }

    public static final String WORK = "misc.work";
    public static final String STUDY = "misc.study";
    public static final String TALK = "misc.talk";
    public static final String PRAY = "misc.pray";
    /** So far from its home, in blocks, a remnant goes by itself. */
    static final int HOMELAND = 24;

    /** Omothol has no sun. Its people count the ticks, and begin anew twice in the day of other worlds. */
    private static final long DAY = 12000L;
    private static final int PRAYER_ENDS = 1200;
    private static final int WORK_ENDS = 6600;
    private static final int VISITS_END = 9600;
    /** The ticks in which one of the animations of its work comes to its blow, and those from one blow to the next. */
    private static final int BLOW = 20;
    private static final int BLOWS = 40;
    private static final int PAGE = 24;
    private static final int PAGES = 80;

    private static final int EMBERS = 0xE07A26;
    private static final int VIOLET = 0x8A55E0;
    private static final double HAMMER_LANDS = 1.8D;
    private static final double CURSE = 1.6D;
    private static final int CURSED = 80;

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
    @Nullable
    private BlockPos home;
    /** Another remnant that wants to talk with it. */
    @Nullable
    private RemnantMob guest;
    @Nullable
    private Omen omen;

    public RemnantMob(EntityType<? extends Monster> type, Level level) {
        super(type, level, EliteKind.REMNANT);
        ((GroundPathNavigation) getNavigation()).setCanOpenDoors(true);
        moves().add("attack.slap").lasts(10, 2, 8).reach(1.4D).when(enemy -> fights()).hits(() -> {
            Blows.sound(this, "entity.player.attack.sweep", 0.7F, 0.8F);
            Blows.strikeTarget(this, 1.9D, 0.9F);
        });
        moves().add("attack.hammer").lasts(20, 2, 18).cooldown(60).reach(2.2D).weight(15).turning(14.0F, 0.0F)
            .when(enemy -> isSmith())
            .windingUp(this::raiseHammer)
            .hits(this::hammer)
            .onEnd(this::forgetOmen);
        moves().add("attack.curse").lasts(24, 2, 16).cooldown(100).reach(2.5D, 14.0D).turning(16.0F, 0.0F)
            .when(enemy -> getProfession() == Profession.PRIEST)
            .windingUp(this::chantCurse)
            .hits(this::curse)
            .onEnd(this::forgetOmen);
        moves().add(RestGoal.RISE).lasts(22, 0, 0).onCommand()
            .onStart(() -> Blows.sound(this, "block.wool.place", 0.8F, 0.6F));
        moves().add(WORK).lastsUntilStopped().windingUp(tick -> {
            if (tick % BLOWS == BLOW) soundOfWork();
        });
        moves().add(STUDY).lastsUntilStopped().windingUp(tick -> {
            if (tick % PAGES == PAGE) soundOfWork();
        });
        moves().add(TALK).lastsUntilStopped().windingUp(tick -> {
            if (tick % 50 != 10) return;
            Blows.sound(this, "entity.wandering_trader.ambient", 0.4F, 0.45F + getRandom().nextFloat() * 0.15F);
        });
        moves().add(PRAY).lastsUntilStopped().windingUp(tick -> {
            if (tick % 200 == 20 && getProfession() == Profession.PRIEST) {
                playSound(ModSounds.event("remnant.priest.chant"), 1.0F, 1.0F);
            }
            if (tick % 20 == 0) Blows.cloud(this, ParticleTypes.ENCHANT, getEyePosition(), 3, 0.5D, 0.3D);
        });
    }

    @Override
    protected void defineSyncedData(SyncedData data) {
        super.defineSyncedData(data);
        data.define(PROFESSION, 0);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        goalSelector.addGoal(1, new RemnantFlightGoal(this));
        goalSelector.addGoal(3, new RemnantPrayerGoal(this));
        goalSelector.addGoal(4, new RemnantDayGoal(this));
        goalSelector.addGoal(4, new OpenDoorGoal(this, true));
    }

    @Override
    protected void registerAttack() {
        Fighting.begin(this, goalSelector, 1.0D);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        CreatureAnimations.performer(this, controllers, CreatureAnimations.Gait.RUNS, true, () -> moves().cue());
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

    /** Whether nothing disturbs its day. */
    boolean isCalm() {
        return isAlive() && !isAngry() && getTarget() == null;
    }

    /** Whether it has time for a neighbour. */
    boolean isFree() {
        return isCalm() && tradingPlayer == null && moves().current() == null && partOfDay() != Part.PRAYER;
    }

    /** Whether it can fight. The others run away. */
    boolean fights() {
        return isSmith() || getProfession() == Profession.PRIEST;
    }

    private boolean isSmith() {
        return getProfession() == Profession.BLACKSMITH || getProfession() == Profession.MASTER_BLACKSMITH;
    }

    /** Whether it works with a book or with coins, and not with a tool. */
    boolean isScholar() {
        return switch (getProfession()) {
            case LIBRARIAN, PRIEST, BANKER -> true;
            default -> false;
        };
    }

    /** What it should do now. Not all of them begin at the same moment, but within ten seconds. */
    Part partOfDay() {
        long time = (level().getGameTime() + getId() % 10 * 20L) % DAY;
        return time < PRAYER_ENDS ? Part.PRAYER : time < WORK_ENDS ? Part.WORK : time < VISITS_END ? Part.VISIT : Part.HOME;
    }

    /** Where it lives: the place where it was first seen. */
    BlockPos home() {
        if (home == null) home = blockPosition();
        return home;
    }

    /** Lets another remnant that stands beside it begin a talk. */
    void receive(RemnantMob guest) {
        if (isFree()) this.guest = guest;
    }

    /** Whether somebody stands beside it and talks to it. */
    boolean hasGuest() {
        return guest != null && guest.isAlive() && guest.moves().is(TALK);
    }

    @Nullable
    RemnantMob takeGuest() {
        RemnantMob taken = hasGuest() ? guest : null;
        guest = null;
        return taken;
    }

    /** Turns its whole body to a place. */
    void face(Vec3 place) {
        float yaw = (float) (Mth.atan2(place.z - getZ(), place.x - getX()) * Mth.RAD_TO_DEG) - 90.0F;
        setYRot(Mth.approachDegrees(getYRot(), yaw, 12.0F));
        setYHeadRot(getYRot());
    }

    private void soundOfWork() {
        float pitch = 0.9F + getRandom().nextFloat() * 0.2F;
        switch (getProfession()) {
            case FARMER -> Blows.sound(this, "item.hoe.till", 0.5F, pitch);
            case BUTCHER -> Blows.sound(this, "entity.slime.squish_small", 0.5F, pitch * 0.7F);
            case BLACKSMITH, MASTER_BLACKSMITH -> {
                Blows.sound(this, "block.anvil.place", 0.15F, pitch * 1.3F);
                Vec3 anvil = position().add(Body.facing(this).scale(1.2D)).add(0.0D, 1.1D, 0.0D);
                Blows.cloud(this, ParticleTypes.CRIT, anvil, 6, 0.1D, 0.2D);
            }
            case BANKER -> Blows.sound(this, "block.chain.place", 0.4F, pitch * 1.8F);
            case LIBRARIAN, PRIEST -> Blows.sound(this, "item.book.page_turn", 0.7F, pitch);
        }
    }

    private void raiseHammer(int tick) {
        Vec3 place = Reach.before(this, HAMMER_LANDS);
        if (tick == 0) Blows.sound(this, "item.armor.equip_iron", 1.0F, 0.6F);
        if (tick == 4 && level() instanceof ServerLevel server) omen = Omen.mark(server, place, hammerRadius(), 16, EMBERS);
        if (omen != null) omen.setPos(place);
    }

    /** The hammer of a master is larger. */
    private double hammerRadius() {
        return getProfession() == Profession.MASTER_BLACKSMITH ? 2.1D : 1.6D;
    }

    private void hammer() {
        Vec3 place = Reach.before(this, HAMMER_LANDS);
        Blows.sound(this, "block.anvil.land", 0.6F, 0.7F);
        Blows.crack(this, place, hammerRadius() * 0.7D);
        Blows.cloud(this, ParticleTypes.LAVA, place.add(0.0D, 0.2D, 0.0D), 6, 0.3D, 0.1D);
        for (LivingEntity victim : Reach.near(this, place, hammerRadius())) {
            if (Blows.strike(this, victim, 1.3F)) Body.knock(victim, position(), 0.6D, 0.3D);
        }
    }

    /** The sign stays where its enemy stood when the chant began. */
    private void chantCurse(int tick) {
        if (tick == 0) playSound(ModSounds.event("remnant.priest.chant"), 1.5F, 1.0F);
        if (tick == 2 && getTarget() != null && level() instanceof ServerLevel server) {
            omen = Omen.mark(server, Reach.onGround(server, getTarget().position()), CURSE, 22, VIOLET);
        }
        if (omen != null && tick % 3 == 0) {
            Blows.cloud(this, ParticleTypes.WITCH, omen.position().add(0.0D, 0.4D, 0.0D), 4, 0.6D, 0.0D);
        }
    }

    private void curse() {
        if (omen == null) return;
        Vec3 place = omen.position();
        Blows.sound(this, "entity.evoker_fangs.attack", 1.0F, 0.6F);
        Blows.cloud(this, ParticleTypes.REVERSE_PORTAL, place.add(0.0D, 1.0D, 0.0D), 60, 0.6D, 0.15D);
        float damage = (float) getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.8F;
        for (LivingEntity victim : Reach.near(this, place, CURSE)) {
            if (!DamageCompat.hurt(victim, damageSources().indirectMagic(this, this), damage)) continue;
            victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, CURSED, 1));
            victim.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, CURSED));
        }
    }

    private void forgetOmen() {
        if (omen != null) omen.discard();
        omen = null;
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
        home();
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
        if (source.getEntity() instanceof LivingEntity attacker && attacker != this && !Faction.areFriends(this, attacker)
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
            getNavigation().stop();
            setTradingPlayer(player);
            openTradingScreen(player, getDisplayName(), 1);
        }
        return InteractionCompat.success(level());
    }

    @Override
    protected void onSpawn(ServerLevelAccessor level, DifficultyInstance difficulty) {
        super.onSpawn(level, difficulty);
        setProfession(Util.getRandom(Profession.values(), getRandom()));
        // Those who come into the world together with their city stand there already.
        if (level instanceof ServerLevel) moves().start(RestGoal.RISE);
    }

    @Override
    protected void saveData(DataWriter out) {
        super.saveData(out);
        out.putInt("AngerTime", angerTime);
        if (enemy != null) out.putString("Enemy", EntityType.getKey(enemy).toString());
        out.putString("Profession", getProfession().name());
        out.putInt("RestockTime", restockTime);
        out.putBoolean("Sheared", sheared);
        out.putPos("Home", home);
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
        home = in.getPos("Home");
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
