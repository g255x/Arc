package me.g255.arc.client.module.render;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import net.minecraft.world.World;
import me.g255.arc.client.event.network.ChannelRead0Event;
import me.g255.arc.client.model.render.Easing;
import me.g255.arc.client.model.render.ShapeMode;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.ColorSetting;
import me.g255.arc.client.setting.EnumSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.render.PopChamsVec3dPlayerHelper;
import me.g255.arc.client.utils.render.Render3DContext;
import me.g255.arc.client.utils.render.Vec3dGameRendererHelper;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class PopChams extends ClientModule {
   Setting onlyOne = this.registerSetting(new BooleanSetting("OnlyOne", "Only allow one ghost per player.", false));
   public Setting fadeOut = this.registerSetting(new BooleanSetting("FadeOut", "Fades out the color.", true));
   Setting ignoreSelf = this.registerSetting(new BooleanSetting("IgnoreSelf", "Ignore your self pops.", true));
   public Setting shape = this.registerSetting(new EnumSetting("Shape", "How the shapes are rendered.", ShapeMode.SIDE, ShapeMode.values()));
   public Setting side = this.registerSetting(new ColorSetting("Side", "The side color.", createColor54(25)));
   public Setting line = this.registerSetting(new ColorSetting("Line", "The line color.", createColor54(127)));
   public Setting scale = this.registerSetting(new NumberSetting("Scale", "Model scale.", 0.0F, 1.0F, 3.0F));
   public Setting scaleTo = this.registerSetting(new NumberSetting("ScaleTo", "Scale animation", 0.0F, 1.0F, 3.0F));
   public Setting totem8 = this.registerSetting(new NumberSetting("Yadd", "Position animation", -0.0F, 5.0F, -5.0F));
   public Setting totem7 = this.registerSetting(new NumberSetting("Spin", "Add yaw", 0.0F, 0.0F, 720.0F));
   public Setting easing = this.registerSetting(new EnumSetting("Easing", "Animation easing", Easing.LINEAR, Easing.values()));
   public Setting animationTime = this.registerSetting(new NumberSetting("AnimationTime", "Animation length.", 0, 1000, 2000));
   public Setting noSwing = this.registerSetting(new BooleanSetting("NoSwing", "Ghost will never swing.", false));
   public Setting sneaking = this.registerSetting(new BooleanSetting("Sneaking", "Ghost will press shift.", false));
   Setting shine = this.registerSetting(new BooleanSetting("Shine", "Enables model shine", false));
   private final List list = new ArrayList();
   public static boolean tempIsTotem;

   public PopChams() {
      super("PopChams", "Renders a ghost where players pop totem.", ModuleCategory.RENDER);
   }

   @Override
   public void enable() {
      synchronized (this.list) {
         this.list.clear();
      }
   }

   @EventListener
   private void onChannelRead0(ChannelRead0Event channelRead0Event) {
      Packet event1481 = channelRead0Event.getPacket();
      if (event1481 instanceof EntityStatusS2CPacket && ((EntityStatusS2CPacket)event1481).getStatus() == 35) {
         EntityStatusS2CPacket event1482 = (EntityStatusS2CPacket)event1481;
         Entity event1483 = event1482.getEntity((World)client.world);
         if (event1483 instanceof PlayerEntity) {
            PlayerEntity event1484 = (PlayerEntity)event1483;
            if (!(Boolean)this.ignoreSelf.getValue() || event1483 != client.player) {
               synchronized (this.list) {
                  if ((Boolean)this.onlyOne.getValue()) {
                     this.list.removeIf(event1485 -> isColor7(event1483, (PopChamsVec3dPlayerHelper)event1485));
                  }

                  PopChamsVec3dPlayerHelper popChamsVec3dPlayerHelper = new PopChamsVec3dPlayerHelper(this, event1484);
                  this.list.add(popChamsVec3dPlayerHelper);
               }
            }
         }
      }
   }

   @EventListener(priority = -2)
   private void createEvent23(Render3DContext render3DContext) {
      synchronized (this.list) {
         if ((Boolean)this.shine.getValue()) {
            render3DContext.boxRenderer.renderMatrix13(render3DContext.matrices);
            render3DContext.boxRenderer.createMatrix4();
            Vec3dGameRendererHelper.currentIsMatrix = true;
            this.list.removeIf(event1486 -> isVector(render3DContext, (PopChamsVec3dPlayerHelper)event1486));
            render3DContext.boxRenderer.renderMatrix13(render3DContext.matrices);
            Vec3dGameRendererHelper.currentIsMatrix = false;
            render3DContext.boxRenderer.createMatrix4();
         } else {
            this.list.removeIf(vector193 -> isColor6(render3DContext, (PopChamsVec3dPlayerHelper)vector193));
         }
      }
   }

   static boolean isVector(Render3DContext render3DContext, PopChamsVec3dPlayerHelper popChamsVec3dPlayerHelper) {
      return popChamsVec3dPlayerHelper.isColor16(render3DContext);
   }

   static boolean isColor6(Render3DContext render3DContext, PopChamsVec3dPlayerHelper popChamsVec3dPlayerHelper) {
      return popChamsVec3dPlayerHelper.isColor16(render3DContext);
   }

   static boolean isColor7(Entity color219, PopChamsVec3dPlayerHelper popChamsVec3dPlayerHelper) {
      UUID color220 = popChamsVec3dPlayerHelper.module170;
      UUID color221 = color219.getUuid();
      return color220.equals(color221);
   }

   private static Color createColor54(int color222) {
      return new Color(255, 255, 255, color222);
   }
}
