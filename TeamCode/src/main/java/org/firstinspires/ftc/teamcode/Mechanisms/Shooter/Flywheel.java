package org.firstinspires.ftc.teamcode.Mechanisms.Shooter;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.qualcomm.robotcore.hardware.VoltageSensor;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.Utils.Hardware.HwMotor;
import org.firstinspires.ftc.teamcode.Utils.Utils;

public class Flywheel{

    Flywheel flywheel;
    public HwMotor flywheelFore;
    public HwMotor flywheelRear;
    FlywheelController controller;
    Telemetry telemetry;

    private final static double IDLE_VELOCITY = 2080;
    private static double kP;
    private static double kI;
    private static double kD;
    private static double kF;
    double targetVelocity;
    double error;

    public enum Mode {
        STOPPED,
        DEENERGISED,
        OUTTAKE,
        TRACKING,
        IDLE,
        CONTROL
    }
    private Mode mode = Mode.STOPPED;

    public Flywheel(HwMotor ff, HwMotor fr) {
        flywheelFore = ff;
        flywheelRear = fr;

    }

    public Flywheel(HardwareMap hardwareMap) {

        flywheelFore = new HwMotor(hardwareMap.get(DcMotorEx.class, "flywheelFore"));
        flywheelRear = new HwMotor(hardwareMap.get(DcMotorEx.class, "flywheelRear"));

        flywheel = new Flywheel(flywheelFore, flywheelRear);
        flywheel.setDirections(DcMotorSimple.Direction.FORWARD, DcMotorSimple.Direction.REVERSE);
        flywheel.setZeroPowerBehaviour(DcMotor.ZeroPowerBehavior.BRAKE);
        flywheel.setEncoderMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        flywheel.reset();

        controller = new FlywheelController();
    }

    public void update() {
        switch (mode) {
            case STOPPED -> flywheel.setTarget(0.0);
            case DEENERGISED -> flywheel.setTarget(0.0001);
            case IDLE -> flywheel.setTarget(IDLE_VELOCITY);
            case TRACKING -> flywheel.setTarget(Utils.getFlywheelTarget());
            case CONTROL -> flywheel.setTarget(targetVelocity);
        }
        controller.update(flywheel.getVelocity(), targetVelocity);
        setVelocity(controller.output());
    }
    public void setTarget(double t) {targetVelocity = t;}

    public void setMode(Mode m) {mode = m;}
    public void idle() {
        setMode(Mode.IDLE);
    }

    public boolean isReady() {
        if (controller.getFilteredVelocity() <  targetVelocity - 30 || controller.getFilteredVelocity() > targetVelocity + 30) {
            return false;
        } else {
            return true;
        }
    }

    public void deenergise(){
        flywheelRear.deenergise();
        flywheelFore.deenergise();
    }

    public void reset(){
        flywheelRear.reset();
        flywheelFore.reset();
    }

    public void setEncoderMode(DcMotor.RunMode m){
        flywheelRear.setEncoderMode(m);
        flywheelFore.setEncoderMode(m);
    }
    public void setZeroPowerBehaviour(DcMotor.ZeroPowerBehavior b){
        flywheelFore.setZeroPowerBehaviour(b);
        flywheelRear.setZeroPowerBehaviour(b);
    }

    public void stop(){
        flywheelFore.stop();
        flywheelRear.stop();
    }
    // Sets
    public void setDirections(DcMotorEx.Direction d1, DcMotorEx.Direction d2){
        flywheelRear.setDirection(d1);
        flywheelFore.setDirection(d2);
    }

    public void setVelocity(double v) {
        flywheelFore.setVelocity(v);
        flywheelRear.setVelocity(v);
    }

    //Gets
    public double getTargetVelocity() {return targetVelocity;}
    public double getVelocity() {
        return (flywheelFore.getVelocity() + flywheelRear.getVelocity()) / 2;
    }
    public double getFilteredVelocity() {return controller.getFilteredVelocity();}
    //public FlywheelController getController() {return controller;}
    public boolean atMode(Mode m) {return m == mode;}
    public boolean isStatic() {return mode == Mode.STOPPED || mode == Mode.DEENERGISED;}
    public DcMotorEx[] getMotors(){return new DcMotorEx[] {flywheelFore.motor(),flywheelRear.motor()};}

    public void addTelemetry() {
        telemetry.addLine("--------------- Flywheel ---------------");
        telemetry.addData("Filtered Velocity: ", getFilteredVelocity());
        telemetry.addData("Target Velocity ", controller.getTargetVelocity());
        telemetry.addData("Mode: ", mode);

        //telemetry.addData("Error: ", controller.getError());
        //telemetry.addData("Mode: ", controller.getMode());
    }

}