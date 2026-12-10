package org.firstinspires.ftc.teamcode.main;

import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.teamcode.robot.IntakeController;
import org.firstinspires.ftc.teamcode.robot.ShooterController;
import org.firstinspires.ftc.teamcode.robot.SynchronousServos;
//import org.firstinspires.ftc.teamcode.robot.ShooterController;


@TeleOp(name = "TeleOpMain", group = "Robot")
public class TeleOpMain extends OpMode {
    // This declares the four motors needed
    DcMotor frontLeftDrive, frontRightDrive, backLeftDrive, backRightDrive;
    //DcMotor shooterLeft, shooterRight, intake; // add back intake, shooterLeft, shooterRight here for reg DcMotor usage rather than custom function
    GoBildaPinpointDriver odometry;
    Servo dozer;
    CRServo sweeperLeft, sweeperRight;

    IntakeController intakeController;
    ShooterController shooterController;

    boolean leftBumperPressed = false;

    boolean shooting = false;



    public void init() {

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

        //shooterLeft = hardwareMap.get(DcMotor.class, "SHTRL");
        //shooterRight = hardwareMap.get(DcMotor.class, "SHTRR");


        intakeController = new IntakeController(hardwareMap);
        shooterController = new ShooterController(hardwareMap);


        sweeperLeft = hardwareMap.crservo.get("swprl");
        sweeperRight = hardwareMap.crservo.get("swprr");
        dozer = hardwareMap.servo.get("dozer");


        //intake = hardwareMap.get(DcMotor.class, "INTAKE");
        dozer.setPosition(0.06);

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

    }

    @Override
    public void loop() {
        /*telemetry.addLine("Press down on /\\ to reset Yaw");
        telemetry.addLine("Hold left bumper to drive in robot relative");
        telemetry.addLine("The left joystick sets the robot direction");
        telemetry.addLine("Moving the right joystick left and right turns the robot");*/
        //Pose2D pos = odometry.getPosition();
        /*telemetry.addData("X: " , pos.getX(DistanceUnit.CM));
        telemetry.addData("Y: " , pos.getY(DistanceUnit.CM));*/

        telemetry.addData("Dozer: ", dozer.getPosition());
        telemetry.addData("Sweeper Power", sweeperLeft.getPower());
        telemetry.update();

        // If you press the A button, then you reset the Yaw to be zero from the way
        // the robot is currently pointing

        // If you press the left bumper, you get a drive from the point of view of the robot
        // (much like driving an RC vehicle)
        drive(-gamepad1.left_stick_y, gamepad1.left_stick_x, gamepad1.right_stick_x);
        //driveFieldRelative(-gamepad1.left_stick_y, gamepad1.left_stick_x, gamepad1.right_stick_x);
        /*if (gamepad1.right_bumper) { //dozer code
            dozer.setPosition(1);
        }
        else {
            dozer.setPosition(0);
        }*/

        if (gamepad1.right_trigger >= 0.1) { //intake
            intakeController.update(true, gamepad1.right_trigger);

            //intake.setPower(gamepad1.left_trigger);



        }
        else if (gamepad1.left_trigger >= 0.1) {
            intakeController.update(true, -gamepad1.left_trigger);

            //intake.setPower(-gamepad1.right_trigger);
        }
        else {
            intakeController.update(false, 0);
            //intake.setPower(0);
        }

        double shooterSpeed = 1700*0.83;
        /*
        if (gamepad1.left_bumper) { //shooter

            shooterController.setShooterVelocity(shooterSpeed);
            //shooter code
            //shooterLeft.setPower(-shooterSpeed);
            //shooterRight.setPower(shooterSpeed);

        }

        else if (gamepad1.b) { //shooter backwards

            shooterController.setShooterVelocity(-shooterSpeed);

            //shooterLeft.setPower(-shooterSpeed);
            //shooterRight.setPower(shooterSpeed);

        }

        else {

            shooterController.setShooterVelocity(0);
            //shooterLeft.setPower(0);
            //shooterRight.setPower(0);

        }
        */

        //new toggle shooting

        if(gamepad1.left_bumper && !leftBumperPressed){
            leftBumperPressed = true;
            shooting = !shooting;
        }else if(!gamepad1.left_bumper && leftBumperPressed){
            leftBumperPressed = false;
        }
        if(shooting){
            shooterController.setShooterVelocity(shooterSpeed);
        }else shooterController.setShooterVelocity(0);


        if (gamepad1.right_bumper) { //sweeper intake
            sweeperLeft.setDirection(DcMotorSimple.Direction.FORWARD);
            sweeperRight.setDirection(DcMotorSimple.Direction.REVERSE);

            sweeperLeft.setPower(1);
            sweeperRight.setPower(1);

        }

        else if (gamepad1.a) { //sweeper intake backwards
            sweeperLeft.setDirection(DcMotorSimple.Direction.REVERSE);
            sweeperRight.setDirection(DcMotorSimple.Direction.FORWARD);

            sweeperLeft.setPower(1);
            sweeperRight.setPower(1);

        }

        else {

            sweeperLeft.setPower(0);
            sweeperRight.setPower(0);
        }


        if (gamepad1.x) {

            odometry.resetPosAndIMU();

        }

        if (gamepad1.dpad_down) {
            dozer.setPosition(0.0124);
        }
        else if (gamepad1.dpad_up) {
            dozer.setPosition(0.7);
        }
        else if (gamepad1.dpad_right) {
            dozer.setPosition(0.23);
        }
        else if (gamepad1.dpad_left) {
            dozer.setPosition(0.1);
        }






/*


        if (gamepad1.touchpad_finger_1_y > 0 && gamepad1.touchpad_finger_1_x > 0) {
            telemetry.addLine("Auto Shoot");
        }

        if (gamepad1.touchpad_finger_1_y > 0 && gamepad1.touchpad_finger_1_x < 0) {
            telemetry.addLine("Auto Load");
        }
*/




    }


