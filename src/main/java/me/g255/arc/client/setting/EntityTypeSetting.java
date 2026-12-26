package me.g255.arc.client.setting;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import net.minecraft.entity.EntityType;
import net.minecraft.registry.DefaultedRegistry;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import me.g255.arc.client.event.EventPhase;
import me.g255.arc.client.event.UnknownEvent3;
import me.g255.arc.client.eventbus.EventBusImpl;

public class EntityTypeSetting extends Setting {
   public EntityTypeSetting(String str, String setting885, EntityType... value2) {
      super(str, setting885, new ArrayList<>(Arrays.asList(value2)));
   }

   public void createSetting124(EntityType entityType) {
      UnknownEvent3 unknownEvent3 = new UnknownEvent3(this);
      unknownEvent3.computeEvent63(EventPhase.EVENT);
      EventBusImpl.INSTANCE.computeEvent2(unknownEvent3);
      ((List)this.getValue()).add(entityType);
      unknownEvent3.computeEvent63(EventPhase.otherEVENT);
      EventBusImpl.INSTANCE.computeEvent2(unknownEvent3);
   }

   public void createEvent71(EntityType entityType) {
      UnknownEvent3 unknownEvent3 = new UnknownEvent3(this);
      unknownEvent3.computeEvent63(EventPhase.EVENT);
      EventBusImpl.INSTANCE.computeEvent2(unknownEvent3);
      ((List)this.getValue()).remove(entityType);
      unknownEvent3.computeEvent63(EventPhase.otherEVENT);
      EventBusImpl.INSTANCE.computeEvent2(unknownEvent3);
   }

   public void createEvent72() {
      UnknownEvent3 unknownEvent3 = new UnknownEvent3(this);
      unknownEvent3.computeEvent63(EventPhase.EVENT);
      EventBusImpl.INSTANCE.computeEvent2(unknownEvent3);
      ((List)this.getValue()).clear();
      unknownEvent3.computeEvent63(EventPhase.otherEVENT);
      EventBusImpl.INSTANCE.computeEvent2(unknownEvent3);
   }

   public boolean isEvent31(Object event1576) {
      return event1576 instanceof EntityType && ((List)this.getValue()).contains(event1576);
   }

   @Override
   public JsonObject encodeConfigValue(int event1577, int event1578, char event1579) {
      JsonObject jsonObject = super.encodeConfigValue(25681, 44222, '\u218e');
      JsonArray jsonArray = new JsonArray();
      Iterator config108 = ((List)this.getValue()).iterator();

      while (config108.hasNext()) {
         Object config109 = config108.next();
         Identifier id = Registries.ENTITY_TYPE.getId((EntityType<?>)config109);
         jsonArray.add(id.toString());
      }

      jsonObject.add("value", jsonArray);
      return jsonObject;
   }

   public List createConfig22(JsonObject jsonObject) {
      if (!jsonObject.has("value")) {
         return null;
      }

      JsonElement jsonElement = jsonObject.get("value");
      ArrayList arrayList = new ArrayList();
      Iterator config110 = jsonElement.getAsJsonArray().iterator();

      while (config110.hasNext()) {
         String str = ((JsonElement)config110.next()).getAsString();
         DefaultedRegistry config111 = Registries.ENTITY_TYPE;
         Identifier id = Identifier.of(str);
         Object config112 = config111.get(id);
         arrayList.add(config112);
      }

      return arrayList;
   }

   @Override
   public Object decodeConfigValue(JsonObject jsonObject) {
      return this.createConfig22(jsonObject);
   }
}
