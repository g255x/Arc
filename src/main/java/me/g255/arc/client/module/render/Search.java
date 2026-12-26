package me.g255.arc.client.module.render;

import java.awt.Color;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Predicate;
import net.minecraft.block.BlockState;
import me.g255.arc.client.module.player.Freecam;
import me.g255.arc.client.model.render.ShapeMode;
import org.joml.Vector3f;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Box;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientChunkManager;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ColorHelper.Argb;
import net.minecraft.world.BlockView;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.WorldChunk;
import me.g255.arc.client.event.EventPhase;
import me.g255.arc.client.event.OnGameJoinEvent;
import me.g255.arc.client.event.UnknownEvent3;
import me.g255.arc.client.event.movement.MoveToWorldEvent;
import me.g255.arc.client.event.world.OnChunkDataEvent;
import me.g255.arc.client.event.world.SetBlockStateEvent;
import me.g255.arc.client.event.world.UnloadBlockEntitiesEvent;
import me.g255.arc.client.module.ClientModule;
import me.g255.arc.client.module.ModuleCategory;
import me.g255.arc.client.setting.BlockListSetting;
import me.g255.arc.client.setting.BooleanSetting;
import me.g255.arc.client.setting.NumberSetting;
import me.g255.arc.client.setting.Setting;
import me.g255.arc.client.utils.render.Render3DContext;
import me.g255.arc.client.utils.render.SearchPlayerWorldRendererUtils;
import me.g255.arc.client.utils.world.CollisionUtils;
import me.g255.arc.client.eventbus.annotation.EventListener;

public class Search extends ClientModule {
   private final Map map = new ConcurrentHashMap();
   private final ExecutorService executorService = Executors.newSingleThreadExecutor();
   Setting blocks = this.registerSetting(
      new BlockListSetting("Blocks", "Valid search blocks", 
         Blocks.NETHER_PORTAL,
         Blocks.END_PORTAL,
         Blocks.ENDER_CHEST,
         Blocks.CHEST,
         Blocks.TRAPPED_CHEST,
         Blocks.DISPENSER,
         Blocks.DROPPER,
         Blocks.SHULKER_BOX,
         Blocks.BLACK_SHULKER_BOX,
         Blocks.BLUE_SHULKER_BOX,
         Blocks.LIGHT_BLUE_SHULKER_BOX,
         Blocks.GREEN_SHULKER_BOX,
         Blocks.CYAN_SHULKER_BOX,
         Blocks.BROWN_SHULKER_BOX,
         Blocks.GRAY_SHULKER_BOX,
         Blocks.LIGHT_GRAY_SHULKER_BOX,
         Blocks.LIME_SHULKER_BOX,
         Blocks.MAGENTA_SHULKER_BOX,
         Blocks.ORANGE_SHULKER_BOX,
         Blocks.PINK_SHULKER_BOX,
         Blocks.PURPLE_SHULKER_BOX,
         Blocks.RED_SHULKER_BOX,
         Blocks.WHITE_SHULKER_BOX,
         Blocks.YELLOW_SHULKER_BOX,
         Blocks.SPAWNER,
         Blocks.END_PORTAL_FRAME
      )
   );
   Setting tracers = this.registerSetting(new BooleanSetting("Tracers", "Draws tracers to highlighted blocks", false));
   Setting width = this.registerSetting(new NumberSetting("Width", "The line width of the tracer", 1.0F, 1.0F, 5.0F, this::isWidthVisible));
   Setting setting93 = this.registerSetting(new BooleanSetting("Fill", "Fills the render", true));
   Setting softReload = this.registerSetting(new BooleanSetting("SoftReload", "Reloads without clearing the renders", false));
   Setting asynchronous = this.registerSetting(new BooleanSetting("Asynchronous", "Performs calculations on separate threads", true));
   private boolean isSetting88;

   public Search() {
      super("Search", "Highlights specified blocks in the world", ModuleCategory.RENDER);
   }

   @Override
   public void onDisable() {
      if (client.world != null && client.getNetworkHandler() != null) {
         if ((Boolean)this.asynchronous.getValue()) {
            ExecutorService thread23 = this.executorService;
            Runnable runnable = this::createPosition13;
            thread23.submit(runnable);
         } else {
            this.createPosition13();
         }
      }
   }

