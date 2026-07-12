package su.nightexpress.excellentgangs.data.serialize;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;
import su.nightexpress.excellentgangs.gang.bank.GangBank;

public class GangBankSerializer implements JsonSerializer<GangBank>, JsonDeserializer<GangBank> {
   public GangBank deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
      JsonObject object = json.getAsJsonObject();
      Map<String, Double> balanceMap = (Map)context.deserialize(object.get("balance"), (new TypeToken<Map<String, Double>>() {
      }).getType());
      if (balanceMap == null) {
         balanceMap = new HashMap();
      }

      return new GangBank(balanceMap);
   }

   public JsonElement serialize(GangBank bank, Type typeOfSrc, JsonSerializationContext context) {
      JsonObject object = new JsonObject();
      object.add("balance", context.serialize(bank.getBalanceMap()));
      return object;
   }
}
