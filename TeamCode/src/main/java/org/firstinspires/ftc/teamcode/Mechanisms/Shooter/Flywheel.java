package org.firstinspires.ftc.teamcode.Mechanisms.Shooter;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.Utils.Hardware.HwMotor;
import org.firstinspires.ftc.teamcode.Utils.Utils;

public class Flywheel{

    Flywheel flywheel;
    HwMotor flywheelFore;
    HwMotor flywheelRear;
    FlywheelController controller;
    Telemetry telemetry;

    private final static double OUTTAKE_VELOCITY = 1000.0;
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
        IDLE
    }
    private Mode mode = Mode.STOPPED;

    public Flywheel(HwMotor ff, HwMotor fr) {
        flywheelFore = ff;
        flywheelRear = fr;
    }

    public Flywheel(HardwareMap hardwareMap) {
        flywheelFore = new HwMotor(hardwareMap.get(DcMotorEx.class, "flywheelFore"));
        flywheelRear = new HwMotor(hardwareMap.get(DcMotorEx.class,"flywheelRear"));
        flywheelFore.setControlMode(HwMotor.ControlMode.RUN_PIDF_CONTROL);
        flywheelRear.setControlMode(HwMotor.ControlMode.RUN_PIDF_CONTROL);

        flywheel = new Flywheel(flywheelFore, flywheelRear);
        flywheel.setDirections(DcMotorSimple.Direction.REVERSE, DcMotorSimple.Direction.FORWARD);
        flywheel.setZeroPowerBehaviour(DcMotor.ZeroPowerBehavior.BRAKE);
        flywheel.setEncoderMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        flywheel.reset();

        controller = new FlywheelController();
        controller.setControlMode(FlywheelController.ControlMode.PIDF_CONTROL);

        kP = 0.6;
        kI = 1;
        kD = 0.1;
        kF = 14.4;

        flywheel.setPIDF(kP,kI,kD,kF);
    }

    public void update() {
        controller.update(flywheel.getVelocity());
        error = targetVelocity - controller.getFilteredVelocity();

        switch (mode) {
            case STOPPED -> flywheel.stop();
            case DEENERGISED -> flywheel.deenergise();
            case OUTTAKE -> setVelocity(OUTTAKE_VELOCITY);
            case IDLE -> setVelocity(IDLE_VELOCITY);
            case TRACKING -> {
                controller.pidf().setSetPoint(Utils.getFlywheelTarget());
                setVelocity(controller.getTargetVelocity());
            }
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
        flywheelFore.setPosition(HwMotor.Type.VELOCITY, v);
        flywheelRear.setPosition(HwMotor.Type.VELOCITY, v);
    }
    public void setPIDF(double p, double i, double d, double f) {
        kP = p;
        kI = i;
        kD = d;
        kF = f;
        
        controller.pidf().setPIDF(kP, kI, kD, kF);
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

}
