package org.firstinspires.ftc.teamcode.Mechanisms.Shooter;

import static com.pedropathing.ivy.commands.Commands.instant;

import com.pedropathing.ivy.Command;

import com.pedropathing.follower.Follower;

import com.pedropathing.utils.Timer;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.VoltageSensor;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.Utils.Hardware.HwMotor;
import org.firstinspires.ftc.teamcode.Utils.Utils;

public class Shooter {
    public enum Mode {
        STOPPED,
        IDLE,
        ACTIVE,
        SHOOTING,
        FLUSH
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
    public boolean isReady = false;

    public Shooter(Follower fwr, HardwareMap hardwareMap, Telemetry tlm) {
        follower = fwr;
        telemetry = tlm;

        transfer = new Transfer(hardwareMap);
        hood = new Hood(hardwareMap.get(Servo.class, "hood"));
        flywheel = new Flywheel(hardwareMap);
        turret = new Turret(hardwareMap);
        blocker = new Blocker(hardwareMap.get(Servo.class, "blocker"));
        voltageSensor = hardwareMap.get(VoltageSensor.class, "Control Hub");
        commands();
    }

    public void update() {
        isReady = (flywheel.isReady() && hood.isReady());
        switch (mode) {
            case STOPPED:
                flywheel.setMode(Flywheel.Mode.STOPPED);
                transfer.setMode(Transfer.Mode.STOPPED);
                break;

            case IDLE:
                flywheel.setMode(Flywheel.Mode.IDLE);
                transfer.setMode(Transfer.Mode.IDLE);
                turret.setAngle(0);
                hood.idle();
                isReady = false;
                blocker.lower();
                break;

            case ACTIVE:
                Utils.updateAimpoint();
                flywheel.setMode(Flywheel.Mode.TRACKING);
                hood.setTargetPosition(Utils.getHoodTarget());
                hood.setPosition(Utils.getHoodTarget());
                turret.setAngle(Utils.getHiveAngle());
                transfer.setMode(Transfer.Mode.INTERMEDIARY);
                blocker.lower();
                break;

            case SHOOTING:
                Utils.updateAimpoint();
                flywheel.setMode(Flywheel.Mode.TRACKING);
                hood.setTargetPosition(Utils.getHoodTarget());
                hood.setPosition(Utils.getHoodTarget());
                turret.setAngle(Utils.getHiveAngle());
                transfer.setMode(Transfer.Mode.ACTIVE);
                blocker.raise();
                break;

            case FLUSH:
                flywheel.setMode(Flywheel.Mode.IDLE);
                transfer.setMode(Transfer.Mode.FLUSH);
                blocker.raise();
                break;
        }
        flywheel.update();
        transfer.update();
    }
    public void setMode(Mode m) {mode = m;}
    public Blocker blocker() {return blocker;}
    public Transfer transfer() {return transfer;}

    public Shooter.Mode getMode() {return mode;}


    Runnable stop = () -> setMode(Mode.STOPPED);
    Runnable idle = () -> setMode(Mode.IDLE);
    Runnable active = () -> setMode(Mode.ACTIVE);
    Runnable shoot = () -> setMode(Mode.SHOOTING);

    public Command cmdStop;
    public Command cmdIdle;
    public Command cmdActive;
    public Command cmdShooting;

    public void commands() {
        cmdStop = instant(() -> setMode(Mode.STOPPED));
                /*Command.build()
                .setStart(()-> setMode(Mode.STOPPED))
                .setDone(() -> true)
                .requiring(flywheel.flywheel.getMotors()[0], flywheel.flywheel.getMotors()[1], transfer.motor().motor(), blocker.servo().servo());*/
        cmdIdle = instant(() -> setMode(Mode.IDLE));
                /*Command.build()
                .setStart(()-> setMode(Mode.IDLE))
                .setDone(() -> true)
                .requiring(flywheel.flywheel.getMotors()[0], flywheel.flywheel.getMotors()[1],
                        transfer.motor().motor(),
                        hood.servo().servo(),
                        turret.getServos()[0], turret.getServos()[1],
                        blocker.servo().servo());*/
        cmdActive = instant(() -> setMode(Mode.ACTIVE));/*Command.build()
                .setStart(()-> setMode(Mode.ACTIVE))
                .setDone(() -> true)
                .requiring(flywheel.flywheel.getMotors()[0], flywheel.flywheel.getMotors()[1], transfer.motor().motor(), hood.servo().servo(), turret.getServos()[0], turret.getServos()[1], blocker.servo().servo());*/
        cmdShooting = instant(() -> setMode(Mode.SHOOTING));/*Command.build()
                .setStart(()-> setMode(Mode.SHOOTING))
                .setDone(() -> true)
                .requiring(flywheel.flywheel.getMotors()[0], flywheel.flywheel.getMotors()[1], transfer.motor().motor(), hood.servo().servo(), turret.getServos()[0], turret.getServos()[1], blocker.servo().servo());*/
    }
}