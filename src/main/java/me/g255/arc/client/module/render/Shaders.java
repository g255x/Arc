package me.g255.arc.client.module.render;

import com.mojang.blaze3d.platform.GlStateManager;
import java.awt.Color;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.util.Iterator;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.entity.EnderChestBlockEntity;
import net.minecraft.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import com.mojang.blaze3d.platform.TextureUtil;
import net.minecraft.resource.Resource;
import net.minecraft.util.Identifier;
import org.lwjgl.opengl.GL32C;
import org.lwjgl.stb.STBImage;
import org.lwjgl.system.MemoryStack;
import net.minecraft.client.render.block.entity.BlockEntityRenderDispatcher;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.thrown.EnderPearlEntity;
import net.minecraft.entity.projectile.thrown.ExperienceBottleEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import me.g255.arc.client.Bootstrap;
import me.g255.arc.client.event.EventPhase;
import me.g255.arc.client.event.OnGameJoinEvent;
import me.g255.arc.client.event.UnknownEvent3;
import me.g255.arc.client.event.render.HasOutlineEvent;
import me.g255.arc.client.event.render.RenderEvent3;
import me.g255.arc.client.event.render.RenderEvent7;
import me.g255.arc.client.event.render.RenderFirstPersonItem_2Event;
import me.g255.arc.client.event.render.RenderLabelIfPresentEvent;
import me.g255.arc.client.event.render.RenderPreEvent;
import me.g255.arc.client.event.render.RenderWorldEvent;
import me.g255.arc.client.event.render.RenderWorld_2Event;
import me.g255.arc.client.manager.FramebufferBuilderHelper;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.manager.RenderUtils;
import me.g255.arc.client.mixin.GameRendererMixin;
import me.g255.arc.client.mixin.WorldRendererMixin;
import me.g255.arc.client.model.render.ShadersCustomBloomMode;
import me.g255.arc.client.model.render.ShadersDefaultGradientMode;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ColorHelper;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.module.player.Freecam;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.ColorSetting;
import me.g255.arc.client.setting.EnumSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.StopwatchImpl;
import me.g255.arc.client.utils.world.BoxEntityUtils;
import me.g255.arc.client.utils.world.CollisionUtils;
import me.g255.arc.client.eventbus.annotation.EventListener;
import me.g255.arc.client.satin.ManagedShaderEffect;

