package me.g255.arc.client.config;

import com.google.gson.JsonObject;
import net.minecraft.util.math.Vec3d;
import me.g255.arc.client.utils.Stopwatch;
import me.g255.arc.client.utils.StopwatchImpl;

public class Vec3dConfigContainer extends ConfigContainer {
   private final String text;
   private final int targetConfig;
   private final Stopwatch stopwatch;
   double prevConfig;
   double currentConfig;
   double lastConfig;
   public static boolean otherIsConfig;

   public Vec3dConfigContainer(String str, String config31, int config32, double config33, double config34, short config35, int config36, int config37, double config38) {
      super(str);
      this.targetConfig = config32;
      this.text = config31;
      this.prevConfig = config33;
      this.currentConfig = config34;
      this.lastConfig = config38;
      this.stopwatch = new StopwatchImpl();
   }

   private boolean isConfig14(long config39) {
      return this.stopwatch.hasElapsed(config39);
   }

   public String getText() {
      return this.text;
   }

   @Override
   public JsonObject encodeConfigValue(int config40, int config41, char config42) {
      JsonObject jsonObject = new JsonObject();
      jsonObject.addProperty("tag", this.getText2());
      jsonObject.addProperty("ip", this.getText());
      jsonObject.addProperty("dimension", this.createVector41());
      jsonObject.addProperty("x", this.createConfig26());
      jsonObject.addProperty("y", this.createConfig27());
      jsonObject.addProperty("z", this.createVector39());
      return jsonObject;
   }

   public double createConfig26() {
      return this.prevConfig;
   }

   public double createConfig27() {
      return this.currentConfig;
   }

   public double createVector39() {
      return this.lastConfig;
   }

   public Vec3d createVector40() {
      return new Vec3d(this.createConfig26(), this.createConfig27(), this.createVector39());
   }

   public int createVector41() {
      return this.targetConfig;
   }
}
