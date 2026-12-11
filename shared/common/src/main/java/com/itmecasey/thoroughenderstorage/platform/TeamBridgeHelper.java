package com.itmecasey.thoroughenderstorage.platform;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.scores.PlayerTeam;

import java.lang.reflect.Method;
import java.util.Optional;
import java.util.UUID;

/**
 * Resolves player teams using FTB Teams (if installed via soft-reflection) with automatic fallback
 * to Vanilla Scoreboard Teams (/team).
 */
public final class TeamBridgeHelper {
    private TeamBridgeHelper() {}

    public static String getTeamId(ServerPlayer player) {
        String ftbId = tryGetFtbTeamId(player.getUUID());
        if (!ftbId.isEmpty()) {
            return "ftb:" + ftbId;
        }
        PlayerTeam vanillaTeam = player.getTeam();
        if (vanillaTeam != null) {
            return "vanilla:" + vanillaTeam.getName();
        }
        return "";
    }

    public static String getTeamDisplayName(MinecraftServer server, String teamId) {
        if (teamId == null || teamId.isEmpty()) return "";
        if (teamId.startsWith("vanilla:")) {
            String name = teamId.substring("vanilla:".length());
            PlayerTeam team = server.getScoreboard().getPlayerTeam(name);
            return team != null ? team.getDisplayName().getString() : name;
        }
        if (teamId.startsWith("ftb:")) {
            String ftbName = tryGetFtbTeamName(teamId.substring("ftb:".length()));
            return ftbName.isEmpty() ? teamId.substring("ftb:".length()) : ftbName;
        }
        return teamId;
    }

    private static String tryGetFtbTeamId(UUID playerUuid) {
        try {
            Class<?> apiClass = Class.forName("dev.ftb.mods.ftbteams.api.FTBTeamsAPI");
            Method apiMethod = apiClass.getMethod("api");
            Object api = apiMethod.invoke(null);
            Method isLoaded = api.getClass().getMethod("isManagerLoaded");
            if (!(Boolean) isLoaded.invoke(api)) return "";
            Object manager = api.getClass().getMethod("getManager").invoke(api);
            @SuppressWarnings("unchecked")
            Optional<Object> optTeam = (Optional<Object>) manager.getClass()
                    .getMethod("getTeamForPlayerID", UUID.class)
                    .invoke(manager, playerUuid);
            if (optTeam.isPresent()) {
                Object team = optTeam.get();
                Object id = team.getClass().getMethod("getId").invoke(team);
                return id != null ? id.toString() : "";
            }
        } catch (Throwable ignored) {
        }
        return "";
    }

    private static String tryGetFtbTeamName(String uuidStr) {
        try {
            UUID teamUuid = UUID.fromString(uuidStr);
            Class<?> apiClass = Class.forName("dev.ftb.mods.ftbteams.api.FTBTeamsAPI");
            Object api = apiClass.getMethod("api").invoke(null);
            Object manager = api.getClass().getMethod("getManager").invoke(api);
            @SuppressWarnings("unchecked")
            Optional<Object> optTeam = (Optional<Object>) manager.getClass()
                    .getMethod("getTeamByID", UUID.class)
                    .invoke(manager, teamUuid);
            if (optTeam.isPresent()) {
                Object team = optTeam.get();
                Object comp = team.getClass().getMethod("getName").invoke(team);
                return comp != null ? comp.toString() : "";
            }
        } catch (Throwable ignored) {
        }
        return "";
    }
}
