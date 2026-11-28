package com.shadows.fallen;

/**
 * Frame-timed animation state independent of Android Canvas.
 * Call update(deltaSeconds) once per game tick, then read frameIndex.
 */
public final class AnimationClip {
    private final int frameCount;
    private final float secondsPerFrame;
    private final boolean looping;
    private final int activeFirstFrame;
    private final int activeLastFrame;
    private float elapsed;
    private boolean finished;

    public AnimationClip(int frameCount, float secondsPerFrame, boolean looping,
                         int activeFirstFrame, int activeLastFrame) {
        if (frameCount < 1) throw new IllegalArgumentException("frameCount must be positive");
        if (secondsPerFrame <= 0f) throw new IllegalArgumentException("frame duration must be positive");
        if (activeFirstFrame < -1 || activeLastFrame < -1
                || activeFirstFrame >= frameCount || activeLastFrame >= frameCount
                || (activeFirstFrame >= 0 && activeLastFrame < activeFirstFrame)) {
            throw new IllegalArgumentException("invalid active frame range");
        }
        this.frameCount = frameCount;
        this.secondsPerFrame = secondsPerFrame;
        this.looping = looping;
        this.activeFirstFrame = activeFirstFrame;
        this.activeLastFrame = activeLastFrame;
    }

    public void restart() {
        elapsed = 0f;
        finished = false;
    }

    public void update(float deltaSeconds) {
        if (finished || deltaSeconds <= 0f) return;
        elapsed += Math.min(deltaSeconds, 0.1f);
        if (!looping && elapsed >= duration()) {
            elapsed = duration();
            finished = true;
        }
    }

    public int frameIndex() {
        int index = (int) (elapsed / secondsPerFrame);
        if (index >= frameCount) return frameCount - 1;
        return looping ? index % frameCount : index;
    }

    public boolean isFinished() { return finished; }

    /** True only on the authored active frames; -1/-1 means no damage frames. */
    public boolean isAttackActive() {
        if (activeFirstFrame < 0 || activeLastFrame < 0) return false;
        int frame = frameIndex();
        return frame >= activeFirstFrame && frame <= activeLastFrame;
    }

    private float duration() { return frameCount * secondsPerFrame; }
}
