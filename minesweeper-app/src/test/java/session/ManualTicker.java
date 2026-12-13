package session;

/** Test double for {@link Ticker} that provides manual control
 * over time progression.
 *
 * <p>Time advances only when the test explicitly invokes
 * {@link #tick()} or {@link #tick(int)}. This allows deterministic
 * testing of timer-dependent session behavior without real delays.
 */
final class ManualTicker implements Ticker {

    /** Callback invoked whenever the ticker advances by a tick. */
    private Runnable onTick;

    /** Indicates whether the ticker is currently active. */
    private boolean running;

    /** Starts the ticker and registers the callback invoked on each tick.
     *
     * @param onTick callback executed whenever the ticker advances
     */
    @Override
    public void start(Runnable onTick) {
        this.onTick = onTick;
        this.running = true;
    }

    /** Pauses the ticker without removing the registered callback. */
    @Override
    public void pause() {
        running = false;
    }

    /** Resumes the ticker if a callback has been registered. */
    @Override
    public void resume() {
        running = onTick != null;
    }

    /** Stops the ticker and prevents further tick notifications. */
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

