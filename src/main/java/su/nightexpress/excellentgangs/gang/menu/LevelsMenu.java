package su.nightexpress.excellentgangs.gang.menu;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.MenuType;
import org.jetbrains.annotations.NotNull;
import su.nightexpress.excellentgangs.GangsPlugin;
import su.nightexpress.excellentgangs.dialog.GangDialogs;
import su.nightexpress.excellentgangs.gang.Gang;
import su.nightexpress.excellentgangs.gang.GangManager;
import su.nightexpress.excellentgangs.gang.level.GangLevel;
import su.nightexpress.excellentgangs.registry.GangLevels;
import su.nightexpress.excellentgangs.util.GangUtils;
import su.nightexpress.nightcore.config.ConfigValue;
import su.nightexpress.nightcore.config.FileConfig;
import su.nightexpress.nightcore.locale.LangContainer;
import su.nightexpress.nightcore.locale.LangEntry;
import su.nightexpress.nightcore.locale.entry.IconLocale;
import su.nightexpress.nightcore.ui.menu.MenuViewer;
import su.nightexpress.nightcore.ui.menu.data.ConfigBased;
import su.nightexpress.nightcore.ui.menu.data.MenuLoader;
import su.nightexpress.nightcore.ui.menu.item.MenuItem;
import su.nightexpress.nightcore.ui.menu.type.LinkedMenu;
import su.nightexpress.nightcore.util.Lists;
import su.nightexpress.nightcore.util.bukkit.NightItem;
import su.nightexpress.nightcore.util.text.night.wrapper.TagWrappers;

public class LevelsMenu extends LinkedMenu<GangsPlugin, Gang> implements ConfigBased, LangContainer {
   private static final IconLocale LEVEL_INFO;
   private final GangManager manager;
   private final Map<Integer, int[]> slotsByLevelCount;
   private NightItem upgradeAvailIcon;
   private NightItem upgradeLockedIcon;
   private int upgradeSlot;

   public LevelsMenu(@NotNull GangsPlugin plugin, @NotNull GangManager manager) {
      super(plugin, MenuType.GENERIC_9X5, TagWrappers.BLACK.wrap("Gang Levels"));
      ((GangsPlugin)this.plugin).injectLang(this);
      this.manager = manager;
      this.slotsByLevelCount = new HashMap();
   }

   protected void onPrepare(@NotNull MenuViewer viewer, @NotNull InventoryView view) {
      Player player = viewer.getPlayer();
      Gang gang = (Gang)this.getLink(player);
      GangLevel gangLevel = gang.getLevel();
      GangLevel nextLevel = GangLevels.getNext(gangLevel);
      List<GangLevel> levels = GangLevels.getLevels().stream().sorted(Comparator.comparingInt(GangLevel::getValue)).toList();
      int levelCount = levels.size();
      int[] levelSlots = (int[])this.slotsByLevelCount.getOrDefault(levelCount, new int[0]);

      for(int index = 0; index < levels.size() && index < levelSlots.length; ++index) {
         int skillSlot = levelSlots[index];
         GangLevel level = (GangLevel)levels.get(index);
         viewer.addItem(level.getIcon().hideAllComponents().localized(LEVEL_INFO).replacement((replacer) -> replacer.replace("%features%", () -> GangUtils.formatFeatures(level)).replace("%requirements%", () -> GangUtils.formatRequirements(level)).replace(level.replacePlaceholders())).toMenuItem().setSlots(new int[]{skillSlot}).build());
      }

      if (nextLevel != null) {
         boolean canUpgrade = nextLevel.isMetRequirements(gang);
         viewer.addItem((canUpgrade ? this.upgradeAvailIcon : this.upgradeLockedIcon).copy().replacement((replacer) -> replacer.replace(nextLevel.replacePlaceholders())).hideAllComponents().toMenuItem().setSlots(new int[]{this.upgradeSlot}).setHandler((viewer1, event) -> this.handleUpgrade(player, gang, canUpgrade)).build());
      }

   }

   protected void onReady(@NotNull MenuViewer viewer, @NotNull Inventory inventory) {
   }

   private void handleUpgrade(@NotNull Player player, @NotNull Gang gang, boolean allowed) {
      if (allowed) {
         GangDialogs.GANG_UPGRADE.ifPresent((dialog) -> dialog.show(player, gang, () -> {
               this.manager.upgradeLevel(player, gang);
               this.flush(player);
            }));
      }
   }

   private void handleReturn(@NotNull MenuViewer viewer, @NotNull InventoryClickEvent event) {
      this.runNextTick(() -> this.manager.openGangMenu(viewer.getPlayer()));
   }

