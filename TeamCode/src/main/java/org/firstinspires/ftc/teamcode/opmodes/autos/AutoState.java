package org.firstinspires.ftc.teamcode.opmodes.autos;

/**
 * Represents a state in an autonomous routine.
 *
 * @param <D> The type of data owned by the autonomous routine.
 *            Use Void if the state does not require any additional data.
 */
public interface AutoState<D> {
	/**
	 * Returns the human-readable name of this state.
	 * Used for telemetry and debugging to identify the robot's current autonomous phase.
	 */
	String getName();

	/**
	 * Called once when this state becomes active.
	 * Use this to initialise timers, start mechanisms, or begin paths.
	 *
	 * @param ctx  Shared autonomous context containing robot infrastructure.
	 * @param data Data specific to this autonomous routine.
	 */
	default void enter(AutoContext ctx, D data) {}

	/**
	 * Called repeatedly while this state is active.
	 *
	 * @param ctx  Shared autonomous context.
	 * @param data Data specific to this autonomous routine.
	 * @return The next state to transition to, or this to remain in the
	 * current state.
	 */
	AutoState<D> update(AutoContext ctx, D data);

	/**
	 * Called once when this state is exited.
	 * Use this to clean up mechanisms or reset state-specific behaviour.
	 *
	 * @param ctx  Shared autonomous context.
	 * @param data Data specific to this autonomous routine.
	 */
	default void leave(AutoContext ctx, D data) {}

	/**
	 * @return Whether this state represents the end of the autonomous.
	 */
	default boolean isFinished(){
		return false;
	}
}