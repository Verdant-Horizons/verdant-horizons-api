# Verdant Horizons API

Other mods can change how Explorer Map treats their structures, biomes, dimensions and waypoints. Everything is in
`com.verdanthorizons.api`.

| Class | Where it runs | For |
|---|---|---|
| `VerdantHorizonsApi`, `BiomeColors` | client only | biome colors on the map, waypoint icons |
| `VerdantHorizonsStructureApi` | client and server | how structures look and when they get a waypoint |
| `VerdantHorizonsDimensionApi` | client and server | dimension names, surfaces, maps on or off, linked dimensions |
| `VerdantHorizonsWaypointApi` | server | adding, removing and reading waypoints |
| `VerdantHorizonsEvents` | server | being told about waypoint changes, discovery, expansion, locking and zooming out |
| `VerdantHorizonsCostApi` | server | what locking, copying, zooming out and expanding a map costs |

Classes marked server are safe to load on a dedicated server. Register from the server thread at startup unless a
class says otherwise.

## Getting started

Register from your mod's own initializer, or list an `verdanthorizons` entrypoint in your `fabric.mod.json`:

```json
"entrypoints": { "verdanthorizons": [ "com.example.MyVerdantHorizonsPlugin" ] }
```

```java
public class MyVerdantHorizonsPlugin implements VerdantHorizonsEntrypoint {
    @Override public void registerCommon() { /* structures, dimensions, events */ }
    @Override public void registerClient() { /* biome colors, icons */ }
}
```

Fabric only loads the class when Explorer Map is installed, so the rest of your mod needs no check for it. The
methods run once at the end of Explorer Map's own initialization. A plugin that fails is logged and skipped.

## Biome colors (client)

```java
VerdantHorizonsApi.registerBiomeColorNamespace("mymod", BiomeColors.own());
VerdantHorizonsApi.registerBiomeColor(biomeId, 10, BiomeColors.blend(0x6B6B6B, 0.5f));
VerdantHorizonsApi.registerBiomeColor(biomeId, BiomeColors.inDimension(dimensionId, BiomeColors.fixed(0xAA2222)));
VerdantHorizonsApi.unregisterBiomeColor(provider);   // the very object that was registered
```

For a biome, the providers that apply are tried best first (higher priority, then exact id before tag before
namespace, then registered later) until one returns a color. A provider that returns empty leaves the pixel to the
next. Icons for waypoints: `VerdantHorizonsApi.registerWaypointIcon("mymod:crypt", textureId)`.

## Structures

```java
VerdantHorizonsStructureApi.register(id, StructureStyle.builder()
        .type("crypt").icon("mymod:crypt").color(0xFF88AA55)
        .visibility(StructureVisibility.ANYWHERE).dedupeRadius(300).build());
VerdantHorizonsStructureApi.registerPrefix("mymod", "ruin_", style);   // a family of ids
VerdantHorizonsStructureApi.registerTag(tagKey, style);                // a structure tag
VerdantHorizonsStructureApi.registerNamespace("mymod", style);         // everything of a mod
VerdantHorizonsStructureApi.hide(id);
VerdantHorizonsStructureApi.registerMapDecoration(decorationId, structureId);
VerdantHorizonsStructureApi.registerFilter((world, id, start) -> Optional.of(StructureWaypointDecision.hide()));
```

When several registrations style one structure the first that applies wins: **exact id, longest prefix, tag
(registered last first), namespace**. A filter's decision comes after that, and a data pack's tags
(`#verdanthorizons:hidden`, `#verdanthorizons:show_underground`, `#verdanthorizons:type/<type>`) after that.

A `StructureStyle` leaves out what it does not set. `type` names the waypoint and decides what counts as a duplicate;
`dedupeRadius` (1 to 1024, default 64) is how close a waypoint of the same type has to be. Visibility is `SURFACE`
(default: only if it reaches near the surface where there is one), `ANYWHERE` or `HIDDEN`.

A `StructureWaypointFilter` sees the structure as generated and returns a `StructureWaypointDecision` (hide it, change
its visibility, or move its marker), or empty to leave it to the next filter. It runs while a map is scanned, more than
once for the same structure, so keep it cheap and free of side effects.

