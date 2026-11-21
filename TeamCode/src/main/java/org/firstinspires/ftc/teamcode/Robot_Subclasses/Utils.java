package org.firstinspires.ftc.teamcode.Robot_Subclasses;

public class Utils {
    public static double x;
    public static double y;
    public static double heading;
    public static double shooterOffset = 3.5; //inches
    static double hd;
    static double dx;
    static double dy;
    static double da;
    static double ax = 62;
    static double ay = 55;
    public static int getHive() {
        return (y < 72) ? 0 : 1;
    }
    

    public static void updateAimpoint() {
        hd = Math.toDegrees(heading);
        dx = ax - x - (Math.cos(Math.toRadians(hd)) * shooterOffset);
        dy = (ay + ((92 - ay) * getHive())) - y - (Math.sin(Math.toRadians(hd)) * shooterOffset);
        dy += Math.signum(dy) * Math.abs(dx/12); //shifts aimpoint as x grows farther from hive
    }
    public static double getHiveAngle() { //returns angle in degrees
        da = Math.toDegrees(Math.atan2(dy,dx));
        if (hd - da < 180) {
            return (hd - da);
        } else {
            return (-360 + (hd - da));
        }
    }
    public static double getHiveDistance() { //returns distance in metres
        return (Math.hypot(dy, dx)) / 39.37;
    }
}
