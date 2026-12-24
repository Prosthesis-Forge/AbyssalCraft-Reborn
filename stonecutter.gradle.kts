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
        replace("software.bernie.geckolib.core.object.Color", "software.bernie.geckolib.util.Color")
    }
}
