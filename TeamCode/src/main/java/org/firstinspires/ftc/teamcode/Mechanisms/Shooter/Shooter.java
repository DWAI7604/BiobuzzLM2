package org.firstinspires.ftc.teamcode.Mechanisms.Shooter;

import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.groups.Groups.parallel;
import static com.pedropathing.ivy.groups.Groups.sequential;

import static org.firstinspires.ftc.teamcode.Utils.Utils.getHiveDistance;

import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.pedropathing.utils.Timer;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.VoltageSensor;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.Utils.Hardware.HwMotor;
import org.firstinspires.ftc.teamcode.Utils.Hardware.HwServo;
import org.firstinspires.ftc.teamcode.Utils.Utils;

public class Shooter {
    //Misc
    Follower follower;
    HardwareMap hardwareMap;
    Gamepad gamepad1;
    Gamepad gamepad2;
    Telemetry telemetry;

    //Shooter
    Transfer transfer;
    HwServo hood;
    Hood hoodController;
    Flywheel flywheel;
    Turret turret;
    HwServo blocker;
    Blocker blockerController;
    VoltageSensor voltageSensor;

    // Timers
    Timer runtime;
    public Shooter(Follower f, HardwareMap h, Gamepad g1, Gamepad g2, Telemetry t){
        //Misc
        follower = f;
        hardwareMap = h;
        gamepad1 = g1;
        gamepad2 = g2;
        telemetry = t;

        //Shooter
        flywheel = new Flywheel(hardwareMap.get(HwMotor.class, "flywheelFore"),
                                hardwareMap.get(HwMotor.class, "flywheelRear"));

        transfer = new Transfer(hardwareMap.get(DcMotorEx.class, "transfer"));

        turret = new Turret(hardwareMap.get(Servo.class, "turret1"),
                            hardwareMap.get(Servo.class, "turret2"));

        hood = new HwServo(hardwareMap.get(Servo.class, "hood"));
        hoodController = new Hood(hood);

        blocker = new HwServo(hardwareMap.get(Servo.class, "blocker"));
        blockerController = new Blocker(blocker);

        // Configurations
        flywheel.setDirections(DcMotorSimple.Direction.REVERSE, DcMotorSimple.Direction.FORWARD);
        flywheel.setEncoderMode(DcMotorEx.RunMode.RUN_USING_ENCODER);

        //Servo Scales
        turret.setRange(0.025,0.975);
        hood.setRange(0.2,0.625);
        blocker.setRange(0.21,0.4);
    }

    public void start() {
        // Timers
        runtime = new Timer();

        // Mechanisms

        shooterIdle();
    }

    public void cmdStop() {

        flywheel.stop();
        setHoodPosition(idleHoodPosition);
        turret.setPosition(idleTurretPosition);
        transfer.stop();

    }

    // Commands
    public Command cmdStart;
    public Command cmdStop;

    public Command cmdBlockerUp;
    public Command cmdBlockerDown;

    public Command cmdActivateShooter;
    public Command cmdIdleShooter;
    public Command cmdShoot;



    public void commands() {
        cmdStart = parallel(
                hoodController.cmdIdleHood,
                turret.cmdIdle,
                transfer.cmdIdle,
                blockerController.cmdRaise
        );
        cmdStop = parallel(
                hoodController.cmdIdleHood,
                turret.cmdIdle,
                transfer.cmdStop,
                blockerController.cmdRaise
        );


        // Blocker
        cmdBlockerUp = blockerController.cmdRaise;
        cmdBlockerDown = blockerController.cmdLower;

        // Shooter
        cmdActivateShooter = null;
        cmdIdleShooter = null;
        cmdShoot = sequential(
                cmdActivateShooter,
                waitMs(500),
                cmdBlockerUp,
                waitMs(500),
                cmdBlockerDown,
                cmdIdleShooter
        );

    }

