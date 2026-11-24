package org.firstinspires.ftc.teamcode.Mechanisms.Shooter;

import com.pedropathing.ivy.Command;
import com.qualcomm.robotcore.hardware.Servo;

public class Turret {
    private final Servo turret1;
    private final Servo turret2;
    private double currPos;
    private double currAngle;
    private double range;
    private double upper;
    private double lower;
    public Command cmdIdle;

    public Turret(Servo t1, Servo t2){
        //Var Inits
        range = 370;
        currPos = 0.5;
        currAngle = currPos*range;

        //Servo Inits
        turret1 = t1;
        turret2 = t2;

        //Commands
        commands();
    }

    public void setPosition(double p){
        if (p != currPos) {
            turret1.setPosition(p);
            turret2.setPosition(p);
        }
        currPos = p;
    }

    //angles the turret using a passed value from -1/2 range to 1/2 range
    public void aimTurret(double angle){
        setPosition(angle/range +  0.5);
        currAngle = angle;
    }

    public double getPos(){
        return currPos;
    }

    public double getAngle(){
        return currAngle;
    }

    public double getRange() {
        return range;
    }

    public void setRange(double r){
        range = r;
    }

    public void scale(double l, double u){
        turret1.scaleRange(l,u);
        turret2.scaleRange(l,u);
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
                .requiring(turret1,turret2);
    }
}
