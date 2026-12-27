package net.outmoded.outmodedEngine.database;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;

import java.io.Serializable;

public class ImmutableLocation implements Serializable {
    public final String worldName;
    public final double x;
    public final double y;
    public final double z;
    public final float pitch;
    public final float yaw;

    @JsonCreator
    public ImmutableLocation(
        @JsonProperty("worldName") String worldName,
        @JsonProperty("x") double x,
        @JsonProperty("y") double y,
        @JsonProperty("z") double z,
        @JsonProperty("pitch") float pitch,
        @JsonProperty("yaw") float yaw) {

        this.worldName = worldName;
        this.x = x;
        this.y = y;
        this.z = z;
        this.pitch = pitch;
        this.yaw = yaw;
    }

    public ImmutableLocation(Location location) {
        this.worldName = location.getWorld().getName();
        this.x = location.getX();
        this.y = location.getY();
        this.z = location.getZ();
        this.pitch = location.getPitch();
        this.yaw = location.getYaw();
    }

    /**
     * returns a Bukkit location
     * if the world does not exist it will return <code>null
     * @return ImmutableLocation
     */
    public Location getLocation(){
        World world = Bukkit.getWorld(worldName);

        if (world == null)
            return null;

        return new Location(world, x, y, z, pitch, yaw);
    }
}
