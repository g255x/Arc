package me.g255.arc.client.utils.world;

import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.DamageUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.DefaultAttributeRegistry;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ArmorItem.Type;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.explosion.Explosion;
import org.apache.commons.lang3.mutable.MutableInt;
import me.g255.arc.client.Mc;
import me.g255.arc.client.model.world.AllBlastMode;
import me.g255.arc.client.model.world.StartEnd;
import me.g255.arc.client.model.world.BlockRaycastPredicate;
import java.util.function.BiFunction;
import net.minecraft.entity.attribute.EntityAttributes;
import me.g255.arc.client.config.ConfigContainer;
import me.g255.arc.client.utils.world.EntityVec3dUtils;
import me.g255.arc.client.utils.world.DifficultySwitchMap;

public class Vec3dEntityUtils {
   public static double getConfig6(Entity config177, Vec3d vec, boolean isConfig29) {
      return getConfig7(config177, vec, isConfig29);
   }

   public static double getConfig7(Entity config178, Vec3d vec, boolean isConfig30) {
      return createDistance18(config178, vec, false, 12.0F, 0, isConfig30);
   }

   public static double getPosition17(Entity position689, Vec3d vec, boolean isPosition121, int position690, boolean isPosition122) {
      return createDistance18(position689, vec, isPosition121, 12.0F, position690, isPosition122);
   }

   public static double getPosition18(Entity position691, Vec3d vec, boolean isPosition123, int position692, boolean isPosition124, BlockPos pos) {
      return createDistance17(position691, vec, isPosition123, position692, isPosition124, pos);
   }

   public static double getPosition19(long position693, Entity position694, Vec3d vec, AllBlastMode allBlastMode, boolean isPosition125) {
      long position695 = 40967044983599L ^ position693 ^ 95775599744135L;
      int position696 = (int)((40967044983599L ^ position693 ^ 95775599744135L) >>> 48);
      int position697 = (int)((40967044983599L ^ position693 ^ 95775599744135L) << 16 >>> 32);
      int position698 = (int)(position695 << 48 >>> 48);
      return createDistance12((short)position696, position694, vec, allBlastMode, 12.0F, position697, (char)position698, 0, isPosition125);
   }

   public static double computeVector9(Entity vector285, Vec3d vec, AllBlastMode allBlastMode, int vector286, boolean tempIsVector, long vector287) {
      long vector288 = 40967044983599L ^ vector287 ^ 28838512845505L;
      int distance220 = (int)((40967044983599L ^ vector287 ^ 28838512845505L) >>> 48);
      int distance221 = (int)((40967044983599L ^ vector287 ^ 28838512845505L) << 16 >>> 32);
      int distance222 = (int)(vector288 << 48 >>> 48);
      return createDistance12((short)distance220, vector285, vec, allBlastMode, 12.0F, distance221, (char)distance222, vector286, tempIsVector);
   }

   public static double createDistance12(short distance223, Entity distance224, Vec3d vec, AllBlastMode allBlastMode, float distance225, int distance226, char distance227, int distance228, boolean isDistance29) {
      double distance229 = distance224.getX();
      double distance230 = distance224.getY();
      double distance231 = distance224.getZ();
      Vec3d distance232 = EntityVec3dUtils.createRange4(distance224, distance228);
      double distance233 = Math.sqrt((new Vec3d(distance229, distance230, distance231)).squaredDistanceTo(vec));
      double distance234 = getPosition20(vec, distance224.getBoundingBox().offset(distance232), allBlastMode);
      double distance235 = distance233 / distance225;
      double distance236 = (1.0 - distance235) * distance234;
      double distance237 = (float)(int)((distance236 * distance236 + distance236) / 2.0 * 7.0 * 12.0 + 1.0);
      distance237 = computeDistance7(distance224, Mc.client.world.getDamageSources().explosion((Explosion)null), distance237, isDistance29);
      return Math.max(0.0, distance237);
   }

   public static double createDistance13(Entity distance238, Vec3d vec, boolean isDistance30, Set set, boolean isDistance31) {
      return createDistance15(distance238, vec, isDistance30, 12.0F, set, 0, isDistance31);
   }

   public static double createDistance14(Entity distance239, Vec3d vec, boolean isDistance32, Set set, int distance240, boolean isDistance33) {
      return createDistance15(distance239, vec, isDistance32, 12.0F, set, distance240, isDistance33);
   }

