package net.outmoded.outmodedEngine;

import com.github.retrooper.packetevents.PacketEvents;
import io.github.retrooper.packetevents.factory.spigot.SpigotPacketEventsBuilder;
import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import net.kyori.adventure.key.Key;
import net.outmoded.fastListenerRegistration.ListenerRegister;
import net.outmoded.outmodedEngine.config.Config;
import net.outmoded.outmodedEngine.config.ModelLoaderUtil;
import net.outmoded.outmodedEngine.defaultformats.blockbench.BBModelTemplate;
import net.outmoded.outmodedEngine.defaultformats.blockbench.RPCallback;
import net.outmoded.outmodedEngine.live.ModelManager;
import net.outmoded.outmodedEngine.resourcepack.ResourcePackManager;
import net.outmoded.outmodedEngine.resourcepack.ResourcePackServer;
import net.outmoded.outmodedEngine.template.ModelTemplateManager;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ItemType;
import org.bukkit.plugin.java.JavaPlugin;

import java.nio.file.Files;
import java.nio.file.Path;

public final class OutmodedEngine extends JavaPlugin {

    private static ResourcePackServer resourcePackServer;

    @Override
    public void onLoad() {

        PacketEvents.setAPI(SpigotPacketEventsBuilder.build(this));
        PacketEvents.getAPI().load();
    }

    @Override
    public void onEnable() {
        ListenerRegister.register(this);
        PacketEvents.getAPI().init();
        // config loading
        Config.load();
        Config.loadLang();

        resourcePackServer = new ResourcePackServer("http://127.0.0.1", 49155);
        resourcePackServer.startResourcePackServer();

        ModelManager.getInstance().init();
        RPCallback.register();
        // ####################################
        Path path = getDataPath().resolve("content");
        ModelLoaderUtil.loadModelRecursive(path, 0);

        ResourcePackManager.getInstance().generate();
//        Registry<ItemType> itemRegistry = RegistryAccess.registryAccess().getRegistry(RegistryKey.ITEM);
//        ItemType itemType = itemRegistry.get(key);
//        itemType.

    }

    @Override
    public void onDisable() { PacketEvents.getAPI().terminate(); }

    public static OutmodedEngine getInstance() {
        return getPlugin(OutmodedEngine.class);
    }

    public static ResourcePackServer getPackServer(){
        return resourcePackServer;
    }
}
