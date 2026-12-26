package me.g255.arc.client.utils.render;

import me.g255.arc.client.Mc;

public class SearchPlayerWorldRendererUtils {
   public static boolean targetIsDistance;

   public static void findDistance(boolean isDistance27) {
      if (isDistance27) {
         int distance171 = (int)Mc.client.player.getX();
         int distance172 = (int)Mc.client.player.getY();
         int distance173 = (int)Mc.client.player.getZ();
         int distance174 = (Integer)Mc.client.options.getViewDistance().getValue() * 16;
         int distance175 = distance171 - distance174;
         int distance176 = distance172 - distance174;
         int distance177 = distance173 - distance174;
         int distance178 = distance171 + distance174;
         int distance179 = distance172 + distance174;
         int distance180 = distance173 + distance174;
         int distance181 = distance179;
         int distance182 = distance178;
         int distance183 = distance177;
         int distance184 = distance176;
         int block14 = distance175;
         Mc.client.worldRenderer.scheduleBlockRenders(block14, distance184, distance183, distance182, distance181, distance180);
      } else {
         Mc.client.worldRenderer.reload();
      }
   }
}
