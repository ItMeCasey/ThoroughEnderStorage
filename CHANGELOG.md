# Changelog

## 2026.12.4

- Fixed: on Minecraft 26.1.2, 26.2 and 26.3, everything in Ender Chests and Ender Bags was gone after a restart. Items that are still in the world's save come back. Enchanted items do not, because the old version never saved them, and neither do items from before a restart after which an Ender Chest, Ender Bag or Ender Tank was used.
- Fixed: moving a world from Minecraft 1.21.1 to 26.x left the contents of Ender Chests, Ender Bags and Ender Tanks behind, and reset the colors and owner of placed chests and tanks. Worlds already opened on 26.x with an older version of the mod are not changed.
- Fixed: Shift+Right-Click on an Ender Chest with an Ender Bag did not link the bag, so bags could not leave the default code and Auto-Pickup did nothing.
- Fixed: on Minecraft 26.1.2, 26.2 and 26.3, using a bucket with a fish or axolotl on an Ender Tank deleted the animal.
- Fixed: scrolling in a chest with more than 54 slots could show the wrong items.
- Fixed: upgrading an Ender Bag removed its link and Auto-Pickup setting.
- Fixed: Auto-Pickup could take items meant for another player.
- Fixed: a modified client could change Ender Chests and Ender Tanks from any distance.
- Fixed: on NeoForge 26.1.2, 26.2 and 26.3, a pipe could delete or duplicate the fluid in an Ender Tank, for example when a smaller tank shared the code of a larger one.
- Fixed: on Fabric and NeoForge 26.x, a canceled pipe transfer could leave the wrong items in a slot shared by several Ender Chests.
- Fixed: on Forge and NeoForge, pipes kept using an Ender Chest's old colors after you changed them, or a chest you had removed.
- Fixed: on NeoForge and Fabric 1.21.1, 26.1.2, 26.2 and 26.3, a dedicated server crashed while loading the mod.
- Fixed: on Minecraft 1.21.1, none of the mod's recipes loaded.
- Fixed: on Fabric, the mod logged a mixin configuration error at startup.
- Fixed: Ender Chests and Ender Tanks dropped nothing when mined in survival.
- Fixed: on Fabric, pipes could duplicate or delete the fluid in an Ender Tank.
- Fixed: on Forge 26.1.2, 26.2 and 26.3, pipes did not connect to Ender Chests and Ender Tanks.
- Fixed: on Forge and NeoForge 1.21.1, the color bands on Ender Bags had no color.
- Replaced calls that Minecraft, NeoForge and the Fabric API have deprecated.
- Forge 26.2 servers need Forge 65.1.10 or newer; Forge 65.1.7 itself crashes on a dedicated server.

## 2026.12.3

- Fixed: on Forge 1.21.1, 26.1.2, 26.2 and 26.3, a dedicated server crashed while loading the mod.

## 2026.12.2

- Fixed: the combined jars did not work on most Minecraft versions. There is now one jar for each mod loader and Minecraft version.
- Fixed: on Forge, the mod's textures, models and other files were not loaded.
- Fixed: on Minecraft 26.3, left click did not work on the Ender Chest scrollbar or in the storage configuration screen. Minecraft 26.3 numbers the mouse buttons 1 (left), 2 (middle) and 3 (right).

## 2026.12.1
- Initial release of **Thorough Ender Storage** for Fabric, Forge, and NeoForge (`1.21.1`, `26.1.2`, `26.2`, `26.3`).
- 5 upgradeable tiers of Ender Chests (27–135 slots), any-fluid Ender Tanks (16k–256k mB), and synced Ender Bags.
- 3-color frequency codes (`16 × 16 × 16` = 4,096 channels) and `Public`, `Personal`, and `Team` access scopes.
- Bag Settings GUI with **Auto-Pickup** routing into synced Ender Chests.
- Modern dark-glass UI with scrollable >54-slot chests, hamburger (`≡`) config buttons, and full **Barely Sorts** button-spacing compatibility.
