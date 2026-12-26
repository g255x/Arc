package me.g255.arc.client.mixin;

import net.minecraft.client.network.PendingUpdateManager;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(ClientWorld.class)
public interface ClientWorldMixin2 {
   @Invoker("playSound")
   void hookPlaySound(double event491, double event492, double event493, SoundEvent event494, SoundCategory event495, float event496, float event497, boolean isEvent187, long event498);

   @Invoker("getPendingUpdateManager")
   PendingUpdateManager hookGetPendingUpdateManager();
}
