package me.g255.arc.client.model.combat;

public enum AntiCrawlCrawlingMiningMode {
   Crawling,
   Mining,
   Always,
   Smart;

   private static final AntiCrawlCrawlingMiningMode[] mineTarget = createMineTarget6();

   private static AntiCrawlCrawlingMiningMode[] createMineTarget6() {
      return new AntiCrawlCrawlingMiningMode[]{Crawling, Mining, Always, Smart};
   }
}
