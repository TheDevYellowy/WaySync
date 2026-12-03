package je.wayrith.invsync;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class Config {
  private static final Logger logger = LoggerFactory.getLogger(Config.class);
  private static final String path = "config/";
  private static final String name = "waysync";
  private static final String ext = ".json";

  public final String url;
  public final String database;
  public final String username;
  public final String password;

  private Config() {
    this.url = "localhost:3306";
    this.database = "";
    this.username = "";
    this.password = "";
  }


  private static Gson getGson() { return new GsonBuilder().setPrettyPrinting().create(); }

  public static Config load() {
    try {
      File file = new File(path+name+ext);
      File folder = new File(path);
      if(!folder.exists()) folder.mkdirs();
      if(!file.exists()) {
        file.createNewFile();
        try (FileWriter writer = new FileWriter(file)) {
          Config.getGson().toJson(new Config(), writer);
        } catch (Exception write) {
          logger.error(write.getMessage());
        }
      }

      return Config.getGson().fromJson(new FileReader(file), Config.class);
    } catch (IOException io) {
      logger.error(io.getMessage());
      return new Config();
    }
  }
}