   public static double createDistance15(Entity distance241, Vec3d vec, boolean isDistance34, float distance242, Set set, int distance243, boolean isDistance35) {
      double distance244 = distance241.getX();
      double distance245 = distance241.getY();
      double distance246 = distance241.getZ();
      Vec3d distance247 = EntityVec3dUtils.createRange4(distance241, distance243);
      double distance248 = Math.sqrt((new Vec3d(distance244, distance245, distance246)).squaredDistanceTo(vec));
      Box box = distance241.getBoundingBox().offset(distance247);
      Box distance249;
      AllBlastMode allBlastMode;
      if (isDistance34) {
         Box distance250 = box;
         allBlastMode = AllBlastMode.BLAST;
         distance249 = distance250;
      } else {
         Box distance251 = box;
         allBlastMode = AllBlastMode.nextWORLD;
         distance249 = distance251;
      }

      double damage45 = computePosition29(vec, distance249, allBlastMode, set);
      double damage46 = distance248 / distance242;
      double damage47 = (1.0 - damage46) * damage45;
      double damage48 = (int)((damage47 * damage47 + damage47) / 2.0 * 7.0 * 12.0 + 1.0);
      damage48 = computeDistance7(distance241, Mc.client.world.getDamageSources().explosion((Explosion)null), damage48, isDistance35);
      return Math.max(0.0, damage48);
   }

   public static double computeDamage8(long damage49, Entity damage50, Vec3d vec, AllBlastMode allBlastMode, Set set, boolean isDamage16) {
      long damage51 = 40967044983599L ^ damage49 ^ 113554525153367L;
      int distance252 = (int)((40967044983599L ^ damage49 ^ 113554525153367L) >>> 48);
      int distance253 = (int)((40967044983599L ^ damage49 ^ 113554525153367L) << 16 >>> 48);
      int distance254 = (int)(damage51 << 32 >>> 32);
      return createDistance16(damage50, vec, (short)distance253, distance254, allBlastMode, 12.0F, set, 0, isDamage16);
   }

   public static double createDistance16(Entity distance255, Vec3d vec, short distance256, int distance257, AllBlastMode allBlastMode, float distance258, Set set, int distance259, boolean isDistance36) {
      double distance260 = distance255.getX();
      double distance261 = distance255.getY();
      double distance262 = distance255.getZ();
      Vec3d distance263 = EntityVec3dUtils.createRange4(distance255, distance259);
      double distance264 = Math.sqrt((new Vec3d(distance260, distance261, distance262)).squaredDistanceTo(vec));
      double distance265 = computePosition29(vec, distance255.getBoundingBox().offset(distance263), allBlastMode, set);
      double distance266 = distance264 / distance258;
      double distance267 = (1.0 - distance266) * distance265;
      double distance268 = (float)(int)((distance267 * distance267 + distance267) / 2.0 * 7.0 * 12.0 + 1.0);
      distance268 = computeDistance7(distance255, Mc.client.world.getDamageSources().explosion((Explosion)null), distance268, isDistance36);
      return Math.max(0.0, distance268);
   }

   public static double createDistance17(Entity distance269, Vec3d vec, boolean isDistance37, int distance270, boolean isDistance38, BlockPos pos) {
      double distance271 = distance269.getX();
      double distance272 = distance269.getY();
      double distance273 = distance269.getZ();
      Vec3d distance274 = EntityVec3dUtils.createRange4(distance269, distance270);
      double distance275 = Math.sqrt((new Vec3d(distance271, distance272, distance273)).squaredDistanceTo(vec));
      Box box = distance269.getBoundingBox().offset(distance274);
      Box distance276;
      AllBlastMode allBlastMode;
      if (isDistance37) {
         Box distance277 = box;
         allBlastMode = AllBlastMode.BLAST;
         distance276 = distance277;
      } else {
         Box distance278 = box;
         allBlastMode = AllBlastMode.nextWORLD;
         distance276 = distance278;
      }

      double damage52 = computePosition30(vec, distance276, allBlastMode, pos);
      double damage53 = distance275 / 12.0;
      double distance279 = (1.0 - damage53) * damage52;
      double distance280 = (int)((distance279 * distance279 + distance279) / 2.0 * 7.0 * 12.0 + 1.0);
      distance280 = computeDistance7(distance269, Mc.client.world.getDamageSources().explosion((Explosion)null), distance280, isDistance38);
      return Math.max(0.0, distance280);
   }

