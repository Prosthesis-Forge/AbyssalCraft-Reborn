package com.shinoow.abyssalcraft.content.creature.client.look;

import com.shinoow.abyssalcraft.content.creature.mob.CommonEntities;
import com.shinoow.abyssalcraft.content.creature.mob.Golem;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.client.geo.CreatureLook;
import net.minecraft.resources.ResourceLocation;

/** The golems. */
final class GolemLooks {

    private GolemLooks() {}

    static void register(CreatureLooks looks) {
        looks.add(CommonEntities.ABYSSALNITE_GOLEM, golem("abyssalnite_golem"));
        looks.add(CommonEntities.DREADED_ABYSSALNITE_GOLEM, golem("dreaded_abyssalnite_golem"));
    }

    private static <T extends Golem> CreatureLook<T> golem(String name) {
        return CreatureLook.<T>of(name, skin(name))
            .animated(name)
            .pose((bones, golem, partialTick) -> {
                Motion.of(golem, partialTick).look(bones, "head");
                for (int crystal = 1; crystal <= 3; crystal++) bones.hide("crystal" + crystal, crystal > golem.crystals());
                bones.hide("lash1", !golem.moves().is("attack.lash"));
            })
            .diesUpright()
            .shadow(0.7F);
    }

    private static ResourceLocation skin(String path) {
        return ACRef.id("textures/model/" + path + ".png");
    }
}
