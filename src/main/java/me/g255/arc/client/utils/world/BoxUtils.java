package me.g255.arc.client.utils.world;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import me.g255.arc.client.Mc;

public class BoxUtils {
   public static final Direction[] position8 = Direction.values();
   public static final Direction[] position9 = new Direction[]{Direction.NORTH, Direction.WEST, Direction.EAST, Direction.SOUTH};
   public static final Direction[] position10 = new Direction[]{Direction.NORTH, Direction.WEST, Direction.EAST, Direction.SOUTH, Direction.DOWN};
   public static final Direction[] tempVector = new Direction[]{Direction.NORTH, Direction.WEST, Direction.EAST, Direction.SOUTH, Direction.UP};
   private static final long firstVector = 0L;

   public static Vec3d createVector21(Vec3d vec, double vector253, double vector254, double vector255, double vector256, double vector257, double vector258) {
      double vector259 = Math.clamp(vec.x, vector253, vector256);
      double vector260 = Math.clamp(vec.y, vector254, vector257);
      double vector261 = Math.clamp(vec.z, vector255, vector258);
      return new Vec3d(vector259, vector260, vector261);
   }

   public static Vec3d createVector22(Vec3d vec, Box box) {
      return createVector21(vec, box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ);
   }

   public static Vec3d createVector23(Box box) {
      return createVector22(Mc.client.player.getEyePos(), box);
   }

