package org.firstinspires.ftc.teamcode.opmodes.autos;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.autonomous.AutoBase;
import org.firstinspires.ftc.teamcode.autonomous.AutoState;
import org.firstinspires.ftc.teamcode.autonomous.states.FinishedState;
import org.firstinspires.ftc.teamcode.autonomous.states.ParkState;

@Autonomous(name = "Park Auto", group = "1Auto", preselectTeleOp = "Drive")
public class ParkAuto extends AutoBase<Void> {
	private AutoState<Void> finished;
	private AutoState<Void> park;

	@Override
	protected AutoState<Void> initialState(){
		return park;
	}

	@Override
	protected void initialise(){
		ctx.follower.setPose(ctx.poseFactory.of(0, 0, 0));
		finished = new FinishedState<>();

		park = new ParkState<>(
				data -> null,
				finished
		);
	}
}