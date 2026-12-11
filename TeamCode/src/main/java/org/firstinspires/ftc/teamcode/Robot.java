package org.firstinspires.ftc.teamcode;

import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.pedropathing.utils.Timer;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.Mechanisms.Drivetrain;
import org.firstinspires.ftc.teamcode.Mechanisms.Light;
import org.firstinspires.ftc.teamcode.Mechanisms.Shooter.Shooter;
import org.firstinspires.ftc.teamcode.Mechanisms.Taker.Depollinator;
import org.firstinspires.ftc.teamcode.Mechanisms.Taker.Taker;
import org.firstinspires.ftc.teamcode.Tests.LM2Testing;
import org.firstinspires.ftc.teamcode.Utils.Hardware.HwMotor;
import org.firstinspires.ftc.teamcode.Utils.OpModeStorage;
import org.firstinspires.ftc.teamcode.Utils.Utils;
import org.firstinspires.ftc.teamcode.pedro.Constants;

public class Robot {
    //Miscellaneous
    private final HardwareMap hardwareMap;
    private Gamepad gamepad1;
    private Gamepad gamepad2;
    private Telemetry telemetry;

    public Follower follower;

    //Mechanisms
    Shooter shooter;
    Taker taker;
    Depollinator depollinator;
    Drivetrain drivetrain;
    Light light;

    //Timer
    Timer runtime;

    public Robot(HardwareMap hardwareMap, Gamepad gamepad1, Gamepad gamepad2, Telemetry telemetry){
        //Passed Objects
        this.hardwareMap = hardwareMap;
        this.gamepad1 = gamepad1;
        this.gamepad2 = gamepad2;
        this.telemetry = telemetry;
        follower = Constants.create(hardwareMap);

        //Mechanisms
        shooter = new Shooter(follower,hardwareMap,telemetry);
        taker = new Taker(hardwareMap.get(DcMotorEx.class, "taker"));
        depollinator = new Depollinator(hardwareMap.get(Servo.class,"depollinator"));
        drivetrain = new Drivetrain(follower, gamepad1,telemetry);
        light = new Light(hardwareMap.get(Servo.class,"light"));
        //Timer
        runtime = new Timer();
    }

    public void start(){
        follower.setPose(OpModeStorage.autonomousEndPose);
        runtime.reset();

        depollinator.setMode(Depollinator.Mode.RAISE);
        depollinator.update();

        taker.setMode(Taker.Mode.IN);
        taker.update();

        shooter.setMode(Shooter.Mode.IDLE);
        shooter.update();

        follower.update();
    }

    public void stop(){
        depollinator.setMode(Depollinator.Mode.RAISE);
        depollinator.update();

        shooter.setMode(Shooter.Mode.IDLE);
        shooter.update();

        taker.setMode(Taker.Mode.NULL);
        taker.update();

        follower.hold(follower.pose());
        OpModeStorage.autonomousEndPose = follower.pose();
        follower.update();
    }

    public void loop(){
        drivetrain.loop();

        taker();
        taker.update();

        depollinatorControl();
        depollinator.update();

        shooterControl();
        shooter.update();

        lightControl();
        light.update();

        telemetry.addData("Calced Target: ", Utils.getFlywheelTarget());
        telemetry.addData("Distance to Hive (Meters)",Utils.getHiveDistance());

        telemetry.update();
        follower.update();
    }

    private void taker() {
        if (gamepad1.rightBumperWasPressed()) {
            taker.intake();
        } else if (gamepad1.leftBumperWasPressed()) {
            taker.outtake();
        } else if (gamepad1.xWasPressed()) {
            taker.nulltake();
        } else if (gamepad2.bWasPressed()) {
            taker.outtake();
        }

        /*telemetry.addLine("--------------- Taker ---------------");
        telemetry.addData("Taker Velocity: ", taker.getMotor().getVelocity());
        telemetry.addData("Taker Power:", taker.getMotor().getPower());
        telemetry.addData("Mode", taker.getMode());
        telemetry.addData("Start Power", taker.getStartPower());
        telemetry.addData("Lerp Time", taker.getLerpTime());
        telemetry.addData("Target Power", taker.getTargetPower());
        telemetry.addData("Start Mode", taker.getStartMode());*/
    }

    private void depollinatorControl() {
        if (gamepad1.yWasPressed()) {
            depollinator.toggle();
        }
    }

    private void shooterControl(){
        if (gamepad1.right_trigger < 0.12) {
            if (gamepad1.left_trigger > 0.12) {
                shooter.setMode(Shooter.Mode.ACTIVE);
            } else if (gamepad1.right_trigger < 0.12) {
                shooter.setMode(Shooter.Mode.IDLE);
            }
        } else {
            shooter.setMode(Shooter.Mode.SHOOTING);
        }
    }

    public void lightControl() {
        if (gamepad2.aWasPressed()) {
            light.setMode(Light.Mode.FULL);
        } else if (gamepad2.xWasPressed()) {
            light.setMode(Light.Mode.ENDGAME);
        }
    }

    public Command cmdStart;
    public Command cmdStop;
    public Command cmdRaiseDepollinator;
    public Command cmdLowerDepollinator;

    public void commands(){

    }
}
