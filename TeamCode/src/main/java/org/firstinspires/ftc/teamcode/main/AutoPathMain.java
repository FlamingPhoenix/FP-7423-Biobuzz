package org.firstinspires.ftc.teamcode.main;

import static com.pedropathing.api.Paths.*;

import com.pedropathing.api.Paths;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;


import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

import com.pedropathing.paths.interpolator.Interpolator;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.robot.IntakeController;
import org.firstinspires.ftc.teamcode.robot.ShooterController;

import java.util.ArrayList;


/////////////////// paste code below from visualizer and remove imports

@Autonomous(name = "AutoPathMain", group = "Autonomous")
public class AutoPathMain extends LinearOpMode {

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

    private final Pose start = poseFactory.of(55.8338, 8.8311, 90);
    private final Pose path1 = poseFactory.of(33, 25.12, 35);
    private final Pose path1Segment1Start = poseFactory.of(33, 25.12, 0);
    private final Pose path1Segment1End = poseFactory.of(33, 25.12, 35);


    private ElapsedTime runtime = new ElapsedTime();

    //times
    private ArrayList<Integer> timeList = new ArrayList<Integer>();

    // Autonomous routine
    public Command autoRoutine() {
        return sequential(
                follow(follower, path1()),
                waitMs(1000),
                runIntake()

        );
    }


    IntakeController intakeController;
    ShooterController shooterController;

    @Override
    public void runOpMode() {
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
        shooterController.setShooterVelocity(1700*0.83);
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
        shooterController.setShooterVelocity(1700*0.83);

        waitForStart();
        schedule(autoRoutine());

        while (opModeIsActive()) {
            follower.update();
            Scheduler.execute();

            telemetry.addData("x", follower.pose().x());
            telemetry.addData("y", follower.pose().y());
            telemetry.addData("heading", follower.pose().heading());

            if (follower.currentPath() != null) {
                telemetry.addData("Current path distance remaining", follower.distanceToEndpoint());
                telemetry.addData("Path number", follower.pathIndex());
            }

            telemetry.update();
        }
    }





    public Path path1() {
        return Paths.line(start, path1).heading(Interpolator.piecewise().until(1, Interpolator.linear(path1Segment1Start, path1Segment1End)));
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
        Command.build()
                .setStart(() -> {
                    intakeController.update(true, 1);
                    sweeperLeft.setPower(1);
                    sweeperRight.setPower(1);
                })
                .setDone(() -> false);
        return Command
                .build();
    }

}
