package com.verdanthorizons.api;

/**
 * A way for another mod to register with Explorer Map without depending on it at run time. A mod lists a class that
 * implements this under the {@code verdanthorizons} entrypoint in its {@code fabric.mod.json}:
 *
 * <pre>{@code
 * "entrypoints": {
 *   "main": [ "com.example.MyMod" ],
 *   "verdanthorizons": [ "com.example.MyVerdantHorizonsPlugin" ]
 * }
 * }</pre>
 *
 * <pre>{@code
 * public class MyVerdantHorizonsPlugin implements VerdantHorizonsEntrypoint {
 *     @Override
 *     public void registerCommon() {
 *         VerdantHorizonsStructureApi.register(Identifier.fromNamespaceAndPath("mymod", "crypt"),
 *                 StructureStyle.of("mymod:crypt", 0xFF88AA55));
 *     }
 *
 *     @Override
 *     public void registerClient() {
 *         VerdantHorizonsApi.registerWaypointIcon("mymod:crypt", Identifier.fromNamespaceAndPath("mymod", "textures/gui/crypt.png"));
 *     }
 * }
 * }</pre>
 *
 * <p>Fabric only loads the class if Explorer Map is installed, so the rest of the mod never touches Explorer Map's
 * classes and needs no check for it. Calling the APIs from the mod's own initializer still works too.
 *
 * <p>Both methods are called once, at the end of Explorer Map's own initialization, so everything the APIs use is
 * ready. A failure in one is logged and does not stop the other mods' plugins or the game.
 */
public interface VerdantHorizonsEntrypoint {

    /**
     * Called on the client and the dedicated server, as part of the mod's main initialization. For the APIs that work
     * on both: structures, dimensions, waypoints and events.
     */
    default void registerCommon() {}

    /**
     * Called on the client only, after {@link #registerCommon()}, as part of its client initialization. For what only
     * the client has: biome colors and waypoint icons. Safe to use classes that exist only on the client.
     */
    default void registerClient() {}
}