public class Shaders extends ClientModule {
   private static Shaders INSTANCE;
   Setting renderDistance = this.registerSetting(new NumberSetting("RenderDistance", "The shader render range", 0.0F, 50.0F, 200.0F));
   Setting texture = this.registerSetting(new BooleanSetting("Texture", "Renders the entity model texture", true));
   Setting outline = this.registerSetting(new EnumSetting("Outline", "Adds an outline around the shader", ShadersCustomBloomMode.Default, ShadersCustomBloomMode.values()));
   Setting syncColor = this.registerSetting(new BooleanSetting("SyncColor", "Use fill color", true, this::isSyncColorVisible));
   public Setting width = this.registerSetting(new NumberSetting("Width", "The outline width", 0.1F, 1.5F, 10.0F, this::isWidthVisible));
   public Setting fastOutline = this.registerSetting(new BooleanSetting("FastOutline", "Faster outline calculations", false, this::isFastOutlineVisible));
   public Setting quality = this.registerSetting(new NumberSetting("Quality", "The outline pixel quality", 2, 10, 32, this::isQualityVisible));
   public Setting steps = this.registerSetting(new NumberSetting("Steps", "The number of steps for finding edges", 2, 4, 32, this::isStepsVisible));
   public Setting module127 = this.registerSetting(new BooleanSetting("Glow", "Glow outline", false, this::isGlowVisible));
   public Setting inner = this.registerSetting(new BooleanSetting("Inner", "Inner glow", false, this::isInnerVisible));
   public Setting glowFactor = this.registerSetting(new NumberSetting("GlowFactor", "The glow radius", 0.1F, 1.0F, 3.0F, this::isGlowFactorVisible));
   Setting setting96 = this.registerSetting(new EnumSetting("Fill", "The shader mode", ShadersDefaultGradientMode.DEFAULT, ShadersDefaultGradientMode.values()));
   Setting speed = this.registerSetting(new NumberSetting("Speed", "The gradient speed factor", 0.01F, 1.5F, 10.0F));
   Setting setting95 = this.registerSetting(new BooleanSetting("Dots", "Hacker esp", false));
   Setting dotRadius = this.registerSetting(new NumberSetting("DotRadius", "Width between the dots", 5, 8, 16, this::isDotRadiusVisible));
   Setting fillColor = this.registerSetting(createColorSetting("FillColor", "The gradient color of the shader", createSetting(), true, this::isFillColorVisible));
   Setting factor = this.registerSetting(new NumberSetting("Factor", "The gradient factor", 0.1F, 1.0F, 2.0F, this::isFactorVisible));
   Setting saturation = this.registerSetting(new NumberSetting("Saturation", "Rainbow saturation", 0.0F, 1.0F, 1.0F, this::isSaturationVisible));
   Setting brightness = this.registerSetting(new NumberSetting("Brightness", "Rainbow brightness", 0.0F, 1.0F, 1.0F, this::isBrightnessVisible));
   Setting image = this.registerSetting(new BooleanSetting("Image", "Image shader", false));
   Setting prevFriend = this.registerSetting(new BooleanSetting("Mix", "Mixes the image with the shader colors", true, this::isMixVisible));
   Setting mixFactor = this.registerSetting(new NumberSetting("MixFactor", "The mix image factor", 0.0F, 0.5F, 1.0F, this::isMixFactorVisible));
   Setting opacity = this.registerSetting(new NumberSetting("Opacity", "The transparency of the fill", 0.0F, 0.35F, 1.0F));
   Setting hands = this.registerSetting(new BooleanSetting("Hands", "Render shaders on first-person hands", true));
   Setting handsColor = this.registerSetting(createColorSetting("HandsColor", "The color of the shader", new Color(0, 100, 255), this::isHandsColorVisible));
   Setting crystal76 = this.registerSetting(new BooleanSetting("Self", "Render shaders on the player", true));
   Setting selfColor = this.registerSetting(createColorSetting("SelfColor", "The render color for self", new Color(200, 60, 60), this::isSelfColorVisible));
   Setting players = this.registerSetting(new BooleanSetting("Players", "Render shaders on other players", true));
   Setting friendsColor = this.registerSetting(new BooleanSetting("FriendsColor", "Render shaders on friends", true));
   Setting playersColor = this.registerSetting(createColorSetting("PlayersColor", "The render color for players", new Color(200, 60, 60), this::isPlayersColorVisible));
   Setting monsters = this.registerSetting(new BooleanSetting("Monsters", "Render shaders on monsters", true));
   Setting monstersColor = this.registerSetting(createColorSetting("MonstersColor", "The render color for monsters", new Color(200, 60, 60), this::isMonstersColorVisible));
   Setting animals = this.registerSetting(new BooleanSetting("Animals", "Render shaders on animals", true));
   Setting animalsColor = this.registerSetting(createColorSetting("AnimalsColor", "The render color for animals", new Color(0, 200, 0), this::isAnimalsColorVisible));
   Setting items = this.registerSetting(new BooleanSetting("Items", "Render shaders on items", true));
   Setting itemsColor = this.registerSetting(createColorSetting("ItemsColor", "The render color for items", new Color(200, 100, 0), this::isItemsColorVisible));
   Setting crystals = this.registerSetting(new BooleanSetting("Crystals", "Render shaders on crystals", true));
   Setting crystalsColor = this.registerSetting(createColorSetting("CrystalsColor", "The render color for end crystals", new Color(200, 100, 200), this::isCrystalsColorVisible));
   Setting projectiles = this.registerSetting(new BooleanSetting("Projectiles", "Render shaders on projectiles", true));
   Setting projectilesColor = this.registerSetting(createColorSetting("ProjectilesColor", "The render color for projectiles", new Color(200, 100, 200), this::isProjectilesColorVisible));
   Setting chests = this.registerSetting(new BooleanSetting("Chests", "Render chests through walls", false));
   Setting chestsColor = this.registerSetting(createColorSetting("ChestsColor", "The render color for chests", new Color(200, 200, 101), false, this::isChestsColorVisible));
   Setting enderChests = this.registerSetting(new BooleanSetting("EnderChests", "Render ender chests through walls", false));
   Setting enderChestsColor = this.registerSetting(createColorSetting("EnderChestsColor", "The render color for ender chests", new Color(155, 0, 200), false, this::isEnderChestsColorVisible));
   Setting shulkers = this.registerSetting(new BooleanSetting("Shulkers", "Render shulkers through walls", false));
   Setting shulkersColor = this.registerSetting(createColorSetting("ShulkersColor", "The render color for shulkers", new Color(200, 0, 106), false, this::isShulkersColorVisible));
   StopwatchImpl stopwatchImpl = new StopwatchImpl();
   private float crystal75;
   private int setting94;
   public static boolean isCrystal43;

   public Shaders() {
      super("Shaders", "Renders shaders over entities", ModuleCategory.RENDER);
      INSTANCE = this;
   }

