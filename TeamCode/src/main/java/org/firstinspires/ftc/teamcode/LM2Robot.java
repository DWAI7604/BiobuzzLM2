package org.firstinspires.ftc.teamcode;

import com.pedropathing.follower.Follower;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;

public class LM2Robot {
    private Gamepad gamepad1;
    private Gamepad gamepad2;
    private Follower follower;
    private HardwareMap hardwareMap;
    private Telemetry telemetry;
    public LM2Robot (Telemetry t, Gamepad g1, Gamepad g2, Follower f, HardwareMap h){
        gamepad1 = g1;
        gamepad2 = g2;
        follower = f;
        hardwareMap = h;
        telemetry = t;
    }
}
