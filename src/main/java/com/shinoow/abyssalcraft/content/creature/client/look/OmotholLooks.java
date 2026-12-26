package com.shinoow.abyssalcraft.content.creature.client.look;

import com.shinoow.abyssalcraft.content.creature.boss.BossEntities;
import com.shinoow.abyssalcraft.content.creature.boss.EliteMob;
import com.shinoow.abyssalcraft.content.creature.boss.GatekeeperMinionMob;
import com.shinoow.abyssalcraft.content.creature.boss.RemnantMob;
import com.shinoow.abyssalcraft.content.creature.boss.RemnantTrades.Profession;
import com.shinoow.abyssalcraft.content.creature.move.RestGoal;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.client.geo.CreatureLook;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/** The people of J'zahar in Omothol. */
final class OmotholLooks {

    private static final Map<Profession, ResourceLocation> REMNANTS = Arrays.stream(Profession.values())
        .collect(Collectors.toMap(profession -> profession, profession -> skin("remnant/" + (profession == Profession.FARMER
            ? "remnant" : "remnant_" + profession.name().toLowerCase(Locale.ROOT)))));

    /** The bones of the clothes that only some of the remnants wear. */
    private static final Map<Profession, Set<String>> CLOTHES = Map.of(
        Profession.FARMER, Set.of("straw_hat", "basket"),
        Profession.LIBRARIAN, Set.of("spectacles", "scrolls", "tome"),
        Profession.PRIEST, Set.of("mitre", "stole"),
        Profession.BLACKSMITH, Set.of("apron", "apron_low", "right_glove", "left_glove", "goggles", "hammer"),
        Profession.BUTCHER, Set.of("apron", "apron_low", "bandana", "meat"),
        Profession.BANKER, Set.of("cap", "coins", "purse"),
        Profession.MASTER_BLACKSMITH, Set.of("apron", "apron_low", "right_glove", "left_glove", "visor", "right_pauldron",
            "left_pauldron", "hammer"));
    private static final Set<String> ALL_CLOTHES = CLOTHES.values().stream().flatMap(Set::stream).collect(Collectors.toSet());

    /** What the remnants hold in their hands. The hammers of the smiths belong to the model. */
    private static final Map<Profession, String> TOOLS = Map.of(Profession.FARMER, "ethaxium_hoe",
        Profession.LIBRARIAN, "omothol_necronomicon", Profession.PRIEST, "omothol_staff_of_rending",
        Profession.BUTCHER, "ethaxium_axe", Profession.BANKER, "token_of_jzahar");
    private static final Map<Profession, ItemStack> HELD = new EnumMap<>(Profession.class);

    private static final float MASTERS_HAMMER = 1.25F;
    private static final float TURNS_OF_A_CHANT = 3.0F;

    private OmotholLooks() {}

    static void register(CreatureLooks looks) {
        looks.add(BossEntities.REMNANT, remnant());
        looks.add(BossEntities.GATEKEEPER_MINION, gatekeeperMinion());
    }

    private static CreatureLook<EliteMob> remnant() {
        return CreatureLook.<EliteMob>of("remnant", remnant -> REMNANTS.get(((RemnantMob) remnant).getProfession()))
            .animated("remnant")
            .pose((bones, remnant, partialTick) -> {
                Profession profession = ((RemnantMob) remnant).getProfession();
                Set<String> clothes = CLOTHES.get(profession);
                for (String bone : ALL_CLOTHES) bones.hide(bone, !clothes.contains(bone));
                if (remnant.moves().is(RemnantMob.PRAY)) bones.hide("hammer", true);
                if (profession == Profession.MASTER_BLACKSMITH) bones.swell("hammer", MASTERS_HAMMER);
                if (remnant.isAlive() && !remnant.moves().is(RestGoal.RISE)) Motion.of(remnant, partialTick).look(bones, "head");
            })
            .eyes(skin("remnant/remnant_eyes"))
            .leftHand("right_hand", -6.0F, 7.5F, 0.0F, 1.0F, remnant -> tool((RemnantMob) remnant))
            .headItem("head", 0.0F, 25.5F, 0.0F, 1.1F)
            .diesUpright();
    }

    private static ItemStack tool(RemnantMob remnant) {
        String tool = TOOLS.get(remnant.getProfession());
        if (tool == null || remnant.moves().is(RemnantMob.PRAY)) return ItemStack.EMPTY;
        return HELD.computeIfAbsent(remnant.getProfession(),
            profession -> new ItemStack(BuiltInRegistries.ITEM.get(ACRef.id(tool))));
    }

    private static CreatureLook<EliteMob> gatekeeperMinion() {
        return CreatureLook.<EliteMob>of("jzaharminion", skin("elite/gatekeeperminion"))
            .animated("jzaharminion")
            .pose((bones, minion, partialTick) -> {
                bones.hide("gate", minion.isAlive() && !minion.moves().is(GatekeeperMinionMob.CHANT)
                    && !minion.moves().is(GatekeeperMinionMob.GATE) && !minion.moves().is(RestGoal.RISE));
                // Its halo never stands still. A chant turns it faster, by whole turns, so that it does not jump at the end.
                float chanted = minion.moves().progress(GatekeeperMinionMob.CHANT, partialTick);
                float turned = (1.0F - Mth.cos(chanted * Mth.PI)) * Mth.PI * TURNS_OF_A_CHANT;
                bones.turnZ("halo", (minion.tickCount + partialTick) * 0.025F + turned);
                if (minion.isAlive()) Motion.of(minion, partialTick).look(bones, "head");
            })
            .eyes(skin("elite/gatekeeperminion_glowmask"))
            .headItem("head", 0.0F, 37.5F, -0.5F, 1.0F)
            .diesUpright();
    }

    private static ResourceLocation skin(String path) {
        return ACRef.id("textures/model/" + path + ".png");
    }
}
