package me.g255.arc.client.mixin;

import net.minecraft.component.EnchantmentEffectComponentTypes;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.TridentEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity.PickupPermission;
import net.minecraft.item.ItemStack;
import net.minecraft.item.TridentItem;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.stat.Stat;
import net.minecraft.stat.Stats;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import me.g255.arc.client.event.OnStoppedUsingEvent;
import me.g255.arc.client.event.player.UseEvent2;
import me.g255.arc.client.eventbus.EventBusImpl;

@Mixin(TridentItem.class)
public abstract class TridentItemMixin {
   @Shadow
   private static boolean isAboutToBreak(ItemStack stack) {
      return false;
   }

   @Shadow
   public abstract int getMaxUseTime(ItemStack event704, LivingEntity event705);

   @Inject(method = "use(Lnet/minecraft/world/World;Lnet/minecraft/entity/player/PlayerEntity;Lnet/minecraft/util/Hand;)Lnet/minecraft/util/TypedActionResult;", at = @At("HEAD"), cancellable = true)
   private void hookUse(World world2, PlayerEntity event706, Hand hand, CallbackInfoReturnable callbackInfoReturnable) {
      UseEvent2 useEvent2 = new UseEvent2();
      EventBusImpl.INSTANCE.computeEvent2(useEvent2);
      if (useEvent2.isCancelled()) {
         callbackInfoReturnable.cancel();
         ItemStack stack = event706.getStackInHand(hand);
         if (stack.getDamage() >= stack.getMaxDamage() - 1) {
            callbackInfoReturnable.setReturnValue(TypedActionResult.fail(stack));
            return;
         }

         event706.setCurrentHand(hand);
         callbackInfoReturnable.setReturnValue(TypedActionResult.consume(stack));
      }
   }

   @Inject(method = "onStoppedUsing(Lnet/minecraft/item/ItemStack;Lnet/minecraft/world/World;Lnet/minecraft/entity/LivingEntity;I)V", at = @At("HEAD"), cancellable = true)
   private void hookOnStoppedUsing(ItemStack stack, World world2, LivingEntity living, int event707, CallbackInfo callbackInfo) {
      if (living instanceof PlayerEntity) {
         int event708 = this.getMaxUseTime(stack, living) - event707;
         OnStoppedUsingEvent onStoppedUsingEvent = new OnStoppedUsingEvent();
         EventBusImpl.INSTANCE.computeEvent2(onStoppedUsingEvent);
         if (onStoppedUsingEvent.isCancelled() || event708 >= 10) {
            UseEvent2 useEvent2 = new UseEvent2();
            EventBusImpl.INSTANCE.computeEvent2(useEvent2);
            if (useEvent2.isCancelled()) {
               callbackInfo.cancel();
               if (event708 >= 10) {
                  float event709 = EnchantmentHelper.getTridentSpinAttackStrength(stack, living);
                  if ((!(event709 > 0.0F) || ((PlayerEntity)living).isTouchingWaterOrRain()) && !isAboutToBreak(stack)) {
                     RegistryEntry registryEntry = EnchantmentHelper.getEffect(stack, EnchantmentEffectComponentTypes.TRIDENT_SOUND)
                        .orElse(SoundEvents.ITEM_TRIDENT_THROW);
                     if (!world2.isClient) {
                        stack.damage(1, living, LivingEntity.getSlotForHand(living.getActiveHand()));
                        if (event709 == 0.0F) {
                           TridentEntity tridentEntity = new TridentEntity(world2, living, stack);
                           tridentEntity.setVelocity(living, ((PlayerEntity)living).getPitch(), ((PlayerEntity)living).getYaw(), 0.0F, 2.5F, 1.0F);
                           if (((PlayerEntity)living).isInCreativeMode()) {
                              tridentEntity.pickupType = PickupPermission.CREATIVE_ONLY;
                           }

                           world2.spawnEntity(tridentEntity);
                           world2.playSoundFromEntity(null, tridentEntity, (SoundEvent)registryEntry.value(), SoundCategory.PLAYERS, 1.0F, 1.0F);
                           if (!((PlayerEntity)living).isInCreativeMode()) {
                              ((PlayerEntity)living).getInventory().removeOne(stack);
                           }
                        }
                     }

                     Stat event710 = Stats.USED.getOrCreateStat((TridentItem)(Object)this);
                     ((PlayerEntity)living).incrementStat(event710);
                     if (event709 > 0.0F) {
                        float event711 = ((PlayerEntity)living).getYaw();
                        float slot28 = ((PlayerEntity)living).getPitch();
                        float slot29 = -MathHelper.sin(event711 * (float) (Math.PI / 180.0)) * MathHelper.cos(slot28 * (float) (Math.PI / 180.0));
                        float velocity7 = -MathHelper.sin(slot28 * (float) (Math.PI / 180.0));
                        float velocity8 = MathHelper.cos(event711 * (float) (Math.PI / 180.0)) * MathHelper.cos(slot28 * (float) (Math.PI / 180.0));
                        float velocity9 = MathHelper.sqrt(slot29 * slot29 + velocity7 * velocity7 + velocity8 * velocity8);
                        slot29 *= event709 / velocity9;
                        velocity7 *= event709 / velocity9;
                        velocity8 *= event709 / velocity9;
                        double velocity10 = slot29;
                        double velocity11 = velocity7;
                        double velocity12 = velocity8;
                        double velocity13 = velocity11;
                        double velocity14 = velocity10;
                        ((PlayerEntity)living).addVelocity(velocity14, velocity13, velocity12);
                        ItemStack event712 = stack;
                        float event713 = 8.0F;
                        byte event714 = 20;
                        ((PlayerEntity)living).useRiptide(event714, event713, event712);
                        if (((PlayerEntity)living).isOnGround()) {
                           MovementType movementType = MovementType.SELF;
                           Vec3d vec = new Vec3d(0.0, 1.1999999F, 0.0);
                           MovementType movementType2 = movementType;
                           ((PlayerEntity)living).move(movementType2, vec);
                        }

                        world2.playSoundFromEntity(null, living, (SoundEvent)registryEntry.value(), SoundCategory.PLAYERS, 1.0F, 1.0F);
                     }
                  }
               }
            }
         }
      }
   }
}
