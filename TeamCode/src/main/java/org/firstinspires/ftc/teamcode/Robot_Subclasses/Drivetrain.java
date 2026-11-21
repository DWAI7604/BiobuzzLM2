package org.firstinspires.ftc.teamcode.Robot_Subclasses;

import static org.firstinspires.ftc.teamcode.Robot_Subclasses.Utils.*;

import com.pedropathing.drivetrain.DrivePowers;
import com.pedropathing.follower.Follower;
import com.pedropathing.follower.ManualDrive;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.LM2Robot;

public class Drivetrain{
    Follower f;
    HardwareMap h;
    Gamepad gp1;
    Gamepad gp2;
    Telemetry t;
    //Drivetrain constructor
    public Drivetrain(Follower follower, HardwareMap hardwareMap, Gamepad gamepad1, Gamepad gamepad2, Telemetry telemetry){
        f = follower;
        h = hardwareMap;
        gp1 = gamepad1;
        gp2 = gamepad2;
        t = telemetry;
    }
    public void driveControl() {
        positionUpdate();
        DrivePowers powers = ManualDrive.fieldCentric(
                -gp1.left_stick_y,
                -gp1.left_stick_x,
                -gp1.right_stick_x,
                heading
        );
        ManualDrive.driveOrHold(f, powers);
        f.update();
    }

    //Position & Heading tracking
    private double x;
    private double y;
    private double heading;
    public void positionUpdate(){
        x = f.pose().x();
        y = f.pose().y();
        heading = f.pose().heading();
    }

    //Odometry reset
    public static double l = 7.75;
    public static double w = 7.75;
    public Pose odometryResetPose = new Pose(24 + l,w,0);
    public void odometryReset(){
        if (gp1.startWasPressed()){
            f.setPose(odometryResetPose);
            f.hold(odometryResetPose);
        }
    }

    public void tuneAimpointControl() {
        if (gp2.dpadRightWasPressed()) {
            Utils.ax -= 1;
        }
        if (gp2.dpadLeftWasPressed()) {
            Utils.ax -= 1;
        }
        if (gp2.dpadUpWasPressed()) {
            Utils.ay += 1;
        }
        if (gp2.dpadDownWasPressed()) {
            Utils.ay -= 1;
        }
    }
    //Drive telemetry
    public void driveTelemetry() {
        t.addLine("Drive Controls: ");
        t.addLine("Field Centric Driving - Left Stick");
        t.addLine("Robot Centric Turning - Right Stick");
        t.addLine("Reset Odometry - Start");
        t.addLine("(Odometry Reset Position is at (31.5,7.5) facing 0 degrees)");
        t.addData("X ", x);
        t.addData("Y ", y);
        t.addData("Heading", Math.toDegrees(heading));
        t.addLine("==========================================");
    }

    // Auto Aiming//inches



}
