package org.firstinspires.ftc.teamcode.opmodes.autos.states;

import static com.pedropathing.api.Paths.line;

import com.pedropathing.math.Pose;

import org.firstinspires.ftc.teamcode.opmodes.autos.AutoContext;
import org.firstinspires.ftc.teamcode.opmodes.autos.AutoState;
import org.firstinspires.ftc.teamcode.opmodes.autos.ReusableState;

import java.util.function.Function;

public class ParkState<D> extends ReusableState<D, Void> {
	public ParkState(Function<D, Void> dataProvider, AutoState<D> next){
		super("Park", dataProvider, next);
	}
	public ParkState(String name, Function<D, Void> dataProvider, AutoState<D> next){
		super(name, dataProvider, next);
	}

	@Override
	public void onEnter(AutoContext ctx, Void data){
		ctx.robot.launcher.stop();
		ctx.robot.intake.stop();

		Pose parkPose = ctx.poseFactory.of(110, -5, 0);

		ctx.follower.follow(
				line(ctx.follower.pose(), parkPose)
						.linear(ctx.follower.pose(), parkPose)
		);
	}

	@Override
	public boolean onUpdate(AutoContext ctx, Void data){
		ctx.follower.update();
		return !ctx.follower.isBusy();
	}

	@Override
	public void onLeave(AutoContext ctx, Void data){
		ctx.follower.stop();
	}
}
