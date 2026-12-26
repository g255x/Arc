package me.g255.arc.client.module.render;

import java.awt.Color;
import java.util.Iterator;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.model.render.ESPOption;
import me.g255.arc.client.model.render.ShapeMode;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ColorHelper;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.ColorSetting;
import me.g255.arc.client.setting.EnumSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.render.Render3DContext;
import me.g255.arc.client.utils.world.BoxEntityUtils;
import me.g255.arc.client.utils.world.EntityBoxUtils;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class ESP extends ClientModule {
   private static ESP INSTANCE;
   Setting range = this.registerSetting(new NumberSetting("Range", "The ESP render range", 10.0F, 50.0F, 200.0F));
   Setting mode = this.registerSetting(new EnumSetting("Mode", "ESP rendering mode", ESPOption.ESPOPTION, ESPOption.values()));
   Setting shape = this.registerSetting(new EnumSetting("Shape", "Box rendering mode", ShapeMode.Lines, ShapeMode.values()));
   Setting width = this.registerSetting(new NumberSetting("Width", "ESP rendering line width", 0.1F, 2.0F, 5.0F, this::isWidthVisible));
   Setting players = this.registerSetting(new BooleanSetting("Players", "Render players through walls", true));
   Setting module112 = this.registerSetting(new BooleanSetting("Self", "Render self through walls", true));
   Setting playersBox = this.registerSetting(new ColorSetting("PlayersBox", "The render color for players", new Color(200, 60, 60), true, this::isPlayersBoxVisible));
   Setting playersFill = this.registerSetting(new ColorSetting("PlayersFill", "The render color for players", new Color(200, 60, 60), true, this::isPlayersFillVisible));
   Setting monsters = this.registerSetting(new BooleanSetting("Monsters", "Render monsters through walls", true));
   Setting monstersBox = this.registerSetting(new ColorSetting("MonstersBox", "The render color for monsters", new Color(200, 60, 60), true, this::isMonstersBoxVisible));
   Setting monstersFill = this.registerSetting(new ColorSetting("MonstersFill", "The render color for monsters", new Color(200, 60, 60), true, this::isMonstersFillVisible));
   Setting animals = this.registerSetting(new BooleanSetting("Animals", "Render animals through walls", true));
   Setting animalsBox = this.registerSetting(new ColorSetting("AnimalsBox", "The render color for animals", new Color(0, 200, 0), true, this::isAnimalsBoxVisible));
   Setting animalsFill = this.registerSetting(new ColorSetting("AnimalsFill", "The render color for animals", new Color(0, 200, 0), true, this::isAnimalsFillVisible));
   Setting vehicles = this.registerSetting(new BooleanSetting("Vehicles", "Render vehicles through walls", false));
   Setting vehiclesBox = this.registerSetting(new ColorSetting("VehiclesBox", "The render color for vehicles", new Color(200, 100, 0), true, this::isVehiclesBoxVisible));
   Setting vehiclesFill = this.registerSetting(new ColorSetting("VehiclesFill", "The render color for vehicles", new Color(200, 100, 0), true, this::isVehiclesFillVisible));
   Setting items = this.registerSetting(new BooleanSetting("Items", "Render dropped items through walls", false));
   Setting itemsBox = this.registerSetting(new ColorSetting("ItemsBox", "The render color for items", new Color(200, 100, 0), true, this::isItemsBoxVisible));
   Setting itemsFill = this.registerSetting(new ColorSetting("ItemsFill", "The render color for items", new Color(200, 100, 0), true, this::isItemsFillVisible));
   Setting endCrystals = this.registerSetting(new BooleanSetting("EndCrystals", "Render end crystals through walls", false));
   Setting endCrystalsBox = this.registerSetting(new ColorSetting("EndCrystalsBox", "The render color for end crystals", new Color(200, 100, 200), true, this::isEndCrystalsBoxVisible));
   Setting endCrystalsFill = this.registerSetting(new ColorSetting("EndCrystalsFill", "The render color for end crystals", new Color(200, 100, 200), true, this::isEndCrystalsFillVisible));

   public ESP() {
      super("ESP", "See entities and objects through walls", ModuleCategory.RENDER);
      INSTANCE = this;
   }

   public static ESP createCrystal6() {
      return INSTANCE;
   }

   @EventListener
   public void computeSetting11(Render3DContext render3DContext) {
      if (this.mode.getValue() == ESPOption.ESPOPTION) {
         Iterator setting735 = client.world.getEntities().iterator();

         while (setting735.hasNext()) {
            Entity setting736 = (Entity)setting735.next();
            if (setting736 != client.player && !(client.player.squaredDistanceTo(setting736) > ((NumberSetting)this.range).computeConfig9()) && this.isCrystal8(setting736)) {
               Color color = this.computeCrystal(setting736);
               Color friend85 = this.computeCrystal2(setting736);
               Box box = EntityBoxUtils.createBox2(setting736);
               render3DContext.boxRenderer.computeColor18(box, friend85, color, (ShapeMode)this.shape.getValue());
            }
         }
      }
   }

   public Color computeCrystal(Entity crystal425) {
      if (crystal425 instanceof PlayerEntity) {
         return Managers.friendManager.isColor23(((PlayerEntity)crystal425).getName()) ? ColorHelper.createFriend4().computeSetting34() : (Color)this.playersBox.getValue();
      } else if (BoxEntityUtils.isDamage8(crystal425)) {
         return (Color)this.monstersBox.getValue();
      } else if (BoxEntityUtils.isTarget7(crystal425) || BoxEntityUtils.isEntity18(crystal425)) {
         return (Color)this.animalsBox.getValue();
      } else if (BoxEntityUtils.isEntity19(crystal425)) {
         return (Color)this.vehiclesBox.getValue();
      } else if (crystal425 instanceof EndCrystalEntity) {
         return (Color)this.endCrystalsBox.getValue();
      } else {
         return crystal425 instanceof ItemEntity ? (Color)this.itemsBox.getValue() : null;
      }
   }

   public Color computeCrystal2(Entity crystal426) {
      if (crystal426 instanceof PlayerEntity) {
         return Managers.friendManager.isColor23(((PlayerEntity)crystal426).getName()) ? ColorHelper.createFriend4().computeSetting34() : (Color)this.playersFill.getValue();
      } else if (BoxEntityUtils.isDamage8(crystal426)) {
         return (Color)this.monstersFill.getValue();
      } else if (BoxEntityUtils.isTarget7(crystal426) || BoxEntityUtils.isEntity18(crystal426)) {
         return (Color)this.animalsFill.getValue();
      } else if (BoxEntityUtils.isEntity19(crystal426)) {
         return (Color)this.vehiclesFill.getValue();
      } else if (crystal426 instanceof EndCrystalEntity) {
         return (Color)this.endCrystalsFill.getValue();
      } else {
         return crystal426 instanceof ItemEntity ? (Color)this.itemsFill.getValue() : null;
      }
   }

   public boolean isCrystal8(Entity crystal427) {
      return crystal427 instanceof PlayerEntity && (Boolean)this.players.getValue()
         ? (Boolean)this.module112.getValue() || crystal427 != client.player
         : BoxEntityUtils.isDamage8(crystal427) && (Boolean)this.monsters.getValue()
            || (BoxEntityUtils.isTarget7(crystal427) || BoxEntityUtils.isEntity18(crystal427)) && (Boolean)this.animals.getValue()
            || BoxEntityUtils.isEntity19(crystal427) && (Boolean)this.vehicles.getValue()
            || crystal427 instanceof EndCrystalEntity && (Boolean)this.endCrystals.getValue()
            || crystal427 instanceof ItemEntity && (Boolean)this.items.getValue();
   }

   private Boolean isEndCrystalsFillVisible() {
      return (Boolean)this.endCrystals.getValue();
   }

   private Boolean isEndCrystalsBoxVisible() {
      return (Boolean)this.endCrystals.getValue();
   }

   private Boolean isItemsFillVisible() {
      return (Boolean)this.items.getValue();
   }

   private Boolean isItemsBoxVisible() {
      return (Boolean)this.items.getValue();
   }

   private Boolean isVehiclesFillVisible() {
      return (Boolean)this.vehicles.getValue();
   }

   private Boolean isVehiclesBoxVisible() {
      return (Boolean)this.vehicles.getValue();
   }

   private Boolean isAnimalsFillVisible() {
      return (Boolean)this.animals.getValue();
   }

   private Boolean isAnimalsBoxVisible() {
      return (Boolean)this.animals.getValue();
   }

   private Boolean isMonstersFillVisible() {
      return (Boolean)this.monsters.getValue();
   }

   private Boolean isMonstersBoxVisible() {
      return (Boolean)this.monsters.getValue();
   }

   private Boolean isPlayersFillVisible() {
      return (Boolean)this.players.getValue() || (Boolean)this.module112.getValue();
   }

   private Boolean isPlayersBoxVisible() {
      return (Boolean)this.players.getValue() || (Boolean)this.module112.getValue();
   }

   private Boolean isWidthVisible() {
      return this.mode.getValue() == ESPOption.ESPOPTION;
   }
}
