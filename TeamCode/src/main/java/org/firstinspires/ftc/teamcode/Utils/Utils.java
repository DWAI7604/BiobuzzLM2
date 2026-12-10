package org.firstinspires.ftc.teamcode.Utils;

import com.qualcomm.robotcore.hardware.Gamepad;

import org.firstinspires.ftc.teamcode.Mechanisms.Taker.Depollinator;
import org.opencv.core.Mat;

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
    static double ax = 5;
    static double ay = 55;
    static double vx = 0;
    static double vy = 0;

    public static double e(double d) {return Math.pow(10, d);}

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

    public static void syncVel(double vx, double vy){
        Utils.vx = vx;
        Utils.vy = vy;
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

    public static void SOTMAimpoint(){
        double mx = ax + vx*1.3;
        double my = ay + vy*1.3;
        hd = Math.toDegrees(heading);
        dx = mx - x - (Math.cos(Math.toRadians(hd)) * shooterOffset);
        dy = (my + ((92 - my) * getHive())) - y - (Math.sin(Math.toRadians(hd)) * shooterOffset);
        dy += Math.signum(dy) * Math.abs(dx/12); //shifts aimpoint as x grows farther from hive
    }

    //Returns the angle in degrees wrapped between 0 and 360 from the bot to the hive
    public static double getHiveAngle() { //returns angle in degrees
        SOTMAimpoint();
        da = (Math.toDegrees(Math.atan2(dy,dx)) + 90)%360;
        return (hd - da);
    }
    //Returns the absolute distance from the bot to hive, as the hypotenuse of a triangle with legs dx and dy
    public static double getHiveDistance() { //returns distance in metres
        return Math.hypot(dy, dx);
    }
    public static double getFlywheelTarget() {
        double[] fCoefficients = {
                (3.08 * e(6)),(-4.014 * e(7)),(2.348 * e(8)),
                (-8.14 * e(8)),(1.857 * e(9)),(-2.928 * e(9)),
                (3.253 * e(9)),(-2.548 * e(9)),(1.379 * e(9)),
                (-4.916 * e(8)), (1.044 * e(8)),(-1.02 * e(7)),
                (7.287 * e(4))
        };
        int fDegree = fCoefficients.length; //degree of polynomial fit
        double d = getHiveDistance();
        double targetVelocity = 0.0;
        for (int i = 0; i < fDegree; i++) {
            targetVelocity += fCoefficients[fCoefficients.length - 1 -i] * Math.pow(d,(i + 1));
        }
        return targetVelocity;
        //double x = getHiveDistance();
        //return (-5456 * e(x,4)) + (2.467 * e(4) * e(x,3)) + (-4.092 * e( 4) * e(x, 2)) + ((2.958 * e( 4) * x) + (-5896));
    }

    public static double getHoodTarget() {
        double d = getHiveDistance();
        double[] hCoefficients = {
                (-3.195 * e(4)),(4.551 * e(5)),(-2.94 * e(6)),
                (1.139 * e(7)),(-2.947 * e(7)),(5.361 * e(7)),
                (-7.03 * e(7)),(6.694 * e(7)),(-4.591 * e(7)),
                (2.211 * e(7)),(-7.099 * e(6)),(1.363 * e(6)),
                (-1.184 * e(5))
        };
        int hDegree = hCoefficients.length;


        double targetPosition = 0.0;
        for (int i = 0; i < hDegree; i++) {
            targetPosition += hCoefficients[hCoefficients.length - i - 1] * Math.pow(d,(i + 1));
        }
        return targetPosition;
        //double x = getHiveDistance();
        //return ((-7.776 * e(x,4)) + (31.48 * e(x, 3)) + (-46.06 * e(x, 2)) + (28.38 * x) + (-5.247)) < 0 ?0 : ((-7.776 * e(x,4)) + (31.48 * e(x, 3)) + (-46.06 * e(x, 2)) + (28.38 * x) + (-5.247));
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
