package me.g255.arc.client.model.render;

/** HUD 动图可选素材（对应 assets/arc/gif/ 下的文件）。 */
public enum GifHudMode {
   Cat,
   Kou,
   KissCum,
   Shazi;

   private static final GifHudMode[] d = ho();

   private static GifHudMode[] ho() {
      return new GifHudMode[]{Cat, Kou, KissCum, Shazi};
   }

   public String getFileName() {
      return switch (this) {
         case Cat -> "cat.gif";
         case Kou -> "kou.gif";
         case KissCum -> "kiss_cum.gif";
         case Shazi -> "shazi.gif";
      };
   }
}
