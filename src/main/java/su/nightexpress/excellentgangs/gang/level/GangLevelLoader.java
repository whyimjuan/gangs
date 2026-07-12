package su.nightexpress.excellentgangs.gang.level;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;
import su.nightexpress.excellentgangs.GangsPlugin;
import su.nightexpress.excellentgangs.api.level.LevelFeature;
import su.nightexpress.excellentgangs.api.level.LevelRequirement;
import su.nightexpress.excellentgangs.requirement.LevelRequirementFactory;
import su.nightexpress.excellentgangs.requirement.type.ConfigurableLevelRequirement;
import su.nightexpress.nightcore.config.ConfigValue;
import su.nightexpress.nightcore.config.FileConfig;
import su.nightexpress.nightcore.util.Enums;
import su.nightexpress.nightcore.util.Lists;
import su.nightexpress.nightcore.util.bukkit.NightItem;

public class GangLevelLoader {
   private final GangsPlugin plugin;
   private final LevelRequirementFactory requirementFactory;

   public GangLevelLoader(@NotNull GangsPlugin plugin, @NotNull LevelRequirementFactory requirementFactory) {
      this.plugin = plugin;
      this.requirementFactory = requirementFactory;
   }

   public @NotNull GangLevel loadFromConfig(@NotNull FileConfig config, @NotNull String path, int value) {
      String displayName = (String)ConfigValue.create(path + ".DisplayName", String.valueOf(value), new String[0]).read(config);
      NightItem icon = (NightItem)ConfigValue.create(path + ".Icon", NightItem.fromType(Material.EMERALD), new String[0]).read(config);
      int maxMembers = (Integer)ConfigValue.create(path + ".MaxMembers", 4, new String[0]).read(config);
      int vaultSize = (Integer)ConfigValue.create(path + ".VaultSize", 9, new String[0]).read(config);
      Set<LevelFeature> features = Lists.modify(config.getStringSet(path + ".Features"), (raw) -> (LevelFeature)Enums.get(raw, LevelFeature.class));
      features.removeIf(Objects::isNull);
      Set<LevelRequirement> upgradeRequirements = new HashSet();
      config.getSection(path + ".Requirements").forEach((sId) -> {
         try {
            ConfigurableLevelRequirement requirement = this.requirementFactory.parse(config, path + ".Requirements." + sId, sId);
            upgradeRequirements.add(requirement);
         } catch (IllegalArgumentException exception) {
            this.plugin.error(String.format("Could not load a level requirement in '%s'. Reason: %s", config.getPath(), exception.getMessage()));
         }

      });
      return new GangLevel(value, displayName, icon, maxMembers, vaultSize, features, upgradeRequirements);
   }
}