Every registration can be removed: `unregister`, `unregisterPrefix`, `unregisterTag`, `unregisterNamespace`,
`unregisterMapDecoration`, `unregisterFilter`.

## Dimensions

```java
VerdantHorizonsDimensionApi.register(id, DimensionStyle.builder()
        .label("mymod.dimension.aether")   // translation key of the name under the minimap
        .showLabel(true)                    // not shown in the overworld by default
        .hasSurface(true)                   // buried structures are checked against the ground, as in the overworld
        .mapsEnabled(true)                  // false: no minimap and nothing discovered there
        .build());
VerdantHorizonsDimensionApi.registerPrefix("mymod", "dungeon_", style);
VerdantHorizonsDimensionApi.registerNamespace("mymod", style);
VerdantHorizonsDimensionApi.linkMaps(overworldId, mirrorId);   // a map made in either works in both, same coordinates
```

A dimension is given by its own id, not its dimension type's. Exact id wins over the longest prefix, then the
namespace. Removal: `unregister`, `unregisterPrefix`, `unregisterNamespace`, `unlinkMaps`.

`registerDefault(id, style)` gives a dimension base data instead: it is used only for the fields that no registration
(nor the modpack's config) sets, and only for that exact id. It is for a mod that ships data for dimensions it does not
own; Explorer Map hands over the look of the three vanilla ones this way, from its own `verdanthorizons` entrypoint.
Remove one with `unregisterDefault`.

### Linked maps

A map belongs to the dimension it was made in. `linkMaps` lets it be shown and explored in another too. For more than
two exact ids at the same coordinates, build a `DimensionLink`:

```java
var overworld = DimensionSelector.exact("minecraft", "overworld");

// A nether-like dimension where one block is worth 8 of the overworld's. Overworld maps work there with the
// player's position times 8, and maps made there work in the overworld with it divided by 8.
VerdantHorizonsDimensionApi.linkMaps(DimensionLink.twoWay(overworld, DimensionSelector.exact("mymod", "hell")).withScale(8));

// Overworld maps work in every dimension of the mod whose id starts with "dungeon_", but not the other way.
VerdantHorizonsDimensionApi.linkMaps(DimensionLink.oneWay(overworld, DimensionSelector.prefix("mymod", "dungeon_")));
```

`scale` is how many blocks of `from`'s coordinates one block of `to`'s is (1/32 to 32). Of several links that fit, the
one with the narrowest selectors counts (an exact id over a prefix, a longer prefix over a shorter one), and of equals
the one made last. Links are not passed on from pair to pair. Linking again replaces the earlier link, and
`unlinkMaps(link)` ends it whatever scale it had.

In a linked dimension the map is drawn and explored at the player's position times the scale: a block seen where one
block is worth many covers that many pixels of the map. Vanilla paints a map only in the dimension it was made in, so
there it keeps the colors it had. Structure waypoints and banner labels still belong to the map's own dimension.

### Without code: `config/verdanthorizons-dimensions.json`

Vanilla has no tags for dimensions, so a modpack styles and links them in a config file instead. It is read on the
client and the server, which both need it (links and `mapsEnabled` act on both), so put the same file on both. It is
created empty the first time. It is read after every mod's registrations, so it replaces what a mod registered for the
same dimension. A mod that registers dimension styles in code should do so in `registerCommon`, not `registerClient`,
or the file will not be able to replace them.

```json
{
  "dimensions": [
    { "match": "mymod:aether", "label": "mymod.dimension.aether", "showLabel": true, "hasSurface": true },
    { "match": "mymod:dungeon_*", "mapsEnabled": false },
    { "match": "othermod:*", "showLabel": false }
  ],
  "links": [
    { "from": "minecraft:overworld", "to": "mymod:hell", "scale": 8 },
    { "from": "minecraft:overworld", "to": "mymod:dungeon_*", "bothWays": false }
  ]
}
```

`match`, `from` and `to` are `namespace:path` for one dimension, `namespace:start*` for those whose path starts with
that, and `namespace:*` for a whole namespace. A style needs `match` and at least one of `label`, `showLabel`,
`hasSurface`, `mapsEnabled`. A link needs `from` and `to`, and has `scale` 1 and `bothWays` true unless it says
otherwise. An entry that cannot be used is logged and skipped, and the others still apply. Keys that start with `_` are
comments.

## Waypoints (server)

```java
MapId map = stack.get(DataComponents.MAP_ID);
AddResult result = VerdantHorizonsWaypointApi.add(server, map,
        WaypointSpec.of("The old mill", 120, -340).withIcon("mymod:quest").withOwner(player.getUUID()));
VerdantHorizonsWaypointApi.remove(server, map, result.id());
List<MapWaypoint> all = VerdantHorizonsWaypointApi.list(server, map);
```

- No owner: everyone with the map sees it once they have discovered the spot. With an owner: only that player and
  whoever they share it with, and it takes one of their waypoint slots.
- A locked map takes none; a tile takes at most 512; the position must be on the map or a tile expanded from it.
  `AddResult.status()` says which: `ADDED`, `NO_SUCH_MAP`, `LOCKED`, `OUTSIDE_MAP`, `TOO_MANY`.
- Adding with an id the map already has replaces that waypoint, wherever it was, so a mod can keep markers current.
- The name is plain text, at most 64 characters.

## Events (server)

```java
VerdantHorizonsEvents.WAYPOINT_CHANGED.register((change, dimension, map, waypoint) -> { /* ADDED, CHANGED, REMOVED */ });
VerdantHorizonsEvents.MAP_DISCOVERED.register((player, dimension, map, newPixels, discoveredPixels) -> { });
VerdantHorizonsEvents.MAP_EXPANDED.register((player, dimension, map, expansion, direction, highDetail) -> { });
VerdantHorizonsEvents.MAP_LOCKED.register((dimension, map, locked, tiles) -> { });
VerdantHorizonsEvents.MAP_ZOOMED_OUT.register((dimension, map, zoomedOut) -> { });
```

`WAYPOINT_CHANGED` fires for every change, whoever made it: a player, a structure, a banner, a map target or the
waypoint API. It does not fire for the waypoints of a map that is copied as a whole. `MAP_DISCOVERED` fires when a
player discovers more of a map tile, with how many pixels were new and how many of the tile's 16384 they have now.

`MAP_EXPANDED` fires when a player joins a tile to a map (and has paid for it), with the side it was joined on.
`MAP_LOCKED` and `MAP_ZOOMED_OUT` fire when vanilla replaces a map with a locked copy or a zoomed-out map under a new
map id, once the mod has carried over what it keeps for it, so a mod that keeps its own data by map id can do the same.
There is no player, since the map may be locked at a table or in a crafting grid; for a lock, `tiles` maps each
expansion tile of the map to its locked copy, the map itself first.

A listener that throws is logged and skipped.

## Costs (server)

Without a provider, locking a map costs a glass pane, copying it an empty map and zooming it out a paper, plus more of
the same for a map with expansion tiles as the config says, and expanding it costs the configured paper. A provider
changes that:

```java
VerdantHorizonsCostApi.registerTableCost((player, action, map, payment, tiles, defaultCount) ->
        action == TableAction.ZOOM_OUT ? OptionalInt.of(1 + tiles) : OptionalInt.empty());
VerdantHorizonsCostApi.registerExpansionPaperCost((player, map, tiles, defaultCost) -> OptionalInt.of(1 + tiles));
```

- `registerTableCost` sets how many of the lower slot's item one craft takes, for `LOCK` (glass pane), `CLONE` (empty
  map) and `ZOOM_OUT` (paper): at least 1, which is vanilla's price, and at most a stack. It gets copies of the stacks.
- `registerExpansionPaperCost` sets the paper an expansion takes, from 1 to 64. The player is shown the price when they
  hold the map and after each expansion; the server charges what it works out when they ask.
- Providers are asked highest priority first, then the one registered last; the first to answer decides, and an empty
  answer leaves it to the next. Creative players pay nothing. `unregisterTableCost` and `unregisterExpansionPaperCost`
  remove a provider.
