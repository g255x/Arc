package me.g255.arc.client.module.hud;

import net.minecraft.client.gui.DrawContext;
import me.g255.arc.client.model.render.GifHudMode;
import me.g255.arc.client.setting.EnumSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.render.GifHudRenderer;

/** HUD 元素：屏幕动图（移植自 Arc_1 AnimatedGif），位置交给 HUD 编辑器拖拽。 */
public class GifHud extends RenderModule {
   private final Setting mode = this.registerSetting(new EnumSetting("GIF-Image", "The GIF to display", GifHudMode.Cat, GifHudMode.values()));
   private final Setting width = this.registerSetting(new NumberSetting("Width", "GIF display width", 50, 100, 500));

   public GifHud() {
      super("Gif", "Screen animated GIF overlay");
   }

   @Override
   public void adb() {
   }

   @Override
   public void adc(DrawContext context) {
      GifHudMode gifHudMode = (GifHudMode)this.mode.atx();
      GifHudRenderer.draw(context, gifHudMode.getFileName(), (int)this.add(), (int)this.ade(), this.gifWidth());
   }

   @Override
   public float adl() {
      return this.gifWidth();
   }

   @Override
   public float adm() {
      return this.gifWidth() * GifHudRenderer.aspect(((GifHudMode)this.mode.atx()).getFileName());
   }

   private int gifWidth() {
      return ((Number)this.width.atx()).intValue();
   }
}