   public static Box computePosition26(List list) {
      int position612;
      int position613;
      int position614;
      int position615;
      int position616;
      int position617;
      Iterator position618;
      label176: {
         BlockPos pos;
         label175: {
            label180: {
               label173: {
                  label186: {
                     pos = null;
                     position612 = Integer.MAX_VALUE;
                     position613 = Integer.MAX_VALUE;
                     position614 = Integer.MAX_VALUE;
                     position615 = Integer.MIN_VALUE;
                     position616 = Integer.MIN_VALUE;
                     position617 = Integer.MIN_VALUE;
                     position618 = list.iterator();
                     int position619;
                     int position620;
                     int position621;
                     if (!position618.hasNext()) {
                        position619 = -10401114;
                        position621 = 552398787;
                        position620 = 1262199539;
                     } else {
                        label185: {
                           label169: {
                              pos = (BlockPos)position618.next();
                              if (pos.getX() < Integer.MAX_VALUE) {
                                 position612 = pos.getX();
                                 if (pos.getY() >= Integer.MAX_VALUE) {
                                    break label169;
                                 }
                              } else if (pos.getY() >= Integer.MAX_VALUE) {
                                 if (pos.getZ() < Integer.MAX_VALUE) {
                                    break label186;
                                 }

                                 if (pos.getX() > Integer.MIN_VALUE) {
                                    position615 = pos.getX();
                                    if (pos.getY() > Integer.MIN_VALUE) {
                                       position616 = pos.getY();
                                       if (pos.getZ() <= Integer.MIN_VALUE) {
                                          break label176;
                                       }
                                       break label175;
                                    }

                                    if (pos.getZ() > Integer.MIN_VALUE) {
                                       break label175;
                                    }

                                    position620 = 1456734941;
                                    int position622 = -1355202534
                                       + 1160455643 * ((-1452939472 & -1452939472 | ~-1452939472) ^ -1452939472 & -1452939472 ^ -1452939472 & -1452939472)
                                       + 681154870 * -1452939472
                                       + -824351560 * (-1452939472 | -1452939472 & -1452939472 | -1452939472 | -1452939472)
                                       + 448974550 * -1452939472
                                       + -1834131993 * (-1452939472 & -1452939472 ^ -1452939472 ^ -1452939472 | -1452939472 ^ -1452939472 & -1452939472)
                                       + -1601948415 * (-1452939472 ^ -1452939472 ^ ~-1452939472 | -1452939472 & -1452939472 & (-1452939472 ^ -1452939472))
                                       + -829047528 * ((~-1452939472 | -1452939472) ^ -1452939472 & -1452939472 & -1452939472 & -1452939472)
                                       + -942107284 * (~(-1452939472 & -1452939472) ^ (-1452939472 | -1452939472 | -1452939472))
                                       + 902641810 * ~((-1452939472 | -1452939472) & (-1452939472 | -1452939472))
                                       + 448474400 * ~((-1452939472 | -1452939472) ^ ~-1452939472)
                                       + -828476485 * ((-1452939472 | ~-1452939472) & ((-1452939472 | -1452939472) ^ -1452939472))
                                       + 355146880 * ((-1452939472 | -1452939472 | ~-1452939472) ^ (-1452939472 ^ -1452939472) & -1452939472);
                                    position619 = 262333059
                                       + -825420461 * (position622 | -1452939472 & position622 & (position622 | position622))
                                       + 119624224 * (~(position622 & -1452939472) | -1452939472)
                                       + -1623312196 * (-1452939472 ^ position622 | position622 ^ position622 | position622 & (position622 ^ -1452939472))
                                       + 1051304145 * (position622 & position622 & position622 & (~-1452939472 | -1452939472 | -1452939472))
                                       + -909530212 * ((position622 | -1452939472) & position622 & (~position622 ^ -1452939472 ^ position622))
                                       + 1277906240 * (~position622 & (-1452939472 | position622 | -1452939472 & -1452939472))
                                       + -421198984 * (-1452939472 & position622 ^ (position622 | -1452939472) ^ ~position622 ^ (-1452939472 | position622))
                                       + -1658403284 * ((position622 | ~-1452939472) ^ ~(position622 ^ position622))
                                       + -1812279725 * ~(~(-1452939472 | position622))
                                       + -2065274371 * ((-1452939472 | ~-1452939472) ^ (-1452939472 | position622) & position622 & position622)
                                       + 478878330 * ~-1452939472
                                       + 1632765095 * (~(position622 & -1452939472) & position622);
                                    position621 = 0;
                                 } else {
                                    position619 = 1637451306;
                                    position621 = -134249936;
                                    position620 = 1791642949;
                                 }
                                 break label185;
                              }

                              position613 = pos.getY();
                           }

                           if (pos.getZ() >= Integer.MAX_VALUE) {
                              break label173;
                           }
                           break label186;
                        }
                     }

                     while (true) {
                        int position623 = position620;
                        if (position621 == 0) {
                           position620 *= 1524323687;
                        }

                        switch (position619 ^ position623) {
                           case -2143022005:
                              if (pos.getZ() <= position617) {
                                 break label176;
                              }

                              int position624 = position620 * -1023232499;
                              position619 = -2072734966;
                              position621 = -1879600684;
                              position620 = position624;
                              continue;
                           case -1896949115:
                              position617 = pos.getZ();
                              int position625 = position620 * 419237955;
                              position619 = -1611305082;
                              position621 = -721465456;
                              position620 = position625;
                              continue;
                           case -1886213047:
                              if (pos.getZ() >= position614) {
                                 break label173;
                              }

                              int position626 = position620 * -239166863;
                              position619 = -897463758;
                              position621 = -1376229981;
                              position620 = position626;
                              continue;
                           case -1750736431:
                              if (!position618.hasNext()) {
                                 return new Box(position612, position613, position614, position615, position616, position617);
                              }

                              pos = (BlockPos)position618.next();
                              int position627 = position620 * -420402869;
                              position619 = 1444921270;
                              position621 = -719817236;
                              position620 = position627;
                              continue;
                           case -1328343799:
                              position616 = pos.getY();
                              int position628 = position620 * 1542431615;
                              position619 = 2059766368;
                              position621 = 696646952;
                              position620 = position628;
                              continue;
                           case -1269110699:
                              int position629 = 504694661
                                 + -1633354677 * (position621 | position621 | position621 | position621 | position621 ^ position621)
                                 + -1218416986 * (~position621 & (position621 | position621) & position621)
                                 + 1514162334 * (~(position621 & position621) & (position621 & position621 | position621))
                                 + -216773019 * ~(~position621 & (position621 | position621))
                                 + -616057682 * ((position621 | position621) & position621 & position621 & (position621 | position621))
                                 + -2045554937 * ~(~position621 | position621 ^ position621)
                                 + -2117107477 * (position621 & (~position621 | position621 ^ position621))
                                 + 1302718478 * ((position621 | position621 | position621 ^ position621) ^ ~position621 ^ position621 ^ position621)
                                 + -775280157 * (((position621 | position621) ^ position621 & position621) & (position621 ^ position621 ^ (position621 | position621)))
                                 + -1966004930 * (position621 & ~(position621 & position621))
                                 + 1920539609 * ~(position621 & position621 ^ position621 & position621)
                                 + -1897096884 * ~(position621 & (position621 ^ position621));
                              position619 = -701055170
                                 + -497294481 * (~(~position621) ^ position621)
                                 + 2029071678 * ((position629 | position621 | position621 & position621) & position621 & position629 & position621 & position621)
                                 + -161553643 * ~(position629 & position621 | position621 | position629)
                                 + -50504961 * position629
                                 + 1936681715 * ((position629 & position621 ^ position621) & (position629 ^ position621 & position629))
                                 + -326253687 * (position629 & position621 ^ position629 | position621)
                                 + -1976687622 * ((position621 & position621 | position621) ^ (position621 | position629) ^ (position629 | position629))
                                 + -52577509 * (position629 ^ position621 & position629 | position621 ^ position629 | position629 & position629)
                                 + -570595441 * (~(~position629) | ~(position621 ^ position629))
                                 + 267782515 * (~position621 & (position629 | position621) & position629)
                                 + 568716345 * (position629 & position629 & position621 & position621)
                                 + -353317887 * position621;
                              position621 = 0;
                              continue;
                           case -1211119045:
                              return new Box(position612, position613, position614, position615, position616, position617);
                           case -1117433135:
                              if (pos.getX() <= position615) {
                                 if (pos.getY() > position616) {
                                    position616 = pos.getY();
                                 }
                                 break label180;
                              }

                              int position630 = position620 * -1769601527;
                              position619 = -1794969184;
                              position621 = 2078593126;
                              position620 = position630;
                              continue;
                           case -1100436645:
                              position612 = Integer.MAX_VALUE;
                              int value214 = position620 * -1725744035;
                              position619 = -533408440;
                              position621 = -1583952905;
                              position620 = value214;
                              continue;
                           case -812128171:
                              break label176;
                           case -312083073:
                              int value215 = -1355202534
                                 + 1160455643 * ((position621 & position621 | ~position621) ^ position621 & position621 ^ position621 & position621)
                                 + 681154870 * position621
                                 + -824351560 * (position621 | position621 & position621 | position621 | position621)
                                 + 448974550 * position621
                                 + -1834131993 * (position621 & position621 ^ position621 ^ position621 | position621 ^ position621 & position621)
                                 + -1601948415 * (position621 ^ position621 ^ ~position621 | position621 & position621 & (position621 ^ position621))
                                 + -829047528 * ((~position621 | position621) ^ position621 & position621 & position621 & position621)
                                 + -942107284 * (~(position621 & position621) ^ (position621 | position621 | position621))
                                 + 902641810 * ~((position621 | position621) & (position621 | position621))
                                 + 448474400 * ~((position621 | position621) ^ ~position621)
                                 + -828476485 * ((position621 | ~position621) & ((position621 | position621) ^ position621))
                                 + 355146880 * ((position621 | position621 | ~position621) ^ (position621 ^ position621) & position621);
                              position619 = 262333059
                                 + -825420461 * (value215 | position621 & value215 & (value215 | value215))
                                 + 119624224 * (~(value215 & position621) | position621)
                                 + -1623312196 * (position621 ^ value215 | value215 ^ value215 | value215 & (value215 ^ position621))
                                 + 1051304145 * (value215 & value215 & value215 & (~position621 | position621 | position621))
                                 + -909530212 * ((value215 | position621) & value215 & (~value215 ^ position621 ^ value215))
                                 + 1277906240 * (~value215 & (position621 | value215 | position621 & position621))
                                 + -421198984 * (position621 & value215 ^ (value215 | position621) ^ ~value215 ^ (position621 | value215))
                                 + -1658403284 * ((value215 | ~position621) ^ ~(value215 ^ value215))
                                 + -1812279725 * ~(~(position621 | value215))
                                 + -2065274371 * ((position621 | ~position621) ^ (position621 | value215) & value215 & value215)
                                 + 478878330 * ~position621
                                 + 1632765095 * (~(value215 & position621) & value215);
                              position621 = 0;
                              continue;
                           case 84296263:
                              position618 = list.iterator();
                              int position631 = position620 * 173020509;
                              position619 = -1145962590;
                              position621 = -1452939472;
                              position620 = position631;
                              continue;
                           case 154980495:
                              position614 = pos.getZ();
                              int position632 = position620 * 1906550865;
                              position619 = -492921452;
                              position621 = 842246555;
                              position620 = position632;
                              continue;
                           case 190040943:
                              int position633 = -1100015386
                                 + -171671998 * (~(position621 | position621) | position621 & (position621 ^ position621))
                                 + -233893708 * ~(position621 & (position621 ^ position621))
                                 + 240299735 * ((position621 ^ position621 | position621 ^ position621) ^ (position621 ^ position621 | position621 & position621))
                                 + 1253548646 * (position621 & position621 ^ position621 & position621 ^ position621)
                                 + 1732107517 * (~(~position621) & (~position621 ^ ~position621))
                                 + 148070012 * position621
                                 + -814367544 * position621
                                 + 1851160659 * position621
                                 + -1412321275 * (~(position621 ^ position621) | position621 | position621 | position621)
                                 + -509807338 * ~(~(~position621))
                                 + 934776452 * position621
                                 + -770666252 * ~(position621 & position621 ^ position621);
                              position619 = 1212768108
                                 + 1835515351 * position621
                                 + -1892009086 * ((position633 ^ position621) & position621 | position633)
                                 + -813225959 * (position621 & position621 & position633 ^ ~position633)
                                 + 529676287 * (~position633 & (position633 | position621) ^ position633)
                                 + 1489829583 * ((position633 | position621 & position633) ^ (position621 ^ position621 | position621))
                                 + 1300180947 * position633
                                 + -1963012134 * (position633 ^ (position621 ^ position621 | position633 ^ position621))
                                 + -443969320 * (~(position621 & position633) | ~(~position633))
                                 + -1261016203 * position633
                                 + -979887486 * (position633 | position633)
                                 + -1864414972 * (position621 & position621 & position633 & position633)
                                 + -1637468328 * (position621 & ~(position621 & position621));
                              position621 = 0;
                              continue;
                           case 481777691:
                              position614 = Integer.MAX_VALUE;
                              int position634 = position620 * -260444195;
                              position619 = 1651076128;
                              position621 = -260164334;
                              position620 = position634;
                              continue;
                           case 587277713:
                              position612 = pos.getX();
                              int position635 = position620 * -1991740617;
                              position619 = -883190920;
                              position621 = -616186483;
                              position620 = position635;
                              continue;
                           case 651411205:
                              position617 = Integer.MIN_VALUE;
                              int position636 = position620 * 2086472275;
                              position619 = 2123126200;
                              position621 = -1430428172;
                              position620 = position636;
                              continue;
                           case 676362665:
                              position613 = Integer.MAX_VALUE;
                              int position637 = position620 * 95605639;
                              position619 = -1972063918;
                              position621 = 324548202;
                              position620 = position637;
                              continue;
                           case 1083147151:
                              position613 = pos.getY();
                              int position638 = position620 * -890347663;
                              position619 = -883807804;
                              position621 = 894100179;
                              position620 = position638;
                              continue;
                           case 1499085365:
                              position616 = Integer.MIN_VALUE;
                              int position639 = position620 * -1765420629;
                              position619 = 1454970340;
                              position621 = -1625495310;
                              position620 = position639;
                              continue;
                           case 1752217681:
                              if (pos.getX() < position612) {
                                 int position640 = position620 * -1409631389;
                                 position619 = -1240858894;
                                 position621 = 274800640;
                                 position620 = position640;
                                 continue;
                              }

                              if (pos.getY() < position613) {
                                 position613 = pos.getY();
                              }
                              break;
                           case 1804991133:
                              position615 = pos.getX();
                              int position641 = position620 * -1433003283;
                              position619 = -560945904;
                              position621 = -910747553;
                              position620 = position641;
                              continue;
                           case 1939974689:
                              position615 = Integer.MIN_VALUE;
                              int position642 = position620 * -502813057;
                              position619 = 1876442584;
                              position621 = -578456090;
                              position620 = position642;
                              continue;
                           case 2106221015:
                              if (pos.getY() < position613) {
                                 int position643 = position620 * -2015825643;
                                 position619 = -1032452766;
                                 position621 = -281157133;
                                 position620 = position643;
                                 continue;
                              }
                              break;
                           case 2127967497:
                              if (pos.getY() <= position616) {
                                 break label180;
                              }

                              int position644 = position620 * 246402189;
                              position619 = -2092581096;
                              position621 = -1226083502;
                              position620 = position644;
                              continue;
                           default:
                              return null;
                        }

                        if (pos.getZ() < position614) {
                           position614 = pos.getZ();
                        }
                        break label173;
                     }
                  }

                  position614 = pos.getZ();
               }

               if (pos.getX() > position615) {
                  position615 = pos.getX();
               }

               if (pos.getY() > position616) {
                  position616 = pos.getY();
               }

               if (pos.getZ() > position617) {
                  position617 = pos.getZ();
               }
               break label176;
            }

            if (pos.getZ() > position617) {
               position617 = pos.getZ();
            }
            break label176;
         }

         position617 = pos.getZ();
      }

      while (position618.hasNext()) {
         BlockPos position645 = (BlockPos)position618.next();
         if (position645.getX() < position612) {
            position612 = position645.getX();
         }

         if (position645.getY() < position613) {
            position613 = position645.getY();
         }

         if (position645.getZ() < position614) {
            position614 = position645.getZ();
         }

         if (position645.getX() > position615) {
            position615 = position645.getX();
         }

         if (position645.getY() > position616) {
            position616 = position645.getY();
         }

         if (position645.getZ() > position617) {
            position617 = position645.getZ();
         }
      }

      return new Box(position612, position613, position614, position615, position616, position617);
   }

