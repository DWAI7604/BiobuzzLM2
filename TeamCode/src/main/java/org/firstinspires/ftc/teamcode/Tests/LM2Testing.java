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
import org.firstinspires.ftc.teamcode.Mechanisms.Light;
import org.firstinspires.ftc.teamcode.Mechanisms.Shooter.Blocker;
import org.firstinspires.ftc.teamcode.Mechanisms.Shooter.Flywheel;
import org.firstinspires.ftc.teamcode.Mechanisms.Shooter.Hood;
import org.firstinspires.ftc.teamcode.Mechanisms.Shooter.Transfer;
import org.firstinspires.ftc.teamcode.Mechanisms.Shooter.Turret;
import org.firstinspires.ftc.teamcode.Mechanisms.Taker.Depollinator;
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

    Blocker blocker;
    Transfer transfer;
    Taker taker;
    Turret turret;
    Flywheel flywheel;
    Hood hood;
    Depollinator depollinator;
    Light light;

    double velocity;
    double hoodPosition;

    public Follower follower;

    public LM2Testing(HardwareMap hwMap, Gamepad gp1, Gamepad gp2, Telemetry tlm) {
        hardwareMap = hwMap;
        gamepad1 = gp1;
        gamepad2 = gp2;
        telemetry = tlm;

        follower = Constants.create(hardwareMap);

        blocker = new Blocker(hardwareMap.get(Servo.class, "blocker"));
        transfer = new Transfer(hardwareMap.get(DcMotorEx.class, "transfer"));
        turret = new Turret(hardwareMap.get(Servo.class, "turretRight"),
                hardwareMap.get(Servo.class, "turretLeft"));
        taker = new Taker(hardwareMap.get(DcMotorEx.class, "taker"));
        /*flywheel = new Flywheel(hardwareMap.get(Motor.class, "flywheelFore"),
                hardwareMap.get(Motor.class, "flywheelRear"));*/
        hood = new Hood(hardwareMap.get(Servo.class, "hood"));
        depollinator = new Depollinator(hardwareMap.get(Servo.class, "depollinator"));
        light = new Light(hardwareMap.get(Servo.class, "light"));

        depollinator.setMode(Depollinator.Mode.CONTROL);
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
        telemetry.addLine("--------------- Drive ---------------");
        telemetry.addLine("Drive Controls: ");
        telemetry.addLine("Field Centric Driving - Left Stick");
        telemetry.addLine("Robot Centric Turning - Right Stick");
        telemetry.addLine("Reset Odometry - Start");
        telemetry.addLine("(Odometry Reset Position is at (24,24) facing 90 degrees)");
        telemetry.addData("X ", x);
        telemetry.addData("Y ", y);
        telemetry.addData("Heading", Math.toDegrees(heading));
    }

    public void handleBlocker() {
        if (gamepad1.dpadUpWasPressed()) {
            blocker.getServo().increment(1);
        } else if (gamepad1.dpadDownWasPressed()) {
            blocker.getServo().increment(-1);
        } else if (gamepad1.xWasPressed()) { //down
            blocker.getServo().setPosition(0);
        } else if (gamepad1.bWasPressed()) { //up
            blocker.getServo().setPosition(1);
        }

        telemetry.addLine("--------------- Blocker ---------------");
        telemetry.addData("Blocker Position: ", blocker.getServo().getPosition());
    }

    public void turretPosition() {
        if (gamepad1.dpadRightWasPressed()) {
            turret.increment(-1);
        } else if (gamepad1.dpadLeftWasPressed()) {
            turret.increment(1);
        } else if (gamepad1.xWasPressed()) {
            turret.setPosition(0.001);
        } else if (gamepad1.bWasPressed()) {
            turret.setPosition(1);
        } else if (gamepad1.aWasPressed()) {
            turret.setPosition(0.455);
        }

        telemetry.addLine("--------------- Turret ---------------");
        telemetry.addData("Turret Position: ", turret.getPosition());
        telemetry.addData("Turret Angle", turret.getPositionToAngle(turret.getPosition()));
    }

    //transfer
    public void transfer() {
        if (gamepad1.right_trigger > 0.7) {
            transfer.setMode(Transfer.Mode.IDLE);
        } else if (gamepad1.left_trigger > 0.7) {
            transfer.setMode(Transfer.Mode.ACTIVE);
        } else {
            transfer.setMode(Transfer.Mode.STOPPED);
        }
        transfer.update();

        telemetry.addLine("--------------- Transfer ---------------");
        telemetry.addData("Transfer Velocity: ", transfer.motor().getVelocity());
        telemetry.addData("Transfer Power: ", transfer.motor().getPower());
        telemetry.addData("Error: ", transfer.motor().getError());
        telemetry.addData("Target Velocity: ", transfer.motor().getTargetVelocity());
    }

    public void taker() {
        if (gamepad1.rightBumperWasPressed()) {
            taker.setMode(Taker.Mode.IN);
        } else if (gamepad1.leftBumperWasPressed()) {
            taker.setMode(Taker.Mode.OUT);
        } else if (gamepad1.yWasPressed()) {
            taker.setMode(Taker.Mode.NULL);
        }
        taker.update();

        telemetry.addLine("--------------- Taker ---------------");
        telemetry.addData("Taker Velocity: ", taker.getTaker().getVelocity());
        telemetry.addData("Taker Power:", taker.getTaker().velocityToPower(taker.getTaker().getVelocity()));
        telemetry.addData("Error: ", taker.getTaker().getError());
    }

    //shooter

    public void shooter() {
        if (gamepad1.rightBumperWasPressed()) {
            //flywheel.setPosition(HwMotor.Type.VELOCITY, flywheel.getTargetVelocity() + 10);
        } else if (gamepad1.leftBumperWasPressed()) {
            //flywheel.setPosition(HwMotor.Type.VELOCITY, flywheel.getTargetVelocity() - 10);
        }

        if (gamepad1.rightTriggerWasPressed()) {
            hood.setPosition(hood.getServo().getPosition() + 0.05);
        } else if (gamepad1.leftTriggerWasPressed()) {
            hood.setPosition(hood.getServo().getPosition() - 0.05);
        }

        telemetry.addLine("--------------- Shooter ---------------");
        telemetry.addData("Hood Position: ", hood.getServo().getPosition());
        //telemetry.addData("Flywheel Velocity: ", flywheel.getVelocity());
        //telemetry.addData("Hood Position: ", hood.getPosition());
    }

    public void depollinator() {

        if (gamepad1.dpadUpWasPressed()) {
            depollinator.getServo().increment(1);
        } else if (gamepad1.dpadDownWasPressed()) {
            depollinator.getServo().increment(-1);
        } else if (gamepad1.dpadLeftWasPressed()) {
            depollinator.getServo().increment(10);
        } else if (gamepad1.dpadRightWasPressed()) {
            depollinator.getServo().increment(-10);
        } else if (gamepad1.xWasPressed()) { //up
            depollinator.getServo().setPosition(0);
        } else if (gamepad1.bWasPressed()) { //down
            depollinator.getServo().setPosition(1);
        }

        telemetry.addLine("--------------- Depollinator ---------------");
        telemetry.addData("Depollinator Position: ", depollinator.getServo().getPosition());
    }

    public void leftStickTurret(){
        double rx = gamepad1.right_stick_x;
        double ry = gamepad1.right_stick_y;
        double angle = Math.toDegrees(Math.atan2(rx, ry));
        if (angle >= 180){
            angle = -360 + angle;
        };
        turret.setAngle(angle);

        telemetry.addLine("--------------- Turret ---------------");
        telemetry.addData("Turret Position: ", turret.getPosition());
        telemetry.addData("Turret Angle", turret.getPositionToAngle(turret.getPosition()));
        telemetry.addData("Joystick Angle", angle);
    }

    public void light() {
        double rx = gamepad1.right_stick_x;
        double ry = gamepad1.right_stick_y;
        double angle = Math.toDegrees(Math.atan2(rx, ry));

        double colour = Math.abs(angle) / 180;
        light.setColour(colour);
    }
}
