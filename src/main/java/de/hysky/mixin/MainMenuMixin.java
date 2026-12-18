package de.hysky.mixin;

import de.hysky.SimpleModpackUpdateChecker;

import java.lang.management.ManagementFactory;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.toast.SystemToast;
import net.minecraft.client.toast.ToastManager;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

@Mixin(MinecraftClient.class)
public class MainMenuMixin {
    @Unique
    final Logger LOGGER = LoggerFactory.getLogger("simple-modpack-update-checker");

    @Unique
    private boolean smuc$notificationShown;

    @Inject(method = "collectLoadTimes", at = @At("RETURN"))
    private void onInit(CallbackInfo ci) {
        long timeMillis = ManagementFactory.getRuntimeMXBean().getUptime();
        LOGGER.info("[simple-modpack-update-checker | Startup Time] timeMillis = {}", timeMillis / 1000.0);
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void smuc$showUpdateWhenReady(CallbackInfo ci) {
        Text message = SimpleModpackUpdateChecker.updateMessage;
        if (!smuc$notificationShown && message != null) {
            ToastManager manager = ((MinecraftClient)(Object)this).getToastManager();
            SystemToast.show(manager, SystemToast.Type.PERIODIC_NOTIFICATION, Text.literal("Modpack Update Available").formatted(Formatting.DARK_AQUA, Formatting.BOLD), message);
            smuc$notificationShown = true;
            LOGGER.warn("[simple-modpack-update-checker | Modpack Info] {}", message.getString());
        }
    }
}
