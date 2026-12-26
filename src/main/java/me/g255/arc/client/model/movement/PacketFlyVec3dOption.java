package me.g255.arc.client.model.movement;

import java.util.Random;
import net.minecraft.util.math.Vec3d;
import me.g255.arc.client.config.ConfigContainer;

public enum PacketFlyVec3dOption {
   otherCONFIG {
      @Override
      public Vec3d transform(Vec3d vec) {
         Random random = ConfigContainer.random2;
         double config76 = random.nextDouble(-50.0, 50.0);
         double config77 = random.nextDouble(50.0, 80.0);
         boolean isConfig24 = ConfigContainer.random2.nextBoolean();
         double config78 = isConfig24 ? 1.0 : -1.0;
         return vec.add(config76, config77 * config78, ConfigContainer.random2.nextDouble(-50.0, 50.0));
      }
   },
   nextCONFIG {
      @Override
      public Vec3d transform(Vec3d vec) {
         double config79 = ConfigContainer.random2.nextDouble(-100000.0, 100000.0);
         double config80 = ConfigContainer.random2.nextDouble(-100000.0, 100000.0);
         return vec.add(config79, 2.0, config80);
      }
   },
   targetCONFIG {
      @Override
      public Vec3d transform(Vec3d vec) {
         return Vec3d.ZERO;
      }
   },
   prevCONFIG {
      @Override
      public Vec3d transform(Vec3d vec) {
         Random random = ConfigContainer.random2;
         double config81 = random.nextDouble(-10.0, 10.0);
         double config82 = random.nextDouble(80.0, 100.0);
         boolean isConfig25 = ConfigContainer.random2.nextBoolean();
         double config83 = isConfig25 ? 1.0 : -1.0;
         return vec.add(config81, config82 * config83, ConfigContainer.random2.nextDouble(-10.0, 10.0));
      }
   },
   currentCONFIG {
      @Override
      public Vec3d transform(Vec3d vec) {
         double config84 = vec.y < 127.5 ? 255.0 : 0.0;
         return new Vec3d(vec.x, -vec.y + config84, vec.z);
      }
   },
   lastCONFIG {
      @Override
      public Vec3d transform(Vec3d vec) {
         return vec.subtract(0.0, 1337.0, 0.0);
      }
   },
   firstCONFIG {
      @Override
      public Vec3d transform(Vec3d vec) {
         return vec.add(0.0, 1337.0, 0.0);
      }
   },
   tempCONFIG {
      @Override
      public Vec3d transform(Vec3d vec) {
         double config85 = ConfigContainer.random2.nextDouble(100000.0);
         double config86 = ConfigContainer.random2.nextDouble(100000.0);
         return vec.add(config85, 0.0, config86);
      }
   };

   private static final PacketFlyVec3dOption[] oldConfig = createConfig10();
   private static final long newConfig = 0L;

   public abstract Vec3d transform(Vec3d vec);

   private static PacketFlyVec3dOption[] createConfig10() {
      return new PacketFlyVec3dOption[]{otherCONFIG, nextCONFIG, targetCONFIG, prevCONFIG, currentCONFIG, lastCONFIG, firstCONFIG, tempCONFIG};
   }
}