    //DRIVETRAIN METHODS




    // This routine drives the robot field relative
    /*private void driveFieldRelative(double forward, double right, double rotate) {
        // First, convert direction being asked to drive to polar coordinates
        double theta = Math.atan2(forward, right);
        double r = Math.hypot(right, forward);

        // Second, rotate angle by the angle the robot is pointing
        theta = AngleUnit.normalizeRadians(theta - odometry.getHeading(AngleUnit.RADIANS));

        // Third, convert back to cartesian
        double newForward = r * Math.sin(theta);
        double newRight = r * Math.cos(theta);

        // Finally, call the drive method with robot relative forward and right amounts
        drive(newForward, newRight, rotate);
    }*/

    // Thanks to FTC16072 for sharing this code!!
    public void drive(double forward, double right, double rotate) {
        // This calculates the power needed for each wheel based on the amount of forward,
        // strafe right, and rotate
        double frontLeftPower = forward + right + rotate;
        double frontRightPower = forward - right - rotate;
        double backRightPower = forward + right - rotate;
        double backLeftPower = forward - right + rotate;

        double maxPower = 1.0;
        double maxSpeed = 1.0;  // make this slower for outreaches

        // This is needed to make sure we don't pass > 1.0 to any wheel
        // It allows us to keep all of the motors in proportion to what they should
        // be and not get clipped
        maxPower = Math.max(maxPower, Math.abs(frontLeftPower));
        maxPower = Math.max(maxPower, Math.abs(frontRightPower));
        maxPower = Math.max(maxPower, Math.abs(backRightPower));
        maxPower = Math.max(maxPower, Math.abs(backLeftPower));

        // We multiply by maxSpeed so that it can be set lower for outreaches
        // When a young child is driving the robot, we may not want to allow full
        // speed.
        frontLeftDrive.setPower(maxSpeed * (frontLeftPower / maxPower));
        frontRightDrive.setPower(maxSpeed * (frontRightPower / maxPower));
        backLeftDrive.setPower(maxSpeed * (backLeftPower / maxPower));
        backRightDrive.setPower(maxSpeed * (backRightPower / maxPower));
    }
}
