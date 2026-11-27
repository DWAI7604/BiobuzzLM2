package org.firstinspires.ftc.teamcode.Mechanisms.Shooter;

import com.pedropathing.ivy.Command;

import com.pedropathing.follower.Follower;

import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.VoltageSensor;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.Utils.Utils;

public class Shooter {
    public enum Mode {
        STOPPED,
        IDLE,
        ACTIVE,
        SHOOTING
    }

    Follower follower;
    Telemetry telemetry;

    Transfer transfer;
    Hood hood;
    Flywheel flywheel;
    Turret turret;
    Blocker blocker;
    VoltageSensor voltageSensor;

    Mode mode = Mode.STOPPED;

    public Shooter(Follower fwr, HardwareMap hardwareMap, Telemetry tlm) {
        follower = fwr;
        telemetry = tlm;

        transfer = new Transfer(hardwareMap.get(DcMotorEx.class, "transfer"));
        hood = new Hood(hardwareMap.get(Servo.class, "hood"));
        flywheel = new Flywheel(hardwareMap.get(DcMotorEx.class, "flywheelFore"),
                hardwareMap.get(DcMotorEx.class, "flywheelRear"));
        turret = new Turret(hardwareMap.get(Servo.class, "turretRight"),
                hardwareMap.get(Servo.class, "turretLeft"));
        blocker = new Blocker(hardwareMap.get(Servo.class, "blocker"));
        voltageSensor = hardwareMap.get(VoltageSensor.class, "Control Hub");
    }

    public void update() {
        switch (mode) {
            case STOPPED:
                flywheel.setMode(Flywheel.Mode.STOPPED);
                flywheel.update();
                transfer.setMode(Transfer.Mode.STOPPED);
                transfer.update();
                break;

            case IDLE:
                flywheel.setMode(Flywheel.Mode.IDLE);
                flywheel.update();
                transfer.setMode(Transfer.Mode.IDLE);
                transfer.update();
                hood.idle();
                turret.idle();
                break;

            case ACTIVE, SHOOTING:
                Utils.syncPose(follower.pose().x(), follower.pose().y(), follower.pose().heading());
                Utils.updateAimpoint();
                flywheel.setTargetVelocity(Utils.getFlywheelTarget());
                flywheel.setMode(Flywheel.Mode.TRACKING);
                flywheel.update();
                transfer.setMode(Transfer.Mode.ACTIVE);
                transfer.update();
                hood.setPosition(Utils.getHoodTarget());
                turret.setAngle(Utils.getHiveAngle());
                break;
        }
        switch (mode) {
            case SHOOTING -> blocker.raise();
            default -> blocker.lower();
        }

    }
    public void setMode(Mode m) {mode = m;}

    Runnable stop = () -> setMode(Mode.STOPPED);
    Runnable idle = () -> setMode(Mode.IDLE);
    Runnable active = () -> setMode(Mode.ACTIVE);
    Runnable shoot = () -> setMode(Mode.SHOOTING);

    public Command cmdStop;
    public Command cmdIdle;
    public Command cmdActive;
    public Command cmdShooting;

    public void Commands() {
        cmdStop = Command.build()
                .setStart(stop)
                .setDone(() -> true)
                .requiring(flywheel.getMotors()[0], flywheel.getMotors()[1], transfer.getMotor().getMotor(), blocker.getServo().getServo());
        cmdIdle = Command.build()
                .setStart(idle)
                .setDone(() -> true)
                .requiring(flywheel.getMotors()[0], flywheel.getMotors()[1], transfer.getMotor().getMotor(), hood.getServo().getServo(), turret.getServos()[0], turret.getServos()[1], blocker.getServo().getServo());
        cmdActive = Command.build()
                .setStart(active)
                .setDone(() -> true)
                .requiring(flywheel.getMotors()[0], flywheel.getMotors()[1], transfer.getMotor().getMotor(), hood.getServo().getServo(), turret.getServos()[0], turret.getServos()[1], blocker.getServo().getServo());
        cmdShooting = Command.build()
                .setStart(shoot)
                .setDone(() -> true)
                .requiring(flywheel.getMotors()[0], flywheel.getMotors()[1], transfer.getMotor().getMotor(), hood.getServo().getServo(), turret.getServos()[0], turret.getServos()[1], blocker.getServo().getServo());
    }
}
