package me.g255.arc.client.utils.render;

import me.g255.arc.client.model.ObsidianObsidianBedrockMode;

public class HoleESPHelper {
   public static final int[] surroundBlock6 = new int[ObsidianObsidianBedrockMode.values().length];

   static {
      try {
         surroundBlock6[ObsidianObsidianBedrockMode.OBSIDIAN.ordinal()] = 1;
      } catch (NoSuchFieldError noSuchFieldError) {
      }

      try {
         surroundBlock6[ObsidianObsidianBedrockMode.OBSIDIAN_BEDROCK.ordinal()] = 2;
      } catch (NoSuchFieldError noSuchFieldError) {
      }

      try {
         surroundBlock6[ObsidianObsidianBedrockMode.BEDROCK.ordinal()] = 3;
      } catch (NoSuchFieldError noSuchFieldError) {
      }

      try {
         surroundBlock6[ObsidianObsidianBedrockMode.SURROUNDBLOCK.ordinal()] = 4;
      } catch (NoSuchFieldError noSuchFieldError) {
      }
   }
}
