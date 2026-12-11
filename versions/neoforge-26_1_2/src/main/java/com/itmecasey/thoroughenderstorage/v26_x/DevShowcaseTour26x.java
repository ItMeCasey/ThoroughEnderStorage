package com.itmecasey.thoroughenderstorage.v26_x;

import com.itmecasey.thoroughenderstorage.ModConstants;
import com.itmecasey.thoroughenderstorage.block.AbstractEnderStorageBlock;
import com.itmecasey.thoroughenderstorage.block.EnderChestBlockEntity;
import com.itmecasey.thoroughenderstorage.block.EnderTankBlockEntity;
import com.itmecasey.thoroughenderstorage.core.ColorCode;
import com.itmecasey.thoroughenderstorage.core.StorageScope;
import com.itmecasey.thoroughenderstorage.core.StorageTier;
import com.itmecasey.thoroughenderstorage.item.EnderBagItem;
import com.itmecasey.thoroughenderstorage.platform.VersionBridge;
import com.itmecasey.thoroughenderstorage.registry.ModRegistry;
import com.itmecasey.thoroughenderstorage.storage.FrequencyFluidTank;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.level.material.Fluids;
import org.lwjgl.glfw.GLFW;

/**
 * Dev-only hidden-window screenshot tour for verifying 5-tier Chests, Tanks, color codes, and fluid levels.
 * Active when {@code -Dthoroughenderstorage.captureTour=true}.
 */
public final class DevShowcaseTour26x {
    private static final boolean TOUR_ENABLED = "true".equalsIgnoreCase(System.getProperty("thoroughenderstorage.captureTour"));
    private static final boolean SMOKE_ENABLED = "true".equalsIgnoreCase(System.getProperty("thoroughenderstorage.smokeExit"));

    private static boolean windowHidden = false;
    private static boolean worldLaunched = false;
    private static boolean scenePrepared = false;
    private static boolean finished = false;
    private static int waitTicks = 0;
    private static int settleTicks = 0;
    private static int shotStep = 0;

    private DevShowcaseTour26x() {}

    public static void hideWindowIfTest() {
        if ((TOUR_ENABLED || SMOKE_ENABLED) && !windowHidden) {
            windowHidden = true;
            try {
                GLFW.glfwHideWindow(Minecraft.getInstance().getWindow().handle());
            } catch (Throwable ignored) {
            }
        }
    }

    public static void onScreen(Screen screen) {
        hideWindowIfTest();
        if (SMOKE_ENABLED && screen instanceof TitleScreen) {
            ModConstants.LOGGER.info("Thorough Ender Storage NeoForge 26.x hidden smoke test passed, stopping client.");
            Minecraft.getInstance().stop();
            return;
        }
        if (!TOUR_ENABLED || finished || worldLaunched) {
            return;
        }
        if (screen instanceof TitleScreen) {
            worldLaunched = true;
            Minecraft mc = Minecraft.getInstance();
            ModConstants.LOGGER.info("DevShowcaseTour: Creating flat world for hidden screenshot capture...");
            mc.createWorldOpenFlows().createFreshLevel(
                    "tes_tour_" + System.currentTimeMillis(),
                    new LevelSettings(
                            "tes_tour",
                            GameType.CREATIVE,
                            new LevelSettings.DifficultySettings(Difficulty.PEACEFUL, false, false),
                            true,
                            WorldDataConfiguration.DEFAULT
                    ),
                    new WorldOptions(1L, false, false),
                    registries -> registries.lookupOrThrow(Registries.WORLD_PRESET)
                            .getOrThrow(WorldPresets.FLAT).value().createWorldDimensions(),
                    screen
            );
        }
    }

    public static void onTick() {
        if (!TOUR_ENABLED || finished) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || (shotStep < 3 && mc.screen != null)) {
            return;
        }
        if (mc.mouseHandler.isMouseGrabbed()) {
            mc.mouseHandler.releaseMouse();
        }

        if (!scenePrepared) {
            if (++waitTicks < 40) {
                return;
            }
            scenePrepared = true;
            setupShowcaseScene(mc);
            settleTicks = 30;
            return;
        }

        if (settleTicks > 0) {
            settleTicks--;
            return;
        }

