package org.firstinspires.ftc.teamcode.opmodes.autos;

import org.firstinspires.ftc.teamcode.autonomous.AutoBase;
import org.firstinspires.ftc.teamcode.autonomous.AutoContext;
import org.firstinspires.ftc.teamcode.autonomous.AutoState;
import org.firstinspires.ftc.teamcode.autonomous.ReusableState;
import org.firstinspires.ftc.teamcode.autonomous.states.AimState;
import org.firstinspires.ftc.teamcode.autonomous.states.FinishedState;
import org.firstinspires.ftc.teamcode.autonomous.states.LaunchState;
import org.firstinspires.ftc.teamcode.autonomous.states.ParkState;
import org.firstinspires.ftc.teamcode.subsystems.Vision;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

@Autonomous(name = "Tipped Auto", group = "1Auto", preselectTeleOp = "Drive")
public class TippedAuto extends AutoBase<Void> {
	private AutoState<Void> waitForTip;
	private AutoState<Void> aim;
	private AutoState<Void> launch;
	private AutoState<Void> park;
	private AutoState<Void> finished;

	@Override
	protected void initialise(){
		ctx.follower.setPose(ctx.poseFactory.of(120, -50, 0));
		finished = new FinishedState<>();

		park = new ParkState<>(
				data -> null,
				finished
		);

		launch = new LaunchState<>(
				data -> null,
				park
		);

		aim = new AimState<>(
				data -> null,
				launch
		);

		waitForTip = new ReusableState<Void, Void>(
				"Wait for tip", data -> null, aim
		) {
			@Override
			public boolean onUpdate(AutoContext ctx, Void data){
				Vision.TagData tag = ctx.robot.vision.detect();
				return tag != null;
			}
		};
	}

	@Override
	protected AutoState<Void> initialState(){
		return waitForTip;
	}

	@Override
	protected AutoState<Void> parkState(){
		return park;
	}
}