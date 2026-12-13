package me.g255.arc.client.utils.render;

import net.minecraft.client.gui.DrawContext;
import me.g255.arc.client.gui.CategoryPanel;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.manager.RenderUtils;
import me.g255.arc.client.manager.SoundManager;
import me.g255.arc.client.module.client.UI;
import me.g255.arc.client.render.DrawBase;
import me.g255.arc.client.setting.Setting;

public class RenderHelper extends DrawBase {
   public RenderHelper(CategoryPanel categoryPanel, DrawMatrixHelper drawMatrixHelper, Setting setting2, float f, float f2) {
      super(categoryPanel, drawMatrixHelper, setting2, f, f2);
   }

   @Override
   public void Cs(DrawContext context, float f, float f2, int n, int n2) {
      this.vy(RenderUtils.acG() + UI.atK().atT());
      this.j = f;
      this.k = f2;
      boolean flag = this.vC(n, n2);
      this.vg(context, this.jj((Boolean)this.setting.atx(), flag).getRGB());
      int n3 = UI.auf() ? -16777216 : -1;
      this.ve(context, vf(this.setting.atu()), f + 2.0F, f2 + UI.atK().atU(), n3);
   }

   @Override
   public void UU(int n, int n2, int n3) {
      if (this.vC(n, n2) && n3 == 0) {
         boolean flag = (Boolean)this.setting.atx();
         this.setting.aty(!flag);
         if (UI.atK().auc()) {
            Managers.soundManager.jg(SoundManager.a);
         }
      }
   }

   @Override
   public void UV() {
   }

   @Override
   public void UW(int n) {
   }

   @Override
   public void UX(char c) {
   }
}
