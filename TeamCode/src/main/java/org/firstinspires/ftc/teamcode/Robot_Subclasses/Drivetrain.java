package org.firstinspires.ftc.teamcode.Robot_Subclasses;

import com.pedropathing.drivetrain.DrivePowers;
import com.pedropathing.follower.Follower;
import com.pedropathing.follower.ManualDrive;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;

public class Drivetrain{
    Follower f;
    HardwareMap h;
    Gamepad gp1;
    Gamepad gp2;
    Telemetry t;
    //Drivetrain constructor
    Drivetrain(Follower follower, HardwareMap hardwareMap, Gamepad gamepad1, Gamepad gamepad2, Telemetry telemetry){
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
    public double l = 7.75;
    public double w = 7.75;
    public Pose odometryResetPose = new Pose(24 + l,w,0);
    public void odometryReset(){
        if (gp1.startWasPressed()){
            f.setPose(odometryResetPose);
            f.hold(odometryResetPose);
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

    // Auto Aiming
    final double shooterOffset = 3.5; //inches
    double hd;
    double dx;
    double dy;
    double da;
    double ax = 62
            ;
    double ay = 55;

    private int getHive() {
        return (y < 72) ? 0 : 1;
    }
    public void tuneAimpointControl() {
        if (gp2.dpadRightWasPressed()) {
            ax -= 1;
        }
        if (gp2.dpadLeftWasPressed()) {
            ax -= 1;
        }
        if (gp2.dpadUpWasPressed()) {
            ay += 1;
        }
        if (gp2.dpadDownWasPressed()) {
            ay -= 1;
        }
    }
    public void updateAimpoint() {
        hd = Math.toDegrees(heading);
        dx = ax - x - (Math.cos(Math.toRadians(hd)) * shooterOffset);
        dy = (ay + ((92 - ay) * getHive())) - y - (Math.sin(Math.toRadians(hd)) * shooterOffset);
        dy += Math.signum(dy) * Math.abs(dx/12); //shifts aimpoint as x grows farther from hive
    }
    private double getHiveAngle() { //returns angle in degrees
        da = Math.toDegrees(Math.atan2(dy,dx));
        if (hd - da < 180) {
            return (hd - da);
        } else {
            return (-360 + (hd - da));
        }
    }
    private double getHiveDistance() { //returns distance in metres
        return (Math.hypot(dy, dx)) / 39.37;
    }
}
