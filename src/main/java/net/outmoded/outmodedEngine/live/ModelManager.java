package net.outmoded.outmodedEngine.live;

import net.kyori.adventure.text.minimessage.MiniMessage;
import net.outmoded.outmodedEngine.OutmodedEngine;
import net.outmoded.outmodedEngine.database.Database;
import net.outmoded.outmodedEngine.database.ModelLoadCallback;
import net.outmoded.outmodedEngine.database.ModelUnloadCallback;
import net.outmoded.outmodedEngine.defaultformats.blockbench.live.BBModel;
import org.apache.logging.log4j.util.InternalApi;
import org.bukkit.scheduler.BukkitRunnable;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

import java.util.Iterator;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicBoolean;

public final class ModelManager {
    private final ConcurrentHashMap<UUID, Model> modelHashMap = new ConcurrentHashMap<>();


    private ModelManager() {
    }

    private static class SingletonHelper {
        private static final ModelManager SINGLETON_INSTANCE = new ModelManager();
    }

    public static ModelManager getInstance() {
        return ModelManager.SingletonHelper.SINGLETON_INSTANCE;
    }

    private final AtomicBoolean isRunning = new AtomicBoolean(false);

    public void init(){

        MiniMessage.miniMessage().deserialize("<red>hello");

        new BukkitRunnable() {
            @Override
            public void run() {
                if (!isRunning.get()){
                    new TickRunnable(isRunning).runTaskAsynchronously(OutmodedEngine.getInstance());
                }
            }

        }.runTaskTimer(OutmodedEngine.getInstance(), 0, 1);

        new BukkitRunnable() {
            @Override
            public void run() {

//                for (BBModel model : ModelManager.getInstance().get)

            }

        }.runTaskTimer(OutmodedEngine.getInstance(), 6000, 6000); // 6000 ticks = 5m

    }

    public void registerModel(@NotNull("model cannot be null") Model model){
        modelHashMap.put(model.getUuid(), model);
        triggerRegisteredListeners(model);
    }

    public boolean registerModelIfAbsent(@NotNull("model cannot be null") Model model){
        boolean b = modelHashMap.putIfAbsent(model.getUuid(), model) == null;
        if (b)
            triggerRegisteredListeners(model);
        return b;
    }

    private ConcurrentLinkedQueue<UUID> queue = new ConcurrentLinkedQueue<>();

    /**
     * removes model at the end of animation tick
     */
    public void queueFree(UUID uuid){
        queue.add(uuid);
    }

    /**
     * adds a model to a queue to be removed
     */
    private void queueFreeExecute(){
        while (queue.peek() != null){
            UUID uuid = queue.peek();
            modelHashMap.remove(queue.poll()); // removes uuid from hashmap
            triggerDestroyedListeners(uuid);
        }
    }


    public boolean hasModel(UUID uuid){
        return modelHashMap.containsKey(uuid);
    }

    public Model getModel(UUID uuid){
        return modelHashMap.get(uuid);
    }

    public ConcurrentHashMap<UUID, Model> getModels(){
        return new ConcurrentHashMap<>(modelHashMap);
    }

    /**
     * this should be run async
     */
    @InternalApi
    public void tickAllModels(){
        for (Model model : modelHashMap.values()){
            model.getRenderHandler().render(model);
        }
    }
    // registered callback
    CopyOnWriteArrayList<ModelRegisteredCallback> modelRegisteredCallbacks = new CopyOnWriteArrayList<>();

    public void registerCallback(@NotNull ModelRegisteredCallback callback){
        modelRegisteredCallbacks.add(callback);
    }

    public void removeCallback(@NotNull ModelRegisteredCallback callback){
        modelRegisteredCallbacks.remove(callback);
    }

    @ApiStatus.Internal
    public void triggerRegisteredListeners(Model model){
        Iterator<ModelRegisteredCallback> snapshot = modelRegisteredCallbacks.iterator();

        snapshot.forEachRemaining(callback -> {
            callback.event(model);
        });
    }

    // destroyed callback

    CopyOnWriteArrayList<ModelDestroyedCallback> modelDestroyedCallbacks = new CopyOnWriteArrayList<>();

    public void registerCallback(@NotNull ModelDestroyedCallback callback){
        modelDestroyedCallbacks.add(callback);
    }

    public void removeCallback(@NotNull ModelDestroyedCallback callback){
        modelDestroyedCallbacks.remove(callback);
    }

    @ApiStatus.Internal
    public void triggerDestroyedListeners(UUID modelUuid){
        Iterator<ModelDestroyedCallback> snapshot = modelDestroyedCallbacks.iterator();

        snapshot.forEachRemaining(callback -> {
            callback.event(modelUuid);
        });
    }


}
