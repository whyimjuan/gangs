package su.nightexpress.excellentgangs.requirement.type;

import org.jetbrains.annotations.NotNull;
import su.nightexpress.excellentgangs.api.level.LevelRequirement;
import su.nightexpress.nightcore.config.FileConfig;
import su.nightexpress.nightcore.config.Writeable;

public abstract class ConfigurableLevelRequirement implements LevelRequirement, Writeable {
   protected final String type;
   protected final String id;

   public ConfigurableLevelRequirement(@NotNull String type, @NotNull String id) {
      this.type = type;
      this.id = id;
   }

   public @NotNull String getId() {
      return this.id;
   }

   public @NotNull String getType() {
      return this.type;
   }

   public final void write(@NotNull FileConfig config, @NotNull String path) {
      config.set(path + ".Type", this.type);
      this.writeAdditional(config, path);
   }

   protected abstract void writeAdditional(@NotNull FileConfig var1, @NotNull String var2);
}