   private void createPosition13() {
      Iterator position408 = CollisionUtils.getPosition8().iterator();

      while (position408.hasNext()) {
         Chunk chunk2 = (Chunk)position408.next();
         int position409 = chunk2.getPos().getStartX();
         int position410 = chunk2.getPos().getStartZ();

         for (int position411 = chunk2.getBottomY(); position411 < chunk2.getHeight(); position411++) {
            for (int position412 = position409; position412 < position409 + 16; position412++) {
               for (int position413 = position410; position413 < position410 + 16; position413++) {
                  BlockPos pos = new BlockPos(position412, position411, position413);
                  BlockState state = chunk2.getBlockState(pos);
                  if (!state.isAir() && this.isSetting9(state) && !this.map.containsKey(pos)) {
                     this.map.put(pos, state);
                  }
               }
            }
         }
      }

      MinecraftClient module339 = client;
      Runnable runnable = this::findSetting;
      module339.executeSync(runnable);
      if (!this.isSetting88) {
         this.createModule21(Formatting.RED + "This module may cause lag when loading new chunks");
         this.isSetting88 = true;
      }
   }

   @Override
   public String getModuleInfo() {
      return this.map.size() + "";
   }

   @Override
   public void enable() {
      this.map.clear();
   }

   @EventListener
   public void onOnGameJoin(OnGameJoinEvent onGameJoinEvent) {
      this.map.clear();
   }

   @EventListener
   public void onMoveToWorld(MoveToWorldEvent moveToWorldEvent) {
      this.map.clear();
   }

   @EventListener
   public void onOnChunkData(OnChunkDataEvent onChunkDataEvent) {
      ClientChunkManager event1492 = client.world.getChunkManager();
      int event1493 = onChunkDataEvent.getChunkDataS2CPacket().getChunkZ();
      int event1494 = onChunkDataEvent.getChunkDataS2CPacket().getChunkX();
      WorldChunk worldChunk = event1492.getWorldChunk(event1494, event1493, false);
      int event1495 = worldChunk.getPos().getStartX();
      int event1496 = worldChunk.getPos().getStartZ();

      for (int event1497 = worldChunk.getBottomY(); event1497 < worldChunk.getHeight(); event1497++) {
         for (int event1498 = event1495; event1498 < event1495 + 16; event1498++) {
            for (int event1499 = event1496; event1499 < event1496 + 16; event1499++) {
               BlockPos pos = new BlockPos(event1498, event1497, event1499);
               BlockState state = worldChunk.getBlockState(pos);
               this.createEvent29(pos, state);
            }
         }
      }
   }

   public void createEvent29(BlockPos pos, BlockState state) {
      if (!state.isAir() && this.isSetting9(state) && !this.map.containsKey(pos)) {
         this.map.put(pos, state);
      }
   }

   @EventListener
   public void onUnloadBlockEntities(UnloadBlockEntitiesEvent unloadBlockEntitiesEvent) {
      Set event1500 = this.map.entrySet();
      final UnloadBlockEntitiesEvent unloadBlockEntitiesEvent2 = unloadBlockEntitiesEvent;
      Predicate predicate = new Predicate() {
         @Override
         public boolean test(Object unloadBlockEntitiesEvent) {
            return Search.isSetting10(unloadBlockEntitiesEvent2, (Entry)unloadBlockEntitiesEvent);
         }
      };
      event1500.removeIf(predicate);
   }

   @EventListener
   public void onSetBlockState(SetBlockStateEvent setBlockStateEvent) {
      if (this.isSetting9(setBlockStateEvent.getState())) {
         Map event1501 = this.map;
         BlockPos pos = setBlockStateEvent.getPos();
         if (!event1501.containsKey(pos)) {
            event1501 = this.map;
            BlockState state = setBlockStateEvent.getState();
            BlockPos event1502 = setBlockStateEvent.getPos();
            event1501.put(event1502, state);
         }
      } else {
         Map setting764 = this.map;
         BlockPos setting765 = setBlockStateEvent.getPos();
         setting764.remove(setting765);
      }
   }

   @EventListener
   public void setSetting3(UnknownEvent3 unknownEvent3) {
      if (unknownEvent3.getSetting() == this.blocks && unknownEvent3.getEventPhase() == EventPhase.otherEVENT) {
         this.disable();
         this.computeSetting();
      }
   }

