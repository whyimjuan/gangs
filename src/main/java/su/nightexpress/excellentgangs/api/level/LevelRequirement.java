package su.nightexpress.excellentgangs.api.level;

import org.jetbrains.annotations.NotNull;
import su.nightexpress.excellentgangs.gang.Gang;

public interface LevelRequirement {
   @NotNull String getDisplayName();

   @NotNull String getFormatted();

   boolean isMet(@NotNull Gang var1);

   void pay(@NotNull Gang var1);

   void refund(@NotNull Gang var1);
}
