package su.nightexpress.excellentcrates.effect.instance;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.bukkit.Bukkit;
import org.bukkit.World;
import org.jspecify.annotations.NullMarked;

import su.nightexpress.engine.bukkit.particle.ParticleSpawner;
import su.nightexpress.excellentcrates.api.crate.block.position.CratePosition;
import su.nightexpress.excellentcrates.api.effect.EffectInstance;
import su.nightexpress.excellentcrates.core.util.RegionTasks;
import su.nightexpress.nightcore.util.Version;
import su.nightexpress.nightcore.util.geodata.pos.ExactPos;

@NullMarked
public class EffectInstanceService {

    private final ParticleSpawner particleSpawner;

    // Using ConcurrentHashMap ensures thread safety if positions are added/removed asymmetrically 
    private final Map<CratePosition, EffectInstance> activeEffects;

    public EffectInstanceService(ParticleSpawner particleSpawner) {
        this.particleSpawner = particleSpawner;
        this.activeEffects = new ConcurrentHashMap<>();
    }

    public void tick() {
        if (!Version.isFolia()) {
            for (EffectInstance instance : this.activeEffects.values()) {
                instance.tick(this.particleSpawner);
            }
            return;
        }

        this.activeEffects.forEach((position, instance) -> {
            World world = Bukkit.getWorld(position.worldKey().bukkit());
            if (world == null) return;

            ExactPos blockPos = position.position();
            if (!blockPos.isChunkLoaded(world)) return;

            RegionTasks.run(blockPos.toLocation(world), () -> instance.tick(this.particleSpawner));
        });
    }

    public void registerInstance(CratePosition position, EffectInstance instance) {
        this.activeEffects.put(position, instance);
    }

    public void unregisterInstance(CratePosition position) {
        this.activeEffects.remove(position);
    }

    public Set<EffectInstance> getActiveInstances() {
        return Set.copyOf(this.activeEffects.values());
    }
}
