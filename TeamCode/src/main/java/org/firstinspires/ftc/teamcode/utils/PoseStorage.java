package org.firstinspires.ftc.teamcode.utils;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.math.Pose;

public class PoseStorage {
	private PoseStorage() {}

	private static Pose pose = null;

	public static void setPose(Pose newPose) {
		pose = newPose;
	}

	public static Pose getPose() {
		if (pose == null) {
			return PoseFactory.degrees().of(0, 0, 0);
		}
		return pose;
	}
}
