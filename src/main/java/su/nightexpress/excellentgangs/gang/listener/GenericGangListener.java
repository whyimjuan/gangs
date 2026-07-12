package su.nightexpress.excellentgangs.gang.listener;

import org.bukkit.damage.DamageSource;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.jetbrains.annotations.NotNull;
import su.nightexpress.excellentgangs.GangsPlugin;
import su.nightexpress.excellentgangs.gang.Gang;
import su.nightexpress.excellentgangs.gang.GangManager;
import su.nightexpress.nightcore.manager.AbstractListener;

public class GenericGangListener extends AbstractListener<GangsPlugin> {
   private final GangManager manager;

   public GenericGangListener(@NotNull GangsPlugin plugin, @NotNull GangManager manager) {
      super(plugin);
      this.manager = manager;
   }

   @EventHandler(
      priority = EventPriority.NORMAL
   )
   public void onJoin(@NotNull PlayerJoinEvent event) {
      this.manager.handleJoin(event.getPlayer());
   }

   @EventHandler(
      priority = EventPriority.NORMAL
   )
   public void onJoin(@NotNull PlayerQuitEvent event) {
      this.manager.handleQuit(event.getPlayer());
   }

   @EventHandler(
      priority = EventPriority.LOW,
      ignoreCancelled = true
   )
   public void onDamage(EntityDamageEvent event) {
      Entity var3 = event.getEntity();
      if (var3 instanceof Player victim) {
         Gang gang = this.manager.getPlayerGang(victim);
         if (gang != null) {
            DamageSource source = event.getDamageSource();
            Entity var6 = source.getCausingEntity();
            if (var6 instanceof Player) {
               Player damager = (Player)var6;
               if (gang.isMember(damager) && !gang.isFriendlyFire()) {
                  event.setCancelled(true);
               }

            }
         }
      }
   }
}
