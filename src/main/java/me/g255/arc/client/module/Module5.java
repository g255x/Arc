package me.g255.arc.client.module;

import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.utils.movement.MovementRotation;

public class Module5 extends ClientModule {
   private final int module11;
   private static int[] module10;

   public Module5(String str, String module307, ModuleCategory moduleCategory) {
      super(str, module307, moduleCategory);
      this.module11 = 100;
   }

   public Module5(String str, String module308, ModuleCategory moduleCategory, int module309) {
      super(str, module308, moduleCategory);
      this.module11 = module309;
   }

   public void getMovement2(float movement64, float movement65) {
      Managers.movementTracker.computeMouse(createMovement22(this.createColor5(), movement64, movement65));
   }

   public void getMovement3(float movement66, float movement67) {
      Managers.movementTracker.setMouse(movement66, movement67);
   }

   public boolean isMovement() {
      return Managers.movementTracker.isPlayer(this.createColor5());
   }

   protected int createColor5() {
      return this.module11;
   }

   private static MovementRotation createMovement22(int movement68, float movement69, float movement70) {
      return new MovementRotation(movement68, movement69, movement70);
   }

   public static void createValue49(int[] value104) {
      module10 = value104;
   }

   public static int[] createSetting() {
      return module10;
   }
}
