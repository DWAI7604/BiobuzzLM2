package org.firstinspires.ftc.teamcode.Mechanisms.Shooter;

import com.qualcomm.robotcore.hardware.Servo;

public class Turret {
    private final Servo turret1;
    private final Servo turret2;
    private double currPos;
    private double currAngle;
    private double range;

    public Turret(Servo t1, Servo t2){
        //Var Inits
        range = 360;
        currPos = 0.5;
        currAngle = currPos*range;

        //Servo Inits
        turret1 = t1;
        turret2 = t2;
    }

    public void positionTurret(double p){
        turret1.setPosition(p);
        turret2.setPosition(p);
        currPos = p;
    }

    public void aimTurret(double angle){
        positionTurret(angle/range +  0.5);
        currAngle = angle;
    }

    public double getTurretPos(){
        return currPos;
    }

    public double getCurrAngle(){
        return currAngle;
    }

    public double getRange() {
        return range;
    }

    public void setRange(double r){
        range = r;
    }
}
