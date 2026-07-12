package su.nightexpress.excellentgangs.dialog.generic;

import java.util.List;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import su.nightexpress.excellentgangs.config.Lang;
import su.nightexpress.excellentgangs.dialog.GangDialog;
import su.nightexpress.nightcore.bridge.dialog.wrap.WrappedDialog;
import su.nightexpress.nightcore.bridge.dialog.wrap.body.WrappedDialogBody;
import su.nightexpress.nightcore.bridge.dialog.wrap.button.WrappedActionButton;
import su.nightexpress.nightcore.ui.dialog.Dialogs;
import su.nightexpress.nightcore.ui.dialog.build.DialogBases;
import su.nightexpress.nightcore.ui.dialog.build.DialogButtons;
import su.nightexpress.nightcore.ui.dialog.build.DialogTypes;

public abstract class GenericConfirmDialog<T> extends GangDialog<T> {
   protected abstract @NotNull List<WrappedDialogBody> body(@NotNull T var1);

   public @NotNull WrappedDialog create(@NotNull Player player, @NotNull T source) {
      return Dialogs.create((builder) -> {
         builder.base(DialogBases.builder(Lang.DIALOG_GENERIC_CONFIRMATION_TITLE).body(this.body(source)).build());
         builder.type(DialogTypes.multiAction(new WrappedActionButton[]{DialogButtons.ok(), DialogButtons.cancel()}).exitAction(DialogButtons.back()).build());
         builder.handleResponse("ok", (viewer, identifier, nbtHolder) -> viewer.callback());
      });
   }
}
