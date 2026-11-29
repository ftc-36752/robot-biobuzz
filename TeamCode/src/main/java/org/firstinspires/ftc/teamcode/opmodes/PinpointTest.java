
package org.firstinspires.ftc.teamcode.opmodes;

import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.subsystems.Robot;

@TeleOp(name = "Pinpoint Test", group = "2Test")
public class PinpointTest extends OpMode {
	private Robot robot;

	@Override
	public void init() {
		robot = new Robot(hardwareMap, telemetry);
		telemetry = robot.telemetry;

		robot.pedro.follower.setPose(new Pose(0, 0, 0));

		telemetry.addLine("Pedro Pathing initialized.");
		telemetry.addLine("Keep robot still during initialization.");
		telemetry.update();
	}

	@Override
	public void loop() {
		robot.pedro.update();

		Pose pose = robot.pedro.follower.pose();

		telemetry.addLine("--- Pedro Pathing ---");

		telemetry.addData("X", "%.2f in", pose.x());
		telemetry.addData("Y", "%.2f in", pose.y());

		telemetry.addData(
				"Heading",
				"%.2f deg",
				Math.toDegrees(pose.heading())
		);

		telemetry.addLine("--- Debug ---");
		telemetry.addData(
				"Localizer",
				robot.pedro.follower.debug().localizer().toString()
		);

		telemetry.update();
	}
}
