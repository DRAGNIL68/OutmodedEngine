package net.outmoded.outmodedEngine.defaultformats.blockbench;

import net.kyori.adventure.text.Component;
import net.outmoded.fastListenerRegistration.EventListener;
import net.outmoded.outmodedEngine.OutmodedEngine;
import net.outmoded.outmodedEngine.database.ImmutableLocation;
import net.outmoded.outmodedEngine.defaultformats.blockbench.live.BBModel;
import net.outmoded.outmodedEngine.live.ModelManager;
import net.outmoded.outmodedEngine.resourcepack.ResourcePackManager;
import org.bukkit.NamespacedKey;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

import java.util.UUID;
@EventListener
public class TestEvent implements Listener {

    @EventHandler
    public void onJoin(PlayerJoinEvent event){

        NamespacedKey templateKey = new NamespacedKey("outmoded_engine", "model");
        BBModel bbModel = new BBModel(UUID.randomUUID(), templateKey, ImmutableLocation.of(event.getPlayer().getLocation()));
        bbModel.register();
        ImmutableLocation location = ImmutableLocation.of(event.getPlayer().getLocation());
        bbModel.spawn();
        OutmodedEngine.getPackServer().applyAllResourcePacksToPlayer(event.getPlayer(), Component.text("accept resource packs"));
    }
}
