package me.g255.arc.client.satin;

import net.minecraft.client.gl.ShaderProgram;
import me.g255.arc.client.satin.uniform.UniformFinder;

public interface ManagedCoreShader extends UniformFinder {
   ShaderProgram getProgram();

   void release();
}
