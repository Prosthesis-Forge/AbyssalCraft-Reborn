package com.shinoow.abyssalcraft.content.creature.client.look;

import com.shinoow.abyssalcraft.content.creature.behavior.CreatureKinds;
import com.shinoow.abyssalcraft.content.creature.demon.DemonAnimal;
import com.shinoow.abyssalcraft.content.creature.demon.DemonEntities;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.client.geo.CreatureLook;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

/** The demon animals. */
final class DemonLooks {

    /** The hide of the ordinary animal, which each model wears only while it breaks out of it. */
    private static final List<String> HIDE = List.of("husk_right", "husk_left", "husk_head", "husk_legs");

    private DemonLooks() {}

    static void register(CreatureLooks looks) {
        looks.add(DemonEntities.DEMON_CHICKEN, animal("demon_chicken", 0.0F, 10.0F, 1.0F).shadow(0.3F));
        looks.add(DemonEntities.DEMON_COW, animal("demon_cow", -2.0F, 18.5F, 2.0F).shadow(0.7F));
        looks.add(DemonEntities.DEMON_PIG, animal("demon_pig", 1.0F, 13.0F, 4.0F).shadow(0.7F));
        looks.add(DemonEntities.DEMON_SHEEP, animal("demon_sheep", 0.0F, 19.0F, 6.0F).shadow(0.7F));
    }

    /** The place is that of the tentacle on the back. */
    private static CreatureLook<DemonAnimal> animal(String name, float x, float y, float z) {
        return CreatureLook.<DemonAnimal>of(name, skin(name))
            .animated(name)
            .pose((bones, animal, partialTick) -> {
                Motion.of(animal, partialTick).look(bones, "head");
                boolean bare = !animal.moves().is(DemonAnimal.RISE);
                for (String part : HIDE) bones.hide(part, bare);
            })
            .eyes(skin(name + "_glow"))
            .growth("body", x, y, z, DreadTentacle.CARRIED, DemonLooks::showsTentacle)
            .diesUpright();
    }

    /** Only carriers of the dread plague have a tentacle, and it breaks out together with the animal. */
    private static boolean showsTentacle(DemonAnimal animal) {
        return CreatureKinds.is(animal, CreatureKinds.DREAD_CARRIERS)
            && (!animal.moves().is(DemonAnimal.RISE) || animal.moves().progress(DemonAnimal.RISE, 0.0F) > 0.5F);
    }

    private static ResourceLocation skin(String name) {
        return ACRef.id("textures/model/" + name + ".png");
    }
}
