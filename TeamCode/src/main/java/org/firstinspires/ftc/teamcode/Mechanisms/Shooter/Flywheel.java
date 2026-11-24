package org.firstinspires.ftc.teamcode.Mechanisms.Shooter;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareDevice;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.Robot;
import org.firstinspires.ftc.teamcode.Utils.Hardware.Motor;

public class Flywheel extends Motor {

    Flywheel flywheel;
    Motor flywheelFore;
    Motor flywheelRear;
    Telemetry telemetry;

    private double targetVelocity;
    private FlywheelController controller;
    private static double OUTTAKE_VELOCITY = 1000.0;

    public enum FlywheelState {
        STOPPED,
        DEENERGISED,
        OUTTAKE,
        TRACKING
    }
    private FlywheelState state = FlywheelState.STOPPED;

    public Flywheel(Motor ff, Motor fr) {
        ff = flywheelFore;
        fr = flywheelRear;
    }

    public Flywheel(HardwareMap hardwareMap, Telemetry tlm) {
        flywheel = new Flywheel(hardwareMap.get(Motor.class, "flywheelFore"),
                hardwareMap.get(Motor.class, "flywheelRear"));
        flywheel.setDirections(DcMotorSimple.Direction.FORWARD, DcMotorSimple.Direction.REVERSE);
        flywheel.setZeroPowerBehaviour(DcMotor.ZeroPowerBehavior.BRAKE);
        flywheel.setEncoderMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        flywheel.reset();

        telemetry = tlm;
    }

    double[] coefficients = {1.0,2.0,3.0}; //placeholders
    int degree = coefficients.length; //degree of polynomial fit
    public double updateTargetVelocity(double distance) {
        for (int i = 0; i < degree; i++) {
            targetVelocity += coefficients[i] * Math.pow(distance,(i + 1));
        }
        return targetVelocity;
    }
    public void update(double distance) {
        switch (state) {
            case STOPPED -> flywheel.stop();
            case DEENERGISED -> flywheel.deenergise();
            case OUTTAKE -> flywheel.setPosition(Type.VELOCITY, OUTTAKE_VELOCITY);
            case TRACKING -> flywheel.setPosition(Type.POWER, controller.update(flywheel.getVelocity(), flywheel.velocityToPower(updateTargetVelocity(distance))));
        }
    }

    // Sets
    public void setDirections(DcMotorEx.Direction d1, DcMotorEx.Direction d2){
        flywheelRear.setDirection(d1);
        flywheelFore.setDirection(d2);
    }

    public void setVelocity(double v) {flywheel.setPosition(Type.VELOCITY, v);}
    public void setPower(double p) {flywheel.setPosition(Type.POWER, p);}
    public void setState(FlywheelState s) {state = s;}

    //Gets
    public double getTargetVelocity() {return targetVelocity;}
    public double getVelocity() {
        return (flywheelFore.getVelocity() + flywheelRear.getVelocity()) / 2;
    }
    public double getFilteredVelocity() {return controller.getFilteredVelocity();}
    public FlywheelController getController() {return controller;}
    public boolean atState(FlywheelState state) {return state == this.state;}
    public boolean isStatic() {return state == FlywheelState.STOPPED || state == FlywheelState.DEENERGISED;}

    public void addTelemetry() {
        telemetry.addLine("--------------- Flywheel ---------------");
        telemetry.addData("Filtered Velocity: ", getFilteredVelocity());
        telemetry.addData("Target Velocity ", targetVelocity);
        telemetry.addData("State: ", state);
        telemetry.addData("Error: ", controller.getError());
        telemetry.addData("Mode: ", controller.getMode());
    }

}
