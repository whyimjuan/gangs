package su.nightexpress.excellentgangs.registry;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import su.nightexpress.excellentgangs.gang.rank.GangPermission;
import su.nightexpress.excellentgangs.gang.rank.GangRank;
import su.nightexpress.nightcore.bridge.registry.NightRegistry;

public class GangRanks {
   public static final NightRegistry<String, GangRank> REGISTRY = new NightRegistry();

   public static void register(@NotNull GangRank rank) {
      REGISTRY.register(rank.getId(), rank);
   }

   public static void clear() {
      REGISTRY.clear();
   }

   public static void updateInheritance() {
      List<GangRank> sortedRanks = REGISTRY.values().stream().sorted(Comparator.comparingInt(GangRank::getPriority)).toList();
      Set<GangPermission> accumulatedPermissions = new HashSet();

      for(GangRank rank : sortedRanks) {
         rank.inheritancePermissions(accumulatedPermissions);
         accumulatedPermissions.addAll(rank.getPermissions());
      }

   }

   public static boolean isPresent() {
      return !REGISTRY.isEmpty();
   }

   public static int countRegistered() {
      return REGISTRY.size();
   }

   public static @Nullable GangRank getById(@NotNull String id) {
      return (GangRank)REGISTRY.byKey(id);
   }

   public static @NotNull Optional<GangRank> byId(@NotNull String id) {
      return Optional.ofNullable(getById(id));
   }

   public static @NotNull GangRank getLowestRank() {
      return (GangRank)REGISTRY.map().values().stream().min(Comparator.comparingInt(GangRank::getPriority)).orElseThrow();
   }

   public static @NotNull GangRank getHighestRank() {
      return (GangRank)REGISTRY.map().values().stream().max(Comparator.comparingInt(GangRank::getPriority)).orElseThrow();
   }

   public static @Nullable GangRank getNextRank(@NotNull GangRank rank) {
      return (GangRank)REGISTRY.map().values().stream().filter((other) -> other.isAbove(rank)).min(Comparator.comparingInt(GangRank::getPriority)).orElse((Object)null);
   }

   public static @Nullable GangRank getPreviousRank(@NotNull GangRank rank) {
      return (GangRank)REGISTRY.map().values().stream().filter((other) -> other.isUnder(rank)).max(Comparator.comparingInt(GangRank::getPriority)).orElse((Object)null);
   }
}
