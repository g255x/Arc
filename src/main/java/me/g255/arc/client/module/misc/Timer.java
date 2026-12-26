package me.g255.arc.client.module.misc;

import java.text.DecimalFormat;
import me.g255.arc.client.event.EventPhase;
import me.g255.arc.client.event.TickPreEvent;
import me.g255.arc.client.event.render.BeginRenderTickEvent;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.module.movement.Speed;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class Timer extends ClientModule {
   private static Timer INSTANCE;
   Setting ticks = this.registerSetting(new NumberSetting("Ticks", "The game tick speed", 0.1F, 2.0F, 50.0F));
   Setting tPSSync = this.registerSetting(new BooleanSetting("TPSSync", "Syncs game tick speed to server tick speed", false));
   private float module65 = -1.0F;
   private float module66 = 1.0F;
   public static boolean isModule45;

   public Timer() {
      super("Timer", "Changes the client tick speed", ModuleCategory.MOVEMENT25);
   }

   public static Timer createSetting108() {
      if (INSTANCE == null) {
         INSTANCE = new Timer();
      }

      return INSTANCE;
   }

   @Override
   public String getModuleInfo() {
      DecimalFormat speed2 = getDecimalFormat();
      double speed3 = this.module66;
      return speed2.format(speed3);
   }

   @Override
   public void getSetting2() {
      Speed.getSpeed3().getBox2();
      if (!Speed.getSpeed3().isFlag55()) {
         super.getSetting2();
      }
   }

   @Override
   public void enable() {
      Managers.entityManager.computeEvent95(1.0F);
   }

   @EventListener
   public void onTickPre(TickPreEvent tickPreEvent) {
      if (tickPreEvent.getEventPhase() == EventPhase.EVENT) {
         if (Speed.getSpeed3().isFlag55()) {
            return;
         }

         if ((Boolean)this.tPSSync.getValue()) {
            this.module66 = Math.max(Managers.entityManager.computeIndex10() / 20.0F, 0.1F);
            return;
         }

         this.module66 = (Float)this.ticks.getValue();
      }
   }

   @EventListener
   public void onBeginRenderTick(BeginRenderTickEvent beginRenderTickEvent) {
      if (this.module66 != 1.0F) {
         beginRenderTickEvent.cancel();
         beginRenderTickEvent.getEvent65(this.module66);
      }
   }

   public float getEvent53() {
      return this.module66;
   }

   public void getEvent54(float event1044) {
      this.module65 = this.module66;
      this.module66 = event1044;
   }

   public void createValue57() {
      if (this.module65 > 0.0F) {
         this.module66 = this.module65;
         this.module65 = -1.0F;
      }
   }

   private static DecimalFormat getDecimalFormat() {
      return new DecimalFormat("0.0#");
   }
}
