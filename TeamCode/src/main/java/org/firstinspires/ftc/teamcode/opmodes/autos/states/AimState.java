package org.firstinspires.ftc.teamcode.opmodes.autos.states;

import static org.firstinspires.ftc.teamcode.RobotConfig.Autonomous.AIM_DURATION;

import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.opmodes.autos.AutoContext;
import org.firstinspires.ftc.teamcode.opmodes.autos.AutoState;
import org.firstinspires.ftc.teamcode.opmodes.autos.ReusableState;
import org.firstinspires.ftc.teamcode.subsystems.Vision;

import java.util.function.Function;

public class AimState<D> extends ReusableState<D, Void> {
	private final ElapsedTime timer = new ElapsedTime();

	public AimState(Function<D, Void> dataProvider, AutoState<D> next) {
		super("Aim", dataProvider, next);
	}

	public AimState(String name, Function<D, Void> dataProvider, AutoState<D> next) {
		super(name, dataProvider, next);
	}

	@Override
	public void onEnter(AutoContext ctx, Void data){
		timer.reset();
	}

	@Override
	public boolean onUpdate(AutoContext ctx, Void data){
		Vision.TagData tag = ctx.robot.vision.detect();

		double turn = 0;
		if(tag != null){
			ctx.robot.aimController.update(tag.range);
			turn = ctx.robot.aimController.calculateTurn(tag.bearing);
		}

		ctx.follower.manual(0, 0, turn);
		ctx.follower.update();

		ctx.telemetry.addData("Phase", "Aiming");
		ctx.telemetry.addData("Turn", turn);

		return timer.seconds() > AIM_DURATION;
	}

	@Override
	public void onLeave(AutoContext ctx, Void data){
		ctx.follower.stop();
	}

}