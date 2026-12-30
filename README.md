# Minecraft Java by Dimonix

An original Java voxel sandbox game for desktop computers, with a Java-Edition-inspired interface and controls.

> Independent project by Dimonix. Not affiliated with Mojang or Microsoft. It will use original code, branding, UI artwork, textures and sounds—not Minecraft's proprietary files or Xbox branding assets.

## Target platforms

- **Windows PC:** primary target and first release.
- **Other desktop operating systems:** possible later, if the build and testing pipeline supports them.
- **No mobile or Xbox target is planned for this Java project.**

## Startup and interface

The game will have an original cinematic console-style startup screen inspired by the presentation of console games. It may use a custom animation, sound and Dimonix logo. It will not reproduce the official Xbox splash screen, logo animation or proprietary audio.

The Java-inspired desktop UI will focus on:
- Keyboard and mouse controls
- Compact desktop menus
- Slot-based hotbar and inventory
- Video, audio and input settings

## Planned gameplay

- Block-based 3D worlds and procedural terrain
- First-person movement, camera and collision
- Mining and placing blocks
- Hotbar, inventory and crafting
- Survival and Creative modes
- Health, hunger, day/night and creatures
- World save/load
- Graphics, audio and control settings

## Development roadmap

1. **Windows prototype:** startup screen, main menu, player, camera and a small block world.
2. Chunk generation, mining, placement and hotbar.
3. Inventory, crafting and world persistence.
4. Survival systems, creatures, sound and settings.
5. Performance tuning, packaging and Windows testing.

## Technology

- Java 21+
- Gradle
- Desktop 3D rendering stack

This is a staged roadmap. Features are not considered complete until implemented and tested.
## Current Windows prototype

The repository now includes a Java desktop shell: a Dimonix-branded startup screen followed by a main menu with Play, Settings and About entries. This is an interface milestone only; the 3D world, player and block mechanics are not implemented yet. The Play entry currently displays a milestone notice.

### Build on Windows

1. Install a 64-bit JDK 21.
2. Install Gradle 8.10.2 or newer compatible Gradle 8.x.
3. Open PowerShell in the repository folder and run:

```powershell
gradle build
gradle run
```

A GitHub Actions workflow also builds the project on pushes to `main`; download its JAR artifact from the successful workflow run.
