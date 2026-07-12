package su.nightexpress.excellentgangs.gang.rank;

import java.util.Objects;
import java.util.Set;
import org.jetbrains.annotations.NotNull;
import su.nightexpress.nightcore.config.ConfigValue;
import su.nightexpress.nightcore.config.FileConfig;
import su.nightexpress.nightcore.config.Writeable;
import su.nightexpress.nightcore.util.Enums;
import su.nightexpress.nightcore.util.Lists;
import su.nightexpress.nightcore.util.StringUtil;

public class GangRank implements Writeable {
   private final String id;
   private final String name;
   private final int priority;
   private final Set<GangPermission> permissions;

   public GangRank(@NotNull String id, @NotNull String name, int priority, @NotNull Set<GangPermission> permissions) {
      this.id = id;
      this.name = name;
      this.priority = priority;
      this.permissions = permissions;
   }

   public static @NotNull GangRank read(@NotNull FileConfig config, @NotNull String path, @NotNull String id) {
      String name = (String)ConfigValue.create(path + ".Name", StringUtil.capitalizeUnderscored(id), new String[0]).read(config);
      int priority = (Integer)ConfigValue.create(path + ".Priority", 0, new String[0]).read(config);
      Set<GangPermission> permissions = Lists.modify(config.getStringSet(path + ".Permissions"), (raw) -> (GangPermission)Enums.get(raw, GangPermission.class));
      permissions.removeIf(Objects::isNull);
      return new GangRank(id, name, priority, permissions);
   }

   public void write(@NotNull FileConfig config, @NotNull String path) {
      config.set(path + ".Name", this.name);
      config.set(path + ".Priority", this.priority);
      config.set(path + ".Permissions", Lists.modify(this.permissions, Enum::name));
   }

   public void inheritancePermissions(@NotNull Set<GangPermission> permissions) {
      this.permissions.addAll(permissions);
   }

   public boolean isPermitted(@NotNull GangPermission permission) {
      return this.permissions.contains(permission) || this.permissions.contains(GangPermission.ALL);
   }

   public boolean isAboveOrEqual(@NotNull GangRank other) {
      return this.isAbove(other) || this.isEqual(other);
   }

   public boolean isAbove(@NotNull GangRank other) {
      return this.priority > other.priority;
   }

   public boolean isEqual(@NotNull GangRank other) {
      return this.priority == other.priority;
   }

   public boolean isUnder(@NotNull GangRank other) {
      return other.isAbove(this);
   }

   public @NotNull String getId() {
      return this.id;
   }

   public @NotNull String getName() {
      return this.name;
   }

   public int getPriority() {
      return this.priority;
   }

   public @NotNull Set<GangPermission> getPermissions() {
      return this.permissions;
   }
}
