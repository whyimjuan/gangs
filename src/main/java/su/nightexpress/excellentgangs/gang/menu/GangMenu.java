package su.nightexpress.excellentgangs.gang.menu;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.IntStream;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.MenuType;
import org.jetbrains.annotations.NotNull;
import su.nightexpress.excellentgangs.GangsPlaceholders;
import su.nightexpress.excellentgangs.GangsPlugin;
import su.nightexpress.excellentgangs.api.level.LevelFeature;
import su.nightexpress.excellentgangs.config.Lang;
import su.nightexpress.excellentgangs.dialog.GangDialogs;
import su.nightexpress.excellentgangs.gang.Gang;
import su.nightexpress.excellentgangs.gang.GangManager;
import su.nightexpress.excellentgangs.gang.GangMember;
import su.nightexpress.excellentgangs.gang.rank.GangPermission;
import su.nightexpress.excellentgangs.registry.GangLevels;
import su.nightexpress.nightcore.config.ConfigValue;
import su.nightexpress.nightcore.config.FileConfig;
import su.nightexpress.nightcore.ui.menu.MenuViewer;
import su.nightexpress.nightcore.ui.menu.data.ConfigBased;
import su.nightexpress.nightcore.ui.menu.data.MenuLoader;
import su.nightexpress.nightcore.ui.menu.item.MenuItem;
import su.nightexpress.nightcore.ui.menu.type.LinkedMenu;
import su.nightexpress.nightcore.util.Lists;
import su.nightexpress.nightcore.util.bukkit.NightItem;
import su.nightexpress.nightcore.util.text.night.wrapper.SimpleTagWrapper;
import su.nightexpress.nightcore.util.text.night.wrapper.TagWrappers;

public class GangMenu extends LinkedMenu<GangsPlugin, Gang> implements ConfigBased {
   private final GangManager manager;
   private NightItem memberSelfIcon;
   private NightItem memberOnlineIcon;
   private NightItem memberOfflineIcon;
   private NightItem memberInviteIcon;
   private NightItem memberLockedIcon;
   private NightItem memberEmptyIcon;
   private int[] memberSlots;
   private NightItem friendlyFireIcon;
   private int friendlyFireSlot;
   private NightItem disbandIcon;
   private int disbandSlot;
   private NightItem nameIcon;
   private NightItem nameLockedIcon;
   private int nameSlot;
   private NightItem vaultIcon;
   private NightItem vaultLockedIcon;
   private int vaultSlot;
   private NightItem bankIcon;
   private int bankSlot;
   private NightItem levelsIcon;
   private int levelsSlot;

   public GangMenu(@NotNull GangsPlugin plugin, @NotNull GangManager manager) {
      super(plugin, MenuType.GENERIC_9X6, TagWrappers.BLACK.wrap("Gang Menu"));
      this.manager = manager;
      this.setApplyPlaceholderAPI(true);
   }

