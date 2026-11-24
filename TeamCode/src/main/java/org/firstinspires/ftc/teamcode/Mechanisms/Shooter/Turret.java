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
    private double range;
    private double upper;
    private double lower;
    public Command cmdIdle;

    public Turret(Servo tr, Servo tl){
        //Var Inits
        range = 540;
        lastPosition = 0.5;
        lastAngle = lastPosition * range;

        //Servo Inits
        turretRight = new HwServo(tr);
        turretLeft = new HwServo(tl);

        //Commands
        commands();
    }

    public Turret(HardwareMap hardwareMap) {
        turret = new Turret(hardwareMap.get(Servo.class, "turretRight"),
                hardwareMap.get(Servo.class, "turretLeft"));
    }

    public void setPosition(double p){
        if (p != lastPosition) {
            turretRight.setPosition(p);
            turretLeft.setPosition(p);
        }
        lastPosition = p;
    }

    //angles the turret using a passed value from -1/2 range to 1/2 range
    public void aimTurret(double angle){
        setPosition(angle/range +  0.5);
        lastAngle = angle;
    }

    public double getPosition(){
        return lastPosition;
    }

    public double getAngle(){
        return lastAngle;
    }

    public double getRange() {
        return range;
    }

    public void setRange(double r){
        range = r;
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
}
