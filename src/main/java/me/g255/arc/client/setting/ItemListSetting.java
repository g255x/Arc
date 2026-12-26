package me.g255.arc.client.setting;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import net.minecraft.item.Item;
import net.minecraft.registry.DefaultedRegistry;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import me.g255.arc.client.event.EventPhase;
import me.g255.arc.client.event.UnknownEvent3;
import me.g255.arc.client.eventbus.EventBusImpl;

public class ItemListSetting extends Setting {
   public static boolean isSetting93;

   public ItemListSetting(String str, String setting889, Item... value2) {
      super(str, setting889, new ArrayList<>(Arrays.asList(value2)));
   }

   public ItemListSetting(String str, String setting890, List list) {
      super(str, setting890, list);
   }

   public void createSetting67(Item setting891) {
      UnknownEvent3 unknownEvent3 = new UnknownEvent3(this);
      unknownEvent3.computeEvent63(EventPhase.EVENT);
      EventBusImpl.INSTANCE.computeEvent2(unknownEvent3);
      ((List)this.getValue()).add(setting891);
      unknownEvent3.computeEvent63(EventPhase.otherEVENT);
      EventBusImpl.INSTANCE.computeEvent2(unknownEvent3);
   }

   public void createEvent42(Item event1580) {
      UnknownEvent3 unknownEvent3 = new UnknownEvent3(this);
      unknownEvent3.computeEvent63(EventPhase.EVENT);
      EventBusImpl.INSTANCE.computeEvent2(unknownEvent3);
      ((List)this.getValue()).remove(event1580);
      unknownEvent3.computeEvent63(EventPhase.otherEVENT);
      EventBusImpl.INSTANCE.computeEvent2(unknownEvent3);
   }

   public void createEvent43() {
      UnknownEvent3 unknownEvent3 = new UnknownEvent3(this);
      unknownEvent3.computeEvent63(EventPhase.EVENT);
      EventBusImpl.INSTANCE.computeEvent2(unknownEvent3);
      ((List)this.getValue()).clear();
      unknownEvent3.computeEvent63(EventPhase.otherEVENT);
      EventBusImpl.INSTANCE.computeEvent2(unknownEvent3);
   }

   public boolean isEvent17(Object event1581) {
      return event1581 instanceof Item ? ((List)this.setting104).contains(event1581) : false;
   }

   @Override
   public JsonObject encodeConfigValue(int event1582, int event1583, char event1584) {
      JsonObject jsonObject = super.encodeConfigValue(25681, 44222, '\u218e');
      JsonArray jsonArray = new JsonArray();
      Iterator config117 = ((List)this.getValue()).iterator();

      while (config117.hasNext()) {
         Object config118 = config117.next();
         Identifier id = Registries.ITEM.getId((Item)config118);
         jsonArray.add(id.toString());
      }

      jsonObject.add("value", jsonArray);
      return jsonObject;
   }

   public List createConfig15(JsonObject jsonObject) {
      if (!jsonObject.has("value")) {
         return null;
      }

      JsonElement jsonElement = jsonObject.get("value");
      ArrayList arrayList = new ArrayList();
      Iterator config119 = jsonElement.getAsJsonArray().iterator();

      while (config119.hasNext()) {
         String str = ((JsonElement)config119.next()).getAsString();
         DefaultedRegistry config120 = Registries.ITEM;
         Identifier id = Identifier.of(str);
         Object config121 = config120.get(id);
         arrayList.add(config121);
      }

      return arrayList;
   }

   @Override
   public Object decodeConfigValue(JsonObject jsonObject) {
      return this.createConfig15(jsonObject);
   }
}