   public static Shaders createShader19() {
      return INSTANCE;
   }

   @Override
   public void onDisable() {
      if ((Boolean)this.image.getValue()) {
         this.createSetting66();
      }

      isCrystal43 = false;
   }

   @Override
   public void enable() {
      isCrystal43 = false;
   }

   @EventListener
   public void computeSetting23(UnknownEvent3 unknownEvent3) {
      if (client.player != null) {
         if (unknownEvent3.getSetting() == this.image && (Boolean)this.image.getValue() && unknownEvent3.getEventPhase() == EventPhase.otherEVENT) {
            this.createSetting66();
         }
      }
   }

   @EventListener
   public void onOnGameJoin(OnGameJoinEvent onGameJoinEvent) {
      if ((Boolean)this.image.getValue()) {
         this.createSetting66();
      }
   }

   @EventListener
   public void onRenderWorld(RenderWorldEvent renderWorldEvent) {
      if (!((Float)this.renderDistance.getValue() <= 0.0F)) {
         ManagedShaderEffect managedShaderEffect = Managers.framebufferBuilderHelper.getManagedShaderEffect();
         FramebufferBuilderHelper event1505 = Managers.framebufferBuilderHelper;
         ManagedShaderEffect event1506 = managedShaderEffect;
         ManagedShaderEffect event1507 = managedShaderEffect;
         final RenderWorldEvent renderWorldEvent2 = renderWorldEvent;
         final ManagedShaderEffect managedShaderEffect2 = event1507;
         final Shaders shaders2 = this;
         Runnable event1508 = new Runnable() {
            @Override
            public void run() {
               shaders2.setEvent13(managedShaderEffect2, renderWorldEvent2);
            }
         };
         final RenderWorldEvent renderWorldEvent3 = renderWorldEvent;
         final Shaders shaders3 = this;
         event1505.createShader14(event1506, event1508, new Runnable() {
            @Override
            public void run() {
               shaders3.setEvent12(renderWorldEvent3);
            }
         });
      }
   }

   @EventListener
   public void onRenderWorld_2(RenderWorld_2Event renderWorld2Event) {
      if ((Boolean)this.hands.getValue()) {
         ManagedShaderEffect managedShaderEffect = Managers.framebufferBuilderHelper.getManagedShaderEffect();
         FramebufferBuilderHelper event1509 = Managers.framebufferBuilderHelper;
         ManagedShaderEffect event1510 = managedShaderEffect;
         ManagedShaderEffect event1511 = managedShaderEffect;
         final RenderWorld_2Event renderWorld2Event2 = renderWorld2Event;
         final ManagedShaderEffect managedShaderEffect2 = event1511;
         final Shaders shaders2 = this;
         Runnable event1512 = new Runnable() {
            @Override
            public void run() {
               shaders2.setEvent11(managedShaderEffect2, renderWorld2Event2);
            }
         };
         final RenderWorld_2Event renderWorld2Event3 = renderWorld2Event;
         event1509.createShader14(event1510, event1512, new Runnable() {
            @Override
            public void run() {
               Shaders.setEvent10(renderWorld2Event3);
            }
         });
      }
   }

