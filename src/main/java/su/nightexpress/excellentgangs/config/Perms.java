package su.nightexpress.excellentgangs.config;

import org.bukkit.permissions.Permission;
import su.nightexpress.nightcore.util.wrapper.UniPermission;

public class Perms {
   public static final String PREFIX = "excellentgangs.";
   public static final String PREFIX_COMMAND = "excellentgangs.command.";
   public static final String PREFIX_BYPASS = "excellentgangs.bypass.";
   public static final UniPermission PLUGIN = new UniPermission("excellentgangs.*");
   public static final UniPermission COMMAND = new UniPermission("excellentgangs.command.*");
   public static final UniPermission BYPASS = new UniPermission("excellentgangs.bypass.*");
   public static final UniPermission CHAT_SPY = new UniPermission("excellentgangs.chat.spy");
   public static final UniPermission COMMAND_RELOAD = new UniPermission("excellentgangs.command.reload");
   public static final UniPermission COMMAND_GANG = new UniPermission("excellentgangs.command.gang");
   public static final UniPermission COMMAND_GANG_CREATE = new UniPermission("excellentgangs.command.gang.create");
   public static final UniPermission COMMAND_GANG_MENU = new UniPermission("excellentgangs.command.gang.menu");
   public static final UniPermission COMMAND_GANG_JOIN = new UniPermission("excellentgangs.command.gang.join");

   static {
      PLUGIN.addChildren(new Permission[]{COMMAND, BYPASS, CHAT_SPY});
      COMMAND.addChildren(new Permission[]{COMMAND_GANG, COMMAND_RELOAD});
      COMMAND_GANG.addChildren(new Permission[]{COMMAND_GANG_CREATE, COMMAND_GANG_MENU, COMMAND_GANG_JOIN});
   }
}
