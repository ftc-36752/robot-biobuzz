package org.firstinspires.ftc.teamcode.opmodes.autos.scoring;

import com.pedropathing.math.Pose;

import org.firstinspires.ftc.teamcode.opmodes.autos.AutoBase;
import org.firstinspires.ftc.teamcode.opmodes.autos.AutoContext;
import org.firstinspires.ftc.teamcode.opmodes.autos.AutoState;
import org.firstinspires.ftc.teamcode.opmodes.autos.ReusableState;
import org.firstinspires.ftc.teamcode.opmodes.autos.states.AimState;
import org.firstinspires.ftc.teamcode.opmodes.autos.states.FinishedState;
import org.firstinspires.ftc.teamcode.opmodes.autos.states.LaunchState;
import org.firstinspires.ftc.teamcode.opmodes.autos.states.ParkState;
import org.firstinspires.ftc.teamcode.subsystems.Vision;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

@Autonomous(name = "Scoring Auto", group = "Linear OpMode",
		preselectTeleOp = "Drive")
public class ScoringAuto extends AutoBase<Void> {
	private AutoState<Void> waitForTip;
	private AutoState<Void> aim;
	private AutoState<Void> launch;
	private AutoState<Void> park;
	private AutoState<Void> finished;

	@Override
	protected void initialise(){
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