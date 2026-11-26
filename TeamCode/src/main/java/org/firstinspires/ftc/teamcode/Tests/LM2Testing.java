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

    HwServo blocker;
    HwMotor transfer;
    Transfer transferController;
    Taker taker;
    Turret turret;
    Flywheel flywheel;
    Hood hood;
    Depollinator depollinator;
    Servo light;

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
        taker = new Taker(hardwareMap.get(DcMotorEx.class, "taker"));
        /*flywheel = new Flywheel(hardwareMap.get(Motor.class, "flywheelFore"),
                hardwareMap.get(Motor.class, "flywheelRear"));*/
        hood = new HwServo(hardwareMap.get(Servo.class, "hood"));
        depollinator = new HwServo(hardwareMap.get(Servo.class, "depollinator"));
        light = hardwareMap.get(Servo.class, "light");

        //flywheel.setDirections(DcMotorSimple.Direction.FORWARD, DcMotorSimple.Direction.REVERSE);

        depollinator.setRange(0.48,0.88);
        //depollinator.setPosition(0.5);

        blocker.setRange(0.34,0.52);
        //blocker.setPosition(0.5);

        velocity = 2000.0;
        hoodPosition = 0.5;

        transfer.setControlMode(HwMotor.ControlMode.RUN_WITH_CONTROL);

        turret.setRange(0.09,1.0);
        turret.setPosition(0.455);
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

    //blocker
    double turretPosition = 0.5;
    public void blockerPosition() {
        if (gamepad1.dpadUpWasPressed()) {
            blocker.increment(1);
        } else if (gamepad1.dpadDownWasPressed()) {
            blocker.increment(-1);
        } else if (gamepad1.xWasPressed()) { //down
            blocker.setPosition(0);
        } else if (gamepad1.bWasPressed()) { //up
            blocker.setPosition(1);
        }

        telemetry.addLine("--------------- Blocker ---------------");
        telemetry.addData("Blocker Position: ", blocker.getPosition());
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
        if (gamepad1.right_trigger_pressed) {
            transferController.setMode(Transfer.Mode.IDLE);
        } else if (gamepad1.left_trigger_pressed) {
            transferController.setMode(Transfer.Mode.ACTIVE);
        } else {
            transfer.stop();
        }

        telemetry.addLine("--------------- Transfer ---------------");
        telemetry.addData("Transfer Velocity: ", transfer.getVelocity());
        telemetry.addData("Transfer Power:", transfer.velocityToPower(transfer.getVelocity()));
        telemetry.addData("Error: ", transfer.getError());
    }

    public void taker() {
        if (gamepad1.rightBumperWasPressed()) {
            taker.take(Taker.Mode.IN);
        } else if (gamepad1.leftBumperWasPressed()) {
            taker.take(Taker.Mode.OUT);
        } else if (gamepad1.yWasPressed()) {
            taker.take(Taker.Mode.NULL);
        }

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
            hood.setPosition(hood.getPosition() + 0.05);
        } else if (gamepad1.leftTriggerWasPressed()) {
            hood.setPosition(hood.getPosition() - 0.05);
        }

        telemetry.addLine("--------------- Shooter ---------------");
        telemetry.addData("Hood Position: ", hood.getPosition());
        //telemetry.addData("Flywheel Velocity: ", flywheel.getVelocity());
        //telemetry.addData("Hood Position: ", hood.getPosition());
    }

    public void depollinator() {
        if (gamepad1.dpadUpWasPressed()) {
            depollinator.increment(1);
        } else if (gamepad1.dpadDownWasPressed()) {
            depollinator.increment(-1);
        } else if (gamepad1.dpadLeftWasPressed()) {
            depollinator.increment(10);
        } else if (gamepad1.dpadRightWasPressed()) {
            depollinator.increment(-10);
        } else if (gamepad1.xWasPressed()) { //up
            depollinator.setPosition(0);
        } else if (gamepad1.bWasPressed()) { //down
            depollinator.setPosition(1);
        }

        telemetry.addLine("--------------- Depollinator ---------------");
        telemetry.addData("Depollinator Position: ", depollinator.getPosition());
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
        light.setPosition(colour);
    }
}
