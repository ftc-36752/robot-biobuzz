package org.firstinspires.ftc.teamcode.opmodes.autos.audience;

import static com.pedropathing.api.Paths.curve;
import static com.pedropathing.api.Paths.line;

import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.opmodes.autos.AutoBase;
import org.firstinspires.ftc.teamcode.opmodes.autos.AutoContext;
import org.firstinspires.ftc.teamcode.opmodes.autos.AutoState;
import org.firstinspires.ftc.teamcode.opmodes.autos.ReusableState;
import org.firstinspires.ftc.teamcode.opmodes.autos.states.AimState;
import org.firstinspires.ftc.teamcode.opmodes.autos.states.FinishedState;
import org.firstinspires.ftc.teamcode.opmodes.autos.states.LaunchState;
import org.firstinspires.ftc.teamcode.opmodes.autos.states.ParkState;
import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.subsystems.Intake;

@Autonomous(name = "Audience Auto", group = "Linear OpMode", preselectTeleOp = "Drive")
public class AudienceAuto extends AutoBase<Void> {
	private AutoState<Void> initialAim;
	private AutoState<Void> firstLaunch;
	private AutoState<Void> collect;
	private AutoState<Void> shootMove;
	private AutoState<Void> secondAim;
	private AutoState<Void> secondLaunch;
	private AutoState<Void> park;
	private AutoState<Void> finished;

	@Override
	protected void initialise(){
		ctx.follower.setPose(ctx.poseFactory.of(0, -50, 180));

		finished = new FinishedState<>();
		park = new ParkState<>(data -> null, finished);
		secondLaunch = new LaunchState<>(data -> null, park);
		secondAim = new AimState<>(data -> null, secondLaunch);

		shootMove = new ReusableState<Void, Void>(
				"Shoot", data -> null, secondAim
		) {
			@Override
			protected void onEnter(AutoContext ctx, Void data){
				Pose target = ctx.poseFactory.of(115, -50, 0);

				ctx.follower.follow(
						curve(
								ctx.follower.pose(),
								ctx.poseFactory.of(50, 0, 0),
								target
						).linear(ctx.follower.pose(), target)
				);
			}

			@Override
			protected boolean onUpdate(AutoContext ctx, Void data){
				ctx.follower.update();

				ctx.robot.pedro.addTelemetry(ctx.telemetry);
				ctx.telemetry.update();

				return !ctx.follower.isBusy();
			}

			@Override
			protected void onLeave(AutoContext ctx, Void data){
				ctx.follower.stop();
			}
		};

		collect = new ReusableState<Void, Void>(
				"Collect", data -> null, shootMove
		){
			private Pose collectStart;
			private Pose collectBack;
			private int sweeps;

			@Override
			protected void onEnter(AutoContext ctx, Void data){
				ctx.robot.intake.set(Intake.State.IN);

				collectStart = ctx.poseFactory.of(1.5, 0, 100);
				collectBack = ctx.poseFactory.of(1.5, -8, 100);
				sweeps = 0;

				followCollectionPath(ctx, collectStart);
			}

			@Override
			protected boolean onUpdate(AutoContext ctx, Void data){
				ctx.follower.update();

				if(!ctx.follower.isBusy()){
					if(sweeps >= 4){
						return true;
					}

					Pose target = sweeps % 2 == 0
							? collectBack
							: collectStart;

					sweeps++;
					followCollectionPath(ctx, target);
				}

				ctx.robot.pedro.addTelemetry(ctx.telemetry);
				ctx.telemetry.addData("Phase", "Collecting");
				ctx.telemetry.addData("Sweep", sweeps);
				ctx.telemetry.update();

				return false;
			}

			private void followCollectionPath(AutoContext ctx, Pose target){
				Pose current = ctx.follower.pose();

				ctx.follower.follow(
						line(current, target)
								.linear(current, target)
								.with(Constants.foresightConfig.maxPathSpeed.at(0.5))
				);
			}
		};

		firstLaunch = new LaunchState<>(data -> null, collect);
		initialAim = new AimState<>(data -> null, firstLaunch);
	}

	@Override
	protected AutoState<Void> initialState(){
		return initialAim;
	}

	@Override
	protected AutoState<Void> parkState(){
		return park;
	}
}
