package net.outmoded.outmodedEngine.database;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.core.JsonProcessingException;
import net.outmoded.outmodedEngine.Co;
import net.outmoded.outmodedEngine.OutmodedEngine;
import net.outmoded.outmodedEngine.live.Model;
import net.outmoded.outmodedEngine.template.TemplateUtils;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataContainer;
import org.jetbrains.annotations.NotNull;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.lang.ref.Reference;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

// this is a singleton as there is exactly ZERO reason for it not to be
public class Database {

    //NOTE all database calls must have an async block using connection as the lock
    private Connection connection;
    private final Object syncLock = new Object();

    private Database() {}

    private static class SingletonHelper {
        private static final Database SINGLETON_INSTANCE = new Database();
    }

    public static Database getInstance() {
        return Database.SingletonHelper.SINGLETON_INSTANCE;
    }

    public void load(){
        if (connection != null)
            throw new RuntimeException("cannot load database more than once");

        this.connect();
        this.createTables();
    }

    private void connect() {
        try {
            if (this.connection != null && !this.connection.isClosed())
                return;

            Class.forName("org.sqlite.JDBC");

            final File file = new File(OutmodedEngine.getInstance().getDataFolder(), "save_data.sqlite");

            if (!file.exists())
                file.createNewFile();

            final String jdbcUrl = "jdbc:sqlite:" + file.getAbsolutePath();
            this.connection = DriverManager.getConnection(jdbcUrl);

        } catch (final Exception ex) {
            Co.sevr(" Failed to connect to database: " + ex.getMessage());
        }
    }


    private void createTables() {

        try {
            final Statement statement = this.connection.createStatement();
            statement.execute("PRAGMA foreign_keys = ON");

            statement.execute("CREATE TABLE IF NOT EXISTS save_data (" +
                    "model_uuid VARCHAR(36) PRIMARY KEY, " +
                    "model_template NOT NULL," +

                    "chunk_id NOT NULL," +
                    "location NOT NULL," +
                    "dataholder" +
                    ")");

            // Create index for faster lookups
            statement.execute("CREATE INDEX IF NOT EXISTS chunk_ids ON save_data (chunk_id)");

            statement.close();

        } catch (final SQLException ex) {
            Co.sevr("Failed to create tables: " + ex.getMessage());
        }
    }

    public List<ModelData> getModelsInChunk(long chunkId) {
        final List<ModelData> modelClasses = new ArrayList<>();

        try {
            String sql = "SELECT * FROM save_data WHERE chunk_id = ?";

            final PreparedStatement statement = this.connection.prepareStatement(sql);

            statement.setLong(1, chunkId);

            final ResultSet resultSet = statement.executeQuery();

            while (resultSet.next())
                modelClasses.add(ModelData.fromDatabase(resultSet));

            resultSet.close();
            statement.close();

        } catch (final SQLException ex) {
            ex.printStackTrace();
        }

        return modelClasses;
    }

    public boolean removeModel(UUID modelUuid) {
        synchronized (this.connection) {
            try {

                final PreparedStatement statement = this.connection.prepareStatement(
                        "DELETE FROM save_data WHERE model_uuid = ?");

                statement.setString(1, modelUuid.toString()); // Bind the UUID parameter

                final int rows = statement.executeUpdate();
                statement.close();

                return rows > 0;

            } catch (final SQLException ex) {
                ex.printStackTrace();

                return false;
            }
        }
    }

    /**
     * Close the database connection
     */
    public void close() {
        synchronized (syncLock) {
            try {
                if (this.connection != null && !this.connection.isClosed()) {
                    this.connection.close();
                    this.connection = null; // so that the database can be restarted if need
                    Co.sevr("Database connection closed.");
                }
            } catch (final SQLException ex) {
                Co.sevr("sql error "+ex.getSQLState());
            }
        }
    }

    public boolean addModel(ModelData modelData) {
        synchronized (syncLock) {

            try {
                //removeModel(modelClass.uuid);
                //Location location = modelClass.getOriginLocation();
                //String chunk_id = location.getWorld().getName()+"|x-"+location.getChunk().getX()+"|z-"+location.getChunk().getZ();

                final PreparedStatement statement = this.connection.prepareStatement(
                        "INSERT INTO save_data (model_uuid, model_template, chunk_id, location, dataholder) VALUES (?, ?, ?, ?, ?)");

                statement.setString(1, modelData.uuid().toString());
                statement.setString(2, modelData.getTemplateKey().toString());
                statement.setLong(3, modelData.getChunkId());
                statement.setString(4, TemplateUtils.mapper().writeValueAsString(modelData.location));

                final int rows = statement.executeUpdate();
                statement.close();
                return rows > 0;

            } catch (final SQLException ex) {
                ex.printStackTrace();

                return false;
            } catch (JsonProcessingException e) {
                throw new RuntimeException(e);
            }
        }
    }

    //TODO needs work
    public static class ModelData{
        private UUID uuid;
        private NamespacedKey templateKey;
        private ImmutableLocation location;
        private long chunkId;
        //private String userData;

        private ModelData(){}

        public static ModelData fromDatabase(ResultSet row) throws SQLException {
            ModelData modelData = new ModelData();

            modelData.uuid = UUID.fromString(row.getString("model_uuid"));
            modelData.templateKey = NamespacedKey.fromString(row.getString("model_template"));

            try {
                // should never trigger error
                modelData.location = TemplateUtils.mapper().readValue(row.getString("location"), ImmutableLocation.class);
            } catch (JsonProcessingException e) {
                throw new RuntimeException(e);
            }

            modelData.chunkId = row.getLong("chunk_id");

            return null;
        }

        public static ModelData toModelData(@NotNull("passed model is null") Model model){
            ModelData data = new ModelData();

            data.uuid = model.getUuid();
            data.templateKey = model.getTemplateKey();
            data.location = new ImmutableLocation(model.getLocation());
            data.chunkId = model.getLocation().getChunk().getChunkKey();

            return data;
        }

        public UUID uuid(){ return uuid; }

        public NamespacedKey getTemplateKey(){ return templateKey; }

        public ImmutableLocation getLocation(){ return location; }

        public long getChunkId() { return chunkId; }
    }


}
