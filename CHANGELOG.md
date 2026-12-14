# v1.1.0
- `DimensionRegistry`: new `DEFAULTS` map keyed by `namespace:path`, storing defaults; `registerDefault`/`unregisterDefault` update it and maintain `defaultsSayIfMapsWork`
- `DimensionRegistry.defaultsSayIfMapsWork`: volatile flag tracking whether any default sets `mapsEnabled`, so per-frame `hasRegistrations()` can skip lookups when no defaults affect it
- `DimensionRegistry.findDefault(namespace, path)`: lookup for the registered default of an exact dimension
- `DimensionRegistry.hasRegistrations()`: now also returns true when a default declares `mapsEnabled`
- `VerdantHorizonsDimensionApi.registerDefault(Identifier, DimensionStyle)`: new API to register base data for a dimension (exact id only, applied field-by-field beneath any style that leaves fields open); intended for mods shipping base data for vanilla dimensions
- `VerdantHorizonsDimensionApi.unregisterDefault(Identifier)`: new removal method for those defaults

# v1.0.0
- Initial Commit