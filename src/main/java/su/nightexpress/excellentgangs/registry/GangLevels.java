package su.nightexpress.excellentgangs.registry;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import su.nightexpress.excellentgangs.api.level.LevelFeature;
import su.nightexpress.excellentgangs.gang.level.GangLevel;
import su.nightexpress.nightcore.bridge.registry.NightRegistry;

public class GangLevels {
   private static final NightRegistry<Integer, GangLevel> REGISTRY = new NightRegistry();

   public static void register(@NotNull GangLevel level) {
      REGISTRY.register(level.getValue(), level);
   }

   public static void clear() {
      REGISTRY.clear();
   }

   public static void updateInheritance() {
      List<GangLevel> sortedLevels = getLevels().stream().sorted(Comparator.comparingInt(GangLevel::getValue)).toList();
      Set<LevelFeature> accumulatedFeatures = new HashSet();

      for(GangLevel level : sortedLevels) {
         level.inheritFeatures(accumulatedFeatures);
         accumulatedFeatures.addAll(level.getFeatures());
      }

   }

   public static boolean isPresent() {
      return !REGISTRY.isEmpty();
   }

   public static int count() {
      return REGISTRY.size();
   }

   public static @Nullable GangLevel getLevel(int value) {
      return (GangLevel)REGISTRY.byKey(value);
   }

   public static @NotNull Optional<GangLevel> level(int value) {
      return Optional.ofNullable(getLevel(value));
   }

   public static @NotNull Set<GangLevel> getLevels() {
      return REGISTRY.values();
   }

   public static @NotNull GangLevel getFirst() {
      return (GangLevel)REGISTRY.map().values().stream().min(Comparator.comparingInt(GangLevel::getValue)).orElseThrow();
   }

   public static @NotNull GangLevel getLatest() {
      return (GangLevel)REGISTRY.map().values().stream().max(Comparator.comparingInt(GangLevel::getValue)).orElseThrow();
   }

   public static @NotNull GangLevel flooring(int value) {
      return (GangLevel)REGISTRY.map().values().stream().filter((other) -> other.getValue() <= value).max(Comparator.comparingInt(GangLevel::getValue)).orElseThrow();
   }

   public static @Nullable GangLevel getNext(@NotNull GangLevel level) {
      return (GangLevel)REGISTRY.map().values().stream().filter((other) -> other.isAbove(level)).min(Comparator.comparingInt(GangLevel::getValue)).orElse((Object)null);
   }

   public static @Nullable GangLevel getPrevious(@NotNull GangLevel level) {
      return (GangLevel)REGISTRY.map().values().stream().filter((other) -> other.isUnder(level)).max(Comparator.comparingInt(GangLevel::getValue)).orElse((Object)null);
   }
}
