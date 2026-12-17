package org.firstinspires.ftc.teamcode.Mechanisms;

import com.pedropathing.drivetrain.DrivePowers;
import com.pedropathing.follower.Follower;
import com.pedropathing.follower.ManualDrive;
import com.pedropathing.math.Pose;
import com.pedropathing.math.Velocity;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.Utils.Utils;

public class Drivetrain{
    //Passed objects
    Follower follower;
    Gamepad gamepad1;
    Telemetry telemetry;

    //Velocity Follower
    Velocity vel;
    //Drivetrain constructor
    public Drivetrain(Follower follower, Gamepad gamepad1, Telemetry telemetry){
        this.follower = follower;

        this.gamepad1 = gamepad1;

        this.telemetry = telemetry;
    }
    public void driveControl() {
        positionUpdate();
        double lx = gamepad1.left_stick_x;
        double ly = gamepad1.left_stick_y;
        double rx = gamepad1.right_stick_x;
        DrivePowers powers = ManualDrive.fieldCentric(
                -Math.pow(Math.abs(ly),1.5)*Math.signum(ly),
                -Math.pow(Math.abs(lx),1.5)*Math.signum(lx),
                -Math.pow(Math.abs(rx),1.5)*Math.signum(rx),
                heading
        );
        ManualDrive.driveOrHold(follower, powers);
    }

    //Position & Heading tracking
    private double vx;
    private double vy;
    private double x;
    private double y;
    private double heading;
    public void positionUpdate(){
        vel = follower.velocity();
        vx = vel.vx;
        vy = vel.vy;
        x = follower.pose().x();
        y = follower.pose().y();
        heading = follower.pose().heading();
        Utils.syncPose(x,y,heading);
        Utils.syncVel(vx,vy);
    }

    //Odometry reset
    public static double l = 6.9375;
    public static double w = 7.3125;
    public Pose odometryResetPose = new Pose(48-l,72,0);
    public void odometryReset(){
        if (gamepad1.startWasPressed()){
            follower.setPose(odometryResetPose);
            follower.hold(odometryResetPose);
        }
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
        odometryReset();
        driveTelemetry();
    }
}
