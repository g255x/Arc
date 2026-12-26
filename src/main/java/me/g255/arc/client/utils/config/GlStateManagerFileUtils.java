package me.g255.arc.client.utils.config;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.ByteBuffer;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.Base64;
import java.util.Iterator;
import java.util.List;
import java.util.Base64.Encoder;
import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import org.lwjgl.PointerBuffer;
import org.lwjgl.opengl.GL20C;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

public class GlStateManagerFileUtils {
   public static boolean prevIsShader;

   public static void main(String[] shader209) throws Exception, IOException {
      Path path = Paths.get("shaders");
      Path shader210 = Paths.get("src", "main", "resources", "assets", "arc", "shaders", "program");

      try (DirectoryStream directoryStream = Files.newDirectoryStream(path, "*.fsh")) {
         Iterator shader211 = directoryStream.iterator();

         while (shader211.hasNext()) {
            Path shader212 = (Path)shader211.next();
            String str = shader212.getFileName().toString();
            Path shader213 = shader210.resolve(str);
            String shader214 = Files.readString(shader212);
            String shader215 = createShader23(shader214);
            Files.writeString(shader213, "#version 150//ArcShader" + shader215);
            System.out.println("Processed: " + str);
         }
      }
   }

   public static String createShader23(String str) {
      try {
         Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
         Charset charset2 = StandardCharsets.UTF_8;
         byte[] shader216 = "liyiwocaonimanimadabirenrenchazuochachayouchachachadenimabikaihuanimadabi".getBytes(charset2);
         shader216 = Arrays.copyOf(MessageDigest.getInstance("SHA-256").digest(shader216), 16);
         SecretKeySpec secretKeySpec = new SecretKeySpec(shader216, "AES");
         byte[] byteValue = new byte[16];
         IvParameterSpec ivParameterSpec = new IvParameterSpec(byteValue);
         cipher.init(1, secretKeySpec, ivParameterSpec);
         Encoder value155 = Base64.getEncoder();
         Charset charset3 = StandardCharsets.UTF_8;
         byte[] otherByteValue = cipher.doFinal(str.getBytes(charset3));
         return value155.encodeToString(otherByteValue);
      } catch (Exception exception) {
         return null;
      }
   }

   public static void onShader(int shader217, List list, CallbackInfo callbackInfo) {
      StringBuilder stringBuilder = new StringBuilder();
      Iterator shader218 = list.iterator();

      while (shader218.hasNext()) {
         stringBuilder.append((String)shader218.next());
      }

      String str = stringBuilder.toString();
      int shader219 = str.indexOf("//ArcShader");
      if (shader219 != -1) {
         callbackInfo.cancel();

         try {
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            Charset charset2 = StandardCharsets.UTF_8;
            byte[] shader220 = "liyiwocaonimanimadabirenrenchazuochachayouchachachadenimabikaihuanimadabi".getBytes(charset2);
            shader220 = Arrays.copyOf(MessageDigest.getInstance("SHA-256").digest(shader220), 16);
            SecretKeySpec secretKeySpec = new SecretKeySpec(shader220, "AES");
            byte[] shader221 = new byte[16];
            IvParameterSpec ivParameterSpec = new IvParameterSpec(shader221);
            cipher.init(2, secretKeySpec, ivParameterSpec);
            byte[] shader222 = cipher.doFinal(Base64.getDecoder().decode(str.substring(shader219 + "//ArcShader".length())));
            ByteBuffer byteBuffer = MemoryUtil.memAlloc(shader222.length + 1);

            try {
               byteBuffer.put(shader222);
               byteBuffer.put((byte)0);
               byteBuffer.flip();
               MemoryStack memoryStack = MemoryStack.stackPush();

               try {
                  PointerBuffer pointerBuffer = memoryStack.mallocPointer(1);
                  pointerBuffer.put(byteBuffer);
                  GL20C.nglShaderSource(shader217, 1, pointerBuffer.address0(), 0L);
               } finally {
                  if (memoryStack != null) {
                     memoryStack.close();
                  }
               }
            } finally {
               MemoryUtil.memFree(byteBuffer);
            }
         } catch (Exception exception) {
         }
      }
   }
}
