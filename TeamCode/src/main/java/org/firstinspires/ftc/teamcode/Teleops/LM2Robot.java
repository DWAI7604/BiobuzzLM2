/*package org.firstinspires.ftc.teamcode.Teleops;

import com.pedropathing.follower.Follower;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.Mechanisms.Taker.Depollinator;
import org.firstinspires.ftc.teamcode.Mechanisms.Drivetrain;
import org.firstinspires.ftc.teamcode.Mechanisms.Shooter.Shooter;
import org.firstinspires.ftc.teamcode.Mechanisms.Taker.Taker;

public class LM2Robot {
    private Gamepad gamepad1;
    private Gamepad gamepad2;
    private Follower follower;
    private HardwareMap hardwareMap;
    private Telemetry telemetry;
    private Drivetrain drivetrain;
    private final Shooter shooter;
    private Depollinator depollinator;
    private Taker taker;

    public LM2Robot (Telemetry t, Gamepad g1, Gamepad g2, Follower f, HardwareMap h){
        //Declare
        gamepad1 = g1;
        gamepad2 = g2;
        follower = f;
        hardwareMap = h;
        telemetry = t;
        shooter = new Shooter(f,h,g1,g2,t);
        drivetrain = new Drivetrain(f,h,g1,g2,t);
        taker = new Taker(gamepad1,hardwareMap.get(DcMotorEx.class,"taker"),telemetry);
        depollinator = new Depollinator(hardwareMap.get(Servo.class,"depollinator"),g1,g2,t);
    }

    public void start(){
        shooter.start();
        taker.nulltake();
        depollinator.start();
    }

    public void loop(){
        taker.loop();
        depollinator.loop();
        drivetrain.loop();
    }
}
*/