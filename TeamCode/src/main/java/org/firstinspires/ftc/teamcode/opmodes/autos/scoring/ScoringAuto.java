package org.firstinspires.ftc.teamcode.opmodes.autos.scoring;

import com.pedropathing.math.Pose;

import org.firstinspires.ftc.teamcode.opmodes.autos.AutoBase;
import org.firstinspires.ftc.teamcode.opmodes.autos.AutoState;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

@Autonomous(name = "Scoring Auto", group = "Linear OpMode",
		preselectTeleOp = "Drive")
public class ScoringAuto extends AutoBase<ScoringAutoData> {
	@Override
	protected ScoringAutoData createData() {
		return new ScoringAutoData();
	}

	@Override
	protected AutoState<ScoringAutoData> initialState(){
		return ScoringAutoState.WAIT_FOR_TIP;
	}

	@Override
	protected void initialise() {
		Pose startPose = ctx.poseFactory.of(120, -50, 0);
		ctx.follower.setPose(startPose);
	}
}