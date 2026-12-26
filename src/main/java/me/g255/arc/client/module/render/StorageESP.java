package me.g255.arc.client.module.render;

import java.awt.Color;
import java.util.Iterator;
import net.minecraft.block.BlockState;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.entity.EnderChestBlockEntity;
import net.minecraft.block.entity.FurnaceBlockEntity;
import net.minecraft.block.entity.HopperBlockEntity;
import net.minecraft.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.block.enums.ChestType;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.state.property.Property;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import me.g255.arc.client.model.render.ShapeMode;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.render.BoxRenderer;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.ColorSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.render.Render3DContext;
import me.g255.arc.client.utils.world.CollisionUtils;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class StorageESP extends ClientModule {
   private static StorageESP INSTANCE;
   Setting range = this.registerSetting(new NumberSetting("Range", "The ESP render range", 10.0F, 50.0F, 200.0F));
   Setting module130 = this.registerSetting(new BooleanSetting("Fill", "Fills in the highlight", false));
   Setting chests = this.registerSetting(new BooleanSetting("Chests", "Render players through walls", true));
   Setting chestsColor = this.registerSetting(new ColorSetting("ChestsColor", "The render color for chests", new Color(200, 200, 101), false, false, this::isChestsColorVisible));
   Setting enderChests = this.registerSetting(new BooleanSetting("EnderChests", "Render players through walls", true));
   Setting enderChestsColor = this.registerSetting(new ColorSetting("EnderChestsColor", "The render color for ender chests", new Color(155, 0, 200), false, false, this::isEnderChestsColorVisible));
   Setting shulkers = this.registerSetting(new BooleanSetting("Shulkers", "Render players through walls", true));
   Setting shulkersColor = this.registerSetting(new ColorSetting("ShulkersColor", "The render color for shulkers", new Color(200, 0, 106), false, false, this::isShulkersColorVisible));
   Setting hoppers = this.registerSetting(new BooleanSetting("Hoppers", "Render players through walls", false));
   Setting hoppersColor = this.registerSetting(new ColorSetting("HoppersColor", "The render color for hoppers", new Color(100, 100, 100), false, false, this::isHoppersColorVisible));
   Setting furnaces = this.registerSetting(new BooleanSetting("Furnaces", "Render players through walls", false));
   Setting furnacesColor = this.registerSetting(new ColorSetting("FurnacesColor", "The render color for furnaces", new Color(100, 100, 100), false, false, this::isFurnacesColorVisible));

   public StorageESP() {
      super("StorageESP", "Highlights containers in the world", ModuleCategory.RENDER);
      INSTANCE = this;
   }

   public static StorageESP createSetting19() {
      return INSTANCE;
   }

   @EventListener
   public void computeSetting7(Render3DContext render3DContext) {
      Iterator setting787 = CollisionUtils.getPosition9().iterator();

      while (setting787.hasNext()) {
         BlockEntity blockEntity = (BlockEntity)setting787.next();
         ClientPlayerEntity setting788 = client.player;
         Vec3d vec = blockEntity.getPos().toCenterPos();
         double setting789 = setting788.squaredDistanceTo(vec);
         if (!(setting789 > ((NumberSetting)this.range).computeConfig9())) {
            Color color = this.createColor6(blockEntity);
            if (color != null) {
               double setting790 = MathHelper.clamp(1.0 - setting789 / ((NumberSetting)this.range).computeConfig9(), 0.0, 1.0);
               BlockPos pos = blockEntity.getPos();
               if (blockEntity instanceof ChestBlockEntity) {
                  double setting791 = pos.getX() + 0.06;
                  double setting792 = pos.getY();
                  double setting793 = pos.getZ() + 0.06;
                  double setting794 = pos.getX() + 0.94;
                  double setting795 = pos.getY() + 0.875;
                  double setting796 = pos.getZ() + 0.94;
                  BlockState state2 = blockEntity.getCachedState();
                  EnumProperty enumProperty = ChestBlock.CHEST_TYPE;
                  if (state2.contains((Property)enumProperty)) {
                     DirectionProperty directionProperty = ChestBlock.FACING;
                     Direction direction = (Direction)state2.get((Property)directionProperty);
                     EnumProperty enumProperty2 = ChestBlock.CHEST_TYPE;
                     ChestType chestType = (ChestType)state2.get((Property)enumProperty2);
                     if (chestType == ChestType.RIGHT) {
                        direction = direction.rotateYCounterclockwise();
                        if (direction.getOffsetX() < 0) {
                           setting791 += direction.getOffsetX();
                        } else {
                           setting794 += direction.getOffsetX();
                        }

                        if (direction.getOffsetZ() < 0) {
                           setting793 += direction.getOffsetZ();
                        } else {
                           setting796 += direction.getOffsetZ();
                        }

                        Color color258 = new Color(color.getRed(), color.getGreen(), color.getBlue(), (int)(30.0 * setting790));
                        Color color259 = new Color(color.getRed(), color.getGreen(), color.getBlue(), (int)(72.0 * setting790));
                        Box box = new Box(setting791, setting792, setting793, setting794, setting795, setting796);
                        BoxRenderer boxRenderer2 = render3DContext.boxRenderer;
                        ShapeMode shapeMode = (Boolean)this.module130.getValue() ? ShapeMode.SIDE : ShapeMode.Lines;
                        boxRenderer2.computeColor16(box, color258, color259, shapeMode, 0);
                     } else if (chestType == ChestType.LEFT) {
                        direction = direction.rotateYClockwise();
                        if (direction.getOffsetX() < 0) {
                           setting791 += direction.getOffsetX();
                        } else {
                           setting794 += direction.getOffsetX();
                        }

                        if (direction.getOffsetZ() < 0) {
                           setting793 += direction.getOffsetZ();
                        } else {
                           setting796 += direction.getOffsetZ();
                        }

                        Color color260 = new Color(color.getRed(), color.getGreen(), color.getBlue(), (int)(30.0 * setting790));
                        Color color261 = new Color(color.getRed(), color.getGreen(), color.getBlue(), (int)(72.0 * setting790));
                        Box color262 = new Box(setting791, setting792, setting793, setting794, setting795, setting796);
                        BoxRenderer boxRenderer3 = render3DContext.boxRenderer;
                        ShapeMode shapeMode2 = (Boolean)this.module130.getValue() ? ShapeMode.SIDE : ShapeMode.Lines;
                        boxRenderer3.computeColor16(color262, color260, color261, shapeMode2, 0);
                     } else if (chestType == ChestType.SINGLE) {
                        Color color263 = new Color(color.getRed(), color.getGreen(), color.getBlue(), (int)(30.0 * setting790));
                        Color color264 = new Color(color.getRed(), color.getGreen(), color.getBlue(), (int)(72.0 * setting790));
                        Box color265 = new Box(setting791, setting792, setting793, setting794, setting795, setting796);
                        BoxRenderer boxRenderer4 = render3DContext.boxRenderer;
                        ShapeMode shapeMode3 = (Boolean)this.module130.getValue() ? ShapeMode.SIDE : ShapeMode.Lines;
                        boxRenderer4.computeColor16(color265, color263, color264, shapeMode3, 0);
                     }
                  }
               } else if (blockEntity instanceof EnderChestBlockEntity) {
                  double color266 = pos.getX() + 0.06;
                  double color267 = pos.getY();
                  double color268 = pos.getZ() + 0.06;
                  double color269 = pos.getX() + 0.94;
                  double color270 = pos.getY() + 0.875;
                  double color271 = pos.getZ() + 0.94;
                  Color color272 = new Color(color.getRed(), color.getGreen(), color.getBlue(), (int)(30.0 * setting790));
                  Color color273 = new Color(color.getRed(), color.getGreen(), color.getBlue(), (int)(72.0 * setting790));
                  Box color274 = new Box(color266, color267, color268, color269, color270, color271);
                  BoxRenderer boxRenderer5 = render3DContext.boxRenderer;
                  ShapeMode shapeMode4 = (Boolean)this.module130.getValue() ? ShapeMode.SIDE : ShapeMode.Lines;
                  boxRenderer5.computeColor16(color274, color272, color273, shapeMode4, 0);
               } else {
                  Color color275 = new Color(color.getRed(), color.getGreen(), color.getBlue(), (int)(30.0 * setting790));
                  Color color276 = new Color(color.getRed(), color.getGreen(), color.getBlue(), (int)(72.0 * setting790));
                  render3DContext.boxRenderer.computeColor15(pos, color275, color276, (Boolean)this.module130.getValue() ? ShapeMode.SIDE : ShapeMode.Lines);
               }
            }
         }
      }
   }

   public Color createColor6(BlockEntity blockEntity) {
      if (blockEntity instanceof ChestBlockEntity) {
         return (Boolean)this.chests.getValue() ? (Color)this.chestsColor.getValue() : null;
      } else if (blockEntity instanceof EnderChestBlockEntity) {
         return (Boolean)this.enderChests.getValue() ? (Color)this.enderChestsColor.getValue() : null;
      } else if (blockEntity instanceof ShulkerBoxBlockEntity) {
         return (Boolean)this.shulkers.getValue() ? (Color)this.shulkersColor.getValue() : null;
      } else if (blockEntity instanceof HopperBlockEntity) {
         return (Boolean)this.hoppers.getValue() ? (Color)this.hoppersColor.getValue() : null;
      } else if (blockEntity instanceof FurnaceBlockEntity) {
         return (Boolean)this.furnaces.getValue() ? (Color)this.furnacesColor.getValue() : null;
      } else {
         return null;
      }
   }

   private Boolean isFurnacesColorVisible() {
      return (Boolean)this.furnaces.getValue();
   }

   private Boolean isHoppersColorVisible() {
      return (Boolean)this.hoppers.getValue();
   }

   private Boolean isShulkersColorVisible() {
      return (Boolean)this.shulkers.getValue();
   }

   private Boolean isEnderChestsColorVisible() {
      return (Boolean)this.enderChests.getValue();
   }

   private Boolean isChestsColorVisible() {
      return (Boolean)this.chests.getValue();
   }
}
