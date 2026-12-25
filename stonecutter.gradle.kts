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

    // GeckoLib moved its classes twice: in version 4.5, which 1.21.1 uses, and in version 5, which 26.1 uses.
    val movedOnce = current.parsed >= "1.21" && current.parsed < "26.1"
    val geckoLib = listOf(
        Triple("core.animatable.GeoAnimatable", "animatable.GeoAnimatable", "animatable.GeoAnimatable"),
        Triple("core.animatable.instance.AnimatableInstanceCache", "animatable.instance.AnimatableInstanceCache", "animatable.instance.AnimatableInstanceCache"),
        Triple("core.animation.AnimatableManager", "animation.AnimatableManager", "animatable.manager.AnimatableManager"),
        Triple("core.animation.AnimationController", "animation.AnimationController", "animation.AnimationController"),
        Triple("core.animation.RawAnimation", "animation.RawAnimation", "animation.RawAnimation"),
        Triple("core.object.PlayState", "animation.PlayState", "animation.object.PlayState"),
    )
    replacements.string(movedOnce) {
        geckoLib.forEach { (first, second, _) -> replace("software.bernie.geckolib.$first;", "software.bernie.geckolib.$second;") }
        replace("software.bernie.geckolib.core.animation.Animation;", "software.bernie.geckolib.animation.Animation;")
        replace("software.bernie.geckolib.core.animation.AnimationState;", "software.bernie.geckolib.animation.AnimationState;")
        replace("software.bernie.geckolib.core.object.Color;", "software.bernie.geckolib.util.Color;")
    }
    replacements.string(current.parsed >= "26.1") {
        replace("ResourceLocation", "Identifier")
        replace("MobSpawnType", "EntitySpawnReason")
        // With what follows the name, because the method getGuiGraphics() has kept its name.
        listOf(";", " ").forEach { replace("GuiGraphics$it", "GuiGraphicsExtractor$it") }
        replace("net.minecraft.world.item.UseAnim", "net.minecraft.world.item.ItemUseAnimation")
        replace("UseAnim getUseAnimation", "ItemUseAnimation getUseAnimation")
        listOf("BOW", "DRINK", "NONE").forEach { replace("UseAnim.$it", "ItemUseAnimation.$it") }
        replace("noCollission()", "noCollision()")
        replace("SnowyDirtBlock", "SnowyBlock")
        replace("ClickType", "ContainerInput")
        replace("RecipeIngredientRole.CATALYST", "RecipeIngredientRole.CRAFTING_STATION")
        mapOf("CONFUSION" to "NAUSEA", "DAMAGE_BOOST" to "STRENGTH", "DAMAGE_RESISTANCE" to "RESISTANCE", "DIG_SLOWDOWN" to "MINING_FATIGUE",
            "DIG_SPEED" to "HASTE", "JUMP" to "JUMP_BOOST", "MOVEMENT_SLOWDOWN" to "SLOWNESS", "MOVEMENT_SPEED" to "SPEED")
            .forEach { (from, to) -> replace("MobEffects.$from", "MobEffects.$to") }
        listOf("BLOCK", "ENCHANTMENT", "ENTITY_TYPE", "FLUID", "ITEM", "MOB_EFFECT", "SOUND_EVENT")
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
            "animal.sheep.SheepModel", "animal.squid.SquidModel", "monster.zombie.ZombieModel", "player.PlayerModel")
        moved("net.minecraft.client.renderer", "net.minecraft.client.renderer", "rendertype.RenderType")
        moved("net.minecraft.world.level", "net.minecraft.world.level", "gamerules.GameRules")
        moved("net.minecraft", "net.minecraft.util", "Util")
        val gecko = "software.bernie.geckolib"
        moved("$gecko.animatable", "com.geckolib.animatable", "GeoEntity", "GeoItem", "SingletonGeoAnimatable")
        moved("$gecko.animatable.client", "com.geckolib.animatable.client", "GeoRenderProvider")
        geckoLib.forEach { (first, second, third) -> replace("$gecko.${if (movedOnce) second else first};", "com.geckolib.$third;") }
        moved("$gecko.cache.object", "com.geckolib.cache.model", "BakedGeoModel", "GeoBone")
        moved("$gecko.model", "com.geckolib.model", "GeoModel")
        moved("$gecko.renderer", "com.geckolib.renderer", "GeoArmorRenderer", "GeoEntityRenderer", "GeoObjectRenderer", "base.GeoRenderer")
        moved("$gecko.renderer.layer", "com.geckolib.renderer.layer", "GeoRenderLayer")
        moved("$gecko.util", "com.geckolib.util", "GeckoLibUtil")
    }
    replacements.string(current.parsed >= "26.4") {
        listOf("CHICKEN", "COW", "ENDERMAN", "FIREBALL", "HORSE", "HUSK", "IRON_GOLEM", "LIGHTNING_BOLT", "PIG", "RABBIT", "SHEEP",
            "SKELETON", "SPIDER", "SQUID", "VINDICATOR", "WOLF", "ZOMBIE")
            .forEach { replace("EntityType.$it", "net.minecraft.world.entity.EntityTypes.$it") }
        replace("net.minecraft.world.level.block.SoundType;", "net.minecraft.world.level.block.sounds.BlockSoundSets;")
        listOf("GLASS", "GRASS", "GRAVEL", "METAL", "SAND", "SLIME_BLOCK", "STONE", "WOOD", "WOOL")
            .forEach { replace("SoundType.$it", "BlockSoundSets.$it") }
        replace("BlockSetType.OAK", "BlockSetType.DEFAULT_WOOD")
        replace("PushReaction.BLOCK", "PushReaction.IMMOVEABLE")
        replace("net.minecraft.advancements.CriteriaTriggers;", "net.minecraft.advancements.triggers.CriteriaTriggers;")
        val material = "net.minecraft.world.level.levelgen.material"
        replace("net.minecraft.world.level.levelgen.SurfaceRules;", "$material.MaterialRules;")
        replace("SurfaceRules.RuleSource", "$material.rule.MaterialRule")
        replace("SurfaceRules.ConditionSource", "$material.condition.MaterialCondition")
        replace("SurfaceRules.noiseCondition(", "MaterialRules.noiseCondition2d(")
        listOf("abovePreliminarySurface", "ifTrue", "not", "sequence", "state", "stoneDepthCheck", "waterBlockCheck", "yBlockCheck")
            .forEach { replace("SurfaceRules.$it(", "MaterialRules.$it(") }
        replace("Mth.clamp(", "Math.clamp(")
        replace("BlockPos.withinManhattan(", "BlockPos.withinBoxByManhattanDistance(")
        replace("Items.WHITE_WOOL", "Items.WOOL.pick(net.minecraft.world.item.DyeColor.WHITE)")
        replace("Blocks.RED_STAINED_GLASS", "Blocks.STAINED_GLASS.pick(net.minecraft.world.item.DyeColor.RED)")
        replace("mulPose(Axis.", "rotate(Axis.")
    }
}
