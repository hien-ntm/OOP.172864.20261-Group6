package playback;

import operation.ExecutionStep;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ExecutionPlayerTest {

    private ExecutionStep step(int line, String message) {
        return new ExecutionStep(line, message, Set.of(line), List.of(line), new TestTree(line));
    }

    @Test
    void emptyPlayerStateAndBoundaries() {
        ExecutionPlayer player = new ExecutionPlayer();

        assertEquals(-1, player.getCurrentIndex());
        assertEquals(0, player.getTotalSteps());
        assertNull(player.getCurrentStep());
        assertEquals(0.0, player.getProgress());
        assertEquals(PlaybackState.IDLE, player.getState());
        assertFalse(player.canStepForward());
        assertFalse(player.canStepBackward());
        assertFalse(player.stepForward());
        assertFalse(player.stepBackward());

        player.play();
        assertEquals(PlaybackState.IDLE, player.getState());
    }

    @Test
    void singleStepSequenceCompletesImmediatelyOnPlay() {
        ExecutionPlayer player = new ExecutionPlayer();
        player.loadSteps(List.of(step(1, "Only step")));

        assertEquals(0, player.getCurrentIndex());
        assertEquals(1, player.getTotalSteps());
        assertEquals(1.0, player.getProgress());
        assertFalse(player.canStepForward());
        assertFalse(player.canStepBackward());

        player.play();
        assertEquals(PlaybackState.COMPLETED, player.getState());
    }

    @Test
    void stepNavigationBoundariesAndProgress() {
        ExecutionPlayer player = new ExecutionPlayer();
        AtomicInteger callbackCount = new AtomicInteger();
        player.setOnStepChanged(callbackCount::incrementAndGet);

        player.loadSteps(List.of(
                step(1, "Step 0"),
                step(2, "Step 1"),
                step(3, "Step 2")
        ));

        assertEquals(0, player.getCurrentIndex());
        assertEquals(0.0, player.getProgress(), 1e-6);
        assertFalse(player.canStepBackward());
        assertTrue(player.canStepForward());
        assertFalse(player.stepBackward());

        assertTrue(player.stepForward());
        assertEquals(1, player.getCurrentIndex());
        assertEquals(0.5, player.getProgress(), 1e-6);
        assertEquals(PlaybackState.PAUSED, player.getState());

        assertTrue(player.stepForward());
        assertEquals(2, player.getCurrentIndex());
        assertEquals(1.0, player.getProgress(), 1e-6);
        assertEquals(PlaybackState.COMPLETED, player.getState());
        assertFalse(player.canStepForward());
        assertFalse(player.stepForward());

        assertTrue(player.stepBackward());
        assertEquals(1, player.getCurrentIndex());
        assertEquals(PlaybackState.PAUSED, player.getState());

        player.goToStep(0);
        assertEquals(0, player.getCurrentIndex());
        assertEquals("Step 0", player.getCurrentStep().getMessage());

        assertThrows(IndexOutOfBoundsException.class, () -> player.goToStep(-1));
        assertThrows(IndexOutOfBoundsException.class, () -> player.goToStep(3));
        assertEquals(5, callbackCount.get());
    }

    @Test
    void playPauseContinueStopResetAndAutoAdvance() {
        ExecutionPlayer player = new ExecutionPlayer(200, false);
        player.loadSteps(List.of(
                step(1, "S0"),
                step(2, "S1"),
                step(3, "S2")
        ));

        player.play();
        assertEquals(PlaybackState.PLAYING, player.getState());

        player.advanceAutoPlayback();
        assertEquals(1, player.getCurrentIndex());
        assertEquals(PlaybackState.PLAYING, player.getState());

        player.pause();
        assertEquals(PlaybackState.PAUSED, player.getState());

        player.continuePlayback();
        assertEquals(PlaybackState.PLAYING, player.getState());

        player.advanceAutoPlayback();
        assertEquals(2, player.getCurrentIndex());
        assertEquals(PlaybackState.COMPLETED, player.getState());

        // Playing again from COMPLETED restarts from index 0
        player.play();
        assertEquals(0, player.getCurrentIndex());
        assertEquals(PlaybackState.PLAYING, player.getState());

        player.reset();
        assertEquals(0, player.getCurrentIndex());
        assertEquals(PlaybackState.IDLE, player.getState());
    }

    @Test
    void validatesStepDelay() {
        assertThrows(IllegalArgumentException.class, () -> new ExecutionPlayer(0));
        ExecutionPlayer player = new ExecutionPlayer();
        assertThrows(IllegalArgumentException.class, () -> player.setStepDelayMs(-10));
        player.setStepDelayMs(250);
        assertEquals(250, player.getStepDelayMs());
    }
}
