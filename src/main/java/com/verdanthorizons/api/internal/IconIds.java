package com.verdanthorizons.api.internal;

import net.minecraft.resources.Identifier;

/** The format of a waypoint icon id. Not part of the API: for Explorer Map's own use. */
public final class IconIds {

    public static final int MAX_LENGTH = 128;

    private IconIds() {}

    /** Format check only: custom icons are registered on the client, so the server cannot know them. */
    public static boolean isAcceptable(String iconId) {
        return iconId != null && !iconId.isBlank() && iconId.length() <= MAX_LENGTH
                && Identifier.tryParse(iconId) != null;
    }
}
