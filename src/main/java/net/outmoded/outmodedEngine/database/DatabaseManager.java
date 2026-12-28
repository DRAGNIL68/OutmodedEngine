package net.outmoded.outmodedEngine.database;

import net.outmoded.outmodedEngine.live.Model;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

import java.util.Iterator;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;

public class DatabaseManager {
    CopyOnWriteArrayList<ModelLoadCallback> loadCallbacks = new CopyOnWriteArrayList<>();
    CopyOnWriteArrayList<ModelUnloadCallback> unloadCallbacks = new CopyOnWriteArrayList<>();

    private DatabaseManager() {}

    private static class SingletonHelper {
        private static final DatabaseManager SINGLETON_INSTANCE = new DatabaseManager();
    }

    public static DatabaseManager getInstance() {
        return DatabaseManager.SingletonHelper.SINGLETON_INSTANCE;
    }

    public void addModel(@NotNull Model model){
        Database.getInstance().addModel(Database.ModelData.toModelData(model));
    }

    public void removeModelData(@NotNull UUID uuid){
        Database.getInstance().removeModel(uuid);
    }

    public List<Database.ModelData> getModelDataInChunk(String chunkId){
       return Database.getInstance().getModelsInChunk(chunkId);
    }


    /**
     * used to register callbacks for model loading
     * NOT run async
     * @param callback
     */
    public void registerCallback(@NotNull ModelUnloadCallback callback){
        unloadCallbacks.add(callback);
    }

    /**
     * used to register callbacks for model loading
     * NOT run async
     * @param callback
     */
    public void registerCallback(@NotNull ModelLoadCallback callback){
        loadCallbacks.add(callback);
    }

    public void removeCallback(@NotNull ModelLoadCallback callback){
        loadCallbacks.remove(callback);
    }

    public void removeCallback(@NotNull ModelUnloadCallback callback){
        unloadCallbacks.remove(callback);
    }

    @ApiStatus.Internal
    public void triggerLoadListeners(Database.ModelData modelData){
        Iterator<ModelLoadCallback> snapshot = loadCallbacks.iterator();

        snapshot.forEachRemaining(callback -> {
            callback.event(modelData);
        });
    }

    @ApiStatus.Internal
    public void triggerUnloadListeners(){
        Iterator<ModelUnloadCallback> snapshot = unloadCallbacks.iterator();

        snapshot.forEachRemaining(callback -> {
            callback.event(null);
        });
    }
}
