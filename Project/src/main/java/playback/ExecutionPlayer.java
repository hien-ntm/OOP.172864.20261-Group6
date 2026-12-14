package playback;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;
import operation.ExecutionStep;

import java.util.Collections;
import java.util.List;

/**
 * Controls step-by-step and timed playback over a sequence of {@link ExecutionStep}s.
 */
public class ExecutionPlayer {
    private static final int DEFAULT_STEP_DELAY_MS = 600;

    private final boolean useFxTimer;
    private List<ExecutionStep> steps = Collections.emptyList();
    private int currentIndex = -1;
    private PlaybackState state = PlaybackState.IDLE;
    private int stepDelayMs;
    private Timeline timer;
    private Runnable onStepChanged;

    /**
     * Creates an {@code ExecutionPlayer} with the default step delay.
     */
    public ExecutionPlayer() {
        this(DEFAULT_STEP_DELAY_MS);
    }

    /**
     * Creates an {@code ExecutionPlayer} with a custom step delay in milliseconds.
     *
     * @param stepDelayMs delay between automatic playback steps (must be positive)
     */
    public ExecutionPlayer(int stepDelayMs) {
        this(stepDelayMs, true);
    }

    ExecutionPlayer(int stepDelayMs, boolean useFxTimer) {
        if (stepDelayMs <= 0) {
            throw new IllegalArgumentException("stepDelayMs must be positive");
        }
        this.stepDelayMs = stepDelayMs;
        this.useFxTimer = useFxTimer;
    }

    /**
     * Loads a new step sequence and resets playback to the initial step.
     *
     * @param steps ordered list of execution steps
     */
    public void loadSteps(List<ExecutionStep> steps) {
        stopTimer();
        if (steps == null || steps.isEmpty()) {
            this.steps = Collections.emptyList();
            this.currentIndex = -1;
        } else {
            this.steps = List.copyOf(steps);
            this.currentIndex = 0;
        }
        this.state = PlaybackState.IDLE;
        notifyStepChanged();
    }

    /**
     * Starts automatic playback from the current step, or restarts from step 0 if completed.
     */
    public void play() {
        if (steps.isEmpty()) {
            return;
        }
        if (state == PlaybackState.COMPLETED || currentIndex >= steps.size() - 1) {
            currentIndex = 0;
            notifyStepChanged();
        }
        if (steps.size() == 1) {
            state = PlaybackState.COMPLETED;
            notifyStepChanged();
            return;
        }
        state = PlaybackState.PLAYING;
        startTimer();
    }

    /**
     * Pauses automatic playback while preserving the current step index.
     */
    public void pause() {
        if (state != PlaybackState.PLAYING) {
            return;
        }
        stopTimer();
        state = PlaybackState.PAUSED;
    }

    /**
     * Resumes automatic playback from a paused state.
     */
    public void continuePlayback() {
        if (state != PlaybackState.PAUSED) {
            return;
        }
        if (!canStepForward()) {
            state = PlaybackState.COMPLETED;
            return;
        }
        state = PlaybackState.PLAYING;
        startTimer();
    }

    /**
     * Stops playback and returns to the first step (or -1 if no steps are loaded).
     */
    public void stop() {
        stopTimer();
        currentIndex = steps.isEmpty() ? -1 : 0;
        state = PlaybackState.IDLE;
        notifyStepChanged();
    }

    /**
     * Resets playback to the initial state for the loaded steps.
     */
    public void reset() {
        stop();
    }

    /**
     * Advances one step forward if possible.
     *
     * @return {@code true} if the index moved forward, {@code false} at the end or when empty
     */
    public boolean stepForward() {
        stopTimer();
        if (!canStepForward()) {
            if (state == PlaybackState.PLAYING) {
                state = PlaybackState.COMPLETED;
            }
            return false;
        }
        currentIndex++;
        state = (currentIndex == steps.size() - 1) ? PlaybackState.COMPLETED : PlaybackState.PAUSED;
        notifyStepChanged();
        return true;
    }

    /**
     * Moves one step backward if possible.
     *
     * @return {@code true} if the index moved backward, {@code false} at step 0 or when empty
     */
    public boolean stepBackward() {
        stopTimer();
        if (!canStepBackward()) {
            return false;
        }
        currentIndex--;
        if (state == PlaybackState.COMPLETED || state == PlaybackState.PLAYING) {
            state = PlaybackState.PAUSED;
        }
        notifyStepChanged();
        return true;
    }

    /**
     * Jumps directly to the specified step index.
     *
     * @param index target step index in {@code [0, totalSteps - 1]}
     */
    public void goToStep(int index) {
        if (index < 0 || index >= steps.size()) {
            throw new IndexOutOfBoundsException("Step index out of bounds: " + index);
        }
        stopTimer();
        currentIndex = index;
        if (currentIndex == steps.size() - 1) {
            state = PlaybackState.COMPLETED;
        } else if (state == PlaybackState.COMPLETED || state == PlaybackState.PLAYING) {
            state = PlaybackState.PAUSED;
        }
        notifyStepChanged();
    }

    public boolean canStepForward() {
        return !steps.isEmpty() && currentIndex < steps.size() - 1;
    }

    public boolean canStepBackward() {
        return !steps.isEmpty() && currentIndex > 0;
    }

    public ExecutionStep getCurrentStep() {
        if (currentIndex < 0 || currentIndex >= steps.size()) {
            return null;
        }
        return steps.get(currentIndex);
    }

    public int getCurrentIndex() {
        return currentIndex;
    }

    public int getTotalSteps() {
        return steps.size();
    }

    /**
     * Calculates normalized playback progress in {@code [0.0, 1.0]}.
     *
     * @return {@code currentIndex / (totalSteps - 1)}, or {@code 1.0} for a single-step sequence
     */
    public double getProgress() {
        if (steps.isEmpty() || currentIndex < 0) {
            return 0.0;
        }
        if (steps.size() == 1) {
            return 1.0;
        }
        return (double) currentIndex / (steps.size() - 1);
    }

    public PlaybackState getState() {
        return state;
    }

    public int getStepDelayMs() {
        return stepDelayMs;
    }

    public void setStepDelayMs(int delayMs) {
        if (delayMs <= 0) {
            throw new IllegalArgumentException("delayMs must be positive");
        }
        this.stepDelayMs = delayMs;
        if (state == PlaybackState.PLAYING) {
            startTimer();
        }
    }

    public void setOnStepChanged(Runnable callback) {
        this.onStepChanged = callback;
    }

    void advanceAutoPlayback() {
        if (state != PlaybackState.PLAYING) {
            stopTimer();
            return;
        }
        if (!canStepForward()) {
            stopTimer();
            state = PlaybackState.COMPLETED;
            return;
        }
        currentIndex++;
        if (currentIndex == steps.size() - 1) {
            stopTimer();
            state = PlaybackState.COMPLETED;
        }
        notifyStepChanged();
    }

    private void startTimer() {
        stopTimer();
        if (!useFxTimer) {
            return;
        }
        timer = new Timeline(new KeyFrame(Duration.millis(stepDelayMs), event -> advanceAutoPlayback()));
        timer.setCycleCount(Timeline.INDEFINITE);
        timer.play();
    }

    private void stopTimer() {
        if (timer != null) {
            timer.stop();
            timer = null;
        }
    }

    private void notifyStepChanged() {
        if (onStepChanged != null) {
            onStepChanged.run();
        }
    }
}
