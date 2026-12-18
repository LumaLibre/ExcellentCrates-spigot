package su.nightexpress.excellentcrates.core.animation;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.jspecify.annotations.NullMarked;

import su.nightexpress.excellentcrates.api.animation.AnimationContext;
import su.nightexpress.excellentcrates.api.animation.AnimationInstance;
import su.nightexpress.excellentcrates.api.crate.Crate;
import su.nightexpress.excellentcrates.api.crate.pipeline.reward.PipelineReward;
import su.nightexpress.excellentcrates.api.reward.Reward;
import su.nightexpress.excellentcrates.api.reward.preview.RewardPreviewAPI;
import su.nightexpress.excellentcrates.core.util.RegionTasks;

@NullMarked
public abstract class BaseAnimationInstance implements AnimationInstance {

    protected final Player           player;
    protected final Location         location;
    protected final Crate            crate;
    protected final PipelineReward   reward;
    protected final List<Reward>     availableRewards;
    protected final RewardPreviewAPI rewardPreview;

    protected final Runnable onComplete;

    private final AtomicBoolean running = new AtomicBoolean();

    public BaseAnimationInstance(AnimationContext context, Runnable onComplete) {
        this.player = context.player();
        this.location = context.location();
        this.crate = context.crate();
        this.reward = context.reward();
        this.availableRewards = context.availableRewards();
        this.rewardPreview = context.rewardPreview();

        this.onComplete = onComplete;
    }

    public void complete() {
        this.onComplete.run();
    }


    @Override
    public boolean isRunning() {
        return this.running.get();
    }

    @Override
    public void start() {
        this.running.set(true);
        this.onStart();
    }

    @Override
    public void stop() {
        if (!this.running.compareAndSet(true, false)) return;

        RegionTasks.run(this.location, this::onStop);
        this.complete();
    }

    @Override
    public boolean tick() {
        return this.running.get() && this.onTick();
    }

    protected abstract void onStart();

    protected abstract void onStop();

    protected abstract boolean onTick();
}
