package su.nightexpress.excellentgangs.integration.placeholder;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.OfflinePlayer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import su.nightexpress.excellentgangs.GangsPlugin;
import su.nightexpress.excellentgangs.gang.Gang;
import su.nightexpress.excellentgangs.gang.GangManager;
import su.nightexpress.excellentgangs.gang.GangMember;
import su.nightexpress.excellentgangs.gang.level.GangLevel;
import su.nightexpress.excellentgangs.gang.rank.GangRank;
import su.nightexpress.excellentgangs.registry.GangLevels;
import su.nightexpress.excellentgangs.registry.GangRanks;
import su.nightexpress.nightcore.integration.currency.EconomyBridge;
import su.nightexpress.nightcore.util.NumberUtil;
import su.nightexpress.nightcore.util.time.TimeFormatType;
import su.nightexpress.nightcore.util.time.TimeFormats;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * A real, standalone PlaceholderAPI expansion for ExcellentGangs.
 * <p>
 * This is intentionally SEPARATE from {@link su.nightexpress.excellentgangs.GangsPlaceholders},
 * which only powers NightCore's internal replacement system (menus, dialogs, chat, lang messages).
 * That internal system is never exposed to other plugins. This class is what actually registers
 * with PlaceholderAPI so external plugins (TAB, scoreboards, holograms, DeluxeMenus, etc.) can read
 * live gang data via the standard {@code %gangs_...%} placeholders.
 * <p>
 * Supported placeholders (identifier: "gangs"):
 * <pre>
 * Global
 *   %gangs_total_gangs%
 *   %gangs_total_players%
 *   %gangs_levels_count%
 *
 * Player (the placeholder-request target's own gang membership)
 *   %gangs_player_has_gang%
 *   %gangs_player_is_owner%
 *   %gangs_player_gang_name%
 *   %gangs_player_gang_idname%
 *   %gangs_player_rank%
 *   %gangs_player_rank_id%
 *   %gangs_player_rank_priority%
 *   %gangs_player_online_time%
 *
 * Own gang (shortcuts for the target player's gang)
 *   %gangs_gang_name%            %gangs_gang_idname%          %gangs_gang_owner%
 *   %gangs_gang_level%           %gangs_gang_level_name%      %gangs_gang_members%
 *   %gangs_gang_members_limit%   %gangs_gang_friendly_fire%   %gangs_gang_vault_size%
 *   %gangs_gang_vault_used%      %gangs_gang_bank%            %gangs_gang_bank_&lt;currency&gt;%
 *   %gangs_gang_bank_&lt;currency&gt;_formatted%
 *
 * Bank shortcut (own gang)
 *   %gangs_bank_total%  %gangs_bank_&lt;currency&gt;%  %gangs_bank_&lt;currency&gt;_formatted%
 *
 * Roster of the own gang (1-based index, ordered like the in-game menu: rank desc, then name)
 *   %gangs_member_&lt;index&gt;_name%
 *   %gangs_member_&lt;index&gt;_rank%
 *   %gangs_member_&lt;index&gt;_online%
 *
 * Lookup any gang by its id-name
 *   %gangs_lookup_&lt;idname&gt;_name%          %gangs_lookup_&lt;idname&gt;_owner%
 *   %gangs_lookup_&lt;idname&gt;_level%         %gangs_lookup_&lt;idname&gt;_level_name%
 *   %gangs_lookup_&lt;idname&gt;_members%       %gangs_lookup_&lt;idname&gt;_members_limit%
 *   %gangs_lookup_&lt;idname&gt;_friendly_fire% %gangs_lookup_&lt;idname&gt;_vault_size%
 *   %gangs_lookup_&lt;idname&gt;_bank%
 *
 * Top / leaderboard (metric: level | members | bank, defaults to level)
 *   %gangs_top_&lt;position&gt;_&lt;field&gt;%
 *   %gangs_top_&lt;metric&gt;_&lt;position&gt;_&lt;field&gt;%
 *   e.g. %gangs_top_1_name%, %gangs_top_bank_1_name%, %gangs_top_members_3_owner%
 *
 * Level registry (value = the gang level's numeric value, as configured in levels.yml)
 *   %gangs_level_&lt;value&gt;_name%
 *   %gangs_level_&lt;value&gt;_max_members%
 *   %gangs_level_&lt;value&gt;_vault_size%
 *
 * Rank registry (id = the rank's id, as configured in ranks.yml)
 *   %gangs_rank_&lt;id&gt;_name%
 *   %gangs_rank_&lt;id&gt;_priority%
 * </pre>
 */
public class GangsPlaceholderExpansion extends PlaceholderExpansion {

    // Longest-suffix-first so "level_name" is matched before "level", "members_limit" before "members", etc.
    private static final String[] GANG_FIELDS = new String[]{
        "friendly_fire", "members_limit", "level_name", "vault_size", "vault_used",
        "members", "idname", "owner", "level", "name"
    };

    private final GangsPlugin plugin;

    public GangsPlaceholderExpansion(@NotNull GangsPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean persist() {
        return true;
    }

    @Override
    public boolean canRegister() {
        return true;
    }

    @Override
    public @NotNull String getIdentifier() {
        return "gangs";
    }

    @Override
    public @NotNull String getAuthor() {
        return "NightExpress";
    }

    @Override
    public @NotNull String getVersion() {
        return this.plugin.getDescription().getVersion();
    }

    private @NotNull GangManager manager() {
        return this.plugin.getGangManager();
    }

    @Override
    public String onRequest(OfflinePlayer offlinePlayer, @NotNull String params) {
        String id = params.toLowerCase(Locale.ROOT);

        if (id.equals("total_gangs")) return String.valueOf(manager().getGangs().size());
        if (id.equals("total_players")) return String.valueOf(manager().getGangByMemberMap().size());
        if (id.equals("levels_count")) return String.valueOf(GangLevels.count());

        if (id.startsWith("player_")) return onPlayerRequest(offlinePlayer, id.substring("player_".length()));
        if (id.startsWith("gang_")) return onGangRequest(offlinePlayer == null ? null : manager().getPlayerGang(offlinePlayer.getUniqueId()), id.substring("gang_".length()));
        if (id.startsWith("bank_")) return onBankRequest(offlinePlayer == null ? null : manager().getPlayerGang(offlinePlayer.getUniqueId()), id.substring("bank_".length()));
        if (id.startsWith("member_")) return onMemberRequest(offlinePlayer == null ? null : manager().getPlayerGang(offlinePlayer.getUniqueId()), id.substring("member_".length()));
        if (id.startsWith("lookup_")) return onLookupRequest(id.substring("lookup_".length()));
        if (id.startsWith("top_")) return onTopRequest(id.substring("top_".length()));
        if (id.startsWith("level_")) return onLevelRequest(id.substring("level_".length()));
        if (id.startsWith("rank_")) return onRankRequest(id.substring("rank_".length()));

        return null;
    }

    // ==================== Player ====================

    private @NotNull String onPlayerRequest(@Nullable OfflinePlayer offlinePlayer, @NotNull String sub) {
        if (offlinePlayer == null) return "";

        Gang gang = manager().getPlayerGang(offlinePlayer.getUniqueId());
        GangMember member = manager().getGangMember(offlinePlayer.getUniqueId());

        return switch (sub) {
            case "has_gang" -> gang != null ? "true" : "false";
            case "is_owner" -> gang != null && gang.isOwner(offlinePlayer.getUniqueId()) ? "true" : "false";
            case "gang_name" -> gang == null ? "" : gang.getName();
            case "gang_idname" -> gang == null ? "" : gang.getIdName();
            case "rank" -> member == null ? "" : member.getRank().getName();
            case "rank_id" -> member == null ? "" : member.getRank().getId();
            case "rank_priority" -> member == null ? "" : String.valueOf(member.getRank().getPriority());
            case "online_time" -> member == null ? "" : TimeFormats.formatSince(member.getLastLogin(), TimeFormatType.LITERAL);
            default -> "";
        };
    }

    // ==================== Gang (and its bank) ====================

    private @NotNull String onGangRequest(@Nullable Gang gang, @NotNull String sub) {
        if (gang == null) return "";

        if (sub.equals("bank")) return onBankRequest(gang, "total");
        if (sub.startsWith("bank_")) return onBankRequest(gang, sub.substring("bank_".length()));

        return switch (sub) {
            case "name" -> gang.getName();
            case "idname" -> gang.getIdName();
            case "owner" -> gang.getOwnerName();
            case "level" -> String.valueOf(gang.getLevel().getValue());
            case "level_name" -> gang.getLevel().getDisplayName();
            case "members", "members_count" -> String.valueOf(gang.countMembers());
            case "members_limit" -> String.valueOf(gang.getMembersLimit());
            case "friendly_fire" -> gang.isFriendlyFire() ? "true" : "false";
            case "vault_size" -> String.valueOf(gang.getVaultSize());
            case "vault_used" -> String.valueOf(gang.hasVault() ? gang.getVault().countItems() : 0);
            default -> "";
        };
    }

    private @NotNull String onBankRequest(@Nullable Gang gang, @NotNull String sub) {
        if (gang == null) return "";

        if (sub.equals("total")) return gang.getBank().isEmpty() ? "0" : gang.getBank().formatBalances(", ");

        boolean formatted = sub.endsWith("_formatted");
        String currencyId = formatted ? sub.substring(0, sub.length() - "_formatted".length()) : sub;
        double balance = gang.getBank().getBalance(currencyId);

        if (!formatted) return NumberUtil.format(balance);
        return EconomyBridge.currency(currencyId).map(currency -> currency.format(balance)).orElse(NumberUtil.format(balance));
    }

    // ==================== Roster ====================

    private @NotNull String onMemberRequest(@Nullable Gang gang, @NotNull String sub) {
        if (gang == null) return "";

        String[] parts = sub.split("_", 2);
        if (parts.length < 2) return "";

        int index;
        try {
            index = Integer.parseInt(parts[0]);
        } catch (NumberFormatException exception) {
            return "";
        }

        List<GangMember> members = sortedMembers(gang);
        if (index < 1 || index > members.size()) return "";

        GangMember member = members.get(index - 1);
        return switch (parts[1]) {
            case "name" -> member.getName();
            case "rank" -> member.getRank().getName();
            case "online" -> member.isOnline() ? "true" : "false";
            case "online_time" -> TimeFormats.formatSince(member.getLastLogin(), TimeFormatType.LITERAL);
            default -> "";
        };
    }

    private @NotNull List<GangMember> sortedMembers(@NotNull Gang gang) {
        return gang.getMembers().stream()
            .sorted(Comparator.comparingInt((GangMember m) -> m.getRank().getPriority()).reversed().thenComparing(GangMember::getName))
            .toList();
    }

    // ==================== Lookup by id-name ====================

    private @NotNull String onLookupRequest(@NotNull String rest) {
        for (String field : GANG_FIELDS) {
            String suffix = "_" + field;
            if (rest.endsWith(suffix) && rest.length() > suffix.length()) {
                String idName = rest.substring(0, rest.length() - suffix.length()).toLowerCase(Locale.ROOT);
                Gang gang = manager().getGangByName(idName);
                return onGangRequest(gang, field);
            }
        }
        return "";
    }

    // ==================== Top / leaderboard ====================

    private @NotNull String onTopRequest(@NotNull String rest) {
        String metric = "level";
        String remainder = rest;

        String[] firstSplit = rest.split("_", 2);
        if (firstSplit.length == 2 && !Character.isDigit(firstSplit[0].charAt(0))) {
            if (!firstSplit[0].equals("level") && !firstSplit[0].equals("members") && !firstSplit[0].equals("bank")) {
                return "";
            }
            metric = firstSplit[0];
            remainder = firstSplit[1];
        }

        String[] posAndField = remainder.split("_", 2);
        if (posAndField.length < 2) return "";

        int position;
        try {
            position = Integer.parseInt(posAndField[0]);
        } catch (NumberFormatException exception) {
            return "";
        }

        List<Gang> ranking = rankedGangs(metric);
        if (position < 1 || position > ranking.size()) return "";

        return onGangRequest(ranking.get(position - 1), posAndField[1]);
    }

    private @NotNull List<Gang> rankedGangs(@NotNull String metric) {
        List<Gang> gangs = new ArrayList<>(manager().getGangs());
        Comparator<Gang> comparator = switch (metric) {
            case "members" -> Comparator.comparingInt(Gang::countMembers).reversed();
            case "bank" -> Comparator.comparingDouble(this::totalBankBalance).reversed();
            default -> Comparator.comparingInt((Gang gang) -> gang.getLevel().getValue()).reversed();
        };
        gangs.sort(comparator.thenComparing(Gang::getIdName, String.CASE_INSENSITIVE_ORDER));
        return gangs;
    }

    private double totalBankBalance(@NotNull Gang gang) {
        return gang.getBank().getBalanceMap().values().stream().mapToDouble(Double::doubleValue).sum();
    }

    // ==================== Static registries (levels / ranks) ====================

    private @NotNull String onLevelRequest(@NotNull String rest) {
        String[] parts = rest.split("_", 2);
        if (parts.length < 2) return "";

        int value;
        try {
            value = Integer.parseInt(parts[0]);
        } catch (NumberFormatException exception) {
            return "";
        }

        GangLevel level = GangLevels.getLevel(value);
        if (level == null) return "";

        return switch (parts[1]) {
            case "name" -> level.getDisplayName();
            case "max_members" -> String.valueOf(level.getMaxMembers());
            case "vault_size" -> String.valueOf(level.getVaultSize());
            default -> "";
        };
    }

    private @NotNull String onRankRequest(@NotNull String rest) {
        int split = rest.lastIndexOf('_');
        if (split <= 0) return "";

        String id = rest.substring(0, split);
        String field = rest.substring(split + 1);

        GangRank rank = GangRanks.getById(id);
        if (rank == null) return "";

        return switch (field) {
            case "name" -> rank.getName();
            case "priority" -> String.valueOf(rank.getPriority());
            default -> "";
        };
    }
}
