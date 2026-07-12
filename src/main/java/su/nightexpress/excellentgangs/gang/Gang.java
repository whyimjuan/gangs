package su.nightexpress.excellentgangs.gang;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import su.nightexpress.excellentgangs.GangsPlaceholders;
import su.nightexpress.excellentgangs.api.level.LevelFeature;
import su.nightexpress.excellentgangs.config.Config;
import su.nightexpress.excellentgangs.gang.bank.GangBank;
import su.nightexpress.excellentgangs.gang.level.GangLevel;
import su.nightexpress.excellentgangs.gang.rank.GangPermission;
import su.nightexpress.excellentgangs.gang.vault.GangVault;
import su.nightexpress.nightcore.locale.entry.MessageLocale;
import su.nightexpress.nightcore.locale.message.LangMessage;
import su.nightexpress.nightcore.util.Players;
import su.nightexpress.nightcore.util.placeholder.Replacer;

public class Gang {
   private final UUID id;
   private final GangBank bank;
   private final Map<UUID, GangMember> memberByIdMap;
   private final Map<UUID, GangInvite> inviteMap;
   private String idName;
   private String name;
   private UUID ownerId;
   private GangLevel level;
   private GangVault vault;
   private boolean friendlyFire;
   private String prefix;
   private boolean dirty;

   public Gang(@NotNull UUID id, @NotNull String idName, @NotNull String name, @NotNull UUID ownerId, @NotNull GangLevel level, @NotNull GangBank bank, boolean friendlyFire, @NotNull Map<UUID, GangMember> memberByIdMap) {
      this.id = id;
      this.idName = idName;
      this.name = name;
      this.ownerId = ownerId;
      this.level = level;
      this.bank = bank;
      this.memberByIdMap = memberByIdMap;
      this.inviteMap = new HashMap();
      this.setFriendlyFire(friendlyFire);
      this.getMembers().forEach((member) -> member.setGang(this));
      this.updatePrefix();
   }

   public @NotNull UnaryOperator<String> replacePlaceholders() {
      return GangsPlaceholders.GANG.replacer(this);
   }

   public void updatePrefix() {
      this.prefix = (String)this.replacePlaceholders().apply((String)Config.GANG_PREFIX_INTERNAL.get());
   }

   private @NotNull LangMessage message(@NotNull MessageLocale locale) {
      return !(Boolean)Config.GANG_PREFIX_ENABLED.get() ? locale.message() : locale.withPrefix(this.prefix);
   }

   public void rename(@NotNull String idName, @NotNull String name) {
      this.idName = idName;
      this.name = name;
      this.updatePrefix();
   }

   public void level(@NotNull GangLevel level) {
      this.level = level;
      this.updatePrefix();
   }

   public void sendInternalMessage(@NotNull MessageLocale locale) {
      this.sendInternalMessage(locale, (Consumer)null);
   }

   public void sendInternalMessage(@NotNull MessageLocale locale, @Nullable Consumer<Replacer> consumer) {
      this.sendMessage(locale, (Collection)this.getOnlinePlayers(), consumer);
   }

   public void sendMessage(@NotNull MessageLocale locale, @NotNull CommandSender sender) {
      this.sendMessage(locale, sender, (Consumer)null);
   }

   public void sendMessage(@NotNull MessageLocale locale, @NotNull CommandSender sender, @Nullable Consumer<Replacer> consumer) {
      this.sendMessage(locale, (Collection)List.of(sender), consumer);
   }

   public void sendMessage(@NotNull MessageLocale locale, @NotNull Collection<? extends CommandSender> senders, @Nullable Consumer<Replacer> consumer) {
      this.message(locale).send(senders, (replacer) -> {
         replacer.replace(this.replacePlaceholders());
         if (consumer != null) {
            consumer.accept(replacer);
         }

      });
   }

   public void addInvite(@NotNull GangInvite invite) {
      this.inviteMap.put(invite.getPlayerId(), invite);
   }

   public boolean removeInvite(@NotNull GangInvite invite) {
      return this.removeInvite(invite.getPlayerId());
   }

   public boolean removeInvite(@NotNull UUID playerId) {
      return this.inviteMap.remove(playerId) != null;
   }

   public void removeExpiredInvites() {
      this.inviteMap.values().removeIf(GangInvite::isExpired);
   }

   public @Nullable GangInvite getInvite(@NotNull UUID playerId) {
      return (GangInvite)this.inviteMap.get(playerId);
   }

   public void addMember(@NotNull GangMember member) {
      member.setGang(this);
      this.memberByIdMap.put(member.getPlayerId(), member);
   }

   public boolean removeMember(@NotNull GangMember member) {
      return this.removeMember(member.getPlayerId());
   }

