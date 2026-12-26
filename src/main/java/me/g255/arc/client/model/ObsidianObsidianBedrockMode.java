package me.g255.arc.client.model;

public enum ObsidianObsidianBedrockMode {
   OBSIDIAN,
   OBSIDIAN_BEDROCK,
   BEDROCK,
   SURROUNDBLOCK;

   private static final ObsidianObsidianBedrockMode[] surroundBlock = createSurroundBlock13();

   private static ObsidianObsidianBedrockMode[] createSurroundBlock13() {
      return new ObsidianObsidianBedrockMode[]{OBSIDIAN, OBSIDIAN_BEDROCK, BEDROCK, SURROUNDBLOCK};
   }
}