   private void setEvent9(float event1513, ManagedShaderEffect managedShaderEffect) {
      GlStateManager._activeTexture(33985);
      GlStateManager._bindTexture(this.setting94);
      managedShaderEffect.setUniformValue("resolution", client.getWindow().getScaledWidth(), client.getWindow().getScaledHeight());
      managedShaderEffect.setUniformValue("texelSize", 1.0F / client.getWindow().getScaledWidth(), 1.0F / client.getWindow().getScaledHeight());
      managedShaderEffect.setUniformValue("samples", ((ShadersCustomBloomMode)this.outline.getValue()).getShader2());
      managedShaderEffect.setUniformValue("steps", ((ShadersCustomBloomMode)this.outline.getValue()).createShader2());
      byte shader59;
      if (((ShadersCustomBloomMode)this.outline.getValue()).isModule2()) {
         shader59 = 1;
      } else {
         shader59 = 0;
      }

      managedShaderEffect.setUniformValue("fastOutline", shader59);
      float shader60;
      if (((ShadersCustomBloomMode)this.outline.getValue()).isModule()) {
         if (((ShadersCustomBloomMode)this.outline.getValue()).isModule2()) {
            shader60 = 0.3F;
         } else {
            shader60 = 1.0F;
         }

         shader60 = Math.max(shader60, ((ShadersCustomBloomMode)this.outline.getValue()).createShader4());
      } else {
         shader60 = 0.0F;
      }

      managedShaderEffect.setUniformValue("radius", shader60);
      if (((ShadersCustomBloomMode)this.outline.getValue()).isShader()) {
         shader59 = 1;
      } else {
         shader59 = 0;
      }

      managedShaderEffect.setUniformValue("glow", shader59);
      if (((ShadersCustomBloomMode)this.outline.getValue()).isShader2()) {
         shader59 = 1;
      } else {
         shader59 = 0;
      }

      managedShaderEffect.setUniformValue("inner", shader59);
      managedShaderEffect.setUniformValue("glowRadius", ((ShadersCustomBloomMode)this.outline.getValue()).createShader3());
      managedShaderEffect.setUniformValue("time", this.crystal75);
      managedShaderEffect.setUniformValue("mode", ((ShadersDefaultGradientMode)this.setting96.getValue()).createShader());
      if ((Boolean)this.image.getValue()) {
         shader59 = 1;
      } else {
         shader59 = 0;
      }

      managedShaderEffect.setUniformValue("image", shader59);
      if ((Boolean)this.syncColor.getValue()) {
         shader59 = 1;
      } else {
         shader59 = 0;
      }

      managedShaderEffect.setUniformValue("syncColor", shader59);
      if ((Boolean)this.setting95.getValue()) {
         shader59 = 1;
      } else {
         shader59 = 0;
      }

      managedShaderEffect.setUniformValue("dots", shader59);
      managedShaderEffect.setUniformValue("dotRadius", (Integer)this.dotRadius.getValue());
      managedShaderEffect.setUniformValue("imageTexture", 1);
      managedShaderEffect.setUniformValue(
         "color2",
         ((Color)this.fillColor.getValue()).getRed() / 255.0F,
         ((Color)this.fillColor.getValue()).getGreen() / 255.0F,
         ((Color)this.fillColor.getValue()).getBlue() / 255.0F,
         ((Color)this.fillColor.getValue()).getAlpha() / 255.0F
      );
      managedShaderEffect.setUniformValue("factor", (Float)this.factor.getValue());
      if ((Boolean)this.prevFriend.getValue()) {
         shader59 = 1;
      } else {
         shader59 = 0;
      }

      managedShaderEffect.setUniformValue("mixColor", shader59);
      managedShaderEffect.setUniformValue("mixFactor", (Float)this.mixFactor.getValue());
      managedShaderEffect.setUniformValue("saturation", (Float)this.saturation.getValue());
      managedShaderEffect.setUniformValue("brightness", (Float)this.brightness.getValue());
      managedShaderEffect.render(event1513);
      this.crystal75 = (float)this.stopwatchImpl.getElapsedTime() / 5.0F * (Float)this.speed.getValue();
   }

   @EventListener
   public void onRenderLabelIfPresent(RenderLabelIfPresentEvent renderLabelIfPresentEvent) {
      if (renderLabelIfPresentEvent.getEntity() instanceof PlayerEntity && isCrystal43) {
         renderLabelIfPresentEvent.cancel();
      }
   }

   @EventListener
   public void onRenderEvent3(RenderEvent3 renderEvent3) {
      if (client.player != null && !(Boolean)this.texture.getValue() && (Boolean)this.crystals.getValue() && !Chams.isCrystal41 && !isCrystal43) {
         EndCrystalEntity endCrystalEntity2 = renderEvent3.endCrystalEntity;
         if (client.player.squaredDistanceTo((Entity)endCrystalEntity2) <= ((NumberSetting)this.renderDistance).computeConfig9()) {
            renderEvent3.cancel();
         }
      }
   }

   @EventListener
   public void onRenderPre(RenderPreEvent renderPreEvent) {
      if (client.player != null && !(Boolean)this.texture.getValue() && this.isColor15(renderPreEvent.living) && !Chams.isCrystal41 && !isCrystal43) {
         LivingEntity living2 = renderPreEvent.living;
         if (!(client.player.squaredDistanceTo((Entity)living2) > ((NumberSetting)this.renderDistance).computeConfig9())) {
            renderPreEvent.cancel();
            return;
         }
      }
   }

   @EventListener
   public void onRenderEvent7(RenderEvent7 renderEvent7) {
      if (client.player != null && !(Boolean)this.texture.getValue() && (Boolean)this.items.getValue() && !Chams.isCrystal41 && !isCrystal43) {
         ClientPlayerEntity setting771 = client.player;
         ItemEntity itemEntity = renderEvent7.getItemEntity();
         if (setting771.squaredDistanceTo((Entity)itemEntity) <= ((NumberSetting)this.renderDistance).computeConfig9()) {
            renderEvent7.cancel();
         }
      }
   }

