package me.g255.arc.client.handler;

import net.minecraft.client.gui.hud.MessageIndicator;
import net.minecraft.text.Text;
import me.g255.arc.client.api.MixinAccessorMarker;

@MixinAccessorMarker
public interface TextHandler {
   void createChat2(Text widget115, MessageIndicator widget116, int widget117);
}