   public void loadConfiguration(@NotNull FileConfig config, @NotNull MenuLoader loader) {
      loader.addDefaultItem(MenuItem.background(Material.BLACK_STAINED_GLASS_PANE, new int[]{0, 1, 2, 3, 4, 5, 6, 7, 8, 36, 37, 38, 39, 40, 41, 42, 43, 44}));
      loader.addDefaultItem(MenuItem.background(Material.GRAY_STAINED_GLASS_PANE, IntStream.range(9, 36).toArray()));
      loader.addDefaultItem(MenuItem.buildReturn(this, 40, this::handleReturn));

      for(int count = 0; count < 10; ++count) {
         int amount = count + 1;
         int[] defSlots = getDefaultSlots(amount);
         int[] skillSlots = (int[])ConfigValue.create("Level.SlotsByCount." + amount, defSlots, new String[0]).read(config);
         this.slotsByLevelCount.put(amount, skillSlots);
      }

      this.upgradeSlot = (Integer)ConfigValue.create("Level.Upgrade.Slot", 4, new String[0]).read(config);
      this.upgradeAvailIcon = (NightItem)ConfigValue.create("Level.Upgrade.Available", NightItem.fromType(Material.LIME_STAINED_GLASS_PANE).setDisplayName(TagWrappers.GREEN.wrap("Upgrade Level")).setLore(Lists.newList(new String[]{TagWrappers.GRAY.wrap("Your gang is met all the"), TagWrappers.GRAY.wrap("requirements for the " + TagWrappers.GREEN.wrap("%level_name%") + "!"), "", TagWrappers.GREEN.wrap("→ " + TagWrappers.UNDERLINED.wrap("Click to upgrade!"))})), new String[0]).read(config);
      this.upgradeLockedIcon = (NightItem)ConfigValue.create("Level.Upgrade.Locked", NightItem.fromType(Material.RED_STAINED_GLASS_PANE).setDisplayName(TagWrappers.RED.wrap("Upgrade Level")).setLore(Lists.newList(new String[]{TagWrappers.GRAY.wrap("Your gang does not met the"), TagWrappers.GRAY.wrap("requirements for the " + TagWrappers.RED.wrap("%level_name%") + ".")})), new String[0]).read(config);
   }

   private static int[] getDefaultSlots(int count) {
      int[] var10000;
      switch (count) {
         case 1 -> var10000 = new int[]{22};
         case 2 -> var10000 = new int[]{21, 23};
         case 3 -> var10000 = new int[]{21, 22, 23};
         case 4 -> var10000 = new int[]{21, 22, 24, 25};
         case 5 -> var10000 = new int[]{20, 21, 22, 23, 24};
         case 6 -> var10000 = new int[]{20, 21, 22, 23, 24, 31};
         case 7 -> var10000 = new int[]{20, 21, 22, 23, 24, 30, 32};
         case 8 -> var10000 = new int[]{20, 21, 22, 23, 24, 30, 31, 32};
         case 9 -> var10000 = new int[]{20, 21, 22, 23, 24, 29, 30, 32, 33};
         case 10 -> var10000 = new int[]{20, 21, 22, 23, 24, 29, 30, 31, 32, 33};
         default -> var10000 = new int[0];
      }

      return var10000;
   }

   static {
      IconLocale.Builder var10000 = LangEntry.iconBuilder("UI.Levels.LevelInfo").rawName(TagWrappers.YELLOW.wrap("%level_name%"));
      String[] var10001 = new String[7];
      String var10004 = TagWrappers.DARK_GRAY.wrap("»");
      var10001[0] = var10004 + TagWrappers.GRAY.wrap(" Members Limit ") + TagWrappers.YELLOW.wrap("%level_max_members%");
      var10004 = TagWrappers.DARK_GRAY.wrap("»");
      var10001[1] = var10004 + TagWrappers.GRAY.wrap(" Vault Size ") + TagWrappers.YELLOW.wrap("%level_vault_size%");
      var10001[2] = " ";
      var10001[3] = TagWrappers.YELLOW.and(TagWrappers.BOLD).wrap("FEATURES:");
      var10001[4] = "%features%";
      var10001[5] = " ";
      var10004 = TagWrappers.RED.and(TagWrappers.BOLD).wrap("REQUIREMENTS:");
      var10001[6] = var10004 + " " + TagWrappers.WHITE.wrap("%requirements%");
      LEVEL_INFO = var10000.rawLore(var10001).build();
   }
}
