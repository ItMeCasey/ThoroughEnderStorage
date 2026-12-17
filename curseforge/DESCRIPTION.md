![Thorough Ender Storage](https://raw.githubusercontent.com/ItMeCasey/ThoroughEnderStorage/main/branding/banners/banner.png)

[![Discord](https://img.shields.io/badge/Discord-Join-5865F2?logo=discord&logoColor=white)](https://discord.gg/znJTRvWX6w) [![Wiki](https://img.shields.io/badge/Wiki-Read-2ea44f)](https://itmecasey.com/wiki/thoroughenderstorage/)

**Tiered Ender Chests, any-fluid Ender Tanks, and synced Auto-Pickup Ender Bags with 3-color frequency codes and Public, Personal, and Team scopes.**

Thorough Ender Storage expands vanilla Ender Storage into a 5-tier cross-dimensional item and fluid network. Set a 3-color frequency code, choose **Public**, **Personal**, or **Team** access, upgrade capacities in-place, and link portable Ender Bags to any chest on your network.

![In-Game Showcase](https://raw.githubusercontent.com/ItMeCasey/ThoroughEnderStorage/main/branding/banners/features.png)

![Features](https://raw.githubusercontent.com/ItMeCasey/ThoroughEnderStorage/main/branding/banners/h_features.png)

- **3-Color Frequency Codes:** 16×16×16 = 4,096 unique channels per scope and tier, displayed right on the block latches and inside the GUI.
- **Public, Personal & Team Scopes:** Keep frequencies shared server-wide (**Public**), locked to yourself (**Personal**), or shared with your **Team** (vanilla scoreboard teams + FTB Teams when installed).
- **Any-Fluid Ender Tanks:** Store and transfer any vanilla or modded fluid with live rendered fluid levels using the fluid's actual texture and tint.
- **Modern Dark-Glass GUIs:** Clean dark-glass panels with a usable scrollbar on large chests (>54 slots), 3-color code swatches, and a **hamburger (`≡`)** config button.
- **Automation Friendly:** Full hopper, pipe, and transfer API support on both Ender Chests and Ender Tanks (Fabric Transfer API, Forge Capabilities, NeoForge Capabilities/Transfer).

![Tiers & Upgrades](https://raw.githubusercontent.com/ItMeCasey/ThoroughEnderStorage/main/branding/banners/h_tiers.png)

Every chest, tank, and bag comes in 5 tiers, and chests/tanks can be upgraded in-place using **Tier Upgrade** items:

| Tier | Chest Slots | Tank Capacity |
|---|---|---|
| **Basic** | 27 (3 rows) | 16,000 mB (16 Buckets) |
| **Copper** | 54 (6 rows) | 32,000 mB (32 Buckets) |
| **Iron** | 81 (9 rows) *(scrollable)* | 64,000 mB (64 Buckets) |
| **Gold** | 108 (12 rows) *(scrollable)* | 128,000 mB (128 Buckets) |
| **Diamond / Ultimate** | 162 (18 rows) *(scrollable)* | 256,000 mB (256 Buckets) |

*(Upgrading a placed chest or tank preserves its contents, scope, and frequency code.)*

![Bags & Controls](https://raw.githubusercontent.com/ItMeCasey/ThoroughEnderStorage/main/branding/banners/h_controls.png)

- **Sync Bag to Chest:** **Shift+Right-Click** a placed Ender Chest with an Ender Bag to bind the bag to that chest's tier, scope, and 3-color code.
- **Open Anywhere:** **Right-Click** with a synced Ender Bag to access its chest inventory from anywhere, even across dimensions.
- **Bag Settings & Auto-Pickup:** **Shift+Right-Click** in the air (or click the **hamburger `≡`** button inside the bag UI) to toggle **Auto-Pickup**. When enabled, picked-up items route straight into your synced Ender Bag inventory.
- **Block Configuration:** Click the **hamburger (`≡`)** button inside any chest or tank UI to change **Scope** (`Public` / `Personal` / `Team`) and pick each of the 3 frequency colors.

![Compatibility](https://raw.githubusercontent.com/ItMeCasey/ThoroughEnderStorage/main/branding/banners/h_compat.png)

- **Multi-Loader & Multi-Version:** One universal JAR per loader (**Fabric**, **Forge**, **NeoForge**) covering **Minecraft 1.21.1, 26.1.2, 26.2, and 26.3**.
- **Barely Sorts:** Fully compatible — container buttons sit clear of Barely Sorts' sort and settings buttons with zero overlap.
- **FTB Teams & Vanilla Teams:** Team scope integrates with vanilla scoreboard teams out of the box and supports FTB Teams when present.

![FAQ](https://raw.githubusercontent.com/ItMeCasey/ThoroughEnderStorage/main/branding/banners/h_faq.png)

**Do different tiers share inventories on the same code?** Each tier maintains its own capacity-matched inventory for a given scope + code, so upgrading or placing another chest of the same tier and code shares cleanly without truncation.

**Can tanks hold modded fluids?** Yes — Ender Tanks accept any fluid registered in Minecraft's fluid registry.

**Can I use this in my modpack?** Yes, it is MIT licensed.

- **Wiki:** [itmecasey.com/wiki/thoroughenderstorage](https://itmecasey.com/wiki/thoroughenderstorage/)
- **Source & Issues:** [GitHub](https://github.com/ItMeCasey/ThoroughEnderStorage)
