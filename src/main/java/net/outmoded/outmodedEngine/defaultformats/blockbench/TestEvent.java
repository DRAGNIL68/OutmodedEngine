package net.outmoded.outmodedEngine.defaultformats.blockbench;

import net.outmoded.fastListenerRegistration.EventListener;
import net.outmoded.outmodedEngine.defaultformats.blockbench.live.BBModel;
import net.outmoded.outmodedEngine.live.ModelManager;
import org.bukkit.NamespacedKey;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

import java.util.UUID;
@EventListener
public class TestEvent implements Listener {

    @EventHandler
    public void onJoin(PlayerJoinEvent event){

        NamespacedKey templateKey = new NamespacedKey("outmoded_engine", "test");
        BBModel bbModel = new BBModel(UUID.randomUUID(), templateKey, event.getPlayer().getLocation());
        bbModel.register();
        bbModel.spawn(event.getPlayer().getLocation());
    }

}
