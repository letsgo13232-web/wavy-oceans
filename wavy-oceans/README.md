# Wavy Oceans (Fabric, Minecraft 1.21.1)

In any ocean biome:
- Rolling swells bob and shove players, mobs, boats and items in the water.
- Whitecap spray (splashes, cloud puffs, bubble pops) erupts from wave crests around you.
- Moving fast through water kicks up extra splashes.

## Build
1. Install JDK 21 and Gradle (or drop these files into the official Fabric example mod template to get its wrapper).
2. Run `gradle wrapper` once, then `./gradlew build`.
3. Grab `build/libs/wavy-oceans-1.0.0.jar` and put it in your `mods` folder with Fabric Loader + Fabric API.

Dev client: `./gradlew runClient`.

## Tweak
`WaveMath.STRENGTH` controls how intense everything is. Bump it for chaos.

## Note on visual wave geometry
Minecraft bakes water into chunk meshes, so truly animated rolling surfaces need a shader.
Pair this mod with Iris + a shader pack that has water waves (e.g. Complementary, BSL) for the full effect.
