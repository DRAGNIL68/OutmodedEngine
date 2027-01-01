package net.outmoded.outmodedEngine.database;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.World;

import java.io.Serializable;
import java.util.UUID;

public class ImmutableLocation {
    public final UUID worldUuid;
    public final double x;
    public final double y;
    public final double z;
    public final float pitch;
    public final float yaw;

    @JsonCreator
    public ImmutableLocation(
        @JsonProperty("worldName") UUID worldUuid,
        @JsonProperty("x") double x,
        @JsonProperty("y") double y,
        @JsonProperty("z") double z,
        @JsonProperty("pitch") float pitch,
        @JsonProperty("yaw") float yaw) {

        this.worldUuid = worldUuid;
        this.x = x;
        this.y = y;
        this.z = z;
        this.pitch = pitch;
        this.yaw = yaw;
    }

    private ImmutableLocation(Location location) {
        this.worldUuid = location.getWorld().getUID();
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
        World world = Bukkit.getWorld(worldUuid);

        if (world == null)
            return null;

        return new Location(world, x, y, z, pitch, yaw);
    }

    public ImmutableLocation updateWorld(UUID worldUuid){
        return new ImmutableLocation(worldUuid, x, y, z, pitch, yaw);
    }

    public ImmutableLocation updateLocation(int x, int y, int z){
        return new ImmutableLocation(worldUuid, x, y, z, pitch, yaw);
    }

    public ImmutableLocation updateLocation(int x, int y, int z, float pitch, float yaw){
        return new ImmutableLocation(worldUuid, x, y, z, pitch, yaw);
    }

    public static ImmutableLocation of(Location location){
        return new ImmutableLocation(location);
    }

    public long getChunkKey(){
        return chunkKey(this);
    }

    // exactly the same as bukkit but changed to work with ImmutableLocation
    public static long chunkKey(ImmutableLocation location){
        return Chunk.getChunkKey((int) Math.floor(location.x) >> 4, (int) Math.floor(location.z) >> 4);
    }
}
