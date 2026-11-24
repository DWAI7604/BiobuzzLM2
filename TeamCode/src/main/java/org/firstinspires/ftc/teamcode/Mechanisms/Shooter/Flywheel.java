package org.firstinspires.ftc.teamcode.Mechanisms.Shooter;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareDevice;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.Robot;
import org.firstinspires.ftc.teamcode.Utils.Hardware.Motor;

public class Flywheel extends Motor {

    Flywheel flywheel;
    DcMotorEx flywheelFore;
    DcMotorEx flywheelRear;
    double velocity;
    double power;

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
        ff = flywheelFore;
        fr = flywheelRear;
    }

    public Flywheel(HardwareMap hardwareMap) {
        flywheel = new Flywheel(hardwareMap.get(DcMotorEx.class, "flywheelFore"),
                hardwareMap.get(DcMotorEx.class, "flywheelRear"));
        flywheel.setDirections(DcMotorSimple.Direction.FORWARD, DcMotorSimple.Direction.REVERSE);
        flywheel.set
    }

    public void setRunMode(DcMotor.RunMode mode){
        flywheelFore.setMode(mode);
        flywheelRear.setMode(mode);
    }

    public void setDirections(DcMotorEx.Direction d1, DcMotorEx.Direction d2){
        flywheelRear.setDirection(d1);
        flywheelFore.setDirection(d2);
    }
}
