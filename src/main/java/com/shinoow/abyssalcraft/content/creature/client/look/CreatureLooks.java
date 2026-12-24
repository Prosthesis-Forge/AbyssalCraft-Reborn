package com.shinoow.abyssalcraft.content.creature.client.look;

import com.shinoow.abyssalcraft.content.creature.anti.AntiEntities;
import com.shinoow.abyssalcraft.content.creature.boss.BossEntities;
import com.shinoow.abyssalcraft.content.creature.ghoul.GhoulEntities;
import com.shinoow.abyssalcraft.content.creature.mob.CommonEntities;
import com.shinoow.abyssalcraft.content.creature.shoggoth.ShoggothEntities;
import com.shinoow.abyssalcraft.platform.client.EntityRendererCompat;
import com.shinoow.abyssalcraft.platform.client.geo.CreatureLook;
import com.shinoow.abyssalcraft.platform.client.geo.CreatureRenderer;

import java.util.function.Supplier;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;

import software.bernie.geckolib.animatable.GeoEntity;

/** All creatures with a GeckoLib model. */
public final class CreatureLooks {

    private final EntityRendererCompat.Renderers renderers;

    private CreatureLooks(EntityRendererCompat.Renderers renderers) {
        this.renderers = renderers;
    }

    public static void register(EntityRendererCompat.Renderers renderers) {
        new CreatureLooks(renderers).registerAll();
    }

    private void registerAll() {
        add(GhoulEntities.GHOUL, GhoulLooks.plain("ghoul"));
        add(GhoulEntities.DEPTHS_GHOUL, GhoulLooks.depths());
        add(GhoulEntities.DREADED_GHOUL, GhoulLooks.dreaded());
        add(GhoulEntities.OMOTHOL_GHOUL, GhoulLooks.omothol());
        add(GhoulEntities.SHADOW_GHOUL, GhoulLooks.shadow());
        add(AntiEntities.ANTI_GHOUL, GhoulLooks.anti());

        add(ShoggothEntities.LESSER_SHOGGOTH, ShoggothLooks.shoggoth(0.75F));
        add(ShoggothEntities.SHOGGOTH, ShoggothLooks.shoggoth(1.0F));
        add(ShoggothEntities.GREATER_SHOGGOTH, ShoggothLooks.shoggoth(1.5F));

        add(CommonEntities.DREADLING, HordeLooks.dreadling());
        add(CommonEntities.DREAD_SPAWN, HordeLooks.dreadSpawn("dread_spawn", 1.0F));
        add(CommonEntities.GREATER_DREAD_SPAWN, HordeLooks.dreadSpawn("greater_dread_spawn", 2.0F));
        add(CommonEntities.LESSER_DREADBEAST, HordeLooks.lesserDreadbeast());
        add(CommonEntities.SHADOW_CREATURE, HordeLooks.shadowCreature());
        add(CommonEntities.SHADOW_MONSTER, HordeLooks.shadowMonster());
        add(CommonEntities.SHADOW_BEAST, HordeLooks.shadowBeast());
        add(CommonEntities.ABYSSALNITE_GOLEM, HordeLooks.golem("abyssalnite_golem"));
        add(CommonEntities.DREADED_ABYSSALNITE_GOLEM, HordeLooks.golem("dreaded_abyssalnite_golem"));

        add(BossEntities.SKELETON_GOLIATH, EliteLooks.skeletonGoliath());
        add(BossEntities.REMNANT, EliteLooks.remnant());
        add(BossEntities.GATEKEEPER_MINION, EliteLooks.gatekeeperMinion());
        add(BossEntities.SHUB_OFFSPRING, EliteLooks.darkOffspring());
        add(BossEntities.DREADGUARD, EliteLooks.dreadguard());
        add(BossEntities.CHAGAROTH_FIST, EliteLooks.fistOfChagaroth());
        add(BossEntities.CHAGAROTH_SPAWN, EliteLooks.spawnOfChagaroth());
        add(BossEntities.DRAGON_MINION, DragonLooks.minion());

        add(BossEntities.DRAGON_BOSS, DragonLooks.asorah());
        add(BossEntities.CHAGAROTH, BossLooks.chagaroth());
        add(BossEntities.JZAHAR, BossLooks.jzahar());
        add(BossEntities.SACTHOTH, BossLooks.sacthoth());
    }

    private <T extends LivingEntity & GeoEntity> void add(Supplier<? extends EntityType<? extends T>> type,
                                                          CreatureLook<T> look) {
        renderers.register(type.get(), CreatureRenderer.of(look));
    }
}
