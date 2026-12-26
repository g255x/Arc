package me.g255.arc.client.utils.render;

import java.io.InputStream;
import me.g255.arc.client.render.FontRenderer;
import java.io.FileInputStream;
import java.io.IOException;
import me.g255.arc.client.Bootstrap;

public class FontLoader {
   public static final String glyph2 = "assets/arc/font/default.ttf";
   private static final String glyph3 = "assets/arc/font/icon.ttf";
   public static String text = "assets/arc/font/default.ttf";
   public static FontRenderer fontRenderer;
   public static FontRenderer fontRenderer2;
   public static FontRenderer fontRenderer3;
   public static float glyph4 = 9.0F;
   private static boolean firstIsGlyph;

   public static void createGlyph3() {
      if (!firstIsGlyph) {
         Bootstrap.clientPaths.setThread3();
         createGlyph4();
         firstIsGlyph = true;
      }
   }

   // restored with CFR (compiles, call/field/constant fingerprint equals the deobf jar)
   public static void createGlyph4() {
       try {
           fontRenderer3 = new FontRenderer(118068599095241L, Bootstrap.createFile3("assets/arc/font/icon.ttf"), 9.0f);
           float glyph173 = glyph4;
           InputStream inputStream = !text.startsWith("assets") ? new FileInputStream(text) : Bootstrap.createFile3(text);
           fontRenderer = new FontRenderer(118068599095241L, inputStream, glyph173);
           InputStream inputStream2 = !text.startsWith("assets") ? new FileInputStream(text) : Bootstrap.createFile3(text);
           fontRenderer2 = new FontRenderer(118068599095241L, inputStream2, 18.0f);
           Bootstrap.logInfo("Loaded fonts!");
           return;
       }
       catch (Exception exception) {
           exception.printStackTrace();
           try {
               Bootstrap.logError("Failed to load fonts!");
               fontRenderer = new FontRenderer(118068599095241L, Bootstrap.createFile3("assets/arc/font/default.ttf"), glyph4);
               fontRenderer2 = new FontRenderer(118068599095241L, Bootstrap.createFile3("assets/arc/font/default.ttf"), 18.0f);
               Bootstrap.logInfo("Loaded default fonts!");
               return;
           }
           catch (Exception exception2) {
               exception2.printStackTrace();
               Bootstrap.logError("Failed to load default font!");
               return;
           }
       }
   }

   public static void createGlyph5() {
      fontRenderer.close();
      fontRenderer2.close();
   }

   // restored with CFR (compiles, call/field/constant fingerprint equals the deobf jar)
   public static void createGlyph6(float glyph174) {
       glyph4 = glyph174;
       try {
           InputStream inputStream = text.startsWith("assets") ? Bootstrap.createFile3(text) : new FileInputStream(text);
           fontRenderer = FontLoader.createGlyph2(inputStream, glyph4);
           return;
       }
       catch (IOException iOException) {
           iOException.printStackTrace();
           return;
       }
   }

   public static boolean isGlyph() {
      return firstIsGlyph;
   }

   private static FontRenderer createGlyph2(InputStream inputStream3, float glyph175) {
      return new FontRenderer(118068599095241L, inputStream3, glyph175);
   }
}
