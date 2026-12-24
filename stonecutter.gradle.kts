plugins {
    id("dev.kikugie.stonecutter")
}

// The node currently written into src/. Reset it to 1.20.1-forge ("Reset active project") before committing.
stonecutter active "1.20.1-forge"

stonecutter parameters {
    val loader = current.project.substringAfterLast('-')
    // Enables `//? if forge {` and `//? if neoforge {` in Java sources.
    constants { match(loader, "forge", "neoforge") }
}
