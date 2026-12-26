package me.g255.arc.client.module.render;

import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Hand;
import net.minecraft.util.math.RotationAxis;
import org.joml.Quaternionf;
import me.g255.arc.client.event.render.RenderFirstPersonItemEvent;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class ViewModel extends ClientModule {
   Setting setting = this.registerSetting(new NumberSetting("X", "Translation in x-direction", -3.0F, 0.0F, 3.0F));
   Setting module136 = this.registerSetting(new NumberSetting("Y", "Translation in y-direction", -3.0F, 0.0F, 3.0F));
   Setting module137 = this.registerSetting(new NumberSetting("Z", "Translation in z-direction", -3.0F, 0.0F, 3.0F));
   Setting scaleX = this.registerSetting(new NumberSetting("ScaleX", "Scaling in x-direction", 0.1F, 1.0F, 2.0F));
   Setting scaleY = this.registerSetting(new NumberSetting("ScaleY", "Scaling in y-direction", 0.1F, 1.0F, 2.0F));
   Setting scaleZ = this.registerSetting(new NumberSetting("ScaleZ", "Scaling in z-direction", 0.1F, 1.0F, 2.0F));
   Setting rotateX = this.registerSetting(new NumberSetting("RotateX", "Rotation in x-direction", -180.0F, 0.0F, 180.0F));
   Setting rotateY = this.registerSetting(new NumberSetting("RotateY", "Rotation in y-direction", -180.0F, 0.0F, 180.0F));
   Setting rotateZ = this.registerSetting(new NumberSetting("RotateZ", "Rotation in z-direction", -180.0F, 0.0F, 180.0F));
   public static boolean isModule80;

   public ViewModel() {
      super("ViewModel", "Changes the first-person viewmodel", ModuleCategory.RENDER);
   }

   @EventListener
   public void onRenderFirstPersonItem(RenderFirstPersonItemEvent renderFirstPersonItemEvent) {
      MatrixStack setting800 = renderFirstPersonItemEvent.matrices;
      float setting801 = (Float)this.scaleX.getValue();
      float setting802 = (Float)this.scaleY.getValue();
      float setting803 = (Float)this.scaleZ.getValue();
      float setting804 = setting802;
      float setting805 = setting801;
      setting800.scale(setting805, setting804, setting803);
      setting800 = renderFirstPersonItemEvent.matrices;
      RotationAxis rotationAxis = RotationAxis.POSITIVE_X;
      float setting806 = (Float)this.rotateX.getValue();
      Quaternionf quaternionf = rotationAxis.rotationDegrees(setting806);
      setting800.multiply(quaternionf);
      if (renderFirstPersonItemEvent.hand == Hand.MAIN_HAND) {
         setting800 = renderFirstPersonItemEvent.matrices;
         setting801 = (Float)this.setting.getValue();
         setting802 = (Float)this.module136.getValue();
         float setting807 = (Float)this.module137.getValue();
         float setting808 = setting802;
         float setting809 = setting801;
         setting800.translate(setting809, setting808, setting807);
         setting800 = renderFirstPersonItemEvent.matrices;
         RotationAxis rotationAxis2 = RotationAxis.POSITIVE_Y;
         float setting810 = (Float)this.rotateY.getValue();
         Quaternionf quaternionf2 = rotationAxis2.rotationDegrees(setting810);
         setting800.multiply(quaternionf2);
         setting800 = renderFirstPersonItemEvent.matrices;
         RotationAxis rotationAxis3 = RotationAxis.POSITIVE_Z;
         float setting811 = (Float)this.rotateZ.getValue();
         Quaternionf quaternionf3 = rotationAxis3.rotationDegrees(setting811);
         setting800.multiply(quaternionf3);
      } else {
         setting800 = renderFirstPersonItemEvent.matrices;
         setting801 = -(Float)this.setting.getValue();
         setting802 = (Float)this.module136.getValue();
         float setting812 = (Float)this.module137.getValue();
         float setting813 = setting802;
         float setting814 = setting801;
         setting800.translate(setting814, setting813, setting812);
         setting800 = renderFirstPersonItemEvent.matrices;
         RotationAxis rotationAxis4 = RotationAxis.POSITIVE_Y;
         float setting815 = -(Float)this.rotateY.getValue();
         Quaternionf quaternionf4 = rotationAxis4.rotationDegrees(setting815);
         setting800.multiply(quaternionf4);
         setting800 = renderFirstPersonItemEvent.matrices;
         RotationAxis rotationAxis5 = RotationAxis.POSITIVE_Z;
         float event1544 = -(Float)this.rotateZ.getValue();
         Quaternionf quaternionf5 = rotationAxis5.rotationDegrees(event1544);
         setting800.multiply(quaternionf5);
      }
   }
}
