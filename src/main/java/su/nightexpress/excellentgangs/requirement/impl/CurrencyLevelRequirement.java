package su.nightexpress.excellentgangs.requirement.impl;

import java.util.Optional;
import org.jetbrains.annotations.NotNull;
import su.nightexpress.excellentgangs.gang.Gang;
import su.nightexpress.excellentgangs.requirement.type.ConfigurableLevelRequirement;
import su.nightexpress.nightcore.bridge.currency.Currency;
import su.nightexpress.nightcore.config.ConfigValue;
import su.nightexpress.nightcore.config.FileConfig;
import su.nightexpress.nightcore.integration.currency.EconomyBridge;
import su.nightexpress.nightcore.util.NumberUtil;

public class CurrencyLevelRequirement extends ConfigurableLevelRequirement {
   private final String currencyId;
   private final double amount;

   public CurrencyLevelRequirement(@NotNull String id, @NotNull String currencyId, double amount) {
      super("currency", id);
      this.currencyId = currencyId;
      this.amount = amount;
   }

   public static @NotNull CurrencyLevelRequirement read(@NotNull FileConfig config, @NotNull String path, @NotNull String id) {
      String currencyId = (String)ConfigValue.create(path + ".CurrencyId", "vault", new String[0]).read(config);
      double amount = (Double)ConfigValue.create(path + ".Amount", (double)0.0F, new String[0]).read(config);
      return new CurrencyLevelRequirement(id, currencyId, amount);
   }

   protected void writeAdditional(@NotNull FileConfig config, @NotNull String path) {
      config.set(path + ".CurrencyId", this.currencyId);
      config.set(path + ".Amount", this.amount);
   }

   private @NotNull Optional<Currency> currency() {
      return EconomyBridge.currency(this.currencyId);
   }

   public @NotNull String getDisplayName() {
      return (String)this.currency().map(Currency::getName).orElse(this.currencyId);
   }

   public @NotNull String getFormatted() {
      return (String)this.currency().map((currency) -> currency.format(this.amount)).orElse(NumberUtil.format(this.amount));
   }

   public boolean isMet(@NotNull Gang gang) {
      return gang.getBank().hasEnough(this.currencyId, this.amount);
   }

   public void pay(@NotNull Gang gang) {
      gang.getBank().withdraw(this.currencyId, this.amount);
   }

   public void refund(@NotNull Gang gang) {
      gang.getBank().deposit(this.currencyId, this.amount);
   }
}
