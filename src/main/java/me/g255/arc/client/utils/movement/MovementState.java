package me.g255.arc.client.utils.movement;

public class MovementState {
   private double movement22;
   private double movement23;
   private double movement24;
   private float movement25;
   private float movement26;
   private boolean prevIsMovement;
   private boolean currentIsMovement;
   private boolean lastIsMovement;
   private boolean isFlag70;
   public static boolean isFlag69;

   public MovementState(double amount131, double amount132, double amount133, float amount134, float amount135, boolean isFlag147) {
      this.movement22 = amount131;
      this.movement23 = amount132;
      this.movement24 = amount133;
      this.movement25 = amount134;
      this.movement26 = amount135;
      this.prevIsMovement = isFlag147;
   }

   public double getAmount26() {
      return this.movement22;
   }

   public void getValue57(double amount136) {
      this.movement22 = amount136;
   }

   public double getAmount27() {
      return this.movement23;
   }

   public void getValue58(double amount137) {
      this.movement23 = amount137;
   }

   public double getAmount28() {
      return this.movement24;
   }

   public void getValue59(double amount138) {
      this.movement24 = amount138;
   }

   public float getAmount29() {
      return this.movement25;
   }

   public void getValue60(float amount139) {
      this.movement25 = amount139;
   }

   public float getAmount30() {
      return this.movement26;
   }

   public void getValue61(float amount140) {
      this.movement26 = amount140;
   }

   public boolean isFlag35() {
      return this.prevIsMovement;
   }

   public void getValue62(boolean isFlag148) {
      this.prevIsMovement = isFlag148;
   }

   public boolean isFlag36() {
      return this.currentIsMovement;
   }

   public void getValue65() {
      this.currentIsMovement = true;
   }

   public boolean isFlag37() {
      return this.lastIsMovement;
   }

   public void getValue66() {
      this.lastIsMovement = true;
   }

   public void getValue67() {
      this.isFlag70 = true;
   }

   public boolean isFlag38() {
      return this.isFlag70;
   }
}
