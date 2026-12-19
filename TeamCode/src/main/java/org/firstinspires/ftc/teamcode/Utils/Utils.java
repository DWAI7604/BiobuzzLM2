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
    static double ax = 60;
    static double ay = 56;
    static double vx = 0;
    static double vy = 0;

    static int hive = 1;

    public static double d(double d) {return Math.pow((getHiveDistance() * 0.0254), d);}

    //Returns the current closest alliance specific Hive
    public static int getHive() {
        if (y < 60){hive = 0;} else if(y > 84) {hive = 1;}
        return hive;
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
        dx = ax - x + (y < 72 ? 0 : 4);
        dy = y < 72 ? ay - y : -(ay - (141.5 - y));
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
        updateAimpoint();
        da = (Math.toDegrees(Math.atan2(dy,dx)) + 90)%360;
        double angle = hd - da;
        if (angle >= 180){
            angle = -360 + angle;
        }
        return (angle);
    }
    //Returns the absolute distance from the bot to hive, as the hypotenuse of a triangle with legs dx and dy
    public static double getHiveDistance() { //returns distance in metres
        return Math.hypot(dy, dx);
    }
    public static double getFlywheelTarget() {
        return ((-82.64 * d(4)) + (536.5 * d(3)) + (-1214 * d(2)) + (1395 * d(1)) + 1347);
    }

    public static double getHoodTarget() {
        return ((-0.001595 * d(4)) + (-0.05679 * d(3)) + (0.3383 * d(2)) + (-0.8969 * d(1)) + 1.451);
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
