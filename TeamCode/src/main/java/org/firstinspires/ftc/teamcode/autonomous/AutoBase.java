package org.firstinspires.ftc.teamcode.autonomous;

import com.pedropathing.api.PoseFactory;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import static org.firstinspires.ftc.teamcode.RobotConfig.Autonomous.*;

import org.firstinspires.ftc.teamcode.subsystems.Robot;
import org.firstinspires.ftc.teamcode.utils.Alliance;
import org.firstinspires.ftc.teamcode.utils.PoseStorage;

public abstract class AutoBase<D> extends LinearOpMode {
	protected AutoContext ctx;
	protected D data;

	protected D createData(){
		return null;
	}

	protected abstract AutoState<D> initialState();

	protected AutoState<D> parkState(){
		return null;
	}

	@Override
	public final void runOpMode() throws InterruptedException{
		Robot robot = new Robot(hardwareMap, telemetry);
		PoseFactory poseFactory = PoseFactory.degrees();

		ctx = new AutoContext(robot, poseFactory);
		data = createData();

		AutoState<D> forcedPark = parkState();

		initialise();

		while(opModeInInit()){
			Alliance.updateFromGamepad(gamepad1, telemetry);
			robot.pedro.update();

			telemetry.addLine();
			robot.pedro.addTelemetry(telemetry);
			telemetry.update();
		}

		waitForStart();

		if(isStopRequested()) return;
		ctx.autoTimer.reset();

		AutoState<D> state = initialState();
		state.enter(ctx, data);

		while(opModeIsActive() && !state.isFinished()){
			telemetry.addData("State", toSnakeCase(state.getName()).toUpperCase());
			telemetry.addData(
					"Time Remaining",
					AUTO_DURATION - ctx.autoTimer.seconds()
			);

			if(forcedPark != null
					&& state != forcedPark
					&& AUTO_DURATION - ctx.autoTimer.seconds() <= PARK_THRESHOLD){

				transition(state, forcedPark);
				state = forcedPark;
			}

			if(state.isFinished()) break;
			AutoState<D> next = state.update(ctx, data);

			if(next == null){
				throw new IllegalStateException(
						state.getClass().getSimpleName() + " returned null"
				);
			}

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

	private void transition(
			AutoState<D> current,
			AutoState<D> next
	){
		current.leave(ctx, data);
		next.enter(ctx, data);
	}

	private static String toSnakeCase(String input) {
		return input
				.replaceAll("([A-Z]+)([A-Z][a-z])", "$1_$2")
				.replaceAll("([a-z0-9])([A-Z])", "$1_$2")
				.replaceAll("[\\s-]+", "_")
				.toLowerCase();
	}
}