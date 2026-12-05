package dev.yuvi.tbot.mixin;

import dev.yuvi.tbot.TBotClient;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayerInteractionManager.class)
public abstract class AttackTrackerMixin {
    @Inject(method = "attackEntity", at = @At("HEAD"))
    private void tbot$rememberTarget(PlayerEntity player, Entity target, CallbackInfo ci) {
        TBotClient.rememberAttacked(target);
    }
}
