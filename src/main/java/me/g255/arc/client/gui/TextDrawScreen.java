package me.g255.arc.client.gui;

import com.mojang.blaze3d.systems.RenderSystem;
import java.awt.Color;
import java.util.Iterator;
import net.minecraft.SharedConstants;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Drawable;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.VertexFormat.DrawMode;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;
import net.minecraft.util.math.MathHelper;
import org.joml.Matrix4f;
import me.g255.arc.client.Bootstrap;
import me.g255.arc.client.manager.TextManager;
import me.g255.arc.client.Mc;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.manager.RenderUtils;
import me.g255.arc.client.module.ColorHelper3;
import me.g255.arc.client.module.render.PhantomView;
import me.g255.arc.client.render.FramebufferFramebuffer;
import me.g255.arc.client.utils.Stopwatch;
import me.g255.arc.client.utils.StopwatchImpl;
import me.g255.arc.client.utils.AccountScreenUtils;
import me.g255.arc.client.satin.ManagedShaderEffect;

public class TextDrawScreen extends Screen {
   private static final double lastModule = 1.7777777777777777;
   private static final Identifier firstModule = Identifier.of("arc", "textures/background.png");
   private static final Identifier tempModule = Identifier.of("arc", "textures/logo.png");
   private static final Stopwatch otherShader = new StopwatchImpl();
   public static boolean nextIsShader;
   private static double nextShader = 0.5;
   private static double targetShader = 0.5;
   private boolean targetIsShader;
   private long currentTexture;
   /** 左下角版本号文字的屏幕矩形，供点击进鸣谢页用 */
   private int versionX;
   private int versionY;
   private int versionW;
   private int versionH;

   public TextDrawScreen(boolean currentIsColor) {
      super(Text.of("CustomTitleScreen"));
      this.targetIsShader = currentIsColor;
   }

   public static void getColor21(int color47, int color48, int color49, int color50) {
      if (color47 != 0 || color48 != 0) {
         double color51;
         if (ColorHelper3.getInstance().isSetting37()) {
            color51 = 0.01;
         } else {
            color51 = 0.02;
         }

         double color52 = color51;
         nextShader = PhantomView.getBlock3(nextShader, (double)color47 / color49, color52);
         targetShader = PhantomView.getBlock3(targetShader, (float)color48 / color50, color52);
         nextShader = Math.min(nextShader, 1.0);
         targetShader = Math.min(targetShader, 1.0);
         nextShader = Math.max(nextShader, 0.0);
         targetShader = Math.max(targetShader, 0.0);
      }
   }

   public static void getValue73(DrawContext context2, float amount13, float amount14) {
      double amount15 = amount13 / amount14;
      float amount16;
      float amount17;
      if (amount15 < 1.7777777777777777) {
         float amount18 = (float)(amount14 * 1.7777777777777777);
         amount16 = 200.0F + (amount18 - amount13);
         amount17 = 200.0F;
      } else if (amount15 > 1.7777777777777777) {
         float shader11 = (float)(amount13 / 1.7777777777777777);
         amount16 = 200.0F;
         amount17 = 200.0F + (shader11 - amount14);
      } else {
         amount16 = 200.0F;
         amount17 = 200.0F;
      }

      if (ColorHelper3.getInstance().isSetting37()) {
         ManagedShaderEffect managedShaderEffect = Managers.framebufferBuilderHelper.getManagedShaderEffect2();
         managedShaderEffect.setUniformValue("resolution", Mc.client.getWindow().getScaledWidth(), Mc.client.getWindow().getScaledHeight());
         managedShaderEffect.setUniformValue("time", (float)otherShader.getElapsedTime() / 1000.0F);
         managedShaderEffect.setUniformValue("mouse", (float)nextShader, (float)(1.0 - targetShader));
         managedShaderEffect.render(Mc.client.getRenderTickCounter().getTickDelta(true));
      } else {
         RenderSystem.setShaderTexture(0, firstModule);
         final float shader12 = amount14;
         final float shader13 = amount13;
         final float shader14 = amount17;
         final float shader15 = amount16;
         final DrawContext context3 = context2;
         FramebufferFramebuffer.createFramebuffer7(16, new Runnable() {
            @Override
            public void run() {
               TextDrawScreen.setWidget11(context3, shader15, shader14, shader13, shader12);
            }
         });
      }
   }

   public static void createFramebuffer9(DrawContext context2, float framebuffer17, float framebuffer18, float framebuffer19, float framebuffer20, float framebuffer21, float framebuffer22) {
      setMatrix(context2, framebuffer17, framebuffer18, framebuffer19, framebuffer20, framebuffer19, framebuffer20, framebuffer21, framebuffer22);
   }

   private static void setMatrix(DrawContext context2, float matrix21, float matrix22, float matrix23, float matrix24, float matrix25, float matrix26, float matrix27, float matrix28) {
      setMatrix2(context2, matrix21, matrix21 + matrix23, matrix22, matrix22 + matrix24, matrix25, matrix26, matrix27, matrix28);
   }

