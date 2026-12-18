package su.nightexpress.excellentcrates.animation.session;

import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiConsumer;

import org.bukkit.Location;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import su.nightexpress.excellentcrates.api.animation.AnimationInstance;

@NullMarked
public class AnimationSessionManager {

    private final Map<UUID, AnimationInstance> sessions;

    private final Map<AnimationInstance, Location> ticking;

    public AnimationSessionManager() {
        this.sessions = new ConcurrentHashMap<>();
        this.ticking = new ConcurrentHashMap<>();
    }

    public void purgeStoppedSessions() {
        this.sessions.values().removeIf(instance -> !instance.isRunning());
        this.ticking.keySet().removeIf(instance -> !instance.isRunning());
    }

    public void forEachTicking(BiConsumer<AnimationInstance, Location> consumer) {
        Map.copyOf(this.ticking).forEach(consumer);
    }

    public void stopSession(UUID playerId) {
        AnimationInstance instance = this.sessions.remove(playerId);
        if (instance != null) {
            instance.stop();
        }
    }

    public void registerSession(UUID playerId, AnimationInstance instance, Location location) {
        this.sessions.put(playerId, instance);
        this.ticking.put(instance, location);
    }

    public void unregisterSession(UUID playerId) {
        this.sessions.remove(playerId);
    }

    public @Nullable AnimationInstance getSession(UUID playerId) {
        return this.sessions.get(playerId);
    }

    public boolean hasSession(UUID playerId) {
        AnimationInstance instance = this.sessions.get(playerId);
        return instance != null && instance.isRunning();
    }

    public Set<AnimationInstance> getSessions() {
        return Set.copyOf(this.ticking.keySet());
    }
}
