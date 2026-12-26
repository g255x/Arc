package me.g255.arc.client.model.render;

/** HUD 动图可选素材（对应 assets/arc/gif/ 下的文件）。 */
public enum GifHudMode {
   FILE,
   otherFILE,
   KissCum,
   Shazi;

   private static final GifHudMode[] otherFile = createShader5();

   private static GifHudMode[] createShader5() {
      return new GifHudMode[]{FILE, otherFILE, KissCum, Shazi};
   }

   public String getFileName() {
      return switch (this) {
         case FILE -> "cat.gif";
         case otherFILE -> "kou.gif";
         case KissCum -> "kiss_cum.gif";
         case Shazi -> "shazi.gif";
      };
   }
}