   public static double createDistance18(Entity distance281, Vec3d vec, boolean isDistance39, float distance282, int distance283, boolean isDistance40) {
      double distance284 = distance281.getX();
      double distance285 = distance281.getY();
      double distance286 = distance281.getZ();
      Vec3d distance287 = EntityVec3dUtils.createRange4(distance281, distance283);
      double distance288 = Math.sqrt((new Vec3d(distance284, distance285, distance286)).squaredDistanceTo(vec));
      Box box = distance281.getBoundingBox().offset(distance287);
      Box distance289;
      AllBlastMode allBlastMode;
      if (isDistance39) {
         Box distance290 = box;
         allBlastMode = AllBlastMode.BLAST;
         distance289 = distance290;
      } else {
         Box distance291 = box;
         allBlastMode = AllBlastMode.nextWORLD;
         distance289 = distance291;
      }

      double damage54 = getPosition20(vec, distance289, allBlastMode);
      double damage55 = distance288 / distance282;
      double damage56 = (1.0 - damage55) * damage54;
      double damage57 = (int)((damage56 * damage56 + damage56) / 2.0 * 7.0 * 12.0 + 1.0);
      damage57 = computeDistance7(distance281, Mc.client.world.getDamageSources().explosion((Explosion)null), damage57, isDistance40);
      return Math.max(0.0, damage57);
   }

   public static double computeDamage9(Vec3d vec, Entity damage58, Vec3d distance292, boolean isDamage17, boolean isDamage18) {
      Box box = damage58.getBoundingBox();
      double damage59 = vec.getX() - box.minX;
      double damage60 = vec.getY() - box.minY;
      double distance293 = vec.getZ() - box.minZ;
      Box distance294 = box.offset(damage59, damage60, distance293);
      AllBlastMode allBlastMode;
      if (isDamage17) {
         allBlastMode = AllBlastMode.BLAST;
      } else {
         allBlastMode = AllBlastMode.nextWORLD;
      }

      BlockRaycastPredicate unidentifiedInterface17 = createPosition55(allBlastMode);
      double distance295 = getPosition21(distance292, distance294, unidentifiedInterface17);
      double distance296 = Math.sqrt(vec.squaredDistanceTo(distance292)) / 12.0;
      double distance297 = (1.0 - distance296) * distance295;
      double distance298 = (int)((distance297 * distance297 + distance297) / 2.0 * 7.0 * 12.0 + 1.0);
      distance298 = computeDistance7(damage58, Mc.client.world.getDamageSources().explosion((Explosion)null), distance298, isDamage18);
      return Math.max(0.0, distance298);
   }

   // restored with CFR (compiles, call/field/constant fingerprint equals the deobf jar)
   private static double computeDistance7(Entity entity, DamageSource damageSource, double distance299, boolean isDistance41) {
       if (damageSource.isScaledWithDifficulty()) {
           switch (DifficultySwitchMap.index6[Mc.client.world.getDifficulty().ordinal()]) {
               case 2: {
                   distance299 *= 1.5;
               }
               default: {
                   break;
               }
               case 1: {
                   distance299 = Math.min(distance299 / 2.0 + 1.0, distance299);
               }
           }
       }
       if (entity instanceof LivingEntity) {
           float entity151;
           float entity152;
           LivingEntity livingEntity = (LivingEntity)entity;
           try {
               RegistryEntry registryEntry = EntityAttributes.GENERIC_ARMOR_TOUGHNESS;
               entity152 = (float)((LivingEntity)entity).getAttributeValue(registryEntry);
               entity151 = ((LivingEntity)entity).getArmor();
           }
           catch (Exception exception) {
               exception.printStackTrace();
               entity151 = 20.0f;
               entity152 = 12.0f;
           }
           float damage61 = entity152;
           float damage62 = entity151;
           float damage63 = (float)distance299;
           distance299 = DamageUtil.getDamageLeft((LivingEntity)livingEntity, (float)damage63, (DamageSource)damageSource, (float)damage62, (float)damage61);
           distance299 = Vec3dEntityUtils.createVector38(livingEntity, distance299);
           distance299 = Vec3dEntityUtils.createDamage4((Entity)livingEntity, distance299, isDistance41);
       }
       return Math.max(distance299, 0.0);
   }

