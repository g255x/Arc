package me.g255.arc.client.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.session.Session;
import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(MinecraftClient.class)
public interface MinecraftClientMixin2 {
   @Accessor("itemUseCooldown")
   void hookSetItemUseCooldown(int target6);

   @Accessor("itemUseCooldown")
   int hookGetItemUseCooldown();

   @Accessor("attackCooldown")
   void hookSetAttackCooldown(int target7);

   @Invoker("doItemUse")
   void hookDoItemUse();

   @Accessor("session")
   @Final
   @Mutable
   void setSession(Session target8);

   @Accessor("world")
   void hookSetWorld(ClientWorld account);

   @Accessor("disconnecting")
   void hookSetDisconnecting(boolean isAccount);
}
