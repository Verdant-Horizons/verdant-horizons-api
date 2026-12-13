package com.verdanthorizons.api.internal;

import com.verdanthorizons.api.StructureStyle;
import net.minecraft.core.Holder;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.levelgen.structure.Structure;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * The styles other mods registered for structure tags, such as one a mod lists its structures in. A structure in several
 * of them takes the style of the one registered last. Registered at startup and read while the game runs, so safe to
 * use from any thread.
 */
public final class StructureTagStyles {

    private record Entry(TagKey<Structure> tag, StructureStyle style) {}

    private static final List<Entry> ENTRIES = new CopyOnWriteArrayList<>();

    private StructureTagStyles() {}

    public static synchronized void register(TagKey<Structure> tag, StructureStyle style) {
        ENTRIES.removeIf(entry -> entry.tag().equals(tag));
        ENTRIES.add(new Entry(tag, style));
        StructureStyles.rememberType(style);
    }

    public static synchronized boolean unregister(TagKey<Structure> tag) {
        return ENTRIES.removeIf(entry -> entry.tag().equals(tag));
    }

    /** The style of the tag the structure is in that was registered last, or null if it is in none. */
    public static StructureStyle find(Holder<Structure> structure) {
        StructureStyle found = null;
        for (Entry entry : ENTRIES) {
            if (structure.is(entry.tag())) found = entry.style();
        }
        return found;
    }
}
