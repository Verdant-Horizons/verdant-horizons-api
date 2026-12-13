package com.verdanthorizons.api;

/**
 * Names one dimension, or a family of them, for a {@link DimensionLink}: by its exact id, or by the namespace and the
 * start of the path, such as {@code mymod:dungeon_} for every dimension the mod makes with a name like that.
 *
 * @param prefixMatch whether {@code path} is only the start of the path
 */
public record DimensionSelector(String namespace, String path, boolean prefixMatch) {

    /** What a selector of an exact id counts for when two match: more than any prefix. */
    private static final int EXACT_SPECIFICITY = 10_000;

    public DimensionSelector {
        if (namespace == null || namespace.isBlank()) throw new IllegalArgumentException("Namespace is required");
        if (path == null) throw new IllegalArgumentException("Path is required");
        if (!prefixMatch && path.isEmpty()) throw new IllegalArgumentException("Path is required");
    }

    /** The dimension with this id, such as {@code exact("minecraft", "overworld")}. */
    public static DimensionSelector exact(String namespace, String path) {
        return new DimensionSelector(namespace, path, false);
    }

    /** Every dimension of the namespace whose path starts with this; with an empty prefix, every one of the namespace. */
    public static DimensionSelector prefix(String namespace, String pathPrefix) {
        return new DimensionSelector(namespace, pathPrefix, true);
    }

    public boolean matches(String dimensionNamespace, String dimensionPath) {
        return namespace.equals(dimensionNamespace)
                && (prefixMatch ? dimensionPath.startsWith(path) : dimensionPath.equals(path));
    }

    /** How narrowly it picks: an exact id above any prefix, and a longer prefix above a shorter one. */
    public int specificity() {
        return prefixMatch ? path.length() : EXACT_SPECIFICITY;
    }
}
