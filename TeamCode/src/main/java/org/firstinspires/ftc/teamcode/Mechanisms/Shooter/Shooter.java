package org.firstinspires.ftc.teamcode.Mechanisms.Shooter;

import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.groups.Groups.sequential;

import static org.firstinspires.ftc.teamcode.Utils.Utils.getHiveDistance;

import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.pedropathing.utils.Timer;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.VoltageSensor;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.Utils.Utils;
import org.firstinspires.ftc.teamcode.pedro.Constants;

public class Shooter {
    //Misc
    Follower follower;
    HardwareMap hardwareMap;
    Gamepad gamepad1;
    Gamepad gamepad2;
    Telemetry telemetry;

    //Shooter
    DcMotorEx flywheelFore;
    DcMotorEx flywheelRear;
    DcMotorEx transfer;
    Servo turret1;
    Servo turret2;
    Servo hood;
    Servo blocker;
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
        flywheelFore = hardwareMap.get(DcMotorEx.class, "flywheelFore");
        flywheelRear = hardwareMap.get(DcMotorEx.class, "flywheelRear");
        transfer = hardwareMap.get(DcMotorEx.class, "transfer");
        turret1 = hardwareMap.get(Servo.class, "turret1");
        turret2 = hardwareMap.get(Servo.class, "turret2");
        hood = hardwareMap.get(Servo.class, "hood");
        blocker = hardwareMap.get(Servo.class, "blocker");

        // Configurations
        follower = Constants.create(hardwareMap);
        flywheelFore.setDirection(DcMotorEx.Direction.REVERSE);
        flywheelRear.setDirection(DcMotorEx.Direction.FORWARD);
        flywheelFore.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        flywheelRear.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        //Servo Scales
        turret1.scaleRange(0.025,0.975);
        turret2.scaleRange(0.025,0.975);
        hood.scaleRange(0.2,0.625);
        blocker.scaleRange(0.21,0.4);
    }

    public void start() {
        // Timers
        runtime = new Timer();

        // Mechanisms

        shooterIdle();
    }

    public void cmdStop() {

        setFlywheelVelocity(0);
        setHoodPosition(idleHoodPosition);
        setTurretPosition(idleTurretPosition);
        setTransferPower(0);

    }

    // Commands
    public Command cmdStart;
    public Command cmdStop;

    public Command cmdBlockerUp;
    public Command cmdBlockerDown;

    public Command cmdActivateShooter;
    public Command cmdIdleShooter;
    public Command cmdShoot;

    public Command cmdDepollinatorUp;
    public Command cmdDepollinatorDown;

    public Command cmdIntake;
    public Command cmdNulltake;
    public Command cmdOuttake;

    public void commands() {
        cmdStart = Command.build()
                .setStart(this::start)
                .setDone(() -> true)
                .requiring(flywheelFore,flywheelRear,hood,transfer,turret1,turret2);
        cmdStop = Command.build()
                .setStart(this::cmdStop)
                .setDone(() -> true)
                .requiring(flywheelFore,flywheelRear,hood,transfer,turret1,turret2);


        // Blocker
        cmdBlockerUp = Command.build()
                .setStart(this::blockerUp)
                .setDone(() -> true)
                .requiring(blocker);
        cmdBlockerDown = Command.build()
                .setStart(this::blockerDown)
                .setDone(() -> true)
                .requiring(blocker);

        // Shooter
        cmdActivateShooter = Command.build()
                .setStart(this::commandShooterActive)
                .setDone(() -> true)
                .requiring(turret1,turret2,transfer,flywheelFore,flywheelRear,hood);
        cmdIdleShooter = Command.build()
                .setStart(this::commandShooterIdle)
                .setDone(() -> true)
                .requiring(turret1,turret2,transfer,flywheelFore,flywheelRear,hood);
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

    private void setFlywheelVelocity(double velocity) {
        flywheelVelocity = velocity;
        flywheelFore.setVelocity(velocity);
        flywheelRear.setVelocity(velocity);
    }
    private void setFlywheelPower(double power) {
        flywheelPower = power;
        flywheelFore.setPower(power);
        flywheelRear.setPower(power);
    }
    private void setTargetFlywheelVelocity() {
        double x = getHiveDistance();
        setFlywheelVelocity((1052*x*x*x*x - 4823*x*x*x + 7978*x*x - 5447*x + 3286) * 1.017);
    }
    private double getFlywheelVelocity() {
        return (flywheelFore.getVelocity() + flywheelRear.getVelocity()) / 2;
    }
    private double getFlywheelKf() {
        return voltageSensor.getVoltage() / 2706.0;
    }
    private void flywheelBBFF() {
        curFlywheelVelocity = getFlywheelVelocity();
        if (curFlywheelVelocity < targetFlywheelVelocity - bbThreshold) {
            if (flywheelPower != 1) {setFlywheelPower(1);}
        } else if (curFlywheelVelocity > targetFlywheelVelocity + bbThreshold) {
            if (flywheelPower != 0) {setFlywheelPower(0);}
        } else {
            kP = (targetFlywheelVelocity - curFlywheelVelocity) * getFlywheelKf();
            kF = targetFlywheelVelocity * getFlywheelKf();
            setFlywheelPower((kP + kF) / voltageSensor.getVoltage());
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

    private void setTurretPosition(double position) {
        turretPosition = position;
        turret1.setPosition(position);
        turret2.setPosition(position);
    }
    private void aimTurret() {
        setTurretPosition(0.5 - (Utils.getHiveAngle() / (turretFieldOfFire * 2)));
    }
    boolean active = false;
    private void shooterIdle() {
        if (active) {
            setFlywheelVelocity(idleFlywheelVelocity);
            setHoodPosition(idleHoodPosition);
            setTurretPosition(idleTurretPosition);
            setTransferPower(idleTransferPower);
            active = false;
        }
    }
    private void commandShooterIdle() {
        setFlywheelVelocity(idleFlywheelVelocity);
        setHoodPosition(idleHoodPosition);
        setTurretPosition(idleTurretPosition);
        setTransferPower(idleTransferPower);
    }
    private void shooterActive() {
        if (!active) {setTransferPower(activeTransferPower);}
        Utils.updateAimpoint();
        aimTurret();
        setTargetFlywheelVelocity();
        setTargetHoodPosition();
        active = true;
    }
    private void commandShooterActive() {
        setTransferPower(activeTransferPower);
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
        telemetry.addData("Flywheel Velocity (tps)", flywheelFore.getVelocity());
        telemetry.addLine("==========================================");
    }

    double transferPower;
    final double idleTransferPower = 0.3;
    final double activeTransferPower = 0.725;

    private void setTransferPower(double power) {
        transferPower = power;
        transfer.setPower(power);
    }

    // Blocker
    double blockerPosition;
    int blockerUpPosition = 1;
    int blockerDownPosition = 0;
    private void setBlockerPosition(double position) {
        blockerPosition = position;
        blocker.setPosition(position);
    }
    private void blockerUp() {setBlockerPosition(blockerUpPosition);}
    private void blockerDown() {setBlockerPosition(blockerDownPosition);}
    public void blockerControl() {
        if (gamepad1.right_trigger_pressed) {blockerUp();}
        else {blockerDown();}
    }

    public void shooterControl(){
        blockerControl();
        turretControl();
    }
}
