package org.firstinspires.ftc.teamcode.Mechanisms.Shooter;

import com.qualcomm.robotcore.hardware.Servo;

public class Hood {
    private double position;
    private final Servo hood;
    private double upper;
    private double lower;
    private double idlePosition;
    public Hood(Servo h){
        hood = h;
        scale(0.2,0.625);
        position = 0.5;
        setPosition(position);
    }

    public void scale(double l, double u){
        hood.scaleRange(l,u);
        upper = u;
        lower = l;
    }

    public void setUpper(double u){
        hood.scaleRange(lower,u);
    }

    public void setLower(double l){
        hood.scaleRange(l,upper);
    }
    public double[] getScale(){
        return new double[] {lower,upper};
    }

    public void setPosition(double p){
        if (p != position){
            hood.setPosition(p);
            position = p;
        }
    }

    public void idle(){
        setPosition(idlePosition);
    }


}
