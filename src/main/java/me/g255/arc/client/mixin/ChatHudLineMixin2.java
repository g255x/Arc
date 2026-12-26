package me.g255.arc.client.mixin;

import net.minecraft.client.gui.hud.ChatHudLine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import me.g255.arc.client.api.MessageIdAccess;

@Mixin(ChatHudLine.class)
public abstract class ChatHudLineMixin2 implements MessageIdAccess {
   @Unique
   private int f;

   @Override
   public int getChat() {
      return this.f;
   }

   @Override
   public void getChat2(int chat28) {
      this.f = chat28;
   }
}