        if (shotStep == 0) {
            ModConstants.LOGGER.info("DevShowcaseTour: Capturing tes_chests_and_tanks.png");
            Screenshot.grab(mc.gameDirectory, "tes_chests_and_tanks.png", mc.getMainRenderTarget(), 1, msg -> {});
            shotStep = 1;
            settleTicks = 10;
            // Move camera behind Tanks facing North-South (yaw 180) for unobstructed Tank closeup
            MinecraftServer server = mc.getSingleplayerServer();
            if (server != null) {
                server.execute(() -> {
                    ServerPlayer sp = server.getPlayerList().getPlayers().getFirst();
                    sp.teleportTo(server.overworld(), 2.0, -58.4, 5.2, java.util.Set.of(), 180f, 16f, false);
                });
            }
            return;
        }

        if (shotStep == 1) {
            ModConstants.LOGGER.info("DevShowcaseTour: Capturing tes_tanks_closeup.png");
            Screenshot.grab(mc.gameDirectory, "tes_tanks_closeup.png", mc.getMainRenderTarget(), 1, msg -> {});
            shotStep = 2;
            settleTicks = 10;
            mc.options.hideGui = false;
            MinecraftServer server = mc.getSingleplayerServer();
            if (server != null) {
                server.execute(() -> {
                    ServerPlayer sp = server.getPlayerList().getPlayers().getFirst();
                    StorageTier[] tiers = StorageTier.values();
                    for (int i = 0; i < tiers.length; i++) {
                        ItemStack bag = new ItemStack(ModRegistry.BAG_ITEMS.get(tiers[i]).get());
                        if (server.overworld().getBlockEntity(new BlockPos(i, -60, 0)) instanceof EnderChestBlockEntity chestBe) {
                            EnderBagItem.syncToBlockEntity(bag, chestBe);
                        }
                        sp.getInventory().setItem(i, bag);
                    }
                    sp.getInventory().setSelectedSlot(4);
                    sp.teleportTo(server.overworld(), 2.0, -58.2, -3.5, java.util.Set.of(), 0f, 16f, false);
                });
            }
            return;
        }

        if (shotStep == 2) {
            ModConstants.LOGGER.info("DevShowcaseTour: Capturing tes_bags_in_hand.png");
            Screenshot.grab(mc.gameDirectory, "tes_bags_in_hand.png", mc.getMainRenderTarget(), 1, msg -> {});
            shotStep = 3;
            settleTicks = 12;
            MinecraftServer server = mc.getSingleplayerServer();
            if (server != null) {
                server.execute(() -> {
                    ServerPlayer sp = server.getPlayerList().getPlayers().getFirst();
                    BlockPos chestPos = new BlockPos(4, -60, 0);
                    var state = server.overworld().getBlockState(chestPos);
                    state.useWithoutItem(server.overworld(), sp, new BlockHitResult(Vec3.atCenterOf(chestPos), Direction.NORTH, chestPos, false));
                });
            }
            return;
        }

        if (shotStep == 3) {
            ModConstants.LOGGER.info("DevShowcaseTour: Capturing tes_gui_chest.png");
            Screenshot.grab(mc.gameDirectory, "tes_gui_chest.png", mc.getMainRenderTarget(), 1, msg -> {});
            shotStep = 4;
            settleTicks = 12;
            MinecraftServer server = mc.getSingleplayerServer();
            if (server != null) {
                server.execute(() -> {
                    ServerPlayer sp = server.getPlayerList().getPlayers().getFirst();
                    BlockPos tankPos = new BlockPos(1, -60, 2);
                    var state = server.overworld().getBlockState(tankPos);
                    state.useWithoutItem(server.overworld(), sp, new BlockHitResult(Vec3.atCenterOf(tankPos), Direction.NORTH, tankPos, false));
                });
            }
            return;
        }

        if (shotStep == 4) {
            ModConstants.LOGGER.info("DevShowcaseTour: Capturing tes_gui_tank.png");
            Screenshot.grab(mc.gameDirectory, "tes_gui_tank.png", mc.getMainRenderTarget(), 1, msg -> {});
            shotStep = 5;
            settleTicks = 10;
            VersionBridge.Holder.get().openConfigScreen(
                    new BlockPos(4, -60, 0),
                    StorageScope.TEAM,
                    "Builders",
                    new ColorCode(10, 2, 4),
                    false
            );
            return;
        }

