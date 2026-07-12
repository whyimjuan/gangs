package su.nightexpress.excellentgangs.dialog;

import java.util.HashSet;
import java.util.Set;
import java.util.function.Supplier;
import org.jetbrains.annotations.NotNull;
import su.nightexpress.excellentgangs.GangsPlugin;
import su.nightexpress.excellentgangs.dialog.gang.GangBankDialog;
import su.nightexpress.excellentgangs.dialog.gang.GangCreateDialog;
import su.nightexpress.excellentgangs.dialog.gang.GangDemoteDialog;
import su.nightexpress.excellentgangs.dialog.gang.GangDisbandDialog;
import su.nightexpress.excellentgangs.dialog.gang.GangInviteDialog;
import su.nightexpress.excellentgangs.dialog.gang.GangKickDialog;
import su.nightexpress.excellentgangs.dialog.gang.GangNameDialog;
import su.nightexpress.excellentgangs.dialog.gang.GangPromoteDialog;
import su.nightexpress.excellentgangs.dialog.gang.GangTransferDialog;
import su.nightexpress.excellentgangs.dialog.gang.GangUpgradeDialog;
import su.nightexpress.nightcore.bridge.registry.Holder;
import su.nightexpress.nightcore.manager.AbstractManager;

public class GangDialogs extends AbstractManager<GangsPlugin> {
   private static final Set<Holder<?>> HOLDERS = new HashSet();
   public static final Holder<GangCreateDialog> GANG_CREATE = new Holder();
   public static final Holder<GangInviteDialog> GANG_INVITE = new Holder();
   public static final Holder<GangKickDialog> GANG_KICK = new Holder();
   public static final Holder<GangTransferDialog> GANG_TRANSFER = new Holder();
   public static final Holder<GangPromoteDialog> GANG_PROMOTE = new Holder();
   public static final Holder<GangDemoteDialog> GANG_DEMOTE = new Holder();
   public static final Holder<GangDisbandDialog> GANG_DISBAND = new Holder();
   public static final Holder<GangNameDialog> GANG_NAME = new Holder();
   public static final Holder<GangBankDialog> GANG_BANK = new Holder();
   public static final Holder<GangUpgradeDialog> GANG_UPGRADE = new Holder();

   public GangDialogs(@NotNull GangsPlugin plugin) {
      super(plugin);
   }

   protected void onLoad() {
      this.register(GANG_CREATE, GangCreateDialog::new);
      this.register(GANG_NAME, () -> new GangNameDialog((GangsPlugin)this.plugin));
      this.register(GANG_INVITE, () -> new GangInviteDialog((GangsPlugin)this.plugin));
      this.register(GANG_KICK, GangKickDialog::new);
      this.register(GANG_TRANSFER, GangTransferDialog::new);
      this.register(GANG_PROMOTE, GangPromoteDialog::new);
      this.register(GANG_DEMOTE, GangDemoteDialog::new);
      this.register(GANG_DISBAND, GangDisbandDialog::new);
      this.register(GANG_BANK, () -> new GangBankDialog((GangsPlugin)this.plugin));
      this.register(GANG_UPGRADE, GangUpgradeDialog::new);
   }

   protected void onShutdown() {
      HOLDERS.forEach(Holder::clear);
      HOLDERS.clear();
   }

   private <T extends GangDialog<?>> void register(@NotNull Holder<T> holder, @NotNull Supplier<T> supplier) {
      T dialog = (T)(supplier.get());
      ((GangsPlugin)this.plugin).injectLang(dialog);
      holder.set(dialog);
      HOLDERS.add(holder);
   }
}
