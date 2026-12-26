package me.g255.arc.client.model.render;

public enum NearestLinearMode {
   Nearest,
   Linear,
   LinearMipmapLinear;

   private static final NearestLinearMode[] value39 = createValue76();

   public int createValue75() {
      return switch (this) {
         case Nearest -> 9728;
         case Linear -> 9729;
         case LinearMipmapLinear -> 9987;
      };
   }

   private static NearestLinearMode[] createValue76() {
      return new NearestLinearMode[]{Nearest, Linear, LinearMipmapLinear};
   }

   private static MatchException createChat() {
      return new MatchException(null, null);
   }
}