   private static float createDamage4(Entity damage64, double damage65, boolean isDamage19) {
      if (damage64 instanceof LivingEntity) {
         float damage66 = createDamage5(((LivingEntity)damage64).getArmorItems(), isDamage19);
         return DamageUtil.getInflictedDamage((float)damage65, damage66);
      } else {
         return 0.0F;
      }
   }

   private static float createDamage5(Iterable iterable, boolean isDamage20) {
      MutableInt mutableInt = new MutableInt();
      final MutableInt mutableInt2 = mutableInt;
      final boolean isDamage21 = isDamage20;
      Consumer consumer = new Consumer() {
         @Override
         public void accept(Object vector289) {
            Vec3dEntityUtils.computeVector10(isDamage21, mutableInt2, (ItemStack)vector289);
         }
      };
      iterable.forEach(consumer);
      return mutableInt.intValue();
   }

   private static double createVector38(LivingEntity living, double vector290) {
      RegistryEntry registryEntry2 = StatusEffects.RESISTANCE;
      StatusEffectInstance statusEffectInstance = living.getStatusEffect(registryEntry2);
      if (statusEffectInstance != null) {
         int vector291 = statusEffectInstance.getAmplifier() + 1;
         vector290 *= 1.0F - vector291 * 0.2F;
      }

      return Math.max(vector290, 0.0);
   }

   private static DefaultAttributeContainer computePosition28(LivingEntity living) {
      return DefaultAttributeRegistry.get((EntityType)living.getType());
   }

   private static float computePosition29(Vec3d vec, Box box, AllBlastMode allBlastMode, Set set) {
      BlockRaycastPredicate unidentifiedInterface17 = createPosition54(allBlastMode, set);
      return getPosition21(vec, box, unidentifiedInterface17);
   }

   private static float computePosition30(Vec3d vec, Box box, AllBlastMode allBlastMode, BlockPos pos) {
      BlockRaycastPredicate unidentifiedInterface17 = createPosition53(allBlastMode, pos);
      return getPosition21(vec, box, unidentifiedInterface17);
   }

   private static float getPosition20(Vec3d vec, Box box, AllBlastMode allBlastMode) {
      BlockRaycastPredicate unidentifiedInterface17 = createPosition55(allBlastMode);
      return getPosition21(vec, box, unidentifiedInterface17);
   }

   private static float getPosition21(Vec3d vec, Box box, BlockRaycastPredicate unidentifiedInterface17) {
      double position699 = 1.0 / ((box.maxX - box.minX) * 2.0 + 1.0);
      double vector292 = 1.0 / ((box.maxY - box.minY) * 2.0 + 1.0);
      double vector293 = 1.0 / ((box.maxZ - box.minZ) * 2.0 + 1.0);
      double vector294 = (1.0 - Math.floor(1.0 / position699) * position699) / 2.0;
      double vector295 = (1.0 - Math.floor(1.0 / vector293) * vector293) / 2.0;
      int vector296 = 0;
      int vector297 = 0;
      double vector298 = 1.0 / position699;
      double vector299 = 1.0 / vector292;
      double vector300 = 1.0 / vector293;

      for (int index324 = 0; index324 <= vector298; index324++) {
         double vector301 = MathHelper.lerp(index324 * position699, box.minX, box.maxX);

         for (int index325 = 0; index325 <= vector299; index325++) {
            double vector302 = MathHelper.lerp(index325 * vector292, box.minY, box.maxY);

            for (int index326 = 0; index326 <= vector300; index326++) {
               double vector303 = MathHelper.lerp(index326 * vector293, box.minZ, box.maxZ);
               if (createPosition56(new StartEnd(new Vec3d(vector301 + vector294, vector302, vector303 + vector295), vec), unidentifiedInterface17) == null) {
                  vector297++;
               }

               vector296++;
            }
         }
      }

      return (float)vector297 / vector296;
   }

   private static BlockRaycastPredicate createPosition53(AllBlastMode allBlastMode, BlockPos pos) {
      if (allBlastMode == AllBlastMode.BLAST) {
         final BlockPos position700 = pos;
         return new BlockRaycastPredicate() {
            @Override
            public Object apply(Object pos, Object var2x) {
               return Vec3dEntityUtils.computeSurroundBlock6(position700, (StartEnd)pos, (BlockPos)var2x);
            }
         };
      }

      if (allBlastMode == AllBlastMode.otherWORLD) {
         return new BlockRaycastPredicate() {
            @Override
            public Object apply(Object pos, Object position701) {
               return Vec3dEntityUtils.computeSurroundBlock5((StartEnd)pos, (BlockPos)position701);
            }
         };
      }

      final BlockPos position702 = pos;
      return new BlockRaycastPredicate() {
         @Override
         public Object apply(Object pos, Object position703) {
            return Vec3dEntityUtils.computeSurroundBlock4(position702, (StartEnd)pos, (BlockPos)position703);
         }
      };
   }

