package me.g255.arc.client.module.misc;

import java.io.UnsupportedEncodingException;
import java.lang.invoke.CallSite;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.invoke.MutableCallSite;
import java.lang.invoke.MethodHandles.Lookup;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.spec.InvalidKeySpecException;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import java.util.function.Predicate;
import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.DESKeySpec;
import javax.crypto.spec.IvParameterSpec;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.component.ComponentType;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.PotionContentsComponent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.world.World;
import me.g255.arc.client.utils.world.BoxUtils;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Box;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.entity.projectile.thrown.PotionEntity;
import it.unimi.dsi.fastutil.ints.Int2IntFunction;
import me.g255.arc.client.event.TickEntitiesPreEvent;
import me.g255.arc.client.event.network.ChannelRead0Event;
import me.g255.arc.client.event.world.RemoveEntityEvent;
import me.g255.arc.client.mixin.StatusEffectInstanceMixin;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class PotionTracker extends ClientModule {
   private static PotionTracker INSTANCE;
   public static Map map = new HashMap();
   Setting radar = this.registerSetting(new BooleanSetting("Radar", "Show potion duration on TextRadar", true));
   Setting nametags = this.registerSetting(new BooleanSetting("Nametags", "Show potion duration on Nametags", true));
   Setting versionFix = this.registerSetting(new BooleanSetting("VersionFix", "On 1.21.6+", true, PotionTracker::isVersionFixVisible));
   Map module62 = new ConcurrentHashMap();
   private static final long module58 = 0L;
   private static final String[] module59 = null;
   private static final String[] module60 = null;
   private static final Map module61 = new HashMap();

   public PotionTracker() {
      super("PotionTracker", "Prediction of thrown potion effects", ModuleCategory.MOVEMENT25);
      INSTANCE = this;
   }

   public static PotionTracker createEvent12() {
      return INSTANCE;
   }

   @EventListener
   public void computeEvent15(TickEntitiesPreEvent tickEntitiesPreEvent) {
      Iterator event1027 = client.world.getPlayers().iterator();

      while (event1027.hasNext()) {
         Object event1028 = event1027.next();
         if (((PlayerEntity)event1028).getMainHandStack().getItem() == Items.GLASS_BOTTLE) {
            Map event1029 = map;
            Integer integer = ((PlayerEntity)event1028).getId();
            Object event1030 = event1029.get(integer);
            if (event1030 != null) {
               Iterator event1031 = ((Iterable)event1030).iterator();

               while (event1031.hasNext()) {
                  Object entity47 = event1031.next();
                  if (!((StatusEffect)((StatusEffectInstance)entity47).getEffectType().value()).isInstant()) {
                     event1029 = this.module62;
                     ArrayList arrayList = new ArrayList();
                     Object entity48 = event1029.getOrDefault(event1028, arrayList);
                     ((List)entity48).add(entity47);
                     this.module62.put(event1028, entity48);
                  }
               }
            }
         }
      }

      map.clear();
      event1027 = client.world.getPlayers().iterator();

      while (event1027.hasNext()) {
         Object entity49 = event1027.next();
         if (((PlayerEntity)entity49).getMainHandStack().getItem() == Items.POTION) {
            Map event1032 = map;
            Integer event1033 = ((PlayerEntity)entity49).getId();
            Iterable iterable = this.computeMovement(((PlayerEntity)entity49).getMainHandStack());
            Integer integer2 = event1033;
            event1032.put(integer2, iterable);
         }
      }

      Collection collection = this.module62.values();
      Consumer consumer = new Consumer() {
         @Override
         public void accept(Object tickEntitiesPreEvent) {
            PotionTracker.computeItemStack2((List)tickEntitiesPreEvent);
         }
      };
      collection.forEach(consumer);
      collection = this.module62.values();
      Predicate predicate = new Predicate() {
         @Override
         public boolean test(Object tickEntitiesPreEvent) {
            return ((List)tickEntitiesPreEvent).isEmpty();
         }
      };
      collection.removeIf(predicate);
   }

   @Override
   public void enable() {
      this.module62.clear();
      map.clear();
   }

   public boolean isFlag14() {
      boolean isFlag127;
      if (this.isEnabled() && (Boolean)this.nametags.getValue()) {
         isFlag127 = true;
      } else {
         isFlag127 = false;
      }

      return isFlag127;
   }

   public boolean isFlag15() {
      boolean isFlag128;
      if (this.isEnabled() && (Boolean)this.radar.getValue()) {
         isFlag128 = true;
      } else {
         isFlag128 = false;
      }

      return isFlag128;
   }

   public Map getMap2() {
      return this.module62;
   }

   public String createEntity(PlayerEntity entity50) {
      StringBuilder stringBuilder = new StringBuilder();
      List list = (List)this.module62.get(entity50);
      if (list != null && !list.isEmpty()) {
         HashMap hashMap = new HashMap();
         Iterator entity51 = list.iterator();

         while (entity51.hasNext()) {
            StatusEffectInstance statusEffectInstance = (StatusEffectInstance)entity51.next();
            HashMap entity52 = hashMap;
            RegistryEntry registryEntry = statusEffectInstance.getEffectType();
            StatusEffectInstance statusEffectInstance2 = (StatusEffectInstance)entity52.get(registryEntry);
            if (statusEffectInstance2 == null
               || statusEffectInstance.getAmplifier() >= statusEffectInstance2.getAmplifier() && (statusEffectInstance.getAmplifier() != statusEffectInstance2.getAmplifier() || statusEffectInstance.getDuration() >= statusEffectInstance2.getDuration())) {
               entity52 = hashMap;
               RegistryEntry registryEntry2 = statusEffectInstance.getEffectType();
               entity52.put(registryEntry2, statusEffectInstance);
            }
         }

         entity51 = hashMap.values().iterator();

         while (entity51.hasNext()) {
            StatusEffectInstance statusEffectInstance3 = (StatusEffectInstance)entity51.next();
            if (statusEffectInstance3.getEffectType() == StatusEffects.RESISTANCE) {
               stringBuilder.append("§9");
               StringBuilder otherBuilder = stringBuilder;
               DecimalFormat value101 = module12;
               double event1034 = statusEffectInstance3.getDuration() / 20.0;
               String str = value101.format(event1034);
               otherBuilder.append(str);
               stringBuilder.append(" §r");
            }
         }
      }

      return stringBuilder.toString();
   }

   @EventListener
   public void onRemoveEntity(RemoveEntityEvent removeEntityEvent) {
      if (client.world != null) {
         Entity event1035 = removeEntityEvent.getEntity();
         if (event1035 instanceof PotionEntity) {
            PotionEntity potionEntity = (PotionEntity)event1035;
            Vec3d vec = potionEntity.getPos();
            Box box = potionEntity.getBoundingBox().expand(4.0, 2.0, 4.0);
            List list = client.world.getNonSpectatingEntities(LivingEntity.class, box);
            Iterator event1036 = list.iterator();

            while (event1036.hasNext()) {
               LivingEntity living = (LivingEntity)event1036.next();
               if (living.isAffectedBySplashPotions()) {
                  double distance107;
                  if ((Boolean)this.versionFix.getValue()) {
                     Box distance108 = potionEntity.getBoundingBox();
                     Box distance109 = living.getBoundingBox().expand((double)computeEvent16(potionEntity));
                     Vec3d distance110 = BoxUtils.createVector22(vec, distance109);
                     distance107 = Math.sqrt(distance108.squaredMagnitude(distance110));
                  } else {
                     distance107 = living.getPos().distanceTo(vec);
                  }

                  if (distance107 < 4.0) {
                     Predicate predicate = distance111 -> ((Entity)distance111).canHit();
                     HitResult hitResult = ProjectileUtil.getCollision(potionEntity, predicate);
                     Entity distance112 = null;
                     if (hitResult.getType() == Type.ENTITY) {
                        distance112 = ((EntityHitResult)hitResult).getEntity();
                     }

                     Iterable iterable = this.computeMovement(potionEntity.getStack());
                     if (iterable == null) {
                        return;
                     }

                     Iterator entity53 = iterable.iterator();

                     while (entity53.hasNext()) {
                        StatusEffectInstance statusEffectInstance = (StatusEffectInstance)entity53.next();
                        RegistryEntry registryEntry = statusEffectInstance.getEffectType();
                        if (!((StatusEffect)registryEntry.value()).isInstant()) {
                           double entity54 = distance112 != null && living == distance112 ? 1.0 : 1.0 - distance107 / 4.0;
                           Int2IntFunction int2IntFunction = entity55 -> computeItemStack(entity54, entity55);
                           int entity56 = statusEffectInstance.mapDuration(int2IntFunction);
                           StatusEffectInstance statusEffectInstance2 = new StatusEffectInstance(
                              registryEntry, entity56, statusEffectInstance.getAmplifier(), statusEffectInstance.isAmbient(), statusEffectInstance.shouldShowParticles()
                           );
                           if (!statusEffectInstance2.isDurationBelow(1)) {
                              List entity57 = (List)this.module62.getOrDefault(living, new ArrayList());
                              entity57.add(statusEffectInstance2);
                              this.module62.put(living, entity57);
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public static float computeEvent16(Entity event1037) {
      return Math.clamp((event1037.age - 2) / 20.0F, 0.0F, 0.3F);
   }

   @EventListener
   public void onChannelRead0(ChannelRead0Event channelRead0Event) {
      if (client.player != null && client.world != null) {
         Packet event1038 = channelRead0Event.getPacket();
         if (event1038 instanceof EntityStatusS2CPacket && ((EntityStatusS2CPacket)event1038).getStatus() == 35) {
            EntityStatusS2CPacket event1039 = (EntityStatusS2CPacket)event1038;
            ClientWorld world2 = client.world;
            Entity event1040 = event1039.getEntity((World)world2);
            if (!(event1040 instanceof LivingEntity)) {
               return;
            }

            this.module62.remove(event1040);
         }
      }
   }

   private Iterable computeMovement(ItemStack stack) {
      PotionContentsComponent potionContentsComponent = PotionContentsComponent.DEFAULT;
      ComponentType componentType = DataComponentTypes.POTION_CONTENTS;
      PotionContentsComponent potionContentsComponent2 = (PotionContentsComponent)stack.getOrDefault(componentType, potionContentsComponent);
      return potionContentsComponent2.hasEffects() ? potionContentsComponent2.getEffects() : null;
   }

   static int computeItemStack(double itemStack11, int itemStack12) {
      return (int)(itemStack11 * itemStack12 + 0.5);
   }

   static void computeItemStack2(List list) {
      list.forEach(itemStack13 -> setIndex((StatusEffectInstance)itemStack13));
      list.removeIf(itemStack14 -> isFlag16((StatusEffectInstance)itemStack14));
   }

   static boolean isFlag16(StatusEffectInstance statusEffectInstance) {
      boolean isFlag129;
      if (statusEffectInstance.getDuration() <= 0) {
         isFlag129 = true;
      } else {
         isFlag129 = false;
      }

      return isFlag129;
   }

   static void setIndex(StatusEffectInstance statusEffectInstance) {
      ((StatusEffectInstanceMixin)statusEffectInstance).setDuration(statusEffectInstance.getDuration() - 1);
   }

   private static Boolean isVersionFixVisible() {
      return true;
   }

   private static String bytesToString(byte[] index159) {
      int index160 = 0;
      int index161;
      char[] index162 = new char[index161 = index159.length];

      for (int index163 = 0; index163 < index161; index163++) {
         int index164;
         if ((index164 = 255 & index159[index163]) < 192) {
            index162[index160++] = (char)index164;
         } else if (index164 < 224) {
            char index165 = (char)((char)(index164 & 31) << 6);
            byte index166 = index159[++index163];
            index165 = (char)(index165 | (char)(index166 & 63));
            index162[index160++] = index165;
         } else if (index163 < index161 - 2) {
            char newCharacter = (char)((char)(index164 & 15) << '\f');
            byte block5 = index159[++index163];
            newCharacter = (char)(newCharacter | (char)(block5 & 63) << 6);
            block5 = index159[++index163];
            newCharacter = (char)(newCharacter | (char)(block5 & 63));
            index162[index160++] = newCharacter;
         }
      }

      return new String(index162, 0, index160);
   }

   private static String createThread(int thread18, long thread19) throws InvalidKeyException, InvalidKeySpecException, InvalidAlgorithmParameterException, UnsupportedEncodingException, IllegalBlockSizeException, BadPaddingException {
      int thread20 = thread18 ^ (int)(thread19 & 32767L) ^ 20410;
      if (module60[thread20] == null) {
         Object[] thread21;
         try {
            Long longValue = Thread.currentThread().threadId();
            thread21 = (Object[])module61.get(longValue);
            if (thread21 == null) {
               thread21 = new Object[]{Cipher.getInstance("DES/CBC/PKCS5Padding"), SecretKeyFactory.getInstance("DES"), new IvParameterSpec(new byte[8])};
               module61.put(longValue, thread21);
            }
         } catch (Exception exception) {
            throw new RuntimeException("me/g255/arc/client/\u0000gS\u200e", exception);
         }

         byte[] thread22 = new byte[8];
         thread22[0] = (byte)(thread19 >>> 56);

         for (int index167 = 1; index167 < 8; index167++) {
            thread22[index167] = (byte)(thread19 << index167 * 8 >>> 56);
         }

         DESKeySpec desKeySpec = new DESKeySpec(thread22);
         SecretKey secretKey = ((SecretKeyFactory)thread21[1]).generateSecret(desKeySpec);
         ((Cipher)thread21[0]).init(2, secretKey, (IvParameterSpec)thread21[2]);
         byte[] block6 = module59[thread20].getBytes("ISO-8859-1");
         module60[thread20] = bytesToString(((Cipher)thread21[0]).doFinal(block6));
      }

      return module60[thread20];
   }

   private static Object createTarget3(MutableCallSite mutableCallSite, Object[] target27) throws InvalidKeyException, InvalidKeySpecException, InvalidAlgorithmParameterException, UnsupportedEncodingException, IllegalBlockSizeException, BadPaddingException {
      int target28 = (Integer)target27[0];
      long target29 = (Long)target27[1];
      String str = createThread(target28, target29);
      MethodHandle methodHandle = MethodHandles.constant(String.class, str);
      mutableCallSite.setTarget(MethodHandles.dropArguments(methodHandle, 0, int.class, long.class));
      return str;
   }

   private static CallSite createTarget2(Lookup lookup, String str, MethodType methodType) {
      MutableCallSite mutableCallSite = new MutableCallSite(methodType);

      try {
         MethodHandle methodHandle = lookup.findStatic(PotionTracker.class, "d", MethodType.methodType(Object.class, MutableCallSite.class, Object[].class));
         methodHandle = methodHandle.asCollector(Object[].class, methodType.parameterCount());
         methodHandle = MethodHandles.insertArguments(methodHandle, 0, mutableCallSite);
         mutableCallSite.setTarget(MethodHandles.explicitCastArguments(methodHandle, methodType));
      } catch (Exception exception) {
         throw new RuntimeException("me/g255/arc/client/\u0000gS\u200e : " + str + " : " + methodType, exception);
      }

      return mutableCallSite;
   }
}
