plugins {
    id("dev.kikugie.stonecutter")
}

// The node currently written into src/. Reset it to 1.20.1-forge ("Reset active project") before committing.
stonecutter active "1.20.1-forge"

stonecutter parameters {
    val loader = current.project.substringAfterLast('-')
    // Enables `//? if forge {` and `//? if neoforge {` in Java sources.
    constants { match(loader, "forge", "neoforge") }

    // Classes that a later version only renamed or moved keep their older name in src/. Name whole classes here:
    // the replacement also runs backwards, when an older version becomes the active node.
    replacements.string(current.parsed >= "1.21") {
        replace("software.bernie.geckolib.core.animatable.GeoAnimatable", "software.bernie.geckolib.animatable.GeoAnimatable")
        replace("software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache",
            "software.bernie.geckolib.animatable.instance.AnimatableInstanceCache")
        replace("software.bernie.geckolib.core.animation.AnimatableManager", "software.bernie.geckolib.animation.AnimatableManager")
        replace("software.bernie.geckolib.core.animation.AnimationState", "software.bernie.geckolib.animation.AnimationState")
        replace("software.bernie.geckolib.core.animation.Animation;", "software.bernie.geckolib.animation.Animation;")
        replace("software.bernie.geckolib.core.animation.AnimationController", "software.bernie.geckolib.animation.AnimationController")
        replace("software.bernie.geckolib.core.animation.RawAnimation", "software.bernie.geckolib.animation.RawAnimation")
        replace("software.bernie.geckolib.core.object.PlayState", "software.bernie.geckolib.animation.PlayState")
        replace("software.bernie.geckolib.core.object.Color", "software.bernie.geckolib.util.Color")
    }
    replacements.string(current.parsed >= "26.1") {
        replace("ResourceLocation", "Identifier")
        replace("MobSpawnType", "EntitySpawnReason")
        replace("GuiGraphics", "GuiGraphicsExtractor")
        replace("net.minecraft.world.item.UseAnim", "net.minecraft.world.item.ItemUseAnimation")
        replace("UseAnim getUseAnimation", "ItemUseAnimation getUseAnimation")
        listOf("BOW", "DRINK", "NONE").forEach { replace("UseAnim.$it", "ItemUseAnimation.$it") }
        replace("noCollission()", "noCollision()")
        mapOf("CONFUSION" to "NAUSEA", "DAMAGE_BOOST" to "STRENGTH", "DAMAGE_RESISTANCE" to "RESISTANCE", "DIG_SLOWDOWN" to "MINING_FATIGUE",
            "DIG_SPEED" to "HASTE", "JUMP" to "JUMP_BOOST", "MOVEMENT_SLOWDOWN" to "SLOWNESS", "MOVEMENT_SPEED" to "SPEED")
            .forEach { (from, to) -> replace("MobEffects.$from", "MobEffects.$to") }
        listOf("BLOCK", "ENCHANTMENT", "ENTITY_TYPE", "FLUID", "ITEM", "MOB_EFFECT")
            .forEach { replace("BuiltInRegistries.$it.get(", "BuiltInRegistries.$it.getValue(") }
        replace("absMoveTo(", "absSnapTo(")
        replace("TagParser.parseTag(", "TagParser.parseCompoundFully(")
        /** Classes that moved from one package to another, each named with its new place. */
        fun moved(from: String, to: String, vararg classes: String) = classes.forEach {
            replace("$from.${it.substringAfterLast('.')};", "$to.$it;")
        }
        val entity = "net.minecraft.world.entity"
        moved("$entity.animal", "$entity.animal", "chicken.Chicken", "cow.Cow", "feline.Cat", "feline.Ocelot", "fish.WaterAnimal",
            "pig.Pig", "rabbit.Rabbit", "sheep.Sheep", "squid.Squid", "wolf.Wolf")
        moved("$entity.animal.horse", "$entity.animal.equine", "AbstractHorse", "Horse")
        moved("$entity.monster", "$entity.monster", "skeleton.AbstractSkeleton", "skeleton.Skeleton", "spider.Spider", "zombie.Zombie")
        moved("$entity.npc", "$entity.npc", "villager.Villager")
        moved("$entity.projectile", "$entity.projectile", "arrow.AbstractArrow", "hurtingprojectile.AbstractHurtingProjectile",
            "hurtingprojectile.LargeFireball", "hurtingprojectile.WitherSkull")
        val model = "net.minecraft.client.model"
        moved(model, model, "animal.chicken.ChickenModel", "animal.cow.CowModel", "animal.pig.PigModel", "animal.sheep.SheepFurModel",
            "animal.sheep.SheepModel", "animal.squid.SquidModel", "object.armorstand.ArmorStandArmorModel", "player.PlayerModel")
        moved("net.minecraft.client.renderer", "net.minecraft.client.renderer", "rendertype.RenderType")
        moved("net.minecraft.world.level", "net.minecraft.world.level", "gamerules.GameRules")
        moved("net.minecraft", "net.minecraft.util", "Util")
    }
}
