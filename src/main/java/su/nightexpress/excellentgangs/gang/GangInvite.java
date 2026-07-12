package su.nightexpress.excellentgangs.gang;

import java.util.UUID;
import org.jetbrains.annotations.NotNull;
import su.nightexpress.nightcore.util.TimeUtil;

public class GangInvite {
   private final UUID playerId;
   private final long expireDate;

   public GangInvite(@NotNull UUID playerId, long expireDate) {
      this.playerId = playerId;
      this.expireDate = expireDate;
   }

   public boolean isExpired() {
      return TimeUtil.isPassed(this.expireDate);
   }

   public @NotNull UUID getPlayerId() {
      return this.playerId;
   }

   public long getExpireDate() {
      return this.expireDate;
   }
}
