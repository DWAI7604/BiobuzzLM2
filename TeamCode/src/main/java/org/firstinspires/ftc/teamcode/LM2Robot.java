package org.firstinspires.ftc.teamcode;

import com.pedropathing.follower.Follower;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.Robot_Subclasses.Depollinator;
import org.firstinspires.ftc.teamcode.Robot_Subclasses.Drivetrain;
import org.firstinspires.ftc.teamcode.Robot_Subclasses.Shooter;

public class LM2Robot {
    private Gamepad gamepad1;
    private Gamepad gamepad2;
    private Follower follower;
    private HardwareMap hardwareMap;
    private Telemetry telemetry;
    private Drivetrain drivetrain;
    private Shooter shooter;
    private Depollinator depollinator;

    public LM2Robot (Telemetry t, Gamepad g1, Gamepad g2, Follower f, HardwareMap h){
        //Declare
        gamepad1 = g1;
        gamepad2 = g2;
        follower = f;
        hardwareMap = h;
        telemetry = t;
        shooter = new Shooter(f,h,g1,g2,t);
        drivetrain = new Drivetrain(f,h,g1,g2,t);

    }

    public void Init(){
        shooter.start();

    }
}
