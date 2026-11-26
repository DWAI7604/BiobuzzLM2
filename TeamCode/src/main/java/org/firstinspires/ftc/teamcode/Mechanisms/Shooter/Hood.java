package org.firstinspires.ftc.teamcode.Mechanisms.Shooter;

import com.pedropathing.ivy.Command;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.Utils.Hardware.HwServo;

public class Hood {
    private double position;
    private final HwServo hood;
    private double upper;
    private double lower;
    private double idlePosition;
    public Command cmdIdleHood;

    public Hood(HwServo h){
        //Passed Servo
        hood = h;

        //Initialize the position and Scale
        hood.setRange(0,1);
        hood.setPosition(0.5);

        //Commands
        cmdIdleHood = Command.build()
                .setStart(this::idle)
                .setDone(() -> true)
                .requiring(hood);
    }

    public void setPosition(double position) {
        hood.setPosition(position);
    }

    public void idle(){
        hood.setPosition(idlePosition);
    }

    public Command cmdSetHood(double p){
        return Command.build()
                .setStart(() -> setPosition(p))
                .setDone(() -> true)
                .requiring(hood);
    }


}
