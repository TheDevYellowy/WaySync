package je.wayrith.invsync;

import je.wayrith.invsync.database.Database;
import je.wayrith.invsync.util.SyncManager;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

public class Invsync implements ModInitializer {
  private static final Logger logger = LoggerFactory.getLogger(Invsync.class);

  public static Config config;
  public static Database db;

  public static List<String> errors = new ArrayList<>();

  @Override
  public void onInitialize() {
    config = Config.load();
    db = new Database();

    SyncManager.init();

    ServerLifecycleEvents.SERVER_STARTED.register(server -> {
      if(!errors.isEmpty()) logger.error("There were the following errors on startup");
      errors.forEach(logger::error);
    });
  }
}
