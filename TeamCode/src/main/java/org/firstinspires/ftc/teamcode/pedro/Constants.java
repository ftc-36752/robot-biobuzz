package org.firstinspires.ftc.teamcode.pedro;

import com.pedropathing.algorithm.Foresight;
import com.pedropathing.algorithm.ForesightConfig;
import com.pedropathing.controllers.Controller;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Matrix;
import com.pedropathing.math.Vector2D;
import com.pedropathing.revhub.drivetrains.Mecanum;
import com.pedropathing.revhub.drivetrains.MecanumConfig;
import com.pedropathing.revhub.localizers.PinpointConfig;
import com.pedropathing.revhub.localizers.PinpointLocalizer;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

public class Constants {
	public static Follower create(HardwareMap h) {
		return new Follower(
				new PinpointLocalizer(h, localizerConfig),
				new Mecanum(h, drivetrainConfig),
				new Foresight(foresightConfig)
		);
	}

	public static MecanumConfig drivetrainConfig = new MecanumConfig(c -> {
		c.frontLeftName.set("fl_drive");
		c.frontRightName.set("fr_drive");
		c.backLeftName.set("bl_drive");
		c.backRightName.set("br_drive");
		c.frontLeftDirection.set(DcMotorSimple.Direction.REVERSE);
		c.frontRightDirection.set(DcMotorSimple.Direction.FORWARD);
		c.backLeftDirection.set(DcMotorSimple.Direction.REVERSE);
		c.backRightDirection.set(DcMotorSimple.Direction.FORWARD);
	});

	public static PinpointConfig localizerConfig = new PinpointConfig(c -> {
		c.name.set("odometry");
		c.podType.set(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);
		c.xPodOffset.set(-6.18263304702879);
		c.yPodOffset.set(-0.9219340076596718);
		c.xPodDirection.set(GoBildaPinpointDriver.EncoderDirection.REVERSED);
		c.yPodDirection.set(GoBildaPinpointDriver.EncoderDirection.FORWARD);
		c.globalDistanceUnit.set(DistanceUnit.INCH);
		c.offsetUnits.set(DistanceUnit.INCH);
	});

	public static ForesightConfig foresightConfig = new ForesightConfig(
			c -> {
				Controller primaryTranslationalForward = Controller.proportional(0.18658761155208778);
				Controller secondaryTranslationalForward = Controller.proportional(0.06893913675569259);
				Controller primaryTranslationalLateral = Controller.proportional(0.26238093034252796);
				Controller secondaryTranslationalLateral = Controller.proportional(0.09694274281398284);

				c.forwardTranslational.set(Controller.piecewise(secondaryTranslationalForward).put(2.5, primaryTranslationalForward));
				c.strafeTranslational.set(Controller.piecewise(secondaryTranslationalLateral).put(2.5, primaryTranslationalLateral));

				c.coast.set(Controller.proportionalFeedforward(0.016612774293824163));
				c.brake.set(Controller.proportionalFeedforward(0.014120858149750538));

				c.headingFeedback.set(Controller.proportional(3.233084358153931));
				c.headingBrakeCoefficients.set(Vector2D.cartesian(0.0492496658405791, 0.0040181860510656075));

				c.linearBrakeCoefficients.set(Matrix.diag(0.062377414921354, 0.03931960675938584));
				c.quadraticBrakeCoefficients.set(Matrix.diag(0.001548847668032717, 0.0019495889352947333));

				c.maxAchievableForwardVelocity.set(62.96191793349137);
				c.maxAchievableStrafeVelocity.set(54.40466832181912);
				c.naturalForwardDeceleration.set(29.898464163606207);
				c.naturalStrafeDeceleration.set(53.70211300068319);
			}
	);
}