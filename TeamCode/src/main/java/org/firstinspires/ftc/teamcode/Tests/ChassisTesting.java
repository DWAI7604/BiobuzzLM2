package org.firstinspires.ftc.teamcode.Tests;

import com.pedropathing.drivetrain.DrivePowers;
import com.pedropathing.follower.Follower;
import com.pedropathing.follower.ManualDrive;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.Mechanisms.Shooter.Transfer;
import org.firstinspires.ftc.teamcode.Mechanisms.Shooter.Turret;
import org.firstinspires.ftc.teamcode.Mechanisms.Taker.Taker;
import org.firstinspires.ftc.teamcode.pedro.Constants;

public class ChassisTesting {
    // Miscellaneous
    HardwareMap hardwareMap;
    Gamepad gamepad1;
    Gamepad gamepad2;
    Telemetry telemetry;

    Servo servo;
    Transfer transfer;
    Taker taker;
    Turret turret;

    public Follower follower;

    public ChassisTesting(HardwareMap hwMap, Gamepad gp1, Gamepad gp2, Telemetry tlm) {
        // Passed Objects
        hardwareMap = hwMap;
        gamepad1 = gp1;
        gamepad2 = gp2;
        telemetry = tlm;
        // Configurations
        follower = Constants.create(hardwareMap);
        servo = hardwareMap.get(Servo.class, "servo");
        transfer = new Transfer(hardwareMap.get(DcMotorEx.class, "transfer"));
        turret = new Turret (hardwareMap.get(Servo.class, "turretRight"),
                hardwareMap.get(Servo.class, "turretLeft"));
        taker = new Taker(gp1,hardwareMap.get(DcMotorEx.class, "taker"),tlm);

        servo.scaleRange(0,1);
    }

    // Drive
    public double l = 7.75;
    public double w = 7.75;
    double x;
    double y;
    double heading;
    public Pose odometryResetPose = new Pose(24 + l,w,0);

    public void positionUpdate() {
        x = follower.pose().x();
        y = follower.pose().y();
        heading = follower.pose().heading();
    }
    public void odometryResetControl() {
        if (gamepad1.startWasPressed()) {
            follower.setPose(odometryResetPose);
            follower.hold(odometryResetPose);
        }
    }
    public void driveControl() {
        positionUpdate();
        DrivePowers powers = ManualDrive.fieldCentric(
                -gamepad1.left_stick_y,
                -gamepad1.left_stick_x,
                -gamepad1.right_stick_x,
                heading
        );
        ManualDrive.driveOrHold(follower, powers);
        follower.update();
    }
    public void driveTelemetry() {
        telemetry.addLine("Drive Controls: ");
        telemetry.addLine("Field Centric Driving - Left Stick");
        telemetry.addLine("Robot Centric Turning - Right Stick");
        telemetry.addLine("Reset Odometry - Start");
        telemetry.addLine("(Odometry Reset Position is at (24,24) facing 90 degrees)");
        telemetry.addData("X ", x);
        telemetry.addData("Y ", y);
        telemetry.addData("Heading", Math.toDegrees(heading));
        telemetry.addLine("==========================================");
    }

    //servo
    double position = 0.5;
    double turretPosition = 0.5;
    public void testServoPosition() {
        if (gamepad1.dpadUpWasPressed()) {
            position += 0.05;
        } else if (gamepad1.dpadDownWasPressed()) {
            position -= 0.05;
        }
        servo.setPosition(position);
    }

    public void testTurretPosition() {

    }

    //transfer
    public void testTransfer() {
        if (gamepad1.right_trigger_pressed) {
            transfer.idle();
        } else if (gamepad1.left_trigger_pressed) {
            transfer.active();
        } else {
            transfer.stop();
        }
    }

    public void testTaker() {
        if (gamepad1.rightBumperWasPressed()) {
            taker.intake();
        } else if (gamepad1.leftBumperWasPressed()) {
            taker.outtake();
        } else if (gamepad1.yWasPressed()) {
            taker.nulltake();
        }
    }
}
