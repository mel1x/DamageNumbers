<img width="2172" height="724" alt="banner" src="https://github.com/user-attachments/assets/52c62a01-8ed5-4f99-8bdf-709217276fc2" />


# DamageNumbers

DamageNumbers is a Fabric mod that displays configurable floating damage values at world-space hit locations.

## Features

- Styles for separate damage ranges.
- Built-in and user presets.
- Solid colors and directional gradients.
- Custom TTF and OTF fonts.
- Configurable scale, outline, lifetime, animation, and spawn radius.
- Optional tracking of damage from every source.
- Live previews in the Mod Menu settings screen.

## Requirements

- **Minecraft:** 1.20.1, 1.21.1–1.21.11, 26.1, 26.1.1, 26.1.2, 26.2, or 26.3 (use the matching JAR).
- **Fabric Loader & Fabric API** for your Minecraft version. The 26.3 build requires Fabric Loader 0.19.5 or newer.
- **Mod Menu** (for in-game settings entry)

## Installation

1. Install Fabric Loader & Fabric API for **Minecraft**.
2. Put this mod’s JAR into your `mods/` folder.
3. Add **Mod Menu** for an in-game settings UI.

## Configuration

### In-game
After **Mod Menu** are installed:
- Open **Mods → DamageNumbers → Configure**.

## Building

Use JDK 25 to build every supported version:

```powershell
.\gradlew.bat buildAll
```

Build one version with its Gradle task:

```powershell
.\gradlew.bat :versions:mc1_21_11:build
```

For Minecraft 26.3:

```powershell
.\gradlew.bat :versions:mc26_3:build
```

This produces `versions/mc26_3/build/libs/damage-numbers-1.1+mc26.3.jar`.
The 26.3 build uses Fabric API 0.162.0+26.3, Mod Menu 21.0.0, and Java 25.

Release JARs are collected in `build/releases/`. Per-version JARs and source archives remain in
`versions/<version>/build/libs/`.

## Credits & Attribution

- **Original author & idea credit:** [mel1x](https://www.curseforge.com/members/mel1x/projects)

## License

DamageNumbers is available under the [MIT License](LICENSE). Bundled fonts retain their licenses in `META-INF/licenses/damage-numbers/`.
