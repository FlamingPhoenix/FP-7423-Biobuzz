package org.firstinspires.ftc.teamcode.utility;

import com.bylazar.configurables.annotations.Configurable;
import com.bylazar.telemetry.PanelsTelemetry;
import com.bylazar.telemetry.TelemetryManager;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.Utility;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;

import org.firstinspires.ftc.teamcode.robot.ShooterController;

@Configurable
@Utility(name = "Tune Shooter")
public class TuneShooter extends OpMode {
    TelemetryManager ptelemetry = PanelsTelemetry.INSTANCE.getTelemetry();
    ShooterController shooterController;
    public static double KP = 80; // how strongly the power is adjusted to the error
    public static double KI = 0.1; //irrelevant, should be small
    public static double KD = 0.5; //overshoot dampening coefficient, should be small
    public static double KF = 17.2; // tune while shooter has no load and target speed constant until the speed matches with all other coeffs at 0
    public static double TARGET_SPEED = 1700*0.83;
    PIDFCoefficients pidf = new PIDFCoefficients(KP, KI, KD, KF);
    @Override
    public void init() {
        shooterController = new ShooterController(hardwareMap);
        shooterController.setPIDCoefficients(pidf);

    }
    @Override
    public void loop() {
        shooterController.setPIDCoefficients(new PIDFCoefficients(KP, KI, KD, KF));
        shooterController.setShooterVelocity(TARGET_SPEED);
        ptelemetry.addData("Target Speed", TARGET_SPEED);
        double currentSpeed = shooterController.getShooterVelocity();
        ptelemetry.addData("Current Speed", currentSpeed);
        ptelemetry.addData("Error", TARGET_SPEED - currentSpeed);
        ptelemetry.addData("Max Current", shooterController.getMaxCurrent());
        ptelemetry.addData("Current Power", shooterController.getPower());
        ptelemetry.update(telemetry);
    }
}