   @EventListener
   public void onRenderFirstPersonItem_2(RenderFirstPersonItem_2Event renderFirstPersonItem2Event) {
      if (client.player != null && !(Boolean)this.texture.getValue() && (Boolean)this.hands.getValue() && !Chams.isCrystal41 && !isCrystal43) {
         renderFirstPersonItem2Event.cancel();
      }
   }

   @EventListener
   public void onHasOutline(HasOutlineEvent hasOutlineEvent) {
      if (client.player != null && this.isColor15(hasOutlineEvent.getEntity())) {
         ClientPlayerEntity setting772 = client.player;
         Entity setting773 = hasOutlineEvent.getEntity();
         if (setting772.squaredDistanceTo(setting773) > ((NumberSetting)this.renderDistance).computeConfig9()) {
            return;
         }

         hasOutlineEvent.cancel();
      }
   }

   private void createSetting66() {
      try {
         ByteBuffer byteBuffer = null;
         String[] event1514 = new String[]{"png", "jpg"};

         for (String str : event1514) {
            File file = Bootstrap.clientPaths.getPath().resolve("shader." + str).toFile();
            if (file.exists()) {
               byteBuffer = TextureUtil.readResource(new FileInputStream(file));
               break;
            }

            Optional optional = client.getResourceManager().getResource(Identifier.of("arc", "shaders/shader." + str));
            if (!optional.isEmpty() && ((Resource)optional.get()).getInputStream() != null) {
               byteBuffer = TextureUtil.readResource(((Resource)optional.get()).getInputStream());
               break;
            }
         }

         if (byteBuffer == null) {
            return;
         }

         byteBuffer.rewind();

         try (MemoryStack memoryStack = MemoryStack.stackPush()) {
            IntBuffer intBuffer = memoryStack.mallocInt(1);
            IntBuffer intBuffer2 = memoryStack.mallocInt(1);
            IntBuffer intBuffer3 = memoryStack.mallocInt(1);
            STBImage.stbi_set_flip_vertically_on_load(true);
            ByteBuffer byteBuffer2 = STBImage.stbi_load_from_memory(byteBuffer, intBuffer, intBuffer2, intBuffer3, 3);
            if (byteBuffer2 == null) {
               return;
            }

            this.setting94 = GlStateManager._genTexture();
            GlStateManager._activeTexture(33984);
            GlStateManager._bindTexture(this.setting94);
            GlStateManager._pixelStore(3312, 0);
            GlStateManager._pixelStore(3313, 0);
            GlStateManager._pixelStore(3314, 0);
            GlStateManager._pixelStore(32878, 0);
            GlStateManager._pixelStore(3315, 0);
            GlStateManager._pixelStore(3316, 0);
            GlStateManager._pixelStore(32877, 0);
            GlStateManager._pixelStore(3317, 4);
            GlStateManager._texParameter(3553, 10242, 10497);
            GlStateManager._texParameter(3553, 10243, 10497);
            GlStateManager._texParameter(3553, 10241, 9728);
            GlStateManager._texParameter(3553, 10240, 9728);
            byteBuffer2.rewind();
            GL32C.glTexImage2D(3553, 0, 6407, intBuffer.get(0), intBuffer2.get(0), 0, 6407, 5121, byteBuffer2);
            STBImage.stbi_image_free(byteBuffer2);
            STBImage.stbi_set_flip_vertically_on_load(false);
         }
      } catch (IOException iOException) {
         iOException.printStackTrace();
      }
   }

   public Color computeFriend4(Entity crystal428) {
      if (crystal428 instanceof PlayerEntity) {
         if (crystal428 == client.player) {
            return (Color)this.selfColor.getValue();
         } else {
            return (Boolean)this.friendsColor.getValue() && Managers.friendManager.isColor23(((PlayerEntity)crystal428).getName())
               ? ColorHelper.createFriend4().computeSetting34()
               : (Color)this.playersColor.getValue();
         }
      } else if (BoxEntityUtils.isDamage8(crystal428)) {
         return (Color)this.monstersColor.getValue();
      } else if (BoxEntityUtils.isTarget7(crystal428) || BoxEntityUtils.isEntity18(crystal428)) {
         return (Color)this.animalsColor.getValue();
      } else if (crystal428 instanceof EndCrystalEntity) {
         return (Color)this.crystalsColor.getValue();
      } else if (crystal428 instanceof ItemEntity) {
         return (Color)this.itemsColor.getValue();
      } else {
         return !(crystal428 instanceof ExperienceBottleEntity) && !(crystal428 instanceof EnderPearlEntity) ? null : (Color)this.projectilesColor.getValue();
      }
   }

