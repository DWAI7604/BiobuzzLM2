package org.firstinspires.ftc.teamcode.Mechanisms.Shooter;

import com.pedropathing.ivy.Command;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.Utils.Hardware.HwServo;

public class Turret {
    HwServo turretRight;
    HwServo turretLeft;
    Turret turret;
    private double lastPosition;
    private double lastAngle;

    private double upper;
    private double lower;
    public Command cmdIdle;

    public Turret(Servo tr, Servo tl){
        //Var Inits
        lastPosition = 0.5;
        lastAngle = lastPosition * (RANGE - MIN_ANGLE);

        //Servo Inits
        turretRight = new HwServo(tr);
        turretLeft = new HwServo(tl);

        //Commands
        commands();
    }

    public void setPosition(double p) {
        turretRight.setPosition(p);
        turretLeft.setPosition(p);
        lastPosition = p;
    }

    private static double MID_POSITION = 0.455;
    private static double MIN_ANGLE = 182;
    private static double MAX_ANGLE = 222;
    private static double RANGE = Math.abs(MIN_ANGLE) + Math.abs(MAX_ANGLE);

    public double getPositionToAngle(double p) {
        return (p - 0.5) * RANGE;
    }

    //angles the turret using a passed value from -1/2 RANGE to 1/2 RANGE
    public void aimTurret(double angle){
        setPosition(angle/RANGE +  0.5);
        lastAngle = angle;
    }

    public double getPosition(){
        return turretLeft.getPosition();
    }

    public double getAngle(){
        return lastAngle;
    }

    public double getRange() {return RANGE;}

    public void setRange(double r){
        RANGE = r;
    }
    public void increment(int i) {
        turretRight.increment(i);
        turretLeft.increment(i);
    }

    public void setRange(double l, double u){
        turretRight.setRange(l,u);
        turretLeft.setRange(l,u);
    }

    public void setUpper(double u){
        upper = u;
    }

    public void setLower(double l){
        lower = l;
    }

    public double[] getScale(){
        return new double[] {lower,upper};
    }

    public void idle(){
        setPosition(0.5);
    }

    private void commands(){
        cmdIdle = cmdAim(0);
    }

    public Command cmdAim(double a){
        return Command.build()
                .setStart(() -> aimTurret(a))
                .setDone(() -> true)
                .requiring(turret);
    }

    //Middle Pos is 0.455
    public void setAngle(double a){
        double position = MID_POSITION + Math.min((a/MIN_ANGLE) * MID_POSITION, 0)
                - Math.max((a/MAX_ANGLE) * MID_POSITION, 0);
        setPosition(position);
    }
}
