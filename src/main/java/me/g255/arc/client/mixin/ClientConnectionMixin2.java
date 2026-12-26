package me.g255.arc.client.mixin;

import io.netty.channel.ChannelHandlerContext;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.DisconnectionInfo;
import net.minecraft.network.PacketCallbacks;
import net.minecraft.network.listener.PacketListener;
import net.minecraft.network.packet.Packet;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import me.g255.arc.client.event.DisconnectEvent;
import me.g255.arc.client.event.network.ChannelRead0Event;
import me.g255.arc.client.event.network.DecodeEvent;
import me.g255.arc.client.event.network.SendImmediatelyEvent;
import me.g255.arc.client.event.network.SendImmediately_2Event;
import me.g255.arc.client.eventbus.EventBusImpl;

@Mixin(ClientConnection.class)
public class ClientConnectionMixin2 {
   @Shadow
   @Final
   private static Logger LOGGER;
   @Shadow
   @Nullable
   private volatile PacketListener packetListener;

   @Inject(method = "exceptionCaught", at = @At("HEAD"), cancellable = true)
   private void hookExceptionCaught(ChannelHandlerContext channelHandlerContext, Throwable error2, CallbackInfo callbackInfo) {
      DecodeEvent decodeEvent = new DecodeEvent();
      EventBusImpl.INSTANCE.computeEvent2(decodeEvent);
      if (decodeEvent.isCancelled()) {
         LOGGER.error("Exception caught on network thread:", error2);
         callbackInfo.cancel();
      }
   }

   @Inject(method = "sendImmediately(Lnet/minecraft/network/packet/Packet;Lnet/minecraft/network/PacketCallbacks;Z)V", at = @At("HEAD"), cancellable = true)
   private void hookSendImmediately(Packet event453, @Nullable PacketCallbacks packetCallbacks, boolean isEvent181, CallbackInfo callbackInfo) {
      SendImmediatelyEvent sendImmediatelyEvent = new SendImmediatelyEvent(event453);
      EventBusImpl.INSTANCE.computeEvent2(sendImmediatelyEvent);
      if (sendImmediatelyEvent.isCancelled()) {
         callbackInfo.cancel();
      }
   }

   @Inject(method = "sendImmediately(Lnet/minecraft/network/packet/Packet;Lnet/minecraft/network/PacketCallbacks;Z)V", at = @At("TAIL"), cancellable = true)
   private void hookSendImmediately$2(Packet event454, @Nullable PacketCallbacks packetCallbacks, boolean isEvent182, CallbackInfo callbackInfo) {
      SendImmediately_2Event sendImmediately2Event = new SendImmediately_2Event(event454);
      EventBusImpl.INSTANCE.computeEvent2(sendImmediately2Event);
      if (sendImmediately2Event.isCancelled()) {
         callbackInfo.cancel();
      }
   }

   @Inject(method = "channelRead0(Lio/netty/channel/ChannelHandlerContext;Lnet/minecraft/network/packet/Packet;)V", at = @At("HEAD"), cancellable = true)
   private void hookChannelRead0(ChannelHandlerContext channelHandlerContext, Packet event455, CallbackInfo callbackInfo) {
      PacketListener packetListener = this.packetListener;
      if (event455 != null && packetListener != null && packetListener.accepts(event455)) {
         ChannelRead0Event channelRead0Event = new ChannelRead0Event(this.packetListener, event455);
         EventBusImpl.INSTANCE.computeEvent2(channelRead0Event);
         if (channelRead0Event.isCancelled()) {
            callbackInfo.cancel();
         }
      }
   }

   @Inject(method = "disconnect(Lnet/minecraft/network/DisconnectionInfo;)V", at = @At("HEAD"))
   private void hookDisconnect(DisconnectionInfo disconnectionInfo, CallbackInfo callbackInfo) {
      DisconnectEvent disconnectEvent = new DisconnectEvent();
      EventBusImpl.INSTANCE.computeEvent2(disconnectEvent);
   }
}
