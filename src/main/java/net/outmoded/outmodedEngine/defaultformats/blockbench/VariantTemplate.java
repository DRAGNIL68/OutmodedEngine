package net.outmoded.outmodedEngine.defaultformats.blockbench;

import com.github.retrooper.packetevents.protocol.item.ItemStack;

import java.util.Collection;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class VariantTemplate {
    private final ConcurrentHashMap<UUID, ItemStack> variantMap; // node uuid:packet itemstack
    private final ConcurrentHashMap<UUID, String> nodeDataMap;

    private VariantTemplate(Builder builder){
        this.variantMap = new ConcurrentHashMap<>(builder.variantMap);
        this.nodeDataMap = new ConcurrentHashMap<>(builder.nodeDataMap);
    }

    public ConcurrentHashMap<UUID, ItemStack> getNodeVariants(){
        return new ConcurrentHashMap<>(variantMap);
    }

    public ConcurrentHashMap<UUID, String> getNodeModels(){
        return new ConcurrentHashMap<>(nodeDataMap);
    }

    public ItemStack getNodeVariant(UUID nodeUuid){
        return variantMap.get(nodeUuid).copy();
    }

    public String getNodeModel(UUID nodeUuid){
        return nodeDataMap.get(nodeUuid);
    }

    public static class Builder{
        private final ConcurrentHashMap<UUID, ItemStack> variantMap = new ConcurrentHashMap<>(); // node uuid:packet itemstack
        private final ConcurrentHashMap<UUID, String> nodeDataMap = new ConcurrentHashMap<>();

        public Builder(){}

        public Builder addNodeVariant(UUID nodeUuid, ItemStack itemStack, String groupData){
            ItemStack stack = itemStack.copy();
            variantMap.put(nodeUuid, stack);
            nodeDataMap.put(nodeUuid, groupData);
            return this;
        }

        public VariantTemplate build(){
            return new VariantTemplate(this);
        }

    }

}
