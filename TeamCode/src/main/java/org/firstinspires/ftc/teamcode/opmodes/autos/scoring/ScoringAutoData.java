package org.firstinspires.ftc.teamcode.opmodes.autos.scoring;

import com.qualcomm.robotcore.util.ElapsedTime;

public class ScoringAutoData {
	public final ElapsedTime aimTimer = new ElapsedTime();
	public final ElapsedTime shotTimer = new ElapsedTime();

	public int startingShots;
	public int previousShots;
}