    // Flywheel
    double flywheelVelocity;
    double targetFlywheelVelocity;
    double kP;
    double kF;
    double flywheelPower;
    double curFlywheelVelocity;
    int bbThreshold = 85;
    final double idleFlywheelVelocity = 2080;
    private void setTargetFlywheelVelocity() {
        double x = getHiveDistance();
        flywheel.setVelocity((1052*x*x*x*x - 4823*x*x*x + 7978*x*x - 5447*x + 3286) * 1.017);
    }
    private double getFlywheelVelocity() {
        return (flywheel.getVelocity() + flywheel.getVelocity()) / 2;
    }
    private double getFlywheelKf() {
        return voltageSensor.getVoltage() / 2706.0;
    }
    private void flywheelBBFF() {
        curFlywheelVelocity = getFlywheelVelocity();
        if (curFlywheelVelocity < targetFlywheelVelocity - bbThreshold) {
            if (flywheelPower != 1) {flywheel.setPower(1);}
        } else if (curFlywheelVelocity > targetFlywheelVelocity + bbThreshold) {
            if (flywheelPower != 0) {flywheel.setPower(0);}
        } else {
            kP = (targetFlywheelVelocity - curFlywheelVelocity) * getFlywheelKf();
            kF = targetFlywheelVelocity * getFlywheelKf();
            flywheel.setPower((kP + kF) / voltageSensor.getVoltage());
        }
    }
    public void flywheelTelemetry() {
        curFlywheelVelocity = getFlywheelVelocity();
        telemetry.addData("Flywheel Velocity", curFlywheelVelocity);
        telemetry.addData("Target Flywheel Velocity", flywheelVelocity);
        telemetry.addData("Flywheel Velocity Error", (flywheelVelocity - curFlywheelVelocity));
    }

    // Hood
    double hoodPosition;
    final double idleHoodPosition = 0.75;

    private void setHoodPosition(double position) {
        hoodPosition = position;
        hood.setPosition(position);
    }
    private void setTargetHoodPosition(){
        double x = getHiveDistance();
        setHoodPosition(-0.9156*x*x*x*x + 4.322*x*x*x - 7.229*x*x + 4.634*x + 0.01);
    }

    // Turret
    double turretPosition;
    final double idleTurretPosition = 0.5;
    final double turretFieldOfFire = 135; //deg in each direction
    private void aimTurret() {
        turret.setPosition(0.5 - (Utils.getHiveAngle() / (turret.getRange() * 2)));
    }
    boolean active = false;
    private void shooterIdle() {
        if (active) {
            flywheel.setVelocity(idleFlywheelVelocity);
            setHoodPosition(idleHoodPosition);
            turret.setPosition(idleTurretPosition);
            transfer.idle();
            active = false;
        }
    }
    private void commandShooterIdle() {
        flywheel.setVelocity(idleFlywheelVelocity);
        setHoodPosition(idleHoodPosition);
        turret.idle();
        transfer.setPower(idleTransferPower);
    }
    private void shooterActive() {
        if (!active) {transfer.setPower(activeTransferPower);}
        Utils.updateAimpoint();
        aimTurret();
        setTargetFlywheelVelocity();
        setTargetHoodPosition();
        active = true;
    }
    private void commandShooterActive() {
        transfer.setPower(activeTransferPower);
        Utils.updateAimpoint();
        aimTurret();
        setTargetFlywheelVelocity();
        setTargetHoodPosition();
    }
    boolean moving;
    public void turretControl() {
        if (!gamepad1.left_trigger_pressed){
            shooterIdle();
            gamepad1.stopRumble();
        }
        if (!follower.holding()) {
            moving = true;
        }
        if (moving && gamepad1.left_trigger_pressed){
            shooterActive();
        } else if (moving && gamepad1.left_trigger_pressed && follower.holding()) {
            moving = false;
            shooterActive();
            gamepad1.rumble(500);
        }
    }

    public void shooterTelemetry() {
        telemetry.addLine("Shooter Controls: ");
        telemetry.addLine("Initiate Shooting - Hold Left Trigger");
        telemetry.addLine("Shoot - Hold Right Trigger");
        telemetry.addData("Flywheel Velocity (tps)", flywheel.getVelocity());
        telemetry.addLine("==========================================");
    }

    double transferPower;
    final double idleTransferPower = 0.3;
    final double activeTransferPower = 0.725;

    // Blocker
    double blockerPosition;
    int blockerUpPosition = 1;
    int blockerDownPosition = 0;
    public void blockerControl() {
        if (gamepad1.right_trigger_pressed) {blockerController.raise();}
        else {blockerController.lower();}
    }

    public void shooterControl(){
        blockerControl();
        turretControl();
    }
}
