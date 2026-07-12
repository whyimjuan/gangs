package su.nightexpress.excellentgangs.dialog;

import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import su.nightexpress.nightcore.bridge.dialog.wrap.WrappedDialog;
import su.nightexpress.nightcore.locale.LangContainer;
import su.nightexpress.nightcore.ui.dialog.Dialogs;
import su.nightexpress.nightcore.util.text.night.wrapper.TagWrappers;

public abstract class GangDialog<T> implements LangContainer {
   public abstract @NotNull WrappedDialog create(@NotNull Player var1, @NotNull T var2);

   public void show(@NotNull Player player, @NotNull T source, @NotNull Runnable callback) {
      Dialogs.showDialog(player, this.create(player, source), callback);
   }

   protected static @NotNull String title(@NotNull String prefix, @NotNull String title) {
      String var10000 = TagWrappers.YELLOW.and(TagWrappers.BOLD).wrap(prefix.toUpperCase());
      return var10000 + TagWrappers.DARK_GRAY.wrap(" » ") + TagWrappers.WHITE.wrap(title);
   }
}
