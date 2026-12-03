package je.wayrith.invsync.database;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import je.wayrith.invsync.Config;
import je.wayrith.invsync.Invsync;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.StringNbtReader;
import net.minecraft.server.network.ServerPlayerEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;

public class Database {
  private static final Logger logger = LoggerFactory.getLogger(Database.class);
  private static Connection connection;
  static {
    Runtime.getRuntime().addShutdownHook(new Thread(() -> {
      try {
        if(connection != null) connection.close();
      } catch (SQLException ignore) {}
    }));
  }

  public Database() {
    Config config = Config.load();
    try {
      if(config.database.isEmpty()) {
        Invsync.errors.add("You need to edit the config before you're able to use this mod");
        return;
      }
      connection = DriverManager.getConnection(String.format("jdbc:mysql://%s/%s?autoReconnect=true", config.url, config.database), config.username, config.password);
      connection.createStatement().executeUpdate("CREATE TABLE IF NOT EXISTS inventories (uuid CHAR(36), inventory TEXT)");
    } catch (SQLException e) {
      Invsync.errors.add("There was an error connecting to the SQL database\n" + e);
    }
  }

  public boolean createIfNotExists(ServerPlayerEntity player) {
    try {
      String query = "SELECT COUNT(*) FROM inventories WHERE uuid = ?";
      PreparedStatement count = connection.prepareStatement(query);
      count.setString(1, player.getUuidAsString());
      ResultSet countRes = count.executeQuery();

      int rows = 0;
      while(countRes.next()) {
        rows = countRes.getInt(1);
      }

      if(rows < 1) {
        PreparedStatement create = connection.prepareStatement("INSERT INTO inventories (uuid, inventory) VALUES (?, ?)");
        create.setString(1, player.getUuidAsString());
        create.setString(2, "");

        int inserted = create.executeUpdate();

        return inserted > 0;
      } else return true;
    } catch (SQLException e) {
      throw new RuntimeException(e);
    }
  }

  public boolean save(ServerPlayerEntity player) {
    try {
      PreparedStatement stmt = connection.prepareStatement("UPDATE inventories SET inventory = ? WHERE uuid = ?");
      stmt.setString(1, InventoryParser.stringify(player.getInventory()));
      stmt.setString(2, player.getUuidAsString());

      return stmt.executeUpdate() > 0;
    } catch (SQLException e) {
      logger.error("There was an error saving data for {} their inventory is {}\n{}", player.getUuidAsString(), InventoryParser.stringify(player.getInventory()), e);
      return false;
    }
  }

  public boolean load(ServerPlayerEntity player) {
    try {
      PreparedStatement stmt = connection.prepareStatement("SELECT * FROM inventories WHERE uuid = ?");
      stmt.setString(1, player.getUuidAsString());

      ResultSet res = stmt.executeQuery();
      while(res.next()) {
        String inv = res.getString("inventory");
        InventoryParser.fromString(inv, player);
      }

      return true;
    } catch (SQLException | CommandSyntaxException e) {
      logger.error("There was an error getting the saved data from {}\n{}", player.getUuidAsString(), e);
      return false;
    }
  }

  private static class InventoryParser {
    static String stringify(PlayerInventory inventory) {
      return (inventory.writeNbt(new NbtList())).asString();
    }

    static void fromString(String inventory, ServerPlayerEntity player) throws CommandSyntaxException {
      PlayerInventory inv = player.getInventory();
      NbtList list = (NbtList) (new StringNbtReader(new StringReader(inventory))).parseElement();
      inv.readNbt(list);
    }
  }
}
