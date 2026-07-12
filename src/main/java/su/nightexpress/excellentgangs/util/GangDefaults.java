package su.nightexpress.excellentgangs.util;

import java.util.List;
import java.util.Set;
import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;
import su.nightexpress.excellentgangs.api.level.LevelFeature;
import su.nightexpress.excellentgangs.api.level.LevelRequirement;
import su.nightexpress.excellentgangs.gang.level.GangLevel;
import su.nightexpress.excellentgangs.gang.rank.GangPermission;
import su.nightexpress.excellentgangs.gang.rank.GangRank;
import su.nightexpress.excellentgangs.requirement.impl.CurrencyLevelRequirement;
import su.nightexpress.nightcore.util.Lists;
import su.nightexpress.nightcore.util.bukkit.NightItem;
import su.nightexpress.nightcore.util.text.night.wrapper.TagWrappers;

public class GangDefaults {
   public static @NotNull List<GangRank> getDefaultRanks() {
      Set<GangPermission> lvl1Perms = Set.of(GangPermission.TELEPORT_TO_MEMBER, GangPermission.VIEW_MEMBER_INVENTORY);
      Set<GangPermission> lvl2Perms = Set.of(GangPermission.INVITE_MEMBER, GangPermission.VIEW_VAULT, GangPermission.VIEW_BANK);
      Set<GangPermission> lvl3Perms = Set.of(GangPermission.USE_VAULT, GangPermission.DEPOSIT_TO_BANK);
      Set<GangPermission> lvl4Perms = Set.of(GangPermission.PROMOTE_MEMBER, GangPermission.DEMOTE_MEMBER, GangPermission.KICK_MEMBER, GangPermission.WITHDRAW_FROM_BANK, GangPermission.UPGRADE_LEVEL, GangPermission.TOGGLE_FRIENDLY_FIRE);
      Set<GangPermission> lvl5Perms = Set.of(GangPermission.ALL);
      return Lists.newList(new GangRank[]{new GangRank("cadet", TagWrappers.WHITE.wrap("Cadet"), 0, lvl1Perms), new GangRank("operative", TagWrappers.SOFT_GREEN.wrap("Operative"), 5, lvl2Perms), new GangRank("specialist", TagWrappers.SOFT_BLUE.wrap("Specialist"), 25, lvl3Perms), new GangRank("commander", TagWrappers.ORANGE.wrap("Commander"), 50, lvl4Perms), new GangRank("warlord", TagWrappers.SOFT_RED.wrap("Warlord"), 1000, lvl5Perms)});
   }

   public static @NotNull List<GangLevel> getDefaultLevels() {
      Set<LevelFeature> lvl1Features = Set.of();
      Set<LevelFeature> lvl2Features = Set.of(LevelFeature.RENAMING, LevelFeature.NAME_BASE_COLOR);
      Set<LevelFeature> lvl3Features = Set.of(LevelFeature.VAULT);
      Set<LevelFeature> lvl4Features = Set.of(LevelFeature.NAME_DECORATIONS);
      Set<LevelFeature> lvl5Features = Set.of(LevelFeature.NAME_GRADIENT_COLOR);
      Set<LevelRequirement> lvl1Requirements = Set.of();
      Set<LevelRequirement> lvl2Requirements = Set.of(new CurrencyLevelRequirement("money", "vault", (double)5000.0F));
      Set<LevelRequirement> lvl3Requirements = Set.of(new CurrencyLevelRequirement("money", "vault", (double)15000.0F));
      Set<LevelRequirement> lvl4Requirements = Set.of(new CurrencyLevelRequirement("money", "vault", (double)30000.0F));
      Set<LevelRequirement> lvl5Requirements = Set.of(new CurrencyLevelRequirement("money", "vault", (double)100000.0F));
      return Lists.newList(new GangLevel[]{new GangLevel(1, TagWrappers.WHITE.wrap("Iron") + " " + TagWrappers.GRAY.wrap("(" + TagWrappers.WHITE.wrap("Lv. 1") + ")"), NightItem.fromType(Material.IRON_INGOT), 3, 0, lvl1Features, lvl1Requirements), new GangLevel(2, TagWrappers.SOFT_ORANGE.wrap("Copper") + " " + TagWrappers.GRAY.wrap("(" + TagWrappers.WHITE.wrap("Lv. 2") + ")"), NightItem.fromType(Material.COPPER_INGOT), 5, 0, lvl2Features, lvl2Requirements), new GangLevel(3, TagWrappers.YELLOW.wrap("Gold") + " " + TagWrappers.GRAY.wrap("(" + TagWrappers.WHITE.wrap("Lv. 3") + ")"), NightItem.fromType(Material.GOLD_INGOT), 7, 18, lvl3Features, lvl3Requirements), new GangLevel(4, TagWrappers.SOFT_AQUA.wrap("Platinum") + " " + TagWrappers.GRAY.wrap("(" + TagWrappers.WHITE.wrap("Lv. 4") + ")"), NightItem.fromType(Material.DIAMOND), 9, 45, lvl4Features, lvl4Requirements), new GangLevel(5, TagWrappers.SOFT_GREEN.wrap("Emerald") + " " + TagWrappers.GRAY.wrap("(" + TagWrappers.WHITE.wrap("Lv. 5") + ")"), NightItem.fromType(Material.EMERALD), 11, 90, lvl5Features, lvl5Requirements)});
   }
}
