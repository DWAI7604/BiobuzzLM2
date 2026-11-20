package org.firstinspires.ftc.teamcode.Robot_Subclasses;

import com.pedropathing.follower.Follower;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.VoltageSensor;

import org.firstinspires.ftc.robotcore.external.Telemetry;

public class Shooter {
    //Misc
    Follower f;
    HardwareMap h;
    Gamepad gp1;
    Gamepad gp2;
    Telemetry t;

    //Shooter
    DcMotorEx flywheel1;
    DcMotorEx flywheel2;
    DcMotorEx transfer;
    Servo turret1;
    Servo turret2;
    Servo hood;
    Servo blocker;
    public Shooter(Follower follower, HardwareMap hardwareMap, Gamepad gamepad1, Gamepad gamepad2, Telemetry telemetry){
        //Misc
        f = follower;
        h = hardwareMap;
        gp1 = gamepad1;
        gp2 = gamepad2;
        t = telemetry;

        //Shooter
        flywheel1 = hardwareMap.get(DcMotorEx.class, "flywheel1");
        flywheel2 = hardwareMap.get(DcMotorEx.class, "flywheel2");
        transfer = hardwareMap.get(DcMotorEx.class, "transfer");
        turret1 = hardwareMap.get(Servo.class, "turret1");
        turret2 = hardwareMap.get(Servo.class, "turret2");
        hood = hardwareMap.get(Servo.class, "hood");
        blocker = hardwareMap.get(Servo.class, "blocker");


    }
}
