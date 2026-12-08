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
    HwMotor flywheelFore;
    HwMotor flywheelRear;
    FlywheelController controller;
    Telemetry telemetry;
    VoltageSensor voltageSensor;

    private final static double OUTTAKE_VELOCITY = 1000.0;
    private final static double IDLE_VELOCITY = 2080;
    private static double kP;
    private static double kI;
    private static double kD;
    private static double kF;
    double targetVelocity;
    double error;
    double[] pidf = {kP, kI, kD, kF};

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
        flywheelFore.setControlMode(HwMotor.ControlMode.RUN_BUILTIN_CONTROL);
        flywheelRear.setControlMode(HwMotor.ControlMode.RUN_BUILTIN_CONTROL);

        voltageSensor = (hardwareMap.get(VoltageSensor.class, "Control Hub"));

        flywheel = new Flywheel(flywheelFore, flywheelRear);
        flywheel.setDirections(DcMotorSimple.Direction.FORWARD, DcMotorSimple.Direction.REVERSE);
        flywheel.setZeroPowerBehaviour(DcMotor.ZeroPowerBehavior.BRAKE);
        flywheel.setEncoderMode(DcMotor.RunMode.RUN_USING_ENCODER);
        flywheel.reset();

        controller = new FlywheelController();
    }

    public void update() {
        controller.updateFilter(flywheel.getVelocity());
        error = targetVelocity - controller.getFilteredVelocity();

        switch (mode) {
            case STOPPED -> flywheel.stop();
            case DEENERGISED -> flywheel.deenergise();
            case OUTTAKE -> setVelocity(OUTTAKE_VELOCITY);
            case IDLE -> setVelocity(IDLE_VELOCITY);
            case TRACKING -> setVelocity(Utils.getFlywheelTarget());
            case CONTROL -> setVelocity(targetVelocity);
        }
    }
    public void setTargetVelocity(double tv) {targetVelocity = tv;}

    public void setMode(Mode m) {mode = m;}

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
        double nominal = 12;
        double current = voltageSensor.getVoltage();
        double correction = nominal / current;
        double adjustedVelocity = v * correction;
        flywheelFore.setPosition(HwMotor.Type.VELOCITY, adjustedVelocity);
        flywheelRear.setPosition(HwMotor.Type.VELOCITY, adjustedVelocity);
    }
    public void setPIDF(double p, double i, double d, double f) {
        kP = p;
        kI = i;
        kD = d;
        kF = f;
        pidf = new double[]{kP, kI, kD, kF};

        PIDFCoefficients pidf = new PIDFCoefficients(kP, kI, kD, kF);

        flywheelFore.motor().setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER,pidf);
        flywheelRear.motor().setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER,pidf);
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
    public double[] getPIDF() {return pidf;}

    public void addTelemetry() {
        telemetry.addLine("--------------- Flywheel ---------------");
        telemetry.addData("Filtered Velocity: ", getFilteredVelocity());
        telemetry.addData("Target Velocity ", controller.getTargetVelocity());
        telemetry.addData("Mode: ", mode);
        telemetry.addData("PIDF: ", getPIDF());
        //telemetry.addData("Error: ", controller.getError());
        //telemetry.addData("Mode: ", controller.getMode());
    }

}