package org.firstinspires.ftc.teamcode.opmodes.autos.states;

import static org.firstinspires.ftc.teamcode.RobotConfig.Autonomous.SHOT_TIMEOUT;
import static org.firstinspires.ftc.teamcode.RobotConfig.Autonomous.TARGET_SHOTS;

import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.opmodes.autos.AutoContext;
import org.firstinspires.ftc.teamcode.opmodes.autos.AutoState;
import org.firstinspires.ftc.teamcode.opmodes.autos.ReusableState;

import java.util.function.Function;

public class LaunchState<D> extends ReusableState<D, Void> {
	private final ElapsedTime timer = new ElapsedTime();

	public int startingShots;
	public int previousShots;

	public LaunchState(Function<D, Void> dataProvider, AutoState<D> next){
		super("LAUNCH", dataProvider, next);
	}

	public LaunchState(String name, Function<D, Void> dataProvider, AutoState<D> next){
		super(name, dataProvider, next);
	}

	@Override
	public void onEnter(AutoContext ctx, Void data){
		ctx.robot.launcher.start();
		startingShots = ctx.robot.launcher.getShotCount();
		previousShots = startingShots;
		timer.reset();
	}

	@Override
	public boolean onUpdate(AutoContext ctx, Void data){
		ctx.robot.launcher.update();

		int shots = ctx.robot.launcher.getShotCount();
		if(shots > previousShots){
			previousShots = shots;
			timer.reset();
		}

		int shotsFired = shots - startingShots;
		ctx.telemetry.addData("Phase", "Launching");
		ctx.telemetry.addData("Shots", shotsFired);
		ctx.telemetry.addData("Time Since Shot", timer.seconds());

		return shotsFired >= TARGET_SHOTS || timer.seconds() >= SHOT_TIMEOUT;
	}

	@Override
	public void onLeave(AutoContext ctx, Void data){
		ctx.robot.launcher.stop();
	}
}
