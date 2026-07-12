package su.nightexpress.excellentgangs.dialog.gang;

import java.util.List;
import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;
import su.nightexpress.excellentgangs.dialog.generic.GenericConfirmDialog;
import su.nightexpress.excellentgangs.gang.GangMember;
import su.nightexpress.nightcore.bridge.dialog.wrap.body.WrappedDialogBody;
import su.nightexpress.nightcore.locale.LangEntry;
import su.nightexpress.nightcore.locale.entry.DialogElementLocale;
import su.nightexpress.nightcore.ui.dialog.build.DialogBodies;
import su.nightexpress.nightcore.util.bukkit.NightItem;
import su.nightexpress.nightcore.util.text.night.wrapper.TagWrappers;

public class GangTransferDialog extends GenericConfirmDialog<GangMember> {
   private static final DialogElementLocale BODY;

   protected @NotNull List<WrappedDialogBody> body(@NotNull GangMember member) {
      return List.of(DialogBodies.item(NightItem.fromType(Material.PLAYER_HEAD).setPlayerProfile(member.getProfile())).showTooltip(false).build(), DialogBodies.plainMessage(BODY.replace((s) -> {
         if (member.hasGang()) {
            s = (String)member.getGang().replacePlaceholders().apply(s);
         }

         s = (String)member.replacePlaceholders().apply(s);
         return s;
      })));
   }

   static {
      LangEntry.Builder var10000 = LangEntry.builder("Dialog.Gang.Transfer.Body");
      String[] var10002 = new String[3];
      String var10005 = TagWrappers.SOFT_RED.wrap("%gang_name%");
      var10002[0] = "You're about to transfer the " + var10005 + " gang leadership to " + TagWrappers.SOFT_RED.wrap("%member_name%") + " " + TagWrappers.GRAY.wrap("(" + TagWrappers.GOLD.wrap("%member_rank%") + ")") + ".";
      var10002[1] = "";
      var10002[2] = TagWrappers.YELLOW.wrap("Do you want to continue?");
      BODY = var10000.dialogElement(400, var10002);
   }
}
