
package org.firstinspires.ftc.teamcode.opmodes;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.subsystems.Intake;
import org.firstinspires.ftc.teamcode.subsystems.Robot;
import org.firstinspires.ftc.teamcode.subsystems.Vision;
import org.firstinspires.ftc.teamcode.utils.PoseStorage;

import static com.pedropathing.api.Paths.*;

//@Autonomous(name = "Audience Auto", group = "Linear OpMode",
//		preselectTeleOp = "Drive")
public class AudienceAuto extends LinearOpMode {
	private Robot robot;

	private static final double AIM_TIME = 2.0;
	private static final double SHOT_TIMEOUT = 3.0;
	private static final int TARGET_SHOTS = 4;

	@Override
	public void runOpMode() throws InterruptedException {

		robot = new Robot(hardwareMap, telemetry);
		telemetry = robot.telemetry;

		Follower follower = robot.pedro.follower;
		PoseFactory p = PoseFactory.degrees();

		Pose startPose = p.of(0, -50, 180);
		follower.setPose(startPose);

		telemetry.addData("Status", "Initialized");
		robot.pedro.addTelemetry(telemetry);
		telemetry.update();

		waitForStart();
		if (isStopRequested()) return;

		// ---------------- AIM ----------------

		ElapsedTime aimTimer = new ElapsedTime();

		aimTimer.reset();

		while (opModeIsActive() && aimTimer.seconds() < 0.5) {

			Vision.TagData tagData = robot.vision.detect();

			double turn = 0;

			if (tagData != null) {
				robot.aimController.update(tagData.range);
				turn = robot.aimController.calculateTurn(tagData.bearing);
			}

			follower.manual(0, 0, turn);
			follower.update();

			robot.launcher.update();

			robot.pedro.addTelemetry(telemetry);
			telemetry.addLine();
			telemetry.addData("Phase", "Aiming");
			telemetry.addData("Turn", turn);
			telemetry.addData("Aim RPM", robot.aimController.getCurrentRpm());

			if (tagData != null) {
				telemetry.addData("Distance", tagData.range);
				telemetry.addData("Bearing", tagData.bearing);
			} else {
				telemetry.addData("Tag", "Not detected");
			}

			telemetry.update();
		}

		if (!opModeIsActive()) return;

		// Stop rotating
		follower.stop();

		// ---------------- LAUNCH ----------------

		robot.launcher.start();

		ElapsedTime shotTimer = new ElapsedTime();
		shotTimer.reset();

		int previousShots = robot.launcher.getShotCount();

		while (opModeIsActive()) {

			robot.launcher.update();
			int shots = robot.launcher.getShotCount();

			// Reset timeout whenever a new shot is detected
			if (shots > previousShots) {
				previousShots = shots;
				shotTimer.reset();
			}

			robot.pedro.addTelemetry(telemetry);
			telemetry.addLine();
			telemetry.addData("Phase", "Launching");
			telemetry.addData("Shots", shots);
			telemetry.addData("Time Since Shot", shotTimer.seconds());

			telemetry.update();

			// All four shots detected
			if (shots >= TARGET_SHOTS) {
				break;
			}

			// if a counting issue occurs
			if (shotTimer.seconds() >= SHOT_TIMEOUT) {
				break;
			}
		}

		robot.launcher.stop();

		if (!opModeIsActive()) return;

		// ---------------- COLLECT ----------------

		robot.intake.set(Intake.State.IN);

		Pose collectStart = p.of(1.5, 0, 100);
		Pose collectBack = p.of(1.5, -8, 100);

// First move to collection area
		follower.follow(
				line(follower.pose(), collectStart)
						.linear(follower.pose(), collectStart)
						.with(Constants.foresightConfig.maxPathSpeed.at(0.5))
		);

		while (opModeIsActive() && follower.isBusy()) {
			follower.update();
		}

// Sweep back and forth
		int sweeps = 4;

		for (int i = 0; i < sweeps && opModeIsActive(); i++) {

			Pose target = (i % 2 == 0) ? collectBack : collectStart;

			follower.follow(
					line(follower.pose(), target)
							.linear(follower.pose(), target)
							.with(Constants.foresightConfig.maxPathSpeed.at(0.5))
			);

			while (opModeIsActive() && follower.isBusy()) {
				follower.update();

				robot.pedro.addTelemetry(telemetry);
				telemetry.addData("Phase", "Collecting");
				telemetry.addData("Sweep", i + 1);
				telemetry.update();
			}
		}

		follower.stop();

		// ---------------- SHOOT MOVE 2 -------------

		Pose shootTwoPose = p.of(115, -50, 0);
		follower.follow(
				curve(
						follower.pose(),
						p.of(50, 0, 0),
						shootTwoPose
				).linear(follower.pose(), shootTwoPose)
		);

		while (opModeIsActive() && follower.isBusy()) {
			follower.update();
			robot.pedro.addTelemetry(telemetry);
			telemetry.update();
		}
		// ---------------- AIM ----------------

		aimTimer.reset();

		while (opModeIsActive() && aimTimer.seconds() < AIM_TIME) {

			Vision.TagData tagData = robot.vision.detect();

			double turn = 0;

			if (tagData != null) {
				robot.aimController.update(tagData.range);
				turn = robot.aimController.calculateTurn(tagData.bearing);
			}

			follower.manual(0, 0, turn);
			follower.update();

			robot.launcher.update();

			robot.pedro.addTelemetry(telemetry);
			telemetry.addLine();
			telemetry.addData("Phase", "Aiming");
			telemetry.addData("Turn", turn);
			telemetry.addData("Aim RPM", robot.aimController.getCurrentRpm());

			if (tagData != null) {
				telemetry.addData("Distance", tagData.range);
				telemetry.addData("Bearing", tagData.bearing);
			} else {
				telemetry.addData("Tag", "Not detected");
			}

			telemetry.update();
		}

		if (!opModeIsActive()) return;

		// Stop rotating
		follower.stop();

		// ---------------- LAUNCH ----------------
		robot.launcher.start();

		shotTimer.reset();

		int startingShots = robot.launcher.getShotCount();
		previousShots = robot.launcher.getShotCount();

		while (opModeIsActive()) {
			robot.launcher.update();
			int shots = robot.launcher.getShotCount();

			// Reset timeout whenever a new shot is detected
			if (shots > previousShots) {
				previousShots = shots;
				shotTimer.reset();
			}

			robot.pedro.addTelemetry(telemetry);
			telemetry.addLine();
			telemetry.addData("Phase", "Launching");
			telemetry.addData("Shots", shots);
			telemetry.addData("Time Since Shot", shotTimer.seconds());

			telemetry.update();

			// All four shots detected
			if (shots - startingShots >= TARGET_SHOTS) {
				break;
			}

			// if a counting issue occurs
			if (shotTimer.seconds() >= SHOT_TIMEOUT) {
				break;
			}
		}

		robot.launcher.stop();

		if (!opModeIsActive()) return;

		robot.intake.stop();
		follower.stop();

		// ---------------- PARK ----------------

		Pose parkPose = p.of(110, -5, 0);
		follower.follow(
				line(follower.pose(), parkPose)
						.linear(follower.pose(), parkPose)
		);

		while (opModeIsActive() && follower.isBusy()) {
			follower.update();
			robot.pedro.addTelemetry(telemetry);
			telemetry.update();
		}

		PoseStorage.setPose(follower.pose());
	}
}
