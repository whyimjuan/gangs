package su.nightexpress.excellentgangs.dialog.gang;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.stream.Collectors;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import su.nightexpress.excellentgangs.GangsPlugin;
import su.nightexpress.excellentgangs.dialog.GangDialog;
import su.nightexpress.excellentgangs.gang.Gang;
import su.nightexpress.excellentgangs.gang.bank.GangBank;
import su.nightexpress.excellentgangs.gang.rank.GangPermission;
import su.nightexpress.excellentgangs.util.GangUtils;
import su.nightexpress.nightcore.bridge.common.NightNbtHolder;
import su.nightexpress.nightcore.bridge.currency.Currency;
import su.nightexpress.nightcore.bridge.dialog.wrap.WrappedDialog;
import su.nightexpress.nightcore.bridge.dialog.wrap.body.WrappedDialogBody;
import su.nightexpress.nightcore.bridge.dialog.wrap.button.WrappedActionButton;
import su.nightexpress.nightcore.bridge.dialog.wrap.input.WrappedDialogInput;
import su.nightexpress.nightcore.bridge.dialog.wrap.input.single.WrappedSingleOptionEntry;
import su.nightexpress.nightcore.integration.currency.EconomyBridge;
import su.nightexpress.nightcore.locale.LangEntry;
import su.nightexpress.nightcore.locale.entry.ButtonLocale;
import su.nightexpress.nightcore.locale.entry.DialogElementLocale;
import su.nightexpress.nightcore.locale.entry.TextLocale;
import su.nightexpress.nightcore.ui.dialog.Dialogs;
import su.nightexpress.nightcore.ui.dialog.build.DialogActions;
import su.nightexpress.nightcore.ui.dialog.build.DialogBases;
import su.nightexpress.nightcore.ui.dialog.build.DialogBodies;
import su.nightexpress.nightcore.ui.dialog.build.DialogButtons;
import su.nightexpress.nightcore.ui.dialog.build.DialogInputs;
import su.nightexpress.nightcore.ui.dialog.build.DialogTypes;
import su.nightexpress.nightcore.util.text.night.wrapper.TagWrappers;

public class GangBankDialog extends GangDialog<Gang> {
   private static final TextLocale TITLE = LangEntry.builder("Dialog.Bank.Title").text(title("Gang", "Bank Management"));
   private static final DialogElementLocale BODY;
   private static final TextLocale BODY_BALANCE_ENTRY;
   private static final TextLocale INPUT_CURRENCY;
   private static final TextLocale INPUT_AMOUNT;
   private static final ButtonLocale BUTTON_DEPOSIT;
   private static final ButtonLocale BUTTON_WITHDRAW;
   private static final String JSON_CURRENCY = "currency";
   private static final String JSON_AMOUNT = "amount";
   private static final String ACTION_DEPOSIT = "deposit";
   private static final String ACTION_WITHDRAW = "withdraw";
   private final GangsPlugin plugin;

   public GangBankDialog(@NotNull GangsPlugin plugin) {
      this.plugin = plugin;
   }

