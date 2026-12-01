package org.firstinspires.ftc.teamcode.opmodes.autos.scoring;

import static com.pedropathing.api.Paths.line;

import org.firstinspires.ftc.teamcode.opmodes.autos.AutoContext;
import org.firstinspires.ftc.teamcode.opmodes.autos.AutoState;
import org.firstinspires.ftc.teamcode.subsystems.Vision;

import com.pedropathing.math.Pose;

import static org.firstinspires.ftc.teamcode.RobotConfig.Autonomous.*;

enum ScoringAutoState implements AutoState<ScoringAutoData> {
	WAIT_FOR_TIP {
		@Override
		public AutoState<ScoringAutoData> update(AutoContext ctx, ScoringAutoData data){
			Vision.TagData tag = ctx.robot.vision.detect();
			if(tag != null) return AIM;
			return this;
		}
	},

	AIM {
		@Override
		public void enter(AutoContext ctx, ScoringAutoData data){
			data.aimTimer.reset();
		}

		@Override
		public AutoState<ScoringAutoData> update(AutoContext ctx, ScoringAutoData data){
			Vision.TagData tag = ctx.robot.vision.detect();

			double turn = 0;
			if(tag != null){
				ctx.robot.aimController.update(tag.range);
				turn = ctx.robot.aimController.calculateTurn(tag.bearing);
			}

			ctx.follower.manual(0, 0, turn);
			ctx.follower.update();
			ctx.robot.launcher.update();

			ctx.telemetry.addData("Phase", "Aiming");
			ctx.telemetry.addData("Turn", turn);

			if(data.aimTimer.seconds() >= AIM_DURATION){
				return LAUNCH;
			}

			return this;
		}

		@Override
		public void leave(AutoContext ctx, ScoringAutoData data){
			ctx.follower.stop();
		}
	},

	LAUNCH {
		@Override
		public void enter(AutoContext ctx, ScoringAutoData data){
			ctx.robot.launcher.start();
			data.startingShots = ctx.robot.launcher.getShotCount();
			data.previousShots = data.startingShots;
			data.shotTimer.reset();
		}

		@Override
		public AutoState<ScoringAutoData> update(AutoContext ctx, ScoringAutoData data){
			ctx.robot.launcher.update();

			int shots = ctx.robot.launcher.getShotCount();

			if(shots > data.previousShots){
				data.previousShots = shots;
				data.shotTimer.reset();
			}

			int shotsFired = shots - data.startingShots;

			ctx.telemetry.addData("Phase", "Launching");
			ctx.telemetry.addData("Shots", shotsFired);
			ctx.telemetry.addData("Time Since Shot", data.shotTimer.seconds());

			if(shotsFired >= TARGET_SHOTS
					|| data.shotTimer.seconds() >= SHOT_TIMEOUT){
				return PARK;
			}

			return this;
		}

		@Override
		public void leave(AutoContext ctx, ScoringAutoData data){
			ctx.robot.launcher.stop();
		}
	},

	PARK {
		@Override
		public void enter(AutoContext ctx, ScoringAutoData data){
			ctx.robot.launcher.stop();
			ctx.robot.intake.stop();

			Pose parkPose = ctx.poseFactory.of(110, -5, 0);

			ctx.follower.follow(
					line(ctx.follower.pose(), parkPose)
							.linear(ctx.follower.pose(), parkPose)
			);
		}

		@Override
		public AutoState<ScoringAutoData> update(AutoContext ctx, ScoringAutoData data){
			ctx.follower.update();

			if(!ctx.follower.isBusy()){
				return FINISHED;
			}

			return this;
		}

		@Override
		public void leave(AutoContext ctx, ScoringAutoData data){
			ctx.follower.stop();
		}
	},

	FINISHED {
		@Override
		public AutoState<ScoringAutoData> update(AutoContext ctx, ScoringAutoData data){
			return this;
		}

		@Override
		public boolean isFinished(){
			return true;
		}
	};

	@Override
	public void enter(AutoContext ctx, ScoringAutoData data){
	}

	@Override
	public void leave(AutoContext ctx, ScoringAutoData data){
	}
}