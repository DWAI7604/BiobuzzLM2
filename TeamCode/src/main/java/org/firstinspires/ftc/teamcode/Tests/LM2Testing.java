package org.firstinspires.ftc.teamcode.Tests;

import com.pedropathing.drivetrain.DrivePowers;
import com.pedropathing.follower.Follower;
import com.pedropathing.follower.ManualDrive;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.Mechanisms.Shooter.Flywheel;
import org.firstinspires.ftc.teamcode.Mechanisms.Shooter.Hood;
import org.firstinspires.ftc.teamcode.Mechanisms.Shooter.Transfer;
import org.firstinspires.ftc.teamcode.Mechanisms.Shooter.Turret;
import org.firstinspires.ftc.teamcode.Mechanisms.Taker.Taker;
import org.firstinspires.ftc.teamcode.Utils.Hardware.HwMotor;
import org.firstinspires.ftc.teamcode.Utils.Hardware.HwServo;
import org.firstinspires.ftc.teamcode.pedro.Constants;

public class LM2Testing {
    // Miscellaneous
    HardwareMap hardwareMap;
    Gamepad gamepad1;
    Gamepad gamepad2;
    Telemetry telemetry;

    HwServo blocker;
    HwMotor transfer;
    Transfer transferController;
    HwMotor taker;
    Taker takerController;
    Turret turret;
    Flywheel flywheel;
    HwServo hood;

    double velocity;
    double hoodPosition;

    public Follower follower;

    public LM2Testing(HardwareMap hwMap, Gamepad gp1, Gamepad gp2, Telemetry tlm) {
        // Passed Objects
        hardwareMap = hwMap;
        gamepad1 = gp1;
        gamepad2 = gp2;
        telemetry = tlm;
        // Configurations
        follower = Constants.create(hardwareMap);
        blocker = new HwServo(hardwareMap.get(Servo.class, "blocker"));
        transfer = new HwMotor(hardwareMap.get(DcMotorEx.class, "transfer"));
        transferController = new Transfer(hardwareMap.get(DcMotorEx.class, "transfer"));
        turret = new Turret (hardwareMap.get(Servo.class, "turretRight"),
                hardwareMap.get(Servo.class, "turretLeft"));
        taker = new HwMotor(hardwareMap.get(DcMotorEx.class, "taker"));
        takerController = new Taker(gp1,hardwareMap.get(DcMotorEx.class, "taker"),tlm);
        /*flywheel = new Flywheel(hardwareMap.get(Motor.class, "flywheelFore"),
                hardwareMap.get(Motor.class, "flywheelRear"));*/
        hood = new HwServo(hardwareMap.get(Servo.class, "hood"));

        //flywheel.setDirections(DcMotorSimple.Direction.FORWARD, DcMotorSimple.Direction.REVERSE);

        blocker.setRange(0.0,1.0);
        blocker.setPosition(0.5);

        velocity = 2000.0;
        hoodPosition = 0.5;

        transfer.setControlMode(HwMotor.ControlMode.RUN_WITH_CONTROL);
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

    //blocker
    double turretPosition = 0.5;
    public void testBlockerPosition() {
        if (gamepad1.dpadUpWasPressed()) {
            blocker.increment(1);
        } else if (gamepad1.dpadDownWasPressed()) {
            blocker.increment(-1);
        }

        telemetry.addData("Servo Position: ", blocker.getPosition());
    }

    public void testTurretPosition() {
        if (gamepad1.dpadRightWasPressed()) {
            turret.increment(-1);
        } else if (gamepad1.dpadLeftWasPressed()) {
            turret.increment(1);
        } else if (gamepad1.xWasPressed()) {
            turret.setPosition(0.001);
        } else if (gamepad1.bWasPressed()) {
            turret.setPosition(1);
        } else if (gamepad1.aWasPressed()) {
            turret.setPosition(0.5);
        }

        telemetry.addData("Turret Position: ", turret.getPosition());
    }

    //transfer
    public void testTransfer() {
        if (gamepad1.right_trigger_pressed) {
            transferController.idle();
        } else if (gamepad1.left_trigger_pressed) {
            transferController.active();
        } else {
            transfer.stop();
        }
    }

    public void testTaker() {
        if (gamepad1.rightBumperWasPressed()) {
            takerController.intake();
        } else if (gamepad1.leftBumperWasPressed()) {
            takerController.outtake();
        } else if (gamepad1.yWasPressed()) {
            takerController.nulltake();
        }
    }

    //shooter

    public void testShooter() {
        if (gamepad1.rightBumperWasPressed()) {
            velocity += 10;
        } else if (gamepad1.leftBumperWasPressed()) {
            velocity -= 10;
        }

        if (gamepad1.rightTriggerWasPressed()) {
            hood.setPosition(hood.getPosition() + 0.05);
        } else if (gamepad1.leftTriggerWasPressed()) {
            hood.setPosition(hood.getPosition() - 0.05);
        }

        flywheel.setPosition(HwMotor.Type.VELOCITY, velocity);

        telemetry.addData("Flywheel Velocity: ", velocity);
        telemetry.addData("Hood Position: ", hood.getPosition());
    }
}
