package me.g255.arc.client.satin;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.gl.GlUniform;
import net.minecraft.client.gl.PostEffectPass;
import net.minecraft.client.gl.ShaderProgram;
import org.joml.Matrix4f;
import org.joml.Vector2f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import me.g255.arc.client.satin.uniform.Uniform1f;
import me.g255.arc.client.satin.uniform.Uniform1i;
import me.g255.arc.client.satin.uniform.Uniform2f;
import me.g255.arc.client.satin.uniform.Uniform2i;
import me.g255.arc.client.satin.uniform.Uniform3f;
import me.g255.arc.client.satin.uniform.Uniform3i;
import me.g255.arc.client.satin.uniform.Uniform4f;
import me.g255.arc.client.satin.uniform.Uniform4i;
import me.g255.arc.client.satin.uniform.UniformMat4;

public final class ManagedUniform
   extends ManagedUniformBase
   implements Uniform1i,
   Uniform2i,
   Uniform3i,
   Uniform4i,
   Uniform1f,
   Uniform2f,
   Uniform3f,
   Uniform4f,
   UniformMat4 {
   private static final GlUniform[] NO_TARGETS = new GlUniform[0];
   private final int count;
   private GlUniform[] targets = NO_TARGETS;
   private int shader2;
   private int shader3;
   private int shader4;
   private int shader5;
   private float firstShader;
   private float tempShader;
   private float newShader;
   private float oldShader;
   private boolean firstUpload = true;

   public ManagedUniform(String str, int shader98) {
      super(str);
      this.count = shader98;
   }

   @Override
   public boolean findUniformTargets(List list) {
      ArrayList arrayList = new ArrayList();
      Iterator shader99 = list.iterator();

      while (shader99.hasNext()) {
         GlUniform glUniform = ((PostEffectPass)shader99.next()).getProgram().getUniformByName(this.name);
         if (glUniform != null) {
            if (glUniform.getCount() != this.count) {
               throw new IllegalStateException("Mismatched number of values, expected " + this.count + " but JSON definition declares " + glUniform.getCount());
            }

            arrayList.add(glUniform);
         }
      }

      if (!arrayList.isEmpty()) {
         this.targets = (GlUniform[])arrayList.toArray(new GlUniform[0]);
         this.syncCurrentValues();
         return true;
      } else {
         this.targets = NO_TARGETS;
         return false;
      }
   }

   @Override
   public boolean findUniformTarget(ShaderProgram shaderProgram) {
      GlUniform glUniform = shaderProgram.getUniform(this.name);
      if (glUniform != null) {
         this.targets = new GlUniform[]{glUniform};
         this.syncCurrentValues();
         return true;
      } else {
         this.targets = NO_TARGETS;
         return false;
      }
   }

   private void syncCurrentValues() {
      if (!this.firstUpload) {
         for (GlUniform glUniform : this.targets) {
            if (glUniform.getIntData() != null) {
               glUniform.setForDataType(this.shader2, this.shader3, this.shader4, this.shader5);
            } else {
               assert glUniform.getFloatData() != null;
               glUniform.setForDataType(this.firstShader, this.tempShader, this.newShader, this.oldShader);
            }
         }
      }
   }

   @Override
   public void set(int shader100) {
      GlUniform[] glUniforms = this.targets;
      if (glUniforms.length > 0 && (this.firstUpload || this.shader2 != shader100)) {
         int shader101 = glUniforms.length;

         for (int index252 = 0; index252 < shader101; index252++) {
            glUniforms[index252].set(shader100);
         }

         this.shader2 = shader100;
         this.firstUpload = false;
      }
   }

   @Override
   public void set(int shader102, int shader103) {
      GlUniform[] glUniforms = this.targets;
      if (glUniforms.length > 0 && (this.firstUpload || this.shader2 != shader102 || this.shader3 != shader103)) {
         int shader104 = glUniforms.length;

         for (int index253 = 0; index253 < shader104; index253++) {
            glUniforms[index253].set(shader102, shader103);
         }

         this.shader2 = shader102;
         this.shader3 = shader103;
         this.firstUpload = false;
      }
   }

   @Override
   public void set(int shader105, int shader106, int shader107) {
      GlUniform[] glUniforms = this.targets;
      if (glUniforms.length > 0 && (this.firstUpload || this.shader2 != shader105 || this.shader3 != shader106 || this.shader4 != shader107)) {
         int shader108 = glUniforms.length;

         for (int index254 = 0; index254 < shader108; index254++) {
            glUniforms[index254].set(shader105, shader106, shader107);
         }

         this.shader2 = shader105;
         this.shader3 = shader106;
         this.shader4 = shader107;
         this.firstUpload = false;
      }
   }

   @Override
   public void set(int shader109, int shader110, int shader111, int shader112) {
      GlUniform[] glUniforms = this.targets;
      if (glUniforms.length > 0 && (this.firstUpload || this.shader2 != shader109 || this.shader3 != shader110 || this.shader4 != shader111 || this.shader5 != shader112)) {
         int shader113 = glUniforms.length;

         for (int index255 = 0; index255 < shader113; index255++) {
            glUniforms[index255].set(shader109, shader110, shader111, shader112);
         }

         this.shader2 = shader109;
         this.shader3 = shader110;
         this.shader4 = shader111;
         this.shader5 = shader112;
         this.firstUpload = false;
      }
   }

   @Override
   public void set(float shader114) {
      GlUniform[] glUniforms = this.targets;
      if (glUniforms.length > 0 && (this.firstUpload || this.firstShader != shader114)) {
         int shader115 = glUniforms.length;

         for (int index256 = 0; index256 < shader115; index256++) {
            glUniforms[index256].set(shader114);
         }

         this.firstShader = shader114;
         this.firstUpload = false;
      }
   }

   @Override
   public void set(float shader116, float shader117) {
      GlUniform[] glUniforms = this.targets;
      if (glUniforms.length > 0 && (this.firstUpload || this.firstShader != shader116 || this.tempShader != shader117)) {
         int shader118 = glUniforms.length;

         for (int index257 = 0; index257 < shader118; index257++) {
            glUniforms[index257].set(shader116, shader117);
         }

         this.firstShader = shader116;
         this.tempShader = shader117;
         this.firstUpload = false;
      }
   }

   @Override
   public void set(Vector2f vector2f) {
      this.set(vector2f.x(), vector2f.y());
   }

   @Override
   public void set(float shader119, float shader120, float shader121) {
      GlUniform[] glUniforms = this.targets;
      if (glUniforms.length > 0 && (this.firstUpload || this.firstShader != shader119 || this.tempShader != shader120 || this.newShader != shader121)) {
         int shader122 = glUniforms.length;

         for (int index258 = 0; index258 < shader122; index258++) {
            glUniforms[index258].set(shader119, shader120, shader121);
         }

         this.firstShader = shader119;
         this.tempShader = shader120;
         this.newShader = shader121;
         this.firstUpload = false;
      }
   }

   @Override
   public void set(Vector3f vector3f) {
      this.set(vector3f.x(), vector3f.y(), vector3f.z());
   }

   @Override
   public void set(float shader123, float shader124, float shader125, float shader126) {
      GlUniform[] glUniforms = this.targets;
      if (glUniforms.length > 0 && (this.firstUpload || this.firstShader != shader123 || this.tempShader != shader124 || this.newShader != shader125 || this.oldShader != shader126)) {
         int shader127 = glUniforms.length;

         for (int index259 = 0; index259 < shader127; index259++) {
            glUniforms[index259].set(shader123, shader124, shader125, shader126);
         }

         this.firstShader = shader123;
         this.tempShader = shader124;
         this.newShader = shader125;
         this.oldShader = shader126;
         this.firstUpload = false;
      }
   }

   @Override
   public void set(Vector4f vector4f) {
      this.set(vector4f.x(), vector4f.y(), vector4f.z(), vector4f.w());
   }

   @Override
   public void set(Matrix4f matrix4f) {
      GlUniform[] glUniforms = this.targets;
      if (glUniforms.length > 0) {
         int matrix540 = glUniforms.length;

         for (int index260 = 0; index260 < matrix540; index260++) {
            glUniforms[index260].set(matrix4f);
         }
      }
   }

   @Override
   public void setFromArray(float[] matrix541) {
      if (this.count != matrix541.length) {
         throw new IllegalArgumentException("Mismatched values size, expected " + this.count + " but got " + matrix541.length);
      }

      GlUniform[] glUniforms = this.targets;
      if (glUniforms.length > 0) {
         int shader128 = glUniforms.length;

         for (int index261 = 0; index261 < shader128; index261++) {
            glUniforms[index261].set(matrix541);
         }
      }
   }
}
