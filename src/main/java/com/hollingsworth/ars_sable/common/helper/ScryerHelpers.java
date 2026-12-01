package com.hollingsworth.ars_sable.common.helper;

import com.hollingsworth.arsnouveau.ArsNouveau;
import com.hollingsworth.arsnouveau.common.block.ScryerCrystal;
import com.hollingsworth.arsnouveau.common.entity.ScryerCamera;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.mixinterface.entity.entity_sublevel_collision.EntityMovementExtension;
import dev.ryanhcode.sable.sublevel.SubLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ChunkTrackingView;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;

public class ScryerHelpers {

    public static boolean isInSublevel(Level level, BlockPos pos) {
        return Sable.HELPER.getContaining(level, pos.getCenter()) != null;
    }

    public static BlockPos projectChunkCenter(Level level, BlockPos pos) {
        SubLevel subLevel = Sable.HELPER.getContaining(level, pos.getCenter());
        if (subLevel == null) {
            return pos;
        }
        return BlockPos.containing(subLevel.logicalPose().transformPosition(pos.getCenter()));
    }

    public static boolean isSublevelCamera(ScryerCamera camera) {
        return isInSublevel(camera.level(), camera.getMountPos());
    }

    @Nullable
    public static SubLevel mountedSublevel(ScryerCamera camera) {
        return Sable.HELPER.getContaining(camera.level(), camera.getMountPos().getCenter());
    }

    public static Vec3 mountedLocalPos(ScryerCamera camera) {
        BlockPos mountPos = camera.getMountPos();
        Vec3 localPos = mountPos.getCenter();
        BlockState state = camera.level().getBlockState(mountPos);
        if (state.hasProperty(ScryerCrystal.FACING) && state.getValue(ScryerCrystal.FACING) == Direction.DOWN) {
            localPos = localPos.add(0.0, 0.25, 0.0);
        }
        return localPos;
    }

    public static void attachCameraToSublevel(ScryerCamera camera) {
        SubLevel subLevel = mountedSublevel(camera);
        if (subLevel == null) {
            return;
        }
        camera.setPos(subLevel.logicalPose().transformPosition(camera.position()));
        ((EntityMovementExtension) camera).sable$setTrackingSubLevel(subLevel);
    }

    public static void serverTickFollow(ScryerCamera camera) {
        if (!(camera.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        SubLevel subLevel = mountedSublevel(camera);
        if (subLevel == null) {
            ((EntityMovementExtension) camera).sable$setTrackingSubLevel(null);
            return;
        }
        ((EntityMovementExtension) camera).sable$setTrackingSubLevel(subLevel);
        ChunkPos oldChunk = camera.chunkPosition();
        ChunkTrackingView oldView = camera.getCameraChunks();
        camera.setPos(subLevel.logicalPose().transformPosition(mountedLocalPos(camera)));
        if (camera.chunkPosition().equals(oldChunk) || !(oldView instanceof ChunkTrackingView.Positioned positioned)) {
            return;
        }
        camera.setChunkLoadingDistance(positioned.viewDistance());
        ChunkTrackingView newView = camera.getCameraChunks();
        ChunkTrackingView.difference(oldView, newView,
                entering -> ArsNouveau.ticketController.forceChunk(serverLevel, camera, entering.x, entering.z, true, false),
                leaving -> ArsNouveau.ticketController.forceChunk(serverLevel, camera, leaving.x, leaving.z, false, false));
        camera.setHasSentChunks(false);
    }

    public static void clientTickFollow(ScryerCamera camera) {
        SubLevel subLevel = mountedSublevel(camera);
        if (subLevel == null) {
            ((EntityMovementExtension) camera).sable$setTrackingSubLevel(null);
            return;
        }
        ((EntityMovementExtension) camera).sable$setTrackingSubLevel(subLevel);
        camera.xOld = camera.xo = camera.getX();
        camera.yOld = camera.yo = camera.getY();
        camera.zOld = camera.zo = camera.getZ();
        camera.setPos(subLevel.logicalPose().transformPosition(mountedLocalPos(camera)));
    }
}