   public Color getCrystal(BlockEntity blockEntity) {
      if (blockEntity instanceof ChestBlockEntity) {
         return (Color)this.chestsColor.getValue();
      } else if (blockEntity instanceof EnderChestBlockEntity) {
         return (Color)this.enderChestsColor.getValue();
      } else {
         return blockEntity instanceof ShulkerBoxBlockEntity ? (Color)this.shulkersColor.getValue() : null;
      }
   }

   public boolean isColor15(Entity crystal429) {
      if (crystal429 instanceof PlayerEntity && (Boolean)this.players.getValue()) {
         boolean isColor30;
         if ((!(Boolean)this.crystal76.getValue() || client.options.getPerspective().isFirstPerson() && !Freecam.createSetting110().isEnabled()) && crystal429 == client.player) {
            isColor30 = false;
         } else {
            isColor30 = true;
         }

         return isColor30;
      } else {
         boolean isCrystal123;
         if ((!BoxEntityUtils.isDamage8(crystal429) || !(Boolean)this.monsters.getValue())
            && (!BoxEntityUtils.isEntity18(crystal429) || !(Boolean)this.animals.getValue())
            && (!(crystal429 instanceof EndCrystalEntity) || !(Boolean)this.crystals.getValue())
            && (!(crystal429 instanceof ItemEntity) || !(Boolean)this.items.getValue())
            && (!(crystal429 instanceof ExperienceBottleEntity) || !(Boolean)this.projectiles.getValue())
            && (!(crystal429 instanceof EnderPearlEntity) || !(Boolean)this.projectiles.getValue())) {
            isCrystal123 = false;
         } else {
            isCrystal123 = true;
         }

         return isCrystal123;
      }
   }

   private boolean isEntity6(BlockEntity blockEntity) {
      boolean tempIsEntity;
      if ((!(blockEntity instanceof ChestBlockEntity) || !(Boolean)this.chests.getValue())
         && (!(blockEntity instanceof EnderChestBlockEntity) || !(Boolean)this.enderChests.getValue())
         && (!(blockEntity instanceof ShulkerBoxBlockEntity) || !(Boolean)this.shulkers.getValue())) {
         tempIsEntity = false;
      } else {
         tempIsEntity = true;
      }

      return tempIsEntity;
   }

   static void setEvent10(RenderWorld_2Event renderWorld2Event) {
      isCrystal43 = true;
      ((GameRendererMixin)client.gameRenderer).hookRenderHand(client.gameRenderer.getCamera(), renderWorld2Event.computeEvent52(), renderWorld2Event.getMatrices().peek().getPositionMatrix());
      isCrystal43 = false;
   }

   void setEvent11(ManagedShaderEffect managedShaderEffect, RenderWorld_2Event renderWorld2Event) {
      GlStateManager._activeTexture(33985);
      GlStateManager._bindTexture(this.setting94);
      managedShaderEffect.setUniformValue("sobel", 0);
      managedShaderEffect.setUniformValue(
         "color",
         ((Color)this.handsColor.getValue()).getRed() / 255.0F,
         ((Color)this.handsColor.getValue()).getGreen() / 255.0F,
         ((Color)this.handsColor.getValue()).getBlue() / 255.0F,
         (Float)this.opacity.getValue()
      );
      this.setEvent9(renderWorld2Event.computeEvent52(), managedShaderEffect);
   }