   private static BlockRaycastPredicate createPosition54(AllBlastMode allBlastMode, Set set) {
      if (allBlastMode == AllBlastMode.BLAST) {
         final Set position704 = set;
         return new BlockRaycastPredicate() {
            @Override
            public Object apply(Object set, Object var2x) {
               return Vec3dEntityUtils.computePosition36(position704, (StartEnd)set, (BlockPos)var2x);
            }
         };
      }

      if (allBlastMode == AllBlastMode.otherWORLD) {
         return new BlockRaycastPredicate() {
            @Override
            public Object apply(Object set, Object position705) {
               return Vec3dEntityUtils.computePosition35((StartEnd)set, (BlockPos)position705);
            }
         };
      }

      final Set position706 = set;
      return new BlockRaycastPredicate() {
         @Override
         public Object apply(Object set, Object position707) {
            return Vec3dEntityUtils.computePosition34(position706, (StartEnd)set, (BlockPos)position707);
         }
      };
   }

   private static BlockRaycastPredicate createPosition55(AllBlastMode allBlastMode) {
      if (allBlastMode == AllBlastMode.BLAST) {
         return new BlockRaycastPredicate() {
            @Override
            public Object apply(Object position708, Object position709) {
               return Vec3dEntityUtils.computePosition33((StartEnd)position708, (BlockPos)position709);
            }
         };
      } else {
         return allBlastMode == AllBlastMode.otherWORLD ? new BlockRaycastPredicate() {
            @Override
            public Object apply(Object position710, Object position711) {
               return Vec3dEntityUtils.computePosition32((StartEnd)position710, (BlockPos)position711);
            }
         } : new BlockRaycastPredicate() {
            @Override
            public Object apply(Object position712, Object position713) {
               return Vec3dEntityUtils.computePosition31((StartEnd)position712, (BlockPos)position713);
            }
         };
      }
   }

   private static BlockHitResult createPosition56(StartEnd startEnd, BlockRaycastPredicate unidentifiedInterface17) {
      Vec3d position714 = startEnd.start();
      Vec3d position715 = startEnd.getEnd();
      Function function2 = new Function() {
         @Override
         public Object apply(Object unidentifiedInterface17) {
            return Vec3dEntityUtils.createPosition57((StartEnd)unidentifiedInterface17);
         }
      };
      Vec3d vec = position715;
      return (BlockHitResult)BlockView.raycast(position714, vec, startEnd, unidentifiedInterface17, function2);
   }

   static BlockHitResult createPosition57(StartEnd startEnd) {
      return null;
   }

   static BlockHitResult computePosition31(StartEnd startEnd, BlockPos pos) {
      BlockState position716 = Mc.client.world.getBlockState(pos);
      ClientWorld world2 = Mc.client.world;
      VoxelShape voxelShape = position716.getCollisionShape((BlockView)world2, pos);
      Vec3d vec = startEnd.getEnd();
      Vec3d position717 = startEnd.start();
      return voxelShape.raycast(position717, vec, pos);
   }

   static BlockHitResult computePosition32(StartEnd startEnd, BlockPos pos) {
      return null;
   }

   static BlockHitResult computePosition33(StartEnd startEnd, BlockPos pos) {
      BlockState state = Mc.client.world.getBlockState(pos);
      if (state.getBlock().getBlastResistance() < 600.0F) {
         return null;
      }

      BlockState position718 = state;
      ClientWorld world2 = Mc.client.world;
      VoxelShape voxelShape = position718.getCollisionShape((BlockView)world2, pos);
      Vec3d vec = startEnd.getEnd();
      Vec3d position719 = startEnd.start();
      return voxelShape.raycast(position719, vec, pos);
   }

