package org.firstinspires.ftc.teamcode.opmodes.autos;

import com.pedropathing.api.PoseFactory;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import static org.firstinspires.ftc.teamcode.RobotConfig.Autonomous.*;

import org.firstinspires.ftc.teamcode.subsystems.Robot;
import org.firstinspires.ftc.teamcode.utils.PoseStorage;

public abstract class AutoBase<D> extends LinearOpMode {
	protected AutoContext ctx;
	protected D data;

	protected abstract D createData();

	protected abstract AutoState<D> initialState();

	/**
	 * The state to transition to when the autonomous reaches
	 * its configured parking threshold.
	 */
	protected AutoState<D> parkState(){
		return null;
	}

	@Override
	public final void runOpMode() throws InterruptedException{
		Robot robot = new Robot(hardwareMap, telemetry);
		PoseFactory poseFactory = PoseFactory.degrees();

		ctx = new AutoContext(
				robot,
				poseFactory
		);

		data = createData();
		initialise();
		waitForStart();

		if(isStopRequested()) return;
		ctx.autoTimer.reset();

		AutoState<D> state = initialState();
		state.enter(ctx, data);

		while(opModeIsActive() && !isFinished(state)){
			telemetry.addData("State", state);
			telemetry.addData(
					"Time Remaining",
					AUTO_DURATION - ctx.autoTimer.seconds()
			);

			// Parking override
			AutoState<D> forcedPark = parkState();
			if(forcedPark != null
					&& state != forcedPark
					&& AUTO_DURATION - ctx.autoTimer.seconds()
					<= PARK_THRESHOLD){

				transition(state, forcedPark);
				state = forcedPark;
			}

			if(isFinished(state)) break;

			AutoState<D> next = state.update(ctx, data);

			if(next != state){
				transition(state, next);
				state = next;
			}

			robot.pedro.addTelemetry(telemetry);
			telemetry.update();
		}

		PoseStorage.setPose(ctx.follower.pose());
	}

	protected void initialise(){
	}

	protected boolean isFinished(AutoState<D> state) {
		return state.isFinished();
	}

	private void transition(
			AutoState<D> current,
			AutoState<D> next
	){
		current.leave(ctx, data);

		if(next != null){
			next.enter(ctx, data);
		}
	}
}