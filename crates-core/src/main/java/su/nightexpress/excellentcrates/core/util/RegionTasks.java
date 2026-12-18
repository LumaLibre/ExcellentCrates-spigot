package su.nightexpress.excellentcrates.core.util;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.plugin.IllegalPluginAccessException;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@NullMarked
public final class RegionTasks {

    private static final Logger LOGGER = LoggerFactory.getLogger(RegionTasks.class);

    private RegionTasks() {
    }

    private static volatile @Nullable Plugin plugin;

    private static Plugin plugin() {
        Plugin current = plugin;
        if (current == null) {
            current = JavaPlugin.getProvidingPlugin(RegionTasks.class);
            plugin = current;
        }
        return current;
    }

    /** @return false while the plugin is being disabled. */
    public static boolean canSchedule() {
        return plugin().isEnabled();
    }

    public static boolean isOwned(Entity entity) {
        return Bukkit.isOwnedByCurrentRegion(entity);
    }

    public static boolean isOwned(Location location) {
        return Bukkit.isOwnedByCurrentRegion(location);
    }

    /** Runs the task on the entity's thread; dropped if the entity is gone. */
    public static void run(Entity entity, Runnable task) {
        run(entity, task, () -> {
        });
    }

    /** Runs the task on the entity's thread, or {@code retired} if the entity is gone. */
    public static void run(Entity entity, Runnable task, Runnable retired) {
        if (isOwned(entity)) {
            task.run();
            return;
        }

        Plugin plugin = plugin();
        if (plugin.isEnabled()) {
            try {
                if (!entity.getScheduler().execute(plugin, task, retired, 1L)) {
                    retired.run();
                }
                return;
            }
            catch (IllegalPluginAccessException ignored) {
            }
        }

        runUnscheduled(task);
    }

    /** Runs the task on the thread that owns the location. */
    public static void run(Location location, Runnable task) {
        if (!location.isWorldLoaded() || isOwned(location)) {
            task.run();
            return;
        }

        Plugin plugin = plugin();
        if (plugin.isEnabled()) {
            try {
                Bukkit.getRegionScheduler().execute(plugin, location, task);
                return;
            }
            catch (IllegalPluginAccessException ignored) {
            }
        }

        runUnscheduled(task);
    }

    /** Runs the task on the global thread. */
    public static void runGlobal(Runnable task) {
        if (Bukkit.isGlobalTickThread()) {
            task.run();
            return;
        }

        Plugin plugin = plugin();
        if (plugin.isEnabled()) {
            try {
                Bukkit.getGlobalRegionScheduler().execute(plugin, task);
                return;
            }
            catch (IllegalPluginAccessException ignored) {
            }
        }

        runUnscheduled(task);
    }

    private static void runUnscheduled(Runnable task) {
        try {
            task.run();
        }
        catch (RuntimeException exception) {
            LOGGER.warn("Could not finish a task while the plugin is disabled: {}", exception.toString());
        }
    }
}
