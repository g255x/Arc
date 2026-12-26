package me.g255.arc.client.setting;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.block.Block;
import net.minecraft.registry.DefaultedRegistry;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import me.g255.arc.client.event.EventPhase;
import me.g255.arc.client.event.UnknownEvent3;
import me.g255.arc.client.eventbus.EventBusImpl;

public class BlockListSetting extends Setting {
   public BlockListSetting(String str, String setting868, Block... value2) {
      super(str, setting868, new ArrayList<>(Arrays.asList(value2)));
   }

   public BlockListSetting(String str, String setting869, Supplier supplier, Block... value2) {
      super(str, setting869, new ArrayList<>(Arrays.asList(value2)), supplier);
   }

   public void createSetting64(Block block2) {
      UnknownEvent3 unknownEvent3 = new UnknownEvent3(this);
      unknownEvent3.computeEvent63(EventPhase.EVENT);
      EventBusImpl.INSTANCE.computeEvent2(unknownEvent3);
      ((List)this.getValue()).add(block2);
      unknownEvent3.computeEvent63(EventPhase.otherEVENT);
      EventBusImpl.INSTANCE.computeEvent2(unknownEvent3);
   }

   public void createEvent40(Block block2) {
      UnknownEvent3 unknownEvent3 = new UnknownEvent3(this);
      unknownEvent3.computeEvent63(EventPhase.EVENT);
      EventBusImpl.INSTANCE.computeEvent2(unknownEvent3);
      ((List)this.getValue()).remove(block2);
      unknownEvent3.computeEvent63(EventPhase.otherEVENT);
      EventBusImpl.INSTANCE.computeEvent2(unknownEvent3);
   }

   public void createEvent41() {
      UnknownEvent3 unknownEvent3 = new UnknownEvent3(this);
      unknownEvent3.computeEvent63(EventPhase.EVENT);
      EventBusImpl.INSTANCE.computeEvent2(unknownEvent3);
      ((List)this.getValue()).clear();
      unknownEvent3.computeEvent63(EventPhase.otherEVENT);
      EventBusImpl.INSTANCE.computeEvent2(unknownEvent3);
   }

   public boolean isEvent14(Object event1572) {
      return event1572 instanceof Block ? ((List)this.setting104).contains(event1572) : false;
   }

   @Override
   public JsonObject encodeConfigValue(int event1573, int event1574, char event1575) {
      JsonObject jsonObject = super.encodeConfigValue(25681, 44222, '\u218e');
      JsonArray jsonArray = new JsonArray();
      Iterator config95 = ((List)this.getValue()).iterator();

      while (config95.hasNext()) {
         Object config96 = config95.next();
         Identifier id = Registries.BLOCK.getId((Block)config96);
         jsonArray.add(id.toString());
      }

      jsonObject.add("value", jsonArray);
      return jsonObject;
   }

   public List createConfig5(JsonObject jsonObject) {
      if (!jsonObject.has("value")) {
         return null;
      }

      JsonElement jsonElement = jsonObject.get("value");
      ArrayList arrayList = new ArrayList();
      Iterator config97 = jsonElement.getAsJsonArray().iterator();

      while (config97.hasNext()) {
         String str = ((JsonElement)config97.next()).getAsString();
         DefaultedRegistry config98 = Registries.BLOCK;
         Identifier id = Identifier.of(str);
         Object config99 = config98.get(id);
         arrayList.add(config99);
      }

      return arrayList;
   }

   @Override
   public Object decodeConfigValue(JsonObject jsonObject) {
      return this.createConfig5(jsonObject);
   }
}
