package org.firstinspires.ftc.teamcode.Mechanisms;

import com.pedropathing.drivetrain.DrivePowers;
import com.pedropathing.follower.Follower;
import com.pedropathing.follower.ManualDrive;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.Utils.Utils;

public class Drivetrain{
    Follower follower;
    HardwareMap hardwareMap;
    Gamepad gamepad1;
    Gamepad gamepad2;
    Telemetry telemetry;
    //Drivetrain constructor
    public Drivetrain(Follower follower, HardwareMap hardwareMap, Gamepad gamepad1, Gamepad gamepad2, Telemetry telemetry){
        this.follower = follower;
        this.hardwareMap = hardwareMap;
        this.gamepad1 = gamepad1;
        this.gamepad2 = gamepad2;
        this.telemetry = telemetry;
    }
    public void driveControl() {
        positionUpdate();
        DrivePowers powers = ManualDrive.fieldCentric(
                -gamepad1.left_stick_y,
                -gamepad1.left_stick_x,
                -gamepad1.right_stick_x,
                heading
        );
        ManualDrive.driveOrHold(follower, powers);
    }

    //Position & Heading tracking
    private double x;
    private double y;
    private double heading;
    public void positionUpdate(){
        x = follower.pose().x();
        y = follower.pose().y();
        heading = follower.pose().heading();
        Utils.syncPose(x,y,heading);
    }

    //Odometry reset
    public static double l = 7.75;
    public static double w = 7.75;
    public Pose odometryResetPose = new Pose(24 + l,w,0);
    public void odometryReset(){
        if (gamepad1.startWasPressed()){
            follower.setPose(odometryResetPose);
            follower.hold(odometryResetPose);
        }
    }

    public void tuneAimpointControl() {
        Utils.tuneHivePoint(gamepad2);
    }

    //Drive telemetry
    public void driveTelemetry() {
        telemetry.addLine("Drive Controls: ");
        telemetry.addLine("Field Centric Driving - Left Stick");
        telemetry.addLine("Robot Centric Turning - Right Stick");
        telemetry.addLine("Reset Odometry - Start");
        telemetry.addLine("(Odometry Reset Position is at (31.5,7.5) facing 0 degrees)");
        telemetry.addData("X ", x);
        telemetry.addData("Y ", y);
        telemetry.addData("Heading", Math.toDegrees(heading));
        telemetry.addLine("==========================================");
    }

    public void loop(){
        driveControl();
        driveTelemetry();
    }




}
