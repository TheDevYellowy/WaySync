package je.wayrith.invsync.mixin;

import je.wayrith.invsync.util.SyncManager;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.PlayerManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MinecraftServer.class)
public abstract class ServerMixin {
  @Shadow
  public abstract PlayerManager getPlayerManager();

  @Inject(method = "saveAll", at = @At("TAIL"))
  public void onSave(boolean suppressLogs, boolean flush, boolean force, CallbackInfoReturnable<Boolean> cir) {
    getPlayerManager().getPlayerList().forEach(SyncManager::invokeSave);
  }
}