   public static boolean isPosition52(Box box, BlockPos pos) {
      Stream position646 = createPosition44(box, pos).stream();
      Predicate predicate = new Predicate() {
         @Override
         public boolean test(Object pos) {
            return BlockUtils.isPosition24((BlockPos)pos);
         }
      };
      return position646.anyMatch(predicate);
   }

   public static Direction createPosition43(BlockPos pos, LivingEntity living) {
      if (Math.abs(living.getX() - (pos.getX() + 0.5)) < 2.0 && Math.abs(living.getZ() - (pos.getZ() + 0.5)) < 2.0) {
         EntityPose entityPose = living.getPose();
         double position647 = living.getY() + living.getEyeHeight(entityPose);
         if (position647 - pos.getY() > 2.0) {
            return Direction.UP;
         }

         if (pos.getY() - position647 > 0.0) {
            return Direction.DOWN;
         }
      }

      return living.getHorizontalFacing().getOpposite();
   }

   public static List createPosition44(Box box, BlockPos pos) {
      ArrayList arrayList = new ArrayList();

      for (int position648 = (int)Math.floor(box.minX); position648 < Math.ceil(box.maxX); position648++) {
         for (int position649 = (int)Math.floor(box.minZ); position649 < Math.ceil(box.maxZ); position649++) {
            ArrayList position650 = arrayList;
            BlockPos position651 = new BlockPos(position648, pos.getY(), position649);
            position650.add(position651);
         }
      }

      return arrayList;
   }

