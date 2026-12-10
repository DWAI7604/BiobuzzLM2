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
    static double ax = 62;
    static double ay = 55;
    static double vx = 0;
    static double vy = 0;

    public static double p(double n, double d) {return Math.pow(n, d);}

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
        double mx = ax + vx;
        double my = ay + vy;
        hd = Math.toDegrees(heading);
        dx = mx - x - (Math.cos(Math.toRadians(hd)) * shooterOffset);
        dy = (my + ((92 - my) * getHive())) - y - (Math.sin(Math.toRadians(hd)) * shooterOffset);
        dy += Math.signum(dy) * Math.abs(dx/12); //shifts aimpoint as x grows farther from hive
    }

    //Returns the angle in degrees wrapped between 0 and 360 from the bot to the hive
    public static double getHiveAngle() { //returns angle in degrees
        updateAimpoint();
        da = (Math.toDegrees(Math.atan2(dy,dx)) + 90)%360;
        return (hd - da);

    }
    public static double getFlywheelTarget() {
        /*double[] fCoefficients = {(-0.002271),(0.4044),(26.4),(751.3),(-5896)}; //placeholders
        int fDegree = fCoefficients.length; //degree of polynomial fit

        double targetVelocity = 0.0;
        for (int i = 0; i < fDegree; i++) {
            targetVelocity += fCoefficients[fCoefficients.length - 1 -i] * Math.pow(x,(i + 1));
        }
        return targetVelocity;*/
        double x = getHiveDistance();
        return (-5456 * p(x,4)) + (2.467 * p(10,4) * p(x,3)) + (-4.092 * p(10, 4) * p(x, 2)) + ((2.958 * p(10, 4) * x) + (-5896));
    }

    public static double getHoodTarget() {
        /*double[] hCoefficients = {(-3.237 * Math.pow(10,-6)),(0.0005158),(-0.02972),(0.7209),(-5.247)};
        int hDegree = hCoefficients.length;


        double targetPosition = 0.0;
        for (int i = 0; i < hDegree; i++) {
            targetPosition += hCoefficients[hCoefficients.length - i - 1] * Math.pow(x,(i + 1));
        }
        return targetPosition;*/
        double x = getHiveDistance();
        return ((-7.776 * p(x,4)) + (31.48 * p(x, 3)) + (-46.06 * p(x, 2)) + (28.38 * x) + (-5.247)) < 0 ?
                0 : ((-7.776 * p(x,4)) + (31.48 * p(x, 3)) + (-46.06 * p(x, 2)) + (28.38 * x) + (-5.247));
    }

    //Returns the absolute distance from the bot to hive, as the hypotenuse of a triangle with legs dx and dy
    public static double getHiveDistance() { //returns distance in metres
        return Math.hypot(dy, dx) * 0.0254;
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
