package org.firstinspires.ftc.teamcode.opmodes.autos.states;

import org.firstinspires.ftc.teamcode.opmodes.autos.AutoContext;
import org.firstinspires.ftc.teamcode.opmodes.autos.ReusableState;

public class FinishedState<D> extends ReusableState<D, Void> {
	public FinishedState(){
		super("Finished", data -> null, null);
	}

	@Override
	protected void onEnter(AutoContext ctx, Void data){
		ctx.follower.stop();
		ctx.robot.launcher.stop();
		ctx.robot.vision.close();
		ctx.robot.intake.stop();
	}

	@Override
	protected boolean onUpdate(AutoContext ctx, Void data){
		return false;
	}

	@Override
	public boolean isFinished(){
		return true;
	}
}