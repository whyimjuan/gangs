package su.nightexpress.excellentgangs.dialog.gang;

import java.util.List;
import org.jetbrains.annotations.NotNull;
import su.nightexpress.excellentgangs.dialog.generic.GenericConfirmDialog;
import su.nightexpress.excellentgangs.gang.Gang;
import su.nightexpress.nightcore.bridge.dialog.wrap.body.WrappedDialogBody;
import su.nightexpress.nightcore.locale.LangEntry;
import su.nightexpress.nightcore.locale.entry.DialogElementLocale;
import su.nightexpress.nightcore.ui.dialog.build.DialogBodies;
import su.nightexpress.nightcore.util.text.night.wrapper.TagWrappers;

public class GangDisbandDialog extends GenericConfirmDialog<Gang> {
   private static final DialogElementLocale BODY;

   protected @NotNull List<WrappedDialogBody> body(@NotNull Gang gang) {
      return List.of(DialogBodies.plainMessage(BODY.replace(gang.replacePlaceholders())));
   }

   static {
      BODY = LangEntry.builder("Dialog.Gang.Disband.Body").dialogElement(400, new String[]{"You're about to disband your " + TagWrappers.SOFT_RED.wrap("%gang_name%") + " gang.", "", TagWrappers.YELLOW.wrap("Do you want to continue?")});
   }
}