   void setEvent12(RenderWorldEvent renderWorldEvent) {
      renderWorldEvent.getMatrices().push();
      isCrystal43 = true;
      Iterator event1515 = client.world.getEntities().iterator();

      while (event1515.hasNext()) {
         Entity setting774 = (Entity)event1515.next();
         if ((!NoRender.createSetting109().isEnabled() || !NoRender.createSetting109().isEvent24(setting774)) && RenderUtils.isBoxVisible(setting774.getBoundingBox()) && this.isColor15(setting774)) {
            Vec3d vec;
            if (Freecam.createSetting110().isEnabled()) {
               vec = Freecam.createSetting110().getVec();
            } else {
               vec = client.player.getPos();
            }

            Vec3d setting775 = vec;
            Vec3d setting776 = setting774.getPos();
            if (!(setting775.squaredDistanceTo(setting776) > ((NumberSetting)this.renderDistance).computeConfig9())) {
               renderWorldEvent.getMatrices().push();
               VertexConsumerProvider vertexConsumerProvider = Managers.framebufferBuilderHelper
                  .createFramebuffer3(((WorldRendererMixin)client.worldRenderer).hookGetBufferBuilders().getEntityVertexConsumers(), this.computeFriend4(setting774));
               Vec3d setting777 = client.gameRenderer.getCamera().getPos();
               double setting778 = MathHelper.lerp(renderWorldEvent.computeEvent81(), setting774.lastRenderX, setting774.getX());
               double setting779 = MathHelper.lerp(renderWorldEvent.computeEvent81(), setting774.lastRenderY, setting774.getY());
               double setting780 = MathHelper.lerp(renderWorldEvent.computeEvent81(), setting774.lastRenderZ, setting774.getZ());
               float setting781 = MathHelper.lerp(renderWorldEvent.computeEvent81(), setting774.prevYaw, setting774.getYaw());
               EntityRenderer entityRenderer = client.getEntityRenderDispatcher().getRenderer(setting774);
               EntityRenderDispatcher entityRenderDispatcher = client.getEntityRenderDispatcher();
               float event1516 = renderWorldEvent.computeEvent81();
               int event1517 = entityRenderDispatcher.getLight(setting774, event1516);
               EntityRenderer entityRenderer2 = entityRenderer;
               float event1518 = renderWorldEvent.computeEvent81();
               Vec3d event1519 = entityRenderer2.getPositionOffset(setting774, event1518);
               double event1520 = setting778 - setting777.x + event1519.x;
               double event1521 = setting779 - setting777.y + event1519.y;
               double event1522 = setting780 - setting777.z + event1519.z;
               renderWorldEvent.getMatrices().translate(event1520, event1521, event1522);
               EntityRenderer entityRenderer3 = entityRenderer;
               MatrixStack matrices = renderWorldEvent.getMatrices();
               float event1523 = renderWorldEvent.computeEvent81();
               entityRenderer3.render(setting774, setting781, event1523, matrices, vertexConsumerProvider, event1517);
               renderWorldEvent.getMatrices().pop();
            }
         }
      }

      if ((Boolean)this.enderChests.getValue() || (Boolean)this.chests.getValue() || (Boolean)this.shulkers.getValue()) {
         event1515 = CollisionUtils.getPosition9().iterator();

         while (event1515.hasNext()) {
            BlockEntity blockEntity = (BlockEntity)event1515.next();
            if (this.isEntity6(blockEntity)) {
               Color event1524 = this.getCrystal(blockEntity);
               VertexConsumerProvider vertexConsumerProvider2 = Managers.framebufferBuilderHelper.createFramebuffer3(client.getBufferBuilders().getEntityVertexConsumers(), event1524);
               Vec3d event1525 = client.gameRenderer.getCamera().getPos();
               double event1526 = event1525.getX();
               double event1527 = event1525.getY();
               double event1528 = event1525.getZ();
               BlockPos pos = blockEntity.getPos();
               renderWorldEvent.getMatrices().push();
               MatrixStack matrices2 = renderWorldEvent.getMatrices();
               double event1529 = pos.getX() - event1526;
               double event1530 = pos.getY() - event1527;
               double event1531 = pos.getZ() - event1528;
               double event1532 = event1530;
               double event1533 = event1529;
               matrices2.translate(event1533, event1532, event1531);
               BlockEntityRenderDispatcher blockEntityRenderDispatcher = client.getBlockEntityRenderDispatcher();
               MatrixStack matrices3 = renderWorldEvent.getMatrices();
               float event1534 = renderWorldEvent.computeEvent81();
               blockEntityRenderDispatcher.render(blockEntity, event1534, matrices3, vertexConsumerProvider2);
               renderWorldEvent.getMatrices().pop();
            }
         }
      }

      Managers.framebufferBuilderHelper.getOutlineVertexConsumerProvider().draw();
      isCrystal43 = false;
      renderWorldEvent.getMatrices().pop();
   }

