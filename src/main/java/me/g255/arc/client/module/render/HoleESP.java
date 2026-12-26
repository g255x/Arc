package me.g255.arc.client.module.render;

import java.awt.Color;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.util.math.Box;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.model.ObsidianObsidianBedrockMode;
import me.g255.arc.client.model.render.ShapeMode;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.ColorSetting;
import me.g255.arc.client.setting.EnumSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.EasingAnimation;
import me.g255.arc.client.utils.render.ColorUtils;
import me.g255.arc.client.utils.render.HoleESPHelper;
import me.g255.arc.client.utils.render.Render3DContext;
import me.g255.arc.client.utils.world.BlockPosBoxHelper;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class HoleESP extends ClientModule {
   private static HoleESP INSTANCE;
   private final Map map = new HashMap();
   Setting range = this.registerSetting(new NumberSetting("Range", "Range to display holes", 3.0F, 5.0F, 25.0F));
   Setting shape = this.registerSetting(new EnumSetting("Shape", "Box rendering mode", ShapeMode.SIDE, ShapeMode.values()));
   Setting cross = this.registerSetting(new BooleanSetting("Cross", "Renders a cross on the floor of the hole", false));
   Setting size = this.registerSetting(new NumberSetting("Size", "Render height of holes", -1.0F, 1.0F, 2.0F));
   Setting ignoreSelf = this.registerSetting(new BooleanSetting("IgnoreSelf", "Ignores the hole the player is standing in", false));
   Setting obsidian = this.registerSetting(new BooleanSetting("Obsidian", "Displays obsidian holes", true));
   Setting obsidianBedrock = this.registerSetting(new BooleanSetting("Obsidian-Bedrock", "Displays mixed obsidian and bedrock holes", true));
   Setting doubleSetting = this.registerSetting(new BooleanSetting("Double", "Displays double holes where the player can stand in the middle of two blocks to block explosion damage", false));
   Setting surroundBlock4 = this.registerSetting(new BooleanSetting("Quad", "Displays quad holes where the player can stand in the middle of four blocks to block explosion damage", false));
   Setting voidSetting = this.registerSetting(new BooleanSetting("Void", "Displays void holes in the world", false));
   Setting obsidianColor = this.registerSetting(new ColorSetting("ObsidianColor", "The color for rendering obsidian holes", new Color(255, 0, 0, 80), this::isObsidianColorVisible));
   Setting obsidianBedrockColor = this.registerSetting(new ColorSetting("Obsidian-BedrockColor", "The color for rendering mixed holes", new Color(255, 255, 0, 80), this::isObsidianBedrockColorVisible));
   Setting bedrockColor = this.registerSetting(new ColorSetting("BedrockColor", "The color for rendering bedrock holes", new Color(0, 255, 0, 80)));
   Setting voidColor = this.registerSetting(new ColorSetting("VoidColor", "The color for rendering bedrock holes", new Color(255, 0, 0, 140), this::isVoidColorVisible));
   Setting obsidianBottom = this.registerSetting(new ColorSetting("ObsidianBottom", "The color for rendering obsidian holes", new Color(255, 0, 0, 80), this::isObsidianBottomVisible));
   Setting obsidianBedrockBottom = this.registerSetting(new ColorSetting("Obsidian-BedrockBottom", "The color for rendering mixed holes", new Color(255, 255, 0, 80), this::isObsidianBedrockBottomVisible));
   Setting bedrockBottom = this.registerSetting(new ColorSetting("BedrockBottom", "The color for rendering bedrock holes", new Color(0, 255, 0, 80)));
   Setting voidBottom = this.registerSetting(new ColorSetting("VoidBottom", "The color for rendering bedrock holes", new Color(255, 0, 0, 140), this::isVoidBottomVisible));
   Setting fadeTime = this.registerSetting(new NumberSetting("Fade-Time", "Timer for the fade", 0, 300, 1000));

   public HoleESP() {
      super("HoleESP", "Displays nearby blast resistant holes", ModuleCategory.RENDER);
      INSTANCE = this;
   }

   public static HoleESP createSurroundBlock9() {
      return INSTANCE;
   }

   @Override
   public void enable() {
      this.map.clear();
   }

   @EventListener
   public void createEvent58(Render3DContext render3DContext) {
      if (client.player != null) {
         Iterator event1439 = Managers.blockPosWorldManager.computeSurroundBlock().iterator();

         while (event1439.hasNext()) {
            BlockPosBoxHelper blockPosBoxHelper = (BlockPosBoxHelper)event1439.next();
            if (!this.isColor24(this.map.keySet(), blockPosBoxHelper)) {
               EasingAnimation unidentifiedHelper7 = new EasingAnimation(false, ((Integer)this.fadeTime.getValue()).intValue());
               this.map.put(blockPosBoxHelper, unidentifiedHelper7);
            }
         }

         event1439 = this.map.entrySet().iterator();

         while (event1439.hasNext()) {
            Entry entry = (Entry)event1439.next();
            BlockPosBoxHelper blockPosBoxHelper2 = (BlockPosBoxHelper)entry.getKey();
            if (blockPosBoxHelper2.computeSurroundBlock3(client.player) > ((NumberSetting)this.range).computeConfig9()) {
               ((EasingAnimation)entry.getValue()).setReverse(false);
            } else {
               label85: {
                  if ((Boolean)this.ignoreSelf.getValue()) {
                     Box surroundBlock110 = client.player.getBoundingBox();
                     Box box = blockPosBoxHelper2.createSurroundBlock6(0.5);
                     if (surroundBlock110.intersects(box)) {
                        ((EasingAnimation)entry.getValue()).setReverse(false);
                        break label85;
                     }
                  }

                  if ((!blockPosBoxHelper2.isPosition40() && !blockPosBoxHelper2.isPosition41() || (Boolean)this.doubleSetting.getValue())
                     && (!blockPosBoxHelper2.isSurroundBlock3() || (Boolean)this.surroundBlock4.getValue())
                     && (blockPosBoxHelper2.getObsidianObsidianBedrockMode() != ObsidianObsidianBedrockMode.SURROUNDBLOCK || (Boolean)this.voidSetting.getValue())
                     && (blockPosBoxHelper2.getObsidianObsidianBedrockMode() != ObsidianObsidianBedrockMode.OBSIDIAN || (Boolean)this.obsidian.getValue())
                     && (blockPosBoxHelper2.getObsidianObsidianBedrockMode() != ObsidianObsidianBedrockMode.OBSIDIAN_BEDROCK || (Boolean)this.obsidianBedrock.getValue())) {
                     ((EasingAnimation)entry.getValue()).setReverse(this.isColor24(Managers.blockPosWorldManager.computeSurroundBlock(), blockPosBoxHelper2));
                  } else {
                     ((EasingAnimation)entry.getValue()).setReverse(false);
                  }
               }
            }

            if (!(((EasingAnimation)entry.getValue()).getEasedProgress() < 0.01F)) {
               Color color = this.createSurroundBlock10(blockPosBoxHelper2.getObsidianObsidianBedrockMode());
               Color surroundBlock111 = this.createSurroundBlock11(blockPosBoxHelper2.getObsidianObsidianBedrockMode());
               int surroundBlock112 = (int)(color.getAlpha() * ((EasingAnimation)entry.getValue()).getEasedProgress());
               int surroundBlock113 = (int)(surroundBlock111.getAlpha() * ((EasingAnimation)entry.getValue()).getEasedProgress());
               this.setSurroundBlock(render3DContext, blockPosBoxHelper2, ColorUtils.withAlpha(color, surroundBlock112), ColorUtils.withAlpha(surroundBlock111, surroundBlock113));
            }
         }
      }
   }

   private void setSurroundBlock(Render3DContext render3DContext, BlockPosBoxHelper blockPosBoxHelper, Color color, Color surroundBlock114) {
      Box box = blockPosBoxHelper.createSurroundBlock6(((Float)this.size.getValue()).floatValue());
      render3DContext.boxRenderer.getColor15(box, (ShapeMode)this.shape.getValue(), color, surroundBlock114);
      if ((Boolean)this.cross.getValue()) {
         render3DContext.boxRenderer.computeMatrix9(box.maxX, box.minY, box.minZ, box.minX, box.minY, box.maxZ, surroundBlock114);
         render3DContext.boxRenderer.computeMatrix9(box.minX, box.minY, box.minZ, box.maxX, box.minY, box.maxZ, surroundBlock114);
      }
   }

   private boolean isColor24(Set set, BlockPosBoxHelper blockPosBoxHelper) {
      Stream color175 = set.stream();
      final BlockPosBoxHelper blockPosBoxHelper2 = blockPosBoxHelper;
      Predicate predicate = new Predicate() {
         @Override
         public boolean test(Object set) {
            return HoleESP.isSurroundBlock9(blockPosBoxHelper2, (BlockPosBoxHelper)set);
         }
      };
      return color175.anyMatch(predicate);
   }

   // $VF: Unable to simplify switch on enum
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   private Color createSurroundBlock10(ObsidianObsidianBedrockMode obsidianObsidianBedrockMode) {
      return switch (HoleESPHelper.surroundBlock6[obsidianObsidianBedrockMode.ordinal()]) {
         case 1 -> (Color)this.obsidianColor.getValue();
         case 2 -> (Color)this.obsidianBedrockColor.getValue();
         case 3 -> (Color)this.bedrockColor.getValue();
         case 4 -> (Color)this.voidColor.getValue();
         default -> throw new MatchException(null, null);
      };
   }

   // $VF: Unable to simplify switch on enum
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   private Color createSurroundBlock11(ObsidianObsidianBedrockMode obsidianObsidianBedrockMode) {
      return switch (HoleESPHelper.surroundBlock6[obsidianObsidianBedrockMode.ordinal()]) {
         case 1 -> (Color)this.obsidianBottom.getValue();
         case 2 -> (Color)this.obsidianBedrockBottom.getValue();
         case 3 -> (Color)this.bedrockBottom.getValue();
         case 4 -> (Color)this.voidBottom.getValue();
         default -> throw new MatchException(null, null);
      };
   }

   public double createSurroundBlock12() {
      return ((Float)this.range.getValue()).floatValue();
   }

   static boolean isSurroundBlock9(BlockPosBoxHelper blockPosBoxHelper, BlockPosBoxHelper blockPosBoxHelper2) {
      if (blockPosBoxHelper2.isPosition40() != blockPosBoxHelper.isPosition40() || blockPosBoxHelper2.isPosition41() != blockPosBoxHelper.isPosition41() || blockPosBoxHelper2.isSurroundBlock3() != blockPosBoxHelper.isSurroundBlock3() || blockPosBoxHelper2.isDistance13() != blockPosBoxHelper.isDistance13()) {
         return false;
      } else {
         return blockPosBoxHelper.getObsidianObsidianBedrockMode() != blockPosBoxHelper2.getObsidianObsidianBedrockMode() ? false : blockPosBoxHelper.equals(blockPosBoxHelper2);
      }
   }

   private Boolean isVoidBottomVisible() {
      return (Boolean)this.voidSetting.getValue();
   }

   private Boolean isObsidianBedrockBottomVisible() {
      return (Boolean)this.obsidianBedrock.getValue();
   }

   private Boolean isObsidianBottomVisible() {
      return (Boolean)this.obsidian.getValue();
   }

   private Boolean isVoidColorVisible() {
      return (Boolean)this.voidSetting.getValue();
   }

   private Boolean isObsidianBedrockColorVisible() {
      return (Boolean)this.obsidianBedrock.getValue();
   }

   private Boolean isObsidianColorVisible() {
      return (Boolean)this.obsidian.getValue();
   }
}
