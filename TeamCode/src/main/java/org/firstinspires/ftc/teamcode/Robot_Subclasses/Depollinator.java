package org.firstinspires.ftc.teamcode.Robot_Subclasses;

import static com.pedropathing.ivy.groups.Groups.sequential;

import com.pedropathing.drivetrain.DrivePowers;
import com.pedropathing.follower.Follower;
import com.pedropathing.follower.ManualDrive;
import com.pedropathing.ivy.Command;
import com.pedropathing.math.Pose;
import com.pedropathing.utils.Timer;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.VoltageSensor;

import static com.pedropathing.ivy.commands.Commands.*;
import static com.pedropathing.utils.Utils.lerp;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.pedro.Constants;

public class Depollinator {
    // Miscellaneous
    HardwareMap hardwareMap;
    Gamepad gamepad1;
    Gamepad gamepad2;
    Telemetry telemetry;

    public Follower follower;

    // Hardware
    Servo depollinator;


    // Timers
    Timer runtime;
    Timer depollinatorTimer;


    public Depollinator(HardwareMap hwMap, Gamepad gp1, Gamepad gp2, Telemetry tlm) {

        // Passed Objects
        hardwareMap = hwMap;
        gamepad1 = gp1;
        gamepad2 = gp2;
        telemetry = tlm;

        // Hardware Map

        depollinator = hardwareMap.get(Servo.class, "depollinator");

        // Configurations
        follower = Constants.create(hardwareMap);

        // Servo Scales
        depollinator.scaleRange(0.232,0.57);
    }

    public void start() {
        // Timers
        depollinatorTimer = new Timer();

        // Mechanisms
        depollinatorUp();
    }
    public void cmdStart() {
        depollinatorTimer = new Timer();

        depollinatorUp();
    }
    public void cmdStop() {
        depollinatorUp();

    }

    // Commands
    public Command cmdStart;
    public Command cmdStop;
    public Command cmdDepollinatorUp;
    public Command cmdDepollinatorDown;


    public void commands() {
        cmdStart = Command.build()
                .setStart(this::cmdStart)
                .setDone(() -> true)
                .requiring(depollinator);
        cmdStop = Command.build()
                .setStart(this::cmdStop)
                .setDone(() -> true)
                .requiring(depollinator);


        // Depollinator
        cmdDepollinatorDown = Command.build()
                .setStart(this::depollinatorDown)
                .setDone(() -> true)
                .requiring(depollinator);
        cmdDepollinatorUp = Command.build()
                .setStart(this::depollinatorUp)
                .setDone(() -> true)
                .requiring(depollinator);
    }

    // Blocker
    // Depollinator
    double depollinatorPosition;
    int depollinatorState = 0;
    final double depollinatorUpPosition = 1;
    final double depollinatorDownPosition = 0.03;
    final double[] depollinatorStates = new double[] {depollinatorUpPosition, depollinatorDownPosition};
    final double depollinatorJiggleValue = 0.03;

    private void setDepollinatorPosition(double position) {
        depollinatorPosition = position;
        depollinator.setPosition(position);
    }
    private void depollinatorUp() {setDepollinatorPosition(depollinatorUpPosition);}
    private void depollinatorDown() {setDepollinatorPosition(depollinatorDownPosition);}
    public void depollinatorJiggle() {
        if (depollinatorPosition == depollinatorDownPosition) {
            if (depollinatorTimer.milliseconds() % 400 < 200) {
                setDepollinatorPosition(depollinatorDownPosition + depollinatorJiggleValue);
            } else {
                setDepollinatorPosition(depollinatorDownPosition - depollinatorJiggleValue);
            }
        }
    }
    public void depollinatorControl() {
        if (gamepad1.yWasPressed()) {
            depollinatorState += 1;
            setDepollinatorPosition(depollinatorStates[depollinatorState % 2]);
        }
        depollinatorJiggle();
    }
    public void depollinatorTelemetry() {
        telemetry.addLine("Depollinator Controls: ");
        telemetry.addLine("Toggle Depollinator: Y");
        telemetry.addLine("==========================================");
    }
}