   public @NotNull WrappedDialog create(@NotNull Player player, @NotNull Gang gang) {
      List<Currency> currencies = new ArrayList();
      List<WrappedSingleOptionEntry> entries = new ArrayList();
      List<WrappedActionButton> buttons = new ArrayList();
      EconomyBridge.getCurrencies().stream().sorted(Comparator.comparing(Currency::getInternalId)).forEach((currency) -> {
         if (GangUtils.isAllowedBankCurrency(currency)) {
            currencies.add(currency);
            entries.add(new WrappedSingleOptionEntry(currency.getInternalId(), currency.getName(), false));
         }

      });
      if (gang.isPermitted(player, GangPermission.DEPOSIT_TO_BANK)) {
         buttons.add(DialogButtons.action(BUTTON_DEPOSIT).action(DialogActions.customClick("deposit")).build());
      }

      if (gang.isPermitted(player, GangPermission.WITHDRAW_FROM_BANK)) {
         buttons.add(DialogButtons.action(BUTTON_WITHDRAW).action(DialogActions.customClick("withdraw")).build());
      }

      GangBank bank = gang.getBank();
      String balances = (String)currencies.stream().map((currency) -> currency.applyFormat(BODY_BALANCE_ENTRY.text(), bank.getBalance(currency))).collect(Collectors.joining("\n"));
      return Dialogs.create((builder) -> {
         builder.base(DialogBases.builder(TITLE).body(new WrappedDialogBody[]{DialogBodies.plainMessage(BODY.replace((str) -> str.replace("%balance%", balances)))}).inputs(new WrappedDialogInput[]{DialogInputs.singleOption("currency", INPUT_CURRENCY, entries).build(), DialogInputs.text("amount", INPUT_AMOUNT).maxLength(8).initial("0").build()}).build());
         builder.type(DialogTypes.multiAction(buttons).exitAction(DialogButtons.back()).columns(2).build());
         builder.handleResponse("deposit", (viewer, identifier, nbtHolder) -> {
            if (nbtHolder != null) {
               this.handleAction(nbtHolder, (currency, amount) -> {
                  this.plugin.getGangManager().depositToBank(player, gang, currency, amount);
                  viewer.callback();
               });
            }
         });
         builder.handleResponse("withdraw", (viewer, identifier, nbtHolder) -> {
            if (nbtHolder != null) {
               this.handleAction(nbtHolder, (currency, amount) -> {
                  this.plugin.getGangManager().withdrawFromBank(player, gang, currency, amount);
                  viewer.callback();
               });
            }
         });
      });
   }

   private void handleAction(@NotNull NightNbtHolder nbtHolder, @NotNull BiConsumer<Currency, Double> consumer) {
      String currencyId = (String)nbtHolder.getText("currency").orElse((Object)null);
      if (currencyId != null) {
         Currency currency = EconomyBridge.getCurrency(currencyId);
         if (currency != null && GangUtils.isAllowedBankCurrency(currency)) {
            double amount = nbtHolder.getDouble("amount", (double)0.0F);
            if (!(amount <= (double)0.0F)) {
               consumer.accept(currency, amount);
            }
         }
      }
   }

   static {
      LangEntry.Builder var10000 = LangEntry.builder("Dialog.Bank.Body.Main");
      String[] var10002 = new String[4];
      String var10005 = TagWrappers.SOFT_YELLOW.wrap("currency");
      var10002[0] = "Select the desired " + var10005 + " and enter the " + TagWrappers.SOFT_YELLOW.wrap("amount") + " you want to withdraw or deposit into the bank.";
      var10002[1] = "";
      var10002[2] = TagWrappers.GREEN.and(TagWrappers.BOLD).wrap("BANK BALANCE:");
      var10002[3] = "%balance%";
      BODY = var10000.dialogElement(400, var10002);
      BODY_BALANCE_ENTRY = LangEntry.builder("Dialog.Bank.Body.BalanceEntry").text("%currency_name%: " + TagWrappers.SOFT_YELLOW.wrap("%amount%"));
      INPUT_CURRENCY = LangEntry.builder("Dialog.Bank.Input.Currency").text((String)TagWrappers.SPRITE_NO_ATLAS.apply("item/emerald") + " Currency");
      INPUT_AMOUNT = LangEntry.builder("Dialog.Bank.Input.Amount").text("Amount");
      BUTTON_DEPOSIT = LangEntry.builder("Dialog.Bank.Button.Deposit").button(TagWrappers.GREEN.wrap("↑") + " Deposit");
      BUTTON_WITHDRAW = LangEntry.builder("Dialog.Bank.Button.Withdraw").button(TagWrappers.RED.wrap("↓") + " Withdraw");
   }
}
