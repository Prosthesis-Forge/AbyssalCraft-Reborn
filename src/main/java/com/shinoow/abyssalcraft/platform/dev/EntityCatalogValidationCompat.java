package com.shinoow.abyssalcraft.platform.dev;

import com.shinoow.abyssalcraft.content.creature.mob.EntityCatalogInvariant;
import com.shinoow.abyssalcraft.platform.EventBuses;

//? if forge {
import net.minecraftforge.event.server.ServerStartedEvent;
//?} else {
/*import net.neoforged.neoforge.event.server.ServerStartedEvent;
*///?}

public final class EntityCatalogValidationCompat {

    private EntityCatalogValidationCompat() {}

    public static void attach() {
        EventBuses.game().addListener((ServerStartedEvent event) -> EntityCatalogInvariant.validate());
    }
}
