package su.nightexpress.excellentgangs.gang.vault;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import su.nightexpress.excellentgangs.gang.Gang;

public class GangVault {
   private final UUID gangId;
   private final Map<Integer, ItemStack> itemMap;
   private boolean inUse;

   public static @NotNull GangVault create(@NotNull Gang gang) {
      return new GangVault(gang.getId(), new HashMap());
   }

   public GangVault(@NotNull UUID gangId, @NotNull Map<Integer, ItemStack> items) {
      this.gangId = gangId;
      this.itemMap = items;
   }

   public @Nullable ItemStack getItem(int index) {
      return (ItemStack)this.itemMap.get(index);
   }

   public void setItem(int index, @Nullable ItemStack itemStack) {
      if (itemStack != null && !itemStack.getType().isAir()) {
         this.itemMap.put(index, new ItemStack(itemStack));
      } else {
         this.itemMap.remove(index);
      }

   }

   public int countItems() {
      return this.itemMap.size();
   }

   public @NotNull UUID getGangId() {
      return this.gangId;
   }

   public @NotNull Map<Integer, ItemStack> getItems() {
      return Map.copyOf(this.itemMap);
   }

   public boolean isInUse() {
      return this.inUse;
   }

   public void setInUse(boolean inUse) {
      this.inUse = inUse;
   }
}