   private static void setMatrix2(DrawContext context2, float matrix29, float matrix30, float matrix31, float matrix32, float matrix33, float matrix34, float matrix35, float matrix36) {
      renderMatrix36(context2.getMatrices().peek().getPositionMatrix(), matrix29, matrix30, matrix31, matrix32, 0.0F / matrix35, (0.0F + matrix33) / matrix35, 0.0F / matrix36, (0.0F + matrix34) / matrix36);
   }

   private static void renderMatrix36(Matrix4f matrix4f, float matrix37, float matrix38, float matrix39, float matrix40, float matrix41, float matrix42, float matrix43, float matrix44) {
      RenderSystem.setShader(GameRenderer::getPositionTexProgram);
      Tessellator matrix45 = Tessellator.getInstance();
      VertexFormat vertexFormat = VertexFormats.POSITION_TEXTURE;
      DrawMode drawMode = DrawMode.QUADS;
      BufferBuilder bufferBuilder = matrix45.begin(drawMode, vertexFormat);
      bufferBuilder.vertex(matrix4f, matrix37, matrix39, 0.0F).texture(matrix41, matrix43);
      bufferBuilder.vertex(matrix4f, matrix37, matrix40, 0.0F).texture(matrix41, matrix44);
      bufferBuilder.vertex(matrix4f, matrix38, matrix40, 0.0F).texture(matrix42, matrix44);
      bufferBuilder.vertex(matrix4f, matrix38, matrix39, 0.0F).texture(matrix42, matrix43);
      BufferRenderer.drawWithGlobalProgram(bufferBuilder.end());
   }

   public boolean shouldPause() {
      return false;
   }

   public boolean shouldCloseOnEsc() {
      return false;
   }

   protected void init() {
      Text text = Text.of(("Minecraft " + SharedConstants.getGameVersion().getName()).toLowerCase());
      int widget99 = RenderUtils.getTextWidth(text.getString());
      int widget100 = this.width / 2 - 200 / 2;
      int widget101 = this.height / 2 - 48 + 30;
      boolean currentIsWidget = Bootstrap.isMouse4();
      if (currentIsWidget) {
         try {
            Class.forName("ru.vidtu.ias.screen.AccountScreen");
            widget101 += -12;
         } catch (Exception exception) {
            Bootstrap.logError("Not found IAS");
            currentIsWidget = false;
         }
      }

      this.addDrawableChild(DrawTextPressableWidget.createWidget11(Text.literal(TextManager.computeConfig11("arc-menu-singleplayer")), this::setWidget10).createWidget2("5").getValue8(widget100, widget101, 200).createWidget3());
      this.addDrawableChild(DrawTextPressableWidget.createWidget11(Text.literal(TextManager.computeConfig11("arc-menu-multiplayer")), this::setWidget9).createWidget2("4").getValue8(widget100, widget101 + 24, 200).createWidget3());
      this.addDrawableChild(DrawTextPressableWidget.createWidget11(Text.literal(TextManager.computeConfig11("arc-menu-options")), this::setWidget8).createWidget2("7").getValue8(widget100, widget101 + 72, 98).createWidget3());
      this.addDrawableChild(DrawTextPressableWidget.createWidget11(Text.literal(TextManager.computeConfig11("arc-menu-quit")), this::setWidget7).createWidget2("X").getValue8(widget100 + 102, widget101 + 72, 98).createWidget3());
      if (currentIsWidget) {
         this.addDrawableChild(DrawTextPressableWidget.createWidget11(Text.literal(TextManager.computeConfig11("arc-menu-altmanager")), this::setWidget6).createWidget2("c").getValue8(widget100, widget101 + 48, 200).createWidget3());
      }

      int widget102 = RenderUtils.getTextHeight();
      this.addDrawableChild(new TextDrawButtonWidget(this.height - widget102 - 4, widget99, text, this::setWidget5));
   }

