package me.g255.arc.client.api;

import me.g255.arc.client.handler.RenderHandler;

public interface RenderInputHandler extends RenderHandler {
   void drawPanelHeader(int value56, int value57, int value58);

   void drawPanelFooter();

   void drawPanelButton(int value59);

   void drawPanelKey(char character);
}
