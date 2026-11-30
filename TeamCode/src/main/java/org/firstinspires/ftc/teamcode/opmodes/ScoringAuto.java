package org.firstinspires.ftc.teamcode.opmodes;

import static com.pedropathing.api.Paths.curve;
import static com.pedropathing.api.Paths.line;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.subsystems.Robot;
import org.firstinspires.ftc.teamcode.subsystems.Vision;
import org.firstinspires.ftc.teamcode.utils.PoseStorage;

@Autonomous(name = "Scoring Auto", group = "Linear OpMode", preselectTeleOp = "Drive")
public class ScoringAuto extends LinearOpMode {
	private enum State {
		WAIT_FOR_TIP,
		AIM,
		LAUNCH,
		PARK,
		FINISHED
	}

	private static final double AUTO_DURATION = 30.0;
	private static final double PARK_THRESHOLD = 5.0;

	private static final double AIM_DURATION = 1.0;
	private static final double SHOT_TIMEOUT = 3.0;
	private static final int TARGET_SHOTS = 4;

	private final ElapsedTime autoTimer = new ElapsedTime();
	private final ElapsedTime aimTimer = new ElapsedTime();
	private final ElapsedTime shotTimer = new ElapsedTime();

	private State state = State.WAIT_FOR_TIP;
	private boolean parkStarted = false;

	private Robot robot;
	private Follower follower;

	@Override
	public void runOpMode() throws InterruptedException{
		robot = new Robot(hardwareMap, telemetry);
		telemetry = robot.telemetry;
		follower = robot.pedro.follower;

		PoseFactory p = PoseFactory.degrees();

		Pose startPose = p.of(120, -50, 0);
		follower.setPose(startPose);

		waitForStart();
		if(isStopRequested()) return;

		autoTimer.reset();
		aimTimer.reset();
		shotTimer.reset();

		int previousShots = robot.launcher.getShotCount();

		while(opModeIsActive() && state != State.FINISHED){
			Vision.TagData tagData = robot.vision.detect();
			// Check whether it's time to park
			if(state != State.PARK
					&& AUTO_DURATION - autoTimer.seconds() <= PARK_THRESHOLD){
				state = State.PARK;
			}

			telemetry.addData("Auto State", state);
			telemetry.addData("Time Remaining",
					AUTO_DURATION - autoTimer.seconds());
			telemetry.addLine();

			switch(state){
				case WAIT_FOR_TIP:
					if(tagData == null) break;
					aimTimer.reset();
					state = State.AIM;
					break;

				case AIM:
					double turn = 0;
					if(tagData != null){
						robot.aimController.update(tagData.range);
						turn = robot.aimController.calculateTurn(tagData.bearing);
					}
					follower.manual(0, 0, turn);

					follower.update();
					robot.launcher.update();

					telemetry.addData("Phase", "Aiming");
					telemetry.addData("Turn", turn);
					telemetry.addData("Aim RPM", robot.aimController.getCurrentRpm());

					if(tagData != null){
						telemetry.addData("Distance", tagData.range);
						telemetry.addData("Bearing", tagData.bearing);
					} else {
						telemetry.addData("Tag", "Not detected");
					}

					if(aimTimer.seconds() >= AIM_DURATION){
						shotTimer.reset();
						state = State.LAUNCH;
						previousShots = robot.launcher.getShotCount();
						robot.launcher.start();
					}
					break;

				case LAUNCH:
					robot.launcher.update();
					int shots = robot.launcher.getShotCount();

					// Reset timeout whenever a new shot is detected
					if(shots > previousShots){
						previousShots = shots;
						shotTimer.reset();
					}

					robot.pedro.addTelemetry(telemetry);
					telemetry.addLine();
					telemetry.addData("Phase", "Launching");
					telemetry.addData("Shots", shots);
					telemetry.addData("Time Since Shot", shotTimer.seconds());

					// All four shots detected or if a counting issue occurs
					if(shots >= TARGET_SHOTS || shotTimer.seconds() >= SHOT_TIMEOUT){
						robot.launcher.stop();
						state = State.PARK;
						break;
					}
					break;

				case PARK:
					if(!parkStarted){
						Pose parkPose = p.of(110, -5, 0);
						follower.follow(
								line(follower.pose(), parkPose)
										.linear(follower.pose(), parkPose)
						);
						parkStarted = true;
					}
					follower.update();

					if(!follower.isBusy()){
						state = State.FINISHED;
					}
					break;
			}

			robot.pedro.addTelemetry(telemetry);
			telemetry.update();
		}

		PoseStorage.setPose(follower.pose());
	}
}