   void setEvent13(ManagedShaderEffect managedShaderEffect, RenderWorldEvent renderWorldEvent) {
      managedShaderEffect.setUniformValue("sobel", 1);
      managedShaderEffect.setUniformValue("color", 1.0F, 1.0F, 1.0F, (Float)this.opacity.getValue());
      this.setEvent9(renderWorldEvent.computeEvent81(), managedShaderEffect);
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

   private Boolean isProjectilesColorVisible() {
      return (Boolean)this.projectiles.getValue();
   }

   private Boolean isCrystalsColorVisible() {
      return (Boolean)this.crystals.getValue();
   }

   private Boolean isItemsColorVisible() {
      return (Boolean)this.items.getValue();
   }

   private Boolean isAnimalsColorVisible() {
      return (Boolean)this.animals.getValue();
   }

   private Boolean isMonstersColorVisible() {
      return (Boolean)this.monsters.getValue();
   }

   private Boolean isPlayersColorVisible() {
      return (Boolean)this.players.getValue();
   }

   private Boolean isSelfColorVisible() {
      return (Boolean)this.crystal76.getValue();
   }

   private Boolean isHandsColorVisible() {
      return (Boolean)this.hands.getValue();
   }

   private Boolean isMixFactorVisible() {
      boolean isColor31;
      if ((Boolean)this.prevFriend.getValue() && (Boolean)this.image.getValue()) {
         isColor31 = true;
      } else {
         isColor31 = false;
      }

      return isColor31;
   }

   private Boolean isMixVisible() {
      return (Boolean)this.image.getValue();
   }

   private Boolean isBrightnessVisible() {
      boolean currentIsShader;
      if (this.setting96.getValue() == ShadersDefaultGradientMode.RAINBOW) {
         currentIsShader = true;
      } else {
         currentIsShader = false;
      }

      return currentIsShader;
   }

   private Boolean isSaturationVisible() {
      boolean lastIsShader;
      if (this.setting96.getValue() == ShadersDefaultGradientMode.RAINBOW) {
         lastIsShader = true;
      } else {
         lastIsShader = false;
      }

      return lastIsShader;
   }

   private Boolean isFactorVisible() {
      boolean firstIsShader;
      if (this.setting96.getValue() != ShadersDefaultGradientMode.GRADIENT && this.setting96.getValue() != ShadersDefaultGradientMode.RAINBOW) {
         firstIsShader = false;
      } else {
         firstIsShader = true;
      }

      return firstIsShader;
   }

   private Boolean isFillColorVisible() {
      boolean tempIsShader;
      if (this.setting96.getValue() == ShadersDefaultGradientMode.GRADIENT) {
         tempIsShader = true;
      } else {
         tempIsShader = false;
      }

      return tempIsShader;
   }

   private Boolean isDotRadiusVisible() {
      return (Boolean)this.setting95.getValue();
   }

   private Boolean isGlowFactorVisible() {
      boolean newIsShader;
      if ((Boolean)this.module127.getValue() && this.outline.getValue() == ShadersCustomBloomMode.Custom) {
         newIsShader = true;
      } else {
         newIsShader = false;
      }

      return newIsShader;
   }

   private Boolean isInnerVisible() {
      boolean oldIsShader;
      if ((Boolean)this.module127.getValue() && this.outline.getValue() == ShadersCustomBloomMode.Custom) {
         oldIsShader = true;
      } else {
         oldIsShader = false;
      }

      return oldIsShader;
   }

   private Boolean isGlowVisible() {
      boolean isShader3;
      if (this.outline.getValue() == ShadersCustomBloomMode.Custom) {
         isShader3 = true;
      } else {
         isShader3 = false;
      }

      return isShader3;
   }

   private Boolean isStepsVisible() {
      boolean isShader4;
      if ((Boolean)this.fastOutline.getValue() && this.outline.getValue() == ShadersCustomBloomMode.Custom) {
         isShader4 = true;
      } else {
         isShader4 = false;
      }

      return isShader4;
   }

   private Boolean isQualityVisible() {
      boolean isShader5;
      if ((Boolean)this.fastOutline.getValue() && this.outline.getValue() == ShadersCustomBloomMode.Custom) {
         isShader5 = true;
      } else {
         isShader5 = false;
      }

      return isShader5;
   }

   private Boolean isFastOutlineVisible() {
      boolean isShader6;
      if (this.outline.getValue() == ShadersCustomBloomMode.Custom) {
         isShader6 = true;
      } else {
         isShader6 = false;
      }

      return isShader6;
   }

   private Boolean isWidthVisible() {
      boolean isShader7;
      if (this.outline.getValue() == ShadersCustomBloomMode.Custom) {
         isShader7 = true;
      } else {
         isShader7 = false;
      }

      return isShader7;
   }

   private Boolean isSyncColorVisible() {
      boolean isShader8;
      if (this.outline.getValue() != ShadersCustomBloomMode.SHADER) {
         isShader8 = true;
      } else {
         isShader8 = false;
      }

      return isShader8;
   }

   private static Color createSetting() {
      return new Color(1.0F, 1.0F, 1.0F);
   }

   private static ColorSetting createColorSetting(String str, String setting782, Color setting783, Supplier supplier) {
      return new ColorSetting(str, setting782, setting783, false, supplier);
   }

   private static ColorSetting createColorSetting(String str, String setting784, Color setting785, boolean isSetting228, Supplier supplier) {
      return new ColorSetting(str, setting784, setting785, isSetting228, false, supplier);
   }
}
