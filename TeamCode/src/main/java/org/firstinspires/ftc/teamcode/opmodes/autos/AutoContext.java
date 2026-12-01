package org.firstinspires.ftc.teamcode.opmodes.autos;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.subsystems.Robot;

public class AutoContext {
	public final Robot robot;
	public final Follower follower;
	public final PoseFactory poseFactory;
	public final Telemetry telemetry;

	public final ElapsedTime autoTimer = new ElapsedTime();

	public AutoContext(
			Robot robot,
			PoseFactory poseFactory
	) {
		this.robot = robot;
		this.follower = robot.pedro.follower;
		this.poseFactory = poseFactory;
		this.telemetry = robot.telemetry;
	}
}