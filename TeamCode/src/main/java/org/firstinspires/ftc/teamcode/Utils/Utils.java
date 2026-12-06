package org.firstinspires.ftc.teamcode.Utils;

import com.qualcomm.robotcore.hardware.Gamepad;

import org.firstinspires.ftc.teamcode.Mechanisms.Taker.Depollinator;

public class Utils {
    //Drivetrain -> Shooter variables
    private static double x;
    private static double y;
    private static double heading;
    private final static double shooterOffset = 0; //inches
    static double hd;
    static double dx;
    static double dy;
    static double da;
    static double ax = 62;
    static double ay = 55;

    //Returns the current closest alliance specific Hive
    public static int getHive() {
        return (y < 72) ? 0 : 1;
    }

    //Synchronizes the Utils hive calculations with the passed x,y and heading
    public static void syncPose(double x, double y, double heading){
        Utils.x = x;
        Utils.y = y;
        Utils.heading = heading;
    }

    //Method override to return the x,y and heading information
    public static double[] syncPose(){
        return new double[] {x,y,heading};
    }

    //Updates the hive distance and angle measurements within Utils
    public static void updateAimpoint() {
        hd = Math.toDegrees(heading);
        dx = ax - x - (Math.cos(Math.toRadians(hd)) * shooterOffset);
        dy = (ay + ((92 - ay) * getHive())) - y - (Math.sin(Math.toRadians(hd)) * shooterOffset);
        dy += Math.signum(dy) * Math.abs(dx/12); //shifts aimpoint as x grows farther from hive
    }

    //Returns the angle in degrees wrapped between 0 and 360 from the bot to the hive
    public static double getHiveAngle() { //returns angle in degrees
        updateAimpoint();
        da = Math.toDegrees(Math.atan2(dy,dx));
        return (hd - da);

    }
    public static double getFlywheelTarget() {
        double[] fCoefficients = {1.0,2.0,3.0}; //placeholders
        int fDegree = fCoefficients.length; //degree of polynomial fit

        double targetVelocity = 0.0;
        for (int i = 0; i < fDegree; i++) {
            targetVelocity += fCoefficients[i] * Math.pow(getHiveDistance(),(i + 1));
        }
        return targetVelocity;
    }


    public static double getHoodTarget() {
        double[] hCoefficients = {1.0,2.0,3.0};
        int hDegree = hCoefficients.length;

        double targetPosition = 0.0;
        for (int i = 0; i < hDegree; i++) {
            targetPosition += hCoefficients[i] * Math.pow(getHiveDistance(),(i + 1));
        }
        return targetPosition;
    }

    //Returns the absolute distance from the bot to hive, as the hypotenuse of a triangle with legs dx and dy
    public static double getHiveDistance() { //returns distance in metres
        return Math.hypot(dy, dx) / 39.37;
    }

    public static void tuneHivePoint(Gamepad gamepad2){
        if (gamepad2.dpadRightWasPressed()) {
            ax -= 1;
        }
        if (gamepad2.dpadLeftWasPressed()) {
            ax -= 1;
        }
        if (gamepad2.dpadUpWasPressed()) {
            ay += 1;
        }
        if (gamepad2.dpadDownWasPressed()) {
            ay -= 1;
        }

    }

    //Depollinator Variables
    public static Depollinator.Mode depollinatorMode = null;
}