   static BlockHitResult computePosition34(Set set, StartEnd startEnd, BlockPos pos) {
      if (set.contains(pos)) {
         return null;
      }

      BlockState position720 = Mc.client.world.getBlockState(pos);
      ClientWorld world2 = Mc.client.world;
      VoxelShape voxelShape = position720.getCollisionShape((BlockView)world2, pos);
      Vec3d vec = startEnd.getEnd();
      Vec3d position721 = startEnd.start();
      return voxelShape.raycast(position721, vec, pos);
   }

   static BlockHitResult computePosition35(StartEnd startEnd, BlockPos pos) {
      return null;
   }

   static BlockHitResult computePosition36(Set set, StartEnd startEnd, BlockPos pos) {
      if (set.contains(pos)) {
         return null;
      }

      BlockState state = Mc.client.world.getBlockState(pos);
      if (state.getBlock().getBlastResistance() < 600.0F) {
         return null;
      }

      BlockState surroundBlock142 = state;
      ClientWorld world2 = Mc.client.world;
      VoxelShape voxelShape = surroundBlock142.getCollisionShape((BlockView)world2, pos);
      Vec3d vec = startEnd.getEnd();
      Vec3d surroundBlock143 = startEnd.start();
      return voxelShape.raycast(surroundBlock143, vec, pos);
   }

   static BlockHitResult computeSurroundBlock4(BlockPos pos, StartEnd startEnd, BlockPos surroundBlock144) {
      BlockState state = Mc.client.world.getBlockState(surroundBlock144);
      if (pos.equals(surroundBlock144)) {
         state = Blocks.OBSIDIAN.getDefaultState();
      }

      BlockState surroundBlock145 = state;
      ClientWorld world2 = Mc.client.world;
      VoxelShape voxelShape = surroundBlock145.getCollisionShape((BlockView)world2, surroundBlock144);
      Vec3d vec = startEnd.getEnd();
      Vec3d surroundBlock146 = startEnd.start();
      return voxelShape.raycast(surroundBlock146, vec, surroundBlock144);
   }

   static BlockHitResult computeSurroundBlock5(StartEnd startEnd, BlockPos pos) {
      return null;
   }

   static BlockHitResult computeSurroundBlock6(BlockPos pos, StartEnd startEnd, BlockPos surroundBlock147) {
      BlockState state = Mc.client.world.getBlockState(surroundBlock147);
      if (pos.equals(surroundBlock147)) {
         state = Blocks.OBSIDIAN.getDefaultState();
      }

      if (state.getBlock().getBlastResistance() < 600.0F) {
         return null;
      }

      BlockState surroundBlock148 = state;
      ClientWorld world2 = Mc.client.world;
      VoxelShape voxelShape = surroundBlock148.getCollisionShape((BlockView)world2, surroundBlock147);
      Vec3d vec = startEnd.getEnd();
      Vec3d vector304 = startEnd.start();
      return voxelShape.raycast(vector304, vec, surroundBlock147);
   }

   static void computeVector10(boolean newIsVector, MutableInt mutableInt, ItemStack stack) {
      if (newIsVector) {
         Item vector305 = stack.getItem();
         byte vector306;
         if (vector305 instanceof ArmorItem && ((ArmorItem)vector305).getType() == Type.LEGGINGS) {
            vector306 = 8;
         } else {
            vector306 = 4;
         }

         mutableInt.add(vector306);
      } else {
         DynamicRegistryManager itemStack95 = Mc.client.world.getRegistryManager();
         RegistryKey registryKey = Enchantments.BLAST_PROTECTION.getRegistryRef();
         Registry registry2 = itemStack95.get(registryKey);
         RegistryKey registryKey2 = Enchantments.BLAST_PROTECTION;
         int vector307 = EnchantmentHelper.getLevel((RegistryEntry)registry2.getEntry(registryKey2).get(), stack);
         itemStack95 = Mc.client.world.getRegistryManager();
         RegistryKey registryKey3 = Enchantments.PROTECTION.getRegistryRef();
         Registry registry3 = itemStack95.get(registryKey3);
         RegistryKey registryKey4 = Enchantments.PROTECTION;
         int vector308 = EnchantmentHelper.getLevel((RegistryEntry)registry3.getEntry(registryKey4).get(), stack);
         mutableInt.add(vector307 * 2 + vector308);
      }
   }

   private static Vec3d createPosition(double vector309, double vector310, double vector311) {
      return new Vec3d(vector309, vector310, vector311);
   }

   private static Exception createVector16(Exception exception2) {
      return exception2;
   }
}
