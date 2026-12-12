package io.github.beykusy.folioseek.gametest.mixin;

import io.github.beykusy.folioseek.ReaderClientTest;

import net.minecraft.client.GameNarrator;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Observe the game dispatch boundary, not the platform speech synthesizer. */
@Mixin(GameNarrator.class)
abstract class NarratorDispatchProbeMixin {
    @Inject(method = "saySystemQueued(Lnet/minecraft/network/chat/Component;)V", at = @At("HEAD"), require = 1)
    private void folioseek$observeQueuedSystemMessage(Component message, CallbackInfo callback) {
        ReaderClientTest.observeFindDispatch(message);
    }
}
