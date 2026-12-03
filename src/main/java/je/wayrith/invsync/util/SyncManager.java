package je.wayrith.invsync.util;

import je.wayrith.invsync.Invsync;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.server.network.ServerPlayerEntity;

public class SyncManager {
  public static void init() {
    ServerPlayConnectionEvents.INIT.register((handler, server) -> new Thread(() -> {
      Invsync.db.createIfNotExists(handler.getPlayer());
    }).start());

    ServerPlayConnectionEvents.JOIN.register(((handler, sender, server) -> new Thread(() -> {
      invokeLoad(handler.getPlayer());
    }).start()));

    ServerPlayConnectionEvents.DISCONNECT.register(((handler, server) -> new Thread(() -> {
      invokeSave(handler.getPlayer());
    }).start()));
  }

  public static void invokeSave(ServerPlayerEntity player) {
    Invsync.db.save(player);
  }

  public static void invokeLoad(ServerPlayerEntity player) {
    Invsync.db.load(player);
  }
}
