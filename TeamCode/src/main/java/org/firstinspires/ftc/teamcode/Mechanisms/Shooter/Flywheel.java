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
        NO_PID,
        TRACKING
    }
    private FlywheelState state = FlywheelState.STOPPED;

    public Flywheel(HardwareMap hardwareMap) {
        flywheelFore = hardwareMap.get(DcMotorEx.class, "flywheelFore");
        flywheelRear = hardwareMap.get(DcMotorEx.class, "flywheelRear");
    }

}
