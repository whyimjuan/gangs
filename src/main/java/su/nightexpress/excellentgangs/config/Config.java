package su.nightexpress.excellentgangs.config;

import java.util.Set;
import su.nightexpress.excellentgangs.util.GangUtils;
import su.nightexpress.nightcore.config.ConfigValue;
import su.nightexpress.nightcore.util.Lists;
import su.nightexpress.nightcore.util.text.night.wrapper.TagWrappers;

public class Config {
   public static final String DIR_MENU = "/menu/";
   public static final String FILE_RANKS = "ranks.yml";
   public static final String FILE_LEVELS = "levels.yml";
   public static final ConfigValue<String[]> GENERAL_GANG_ALIASES = ConfigValue.create("General.GangAliases", new String[]{"gang"}, new String[]{"Command aliases for player gang-related commands."});
   public static final ConfigValue<Integer> GENERAL_GANG_SAVE_INTERVAL = ConfigValue.create("General.GangSaveInterval", 10, new String[]{"How often (in seconds) to save gang changes to the database?", "[Default is 10 seconds]", "[Asynchronous]"});
   public static final ConfigValue<String> GANG_NAME_PATTERN = ConfigValue.create("Gang.Name.Pattern", "[\\p{L}0-9_ ]+", new String[]{"Sets allowed gang name pattern."}).whenRead(GangUtils::setNamePattern);
   public static final ConfigValue<Integer> GANG_NAME_LENGTH_MIN = ConfigValue.create("Gang.Name.MinLength", 3, new String[]{"Sets the minimum number of characters for the gang name."});
   public static final ConfigValue<Integer> GANG_NAME_LENGTH_MAX = ConfigValue.create("Gang.Name.MaxLength", 20, new String[]{"Sets the maximum number of characters for the gang name."});
   public static final ConfigValue<Integer> GANG_INVITE_EXPIRE_TIME = ConfigValue.create("Gang.Invite.ExpireTime", 60, new String[]{"Sets gang invite expire time (in seconds)."});
   public static final ConfigValue<Boolean> GANG_PREFIX_ENABLED = ConfigValue.create("Gang.Prefix.Enabled", true, new String[]{"Controls whether internal gang messages should have its own prefix."});
   public static final ConfigValue<String> GANG_PREFIX_INTERNAL;
   public static final ConfigValue<String> CHAT_PREFIX;
   public static final ConfigValue<String> CHAT_FORMAT;
   public static final ConfigValue<Set<String>> BANK_ALLOWED_CURRENCIES;

   static {
      GANG_PREFIX_INTERNAL = ConfigValue.create("Gang.Prefix.Internal", TagWrappers.GRAY.wrap("[" + TagWrappers.WHITE.wrap("%gang_name%") + "] "), new String[]{"Sets prefix for internal gang messages."});
      CHAT_PREFIX = ConfigValue.create("Chat.Prefix", "#", new String[]{"Prefix for sending messages to the gang chat."});
      CHAT_FORMAT = ConfigValue.create("Chat.Format", "[" + TagWrappers.WHITE.wrap("%gang_name%") + "] %player_name%: %message%", new String[]{"Gang chat format."});
      BANK_ALLOWED_CURRENCIES = ConfigValue.create("Bank.Allowed_Currencies", Set.of("*"), new String[]{"List of allowed currencies for gang banks.", "Use '*' to allow all available currencies."}).onRead((set) -> Lists.modify(set, String::toLowerCase));
   }
}
