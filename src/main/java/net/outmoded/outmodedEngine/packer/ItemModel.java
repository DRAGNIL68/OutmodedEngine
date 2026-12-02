package net.outmoded.outmodedEngine.packer;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;

public class ItemModel implements JsonTemplate {
    @JsonProperty("model")
    private final Map<String, Object> model = new HashMap<>();

    private String writePath;
    public ItemModel(String fullPath, String writePath){
        this.writePath = writePath;

        model.put("type", "minecraft:model");
        model.put("model", fullPath);
//        ArrayList<Tint> tints = new ArrayList<>();
//        tints.add(new Tint());
//        model.put("tints", tints);

    }

    @Override
    public @NotNull String getFilePath() {
        return writePath;
    }
}