package me.g255.arc.client.mixin;

import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.util.InputUtil.Key;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import me.g255.arc.client.Mc;
import me.g255.arc.client.model.movement.KeyBindingResetAccess;

@Mixin(KeyBinding.class)
public abstract class KeyBindingMixin implements KeyBindingResetAccess {
   @Shadow
   private Key boundKey;

   @Shadow
   public abstract void setPressed(boolean nextIsKey);

   @Override
   public void setKey() {
      this.setPressed(InputUtil.isKeyPressed(Mc.client.getWindow().getHandle(), this.boundKey.getCode()));
   }
}
