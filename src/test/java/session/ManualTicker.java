package session;

/** Test double for {@link Ticker} that provides manual control
 * over time progression.
 *
 * <p>Time advances only when the test explicitly invokes
 * {@link #tick()} or {@link #tick(int)}. This allows deterministic
 * testing of timer-dependent session behavior without real delays.
 */
final class ManualTicker implements Ticker {

    private Runnable onTick;
    private boolean running;

    @Override
    public void start(Runnable onTick) {
        this.onTick = onTick;
        this.running = true;
    }

    @Override
    public void pause() {
        running = false;
    }

    @Override
    public void resume() {
        running = onTick != null;
    }

    @Override
    public void stop() {
        running = false;
    }

    /** Returns whether the ticker is currently running.
     *
     * @return true if the ticker is running, false otherwise
     */
    boolean isRunning() {
        return running;
    }

    /** Simulates one second of elapsed time.
     *
     * <p>Executes the registered callback only when the ticker
     * is running.
     */
    void tick() {

        if (running) {
            onTick.run();
        }
    }

    /** Simulates the specified number of seconds.
     *
     * <p>Each simulated second invokes {@link #tick()}.
     *
     * @param seconds number of seconds to simulate
     */
    void tick(int seconds) {

        for (int i = 0; i < seconds; i++) {
            tick();
        }
    }
}

