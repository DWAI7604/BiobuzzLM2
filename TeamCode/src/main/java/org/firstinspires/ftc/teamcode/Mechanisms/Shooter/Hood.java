package org.firstinspires.ftc.teamcode.Mechanisms.Shooter;

import com.pedropathing.ivy.Command;
import com.qualcomm.robotcore.hardware.Servo;

public class Hood {
    private double position;
    private final Servo hood;
    private double upper;
    private double lower;
    private double idlePosition;
    public Command cmdIdleHood;

    public Hood(Servo h){
        //Passed Servo
        hood = h;

        //Initialize the position and Scale
        scale(0.2,0.625);
        position = 0.5;
        setPosition(position);

        //Commands
        cmdIdleHood = Command.build()
                .setStart(this::idle)
                .setDone(() -> true)
                .requiring(hood);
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

    public Command cmdSetHood(double p){
        return Command.build()
                .setStart(() -> setPosition(p))
                .setDone(() -> true)
                .requiring(hood);
    }


}
