package com.shinoow.abyssalcraft.content.creature.move;

/** A creature that fights with moves which everybody can see coming. */
public interface Performer {

    /** Not yet there while the creature is being constructed, so goals must ask for it only when they run. */
    Moves moves();
}
