package com.hollingsworth.ars_sable.mixin.camera;

import com.hollingsworth.ars_sable.common.helper.ScryerHelpers;
import com.hollingsworth.arsnouveau.common.camera.CameraController;
import com.hollingsworth.arsnouveau.common.entity.ScryerCamera;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CameraController.class)
public class CameraControllerMixin {
    
    @Inject(method = "onClientTick(Lnet/neoforged/neoforge/client/event/ClientTickEvent$Post;)V", at = @At("TAIL"))
    private static void ars_sable$followRenderPosition(ClientTickEvent.Post event, CallbackInfo ci) {
        Entity cameraEntity = Minecraft.getInstance().cameraEntity;
        if (cameraEntity instanceof ScryerCamera camera && ScryerHelpers.isSublevelCamera(camera)) {
            CameraController.setRenderPosition(cameraEntity);
        }
    }
}
