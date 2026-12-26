package me.g255.arc.client.satin;

import java.util.List;
import net.minecraft.client.gl.ShaderProgram;

public abstract class ManagedUniformBase {
   protected final String name;

   public ManagedUniformBase(String str) {
      this.name = str;
   }

   public abstract boolean findUniformTargets(List shader129);

   public abstract boolean findUniformTarget(ShaderProgram shader130);

   public String getName() {
      return this.name;
   }
}
