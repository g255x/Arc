package me.g255.arc.client.module.combat;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.block.BlockState;
import net.minecraft.block.ScaffoldingBlock;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.decoration.painting.PaintingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.entity.projectile.thrown.ExperienceBottleEntity;
import net.minecraft.item.ItemFrameItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.BlockPos.Mutable;
import me.g255.arc.client.event.TickEntitiesPreEvent;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.model.combat.TargetPriority;
import me.g255.arc.client.model.player.SwapMode;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.module.Multitask;
import me.g255.arc.client.module.exploit.Blink;
import me.g255.arc.client.module.render.PlaceEcho;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.EnumSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.StopwatchImpl;
import me.g255.arc.client.utils.combat.AntiPhaseHelper;
import me.g255.arc.client.utils.combat.TargetUtils;
import me.g255.arc.client.utils.player.RotationUtils;
import me.g255.arc.client.utils.player.StackSlotHelper;
import me.g255.arc.client.utils.world.BlockStateUtils;
import me.g255.arc.client.utils.world.BlockUtils;
import me.g255.arc.client.utils.world.BoxUtils;
import me.g255.arc.client.utils.world.CollisionUtils;
import me.g255.arc.client.utils.world.PlacementUtils;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class AntiPhase extends Multitask {
   private final List list = new ArrayList();
   Setting swapAction = this.registerSetting(new EnumSetting("SwapAction", "Decide which swap mode to use", SwapMode.Hotbar, SwapMode.values()));
   Setting sortPriority = this.registerSetting(new EnumSetting("SortPriority", "How to filter targets within range", TargetPriority.ClosestAngle, TargetPriority.values()));
   Setting maxTargets = this.registerSetting(new NumberSetting("MaxTargets", "How many entities to target at once", 1, 1, 10));
   Setting targetRange = this.registerSetting(new NumberSetting("TargetRange", "", 0.0F, 5.0F, 7.0F));
   Setting placeRange = this.registerSetting(new NumberSetting("PlaceRange", "Interact block reach", 0.0, 4.5, 8.0));
   Setting entityRange = this.registerSetting(new NumberSetting("EntityRange", "Interact entity reach", 0.0, 3.0, 8.0));
   Setting ladder = this.registerSetting(new BooleanSetting("Ladder", "", true));
   Setting onlyHard = this.registerSetting(new BooleanSetting("OnlyHard", "", true, this.ladder::getValue));
   Setting itemFrame = this.registerSetting(new BooleanSetting("ItemFrame", "", true));
   Setting nextMineTarget = this.registerSetting(new BooleanSetting("Fill", "", false, this.itemFrame::getValue));
   Setting always = this.registerSetting(new BooleanSetting("Always", "", false, this.itemFrame::getValue));
   Setting paint = this.registerSetting(new BooleanSetting("Paint", "", true));
   Setting scaffolding = this.registerSetting(new BooleanSetting("Scaffolding", "", true));
   Setting targetMineTarget = this.registerSetting(new BooleanSetting("Fire", "", true));
   Setting detectMining = this.registerSetting(new BooleanSetting("DetectMining", "", true, this.targetMineTarget::getValue));
   Setting rotate = this.registerSetting(new BooleanSetting("Rotate", "", true));
   Setting collideSkip = this.registerSetting(new BooleanSetting("CollideSkip", "", true));
   Setting crawlingSkip = this.registerSetting(new BooleanSetting("CrawlingSkip", "", true));
   Setting inAirSkip = this.registerSetting(new BooleanSetting("InAirSkip", "", false));
   Setting delay = this.registerSetting(new NumberSetting("Delay", "", 0, 100, 2000));
   StopwatchImpl stopwatchImpl = new StopwatchImpl();
   public static boolean nextIsMineTarget;

   public AntiPhase() {
      super("AntiPhase", "", ModuleCategory.COMBAT);
   }

   // $VF: Unable to simplify switch on enum
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   private static Box createSetting135(Direction direction, BlockPos pos) {
      Box box = null;
      double position62 = direction.getOffsetX() * 0.5 + pos.getX() + 0.5;
      double position63 = pos.getY();
      double position64 = direction.getOffsetZ() * 0.5 + pos.getZ() + 0.5;
      switch (AntiPhaseHelper.currentIndex[direction.ordinal()]) {
         case 1:
            box = new Box(position62, position63, position64, position62 + 0.1875, position63 + 1.0, position64 + 1.0);
            break;
         case 2:
            box = new Box(position62, position63, position64, position62 - 0.1875, position63 + 1.0, position64 + 1.0);
            break;
         case 3:
            box = new Box(position62, position63, position64, position62 + 1.0, position63 + 1.0, position64 + 0.1875);
            break;
         case 4:
            box = new Box(position62, position63, position64, position62 + 1.0, position63 + 1.0, position64 - 0.1875);
      }

      return box;
   }

   public static boolean isBox10(Box box) {
      ClientWorld oldBox = client.world;
      Predicate predicate = new Predicate() {
         @Override
         public boolean test(Object box2) {
            return AntiPhase.isEntity25((Entity)box2);
         }
      };
      Iterator box3 = oldBox.getOtherEntities((Entity)null, box, predicate).iterator();

      while (box3.hasNext()) {
         Entity box4 = (Entity)box3.next();
         if (box4.isAlive()
            && !(box4 instanceof ItemEntity)
            && !(box4 instanceof ExperienceOrbEntity)
            && !(box4 instanceof ExperienceBottleEntity)
            && !(box4 instanceof ArrowEntity)
            && !(box4 instanceof ItemFrameEntity)) {
            Box box5 = box4.getBoundingBox();
            if (box.intersects(box5)) {
               return true;
            }
         }
      }

      return false;
   }

   @Override
   public void enable() {
      this.list.clear();
   }

   @EventListener
   public void getEvent68(TickEntitiesPreEvent tickEntitiesPreEvent) {
      Iterator event728;
      Entity event729;
      label1997: {
         label1902: {
            label2002: {
               label1786: {
                  Object event730;
                  label1785: {
                     label1796: {
                        label1876: {
                           Object slot39;
                           Object surroundBlock17;
                           Object position65;
                           label1782: {
                              label1781: {
                                 Object position66;
                                 double distance26;
                                 int slot40;
                                 int slot41;
                                 double distance27;
                                 BlockState state;
                                 int slot42;
                                 double distance28;
                                 double distance29;
                                 int slot43;
                                 Vec3d vec;
                                 int vector44;
                                 int vector45;
                                 int vector46;
                                 event728 = null;
                                 event729 = null;
                                 event730 = null;
                                 slot39 = null;
                                 surroundBlock17 = null;
                                 position65 = null;
                                 position66 = null;
                                 distance26 = 0.0;
                                 slot40 = 0;
                                 slot41 = 0;
                                 distance27 = 0.0;
                                 state = null;
                                 slot42 = 0;
                                 distance28 = 0.0;
                                 distance29 = 0.0;
                                 slot43 = 0;
                                 vec = null;
                                 label1780:
                                 if (!(Boolean)this.breakSetting.getValue()) {
                                    if (client.player.isUsingItem()) {
                                       return;
                                    }

                                    if (Blink.isSetting41()) {
                                       return;
                                    }

                                    label1777: {
                                       label1877: {
                                          this.list.clear();
                                          final AntiPhase antiPhase = this;
                                          TargetUtils.createTarget7(this.list, new Predicate() {
                                             @Override
                                             public boolean test(Object tickEntitiesPreEvent) {
                                                return antiPhase.isDistance18((Entity)tickEntitiesPreEvent);
                                             }
                                          }, (TargetPriority)this.sortPriority.getValue(), (Integer)this.maxTargets.getValue());
                                          event728 = this.list.iterator();
                                          if (event728.hasNext()) {
                                             label1773:
                                             while (true) {
                                                event729 = (Entity)event728.next();
                                                if (!(Boolean)this.crawlingSkip.getValue()) {
                                                   break label1877;
                                                }

                                                if (!event729.isCrawling()) {
                                                   if (!(Boolean)this.inAirSkip.getValue()) {
                                                      break label1777;
                                                   }

                                                   if (event729.isOnGround()) {
                                                      if (!(Boolean)this.collideSkip.getValue()) {
                                                         vector44 = 827361856;
                                                         vector46 = -782885237;
                                                         vector45 = 1819682119;
                                                         break label1780;
                                                      }

                                                      if (!CollisionUtils.isBox4(event729, event729.getBoundingBox())
                                                         && this.stopwatchImpl.hasElapsed((Number)this.delay.getValue())) {
                                                         if (!(Boolean)this.scaffolding.getValue()) {
                                                            vector44 = -1808263368;
                                                            vector46 = 846618242;
                                                            vector45 = 1433311613;
                                                            break label1780;
                                                         }

                                                         ClientWorld slot44 = client.world;
                                                         BlockPos pos = event729.getBlockPos();
                                                         if (!slot44.getBlockState(pos).isReplaceable()) {
                                                            vector44 = 138950266;
                                                            vector46 = -1610016001;
                                                            vector45 = 1433311613;
                                                            break label1780;
                                                         }

                                                         event730 = new StackSlotHelper(Items.SCAFFOLDING, (SwapMode)this.swapAction.getValue()).findTargetSlot();
                                                         if (!((StackSlotHelper)event730).isSlotValid()) {
                                                            vector44 = -1808263368;
                                                            vector46 = 846618242;
                                                            vector45 = 1433311613;
                                                            break label1780;
                                                         }

                                                         slot39 = event729.getBlockPos();
                                                         surroundBlock17 = null;
                                                         position65 = PlacementUtils.computePosition3((BlockPos)slot39, 6.0);
                                                         if ((Direction)position65 != null) {
                                                            vector44 = 1609217358;
                                                            vector46 = 699467869;
                                                            vector45 = 1495066387;
                                                            break label1780;
                                                         }

                                                         if ((surroundBlock17 = this.getPosition22(((BlockPos)slot39).down())) == null) {
                                                            vector44 = 830625438;
                                                            vector46 = 1082577447;
                                                            vector45 = 1822751129;
                                                            break label1780;
                                                         }

                                                         slot44 = client.world;
                                                         BlockPos position67 = ((BlockPos)slot39).down();
                                                         if (!(slot44.getBlockState(position67).getBlock() instanceof ScaffoldingBlock)) {
                                                            vector44 = 1783802820;
                                                            vector46 = 149808841;
                                                            vector45 = 1822751129;
                                                            break label1780;
                                                         }

                                                         if (!client.player.isSneaking()) {
                                                            vector44 = -1739953834;
                                                            vector46 = -223642522;
                                                            vector45 = 1495066387;
                                                            break label1780;
                                                         }

                                                         if (!client.player.isSneaking()) {
                                                            vector44 = -1808263368;
                                                            vector46 = 846618242;
                                                            vector45 = 1433311613;
                                                            break label1780;
                                                         }

                                                         if ((surroundBlock17 = this.computePosition37(((BlockPos)slot39).down())) == null) {
                                                            vector44 = 1402522400;
                                                            vector46 = 1751789169;
                                                            vector45 = 1433311613;
                                                            break label1780;
                                                         }

                                                         slot44 = client.world;
                                                         BlockPos position68 = ((BlockPos)slot39).down();
                                                         if (!(slot44.getBlockState(position68).getBlock() instanceof ScaffoldingBlock)) {
                                                            vector44 = 138950266;
                                                            vector46 = -1610016001;
                                                            vector45 = 1433311613;
                                                            break label1780;
                                                         }

                                                         if ((Direction)position65 == null) {
                                                            vector44 = 1142234182;
                                                            vector46 = -187538601;
                                                            vector45 = 1122192923;
                                                            break label1780;
                                                         }

                                                         Vec3d distance30 = ((BlockPos)slot39).offset((Direction)position65).toCenterPos();
                                                         double distance31 = ((Direction)position65).getOpposite().getVector().getX() * 0.5;
                                                         double distance32 = ((Direction)position65).getOpposite().getVector().getZ() * 0.5;
                                                         double distance33 = ((Direction)position65).getOpposite().getVector().getY() * 0.5;
                                                         double slot45 = distance31;
                                                         vec = distance30.add(slot45, distance33, distance32);
                                                         position66 = vec;
                                                         distance26 = client.player.getEyePos().distanceTo(vec);
                                                         if (!(distance26 <= (Double)this.placeRange.getValue())) {
                                                            vector44 = -1808263368;
                                                            vector46 = 846618242;
                                                            vector45 = 1433311613;
                                                            break label1780;
                                                         }

                                                         slot41 = Managers.inventoryTracker.getSelectedSlot();
                                                         ((StackSlotHelper)event730).swapToSlot(slot41);
                                                         slot44 = client.world;
                                                         BlockPos slot46 = ((BlockPos)slot39).down();
                                                         if (!(slot44.getBlockState(slot46).getBlock() instanceof ScaffoldingBlock)) {
                                                            vector44 = 11525808;
                                                            vector46 = -1969107699;
                                                            vector45 = 1569288631;
                                                            break label1780;
                                                         }

                                                         if ((Direction)surroundBlock17 == null) {
                                                            vector44 = 11525808;
                                                            vector46 = -1969107699;
                                                            vector45 = 1569288631;
                                                            break label1780;
                                                         }

                                                         PlacementUtils.placeBlock(
                                                            ((BlockPos)slot39).down(), (Direction)surroundBlock17, Hand.MAIN_HAND, true, (Boolean)this.rotate.getValue()
                                                         );
                                                         ((StackSlotHelper)event730).swapToSlotWithMode(slot41);
                                                         this.stopwatchImpl.resetStopwatch(29432, 5265492, (byte)40);
                                                         if (!(Boolean)this.itemFrame.getValue()) {
                                                            vector44 = 1612201874;
                                                            vector46 = -2000237117;
                                                            vector45 = 1726901711;
                                                            break label1780;
                                                         }

                                                         slot44 = client.world;
                                                         BlockPos slot47 = event729.getBlockPos();
                                                         if (!slot44.isAir(slot47)) {
                                                            vector44 = 1612201874;
                                                            vector46 = -2000237117;
                                                            vector45 = 1726901711;
                                                            break label1780;
                                                         }

                                                         event730 = this.createBox4(new Box(event729.getBlockPos()));
                                                         if ((Boolean)this.always.getValue()) {
                                                            vector44 = 1940485284;
                                                            vector46 = 214450911;
                                                            vector45 = 1969170169;
                                                            break label1780;
                                                         }

                                                         if ((ItemFrameEntity)event730 != null) {
                                                            vector44 = 2003007682;
                                                            vector46 = -1943252217;
                                                            vector45 = 1905601183;
                                                            break label1780;
                                                         }

                                                         slot39 = new StackSlotHelper(new Predicate() {
                                                            @Override
                                                            public boolean test(Object tickEntitiesPreEvent) {
                                                               return AntiPhase.isEntity24((ItemStack)tickEntitiesPreEvent);
                                                            }
                                                         }, (SwapMode)this.swapAction.getValue()).findTargetSlot();
                                                         if (!((StackSlotHelper)slot39).isSlotValid()) {
                                                            vector44 = 2003007682;
                                                            vector46 = -1943252217;
                                                            vector45 = 1905601183;
                                                            break label1780;
                                                         }

                                                         surroundBlock17 = event729.getBlockPos().down();
                                                         Vec3d slot48 = client.player.getEyePos();
                                                         Vec3d slot49 = ((BlockPos)surroundBlock17).toBottomCenterPos().add(0.0, 1.0, 0.0);
                                                         distance27 = slot48.distanceTo(slot49);
                                                         if (!(distance27 <= (Double)this.placeRange.getValue())) {
                                                            vector44 = 749962648;
                                                            vector46 = -993559059;
                                                            vector45 = 1905601183;
                                                            break label1780;
                                                         }

                                                         state = client.world.getBlockState((BlockPos)surroundBlock17);
                                                         if (!PlacementUtils.blockPosDirectionBase.isPosition8((BlockPos)surroundBlock17, Direction.UP)) {
                                                            vector44 = 2003007682;
                                                            vector46 = -1943252217;
                                                            vector45 = 1905601183;
                                                            break label1780;
                                                         }

                                                         if (state.isReplaceable()) {
                                                            vector44 = 749962648;
                                                            vector46 = -993559059;
                                                            vector45 = 1905601183;
                                                            break label1780;
                                                         }

                                                         if (!BlockStateUtils.isPosition34(state, (BlockPos)surroundBlock17)) {
                                                            vector44 = 1419792634;
                                                            vector46 = -1064553343;
                                                            vector45 = 1381368487;
                                                            break label1780;
                                                         }

                                                         if (!client.player.isSneaking()) {
                                                            vector44 = -1329355558;
                                                            vector46 = 1446248860;
                                                            vector45 = 1905601183;
                                                            break label1780;
                                                         }

                                                         slot40 = Managers.inventoryTracker.getSelectedSlot();
                                                         ((StackSlotHelper)slot39).swapToSlot(slot40);
                                                         PlacementUtils.placeBlock((BlockPos)surroundBlock17, Direction.UP, Hand.MAIN_HAND, true, (Boolean)this.rotate.getValue());
                                                         ((StackSlotHelper)slot39).swapToSlotWithMode(slot40);
                                                         this.stopwatchImpl.resetStopwatch(29432, 5265492, (byte)40);
                                                         if (!(Boolean)this.nextMineTarget.getValue()) {
                                                            vector44 = 1612201874;
                                                            vector46 = -2000237117;
                                                            vector45 = 1726901711;
                                                            break label1780;
                                                         }

                                                         if ((ItemFrameEntity)event730 == null) {
                                                            vector44 = 1612201874;
                                                            vector46 = -2000237117;
                                                            vector45 = 1726901711;
                                                            break label1780;
                                                         }

                                                         if (!((ItemFrameEntity)event730).getHeldItemStack().isEmpty()) {
                                                            vector44 = 1003012808;
                                                            vector46 = -1057096919;
                                                            vector45 = 1726901711;
                                                            break label1780;
                                                         }

                                                         slot39 = BoxUtils.createVector22(client.player.getEyePos(), ((ItemFrameEntity)event730).getBoundingBox());
                                                         if (!(client.player.getEyePos().distanceTo((Vec3d)slot39) <= (Double)this.entityRange.getValue())) {
                                                            vector44 = -1481055350;
                                                            vector46 = 1377992912;
                                                            vector45 = 1726901711;
                                                            break label1780;
                                                         }

                                                         surroundBlock17 = new StackSlotHelper(Items.OBSIDIAN, (SwapMode)this.swapAction.getValue()).findTargetSlot();
                                                         if (!((StackSlotHelper)surroundBlock17).isSlotValid()) {
                                                            vector44 = 1612201874;
                                                            vector46 = -2000237117;
                                                            vector45 = 1726901711;
                                                            break label1780;
                                                         }

                                                         slot42 = Managers.inventoryTracker.getSelectedSlot();
                                                         ((StackSlotHelper)surroundBlock17).swapToSlot(slot42);
                                                         if (!(Boolean)this.rotate.getValue()) {
                                                            vector44 = 1298541738;
                                                            vector46 = 172704855;
                                                            vector45 = 1267760887;
                                                            break label1780;
                                                         }

                                                         RotationUtils.getModule10((Vec3d)slot39);
                                                         ClientPlayNetworkHandler network2 = client.getNetworkHandler();
                                                         ItemFrameEntity itemFrameEntity = (ItemFrameEntity)event730;
                                                         boolean isPacket26 = client.player.isSneaking();
                                                         Hand hand = Hand.MAIN_HAND;
                                                         boolean isPacket27 = isPacket26;
                                                         PlayerInteractEntityC2SPacket playerInteractEntityC2SPacket = PlayerInteractEntityC2SPacket.interact(
                                                            (Entity)itemFrameEntity, isPacket27, hand
                                                         );
                                                         network2.sendPacket((Packet)playerInteractEntityC2SPacket);
                                                         ((StackSlotHelper)surroundBlock17).swapToSlotWithMode(slot42);
                                                         if (!(Boolean)this.rotate.getValue()) {
                                                            vector44 = 1230720006;
                                                            vector46 = -1663748867;
                                                            vector45 = 1336745563;
                                                            break label1780;
                                                         }

                                                         RotationUtils.getMovement6();
                                                         this.stopwatchImpl.resetStopwatch(29432, 5265492, (byte)40);
                                                         if (!(Boolean)this.paint.getValue()) {
                                                            vector44 = 165894552;
                                                            vector46 = -1342563595;
                                                            vector45 = 1422259871;
                                                            break label1780;
                                                         }

                                                         slot44 = client.world;
                                                         BlockPos yaw25 = event729.getBlockPos();
                                                         if (!slot44.isAir(yaw25)) {
                                                            vector44 = 1379116226;
                                                            vector46 = 1463365247;
                                                            vector45 = 1422259871;
                                                            break label1780;
                                                         }

                                                         event730 = this.createPosition58(new Box(event729.getBlockPos()));
                                                         if ((PaintingEntity)event730 != null) {
                                                            vector44 = 165894552;
                                                            vector46 = -1342563595;
                                                            vector45 = 1422259871;
                                                            break label1780;
                                                         }

                                                         slot39 = new StackSlotHelper(Items.PAINTING, (SwapMode)this.swapAction.getValue()).findTargetSlot();
                                                         if (!((StackSlotHelper)slot39).isSlotValid()) {
                                                            vector44 = 165894552;
                                                            vector46 = -1342563595;
                                                            vector45 = 1422259871;
                                                            break label1780;
                                                         }

                                                         surroundBlock17 = this.createPosition59(event729.getPos());
                                                         if ((Direction)surroundBlock17 != null) {
                                                            BlockPos slot50 = event729.getBlockPos().offset((Direction)surroundBlock17);
                                                            Vec3d slot51 = client.player.getEyePos();
                                                            Vec3d slot52 = slot50.toCenterPos();
                                                            double slot53 = ((Direction)surroundBlock17).getOpposite().getVector().getX() * 0.5;
                                                            double slot54 = ((Direction)surroundBlock17).getOpposite().getVector().getZ() * 0.5;
                                                            double slot55 = ((Direction)surroundBlock17).getOpposite().getVector().getY() * 0.5;
                                                            double slot56 = slot53;
                                                            Vec3d slot57 = slot52.add(slot56, slot55, slot54);
                                                            if (slot51.distanceTo(slot57) <= (Double)this.placeRange.getValue()) {
                                                               slot40 = Managers.inventoryTracker.getSelectedSlot();
                                                               ((StackSlotHelper)slot39).swapToSlot(slot40);
                                                               PlacementUtils.placeBlock(
                                                                  slot50, ((Direction)surroundBlock17).getOpposite(), Hand.MAIN_HAND, true, (Boolean)this.rotate.getValue()
                                                               );
                                                               ((StackSlotHelper)slot39).swapToSlotWithMode(slot40);
                                                               this.stopwatchImpl.resetStopwatch(29432, 5265492, (byte)40);
                                                            }
                                                            break label1781;
                                                         }

                                                         if (!(Boolean)this.targetMineTarget.getValue()) {
                                                            vector44 = -2075864488;
                                                            vector46 = -903965092;
                                                            vector45 = 1158831133;
                                                            break label1780;
                                                         }

                                                         slot44 = client.world;
                                                         BlockPos mineTarget13 = event729.getBlockPos();
                                                         if (!slot44.isAir(mineTarget13)) {
                                                            vector44 = 1139019328;
                                                            vector46 = 281208391;
                                                            vector45 = 1158831133;
                                                            break label1780;
                                                         }

                                                         if (!(Boolean)this.detectMining.getValue()) {
                                                            vector44 = -2096929176;
                                                            vector46 = -1340706272;
                                                            vector45 = 1112926253;
                                                            break label1780;
                                                         }

                                                         if (Managers.breakManager.isDistance10(event729.getBlockPos())) {
                                                            vector44 = -2075864488;
                                                            vector46 = -903965092;
                                                            vector45 = 1158831133;
                                                            break label1780;
                                                         }

                                                         event730 = new StackSlotHelper(Items.FLINT_AND_STEEL, (SwapMode)this.swapAction.getValue()).findTargetSlot();
                                                         if (!((StackSlotHelper)event730).isSlotValid()) {
                                                            vector44 = 406123290;
                                                            vector46 = 1759629997;
                                                            vector45 = 1158831133;
                                                            break label1780;
                                                         }

                                                         slot39 = event729.getBlockPos().down();
                                                         Vec3d slot58 = client.player.getEyePos();
                                                         Vec3d slot59 = ((BlockPos)slot39).toBottomCenterPos().add(0.0, 1.0, 0.0);
                                                         distance29 = slot58.distanceTo(slot59);
                                                         if (!(distance29 <= (Double)this.placeRange.getValue())) {
                                                            vector44 = 1139019328;
                                                            vector46 = 281208391;
                                                            vector45 = 1158831133;
                                                            break label1780;
                                                         }

                                                         position66 = client.world.getBlockState((BlockPos)slot39);
                                                         if (!PlacementUtils.blockPosDirectionBase.isPosition8((BlockPos)slot39, Direction.UP)) {
                                                            vector44 = 406123290;
                                                            vector46 = 1759629997;
                                                            vector45 = 1158831133;
                                                            break label1780;
                                                         }

                                                         if (((BlockState)position66).isReplaceable()) {
                                                            vector44 = -2075864488;
                                                            vector46 = -903965092;
                                                            vector45 = 1158831133;
                                                            break label1780;
                                                         }

                                                         if (!BlockStateUtils.isPosition34((BlockState)position66, (BlockPos)slot39)) {
                                                            vector44 = 2079914288;
                                                            vector46 = 1846610789;
                                                            vector45 = 2098113389;
                                                            break label1780;
                                                         }

                                                         if (client.player.isSneaking()) {
                                                            slot43 = Managers.inventoryTracker.getSelectedSlot();
                                                            ((StackSlotHelper)event730).swapToSlot(slot43);
                                                            PlacementUtils.placeBlock((BlockPos)slot39, Direction.UP, Hand.MAIN_HAND, true, (Boolean)this.rotate.getValue());
                                                            ((StackSlotHelper)event730).swapToSlotWithMode(slot43);
                                                            this.stopwatchImpl.resetStopwatch(29432, 5265492, (byte)40);
                                                            break label1796;
                                                         }

                                                         if (!(Boolean)this.ladder.getValue()) {
                                                            vector44 = -1755791010;
                                                            vector46 = -1953362184;
                                                            vector45 = 1443778331;
                                                            break label1780;
                                                         }

                                                         event730 = new StackSlotHelper(Items.LADDER, (SwapMode)this.swapAction.getValue()).findTargetSlot();
                                                         if (!((StackSlotHelper)event730).isSlotValid()) {
                                                            vector44 = -1755791010;
                                                            vector46 = -1953362184;
                                                            vector45 = 1443778331;
                                                            break label1780;
                                                         }

                                                         slot44 = client.world;
                                                         BlockPos slot60 = event729.getBlockPos();
                                                         if (!slot44.getBlockState(slot60).isReplaceable()) {
                                                            vector44 = 1358437702;
                                                            vector46 = -782868517;
                                                            vector45 = 1443778331;
                                                            break label1780;
                                                         }

                                                         slot39 = this.createPosition59(event729.getPos());
                                                         if ((Direction)slot39 == null) {
                                                            vector44 = 187228188;
                                                            vector46 = 695028049;
                                                            vector45 = 1443778331;
                                                            break label1780;
                                                         }

                                                         surroundBlock17 = event729.getBlockPos().offset((Direction)slot39);
                                                         Vec3d distance34 = client.player.getEyePos();
                                                         Vec3d distance35 = ((BlockPos)surroundBlock17).toCenterPos();
                                                         double slot61 = ((Direction)slot39).getOpposite().getVector().getX() * 0.5;
                                                         double slot62 = ((Direction)slot39).getOpposite().getVector().getZ() * 0.5;
                                                         double slot63 = ((Direction)slot39).getOpposite().getVector().getY() * 0.5;
                                                         double slot64 = slot61;
                                                         Vec3d slot65 = distance35.add(slot64, slot63, slot62);
                                                         distance27 = distance34.distanceTo(slot65);
                                                         if (distance27 <= (Double)this.placeRange.getValue()) {
                                                            List slot66 = PlacementUtils.surroundBlock7;
                                                            BlockPos slot67 = event729.getBlockPos();
                                                            slot66.add(slot67);
                                                            PlaceEcho.createSetting32().createPosition6(event729.getBlockPos());
                                                            slot43 = Managers.inventoryTracker.getSelectedSlot();
                                                            ((StackSlotHelper)event730).swapToSlot(slot43);
                                                            PlacementUtils.placeBlock(
                                                               (BlockPos)surroundBlock17,
                                                               ((Direction)slot39).getOpposite(),
                                                               Hand.MAIN_HAND,
                                                               true,
                                                               (Boolean)this.rotate.getValue()
                                                            );
                                                            ((StackSlotHelper)event730).swapToSlotWithMode(slot43);
                                                            this.stopwatchImpl.resetStopwatch(29432, 5265492, (byte)40);
                                                            break label1786;
                                                         }

                                                         do {
                                                            if (!event728.hasNext()) {
                                                               break label1773;
                                                            }

                                                            event729 = (Entity)event728.next();
                                                            if (!(Boolean)this.crawlingSkip.getValue()) {
                                                               break label1877;
                                                            }
                                                         } while (event729.isCrawling());

                                                         if ((Boolean)this.inAirSkip.getValue()) {
                                                            if (!event729.isOnGround()) {
                                                               vector45 = 1390806743;
                                                               int entity18 = -110955690
                                                                  + 1560050958 * (479759296 ^ (479759296 | ~479759296))
                                                                  + -405859403 * 479759296
                                                                  + 1256362543 * ((~479759296 | 479759296) & (479759296 ^ 479759296 ^ 479759296 ^ 479759296))
                                                                  + 345264680 * (479759296 & 479759296 ^ ~479759296 ^ ~479759296)
                                                                  + 156693500
                                                                     * (479759296 ^ 479759296 | 479759296 ^ 479759296 | 479759296 & 479759296 & 479759296)
                                                                  + 263021090 * (479759296 | 479759296)
                                                                  + -1602784857 * (~(~479759296) | ~(479759296 | 479759296))
                                                                  + -1879972457 * (~479759296 | ~479759296 | 479759296)
                                                                  + 2102982738 * (479759296 ^ 479759296)
                                                                  + 1654302946 * ((479759296 | 479759296 | 479759296) & ~(479759296 | 479759296))
                                                                  + 1798553046 * 479759296
                                                                  + -597621955 * ((479759296 & 479759296 ^ ~479759296) & (479759296 | 479759296));
                                                               vector44 = 2044912466
                                                                  + -2110030440 * 479759296
                                                                  + -1379852682 * (~(479759296 & 479759296) & 479759296)
                                                                  + 274650003 * ~(479759296 & (entity18 | 479759296))
                                                                  + 1382682494 * ((~479759296 | 479759296) & (~entity18 ^ 479759296))
                                                                  + 625969152 * (entity18 & (~479759296 ^ entity18 & 479759296))
                                                                  + -819826205 * ~(entity18 | entity18)
                                                                  + -222162564 * (~479759296 & 479759296 | 479759296 & entity18 ^ (479759296 | 479759296))
                                                                  + 1307439742 * (479759296 & 479759296 ^ 479759296 | ~entity18 & ~479759296)
                                                                  + -1941158461 * entity18
                                                                  + -1001997948 * ((~479759296 | 479759296 ^ 479759296) & ~479759296)
                                                                  + -870970874 * (~479759296 & (entity18 | entity18) ^ ~(479759296 & entity18))
                                                                  + -1980452829 * entity18;
                                                               vector46 = 0;
                                                            } else {
                                                               vector44 = 1934132680;
                                                               vector46 = 40298603;
                                                               vector45 = 1975441301;
                                                            }
                                                            break label1780;
                                                         }
                                                         break label1777;
                                                      }
                                                   }
                                                }

                                                if (!event728.hasNext()) {
                                                   return;
                                                }
                                             }
                                          }

                                          vector44 = 1696831830;
                                          vector46 = 498552527;
                                          vector45 = 1674955531;
                                          break label1780;
                                       }

                                       vector44 = 1790483048;
                                       vector46 = -1374892689;
                                       vector45 = 1817102389;
                                       break label1780;
                                    }

                                    vector44 = -1259841072;
                                    vector46 = -662528888;
                                    vector45 = 1975441301;
                                 } else {
                                    vector44 = -1793945386;
                                    vector46 = -1228836698;
                                    vector45 = 1413750419;
                                 }

                                 label1651:
                                 while (true) {
                                    int position69 = vector45;
                                    if (vector46 == 0) {
                                       vector45 *= 1307288573;
                                    }

                                    label1818: {
                                       switch (vector44 ^ position69) {
                                          case -2108790861:
                                             BlockPos position70 = (BlockPos)surroundBlock17;
                                             state = client.world.getBlockState(position70);
                                             int position71 = vector45 * 138965641;
                                             vector44 = -1482308660;
                                             vector46 = -1644580840;
                                             vector45 = position71;
                                             continue;
                                          case -2102650877:
                                             PlaceEcho.createSetting32().createPosition6(event729.getBlockPos());
                                             int position72 = vector45 * 1429124717;
                                             vector44 = 1801064930;
                                             vector46 = -1088069415;
                                             vector45 = position72;
                                             continue;
                                          case -2075201669:
                                             if (!(Boolean)this.targetMineTarget.getValue()) {
                                                break label1796;
                                             }

                                             int slot68 = vector45 * -1298671571;
                                             vector44 = 1689810042;
                                             vector46 = 1494870569;
                                             vector45 = slot68;
                                             continue;
                                          case -1932623785:
                                             ((StackSlotHelper)slot39).swapToSlotWithMode(slot40);
                                             int slot69 = vector45 * -1632552397;
                                             vector44 = 1109113650;
                                             vector46 = -1776771649;
                                             vector45 = slot69;
                                             continue;
                                          case -1799682297:
                                             Vec3d slot70 = client.player.getEyePos();
                                             Vec3d slot71 = ((BlockPos)surroundBlock17).toBottomCenterPos().add(0.0, 1.0, 0.0);
                                             distance27 = slot70.distanceTo(slot71);
                                             int slot72 = vector45 * -482101875;
                                             vector44 = 1554737874;
                                             vector46 = -1012557905;
                                             vector45 = slot72;
                                             continue;
                                          case -1789406901:
                                             event728 = this.list.iterator();
                                             int distance36 = vector45 * 180435857;
                                             vector44 = 1410356362;
                                             vector46 = 1178655027;
                                             vector45 = distance36;
                                             continue;
                                          case -1772715869:
                                             if (!(Boolean)this.itemFrame.getValue()) {
                                                break label1902;
                                             }

                                             int slot73 = vector45 * 517245073;
                                             vector44 = 796058526;
                                             vector46 = -590022237;
                                             vector45 = slot73;
                                             continue;
                                          case -1734542079:
                                             if (!((StackSlotHelper)slot39).isSlotValid()) {
                                                break label1651;
                                             }

                                             int slot74 = vector45 * 559025325;
                                             vector44 = 1177789214;
                                             vector46 = -912216187;
                                             vector45 = slot74;
                                             continue;
                                          case -1720919175:
                                             PlacementUtils.placeBlock(((BlockPos)slot39).down(), (Direction)surroundBlock17, Hand.MAIN_HAND, true, (Boolean)this.rotate.getValue());
                                             ((StackSlotHelper)event730).swapToSlotWithMode(slot41);
                                             this.stopwatchImpl.resetStopwatch(29432, 5265492, (byte)40);
                                             break;
                                          case -1719643585:
                                             if (!(Boolean)this.rotate.getValue()) {
                                                this.stopwatchImpl.resetStopwatch(29432, 5265492, (byte)40);
                                                break label1902;
                                             }

                                             int slot75 = vector45 * 1508411015;
                                             vector44 = 1496543544;
                                             vector46 = -1900557311;
                                             vector45 = slot75;
                                             continue;
                                          case -1637889237:
                                             if ((Direction)surroundBlock17 == null) {
                                                break label1651;
                                             }

                                             int slot76 = vector45 * -654285521;
                                             vector44 = 1627665858;
                                             vector46 = -1593015329;
                                             vector45 = slot76;
                                             continue;
                                          case -1636363005:
                                             ((StackSlotHelper)event730).swapToSlotWithMode(slot43);
                                             int slot77 = vector45 * -682896399;
                                             vector44 = 21174810;
                                             vector46 = -2105202029;
                                             vector45 = slot77;
                                             continue;
                                          case -1629211207:
                                             ((StackSlotHelper)event730).swapToSlot(slot43);
                                             int slot78 = vector45 * -755501845;
                                             vector44 = 814454660;
                                             vector46 = -1055339929;
                                             vector45 = slot78;
                                             continue;
                                          case -1628581279:
                                             ((StackSlotHelper)event730).swapToSlotWithMode(slot41);
                                             int event731 = vector45 * 2120964853;
                                             vector44 = -1305740176;
                                             vector46 = 526475638;
                                             vector45 = event731;
                                             continue;
                                          case -1536076723:
                                             final AntiPhase antiPhase2 = this;
                                             TargetUtils.createTarget7(this.list, new Predicate() {
                                                @Override
                                                public boolean test(Object tickEntitiesPreEvent) {
                                                   return antiPhase2.isDistance18((Entity)tickEntitiesPreEvent);
                                                }
                                             }, (TargetPriority)this.sortPriority.getValue(), (Integer)this.maxTargets.getValue());
                                             int event732 = vector45 * 1976974917;
                                             vector44 = -1568913162;
                                             vector46 = -416472920;
                                             vector45 = event732;
                                             continue;
                                          case -1389091609:
                                             this.stopwatchImpl.resetStopwatch(29432, 5265492, (byte)40);
                                             int event733 = vector45 * 2065773981;
                                             vector44 = -1808263368;
                                             vector46 = 846618242;
                                             vector45 = event733;
                                             continue;
                                          case -1339721679:
                                             ClientWorld world2 = client.world;
                                             BlockPos mineTarget14 = event729.getBlockPos();
                                             if (!world2.isAir(mineTarget14)) {
                                                break label1796;
                                             }

                                             if (!(Boolean)this.detectMining.getValue()) {
                                                break label2002;
                                             }

                                             if (Managers.breakManager.isDistance10(event729.getBlockPos())) {
                                                break label1796;
                                             }

                                             int mineTarget15 = vector45 * -1739957209;
                                             vector44 = -2096929176;
                                             vector46 = -1340706272;
                                             vector45 = mineTarget15;
                                             continue;
                                          case -1336338501:
                                             PlacementUtils.getPosition2((BlockPos)slot39, Hand.MAIN_HAND, (Boolean)this.rotate.getValue());
                                             int position73 = vector45 * -562955953;
                                             vector44 = 791867282;
                                             vector46 = -1974935067;
                                             vector45 = position73;
                                             continue;
                                          case -1327853933:
                                             ClientWorld world3 = client.world;
                                             BlockPos position74 = event729.getBlockPos();
                                             if (!world3.isAir(position74)) {
                                                break label1651;
                                             }

                                             int position75 = vector45 * -1835358639;
                                             vector44 = 2045004040;
                                             vector46 = 1830219721;
                                             vector45 = position75;
                                             continue;
                                          case -1303116401:
                                             ClientWorld world4 = client.world;
                                             BlockPos position76 = event729.getBlockPos();
                                             if (world4.getBlockState(position76).isReplaceable()) {
                                                int position77 = vector45 * -1883222213;
                                                vector44 = -1200484098;
                                                vector46 = -42357616;
                                                vector45 = position77;
                                                continue;
                                             }
                                             break;
                                          case -1275827209:
                                             if (!event728.hasNext()) {
                                                return;
                                             }

                                             event729 = (Entity)event728.next();
                                             int slot79 = vector45 * -737905167;
                                             vector44 = 424038092;
                                             vector46 = 1759708655;
                                             vector45 = slot79;
                                             continue;
                                          case -1267886681:
                                             slot43 = Managers.inventoryTracker.getSelectedSlot();
                                             int slot80 = vector45 * -1714741211;
                                             vector44 = 1912225248;
                                             vector46 = 1318776351;
                                             vector45 = slot80;
                                             continue;
                                          case -1190951471:
                                             if (!(distance27 <= (Double)this.placeRange.getValue())) {
                                                break label1786;
                                             }

                                             int nextRange = vector45 * -1763821153;
                                             vector44 = 2114554342;
                                             vector46 = 2086053821;
                                             vector45 = nextRange;
                                             continue;
                                          case -1186053789:
                                             event730 = this.createPosition58(new Box(event729.getBlockPos()));
                                             int position78 = vector45 * -2025916073;
                                             vector44 = 179775568;
                                             vector46 = -2006504997;
                                             vector45 = position78;
                                             continue;
                                          case -1177420649:
                                             this.stopwatchImpl.resetStopwatch(29432, 5265492, (byte)40);
                                             int position79 = vector45 * 1364107349;
                                             vector44 = 1139019328;
                                             vector46 = 281208391;
                                             vector45 = position79;
                                             continue;
                                          case -1131950699:
                                             if ((PaintingEntity)event730 != null) {
                                                break label1651;
                                             }

                                             int entity19 = vector45 * -197824591;
                                             vector44 = -1846306354;
                                             vector46 = -537198112;
                                             vector45 = entity19;
                                             continue;
                                          case -1051292091:
                                             int entity20 = -110955690
                                                + 1560050958 * (vector46 ^ (vector46 | ~vector46))
                                                + -405859403 * vector46
                                                + 1256362543 * ((~vector46 | vector46) & (vector46 ^ vector46 ^ vector46 ^ vector46))
                                                + 345264680 * (vector46 & vector46 ^ ~vector46 ^ ~vector46)
                                                + 156693500 * (vector46 ^ vector46 | vector46 ^ vector46 | vector46 & vector46 & vector46)
                                                + 263021090 * (vector46 | vector46)
                                                + -1602784857 * (~(~vector46) | ~(vector46 | vector46))
                                                + -1879972457 * (~vector46 | ~vector46 | vector46)
                                                + 2102982738 * (vector46 ^ vector46)
                                                + 1654302946 * ((vector46 | vector46 | vector46) & ~(vector46 | vector46))
                                                + 1798553046 * vector46
                                                + -597621955 * ((vector46 & vector46 ^ ~vector46) & (vector46 | vector46));
                                             vector44 = 2044912466
                                                + -2110030440 * vector46
                                                + -1379852682 * (~(vector46 & vector46) & vector46)
                                                + 274650003 * ~(vector46 & (entity20 | vector46))
                                                + 1382682494 * ((~vector46 | vector46) & (~entity20 ^ vector46))
                                                + 625969152 * (entity20 & (~vector46 ^ entity20 & vector46))
                                                + -819826205 * ~(entity20 | entity20)
                                                + -222162564 * (~vector46 & vector46 | vector46 & entity20 ^ (vector46 | vector46))
                                                + 1307439742 * (vector46 & vector46 ^ vector46 | ~entity20 & ~vector46)
                                                + -1941158461 * entity20
                                                + -1001997948 * ((~vector46 | vector46 ^ vector46) & ~vector46)
                                                + -870970874 * (~vector46 & (entity20 | entity20) ^ ~(vector46 & entity20))
                                                + -1980452829 * entity20;
                                             vector46 = 0;
                                             continue;
                                          case -987109385:
                                             if (!((StackSlotHelper)slot39).isSlotValid()) {
                                                break label1785;
                                             }

                                             int slot81 = vector45 * 1715665533;
                                             vector44 = 1355589024;
                                             vector46 = -1921881945;
                                             vector45 = slot81;
                                             continue;
                                          case -983427585:
                                             if (!(Boolean)this.paint.getValue()) {
                                                break label1651;
                                             }

                                             int timestamp17 = vector45 * 539737491;
                                             vector44 = 696933998;
                                             vector46 = -1547176733;
                                             vector45 = timestamp17;
                                             continue;
                                          case -983097025:
                                          case -389708503:
                                          case 471180627:
                                          case 1026427659:
                                             break label1786;
                                          case -981105393:
                                             this.stopwatchImpl.resetStopwatch(29432, 5265492, (byte)40);
                                             int position80 = vector45 * -1769315515;
                                             vector44 = 1358437702;
                                             vector46 = -782868517;
                                             vector45 = position80;
                                             continue;
                                          case -978504193:
                                             ClientWorld world5 = client.world;
                                             BlockPos slot82 = ((BlockPos)slot39).down();
                                             if (world5.getBlockState(slot82).getBlock() instanceof ScaffoldingBlock && (Direction)surroundBlock17 != null) {
                                                int slot83 = vector45 * 1777874681;
                                                vector44 = 1323786892;
                                                vector46 = 1446271163;
                                                vector45 = slot83;
                                                continue;
                                             }

                                             PlacementUtils.getPosition2((BlockPos)slot39, Hand.MAIN_HAND, (Boolean)this.rotate.getValue());
                                             ((StackSlotHelper)event730).swapToSlotWithMode(slot41);
                                             this.stopwatchImpl.resetStopwatch(29432, 5265492, (byte)40);
                                             break;
                                          case -915143973:
                                             ((StackSlotHelper)surroundBlock17).swapToSlotWithMode(slot42);
                                             int slot84 = vector45 * 668672203;
                                             vector44 = 1825113394;
                                             vector46 = 955597539;
                                             vector45 = slot84;
                                             continue;
                                          case -813411851:
                                             PlacementUtils.placeBlock((BlockPos)slot39, Direction.UP, Hand.MAIN_HAND, true, (Boolean)this.rotate.getValue());
                                             int slot85 = vector45 * -816037353;
                                             vector44 = 932252086;
                                             vector46 = 1941012651;
                                             vector45 = slot85;
                                             continue;
                                          case -807175911:
                                             List position81 = PlacementUtils.surroundBlock7;
                                             BlockPos position82 = event729.getBlockPos();
                                             position81.add(position82);
                                             int position83 = vector45 * 771088409;
                                             vector44 = 995885872;
                                             vector46 = -2086158555;
                                             vector45 = position83;
                                             continue;
                                          case -712556085:
                                             this.stopwatchImpl.resetStopwatch(29432, 5265492, (byte)40);
                                             int position84 = vector45 * -2084407451;
                                             vector44 = 165894552;
                                             vector46 = -1342563595;
                                             vector45 = position84;
                                             continue;
                                          case -689906573:
                                             if (!(Boolean)this.nextMineTarget.getValue()
                                                || (ItemFrameEntity)event730 == null
                                                || !((ItemFrameEntity)event730).getHeldItemStack().isEmpty()) {
                                                break label1902;
                                             }

                                             int slot86 = vector45 * -965620675;
                                             vector44 = -2105715182;
                                             vector46 = -790365890;
                                             vector45 = slot86;
                                             continue;
                                          case -677090951:
                                             slot42 = Managers.inventoryTracker.getSelectedSlot();
                                             int slot87 = vector45 * -1497113287;
                                             vector44 = 191192342;
                                             vector46 = 272761737;
                                             vector45 = slot87;
                                             continue;
                                          case -667807431:
                                             this.stopwatchImpl.resetStopwatch(29432, 5265492, (byte)40);
                                             int slot88 = vector45 * 1313575201;
                                             vector44 = 1612201874;
                                             vector46 = -2000237117;
                                             vector45 = slot88;
                                             continue;
                                          case -620837303:
                                             slot39 = event729.getBlockPos();
                                             int position85 = vector45 * -628947377;
                                             vector44 = 202896386;
                                             vector46 = -1058171851;
                                             vector45 = position85;
                                             continue;
                                          case -451366687:
                                             if (!(Boolean)this.inAirSkip.getValue() || event729.isOnGround()) {
                                                break label1876;
                                             }

                                             int position86 = vector45 * -1421058503;
                                             vector44 = -1337018148;
                                             vector46 = -1988855242;
                                             vector45 = position86;
                                             continue;
                                          case -397053779:
                                             PlacementUtils.placeBlock(
                                                (BlockPos)position65, ((Direction)surroundBlock17).getOpposite(), Hand.MAIN_HAND, true, (Boolean)this.rotate.getValue()
                                             );
                                             int position87 = vector45 * 1290608725;
                                             vector44 = -1734792964;
                                             vector46 = 11096466;
                                             vector45 = position87;
                                             continue;
                                          case -385084843:
                                             this.stopwatchImpl.resetStopwatch(29432, 5265492, (byte)40);
                                             int slot89 = vector45 * 80961813;
                                             vector44 = -1329355558;
                                             vector46 = 1446248860;
                                             vector45 = slot89;
                                             continue;
                                          case -371713757:
                                             slot40 = Managers.inventoryTracker.getSelectedSlot();
                                             int slot90 = vector45 * -1068721377;
                                             vector44 = 509065130;
                                             vector46 = -1183266855;
                                             vector45 = slot90;
                                             continue;
                                          case -343509777:
                                             PlacementUtils.placeBlock(
                                                (BlockPos)surroundBlock17, ((Direction)slot39).getOpposite(), Hand.MAIN_HAND, true, (Boolean)this.rotate.getValue()
                                             );
                                             int slot91 = vector45 * 1248073015;
                                             vector44 = 1231883484;
                                             vector46 = -704171189;
                                             vector45 = slot91;
                                             continue;
                                          case -320909933:
                                             if (!PlacementUtils.blockPosDirectionBase.isPosition8((BlockPos)slot39, Direction.UP) || ((BlockState)position66).isReplaceable()
                                                )
                                              {
                                                break label1796;
                                             }

                                             if (!BlockStateUtils.isPosition34((BlockState)position66, (BlockPos)slot39)) {
                                                slot43 = Managers.inventoryTracker.getSelectedSlot();
                                                ((StackSlotHelper)event730).swapToSlot(slot43);
                                                PlacementUtils.placeBlock((BlockPos)slot39, Direction.UP, Hand.MAIN_HAND, true, (Boolean)this.rotate.getValue());
                                                ((StackSlotHelper)event730).swapToSlotWithMode(slot43);
                                                this.stopwatchImpl.resetStopwatch(29432, 5265492, (byte)40);
                                                break label1796;
                                             }

                                             if (!client.player.isSneaking()) {
                                                break label1796;
                                             }

                                             int slot92 = vector45 * 524265653;
                                             vector44 = -1135074008;
                                             vector46 = 877361534;
                                             vector45 = slot92;
                                             continue;
                                          case -315541981:
                                             ClientWorld world6 = client.world;
                                             BlockPos position88 = event729.getBlockPos();
                                             if (!world6.isAir(position88)) {
                                                break label1902;
                                             }

                                             int position89 = vector45 * -2105750793;
                                             vector44 = 2032182654;
                                             vector46 = -971677791;
                                             vector45 = position89;
                                             continue;
                                          case -268096399:
                                             surroundBlock17 = event729.getBlockPos().down();
                                             int position90 = vector45 * 1986714799;
                                             vector44 = 2037744762;
                                             vector46 = 812348723;
                                             vector45 = position90;
                                             continue;
                                          case -223493087:
                                             surroundBlock17 = null;
                                             int yaw26 = vector45 * -704845647;
                                             vector44 = 2101789436;
                                             vector46 = 774429783;
                                             vector45 = yaw26;
                                             continue;
                                          case -164080501:
                                             RotationUtils.getMovement6();
                                             int slot93 = vector45 * -820312981;
                                             vector44 = -1896116194;
                                             vector46 = 1175398406;
                                             vector45 = slot93;
                                             continue;
                                          case -109546387:
                                             ((StackSlotHelper)slot39).swapToSlot(slot40);
                                             int slot94 = vector45 * 850517953;
                                             vector44 = 1081915876;
                                             vector46 = 1972743983;
                                             vector45 = slot94;
                                             continue;
                                          case -45036959:
                                             ((StackSlotHelper)slot39).swapToSlotWithMode(slot40);
                                             int slot95 = vector45 * 1530370035;
                                             vector44 = -1923580646;
                                             vector46 = 1353390014;
                                             vector45 = slot95;
                                             continue;
                                          case -40816427:
                                             break label1997;
                                          case 78415565:
                                             slot41 = Managers.inventoryTracker.getSelectedSlot();
                                             int slot96 = vector45 * -680029311;
                                             vector44 = -1510354738;
                                             vector46 = -709591666;
                                             vector45 = slot96;
                                             continue;
                                          case 78692993:
                                             ((StackSlotHelper)surroundBlock17).swapToSlot(slot42);
                                             int slot97 = vector45 * -1749195807;
                                             vector44 = 1705720432;
                                             vector46 = -342369887;
                                             vector45 = slot97;
                                             continue;
                                          case 97895241:
                                             if (!((StackSlotHelper)surroundBlock17).isSlotValid()) {
                                                break label1902;
                                             }

                                             int slot98 = vector45 * 629091065;
                                             vector44 = 275793354;
                                             vector46 = -666636123;
                                             vector45 = slot98;
                                             continue;
                                          case 112364059:
                                             if (!(distance27 <= (Double)this.placeRange.getValue())) {
                                                break label1785;
                                             }

                                             int prevRange = vector45 * -310317641;
                                             vector44 = 972734290;
                                             vector46 = -2048656137;
                                             vector45 = prevRange;
                                             continue;
                                          case 116806237:
                                             int currentRange = -1531429432
                                                + -476030923 * (~vector46 | (vector46 | vector46) ^ (vector46 | vector46))
                                                + 257115103 * ~(vector46 & vector46 ^ vector46 & vector46)
                                                + -1678239606 * (vector46 & vector46 & ~vector46 ^ vector46 ^ vector46 ^ vector46 & vector46)
                                                + -1292879936 * ((vector46 | vector46) & (vector46 ^ vector46) & vector46)
                                                + 150154700 * (vector46 | vector46 | vector46)
                                                + -1521088941 * (vector46 ^ (vector46 | vector46) ^ (vector46 | vector46))
                                                + 1602781680 * vector46
                                                + -1425890974 * ((vector46 ^ vector46) & ~vector46 | (vector46 ^ vector46) & vector46 & vector46)
                                                + -1472617301 * ~(vector46 & vector46 & vector46 & vector46)
                                                + -1440316942 * ~(~(vector46 | vector46))
                                                + -1740341179 * ~(vector46 ^ vector46 | vector46 | vector46)
                                                + -802280294 * vector46;
                                             vector44 = 1354206006
                                                + 631200659 * currentRange
                                                + 269180012 * vector46
                                                + 635866637 * (~(vector46 ^ vector46) & ~(vector46 | vector46))
                                                + 1083830940 * (~vector46 & (vector46 ^ ~vector46))
                                                + 945389706 * vector46
                                                + 558537599 * (~vector46 | ~currentRange | currentRange)
                                                + 2046500860 * currentRange
                                                + 1417138647 * ~(vector46 ^ currentRange | ~vector46)
                                                + 1184147984 * (vector46 ^ currentRange)
                                                + 951157319 * ~((vector46 | vector46) ^ vector46 & currentRange)
                                                + 272137195 * vector46
                                                + -433117794 * ~currentRange;
                                             vector46 = 0;
                                             continue;
                                          case 130919853:
                                             event730 = new StackSlotHelper(Items.FLINT_AND_STEEL, (SwapMode)this.swapAction.getValue()).findTargetSlot();
                                             int slot99 = vector45 * 1946367679;
                                             vector44 = 1698125594;
                                             vector46 = -580794597;
                                             vector45 = slot99;
                                             continue;
                                          case 159387081:
                                             slot40 = Managers.inventoryTracker.getSelectedSlot();
                                             int slot100 = vector45 * 1815885111;
                                             vector44 = 1918887680;
                                             vector46 = -743592287;
                                             vector45 = slot100;
                                             continue;
                                          case 182847649:
                                             ClientWorld world7 = client.world;
                                             BlockPos slot101 = event729.getBlockPos();
                                             if (!world7.getBlockState(slot101).isReplaceable()) {
                                                break label1786;
                                             }

                                             int yaw27 = vector45 * -1149885731;
                                             vector44 = 1376256060;
                                             vector46 = 170362829;
                                             vector45 = yaw27;
                                             continue;
                                          case 189630563:
                                             RotationUtils.getModule10((Vec3d)slot39);
                                             int yaw28 = vector45 * 2002861269;
                                             vector44 = 1298541738;
                                             vector46 = 172704855;
                                             vector45 = yaw28;
                                             continue;
                                          case 216105581:
                                             Vec3d yaw29 = client.player.getEyePos();
                                             Vec3d yaw30 = (Vec3d)position66;
                                             distance26 = yaw29.distanceTo(yaw30);
                                             int yaw31 = vector45 * 1142519097;
                                             vector44 = 472017478;
                                             vector46 = 366240855;
                                             vector45 = yaw31;
                                             continue;
                                          case 313349777:
                                             if (Blink.isSetting41()) {
                                                return;
                                             }

                                             vector44 = 1794275278;
                                             vector46 = 294766263;
                                             vector45 = 1812211091;
                                             continue;
                                          case 365076729:
                                             slot43 = Managers.inventoryTracker.getSelectedSlot();
                                             int slot102 = vector45 * -1498977637;
                                             vector44 = -1074140588;
                                             vector46 = -1057325260;
                                             vector45 = slot102;
                                             continue;
                                          case 392284679:
                                             if (distance26 <= (Double)this.placeRange.getValue()) {
                                                int slot103 = vector45 * -379273037;
                                                vector44 = -1201919774;
                                                vector46 = 2013550366;
                                                vector45 = slot103;
                                                continue;
                                             }
                                             break;
                                          case 497328603:
                                             BlockPos lastRange = event729.getBlockPos();
                                             Direction direction = (Direction)surroundBlock17;
                                             position65 = lastRange.offset(direction);
                                             int position91 = vector45 * 1631443633;
                                             vector44 = -1436453514;
                                             vector46 = -906321560;
                                             vector45 = position91;
                                             continue;
                                          case 512236973:
                                             event730 = this.createBox4(new Box(event729.getBlockPos()));
                                             int slot104 = vector45 * 1794537361;
                                             vector44 = 568509312;
                                             vector46 = 476278957;
                                             vector45 = slot104;
                                             continue;
                                          case 517359673:
                                             ((StackSlotHelper)event730).swapToSlotWithMode(slot43);
                                             int slot105 = vector45 * 289379367;
                                             vector44 = 1675844950;
                                             vector46 = -2017280481;
                                             vector45 = slot105;
                                             continue;
                                          case 574057257:
                                             surroundBlock17 = this.createPosition59(event729.getPos());
                                             int slot106 = vector45 * -1233161341;
                                             vector44 = -1524197536;
                                             vector46 = -75503950;
                                             vector45 = slot106;
                                             continue;
                                          case 601255723:
                                             if (!(Boolean)this.always.getValue()) {
                                                if ((ItemFrameEntity)event730 != null) {
                                                   break label1785;
                                                }

                                                int entity21 = vector45 * -1691432661;
                                                vector44 = 1940485284;
                                                vector46 = 214450911;
                                                vector45 = entity21;
                                                continue;
                                             }
                                             break label1818;
                                          case 662701219:
                                             if (!(Boolean)this.rotate.getValue()) {
                                                ClientPlayNetworkHandler network3 = client.getNetworkHandler();
                                                ItemFrameEntity itemFrameEntity2 = (ItemFrameEntity)event730;
                                                boolean isPacket28 = client.player.isSneaking();
                                                Hand packet80 = Hand.MAIN_HAND;
                                                boolean isPacket29 = isPacket28;
                                                PlayerInteractEntityC2SPacket playerInteractEntityC2SPacket2 = PlayerInteractEntityC2SPacket.interact((Entity)itemFrameEntity2, isPacket29, packet80);
                                                network3.sendPacket((Packet)playerInteractEntityC2SPacket2);
                                                ((StackSlotHelper)surroundBlock17).swapToSlotWithMode(slot42);
                                                if ((Boolean)this.rotate.getValue()) {
                                                   RotationUtils.getMovement6();
                                                }

                                                this.stopwatchImpl.resetStopwatch(29432, 5265492, (byte)40);
                                                break label1902;
                                             }

                                             int packet81 = vector45 * 1034434415;
                                             vector44 = 1620654634;
                                             vector46 = -1303288785;
                                             vector45 = packet81;
                                             continue;
                                          case 731079275:
                                             BlockPos position92 = event729.getBlockPos();
                                             Direction position93 = (Direction)slot39;
                                             surroundBlock17 = position92.offset(position93);
                                             int position94 = vector45 * -1916726581;
                                             vector44 = -1308429512;
                                             vector46 = -1623089920;
                                             vector45 = position94;
                                             continue;
                                          case 758982429:
                                             Vec3d distance37 = client.player.getEyePos();
                                             Vec3d distance38 = ((BlockPos)surroundBlock17).toCenterPos();
                                             double distance39 = ((Direction)slot39).getOpposite().getVector().getX() * 0.5;
                                             double setting264 = ((Direction)slot39).getOpposite().getVector().getZ() * 0.5;
                                             double setting265 = ((Direction)slot39).getOpposite().getVector().getY() * 0.5;
                                             double setting266 = distance39;
                                             Vec3d setting267 = distance38.add(setting266, setting265, setting264);
                                             distance27 = distance37.distanceTo(setting267);
                                             int setting268 = vector45 * 1736950529;
                                             vector44 = 133912974;
                                             vector46 = -2135965631;
                                             vector45 = setting268;
                                             continue;
                                          case 772439593:
                                             if (!(Boolean)this.breakSetting.getValue()) {
                                                if (client.player.isUsingItem()) {
                                                   return;
                                                }

                                                vector44 = 1387416782;
                                                vector46 = -308544483;
                                                vector45 = 1413750419;
                                             } else {
                                                vector44 = -1793945386;
                                                vector46 = -1228836698;
                                                vector45 = 1413750419;
                                             }
                                             continue;
                                          case 905086543:
                                             if (!((StackSlotHelper)event730).isSlotValid()) {
                                                break label1796;
                                             }

                                             int slot107 = vector45 * 68400015;
                                             vector44 = 1543647064;
                                             vector46 = -870537001;
                                             vector45 = slot107;
                                             continue;
                                          case 936158355:
                                             if (!(distance28 <= (Double)this.placeRange.getValue())) {
                                                break label1651;
                                             }

                                             int slot108 = vector45 * -1342435069;
                                             vector44 = -1844651478;
                                             vector46 = 992504828;
                                             vector45 = slot108;
                                             continue;
                                          case 945695955:
                                             ((StackSlotHelper)slot39).swapToSlot(slot40);
                                             int slot109 = vector45 * 1745265215;
                                             vector44 = -1093896686;
                                             vector46 = -1360751494;
                                             vector45 = slot109;
                                             continue;
                                          case 960678625:
                                             if (!PlacementUtils.blockPosDirectionBase.isPosition8((BlockPos)surroundBlock17, Direction.UP) || state.isReplaceable()) {
                                                break label1785;
                                             }

                                             if (!BlockStateUtils.isPosition34(state, (BlockPos)surroundBlock17)) {
                                                slot40 = Managers.inventoryTracker.getSelectedSlot();
                                                ((StackSlotHelper)slot39).swapToSlot(slot40);
                                                PlacementUtils.placeBlock((BlockPos)surroundBlock17, Direction.UP, Hand.MAIN_HAND, true, (Boolean)this.rotate.getValue());
                                                ((StackSlotHelper)slot39).swapToSlotWithMode(slot40);
                                                this.stopwatchImpl.resetStopwatch(29432, 5265492, (byte)40);
                                                break label1785;
                                             }

                                             if (!client.player.isSneaking()) {
                                                break label1785;
                                             }

                                             int slot110 = vector45 * -306515173;
                                             vector44 = -1828680478;
                                             vector46 = -1714149358;
                                             vector45 = slot110;
                                             continue;
                                          case 986135667:
                                             if (!((StackSlotHelper)event730).isSlotValid()) {
                                                break label1786;
                                             }

                                             int slot111 = vector45 * -1725267509;
                                             vector44 = -1740183940;
                                             vector46 = -2118871224;
                                             vector45 = slot111;
                                             continue;
                                          case 1033037369:
                                             slot39 = event729.getBlockPos().down();
                                             int slot112 = vector45 * -516827873;
                                             vector44 = -1882527638;
                                             vector46 = -1160515830;
                                             vector45 = slot112;
                                             continue;
                                          case 1129931857:
                                             ((StackSlotHelper)event730).swapToSlot(slot41);
                                             int slot113 = vector45 * -898878125;
                                             vector44 = 901789386;
                                             vector46 = -902133973;
                                             vector45 = slot113;
                                             continue;
                                          case 1293410507:
                                             slot39 = new StackSlotHelper(Items.PAINTING, (SwapMode)this.swapAction.getValue()).findTargetSlot();
                                             int slot114 = vector45 * 1824148165;
                                             vector44 = 63436572;
                                             vector46 = -1513320957;
                                             vector45 = slot114;
                                             continue;
                                          case 1317158321:
                                             if (!(Boolean)this.ladder.getValue()) {
                                                break label1786;
                                             }

                                             int position95 = vector45 * 1819601847;
                                             vector44 = 1036241864;
                                             vector46 = 1062958751;
                                             vector45 = position95;
                                             continue;
                                          case 1326684335:
                                             if (client.player.isSneaking() && (surroundBlock17 = this.computePosition37(((BlockPos)slot39).down())) != null) {
                                                ClientWorld world8 = client.world;
                                                BlockPos position96 = ((BlockPos)slot39).down();
                                                if (world8.getBlockState(position96).getBlock() instanceof ScaffoldingBlock) {
                                                   int position97 = vector45 * -567564761;
                                                   vector44 = -1739953834;
                                                   vector46 = -223642522;
                                                   vector45 = position97;
                                                   continue;
                                                }
                                             }
                                             break;
                                          case 1341312805:
                                             if ((Boolean)this.crawlingSkip.getValue() && event729.isCrawling()) {
                                                int entity22 = vector45 * 913389009;
                                                vector44 = 1957421202;
                                                vector46 = 2087235587;
                                                vector45 = entity22;
                                                continue;
                                             }

                                             if ((Boolean)this.inAirSkip.getValue() && !event729.isOnGround()) {
                                                break label1786;
                                             }
                                             break label1876;
                                          case 1365023633:
                                             PlacementUtils.placeBlock((BlockPos)surroundBlock17, Direction.UP, Hand.MAIN_HAND, true, (Boolean)this.rotate.getValue());
                                             int firstRange = vector45 * 1388785611;
                                             vector44 = -1323832244;
                                             vector46 = 1218039576;
                                             vector45 = firstRange;
                                             continue;
                                          case 1383060961:
                                             if (!(distance29 <= (Double)this.placeRange.getValue())) {
                                                break label1796;
                                             }

                                             int tempRange = vector45 * 457987291;
                                             vector44 = 1986790646;
                                             vector46 = 502252593;
                                             vector45 = tempRange;
                                             continue;
                                          case 1386789753:
                                             if ((Direction)slot39 == null) {
                                                break label1786;
                                             }

                                             int event734 = vector45 * -1635431909;
                                             vector44 = 1022776932;
                                             vector46 = 691181585;
                                             vector45 = event734;
                                             continue;
                                          case 1388651453:
                                             slot39 = new StackSlotHelper(new Predicate() {
                                                @Override
                                                public boolean test(Object tickEntitiesPreEvent) {
                                                   return AntiPhase.isEntity24((ItemStack)tickEntitiesPreEvent);
                                                }
                                             }, (SwapMode)this.swapAction.getValue()).findTargetSlot();
                                             int event735 = vector45 * 529372353;
                                             vector44 = 631713234;
                                             vector46 = -1164325317;
                                             vector45 = event735;
                                             continue;
                                          case 1458850219:
                                             if ((Direction)position65 != null) {
                                                vector44 = 1609217358;
                                                vector46 = 699467869;
                                                vector45 = 1495066387;
                                                continue;
                                             }

                                             if ((surroundBlock17 = this.getPosition22(((BlockPos)slot39).down())) != null) {
                                                ClientWorld world9 = client.world;
                                                BlockPos position98 = ((BlockPos)slot39).down();
                                                if (world9.getBlockState(position98).getBlock() instanceof ScaffoldingBlock) {
                                                   if (!client.player.isSneaking()) {
                                                      break label1782;
                                                   }

                                                   int position99 = vector45 * 2063553599;
                                                   vector44 = 830625438;
                                                   vector46 = 1082577447;
                                                   vector45 = position99;
                                                   continue;
                                                }
                                             }

                                             if (client.player.isSneaking() && (surroundBlock17 = this.computePosition37(((BlockPos)slot39).down())) != null) {
                                                ClientWorld world10 = client.world;
                                                BlockPos position100 = ((BlockPos)slot39).down();
                                                if (world10.getBlockState(position100).getBlock() instanceof ScaffoldingBlock) {
                                                   break label1782;
                                                }
                                             }
                                             break;
                                          case 1512037585:
                                             break label1782;
                                          case 1562816263:
                                             int position101 = -355787274
                                                + -857997954 * ~(vector46 | vector46 | vector46 & vector46)
                                                + 2131459595 * (~(vector46 ^ vector46) & ~vector46)
                                                + -1966073553 * (~(vector46 ^ vector46) & ~(~vector46))
                                                + 823206751 * ~((vector46 ^ vector46) & (vector46 | vector46))
                                                + -776412145 * (~vector46 | vector46)
                                                + 717765603 * (~(vector46 | vector46) ^ (vector46 ^ vector46) & vector46 & vector46)
                                                + 1081492175 * vector46
                                                + -963058011 * ((vector46 | vector46 | ~vector46) & ~vector46 & (vector46 | vector46))
                                                + -1043554373 * (((vector46 | vector46) ^ ~vector46) & vector46)
                                                + 1932294302 * vector46
                                                + -1462212770 * vector46
                                                + -845685833 * (~(vector46 | vector46) ^ ~vector46 ^ vector46 & vector46);
                                             vector44 = 432470172
                                                + 684825513 * position101
                                                + 863857998 * (vector46 ^ vector46 | ~vector46 | ~(vector46 & position101))
                                                + -194398381 * ~(vector46 ^ position101 & position101)
                                                + -1160299120 * (position101 & vector46)
                                                + 1882013418 * (vector46 | vector46 | position101 | vector46 | (position101 ^ position101) & (vector46 ^ position101))
                                                + -23781075 * position101
                                                + -1454345697 * (~vector46 & (position101 ^ position101) | vector46)
                                                + 508040640 * position101
                                                + -979589039 * vector46
                                                + 328110684 * ~(~vector46 | vector46 | vector46)
                                                + 357522938 * vector46
                                                + 1049470420 * position101;
                                             vector46 = 0;
                                             continue;
                                          case 1594661297:
                                             event730 = new StackSlotHelper(Items.LADDER, (SwapMode)this.swapAction.getValue()).findTargetSlot();
                                             int slot115 = vector45 * 678600093;
                                             vector44 = -1584933790;
                                             vector46 = -1684761868;
                                             vector45 = slot115;
                                             continue;
                                          case 1619225995:
                                             Vec3d slot116 = client.player.getEyePos();
                                             Vec3d slot117 = ((BlockPos)position65).toCenterPos();
                                             double slot118 = ((Direction)surroundBlock17).getOpposite().getVector().getX() * 0.5;
                                             double slot119 = ((Direction)surroundBlock17).getOpposite().getVector().getZ() * 0.5;
                                             double distance40 = ((Direction)surroundBlock17).getOpposite().getVector().getY() * 0.5;
                                             double distance41 = slot118;
                                             Vec3d distance42 = slot117.add(distance41, distance40, slot119);
                                             distance28 = slot116.distanceTo(distance42);
                                             int distance43 = vector45 * -422676529;
                                             vector44 = 1290782740;
                                             vector46 = -1567683723;
                                             vector45 = distance43;
                                             continue;
                                          case 1712207317:
                                             position66 = vec;
                                             int distance44 = vector45 * -83266935;
                                             vector44 = 1558182752;
                                             vector46 = -570812189;
                                             vector45 = distance44;
                                             continue;
                                          case 1714411189:
                                             BlockPos position102 = (BlockPos)slot39;
                                             position66 = client.world.getBlockState(position102);
                                             int position103 = vector45 * 160283891;
                                             vector44 = 1527122256;
                                             vector46 = 1986343857;
                                             vector45 = position103;
                                             continue;
                                          case 1726456847:
                                             this.list.clear();
                                             int position104 = vector45 * -2008457915;
                                             vector44 = 2101221246;
                                             vector46 = 1156265601;
                                             vector45 = position104;
                                             continue;
                                          case 1742759645:
                                             slot39 = BoxUtils.createVector22(client.player.getEyePos(), ((ItemFrameEntity)event730).getBoundingBox());
                                             int box6 = vector45 * 1628107461;
                                             vector44 = 45952544;
                                             vector46 = 1290141421;
                                             vector45 = box6;
                                             continue;
                                          case 1754434637:
                                             if (!(Boolean)this.collideSkip.getValue() || !CollisionUtils.isBox4(event729, event729.getBoundingBox())) {
                                                break label1997;
                                             }

                                             int slot120 = vector45 * -526576503;
                                             vector44 = -1100708468;
                                             vector46 = 1169664384;
                                             vector45 = slot120;
                                             continue;
                                          case 1780178053:
                                             ((StackSlotHelper)event730).swapToSlot(slot43);
                                             int slot121 = vector45 * -1117828193;
                                             vector44 = -2143176426;
                                             vector46 = 723088492;
                                             vector45 = slot121;
                                             continue;
                                          case 1836886183:
                                             Vec3d slot122 = ((BlockPos)slot39).down().toCenterPos();
                                             double slot123 = ((Direction)surroundBlock17).getVector().getX() * 0.5;
                                             double slot124 = ((Direction)surroundBlock17).getVector().getZ() * 0.5;
                                             double slot125 = ((Direction)surroundBlock17).getVector().getY() * 0.5;
                                             double position105 = slot123;
                                             vec = slot122.add(position105, slot125, slot124);
                                             int packet82 = vector45 * -1438856489;
                                             vector44 = 103067902;
                                             vector46 = 981272877;
                                             vector45 = packet82;
                                             continue;
                                          case 1854439755:
                                             ClientPlayNetworkHandler network4 = client.getNetworkHandler();
                                             ItemFrameEntity itemFrameEntity3 = (ItemFrameEntity)event730;
                                             boolean isPacket30 = client.player.isSneaking();
                                             Hand packet83 = Hand.MAIN_HAND;
                                             boolean isPacket31 = isPacket30;
                                             PlayerInteractEntityC2SPacket playerInteractEntityC2SPacket3 = PlayerInteractEntityC2SPacket.interact((Entity)itemFrameEntity3, isPacket31, packet83);
                                             network4.sendPacket((Packet)playerInteractEntityC2SPacket3);
                                             int packet84 = vector45 * -861833565;
                                             vector44 = -1827099020;
                                             vector46 = 1517311390;
                                             vector45 = packet84;
                                             continue;
                                          case 1880093899:
                                             Vec3d packet85 = client.player.getEyePos();
                                             Vec3d packet86 = (Vec3d)slot39;
                                             if (!(packet85.distanceTo(packet86) <= (Double)this.entityRange.getValue())) {
                                                break label1902;
                                             }

                                             int slot126 = vector45 * 1271988817;
                                             vector44 = 1653566374;
                                             vector46 = 1406957;
                                             vector45 = slot126;
                                             continue;
                                          case 1885124949:
                                             if (((StackSlotHelper)event730).isSlotValid()) {
                                                int slot127 = vector45 * 1420884667;
                                                vector44 = -1923192638;
                                                vector46 = 1186223986;
                                                vector45 = slot127;
                                                continue;
                                             }
                                             break;
                                          case 1905496147:
                                             slot39 = this.createPosition59(event729.getPos());
                                             int slot128 = vector45 * 473137009;
                                             vector44 = -1568342328;
                                             vector46 = -1406079852;
                                             vector45 = slot128;
                                             continue;
                                          case 1925904157:
                                             position65 = PlacementUtils.computePosition3((BlockPos)slot39, 6.0);
                                             int distance45 = vector45 * -277263025;
                                             vector44 = 904675572;
                                             vector46 = 1024429377;
                                             vector45 = distance45;
                                             continue;
                                          case 1950854777:
                                             Vec3d distance46 = client.player.getEyePos();
                                             Vec3d distance47 = ((BlockPos)slot39).toBottomCenterPos().add(0.0, 1.0, 0.0);
                                             distance29 = distance46.distanceTo(distance47);
                                             int distance48 = vector45 * 1858837543;
                                             vector44 = -1831916864;
                                             vector46 = -206273020;
                                             vector45 = distance48;
                                             continue;
                                          case 1965634111:
                                             return;
                                          case 2021873457:
                                             if ((Boolean)this.scaffolding.getValue()) {
                                                int slot129 = vector45 * 1589759945;
                                                vector44 = 1803189128;
                                                vector46 = 1149901301;
                                                vector45 = slot129;
                                                continue;
                                             }
                                             break;
                                          case 2031424843:
                                             event730 = new StackSlotHelper(Items.SCAFFOLDING, (SwapMode)this.swapAction.getValue()).findTargetSlot();
                                             int surroundBlock18 = vector45 * -1793145625;
                                             vector44 = -1148431988;
                                             vector46 = -886795956;
                                             vector45 = surroundBlock18;
                                             continue;
                                          case 2133322665:
                                             surroundBlock17 = new StackSlotHelper(Items.OBSIDIAN, (SwapMode)this.swapAction.getValue()).findTargetSlot();
                                             int surroundBlock19 = vector45 * 300967063;
                                             vector44 = 499857886;
                                             vector46 = 571072137;
                                             vector45 = surroundBlock19;
                                             continue;
                                          default:
                                             return;
                                       }

                                       if (!(Boolean)this.itemFrame.getValue()) {
                                          break label1902;
                                       }

                                       ClientWorld world11 = client.world;
                                       BlockPos slot130 = event729.getBlockPos();
                                       if (!world11.isAir(slot130)) {
                                          break label1902;
                                       }

                                       event730 = this.createBox4(new Box(event729.getBlockPos()));
                                       if (!(Boolean)this.always.getValue() && (ItemFrameEntity)event730 != null) {
                                          break label1785;
                                       }
                                    }

                                    StackSlotHelper stackSlotHelper = new StackSlotHelper(new Predicate() {
                                       @Override
                                       public boolean test(Object tickEntitiesPreEvent) {
                                          return AntiPhase.isEntity24((ItemStack)tickEntitiesPreEvent);
                                       }
                                    }, (SwapMode)this.swapAction.getValue()).findTargetSlot();
                                    if (stackSlotHelper.isSlotValid()) {
                                       BlockPos event736 = event729.getBlockPos().down();
                                       Vec3d event737 = client.player.getEyePos();
                                       Vec3d event738 = event736.toBottomCenterPos().add(0.0, 1.0, 0.0);
                                       if (event737.distanceTo(event738) <= (Double)this.placeRange.getValue()) {
                                          state = client.world.getBlockState(event736);
                                          if (PlacementUtils.blockPosDirectionBase.isPosition8(event736, Direction.UP)
                                             && !state.isReplaceable()
                                             && (!BlockStateUtils.isPosition34(state, event736) || client.player.isSneaking())) {
                                             slot40 = Managers.inventoryTracker.getSelectedSlot();
                                             stackSlotHelper.swapToSlot(slot40);
                                             PlacementUtils.placeBlock(event736, Direction.UP, Hand.MAIN_HAND, true, (Boolean)this.rotate.getValue());
                                             stackSlotHelper.swapToSlotWithMode(slot40);
                                             this.stopwatchImpl.resetStopwatch(29432, 5265492, (byte)40);
                                          }
                                       }
                                    }
                                    break label1785;
                                 }
                              }

                              if ((Boolean)this.targetMineTarget.getValue()) {
                                 ClientWorld world12 = client.world;
                                 BlockPos mineTarget16 = event729.getBlockPos();
                                 if (world12.isAir(mineTarget16) && (!(Boolean)this.detectMining.getValue() || !Managers.breakManager.isDistance10(event729.getBlockPos()))) {
                                    break label2002;
                                 }
                              }
                              break label1796;
                           }

                           Vec3d mineTarget17;
                           if ((Direction)position65 != null) {
                              BlockPos mineTarget18 = (BlockPos)slot39;
                              Direction mineTarget19 = (Direction)position65;
                              Vec3d position106 = mineTarget18.offset(mineTarget19).toCenterPos();
                              double position107 = ((Direction)position65).getOpposite().getVector().getX() * 0.5;
                              double position108 = ((Direction)position65).getOpposite().getVector().getZ() * 0.5;
                              double position109 = ((Direction)position65).getOpposite().getVector().getY() * 0.5;
                              double distance49 = position107;
                              mineTarget17 = position106.add(distance49, position109, position108);
                           } else {
                              Vec3d slot131 = ((BlockPos)slot39).down().toCenterPos();
                              double slot132 = ((Direction)surroundBlock17).getVector().getX() * 0.5;
                              double slot133 = ((Direction)surroundBlock17).getVector().getZ() * 0.5;
                              double slot134 = ((Direction)surroundBlock17).getVector().getY() * 0.5;
                              double slot135 = slot132;
                              mineTarget17 = slot131.add(slot135, slot134, slot133);
                           }

                           if (client.player.getEyePos().distanceTo(mineTarget17) <= (Double)this.placeRange.getValue()) {
                              int slot136 = Managers.inventoryTracker.getSelectedSlot();
                              ((StackSlotHelper)event730).swapToSlot(slot136);
                              ClientWorld world13 = client.world;
                              BlockPos slot137 = ((BlockPos)slot39).down();
                              if (world13.getBlockState(slot137).getBlock() instanceof ScaffoldingBlock && (Direction)surroundBlock17 != null) {
                                 PlacementUtils.placeBlock(((BlockPos)slot39).down(), (Direction)surroundBlock17, Hand.MAIN_HAND, true, (Boolean)this.rotate.getValue());
                                 ((StackSlotHelper)event730).swapToSlotWithMode(slot136);
                                 this.stopwatchImpl.resetStopwatch(29432, 5265492, (byte)40);
                              } else {
                                 PlacementUtils.getPosition2((BlockPos)slot39, Hand.MAIN_HAND, (Boolean)this.rotate.getValue());
                                 ((StackSlotHelper)event730).swapToSlotWithMode(slot136);
                                 this.stopwatchImpl.resetStopwatch(29432, 5265492, (byte)40);
                              }
                           }

                           if ((Boolean)this.itemFrame.getValue()) {
                              ClientWorld world14 = client.world;
                              BlockPos event739 = event729.getBlockPos();
                              if (world14.isAir(event739)) {
                                 ItemFrameEntity itemFrameEntity4 = this.createBox4(new Box(event729.getBlockPos()));
                                 if ((Boolean)this.always.getValue() || itemFrameEntity4 == null) {
                                    StackSlotHelper stackSlotHelper2 = new StackSlotHelper(new Predicate() {
                                       @Override
                                       public boolean test(Object tickEntitiesPreEvent) {
                                          return AntiPhase.isEntity24((ItemStack)tickEntitiesPreEvent);
                                       }
                                    }, (SwapMode)this.swapAction.getValue()).findTargetSlot();
                                    if (stackSlotHelper2.isSlotValid()) {
                                       BlockPos event740 = event729.getBlockPos().down();
                                       Vec3d event741 = client.player.getEyePos();
                                       Vec3d event742 = event740.toBottomCenterPos().add(0.0, 1.0, 0.0);
                                       if (event741.distanceTo(event742) <= (Double)this.placeRange.getValue()) {
                                          BlockState state2 = client.world.getBlockState(event740);
                                          if (PlacementUtils.blockPosDirectionBase.isPosition8(event740, Direction.UP)
                                             && !state2.isReplaceable()
                                             && (!BlockStateUtils.isPosition34(state2, event740) || client.player.isSneaking())) {
                                             int slot138 = Managers.inventoryTracker.getSelectedSlot();
                                             stackSlotHelper2.swapToSlot(slot138);
                                             PlacementUtils.placeBlock(event740, Direction.UP, Hand.MAIN_HAND, true, (Boolean)this.rotate.getValue());
                                             stackSlotHelper2.swapToSlotWithMode(slot138);
                                             this.stopwatchImpl.resetStopwatch(29432, 5265492, (byte)40);
                                          }
                                       }
                                    }
                                 }

                                 if ((Boolean)this.nextMineTarget.getValue() && itemFrameEntity4 != null && itemFrameEntity4.getHeldItemStack().isEmpty()) {
                                    Vec3d surroundBlock20 = BoxUtils.createVector22(client.player.getEyePos(), itemFrameEntity4.getBoundingBox());
                                    if (client.player.getEyePos().distanceTo(surroundBlock20) <= (Double)this.entityRange.getValue()) {
                                       StackSlotHelper stackSlotHelper3 = new StackSlotHelper(Items.OBSIDIAN, (SwapMode)this.swapAction.getValue()).findTargetSlot();
                                       if (stackSlotHelper3.isSlotValid()) {
                                          int surroundBlock21 = Managers.inventoryTracker.getSelectedSlot();
                                          stackSlotHelper3.swapToSlot(surroundBlock21);
                                          if ((Boolean)this.rotate.getValue()) {
                                             RotationUtils.getModule10(surroundBlock20);
                                          }

                                          ClientPlayNetworkHandler network5 = client.getNetworkHandler();
                                          ItemFrameEntity itemFrameEntity5 = itemFrameEntity4;
                                          boolean isSurroundBlock14 = client.player.isSneaking();
                                          Hand packet87 = Hand.MAIN_HAND;
                                          boolean isPacket32 = isSurroundBlock14;
                                          PlayerInteractEntityC2SPacket playerInteractEntityC2SPacket4 = PlayerInteractEntityC2SPacket.interact((Entity)itemFrameEntity5, isPacket32, packet87);
                                          network5.sendPacket((Packet)playerInteractEntityC2SPacket4);
                                          stackSlotHelper3.swapToSlotWithMode(surroundBlock21);
                                          if ((Boolean)this.rotate.getValue()) {
                                             RotationUtils.getMovement6();
                                          }

                                          this.stopwatchImpl.resetStopwatch(29432, 5265492, (byte)40);
                                       }
                                    }
                                 }
                              }
                           }
                           break label1902;
                        }

                        if (!(Boolean)this.collideSkip.getValue() || !CollisionUtils.isBox4(event729, event729.getBoundingBox())) {
                           break label1997;
                        }
                        break label1786;
                     }

                     if ((Boolean)this.ladder.getValue()) {
                        StackSlotHelper stackSlotHelper4 = new StackSlotHelper(Items.LADDER, (SwapMode)this.swapAction.getValue()).findTargetSlot();
                        if (stackSlotHelper4.isSlotValid()) {
                           ClientWorld world15 = client.world;
                           BlockPos slot139 = event729.getBlockPos();
                           if (world15.getBlockState(slot139).isReplaceable()) {
                              Direction slot140 = this.createPosition59(event729.getPos());
                              if (slot140 != null) {
                                 BlockPos slot141 = event729.getBlockPos().offset(slot140);
                                 Vec3d slot142 = client.player.getEyePos();
                                 Vec3d slot143 = slot141.toCenterPos();
                                 double slot144 = slot140.getOpposite().getVector().getX() * 0.5;
                                 double slot145 = slot140.getOpposite().getVector().getZ() * 0.5;
                                 double slot146 = slot140.getOpposite().getVector().getY() * 0.5;
                                 double slot147 = slot144;
                                 Vec3d slot148 = slot143.add(slot147, slot146, slot145);
                                 if (slot142.distanceTo(slot148) <= (Double)this.placeRange.getValue()) {
                                    List slot149 = PlacementUtils.surroundBlock7;
                                    BlockPos slot150 = event729.getBlockPos();
                                    slot149.add(slot150);
                                    PlaceEcho.createSetting32().createPosition6(event729.getBlockPos());
                                    int slot151 = Managers.inventoryTracker.getSelectedSlot();
                                    stackSlotHelper4.swapToSlot(slot151);
                                    PlacementUtils.placeBlock(slot141, slot140.getOpposite(), Hand.MAIN_HAND, true, (Boolean)this.rotate.getValue());
                                    stackSlotHelper4.swapToSlotWithMode(slot151);
                                    this.stopwatchImpl.resetStopwatch(29432, 5265492, (byte)40);
                                 }
                              }
                           }
                        }
                     }
                     break label1786;
                  }

                  if ((Boolean)this.nextMineTarget.getValue() && (ItemFrameEntity)event730 != null && ((ItemFrameEntity)event730).getHeldItemStack().isEmpty()) {
                     Vec3d surroundBlock22 = BoxUtils.createVector22(client.player.getEyePos(), ((ItemFrameEntity)event730).getBoundingBox());
                     if (client.player.getEyePos().distanceTo(surroundBlock22) <= (Double)this.entityRange.getValue()) {
                        StackSlotHelper stackSlotHelper5 = new StackSlotHelper(Items.OBSIDIAN, (SwapMode)this.swapAction.getValue()).findTargetSlot();
                        if (stackSlotHelper5.isSlotValid()) {
                           int surroundBlock23 = Managers.inventoryTracker.getSelectedSlot();
                           stackSlotHelper5.swapToSlot(surroundBlock23);
                           if ((Boolean)this.rotate.getValue()) {
                              RotationUtils.getModule10(surroundBlock22);
                           }

                           ClientPlayNetworkHandler network6 = client.getNetworkHandler();
                           ItemFrameEntity itemFrameEntity6 = (ItemFrameEntity)event730;
                           boolean isSurroundBlock15 = client.player.isSneaking();
                           Hand packet88 = Hand.MAIN_HAND;
                           boolean isPacket33 = isSurroundBlock15;
                           PlayerInteractEntityC2SPacket playerInteractEntityC2SPacket5 = PlayerInteractEntityC2SPacket.interact((Entity)itemFrameEntity6, isPacket33, packet88);
                           network6.sendPacket((Packet)playerInteractEntityC2SPacket5);
                           stackSlotHelper5.swapToSlotWithMode(surroundBlock23);
                           if ((Boolean)this.rotate.getValue()) {
                              RotationUtils.getMovement6();
                           }

                           this.stopwatchImpl.resetStopwatch(29432, 5265492, (byte)40);
                        }
                     }
                  }
                  break label1902;
               }

               while (event728.hasNext()) {
                  event729 = (Entity)event728.next();
                  if ((!(Boolean)this.crawlingSkip.getValue() || !event729.isCrawling())
                     && (!(Boolean)this.inAirSkip.getValue() || event729.isOnGround())
                     && (!(Boolean)this.collideSkip.getValue() || !CollisionUtils.isBox4(event729, event729.getBoundingBox()))) {
                     break label1997;
                  }
               }

               return;
            }

            StackSlotHelper stackSlotHelper6 = new StackSlotHelper(Items.FLINT_AND_STEEL, (SwapMode)this.swapAction.getValue()).findTargetSlot();
            if (stackSlotHelper6.isSlotValid()) {
               BlockPos slot152 = event729.getBlockPos().down();
               Vec3d slot153 = client.player.getEyePos();
               Vec3d slot154 = slot152.toBottomCenterPos().add(0.0, 1.0, 0.0);
               if (slot153.distanceTo(slot154) <= (Double)this.placeRange.getValue()) {
                  BlockState state3 = client.world.getBlockState(slot152);
                  if (PlacementUtils.blockPosDirectionBase.isPosition8(slot152, Direction.UP)
                     && !state3.isReplaceable()
                     && (!BlockStateUtils.isPosition34(state3, slot152) || client.player.isSneaking())) {
                     int slot155 = Managers.inventoryTracker.getSelectedSlot();
                     stackSlotHelper6.swapToSlot(slot155);
                     PlacementUtils.placeBlock(slot152, Direction.UP, Hand.MAIN_HAND, true, (Boolean)this.rotate.getValue());
                     stackSlotHelper6.swapToSlotWithMode(slot155);
                     this.stopwatchImpl.resetStopwatch(29432, 5265492, (byte)40);
                  }
               }
            }

            if ((Boolean)this.ladder.getValue()) {
               stackSlotHelper6 = new StackSlotHelper(Items.LADDER, (SwapMode)this.swapAction.getValue()).findTargetSlot();
               if (stackSlotHelper6.isSlotValid()) {
                  ClientWorld world16 = client.world;
                  BlockPos slot156 = event729.getBlockPos();
                  if (world16.getBlockState(slot156).isReplaceable()) {
                     Direction slot157 = this.createPosition59(event729.getPos());
                     if (slot157 != null) {
                        BlockPos slot158 = event729.getBlockPos().offset(slot157);
                        Vec3d slot159 = client.player.getEyePos();
                        Vec3d slot160 = slot158.toCenterPos();
                        double slot161 = slot157.getOpposite().getVector().getX() * 0.5;
                        double slot162 = slot157.getOpposite().getVector().getZ() * 0.5;
                        double slot163 = slot157.getOpposite().getVector().getY() * 0.5;
                        double slot164 = slot161;
                        Vec3d slot165 = slot160.add(slot164, slot163, slot162);
                        if (slot159.distanceTo(slot165) <= (Double)this.placeRange.getValue()) {
                           List slot166 = PlacementUtils.surroundBlock7;
                           BlockPos slot167 = event729.getBlockPos();
                           slot166.add(slot167);
                           PlaceEcho.createSetting32().createPosition6(event729.getBlockPos());
                           int slot168 = Managers.inventoryTracker.getSelectedSlot();
                           stackSlotHelper6.swapToSlot(slot168);
                           PlacementUtils.placeBlock(slot158, slot157.getOpposite(), Hand.MAIN_HAND, true, (Boolean)this.rotate.getValue());
                           stackSlotHelper6.swapToSlotWithMode(slot168);
                           this.stopwatchImpl.resetStopwatch(29432, 5265492, (byte)40);
                        }
                     }
                  }
               }
            }

            while (event728.hasNext()) {
               event729 = (Entity)event728.next();
               if ((!(Boolean)this.crawlingSkip.getValue() || !event729.isCrawling())
                  && (!(Boolean)this.inAirSkip.getValue() || event729.isOnGround())
                  && (!(Boolean)this.collideSkip.getValue() || !CollisionUtils.isBox4(event729, event729.getBoundingBox()))) {
                  break label1997;
               }
            }

            return;
         }

         if ((Boolean)this.paint.getValue()) {
            ClientWorld world17 = client.world;
            BlockPos slot169 = event729.getBlockPos();
            if (world17.isAir(slot169) && this.createPosition58(new Box(event729.getBlockPos())) == null) {
               StackSlotHelper stackSlotHelper7 = new StackSlotHelper(Items.PAINTING, (SwapMode)this.swapAction.getValue()).findTargetSlot();
               if (stackSlotHelper7.isSlotValid()) {
                  Direction slot170 = this.createPosition59(event729.getPos());
                  if (slot170 != null) {
                     BlockPos slot171 = event729.getBlockPos().offset(slot170);
                     Vec3d slot172 = client.player.getEyePos();
                     Vec3d slot173 = slot171.toCenterPos();
                     double slot174 = slot170.getOpposite().getVector().getX() * 0.5;
                     double slot175 = slot170.getOpposite().getVector().getZ() * 0.5;
                     double slot176 = slot170.getOpposite().getVector().getY() * 0.5;
                     double slot177 = slot174;
                     Vec3d slot178 = slot173.add(slot177, slot176, slot175);
                     if (slot172.distanceTo(slot178) <= (Double)this.placeRange.getValue()) {
                        int slot179 = Managers.inventoryTracker.getSelectedSlot();
                        stackSlotHelper7.swapToSlot(slot179);
                        PlacementUtils.placeBlock(slot171, slot170.getOpposite(), Hand.MAIN_HAND, true, (Boolean)this.rotate.getValue());
                        stackSlotHelper7.swapToSlotWithMode(slot179);
                        this.stopwatchImpl.resetStopwatch(29432, 5265492, (byte)40);
                     }
                  }
               }
            }
         }

         if ((Boolean)this.targetMineTarget.getValue()) {
            ClientWorld world18 = client.world;
            BlockPos mineTarget20 = event729.getBlockPos();
            if (world18.isAir(mineTarget20) && (!(Boolean)this.detectMining.getValue() || !Managers.breakManager.isDistance10(event729.getBlockPos()))) {
               StackSlotHelper stackSlotHelper8 = new StackSlotHelper(Items.FLINT_AND_STEEL, (SwapMode)this.swapAction.getValue()).findTargetSlot();
               if (stackSlotHelper8.isSlotValid()) {
                  BlockPos mineTarget21 = event729.getBlockPos().down();
                  Vec3d mineTarget22 = client.player.getEyePos();
                  Vec3d mineTarget23 = mineTarget21.toBottomCenterPos().add(0.0, 1.0, 0.0);
                  if (mineTarget22.distanceTo(mineTarget23) <= (Double)this.placeRange.getValue()) {
                     BlockState state4 = client.world.getBlockState(mineTarget21);
                     if (PlacementUtils.blockPosDirectionBase.isPosition8(mineTarget21, Direction.UP)
                        && !state4.isReplaceable()
                        && (!BlockStateUtils.isPosition34(state4, mineTarget21) || client.player.isSneaking())) {
                        int slot180 = Managers.inventoryTracker.getSelectedSlot();
                        stackSlotHelper8.swapToSlot(slot180);
                        PlacementUtils.placeBlock(mineTarget21, Direction.UP, Hand.MAIN_HAND, true, (Boolean)this.rotate.getValue());
                        stackSlotHelper8.swapToSlotWithMode(slot180);
                        this.stopwatchImpl.resetStopwatch(29432, 5265492, (byte)40);
                     }
                  }
               }

               if ((Boolean)this.ladder.getValue()) {
                  stackSlotHelper8 = new StackSlotHelper(Items.LADDER, (SwapMode)this.swapAction.getValue()).findTargetSlot();
                  if (stackSlotHelper8.isSlotValid()) {
                     world18 = client.world;
                     BlockPos slot181 = event729.getBlockPos();
                     if (world18.getBlockState(slot181).isReplaceable()) {
                        Direction slot182 = this.createPosition59(event729.getPos());
                        if (slot182 != null) {
                           BlockPos slot183 = event729.getBlockPos().offset(slot182);
                           Vec3d slot184 = client.player.getEyePos();
                           Vec3d slot185 = slot183.toCenterPos();
                           double slot186 = slot182.getOpposite().getVector().getX() * 0.5;
                           double slot187 = slot182.getOpposite().getVector().getZ() * 0.5;
                           double slot188 = slot182.getOpposite().getVector().getY() * 0.5;
                           double slot189 = slot186;
                           Vec3d slot190 = slot185.add(slot189, slot188, slot187);
                           if (slot184.distanceTo(slot190) <= (Double)this.placeRange.getValue()) {
                              List slot191 = PlacementUtils.surroundBlock7;
                              BlockPos slot192 = event729.getBlockPos();
                              slot191.add(slot192);
                              PlaceEcho.createSetting32().createPosition6(event729.getBlockPos());
                              int slot193 = Managers.inventoryTracker.getSelectedSlot();
                              stackSlotHelper8.swapToSlot(slot193);
                              PlacementUtils.placeBlock(slot183, slot182.getOpposite(), Hand.MAIN_HAND, true, (Boolean)this.rotate.getValue());
                              stackSlotHelper8.swapToSlotWithMode(slot193);
                              this.stopwatchImpl.resetStopwatch(29432, 5265492, (byte)40);
                           }
                        }
                     }
                  }
               }

               while (event728.hasNext()) {
                  event729 = (Entity)event728.next();
                  if ((!(Boolean)this.crawlingSkip.getValue() || !event729.isCrawling())
                     && (!(Boolean)this.inAirSkip.getValue() || event729.isOnGround())
                     && (!(Boolean)this.collideSkip.getValue() || !CollisionUtils.isBox4(event729, event729.getBoundingBox()))) {
                     break label1997;
                  }
               }

               return;
            }
         }

         if ((Boolean)this.ladder.getValue()) {
            StackSlotHelper stackSlotHelper9 = new StackSlotHelper(Items.LADDER, (SwapMode)this.swapAction.getValue()).findTargetSlot();
            if (stackSlotHelper9.isSlotValid()) {
               ClientWorld world19 = client.world;
               BlockPos slot194 = event729.getBlockPos();
               if (world19.getBlockState(slot194).isReplaceable()) {
                  Direction slot195 = this.createPosition59(event729.getPos());
                  if (slot195 != null) {
                     BlockPos slot196 = event729.getBlockPos().offset(slot195);
                     Vec3d slot197 = client.player.getEyePos();
                     Vec3d slot198 = slot196.toCenterPos();
                     double slot199 = slot195.getOpposite().getVector().getX() * 0.5;
                     double slot200 = slot195.getOpposite().getVector().getZ() * 0.5;
                     double slot201 = slot195.getOpposite().getVector().getY() * 0.5;
                     double slot202 = slot199;
                     Vec3d slot203 = slot198.add(slot202, slot201, slot200);
                     if (slot197.distanceTo(slot203) <= (Double)this.placeRange.getValue()) {
                        List slot204 = PlacementUtils.surroundBlock7;
                        BlockPos slot205 = event729.getBlockPos();
                        slot204.add(slot205);
                        PlaceEcho.createSetting32().createPosition6(event729.getBlockPos());
                        int slot206 = Managers.inventoryTracker.getSelectedSlot();
                        stackSlotHelper9.swapToSlot(slot206);
                        PlacementUtils.placeBlock(slot196, slot195.getOpposite(), Hand.MAIN_HAND, true, (Boolean)this.rotate.getValue());
                        stackSlotHelper9.swapToSlotWithMode(slot206);
                        this.stopwatchImpl.resetStopwatch(29432, 5265492, (byte)40);
                     }
                  }
               }
            }
         }

         while (event728.hasNext()) {
            event729 = (Entity)event728.next();
            if ((!(Boolean)this.crawlingSkip.getValue() || !event729.isCrawling())
               && (!(Boolean)this.inAirSkip.getValue() || event729.isOnGround())
               && (!(Boolean)this.collideSkip.getValue() || !CollisionUtils.isBox4(event729, event729.getBoundingBox()))) {
               break label1997;
            }
         }

         return;
      }

      label1122:
      while (true) {
         label1107:
         while (this.stopwatchImpl.hasElapsed((Number)this.delay.getValue())) {
            label1878: {
               if ((Boolean)this.scaffolding.getValue()) {
                  ClientWorld world20 = client.world;
                  BlockPos slot207 = event729.getBlockPos();
                  if (world20.getBlockState(slot207).isReplaceable()) {
                     StackSlotHelper stackSlotHelper10 = new StackSlotHelper(Items.SCAFFOLDING, (SwapMode)this.swapAction.getValue()).findTargetSlot();
                     if (stackSlotHelper10.isSlotValid()) {
                        BlockPos slot208 = event729.getBlockPos();
                        Direction slot209 = PlacementUtils.computePosition3(slot208, 6.0);
                        if (slot209 != null) {
                           Vec3d slot210;
                           if (slot209 != null) {
                              Vec3d slot211 = slot208.offset(slot209).toCenterPos();
                              double slot212 = slot209.getOpposite().getVector().getX() * 0.5;
                              double slot213 = slot209.getOpposite().getVector().getZ() * 0.5;
                              double slot214 = slot209.getOpposite().getVector().getY() * 0.5;
                              double slot215 = slot212;
                              slot210 = slot211.add(slot215, slot214, slot213);
                           } else {
                              Vec3d slot216 = slot208.down().toCenterPos();
                              double slot217 = ((Direction)null).getVector().getX() * 0.5;
                              double slot218 = ((Direction)null).getVector().getZ() * 0.5;
                              double slot219 = ((Direction)null).getVector().getY() * 0.5;
                              double slot220 = slot217;
                              slot210 = slot216.add(slot220, slot219, slot218);
                           }

                           if (client.player.getEyePos().distanceTo(slot210) <= (Double)this.placeRange.getValue()) {
                              int slot221 = Managers.inventoryTracker.getSelectedSlot();
                              stackSlotHelper10.swapToSlot(slot221);
                              world20 = client.world;
                              BlockPos slot222 = slot208.down();
                              if (world20.getBlockState(slot222).getBlock() instanceof ScaffoldingBlock) {
                              }

                              PlacementUtils.getPosition2(slot208, Hand.MAIN_HAND, (Boolean)this.rotate.getValue());
                              stackSlotHelper10.swapToSlotWithMode(slot221);
                              this.stopwatchImpl.resetStopwatch(29432, 5265492, (byte)40);
                           }
                        } else {
                           label1879: {
                              Direction slot223;
                              label1838: {
                                 if ((slot223 = this.getPosition22(slot208.down())) != null) {
                                    world20 = client.world;
                                    BlockPos slot224 = slot208.down();
                                    if (world20.getBlockState(slot224).getBlock() instanceof ScaffoldingBlock && !client.player.isSneaking()) {
                                       break label1838;
                                    }
                                 }

                                 if (!client.player.isSneaking() || (slot223 = this.computePosition37(slot208.down())) == null) {
                                    break label1879;
                                 }

                                 world20 = client.world;
                                 BlockPos position110 = slot208.down();
                                 if (!(world20.getBlockState(position110).getBlock() instanceof ScaffoldingBlock)) {
                                    break label1879;
                                 }
                              }

                              Vec3d distance50;
                              if (slot209 != null) {
                                 Vec3d position111 = slot208.offset(slot209).toCenterPos();
                                 double position112 = slot209.getOpposite().getVector().getX() * 0.5;
                                 double position113 = slot209.getOpposite().getVector().getZ() * 0.5;
                                 double vector47 = slot209.getOpposite().getVector().getY() * 0.5;
                                 double distance51 = position112;
                                 distance50 = position111.add(distance51, vector47, position113);
                              } else {
                                 Vec3d slot225 = slot208.down().toCenterPos();
                                 double slot226 = slot223.getVector().getX() * 0.5;
                                 double slot227 = slot223.getVector().getZ() * 0.5;
                                 double slot228 = slot223.getVector().getY() * 0.5;
                                 double slot229 = slot226;
                                 distance50 = slot225.add(slot229, slot228, slot227);
                              }

                              if (client.player.getEyePos().distanceTo(distance50) <= (Double)this.placeRange.getValue()) {
                                 int slot230 = Managers.inventoryTracker.getSelectedSlot();
                                 stackSlotHelper10.swapToSlot(slot230);
                                 world20 = client.world;
                                 BlockPos slot231 = slot208.down();
                                 if (world20.getBlockState(slot231).getBlock() instanceof ScaffoldingBlock && slot223 != null) {
                                    PlacementUtils.placeBlock(slot208.down(), slot223, Hand.MAIN_HAND, true, (Boolean)this.rotate.getValue());
                                    stackSlotHelper10.swapToSlotWithMode(slot230);
                                    this.stopwatchImpl.resetStopwatch(29432, 5265492, (byte)40);
                                 } else {
                                    PlacementUtils.getPosition2(slot208, Hand.MAIN_HAND, (Boolean)this.rotate.getValue());
                                    stackSlotHelper10.swapToSlotWithMode(slot230);
                                    this.stopwatchImpl.resetStopwatch(29432, 5265492, (byte)40);
                                 }
                              }

                              if ((Boolean)this.itemFrame.getValue()) {
                                 world20 = client.world;
                                 BlockPos event743 = event729.getBlockPos();
                                 if (world20.isAir(event743)) {
                                    ItemFrameEntity itemFrameEntity7 = this.createBox4(new Box(event729.getBlockPos()));
                                    if ((Boolean)this.always.getValue() || itemFrameEntity7 == null) {
                                       StackSlotHelper stackSlotHelper11 = new StackSlotHelper(new Predicate() {
                                          @Override
                                          public boolean test(Object tickEntitiesPreEvent) {
                                             return AntiPhase.isEntity24((ItemStack)tickEntitiesPreEvent);
                                          }
                                       }, (SwapMode)this.swapAction.getValue()).findTargetSlot();
                                       if (stackSlotHelper11.isSlotValid()) {
                                          BlockPos event744 = event729.getBlockPos().down();
                                          Vec3d event745 = client.player.getEyePos();
                                          Vec3d event746 = event744.toBottomCenterPos().add(0.0, 1.0, 0.0);
                                          if (event745.distanceTo(event746) <= (Double)this.placeRange.getValue()) {
                                             BlockState state5 = client.world.getBlockState(event744);
                                             if (PlacementUtils.blockPosDirectionBase.isPosition8(event744, Direction.UP)
                                                && !state5.isReplaceable()
                                                && (!BlockStateUtils.isPosition34(state5, event744) || client.player.isSneaking())) {
                                                int slot232 = Managers.inventoryTracker.getSelectedSlot();
                                                stackSlotHelper11.swapToSlot(slot232);
                                                PlacementUtils.placeBlock(event744, Direction.UP, Hand.MAIN_HAND, true, (Boolean)this.rotate.getValue());
                                                stackSlotHelper11.swapToSlotWithMode(slot232);
                                                this.stopwatchImpl.resetStopwatch(29432, 5265492, (byte)40);
                                             }
                                          }
                                       }
                                    }

                                    if ((Boolean)this.nextMineTarget.getValue() && itemFrameEntity7 != null && itemFrameEntity7.getHeldItemStack().isEmpty()) {
                                       Vec3d surroundBlock24 = BoxUtils.createVector22(client.player.getEyePos(), itemFrameEntity7.getBoundingBox());
                                       if (client.player.getEyePos().distanceTo(surroundBlock24) <= (Double)this.entityRange.getValue()) {
                                          StackSlotHelper stackSlotHelper12 = new StackSlotHelper(Items.OBSIDIAN, (SwapMode)this.swapAction.getValue()).findTargetSlot();
                                          if (stackSlotHelper12.isSlotValid()) {
                                             int surroundBlock25 = Managers.inventoryTracker.getSelectedSlot();
                                             stackSlotHelper12.swapToSlot(surroundBlock25);
                                             if ((Boolean)this.rotate.getValue()) {
                                                RotationUtils.getModule10(surroundBlock24);
                                             }

                                             ClientPlayNetworkHandler network7 = client.getNetworkHandler();
                                             ItemFrameEntity itemFrameEntity8 = itemFrameEntity7;
                                             boolean isSurroundBlock16 = client.player.isSneaking();
                                             Hand packet89 = Hand.MAIN_HAND;
                                             boolean isPacket34 = isSurroundBlock16;
                                             PlayerInteractEntityC2SPacket playerInteractEntityC2SPacket6 = PlayerInteractEntityC2SPacket.interact((Entity)itemFrameEntity8, isPacket34, packet89);
                                             network7.sendPacket((Packet)playerInteractEntityC2SPacket6);
                                             stackSlotHelper12.swapToSlotWithMode(surroundBlock25);
                                             if ((Boolean)this.rotate.getValue()) {
                                                RotationUtils.getMovement6();
                                             }

                                             this.stopwatchImpl.resetStopwatch(29432, 5265492, (byte)40);
                                          }
                                       }
                                    }
                                 }
                              }
                              break label1878;
                           }
                        }
                     }
                  }
               }

               if ((Boolean)this.itemFrame.getValue()) {
                  ClientWorld world21 = client.world;
                  BlockPos event747 = event729.getBlockPos();
                  if (world21.isAir(event747)) {
                     ItemFrameEntity itemFrameEntity9 = this.createBox4(new Box(event729.getBlockPos()));
                     if ((Boolean)this.always.getValue() || itemFrameEntity9 == null) {
                        StackSlotHelper stackSlotHelper13 = new StackSlotHelper(new Predicate() {
                           @Override
                           public boolean test(Object tickEntitiesPreEvent) {
                              return AntiPhase.isEntity24((ItemStack)tickEntitiesPreEvent);
                           }
                        }, (SwapMode)this.swapAction.getValue()).findTargetSlot();
                        if (stackSlotHelper13.isSlotValid()) {
                           BlockPos event748 = event729.getBlockPos().down();
                           Vec3d event749 = client.player.getEyePos();
                           Vec3d event750 = event748.toBottomCenterPos().add(0.0, 1.0, 0.0);
                           if (event749.distanceTo(event750) <= (Double)this.placeRange.getValue()) {
                              BlockState state6 = client.world.getBlockState(event748);
                              if (PlacementUtils.blockPosDirectionBase.isPosition8(event748, Direction.UP)
                                 && !state6.isReplaceable()
                                 && (!BlockStateUtils.isPosition34(state6, event748) || client.player.isSneaking())) {
                                 int slot233 = Managers.inventoryTracker.getSelectedSlot();
                                 stackSlotHelper13.swapToSlot(slot233);
                                 PlacementUtils.placeBlock(event748, Direction.UP, Hand.MAIN_HAND, true, (Boolean)this.rotate.getValue());
                                 stackSlotHelper13.swapToSlotWithMode(slot233);
                                 this.stopwatchImpl.resetStopwatch(29432, 5265492, (byte)40);
                              }
                           }
                        }
                     }

                     if ((Boolean)this.nextMineTarget.getValue() && itemFrameEntity9 != null && itemFrameEntity9.getHeldItemStack().isEmpty()) {
                        Vec3d surroundBlock26 = BoxUtils.createVector22(client.player.getEyePos(), itemFrameEntity9.getBoundingBox());
                        if (client.player.getEyePos().distanceTo(surroundBlock26) <= (Double)this.entityRange.getValue()) {
                           StackSlotHelper stackSlotHelper14 = new StackSlotHelper(Items.OBSIDIAN, (SwapMode)this.swapAction.getValue()).findTargetSlot();
                           if (stackSlotHelper14.isSlotValid()) {
                              int surroundBlock27 = Managers.inventoryTracker.getSelectedSlot();
                              stackSlotHelper14.swapToSlot(surroundBlock27);
                              if ((Boolean)this.rotate.getValue()) {
                                 RotationUtils.getModule10(surroundBlock26);
                              }

                              ClientPlayNetworkHandler network8 = client.getNetworkHandler();
                              ItemFrameEntity itemFrameEntity10 = itemFrameEntity9;
                              boolean isSurroundBlock17 = client.player.isSneaking();
                              Hand packet90 = Hand.MAIN_HAND;
                              boolean isPacket35 = isSurroundBlock17;
                              PlayerInteractEntityC2SPacket playerInteractEntityC2SPacket7 = PlayerInteractEntityC2SPacket.interact((Entity)itemFrameEntity10, isPacket35, packet90);
                              network8.sendPacket((Packet)playerInteractEntityC2SPacket7);
                              stackSlotHelper14.swapToSlotWithMode(surroundBlock27);
                              if ((Boolean)this.rotate.getValue()) {
                                 RotationUtils.getMovement6();
                              }

                              this.stopwatchImpl.resetStopwatch(29432, 5265492, (byte)40);
                           }
                        }
                     }
                  }
               }
            }

            if ((Boolean)this.paint.getValue()) {
               ClientWorld world22 = client.world;
               BlockPos slot234 = event729.getBlockPos();
               if (world22.isAir(slot234) && this.createPosition58(new Box(event729.getBlockPos())) == null) {
                  StackSlotHelper stackSlotHelper15 = new StackSlotHelper(Items.PAINTING, (SwapMode)this.swapAction.getValue()).findTargetSlot();
                  if (stackSlotHelper15.isSlotValid()) {
                     Direction slot235 = this.createPosition59(event729.getPos());
                     if (slot235 != null) {
                        BlockPos slot236 = event729.getBlockPos().offset(slot235);
                        Vec3d slot237 = client.player.getEyePos();
                        Vec3d slot238 = slot236.toCenterPos();
                        double slot239 = slot235.getOpposite().getVector().getX() * 0.5;
                        double slot240 = slot235.getOpposite().getVector().getZ() * 0.5;
                        double slot241 = slot235.getOpposite().getVector().getY() * 0.5;
                        double slot242 = slot239;
                        Vec3d slot243 = slot238.add(slot242, slot241, slot240);
                        if (slot237.distanceTo(slot243) <= (Double)this.placeRange.getValue()) {
                           int slot244 = Managers.inventoryTracker.getSelectedSlot();
                           stackSlotHelper15.swapToSlot(slot244);
                           PlacementUtils.placeBlock(slot236, slot235.getOpposite(), Hand.MAIN_HAND, true, (Boolean)this.rotate.getValue());
                           stackSlotHelper15.swapToSlotWithMode(slot244);
                           this.stopwatchImpl.resetStopwatch(29432, 5265492, (byte)40);
                        }
                     }
                  }
               }
            }

            if ((Boolean)this.targetMineTarget.getValue()) {
               ClientWorld world23 = client.world;
               BlockPos mineTarget24 = event729.getBlockPos();
               if (world23.isAir(mineTarget24) && (!(Boolean)this.detectMining.getValue() || !Managers.breakManager.isDistance10(event729.getBlockPos()))) {
                  StackSlotHelper stackSlotHelper16 = new StackSlotHelper(Items.FLINT_AND_STEEL, (SwapMode)this.swapAction.getValue()).findTargetSlot();
                  if (stackSlotHelper16.isSlotValid()) {
                     BlockPos mineTarget25 = event729.getBlockPos().down();
                     Vec3d mineTarget26 = client.player.getEyePos();
                     Vec3d mineTarget27 = mineTarget25.toBottomCenterPos().add(0.0, 1.0, 0.0);
                     if (mineTarget26.distanceTo(mineTarget27) <= (Double)this.placeRange.getValue()) {
                        BlockState state7 = client.world.getBlockState(mineTarget25);
                        if (PlacementUtils.blockPosDirectionBase.isPosition8(mineTarget25, Direction.UP)
                           && !state7.isReplaceable()
                           && (!BlockStateUtils.isPosition34(state7, mineTarget25) || client.player.isSneaking())) {
                           int slot245 = Managers.inventoryTracker.getSelectedSlot();
                           stackSlotHelper16.swapToSlot(slot245);
                           PlacementUtils.placeBlock(mineTarget25, Direction.UP, Hand.MAIN_HAND, true, (Boolean)this.rotate.getValue());
                           stackSlotHelper16.swapToSlotWithMode(slot245);
                           this.stopwatchImpl.resetStopwatch(29432, 5265492, (byte)40);
                        }
                     }
                  }

                  if ((Boolean)this.ladder.getValue()) {
                     stackSlotHelper16 = new StackSlotHelper(Items.LADDER, (SwapMode)this.swapAction.getValue()).findTargetSlot();
                     if (stackSlotHelper16.isSlotValid()) {
                        world23 = client.world;
                        BlockPos slot246 = event729.getBlockPos();
                        if (world23.getBlockState(slot246).isReplaceable()) {
                           Direction slot247 = this.createPosition59(event729.getPos());
                           if (slot247 != null) {
                              BlockPos slot248 = event729.getBlockPos().offset(slot247);
                              Vec3d slot249 = client.player.getEyePos();
                              Vec3d slot250 = slot248.toCenterPos();
                              double slot251 = slot247.getOpposite().getVector().getX() * 0.5;
                              double slot252 = slot247.getOpposite().getVector().getZ() * 0.5;
                              double slot253 = slot247.getOpposite().getVector().getY() * 0.5;
                              double slot254 = slot251;
                              Vec3d slot255 = slot250.add(slot254, slot253, slot252);
                              if (slot249.distanceTo(slot255) <= (Double)this.placeRange.getValue()) {
                                 List slot256 = PlacementUtils.surroundBlock7;
                                 BlockPos slot257 = event729.getBlockPos();
                                 slot256.add(slot257);
                                 PlaceEcho.createSetting32().createPosition6(event729.getBlockPos());
                                 int slot258 = Managers.inventoryTracker.getSelectedSlot();
                                 stackSlotHelper16.swapToSlot(slot258);
                                 PlacementUtils.placeBlock(slot248, slot247.getOpposite(), Hand.MAIN_HAND, true, (Boolean)this.rotate.getValue());
                                 stackSlotHelper16.swapToSlotWithMode(slot258);
                                 this.stopwatchImpl.resetStopwatch(29432, 5265492, (byte)40);
                              }
                           }
                        }
                     }
                  }

                  while (event728.hasNext()) {
                     event729 = (Entity)event728.next();
                     if ((!(Boolean)this.crawlingSkip.getValue() || !event729.isCrawling())
                        && (!(Boolean)this.inAirSkip.getValue() || event729.isOnGround())
                        && (!(Boolean)this.collideSkip.getValue() || !CollisionUtils.isBox4(event729, event729.getBoundingBox()))) {
                        continue label1107;
                     }
                  }

                  return;
               }
            }

            if ((Boolean)this.ladder.getValue()) {
               StackSlotHelper stackSlotHelper17 = new StackSlotHelper(Items.LADDER, (SwapMode)this.swapAction.getValue()).findTargetSlot();
               if (stackSlotHelper17.isSlotValid()) {
                  ClientWorld world24 = client.world;
                  BlockPos slot259 = event729.getBlockPos();
                  if (world24.getBlockState(slot259).isReplaceable()) {
                     Direction slot260 = this.createPosition59(event729.getPos());
                     if (slot260 != null) {
                        BlockPos slot261 = event729.getBlockPos().offset(slot260);
                        Vec3d slot262 = client.player.getEyePos();
                        Vec3d slot263 = slot261.toCenterPos();
                        double slot264 = slot260.getOpposite().getVector().getX() * 0.5;
                        double slot265 = slot260.getOpposite().getVector().getZ() * 0.5;
                        double slot266 = slot260.getOpposite().getVector().getY() * 0.5;
                        double slot267 = slot264;
                        Vec3d slot268 = slot263.add(slot267, slot266, slot265);
                        if (slot262.distanceTo(slot268) <= (Double)this.placeRange.getValue()) {
                           List slot269 = PlacementUtils.surroundBlock7;
                           BlockPos slot270 = event729.getBlockPos();
                           slot269.add(slot270);
                           PlaceEcho.createSetting32().createPosition6(event729.getBlockPos());
                           int slot271 = Managers.inventoryTracker.getSelectedSlot();
                           stackSlotHelper17.swapToSlot(slot271);
                           PlacementUtils.placeBlock(slot261, slot260.getOpposite(), Hand.MAIN_HAND, true, (Boolean)this.rotate.getValue());
                           stackSlotHelper17.swapToSlotWithMode(slot271);
                           this.stopwatchImpl.resetStopwatch(29432, 5265492, (byte)40);
                        }
                     }
                  }
               }
            }

            while (event728.hasNext()) {
               event729 = (Entity)event728.next();
               if ((!(Boolean)this.crawlingSkip.getValue() || !event729.isCrawling())
                  && (!(Boolean)this.inAirSkip.getValue() || event729.isOnGround())
                  && (!(Boolean)this.collideSkip.getValue() || !CollisionUtils.isBox4(event729, event729.getBoundingBox()))) {
                  continue label1107;
               }
            }

            return;
         }

         while (event728.hasNext()) {
            event729 = (Entity)event728.next();
            if ((!(Boolean)this.crawlingSkip.getValue() || !event729.isCrawling())
               && (!(Boolean)this.inAirSkip.getValue() || event729.isOnGround())
               && (!(Boolean)this.collideSkip.getValue() || !CollisionUtils.isBox4(event729, event729.getBoundingBox()))) {
               continue label1122;
            }
         }

         return;
      }
   }

   private Direction computePosition37(BlockPos pos) {
      return PlacementUtils.blockPosDirectionBase.isPosition8(pos, Direction.UP) ? Direction.UP : null;
   }

   private Direction getPosition22(BlockPos pos) {
      Direction[] directions = Direction.values();
      int position114 = directions.length;

      for (int index79 = 0; index79 < position114; index79++) {
         Direction direction = directions[index79];
         if (direction != Direction.UP && PlacementUtils.blockPosDirectionBase.isPosition8(pos, direction)) {
            return direction;
         }
      }

      return null;
   }

   private PaintingEntity createPosition58(Box box) {
      ClientWorld position115 = client.world;
      Predicate predicate = new Predicate() {
         @Override
         public boolean test(Object box) {
            return AntiPhase.isEntity23((Entity)box);
         }
      };
      Iterator box7 = position115.getOtherEntities((Entity)null, box, predicate).iterator();

      while (box7.hasNext()) {
         Entity box8 = (Entity)box7.next();
         if (!box8.isRemoved() && box8.getFacing() == Direction.UP) {
            return (PaintingEntity)box8;
         }
      }

      return null;
   }

   private ItemFrameEntity createBox4(Box box) {
      ClientWorld box9 = client.world;
      Predicate predicate = new Predicate() {
         @Override
         public boolean test(Object box) {
            return AntiPhase.isEntity22((Entity)box);
         }
      };
      Iterator box10 = box9.getOtherEntities((Entity)null, box, predicate).iterator();

      while (box10.hasNext()) {
         Entity box11 = (Entity)box10.next();
         if (!box11.isRemoved() && box11.getFacing() == Direction.UP) {
            return (ItemFrameEntity)box11;
         }
      }

      return null;
   }

   boolean isDistance18(Entity friend3) {
      ClientPlayerEntity distance52 = client.player;
      if (!friend3.equals(distance52)) {
         Entity distance53 = client.cameraEntity;
         if (!friend3.equals(distance53)) {
            if ((!(friend3 instanceof LivingEntity) || !((LivingEntity)friend3).isDead()) && friend3.isAlive()) {
               Vec3d distance54 = client.player.getEyePos();
               Vec3d vec = friend3.getPos();
               if (distance54.distanceTo(vec) > ((Float)this.targetRange.getValue()).floatValue()) {
                  return false;
               }

               if (friend3 instanceof PlayerEntity) {
                  if (((PlayerEntity)friend3).isCreative()) {
                     return false;
                  }

                  boolean nextIsFriend;
                  if (!Managers.friendManager.isColor21((PlayerEntity)friend3)) {
                     nextIsFriend = true;
                  } else {
                     nextIsFriend = false;
                  }

                  return nextIsFriend;
               }

               return false;
            }

            return false;
         }
      }

      return false;
   }

   private Direction createPosition59(Vec3d vec) {
      Mutable mutable = new Mutable(vec.getX(), vec.getY(), vec.getZ());
      Vec3d position116 = mutable.toBottomCenterPos();
      double position117 = Double.MAX_VALUE;
      Direction direction = null;
      Direction[] directions = Direction.values();
      int position118 = directions.length;

      for (int index80 = 0; index80 < position118; index80++) {
         Direction position119 = directions[index80];
         if (position119 != Direction.UP && position119 != Direction.DOWN) {
            BlockPos pos = mutable.offset(position119);
            if (PlacementUtils.blockPosDirectionBase.isPosition8(pos, position119.getOpposite())) {
               if ((Boolean)this.onlyHard.getValue()) {
                  if (!BlockUtils.isPosition26(pos)) {
                     continue;
                  }
               } else {
                  BlockState state = client.world.getBlockState(pos);
                  if (state.isReplaceable() || BlockStateUtils.isPosition34(state, pos) && !client.player.isSneaking()) {
                     continue;
                  }
               }

               Box box = createSetting135(position119, mutable);
               if (box != null && !isBox10(box)) {
                  Vec3d distance55 = position116;
                  double distance56 = position119.getOffsetZ() * 0.4F;
                  double distance57 = position119.getOffsetX() * 0.4F;
                  double distance58 = distance55.add(distance57, 0.0, distance56).distanceTo(vec);
                  if (distance58 < position117) {
                     position117 = distance58;
                     direction = position119;
                  }
               }
            }
         }
      }

      return direction;
   }

   static boolean isEntity22(Entity entity23) {
      return entity23 instanceof ItemFrameEntity;
   }

   static boolean isEntity23(Entity entity24) {
      return entity24 instanceof PaintingEntity;
   }

   static boolean isEntity24(ItemStack stack) {
      return stack.getItem() instanceof ItemFrameItem;
   }

   static boolean isEntity25(Entity entity25) {
      boolean targetIsEntity;
      if (!entity25.isSpectator()) {
         targetIsEntity = true;
      } else {
         targetIsEntity = false;
      }

      return targetIsEntity;
   }
}
