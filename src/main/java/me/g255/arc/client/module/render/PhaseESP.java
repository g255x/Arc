package me.g255.arc.client.module.render;

import java.awt.Color;
import net.minecraft.block.BlockState;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import me.g255.arc.client.model.render.ShapeMode;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.ColorSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.render.Render3DContext;
import me.g255.arc.client.utils.world.BlockUtils;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class PhaseESP extends ClientModule {
   Setting line = this.registerSetting(new BooleanSetting("Line", "Renders line phase blocks", true));
   Setting width = this.registerSetting(new NumberSetting("Width", "The line width of the render", 1.0F, 1.0F, 5.0F));
   Setting diagonal = this.registerSetting(new BooleanSetting("Diagonal", "Renders safe diagonal phase blocks", true));
   Setting surroundBlock5 = this.registerSetting(new BooleanSetting("Safe", "Highlights safe phase blocks", false));
   Setting unsafeColor = this.registerSetting(new ColorSetting("UnsafeColor", "The color for rendering unsafe phase blocks", new Color(255, 0, 0, 50), true, false));
   Setting obsidianColor = this.registerSetting(new ColorSetting("ObsidianColor", "The color for rendering obsidian phase blocks", new Color(255, 255, 0, 50), true, false, this::isObsidianColorVisible));
   Setting bedrockColor = this.registerSetting(new ColorSetting("BedrockColor", "The color for rendering bedrock phase blocks", new Color(0, 255, 0, 50), true, false, this::isBedrockColorVisible));

   public PhaseESP() {
      super("PhaseESP", "Displays safe phase blocks", ModuleCategory.RENDER);
   }

   @EventListener
   public void createSurroundBlock14(Render3DContext render3DContext) {
      if (client.player != null && client.world != null && client.player.isOnGround()) {
         BlockPos pos = client.player.getBlockPos();
         Vec3d vec = client.player.getPos();
         double event1477 = vec.getX() - pos.getX();
         double event1478 = vec.getZ() - pos.getZ();

         for (Direction direction : Direction.values()) {
            if (direction.getAxis().isHorizontal()) {
               BlockPos event1479 = pos.offset(direction);
               if (!client.world.getBlockState(event1479).isReplaceable()) {
                  Color color = this.createColor56(event1479);
                  if (color != null) {
                     double color195 = event1479.getX();
                     double color196 = event1479.getY();
                     double color197 = event1479.getZ();
                     Box box = new Box(color195, color196, color197, color195 + 1.0, color196 + 0.01, color197 + 1.0);
                     if (direction == Direction.EAST && event1477 >= 0.65) {
                        if (!(Boolean)this.line.getValue()) {
                           render3DContext.boxRenderer.computeColor16(box, color, color, ShapeMode.SIDE, 0);
                        } else {
                           render3DContext.boxRenderer.computeColor10(color195, color196, color197, color195, color196, color197 + 1.0, color, ((Float)this.width.getValue()).floatValue());
                        }
                     } else if (direction == Direction.WEST && event1477 <= 0.35) {
                        if (!(Boolean)this.line.getValue()) {
                           render3DContext.boxRenderer.computeColor16(box, color, color, ShapeMode.SIDE, 0);
                        } else {
                           render3DContext.boxRenderer.computeColor10(color195 + 1.0, color196, color197, color195 + 1.0, color196, color197 + 1.0, color, ((Float)this.width.getValue()).floatValue());
                        }
                     } else if (direction == Direction.SOUTH && event1478 >= 0.65) {
                        if (!(Boolean)this.line.getValue()) {
                           render3DContext.boxRenderer.computeColor16(box, color, color, ShapeMode.SIDE, 0);
                        } else {
                           render3DContext.boxRenderer.computeColor10(color195, color196, color197, color195 + 1.0, color196, color197, color, ((Float)this.width.getValue()).floatValue());
                        }
                     } else if (direction == Direction.NORTH && event1478 <= 0.35) {
                        if (!(Boolean)this.line.getValue()) {
                           render3DContext.boxRenderer.computeColor16(box, color, color, ShapeMode.SIDE, 0);
                        } else {
                           render3DContext.boxRenderer.computeColor10(color195, color196, color197 + 1.0, color195 + 1.0, color196, color197 + 1.0, color, ((Float)this.width.getValue()).floatValue());
                        }
                     }
                  }
               }
            }
         }

         if ((Boolean)this.diagonal.getValue()) {
            double color198 = pos.getX();
            double color199 = pos.getY();
            double color200 = pos.getZ();
            Direction color201 = Direction.WEST;
            BlockPos color202 = pos.offset(color201);
            Direction color203 = Direction.NORTH;
            BlockPos color204 = color202.offset(color203);
            Color color205 = this.createColor56(color204);
            if (color205 != null && event1477 <= 0.35 && event1478 <= 0.35) {
               if (!(Boolean)this.line.getValue()) {
                  Box color206 = new Box(color204.getX(), color204.getY(), color204.getZ(), color204.getX() + 1, color204.getY() + 0.01, color204.getZ() + 1);
                  render3DContext.boxRenderer.computeColor16(color206, color205, color205, ShapeMode.SIDE, 0);
               } else {
                  render3DContext.boxRenderer.computeColor10(color198, color199, color200, color198, color199 + 1.0, color200, color205, ((Float)this.width.getValue()).floatValue());
               }
            }

            Direction color207 = Direction.WEST;
            color202 = pos.offset(color207);
            Direction color208 = Direction.SOUTH;
            color204 = color202.offset(color208);
            Color color209 = this.createColor56(color204);
            if (color209 != null && event1477 <= 0.35 && event1478 >= 0.65) {
               if (!(Boolean)this.line.getValue()) {
                  Box color210 = new Box(color204.getX(), color204.getY(), color204.getZ(), color204.getX() + 1, color204.getY() + 0.01, color204.getZ() + 1);
                  render3DContext.boxRenderer.computeColor16(color210, color209, color209, ShapeMode.SIDE, 0);
               } else {
                  render3DContext.boxRenderer.computeColor10(color198, color199, color200 + 1.0, color198, color199 + 1.0, color200 + 1.0, color209, ((Float)this.width.getValue()).floatValue());
               }
            }

            Direction color211 = Direction.EAST;
            color202 = pos.offset(color211);
            Direction color212 = Direction.NORTH;
            color204 = color202.offset(color212);
            Color color213 = this.createColor56(color204);
            if (color213 != null && event1477 >= 0.65 && event1478 <= 0.35) {
               if (!(Boolean)this.line.getValue()) {
                  Box color214 = new Box(color204.getX(), color204.getY(), color204.getZ(), color204.getX() + 1, color204.getY() + 0.01, color204.getZ() + 1);
                  render3DContext.boxRenderer.computeColor16(color214, color213, color213, ShapeMode.SIDE, 0);
               } else {
                  render3DContext.boxRenderer.computeColor10(color198 + 1.0, color199, color200, color198 + 1.0, color199 + 1.0, color200, color213, ((Float)this.width.getValue()).floatValue());
               }
            }

            Direction color215 = Direction.EAST;
            color202 = pos.offset(color215);
            Direction color216 = Direction.SOUTH;
            color204 = color202.offset(color216);
            Color color217 = this.createColor56(color204);
            if (color217 != null && event1477 >= 0.65 && event1478 >= 0.65) {
               if (!(Boolean)this.line.getValue()) {
                  Box color218 = new Box(color204.getX(), color204.getY(), color204.getZ(), color204.getX() + 1, color204.getY() + 0.01, color204.getZ() + 1);
                  render3DContext.boxRenderer.computeColor16(color218, color217, color217, ShapeMode.SIDE, 0);
               } else {
                  render3DContext.boxRenderer.computeColor10(color198 + 1.0, color199, color200 + 1.0, color198 + 1.0, color199 + 1.0, color200 + 1.0, color217, ((Float)this.width.getValue()).floatValue());
               }
            }
         }
      }
   }

   private Color createColor56(BlockPos pos) {
      if (client.world.getBlockState(pos).isAir()) {
         return null;
      }

      ClientWorld surroundBlock115 = client.world;
      BlockPos surroundBlock116 = pos.down();
      BlockState state = surroundBlock115.getBlockState(surroundBlock116);
      Color color = null;
      if (state.isReplaceable()) {
         color = (Color)this.unsafeColor.getValue();
      } else if ((Boolean)this.surroundBlock5.getValue()) {
         if (BlockUtils.isPosition23(state.getBlock())) {
            color = (Color)this.bedrockColor.getValue();
         } else {
            color = (Color)this.obsidianColor.getValue();
         }
      }

      return color;
   }

   private Boolean isBedrockColorVisible() {
      return (Boolean)this.surroundBlock5.getValue();
   }

   private Boolean isObsidianColorVisible() {
      return (Boolean)this.surroundBlock5.getValue();
   }
}
