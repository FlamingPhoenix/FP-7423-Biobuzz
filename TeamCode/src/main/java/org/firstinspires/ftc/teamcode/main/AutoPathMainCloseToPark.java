package org.firstinspires.ftc.teamcode.main;

import com.pedropathing.api.Paths;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Servo;


import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.robot.IntakeController;
import org.firstinspires.ftc.teamcode.robot.ShooterController;


/////////////////// paste code below from visualizer and remove imports

@Autonomous(name = "AutoPathMainCloseToPark", group = "Autonomous")
public class AutoPathMainCloseToPark extends LinearOpMode {

    // Motor

    /*DcMotor frontLeftDrive, frontRightDrive, backLeftDrive, backRightDrive;
    DcMotor shooterLeft, shooterRight, sweeperLeft, sweeperRight, intake;
    GoBildaPinpointDriver odometry;*/
    DcMotor frontLeftDrive, frontRightDrive, backLeftDrive, backRightDrive;
    DcMotor shooterLeft, shooterRight, intake; // add back intake, shooterLeft, shooterRight here for reg DcMotor usage rather than custom function
    GoBildaPinpointDriver odometry;

    Servo dozer;
    CRServo sweeperLeft, sweeperRight;

    //Auto Poses
    private Follower follower;

    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(33.5595, 131.506, 270);
    private final Pose cR1 = poseFactory.of(16.8533, 115.2919, 270);
    private final Pose cR1Control1 = poseFactory.of(33.3383, 96.6092, 0);


    double dozerLowPosition = 0.27;
    double shooterSpeed = 1700*0.83;


    // Autonomous routine
    public Command autoRoutine() {
        return sequential(
                follow(follower, cR1())


        );
    }


    IntakeController intakeController;
    ShooterController shooterController;

    @Override
    public void runOpMode() throws InterruptedException {
        //drivetrain motor init
        frontLeftDrive = hardwareMap.get(DcMotor.class, "fl");
        frontRightDrive = hardwareMap.get(DcMotor.class, "fr");
        backLeftDrive = hardwareMap.get(DcMotor.class, "bl");
        backRightDrive = hardwareMap.get(DcMotor.class, "br");

        backLeftDrive.setDirection(DcMotor.Direction.REVERSE);
        frontLeftDrive.setDirection(DcMotor.Direction.REVERSE);

        // This uses RUN_USING_ENCODER to be more accurate.
        frontLeftDrive.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        frontRightDrive.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        backLeftDrive.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        backRightDrive.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        //all other motors init

        sweeperLeft = hardwareMap.crservo.get("swprl");
        sweeperRight = hardwareMap.crservo.get("swprr");
        dozer = hardwareMap.servo.get("dozer");

        intakeController = new IntakeController(hardwareMap);
        shooterController = new ShooterController(hardwareMap);


        //initialization

        //intakeController.update(true, 1);

        //orientation of our robot

        odometry = hardwareMap.get(GoBildaPinpointDriver.class, "pinpoint");
        RevHubOrientationOnRobot.LogoFacingDirection logoDirection =
                RevHubOrientationOnRobot.LogoFacingDirection.UP;
        RevHubOrientationOnRobot.UsbFacingDirection usbDirection =
                RevHubOrientationOnRobot.UsbFacingDirection.FORWARD;

        RevHubOrientationOnRobot orientationOnRobot = new
                RevHubOrientationOnRobot(logoDirection, usbDirection);
        odometry.initialize();

        odometry.setOffsets(-84.0d,-12.0d, DistanceUnit.CM);
        odometry.setEncoderResolution(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);
        odometry.setEncoderDirections(GoBildaPinpointDriver.EncoderDirection.FORWARD, GoBildaPinpointDriver.EncoderDirection.FORWARD);

        odometry.resetPosAndIMU();

        //
        Scheduler.reset();
        follower = Constants.create(hardwareMap);
        follower.setPose(start);
        follower.update();


        sweeperLeft.setDirection(DcMotorSimple.Direction.FORWARD);
        sweeperRight.setDirection(DcMotorSimple.Direction.REVERSE);


        waitForStart();

        shooterController.setShooterVelocity(1700*0.83);
        dozer.setPosition(dozerLowPosition);
        //waitMs(1000*5);
        Thread.sleep(1000*(15));

        intakeController.update(true, 1);
        sweeperLeft.setPower(1);
        sweeperRight.setPower(1);
        Thread.sleep(1000*7);
        schedule(autoRoutine());

        while (opModeIsActive()) {
            follower.update();
            Scheduler.execute();

            telemetry.addData("x", follower.pose().x());
            telemetry.addData("y", follower.pose().y());
            telemetry.addData("heading", follower.pose().heading());
            telemetry.addData("shooter speed: ", shooterController.getShooterVelocity());




            if (follower.currentPath() != null) {
                telemetry.addData("Current path distance remaining", follower.distanceToEndpoint());
                telemetry.addData("Path number", follower.pathIndex());
            }


            telemetry.update();
        }
    }





    public Path cR1() {
        return Paths.curve(start, cR1Control1, cR1).linear(start, cR1);
    }

    // the following 2 methods are old, use as backup if the runIntake method doesn't work
    public void intakeBall (){
        intakeController.update(true, 1);

        sweeperLeft.setPower(1);
        sweeperRight.setPower(1);

    }

    public void stopIntakeBall (){
        intakeController.update(false, 0);

        sweeperLeft.setPower(0);
        sweeperRight.setPower(0);

    }


    private Command runIntake() {
        return Command.build()
                .setStart(() -> {
                    dozer.setPosition(dozerLowPosition);
                    intakeController.update(true, 1);
                    sweeperLeft.setPower(1);
                    sweeperRight.setPower(1);
                })
                .setDone(() -> false);
    }

    private Command waitUntilShooterRev() {
        return Command.build()
                .setStart(() -> {
//                    while (shooterController.getShooterVelocity() >= (shooterSpeed - 50)); {
//                    }
                    telemetry.addLine("Hello");
                })
                .setDone(() -> false);
    }

}
