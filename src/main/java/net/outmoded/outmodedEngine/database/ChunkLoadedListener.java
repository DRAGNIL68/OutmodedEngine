package net.outmoded.outmodedEngine.database;

import net.outmoded.fastListenerRegistration.EventListener;
import net.outmoded.outmodedEngine.OutmodedEngine;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.world.ChunkLoadEvent;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.List;



@EventListener
public class ChunkLoadedListener implements Listener {

    @EventHandler
    public void onChunkLoad(ChunkLoadEvent event){
        final long chunkId = event.getChunk().getChunkKey();
        String id = event.getChunk().getWorld().getUID()+":"+chunkId;

        new BukkitRunnable() { // nest hell
            @Override
            public void run() {
                final List<Database.ModelData> modelDataList = DatabaseManager.getInstance().getModelDataInChunk(id);

                new BukkitRunnable() { // this calls it on the main thread
                    @Override
                    public void run() {
                        if (!event.getChunk().isLoaded()) { // checks if the chunk is still loaded or not :)
                            return;
                        }

                        modelDataList.forEach(modelData -> {
                            DatabaseManager.getInstance().triggerLoadListeners(modelData);
                        });
                    }
                }.runTask(OutmodedEngine.getInstance());

            }
        }.runTaskAsynchronously(OutmodedEngine.getInstance());


    }
}
