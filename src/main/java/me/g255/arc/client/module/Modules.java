package me.g255.arc.client.module;

import me.g255.arc.client.manager.TextManager;
import java.util.Iterator;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.client.gui.DrawContext;
import me.g255.arc.client.event.EventPhase;
import me.g255.arc.client.event.TickPreEvent;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.manager.RenderUtils;
import me.g255.arc.client.model.LeftRightMode;
import me.g255.arc.client.model.ModulesOption;
import me.g255.arc.client.model.ModulesTopBottomMode;
import me.g255.arc.client.model.render.Easing;
import me.g255.arc.client.model.render.LeftMiddleMode;
import me.g255.arc.client.module.client.HUD;
import me.g255.arc.client.module.hud.RenderModule;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.EnumSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.ModulesUtils;
import me.g255.arc.client.utils.render.ColorUtils;
import me.g255.arc.client.utils.render.SmoothedValue;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class Modules extends RenderModule {
   Setting optionMode = this.registerSetting(new EnumSetting("Ordering", "The ordering of the arraylist", ModulesOption.LENGTH, ModulesOption.values()));
   Setting booleanSetting1_1 = this.registerSetting(new BooleanSetting("BoundOnly", "Hide unbind modules", false));
   Setting easingMode = this.registerSetting(new EnumSetting("Easing", "", Easing.QUART_OUT, Easing.values()));
   Setting leftRightMode = this.registerSetting(new EnumSetting("X-Location", "", LeftRightMode.otherLEFTRIGHTMODE, LeftRightMode.values()));
   Setting topBottomMode = this.registerSetting(new EnumSetting("Y-Location", "", ModulesTopBottomMode.otherMODULESTOPBOTTOMMODE, ModulesTopBottomMode.values()));
   private List list;
   private float setting11;
   private float setting12;
   private boolean isModule18;
   private boolean prevIsSetting;

   public Modules() {
      super("Modules", "");
      this.computeSetting();
      this.numberSetting1.setValue(2.0F);
      this.numberSetting2.setValue(1.0F);
      this.leftMiddleMode.setValue(LeftMiddleMode.RIGHT);
   }

   @EventListener
   public void onTickPre(TickPreEvent tickPreEvent) {
      if (tickPreEvent.getEventPhase() == EventPhase.EVENT) {
         Stream module312 = Managers.moduleManager.createModule11().stream();
         final Class<ClientModule> classValue = ClientModule.class;
         Predicate predicate = new Predicate() {
            @Override
            public boolean test(Object tickPreEvent) {
               return classValue.isInstance(tickPreEvent);
            }
         };
         module312 = module312.filter(predicate);
         final Class<ClientModule> classValue2 = ClientModule.class;
         Function function2 = new Function() {
            @Override
            public Object apply(Object tickPreEvent) {
               return classValue2.cast(tickPreEvent);
            }
         };
         module312 = module312.map(function2);
         Predicate predicate2 = new Predicate() {
            @Override
            public boolean test(Object tickPreEvent) {
               return Modules.isModule6((ClientModule)tickPreEvent);
            }
         };
         List module313 = module312.filter(predicate2).toList();
         Iterator module314 = module313.iterator();

         while (module314.hasNext()) {
            ClientModule clientModule = (ClientModule)module314.next();
            if (clientModule.isEnabled() && (!(Boolean)this.booleanSetting1_1.getValue() || clientModule.computeSetting2().createValue35() != -1)) {
               clientModule.module9 = this.getModule2(clientModule);
            }
         }
         this.list = switch ((ModulesOption)this.optionMode.getValue()) {
            case LENGTH -> ModulesUtils.createConfig(module313.stream(), new Function() {
               @Override
               public Object apply(Object tickPreEvent) {
                  return Modules.getModule4((ClientModule)tickPreEvent);
               }
            }).toList();
            case ALPHABETICAL -> ModulesUtils.createConfig(module313.stream(), new Function() {
               @Override
               public Object apply(Object tickPreEvent) {
                  return Modules.getModule5((ClientModule)tickPreEvent);
               }
            }).toList();
         };
         LeftRightMode leftRightMode2 = (LeftRightMode)this.leftRightMode.getValue();
         this.isModule18 = leftRightMode2 == LeftRightMode.Right
            || leftRightMode2 == LeftRightMode.otherLEFTRIGHTMODE
               && (
                  this.getValue51() == LeftMiddleMode.RIGHT
                     || this.getValue51() == LeftMiddleMode.RIGHT_OFFSET
                     || this.getSetting27().isEmpty() && this.add() > client.getWindow().getScaledWidth() / 2.0
               );
         ModulesTopBottomMode modulesTopBottomMode = (ModulesTopBottomMode)this.topBottomMode.getValue();
         this.prevIsSetting = modulesTopBottomMode == ModulesTopBottomMode.Bottom
            || modulesTopBottomMode == ModulesTopBottomMode.otherMODULESTOPBOTTOMMODE && this.getSetting27().isEmpty() && this.computeSetting21() > client.getWindow().getScaledHeight() / 2.0;
      }
   }

   @Override
   public void render(DrawContext context) {
      if (this.list != null) {
         Easing easing = (Easing)this.easingMode.getValue();
         double module315 = this.add();
         double module316 = this.computeSetting21();
         if (this.prevIsSetting) {
            module316 += this.setting12 - RenderUtils.getTextHeight();
         }

         Iterator module317 = this.list.iterator();

         while (module317.hasNext()) {
            ClientModule clientModule = (ClientModule)module317.next();
            double module318;
            String str;
            float module319;
            SmoothedValue module320;
            float module321;
            byte module322;
            if (clientModule.isEnabled() && (!(Boolean)this.booleanSetting1_1.getValue() || clientModule.computeSetting2().createValue35() != -1)) {
               module318 = clientModule.unidentifiedHelper92.createAmount(1.0, 300L, easing);
               if (module318 <= 0.0) {
                  continue;
               }

               str = clientModule.module9;
               module319 = RenderUtils.getTextWidth(str);
               module320 = clientModule.unidentifiedHelper9;
               module321 = module319;
               module322 = 1;
            } else {
               module318 = clientModule.unidentifiedHelper92.createAmount(0.0, 300L, easing);
               if (module318 <= 0.0) {
                  continue;
               }

               str = clientModule.module9;
               module319 = RenderUtils.getTextWidth(str);
               module320 = clientModule.unidentifiedHelper9;
               module321 = module319;
               module322 = 0;
            }

            double module323 = module320.createAmount(module321 * module322, 300L, easing);
            int module324 = ColorUtils.createColor42(HUD.createSetting137().computeEvent100(module316), (float)Math.clamp(module318, 0.0, 1.0));
            float module325;
            if (this.isModule18) {
               module325 = (float)(module315 + this.setting11 - module323);
            } else {
               module325 = (float)(module315 - module319 + module323);
            }

            this.getColor16(context, str, module325, (float)module316 + 1.0F, module324);
            module316 += module318 * RenderUtils.getTextHeight() * (this.prevIsSetting ? -1 : 1);
         }
      }
   }

   @Override
   public void onPreRender() {
      if (this.list != null) {
         Easing easing = (Easing)this.easingMode.getValue();
         float module326 = 0.0F;
         float module327 = 0.0F;
         Iterator module328 = this.list.iterator();

         while (module328.hasNext()) {
            ClientModule clientModule = (ClientModule)module328.next();
            SmoothedValue module329;
            double module330;
            if (!clientModule.isEnabled() || (Boolean)this.booleanSetting1_1.getValue() && clientModule.computeSetting2().createValue35() == -1) {
               module329 = clientModule.unidentifiedHelper92;
               module330 = 0.0;
            } else {
               module329 = clientModule.unidentifiedHelper92;
               module330 = 1.0;
            }

            double module331 = module329.createAmount(module330, 300L, easing);
            if (!(module331 <= 0.0)) {
               module327 += (float)module331 * RenderUtils.getTextHeight();
               float module332 = RenderUtils.getTextWidth(clientModule.module9);
               module326 = Math.max(module326, module332);
            }
         }

         this.setting11 = module326;
         this.setting12 = module327;
      }
   }

   @Override
   public void enable() {
      this.list = null;
   }

   private String getModule2(ModuleBase moduleBase) {
      String str = this.getModule3(TextManager.computeText2(moduleBase.getModuleInfo()));
      if (str.isEmpty()) {
         return moduleBase.getLocalizedModuleName();
      } else {
         return this.isModule18 ? moduleBase.getLocalizedModuleName() + " " + str : str + " §r" + moduleBase.getLocalizedModuleName();
      }
   }

   private String getModule3(String str) {
      return !str.isEmpty() ? "§7[§f" + str + "§7]" : "";
   }

   @Override
   public float getCornerOffsetX() {
      return this.setting11 + super.getCornerOffsetX();
   }

   @Override
   public float getCornerOffsetY() {
      return this.setting12 + super.getCornerOffsetY();
   }

   static Integer getModule4(ClientModule clientModule) {
      return -RenderUtils.getTextWidth(clientModule.module9);
   }

   static String getModule5(ClientModule clientModule) {
      return clientModule.module9;
   }

   static boolean isModule6(ClientModule clientModule) {
      return !clientModule.isHidden();
   }
}
