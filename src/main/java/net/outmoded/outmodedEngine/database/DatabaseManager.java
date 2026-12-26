package net.outmoded.outmodedEngine.database;

import org.jetbrains.annotations.NotNull;

import java.util.Iterator;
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


    public void addModelData(Database.ModelData modelData){}
    public void addModelData(Database.ModelData[] modelData){}

    public void removeModelData(Database.ModelData modelData){}
    public void removeModelData(Database.ModelData[] modelData){}

    public void getModelDataInChunk(Long chunkId){}

    public void getModelData(UUID uuid){}

    /**
     * used to register callbacks for model loading
     * @param callback
     */
    public void registerCallback(@NotNull ModelUnloadCallback callback){
        unloadCallbacks.add(callback);
    }

    public void registerCallback(@NotNull ModelLoadCallback callback){
        loadCallbacks.add(callback);
    }

    public void removeCallback(@NotNull ModelLoadCallback callback){
        loadCallbacks.remove(callback);
    }

    public void removeCallback(@NotNull ModelUnloadCallback callback){
        unloadCallbacks.remove(callback);
    }

    private void triggerLoadListeners(){
        Iterator<ModelLoadCallback> snapshot = loadCallbacks.iterator();

        snapshot.forEachRemaining(callback -> {
            callback.event(null);
        });
    }



    private void triggerUnloadListeners(){
        Iterator<ModelUnloadCallback> snapshot = unloadCallbacks.iterator();

        snapshot.forEachRemaining(callback -> {
            callback.event(null);
        });
    }
}