   protected void onPrepare(@NotNull MenuViewer viewer, @NotNull InventoryView view) {
      Player player = viewer.getPlayer();
      Gang gang = (Gang)this.getLink(player);
      List<GangMember> members = gang.getMembers().stream().sorted(Comparator.comparingInt((m) -> m.getRank().getPriority()).reversed().thenComparing(GangMember::getName)).toList();

      for(int index = 0; index < this.memberSlots.length; ++index) {
         int slot = this.memberSlots[index];
         if (index >= members.size()) {
            int maxSlots = gang.getMembersLimit();
            boolean canInvite = gang.isPermitted(player, GangPermission.INVITE_MEMBER);
            boolean isAboveLimit = index + 1 > maxSlots;
            viewer.addItem((!canInvite ? this.memberEmptyIcon : (!isAboveLimit ? this.memberInviteIcon : this.memberLockedIcon)).copy().toMenuItem().setSlots(new int[]{slot}).setPriority(Integer.MAX_VALUE).setHandler((viewer1, event) -> this.handleInvite(player, gang, canInvite && !isAboveLimit)).build());
         } else {
            GangMember member = (GangMember)members.get(index);
            boolean isOnline = member.isOnline();
            boolean isSelf = member.isPlayer(player);
            Player memberPlayer = member.getPlayer();
            viewer.addItem((isSelf ? this.memberSelfIcon : (isOnline ? this.memberOnlineIcon : this.memberOfflineIcon)).copy().replacement((replacer) -> {
               replacer.replace(member.replacePlaceholders());
               if (memberPlayer != null) {
                  replacer.replace(GangsPlaceholders.forPlaceholderAPI(memberPlayer));
               }

            }).setPlayerProfile(member.getProfile()).toMenuItem().setPriority(Integer.MAX_VALUE).setSlots(new int[]{slot}).setHandler((viewer1, event) -> {
               if (!isSelf) {
                  this.runNextTick(() -> this.manager.openMemberMenu(player, member));
               }
            }).build());
         }
      }

      if (gang.isPermitted(player, GangPermission.TOGGLE_FRIENDLY_FIRE)) {
         viewer.addItem(this.friendlyFireIcon.copy().hideAllComponents().replacement((replacer) -> replacer.replace(gang.replacePlaceholders())).toMenuItem().setSlots(new int[]{this.friendlyFireSlot}).setHandler((viewer1, event) -> this.handleFriendlyFire(player, gang)).build());
      }

      if (gang.isPermitted(player, GangPermission.RENAME)) {
         viewer.addItem((gang.getLevel().hasFeature(LevelFeature.RENAMING) ? this.nameIcon : this.nameLockedIcon).copy().hideAllComponents().replacement((replacer) -> replacer.replace(gang.replacePlaceholders())).toMenuItem().setSlots(new int[]{this.nameSlot}).setHandler((viewer1, event) -> this.handleRename(player, gang, gang.getLevel().hasFeature(LevelFeature.RENAMING))).build());
      }

      if (gang.isPermitted(player, GangPermission.VIEW_VAULT)) {
         viewer.addItem((gang.isVaultUnlocked() ? this.vaultIcon : this.vaultLockedIcon).copy().hideAllComponents().replacement((replacer) -> replacer.replace(gang.replacePlaceholders()).replace("%amount%", String.valueOf(gang.getVault().countItems()))).toMenuItem().setSlots(new int[]{this.vaultSlot}).setHandler((viewer1, event) -> this.handleVault(player, gang)).build());
      }

      if (gang.isPermitted(player, GangPermission.VIEW_BANK)) {
         viewer.addItem(this.bankIcon.copy().hideAllComponents().replacement((replacer) -> replacer.replace(gang.replacePlaceholders()).replace("%balance%", gang.getBank().isEmpty() ? Lang.OTHER_BANK_BALANCE_EMPTY.text() : gang.getBank().formatBalances(Lang.OTHER_BANK_BALANCE_DELIMITER.text()))).toMenuItem().setSlots(new int[]{this.bankSlot}).setHandler((viewer1, event) -> this.handleBank(player, gang)).build());
      }

      if (gang.isOwner(player)) {
         viewer.addItem(this.disbandIcon.copy().toMenuItem().setSlots(new int[]{this.disbandSlot}).setHandler((viewer1, event) -> this.handleDisband(player, gang)).build());
      }

      if (GangLevels.count() > 1) {
         viewer.addItem(this.levelsIcon.copy().hideAllComponents().replacement((replacer) -> replacer.replace(gang.replacePlaceholders())).toMenuItem().setSlots(new int[]{this.levelsSlot}).setHandler((viewer1, event) -> this.handleLevels(player, gang)).build());
      }

   }

   protected void onReady(@NotNull MenuViewer viewer, @NotNull Inventory inventory) {
   }

   private void handleInvite(@NotNull Player player, @NotNull Gang gang, boolean allowed) {
      if (allowed) {
         GangDialogs.GANG_INVITE.ifPresent((dialog) -> {
            Objects.requireNonNull(player);
            dialog.show(player, gang, player::closeInventory);
         });
      }
   }

   private void handleRename(@NotNull Player player, @NotNull Gang gang, boolean allowed) {
      if (allowed) {
         GangDialogs.GANG_NAME.ifPresent((dialog) -> dialog.show(player, gang, () -> this.flush(player)));
      }
   }

   private void handleVault(@NotNull Player player, @NotNull Gang gang) {
      this.runNextTick(() -> this.manager.viewVault(player, gang));
   }

   private void handleBank(@NotNull Player player, @NotNull Gang gang) {
      this.manager.viewBank(player, gang, () -> this.flush(player));
   }

   private void handleLevels(@NotNull Player player, @NotNull Gang gang) {
      this.runNextTick(() -> this.manager.openLevelsMenu(player, gang));
   }

   private void handleFriendlyFire(@NotNull Player player, @NotNull Gang gang) {
      this.manager.toggleFriendlyFire(player, gang);
      this.runNextTick(() -> this.flush(player));
   }

