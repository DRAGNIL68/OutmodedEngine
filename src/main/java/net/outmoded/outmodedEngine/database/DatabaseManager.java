package net.outmoded.outmodedEngine.database;

import net.outmoded.outmodedEngine.live.Model;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

import java.lang.ref.WeakReference;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public class DatabaseManager {
    CopyOnWriteArrayList<ModelLoadCallback> loadCallbacks = new CopyOnWriteArrayList<>();
    ConcurrentHashMap<String, List<WeakReference<Model>>> chunkRef = new ConcurrentHashMap<>();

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
    public void registerCallback(@NotNull ModelLoadCallback callback){
        loadCallbacks.add(callback);
    }

    public void removeCallback(@NotNull ModelLoadCallback callback){
        loadCallbacks.remove(callback);
    }


    @ApiStatus.Internal
    public void triggerLoadListeners(Database.ModelData modelData){
        Iterator<ModelLoadCallback> snapshot = loadCallbacks.iterator();

        snapshot.forEachRemaining(callback -> {
            callback.event(modelData);
        });
    }
}
