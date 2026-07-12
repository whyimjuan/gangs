package su.nightexpress.excellentgangs.dialog.gang;

import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import su.nightexpress.excellentgangs.config.Config;
import su.nightexpress.excellentgangs.dialog.GangDialog;
import su.nightexpress.excellentgangs.gang.GangManager;
import su.nightexpress.nightcore.bridge.dialog.wrap.WrappedDialog;
import su.nightexpress.nightcore.bridge.dialog.wrap.body.WrappedDialogBody;
import su.nightexpress.nightcore.bridge.dialog.wrap.button.WrappedActionButton;
import su.nightexpress.nightcore.bridge.dialog.wrap.input.WrappedDialogInput;
import su.nightexpress.nightcore.locale.LangEntry;
import su.nightexpress.nightcore.locale.entry.DialogElementLocale;
import su.nightexpress.nightcore.locale.entry.TextLocale;
import su.nightexpress.nightcore.ui.dialog.Dialogs;
import su.nightexpress.nightcore.ui.dialog.build.DialogBases;
import su.nightexpress.nightcore.ui.dialog.build.DialogBodies;
import su.nightexpress.nightcore.ui.dialog.build.DialogButtons;
import su.nightexpress.nightcore.ui.dialog.build.DialogInputs;
import su.nightexpress.nightcore.ui.dialog.build.DialogTypes;
import su.nightexpress.nightcore.util.text.night.wrapper.TagWrappers;

public class GangCreateDialog extends GangDialog<GangManager> {
   private static final TextLocale TITLE = LangEntry.builder("Dialog.Gang.Creation.Title").text(title("Gang", "Creation"));
   private static final DialogElementLocale BODY = LangEntry.builder("Dialog.Gang.Creation.Body").dialogElement(400, new String[]{"Enter a new name for your gang."});
   private static final TextLocale INPUT_NAME;
   private static final String JSON_NAME = "name";

   public @NotNull WrappedDialog create(@NotNull Player player, @NotNull GangManager manager) {
      return Dialogs.create((builder) -> {
         builder.base(DialogBases.builder(TITLE).body(new WrappedDialogBody[]{DialogBodies.plainMessage(BODY)}).inputs(new WrappedDialogInput[]{DialogInputs.text("name", INPUT_NAME).maxLength((Integer)Config.GANG_NAME_LENGTH_MAX.get()).build()}).build());
         builder.type(DialogTypes.multiAction(new WrappedActionButton[]{DialogButtons.ok()}).exitAction(DialogButtons.back()).build());
         builder.handleResponse("ok", (viewer, identifier, nbtHolder) -> {
            if (nbtHolder != null) {
               String name = (String)nbtHolder.getText("name").orElse((Object)null);
               if (name != null && !name.isBlank()) {
                  manager.createGang(player, name);
                  viewer.callback();
               }
            }
         });
      });
   }

   static {
      INPUT_NAME = LangEntry.builder("Dialog.Gang.Creation.Input.Name").text((String)TagWrappers.SPRITE_NO_ATLAS.apply("item/name_tag") + " Name");
   }
}
