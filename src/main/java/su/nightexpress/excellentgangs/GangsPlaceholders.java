package su.nightexpress.excellentgangs;

import org.bukkit.entity.Player;
import su.nightexpress.excellentgangs.config.Lang;
import su.nightexpress.excellentgangs.gang.Gang;
import su.nightexpress.excellentgangs.gang.GangMember;
import su.nightexpress.excellentgangs.gang.level.GangLevel;
import su.nightexpress.nightcore.core.config.CoreLang;
import su.nightexpress.nightcore.util.Placeholders;
import su.nightexpress.nightcore.util.placeholder.PlaceholderList;
import su.nightexpress.nightcore.util.time.TimeFormatType;
import su.nightexpress.nightcore.util.time.TimeFormats;

public class GangsPlaceholders extends Placeholders {
   public static final String GENERIC_TO = "%to%";
   public static final String GENERIC_STATE = "%state%";
   public static final String GENERIC_INDEX = "%index%";
   public static final String GENERIC_BALANCE = "%balance%";
   public static final String GENERIC_REQUIREMENTS = "%requirements%";
   public static final String GENERIC_FEATURES = "%features%";
   public static final String GENERIC_MESSAGE = "%message%";
   public static final String GANG_ID_NAME = "%gang_idname%";
   public static final String GANG_NAME = "%gang_name%";
   public static final String GANG_OWNER_NAME = "%gang_owner_name%";
   public static final String GANG_LEVEL = "%gang_level%";
   public static final String GANG_LEVEL_NAME = "%gang_level_name%";
   public static final String GANG_MEMBERS_COUNT = "%gang_members_count%";
   public static final String GANG_MEMBERS_LIMIT = "%gang_members_limit%";
   public static final String GANG_FRIENDLY_FIRE = "%gang_friendly_fire%";
   public static final String GANG_VAULT_SIZE = "%gang_vault_size%";
   public static final String MEMBER_NAME = "%member_name%";
   public static final String MEMBER_DISPLAY_NAME = "%member_display_name%";
   public static final String MEMBER_RANK = "%member_rank%";
   public static final String MEMBER_ONLINE = "%member_online%";
   public static final String MEMBER_ONLINE_TIME = "%member_online_time%";
   public static final String LEVEL_VALUE = "%level_value%";
   public static final String LEVEL_NAME = "%level_name%";
   public static final String LEVEL_MAX_MEMBERS = "%level_max_members%";
   public static final String LEVEL_VAULT_SIZE = "%level_vault_size%";
   public static final PlaceholderList<Gang> GANG = PlaceholderList.create((list) -> list.add("%gang_idname%", Gang::getIdName).add("%gang_name%", Gang::getName).add("%gang_owner_name%", Gang::getOwnerName).add("%gang_level%", (gang) -> String.valueOf(gang.getLevel().getValue())).add("%gang_level_name%", (gang) -> gang.getLevel().getDisplayName()).add("%gang_members_count%", (gang) -> String.valueOf(gang.countMembers())).add("%gang_members_limit%", (gang) -> String.valueOf(gang.getMembersLimit())).add("%gang_friendly_fire%", (gang) -> CoreLang.STATE_ENABLED_DISALBED.get(gang.isFriendlyFire())).add("%gang_vault_size%", (gang) -> String.valueOf(gang.getVaultSize())));
   public static final PlaceholderList<GangMember> MEMBER = PlaceholderList.create((list) -> list.add("%member_name%", GangMember::getName).add("%member_display_name%", (member) -> (String)member.player().map(Player::getDisplayName).orElse(member.getName())).add("%member_rank%", (member) -> member.getRank().getName()).add("%member_online%", (member) -> Lang.OTHER_ONLINE_OFFLINE.get(member.isOnline())).add("%member_online_time%", (member) -> TimeFormats.formatSince(member.getLastLogin(), TimeFormatType.LITERAL)));
   public static final PlaceholderList<GangLevel> LEVEL = PlaceholderList.create((list) -> list.add("%level_value%", (level) -> String.valueOf(level.getValue())).add("%level_name%", GangLevel::getDisplayName).add("%level_max_members%", (level) -> String.valueOf(level.getMaxMembers())).add("%level_vault_size%", (level) -> String.valueOf(level.getVaultSize())));
}