   public boolean removeMember(@NotNull Player player) {
      return this.removeMember(player.getUniqueId());
   }

   public boolean removeMember(@NotNull UUID playerId) {
      GangMember member = (GangMember)this.memberByIdMap.remove(playerId);
      if (member == null) {
         return false;
      } else {
         member.setGang((Gang)null);
         return true;
      }
   }

   public @NotNull Set<Player> getOnlinePlayers() {
      return (Set)this.getMembers().stream().map(GangMember::getPlayer).filter(Objects::nonNull).collect(Collectors.toSet());
   }

   public @NotNull Set<GangMember> getMembers() {
      return new HashSet(this.memberByIdMap.values());
   }

   public @NotNull Set<UUID> getMemberIds() {
      return new HashSet(this.memberByIdMap.keySet());
   }

   public @NotNull Set<String> getMemberNames() {
      return (Set)this.memberByIdMap.values().stream().map(GangMember::getName).collect(Collectors.toSet());
   }

   public @Nullable GangMember getMember(@NotNull String playerName) {
      return (GangMember)this.memberByIdMap.values().stream().filter((member) -> member.getName().equalsIgnoreCase(playerName)).findFirst().orElse((Object)null);
   }

   public @Nullable GangMember getMember(@NotNull Player player) {
      return this.getMember(player.getUniqueId());
   }

   public @NotNull Optional<GangMember> member(@NotNull Player player) {
      return Optional.ofNullable(this.getMember(player));
   }

   public @Nullable GangMember getMember(@NotNull UUID id) {
      return (GangMember)this.memberByIdMap.get(id);
   }

   public @NotNull Optional<GangMember> member(@NotNull UUID id) {
      return Optional.ofNullable(this.getMember(id));
   }

   public @NotNull GangMember getOwnerMember() {
      return (GangMember)this.member(this.ownerId).orElseThrow();
   }

   public boolean hasInvite(@NotNull Player player) {
      return this.hasInvite(player.getUniqueId());
   }

   public boolean hasInvite(@NotNull UUID playerId) {
      this.removeExpiredInvites();
      return this.inviteMap.containsKey(playerId);
   }

   public boolean isMember(@NotNull Player player) {
      return this.isMember(player.getUniqueId());
   }

   public boolean isMember(@NotNull UUID id) {
      return this.memberByIdMap.containsKey(id);
   }

   public boolean isOwner(@NotNull Player player) {
      return this.isOwner(player.getUniqueId());
   }

   public boolean isOwner(@NotNull UUID playerId) {
      return this.ownerId.equals(playerId);
   }

   public boolean isPermitted(@NotNull Player player, @NotNull GangPermission permission) {
      return (Boolean)this.member(player).map((member) -> member.isPermitted(permission)).orElse(false);
   }

   public int countMembers() {
      return this.memberByIdMap.size();
   }

   public int getMembersLimit() {
      return this.level.getMaxMembers();
   }

   public boolean isMaxMembers() {
      return this.countMembers() >= this.getMembersLimit();
   }

   public boolean isVaultUnlocked() {
      return this.level.hasFeature(LevelFeature.VAULT);
   }

   public int getVaultSize() {
      return this.level.getVaultSize();
   }

   public void markDirty() {
      this.dirty = true;
   }

   public void markClean() {
      this.dirty = false;
   }

   public boolean isDirty() {
      return this.dirty;
   }

   public boolean hasVault() {
      return this.vault != null;
   }

   public @Nullable Player getOwner() {
      return Players.getPlayer(this.ownerId);
   }

   public @NotNull String getOwnerName() {
      return this.getOwnerMember().getName();
   }

   public @NotNull UUID getId() {
      return this.id;
   }

   public @NotNull String getIdName() {
      return this.idName;
   }

   public @NotNull String getName() {
      return this.name;
   }

   public @NotNull UUID getOwnerId() {
      return this.ownerId;
   }

   public void setOwnerId(@NotNull UUID ownerId) {
      this.ownerId = ownerId;
   }

   public @NotNull GangLevel getLevel() {
      return this.level;
   }

   public @NotNull GangBank getBank() {
      return this.bank;
   }

   public @NotNull GangVault getVault() {
      return this.vault;
   }

   public void setVault(@Nullable GangVault vault) {
      this.vault = vault;
   }

   public boolean isFriendlyFire() {
      return this.friendlyFire;
   }

   public void setFriendlyFire(boolean friendlyFire) {
      this.friendlyFire = friendlyFire;
   }

   public @NotNull Map<UUID, GangMember> getMemberByIdMap() {
      return this.memberByIdMap;
   }
}
