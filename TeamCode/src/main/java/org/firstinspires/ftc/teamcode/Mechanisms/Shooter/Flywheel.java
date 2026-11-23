package org.firstinspires.ftc.teamcode.Mechanisms.Shooter;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareDevice;
import com.qualcomm.robotcore.hardware.HardwareMap;

public class Flywheel {

    DcMotorEx flywheelFore;
    DcMotorEx flywheelRear;

    private double targetVelocity;
    private FlywheelController controller;

    public enum FlywheelState {
        STOPPED,
        DEENERGISED,
        OUTTAKE,
        TRACKING
    }
    private FlywheelState state = FlywheelState.STOPPED;

    public Flywheel(DcMotorEx ff, DcMotorEx fr) {
        flywheelFore = ff;
        flywheelRear = fr;
    }

    public void setRunMode(DcMotor.RunMode mode){
        flywheelFore.setMode(mode);
        flywheelRear.setMode(mode);
    }

    public void setDirections(DcMotorEx.Direction d1, DcMotorEx.Direction d2){
        flywheelRear.setDirection(d1);
        flywheelFore.setDirection(d2);
    }

    public void setVelocity(double v){
        
    }

}