   public void render(DrawContext context, int mouseX, int mouseY, float delta) {
      getColor21(mouseX, mouseY, this.width, this.height);
      if (this.currentTexture == 0L && this.targetIsShader) {
         this.currentTexture = Util.getMeasuringTimeMs();
      }

      float widget103 = 1.0F;
      if (this.targetIsShader) {
         float currentMouse = (float)(Util.getMeasuringTimeMs() - this.currentTexture) / 2000.0F;
         if (currentMouse > 1.0F) {
            this.targetIsShader = false;
         } else {
            widget103 = MathHelper.clampedMap(MathHelper.clamp(currentMouse, 0.0F, 1.0F), 0.5F, 1.0F, 0.0F, 1.0F);
         }

         this.setShader3(widget103);
      }

      this.renderPanoramaBackground(context, delta);
      int color53 = MathHelper.ceil(widget103 * 255.0F) << 24;
      if ((color53 & -67108864) != 0) {
         Iterator lastMouse = this.drawables.iterator();

         while (lastMouse.hasNext()) {
            ((Drawable)lastMouse.next()).render(context, mouseX, mouseY, delta);
         }

        int color54 = RenderUtils.getTextHeight();
         String versionText = (me.g255.arc.Arc.nextFriend + " " + me.g255.arc.Arc.VERSION).toLowerCase();
         float versionY = this.height - color54 * 2 - 4;
         int versionWidth = RenderUtils.getTextWidth(versionText);
         this.versionX = 5;
         this.versionY = (int)versionY;
         this.versionW = versionWidth;
         this.versionH = color54;
         boolean versionHovered = mouseX >= this.versionX && mouseX <= this.versionX + versionWidth
               && mouseY >= this.versionY - 1 && mouseY <= this.versionY + color54 + 1;
         int versionColor = (versionHovered ? 0xFFD166 : 0xFFFFFF) | color53;
         RenderUtils.computeGlyph3(context, versionText, 5.0F, versionY, versionColor);
      }

      int shader16 = this.height / 2 - 48 - 30;
      RenderSystem.enableBlend();
      Color color = ColorHelper3.getInstance().createSetting87();
      float shader17 = color.getRed() / 255.0F;
      float shader18 = color.getGreen() / 255.0F;
      float shader19 = color.getBlue() / 255.0F;
      float shader20 = widget103;
      float shader21 = shader19;
      float shader22 = shader18;
      float shader23 = shader17;
      context.setShaderColor(shader23, shader22, shader21, shader20);
      RenderSystem.setShaderTexture(0, tempModule);
      createFramebuffer9(context, (int)(this.width / 2.0 - 76.0), shader16 - 14, 150.0F, 54.0F, 150.0F, 54.0F);
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
      RenderSystem.disableBlend();
   }

   private void setShader3(float shader24) {
      Iterator shader25 = this.children().iterator();

      while (shader25.hasNext()) {
         Element element = (Element)shader25.next();
         if (element instanceof ClickableWidget) {
            ((ClickableWidget)element).setAlpha(shader24);
         }
      }
   }

   public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
   }

   protected void renderPanoramaBackground(DrawContext context, float delta) {
      if (ColorHelper3.getInstance().isEvent23()) {
         getValue73(context, this.width, this.height);
      } else {
         int color55 = this.height;
         int color56 = this.width;
         ROTATING_PANORAMA_RENDERER.render(context, color56, color55, 1.0F, delta);
      }
   }

   public boolean mouseClicked(double mouseX, double mouseY, int button) {
      // 左下角版本号 -> 鸣谢页（与 Arc_1 的入口一致）
      if (button == 0 && this.versionW > 0
            && mouseX >= this.versionX && mouseX <= this.versionX + this.versionW
            && mouseY >= this.versionY - 1 && mouseY <= this.versionY + this.versionH + 1) {
         if (this.client != null) {
            this.client.setScreen(new ThanksScreen(this));
         }
         return true;
      }
      return super.mouseClicked(mouseX, mouseY, button);
   }

   private void setWidget5(ButtonWidget buttonWidget) {
      nextIsShader = true;
      MinecraftClient widget104 = this.client;
      TitleScreen titleScreen = new TitleScreen();
      widget104.setScreen((Screen)titleScreen);
      nextIsShader = false;
   }

   private void setWidget6(DrawTextPressableWidget drawTextPressableWidget) {
      AccountScreenUtils.setWidget12(this);
   }

   private void setWidget7(DrawTextPressableWidget drawTextPressableWidget) {
      this.client.scheduleStop();
   }

   private void setWidget8(DrawTextPressableWidget drawTextPressableWidget) {
      MinecraftClient widget105 = this.client;
      OptionsScreen optionsScreen = new OptionsScreen(this, this.client.options);
      widget105.setScreen((Screen)optionsScreen);
   }

   private void setWidget9(DrawTextPressableWidget drawTextPressableWidget) {
      MinecraftClient widget106 = this.client;
      MultiplayerScreen multiplayerScreen = new MultiplayerScreen(this);
      widget106.setScreen((Screen)multiplayerScreen);
   }

   private void setWidget10(DrawTextPressableWidget drawTextPressableWidget) {
      MinecraftClient widget107 = this.client;
      SelectWorldScreen selectWorldScreen = new SelectWorldScreen(this);
      widget107.setScreen((Screen)selectWorldScreen);
   }

   static void setWidget11(DrawContext context2, float widget108, float widget109, float widget110, float widget111) {
      createFramebuffer9(context2, (float)(-widget108 * nextShader), (float)(-widget109 * targetShader), widget110 + widget108, widget111 + widget109, widget110 + widget108, widget111 + widget109);
   }
}
