package com.hollingsworth.ars_sable.mixin.camera;

import com.hollingsworth.ars_sable.common.helper.ScryerHelpers;
import com.hollingsworth.arsnouveau.common.entity.ScryerCamera;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ScryerCamera.class)
public class ScryerCameraMixin {

    @Inject(method = "<init>(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)V", at = @At("TAIL"))
    private void ars_sable$projectOutOfSublevel(Level level, BlockPos pos, CallbackInfo ci) {
        ScryerHelpers.attachCameraToSublevel((ScryerCamera) (Object) this);
    }

    // Follow the sublevel each tick: the server re-projects + re-streams chunks, the client re-derives its position
    // from the synced mount position.
    @Inject(method = "tick", at = @At("TAIL"))
    private void ars_sable$followSublevel(CallbackInfo ci) {
        ScryerCamera self = (ScryerCamera) (Object) this;
        if (self.isRemoved()) {
            return;
        }
        if (self.level().isClientSide()) {
            ScryerHelpers.clientTickFollow(self);
        } else {
            ScryerHelpers.serverTickFollow(self);
        }
    }
}
