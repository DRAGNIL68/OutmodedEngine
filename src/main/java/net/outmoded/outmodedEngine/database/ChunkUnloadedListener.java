package net.outmoded.outmodedEngine.database;

import net.outmoded.fastListenerRegistration.EventListener;
import net.outmoded.outmodedEngine.OutmodedEngine;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.world.ChunkLoadEvent;
import org.bukkit.event.world.ChunkUnloadEvent;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.List;

@EventListener
public class ChunkUnloadedListener implements Listener {

    @EventHandler
    public void onChunkUnload(ChunkUnloadEvent event){
        final long chunkId = event.getChunk().getChunkKey();
        String id = event.getChunk().getWorld().getUID()+":"+chunkId;

        new BukkitRunnable() {
            @Override
            public void run() {
                final List<Database.ModelData> modelDataList = DatabaseManager.getInstance().getModelDataInChunk(id);

                new BukkitRunnable() { // this calls it on the main thread
                    @Override
                    public void run() {
                        modelDataList.forEach(modelData -> {
                            DatabaseManager.getInstance().triggerUnloadListeners();
                        });
                    }
                }.runTask(OutmodedEngine.getInstance());


            }
        }.runTaskAsynchronously(OutmodedEngine.getInstance());


    }
}
