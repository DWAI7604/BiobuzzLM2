package org.firstinspires.ftc.teamcode.Mechanisms.Shooter;

import com.pedropathing.ivy.Command;

import com.pedropathing.follower.Follower;

import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.VoltageSensor;

import org.firstinspires.ftc.teamcode.Utils.Utils;

public class Shooter {
    public enum Mode {
        STOPPED,
        IDLE,
        ACTIVE,
        SHOOTING
    }

    Follower follower;
    HardwareMap hardwareMap;

    Transfer transfer;
    Hood hood;
    Flywheel flywheel;
    Turret turret;
    Blocker blocker;
    VoltageSensor voltageSensor;

    Mode mode = Mode.STOPPED;

    double turretTarget;

    public Shooter(Follower f, HardwareMap h) {
        follower = f;
        hardwareMap = h;

        transfer = new Transfer(hardwareMap.get(DcMotorEx.class, "transfer"));
        hood = new Hood(hardwareMap.get(Servo.class, "hood"));
        flywheel = new Flywheel(hardwareMap.get(DcMotorEx.class, "flywheelFore"),
                hardwareMap.get(DcMotorEx.class, "flywheelRear"));
        turret = new Turret(hardwareMap.get(Servo.class, "turretRight"),
                hardwareMap.get(Servo.class, "turretLeft"));
        blocker = new Blocker(hardwareMap.get(Servo.class, "blocker"));
        voltageSensor = hardwareMap.get(VoltageSensor.class, "Control Hub");
    }

    public void setMode(Mode m) {
        mode = m;
        switch (mode) {
            case STOPPED:
                flywheel.setMode(Flywheel.Mode.STOPPED);
                transfer.setMode(Transfer.Mode.STOPPED);
                break;
            case IDLE:
                flywheel.setMode(Flywheel.Mode.IDLE);
                transfer.setMode(Transfer.Mode.IDLE);
                hood.idle();
                turret.idle();
                break;
            case ACTIVE, SHOOTING:
                Utils.syncPose(follower.pose().x(), follower.pose().y(), follower.pose().heading());
                flywheel.setMode(Flywheel.Mode.TRACKING, getFlywheelTarget());
                transfer.setMode(Transfer.Mode.ACTIVE);
                hood.setPosition(getHoodTarget());
                turret.setAngle(turretTarget);
                break;
        }
        if (mode == Mode.SHOOTING) blocker.raise();
        else blocker.lower();
    }

    // calculations
    double[] fCoefficients = {1.0,2.0,3.0}; //placeholders
    int fDegree = fCoefficients.length; //degree of polynomial fit
    public double getFlywheelTarget() {
        double targetVelocity = 0.0;
        for (int i = 0; i < fDegree; i++) {
            targetVelocity += fCoefficients[i] * Math.pow(Utils.getHiveDistance(),(i + 1));
        }
        return targetVelocity;
    }
    double[] hCoefficients = {1.0,2.0,3.0};
    int hDegree = fCoefficients.length;
    public double getHoodTarget() {
        double targetPosition = 0.0;
        for (int i = 0; i < hDegree; i++) {
            targetPosition += hCoefficients[i] * Math.pow(Utils.getHiveDistance(),(i + 1));
        }
        return targetPosition;
    }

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
                .requiring(flywheel, transfer, blocker);
        cmdIdle = Command.build()
                .setStart(idle)
                .setDone(() -> true)
                .requiring(flywheel, transfer, hood, turret, blocker);
        cmdActive = Command.build()
                .setStart(active)
                .setDone(() -> true)
                .requiring(follower, flywheel, transfer, hood, turret, blocker);
        cmdShooting = Command.build()
                .setStart(shoot)
                .setDone(() -> true)
                .requiring(follower, flywheel, transfer, hood, turret, blocker);
    }
}
