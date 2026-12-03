package org.firstinspires.ftc.teamcode;

import com.acmerobotics.dashboard.config.Config;

@Config
public class RobotConfig {
	public static double driveSpeedMultiplier = 1.0;

	public static double slowModeMultiplier = 0.35;

	public static class Autonomous {
		public static double AUTO_DURATION = 30.0;
		public static double PARK_THRESHOLD = 5.0;

		public static double AIM_DURATION = 1.0;
		public static double SHOT_TIMEOUT = 3.0;
		public static int TARGET_SHOTS = 4;
	}
}
