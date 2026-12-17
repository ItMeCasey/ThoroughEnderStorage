![Thorough Ender Storage](branding/banners/banner.png)

[![Discord](https://img.shields.io/badge/Discord-Join-5865F2?logo=discord&logoColor=white)](https://discord.gg/znJTRvWX6w) [![Wiki](https://img.shields.io/badge/Wiki-Read-2ea44f)](https://itmecasey.com/wiki/thoroughenderstorage/)

**Tiered Ender Chests, any-fluid Ender Tanks, and synced Auto-Pickup Ender Bags with 3-color frequency codes and Public, Personal, and Team scopes.**

- **Wiki:** [https://itmecasey.com/wiki/thoroughenderstorage/](https://itmecasey.com/wiki/thoroughenderstorage/)
- **Loaders:** Fabric, Forge, NeoForge *(one universal JAR per loader)*
- **Minecraft Versions:** `1.21.1`, `26.1.2`, `26.2`, `26.3`
- **License:** MIT

![In-Game Showcase](branding/banners/features.png)

## Features

- **5 Upgradeable Tiers:** Basic (27 slots / 16 B), Copper (54 slots / 32 B), Iron (81 slots / 64 B), Gold (108 slots / 128 B), and Diamond / Ultimate (162 slots / 256 B). Upgrade placed blocks in-place without losing contents, scope, or color code.
- **3-Color Frequency Codes:** 4,096 unique channels (`16 × 16 × 16`) per scope and tier, rendered directly on chest/tank latches and in GUIs.
- **Access Scopes:** `Public`, `Personal`, and `Team` (vanilla scoreboard teams + FTB Teams support).
- **Any-Fluid Ender Tanks:** Accepts any vanilla or modded fluid with live rendered fluid levels using the fluid's own texture and tint.
- **Synced Ender Bags + Auto-Pickup:** Shift+Right-Click any chest with a bag to sync it. Open from anywhere, or toggle **Auto-Pickup** via Shift+Right-Click in the air (or the hamburger `≡` button inside the bag GUI).
- **Modern Dark-Glass UI & Scrollbars:** Scrollable chest grids (>54 slots), stylized buttons, hamburger config menu, and full **Barely Sorts** button-spacing compatibility.

## Building from Source

Requires **Java 21** (for `1.21.1`) and **Java 25** (for `26.1.2`–`26.3`).

```powershell
.\gradlew.bat :core:test buildCombinedJars --no-daemon
```

Combined universal loader JARs are output to `build/libs/`:
- `ThoroughEnderStorage-fabric-1.21.1-26.3-<version>.jar`
- `ThoroughEnderStorage-forge-1.21.1-26.3-<version>.jar`
- `ThoroughEnderStorage-neoforge-1.21.1-26.3-<version>.jar`