   private void handleDisband(@NotNull Player player, @NotNull Gang gang) {
      GangDialogs.GANG_DISBAND.ifPresent((dialog) -> dialog.show(player, gang, () -> {
            player.closeInventory();
            this.manager.disbandGang(player);
         }));
   }

   public void loadConfiguration(@NotNull FileConfig config, @NotNull MenuLoader loader) {
      loader.addDefaultItem(MenuItem.background(Material.BLACK_STAINED_GLASS_PANE, IntStream.range(45, 54).toArray()));
      this.memberSlots = (int[])ConfigValue.create("Buttons.Member.Slots", new int[]{13, 20, 21, 22, 23, 24, 29, 30, 31, 32, 33}, new String[0]).read(config);
      NightItem var10002 = NightItem.fromType(Material.PLAYER_HEAD);
      String[] var10003 = TagWrappers.SOFT_YELLOW.wrap("%member_name%");
      var10002 = var10002.setDisplayName(var10003 + " " + TagWrappers.DARK_GRAY.wrap("[" + TagWrappers.WHITE.wrap("You") + "]"));
      var10003 = new String[]{TagWrappers.GRAY.wrap("In Game: " + TagWrappers.SOFT_AQUA.wrap("%member_online_time%")), "", TagWrappers.SOFT_YELLOW.wrap("Info:"), null, null, null, null};
      String var10006 = TagWrappers.DARK_GRAY.wrap("»");
      var10003[3] = var10006 + " " + TagWrappers.GRAY.wrap("Location: ") + TagWrappers.SOFT_BLUE.wrap("%player_world%") + " " + TagWrappers.DARK_GRAY.wrap("[%player_x%, %player_y%, %player_z%]");
      var10006 = TagWrappers.DARK_GRAY.wrap("»");
      var10003[4] = var10006 + " " + TagWrappers.GRAY.wrap("Health: ") + TagWrappers.SOFT_RED.wrap("%player_health%");
      var10006 = TagWrappers.DARK_GRAY.wrap("»");
      var10003[5] = var10006 + " " + TagWrappers.GRAY.wrap("Money: ") + TagWrappers.SOFT_GREEN.wrap("$%vault_eco_balance_formatted%");
      var10006 = TagWrappers.DARK_GRAY.wrap("»");
      var10003[6] = var10006 + " " + TagWrappers.GRAY.wrap("XP Level: ") + TagWrappers.SOFT_YELLOW.wrap("%player_level%");
      this.memberSelfIcon = (NightItem)ConfigValue.create("Buttons.Member.Self", var10002.setLore(Lists.newList(var10003)), new String[0]).read(config);
      var10002 = NightItem.fromType(Material.PLAYER_HEAD);
      var10003 = TagWrappers.SOFT_YELLOW.wrap("%member_name%");
      var10002 = var10002.setDisplayName(var10003 + " " + TagWrappers.DARK_GRAY.wrap("[%member_online%]"));
      var10003 = new String[]{TagWrappers.GRAY.wrap("In Game: " + TagWrappers.SOFT_AQUA.wrap("%member_online_time%")), "", TagWrappers.SOFT_YELLOW.wrap("Info:"), null, null, null, null, null, null};
      var10006 = TagWrappers.DARK_GRAY.wrap("»");
      var10003[3] = var10006 + " " + TagWrappers.GRAY.wrap("Location: ") + TagWrappers.SOFT_BLUE.wrap("%player_world%") + " " + TagWrappers.DARK_GRAY.wrap("[%player_x%, %player_y%, %player_z%]");
      var10006 = TagWrappers.DARK_GRAY.wrap("»");
      var10003[4] = var10006 + " " + TagWrappers.GRAY.wrap("Health: ") + TagWrappers.SOFT_RED.wrap("%player_health%");
      var10006 = TagWrappers.DARK_GRAY.wrap("»");
      var10003[5] = var10006 + " " + TagWrappers.GRAY.wrap("Money: ") + TagWrappers.SOFT_GREEN.wrap("$%vault_eco_balance_formatted%");
      var10006 = TagWrappers.DARK_GRAY.wrap("»");
      var10003[6] = var10006 + " " + TagWrappers.GRAY.wrap("XP Level: ") + TagWrappers.SOFT_YELLOW.wrap("%player_level%");
      var10003[7] = "";
      var10003[8] = TagWrappers.SOFT_YELLOW.wrap("→ " + TagWrappers.UNDERLINED.wrap("Click for actions"));
      this.memberOnlineIcon = (NightItem)ConfigValue.create("Buttons.Member.Online", var10002.setLore(Lists.newList(var10003)), new String[0]).read(config);
      var10002 = NightItem.fromType(Material.PLAYER_HEAD);
      var10003 = TagWrappers.SOFT_YELLOW.wrap("%member_name%");
      this.memberOfflineIcon = (NightItem)ConfigValue.create("Buttons.Member.Offline", var10002.setDisplayName(var10003 + " " + TagWrappers.DARK_GRAY.wrap("[%member_online%]")).setLore(Lists.newList(new String[]{TagWrappers.GRAY.wrap("Last Seen: " + TagWrappers.SOFT_PINK.wrap("%member_online_time%")), "", TagWrappers.SOFT_YELLOW.wrap("→ " + TagWrappers.UNDERLINED.wrap("Click for actions"))})), new String[0]).read(config);
      this.memberInviteIcon = (NightItem)ConfigValue.create("Buttons.Member.Invite", NightItem.fromType(Material.CYAN_STAINED_GLASS_PANE).setDisplayName(TagWrappers.SOFT_AQUA.wrap("Invite Player")).setLore(Lists.newList(new String[]{TagWrappers.GRAY.wrap("Invite more players to your gang!"), "", TagWrappers.SOFT_AQUA.wrap("→ " + TagWrappers.UNDERLINED.wrap("Click to invite"))})), new String[0]).read(config);
      var10002 = NightItem.fromType(Material.GRAY_STAINED_GLASS_PANE);
      var10003 = TagWrappers.SOFT_YELLOW.wrap("Member Slot");
      this.memberLockedIcon = (NightItem)ConfigValue.create("Buttons.Member.Locked", var10002.setDisplayName(var10003 + " " + TagWrappers.GRAY.wrap("(Locked)")).setLore(Lists.newList(new String[]{TagWrappers.GRAY.wrap("Upgrade " + TagWrappers.SOFT_YELLOW.wrap("gang level") + " to unlock!")})), new String[0]).read(config);
      this.memberEmptyIcon = (NightItem)ConfigValue.create("Buttons.Member.Empty", NightItem.fromType(Material.BLACK_STAINED_GLASS_PANE).setDisplayName(TagWrappers.SOFT_YELLOW.wrap("Member Slot")).setLore(Lists.newList(new String[]{TagWrappers.GRAY.wrap("A vacant slot for new members.")})), new String[0]).read(config);
      this.friendlyFireSlot = (Integer)ConfigValue.create("Buttons.FriendlyFire.Slot", 47, new String[0]).read(config);
      var10002 = NightItem.fromType(Material.NETHERITE_HELMET).setDisplayName(TagWrappers.ORANGE.wrap("Friendly Fire"));
      var10003 = new String[6];
      var10006 = TagWrappers.DARK_GRAY.wrap("»");
      var10003[0] = var10006 + " " + TagWrappers.GRAY.wrap("State: ") + TagWrappers.ORANGE.wrap("%gang_friendly_fire%");
      var10003[1] = "";
      var10003[2] = TagWrappers.GRAY.wrap("Controls whether gang members can");
      var10003[3] = TagWrappers.GRAY.wrap("damage each other.");
      var10003[4] = "";
      var10003[5] = TagWrappers.ORANGE.wrap("→ " + TagWrappers.UNDERLINED.wrap("Click to toggle"));
      this.friendlyFireIcon = (NightItem)ConfigValue.create("Buttons.FriendlyFire.Default", var10002.setLore(Lists.newList(var10003)), new String[0]).read(config);
      this.disbandSlot = (Integer)ConfigValue.create("Buttons.Disband.Slot", 49, new String[0]).read(config);
      this.disbandIcon = (NightItem)ConfigValue.create("Buttons.Disband.Default", NightItem.fromType(Material.BARRIER).setDisplayName(TagWrappers.SOFT_RED.wrap("Disband")).setLore(Lists.newList(new String[]{TagWrappers.GRAY.wrap("Disband the gang."), "", TagWrappers.SOFT_RED.wrap("→ " + TagWrappers.UNDERLINED.wrap("Click to disband"))})), new String[0]).read(config);
      this.nameSlot = (Integer)ConfigValue.create("Buttons.Name.Slot", 51, new String[0]).read(config);
      var10002 = NightItem.fromType(Material.FILLED_MAP).setDisplayName(TagWrappers.SOFT_YELLOW.wrap("Gang Name"));
      var10003 = new String[3];
      var10006 = TagWrappers.DARK_GRAY.wrap("»");
      var10003[0] = var10006 + " " + TagWrappers.GRAY.wrap("Current: ") + TagWrappers.SOFT_YELLOW.wrap("%gang_name%");
      var10003[1] = "";
      var10003[2] = TagWrappers.SOFT_YELLOW.wrap("→ " + TagWrappers.UNDERLINED.wrap("Click to change"));
      this.nameIcon = (NightItem)ConfigValue.create("Buttons.Name.Default", var10002.setLore(Lists.newList(var10003)), new String[0]).read(config);
      var10002 = NightItem.fromType(Material.FILLED_MAP);
      var10003 = TagWrappers.GRAY.wrap("Gang Name");
      this.nameLockedIcon = (NightItem)ConfigValue.create("Buttons.Name.Locked", var10002.setDisplayName(var10003 + " " + TagWrappers.RED.wrap("[Locked]")).setLore(Lists.newList(new String[]{TagWrappers.GRAY.wrap("Upgrade " + TagWrappers.RED.wrap("gang level") + " to unlock!")})), new String[0]).read(config);
      this.vaultSlot = (Integer)ConfigValue.create("Buttons.Vault.Slot", 52, new String[0]).read(config);
      var10002 = NightItem.fromType(Material.ENDER_CHEST).setDisplayName(TagWrappers.SOFT_PURPLE.wrap("Gang's Vault"));
      var10003 = new String[3];
      var10006 = TagWrappers.DARK_GRAY.wrap("»");
      SimpleTagWrapper var10007 = TagWrappers.GRAY;
      String var10008 = TagWrappers.SOFT_PURPLE.wrap("%amount%");
      var10003[0] = var10006 + " " + var10007.wrap("Vault Items: " + var10008 + "/" + TagWrappers.SOFT_PURPLE.wrap("%gang_vault_size%"));
      var10003[1] = "";
      var10003[2] = TagWrappers.SOFT_PURPLE.wrap("→ " + TagWrappers.UNDERLINED.wrap("Click to open"));
      this.vaultIcon = (NightItem)ConfigValue.create("Buttons.Vault.Default", var10002.setLore(Lists.newList(var10003)), new String[0]).read(config);
      var10002 = NightItem.fromType(Material.ENDER_CHEST);
      var10003 = TagWrappers.GRAY.wrap("Gang's Vault");
      this.vaultLockedIcon = (NightItem)ConfigValue.create("Buttons.Vault.Locked", var10002.setDisplayName(var10003 + " " + TagWrappers.RED.wrap("[Locked]")).setLore(Lists.newList(new String[]{TagWrappers.GRAY.wrap("Upgrade " + TagWrappers.RED.wrap("gang level") + " to unlock!")})), new String[0]).read(config);
      this.bankSlot = (Integer)ConfigValue.create("Buttons.Bank.Slot", 46, new String[0]).read(config);
      var10002 = NightItem.fromType(Material.EMERALD).setDisplayName(TagWrappers.SOFT_GREEN.wrap("Gang's Bank"));
      var10003 = new String[3];
      var10006 = TagWrappers.DARK_GRAY.wrap("»");
      var10003[0] = var10006 + " " + TagWrappers.GRAY.wrap("Balance: " + TagWrappers.SOFT_GREEN.wrap("%balance%"));
      var10003[1] = "";
      var10003[2] = TagWrappers.SOFT_GREEN.wrap("→ " + TagWrappers.UNDERLINED.wrap("Click to open"));
      this.bankIcon = (NightItem)ConfigValue.create("Buttons.Bank.Default", var10002.setLore(Lists.newList(var10003)), new String[0]).read(config);
      this.levelsSlot = (Integer)ConfigValue.create("Buttons.Levels.Slot", 8, new String[0]).read(config);
      var10002 = NightItem.fromType(Material.FIREWORK_ROCKET).setDisplayName(TagWrappers.SOFT_ORANGE.wrap("Gang Levels"));
      var10003 = new String[3];
      var10006 = TagWrappers.DARK_GRAY.wrap("»");
      var10003[0] = var10006 + " " + TagWrappers.GRAY.wrap("Current: " + TagWrappers.SOFT_ORANGE.wrap("%gang_level_name%"));
      var10003[1] = "";
      var10003[2] = TagWrappers.SOFT_ORANGE.wrap("→ " + TagWrappers.UNDERLINED.wrap("Click to open"));
      this.levelsIcon = (NightItem)ConfigValue.create("Buttons.Levels.Default", var10002.setLore(Lists.newList(var10003)), new String[0]).read(config);
   }
}
