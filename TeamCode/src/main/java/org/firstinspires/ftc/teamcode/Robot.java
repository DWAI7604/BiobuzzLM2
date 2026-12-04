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
        taker.setMode(Taker.Mode.IN);
        shooter.setMode(Shooter.Mode.IDLE);
    }

    public void stop(){
        depollinator.setMode(Depollinator.Mode.RAISE);
        shooter.setMode(Shooter.Mode.IDLE);
        taker.setMode(Taker.Mode.NULL);
        follower.hold(follower.pose());
        OpModeStorage.autonomousEndPose = follower.pose();
    }

    public void loop(){
        drivetrain.loop();

        //takerControl();
        //taker.update();
        taker();

        depollinatorControl();
        depollinator.update();

        shooterControl();
        shooter.update();

        telemetry.update();
        follower.update();

        lightControl();
        light.update();
    }

    private void taker() {
        if (gamepad1.rightBumperWasPressed()) {
            taker.getMotor().setPosition(HwMotor.Type.POWER, 1);
        } else if (gamepad1.leftBumperWasPressed()) {
            taker.getMotor().setPosition(HwMotor.Type.POWER, -1);
        } else if (gamepad1.xWasPressed()) {
            taker.getMotor().setPosition(HwMotor.Type.POWER, 0);
        } else if (gamepad2.bWasPressed()) {
            taker.outtake();
        }
        //taker.update();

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