        if (shotStep == 5) {
            ModConstants.LOGGER.info("DevShowcaseTour: Capturing tes_gui_config.png");
            Screenshot.grab(mc.gameDirectory, "tes_gui_config.png", mc.getMainRenderTarget(), 1, msg -> {});
            shotStep = 6;
            settleTicks = 10;
            VersionBridge.Holder.get().openBagSettingsScreen(
                    true,
                    StorageScope.TEAM,
                    "Builders",
                    new ColorCode(10, 2, 4)
            );
            return;
        }

        if (shotStep == 6) {
            ModConstants.LOGGER.info("DevShowcaseTour: Capturing tes_gui_bag_settings.png");
            Screenshot.grab(mc.gameDirectory, "tes_gui_bag_settings.png", mc.getMainRenderTarget(), 1, msg -> {});
            finished = true;
            ModConstants.LOGGER.info("DevShowcaseTour: Finished hidden screenshot tour, stopping client.");
            mc.stop();
        }
    }

    private static void setupShowcaseScene(Minecraft mc) {
        mc.options.hideGui = true;
        MinecraftServer server = mc.getSingleplayerServer();
        if (server == null) return;

        server.execute(() -> {
            ServerLevel level = server.overworld();

            // Stone platform
            for (int x = -4; x <= 8; x++) {
                for (int z = -4; z <= 5; z++) {
                    level.setBlockAndUpdate(new BlockPos(x, -61, z), Blocks.POLISHED_DEEPSLATE.defaultBlockState());
                    for (int y = -60; y <= -55; y++) {
                        level.setBlockAndUpdate(new BlockPos(x, y, z), Blocks.AIR.defaultBlockState());
                    }
                }
            }

            StorageTier[] tiers = StorageTier.values();
            int[][] codes = {
                    {9, 3, 11},  // Cyan / Light Blue / Blue
                    {0, 8, 7},   // White / Light Gray / Gray
                    {4, 1, 14},  // Yellow / Orange / Red
                    {5, 9, 3},   // Lime / Cyan / Light Blue
                    {10, 2, 4}   // Purple / Magenta / Yellow
            };

            for (int i = 0; i < tiers.length; i++) {
                StorageTier tier = tiers[i];
                ColorCode code = new ColorCode(codes[i][0], codes[i][1], codes[i][2]);

                // Place Chest at (i, -60, 0)
                BlockPos chestPos = new BlockPos(i, -60, 0);
                level.setBlockAndUpdate(chestPos, ModRegistry.CHEST_BLOCKS.get(tier).get().defaultBlockState()
                        .setValue(AbstractEnderStorageBlock.FACING, Direction.NORTH));
                if (level.getBlockEntity(chestPos) instanceof EnderChestBlockEntity chestBe) {
                    chestBe.loadPreserved(StorageScope.PUBLIC, "", "", code);
                }

                // Place Tank at (i, -60, 2) with alternating Water & Lava at increasing fill levels
                BlockPos tankPos = new BlockPos(i, -60, 2);
                level.setBlockAndUpdate(tankPos, ModRegistry.TANK_BLOCKS.get(tier).get().defaultBlockState()
                        .setValue(AbstractEnderStorageBlock.FACING, Direction.NORTH));
                if (level.getBlockEntity(tankPos) instanceof EnderTankBlockEntity tankBe) {
                    tankBe.loadPreserved(StorageScope.PUBLIC, "", "", code);
                    FrequencyFluidTank tank = tankBe.getServerTank();
                    if (tank != null) {
                        var fluid = (i % 2 == 0) ? Fluids.WATER : Fluids.LAVA;
                        int fillAmt = (int) (tier.tankMillibuckets() * (0.30 + 0.15 * i));
                        tank.fill(fluid, fillAmt, tier, false);
                        tankBe.syncToClients();
                    }
                }
            }

            // Position player looking at the row of 5 Chests + 5 Tanks
            if (!server.getPlayerList().getPlayers().isEmpty()) {
                ServerPlayer sp = server.getPlayerList().getPlayers().getFirst();
                sp.teleportTo(level, 2.0, -58.2, -3.5, java.util.Set.of(), 0f, 16f, false);
            }
        });
    }
}