   public static List createPosition45(Box box) {
      ArrayList arrayList = new ArrayList();

      for (int position652 = (int)Math.floor(box.minX); position652 < Math.ceil(box.maxX); position652++) {
         for (int position653 = (int)Math.floor(box.minY); position653 < Math.ceil(box.maxY); position653++) {
            for (int position654 = (int)Math.floor(box.minZ); position654 < Math.ceil(box.maxZ); position654++) {
               ArrayList position655 = arrayList;
               BlockPos pos = new BlockPos(position652, position653, position654);
               position655.add(pos);
            }
         }
      }

      return arrayList;
   }

   public static List createPosition46(Box box) {
      ArrayList arrayList = new ArrayList();
      int position656 = MathHelper.floor(box.minX);
      int position657 = MathHelper.floor(box.minY);
      int position658 = MathHelper.floor(box.minZ);
      int position659 = MathHelper.floor(box.maxX);
      int position660 = MathHelper.floor(box.maxY);
      int position661 = MathHelper.floor(box.maxZ);

      for (int position662 = position656; position662 <= position659; position662++) {
         for (int position663 = position657; position663 <= position660; position663++) {
            for (int position664 = position658; position664 <= position661; position664++) {
               ArrayList position665 = arrayList;
               BlockPos pos = new BlockPos(position662, position663, position664);
               position665.add(pos);
            }
         }
      }

      return arrayList;
   }
}