   @EventListener
   public void createSetting44(Render3DContext render3DContext) {
      Entity setting766 = client.getCameraEntity();
      if (setting766 instanceof PlayerEntity) {
         PlayerEntity setting767 = (PlayerEntity)setting766;
         if ((Boolean)this.tracers.getValue()) {
            Vector3f vector3f = new Vector3f(0.0F, 0.0F, 1.0F);
            if ((Boolean)client.options.getBobView().getValue() && !Freecam.createSetting110().isEnabled()) {
               MatrixStack matrices = new MatrixStack();
               float event1503 = client.getRenderTickCounter().getTickDelta(true);
               float event1504 = setting767.horizontalSpeed - setting767.prevHorizontalSpeed;
               float matrix283 = -(setting767.horizontalSpeed + event1504 * event1503);
               float matrix284 = MathHelper.lerp(event1503, setting767.prevStrideDistance, setting767.strideDistance);
               matrices.translate(-(double)(MathHelper.sin(matrix283 * (float) Math.PI) * matrix284) * 0.5, Math.abs(MathHelper.cos(matrix283 * (float) Math.PI) * matrix284), 0.0);
               matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(MathHelper.sin(matrix283 * (float) Math.PI) * matrix284 * 3.0F));
               matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(Math.abs(MathHelper.cos(matrix283 * (float) Math.PI - 0.2F) * matrix284) * 5.0F));
               vector3f.mulPosition(matrices.peek().getPositionMatrix().invert());
            }

            Vec3d vec = new Vec3d(vector3f.x, -vector3f.y, vector3f.z);
            vec = vec.rotateX(-(float)Math.toRadians(client.gameRenderer.getCamera().getPitch()));
            vec = vec.rotateY(-(float)Math.toRadians(client.gameRenderer.getCamera().getYaw()));
            vec = vec.add(client.gameRenderer.getCamera().getPos());
            Iterator color249 = this.map.entrySet().iterator();

            while (color249.hasNext()) {
               Entry entry = (Entry)color249.next();
               BlockPos color250 = (BlockPos)entry.getKey();
               Color color = this.createColor11(color250, (BlockState)entry.getValue(), 255);
               render3DContext.boxRenderer.computeColor10(vec.x, vec.y, vec.z, color250.getX() + 0.5, color250.getY() + 0.5, color250.getZ() + 0.5, color, ((Float)this.width.getValue()).floatValue());
            }
         }

         Iterator color251 = this.map.entrySet().iterator();

         while (color251.hasNext()) {
            Entry entry2 = (Entry)color251.next();
            BlockPos color252 = (BlockPos)entry2.getKey();
            VoxelShape voxelShape = ((BlockState)entry2.getValue()).getOutlineShape((BlockView)client.world, color252);
            if (!voxelShape.isEmpty()) {
               Box box = voxelShape.getBoundingBox();
               Box color253 = new Box(
                  color252.getX() + box.minX, color252.getY() + box.minY, color252.getZ() + box.minZ, color252.getX() + box.maxX, color252.getY() + box.maxY, color252.getZ() + box.maxZ
               );
               Color color254 = this.createColor11(color252, (BlockState)entry2.getValue(), 40);
               Color color255 = this.createColor11(color252, (BlockState)entry2.getValue(), 145);
               ShapeMode shapeMode = (Boolean)this.setting93.getValue() ? ShapeMode.SIDE : ShapeMode.Lines;
               render3DContext.boxRenderer.computeColor18(color253, color254, color255, shapeMode);
            }
         }
      }
   }

   private Color createColor11(BlockPos pos, BlockState state, int color256) {
      ClientWorld world2 = client.world;
      int color257 = state.getMapColor((BlockView)world2, pos).color;
      if (state.getBlock() == Blocks.NETHER_PORTAL) {
         color257 = -7141377;
      }

      int setting768 = Argb.getRed(color257);
      int setting769 = Argb.getGreen(color257);
      int setting770 = Argb.getBlue(color257);
      return new Color(setting768, setting769, setting770, color256);
   }

   private boolean isSetting9(BlockState state) {
      return ((BlockListSetting)this.blocks).isEvent14(state.getBlock());
   }

   static boolean isSetting10(UnloadBlockEntitiesEvent unloadBlockEntitiesEvent, Entry entry) {
      return unloadBlockEntitiesEvent.isEvent37((BlockPos)entry.getKey());
   }

   private void findSetting() {
      SearchPlayerWorldRendererUtils.findDistance((Boolean)this.softReload.getValue());
   }

   private Boolean isWidthVisible() {
      return (Boolean)this.tracers.getValue();
   }
}
