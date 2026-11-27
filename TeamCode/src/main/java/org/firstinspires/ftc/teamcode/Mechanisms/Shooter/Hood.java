package org.firstinspires.ftc.teamcode.Mechanisms.Shooter;

import com.pedropathing.ivy.Command;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.Utils.Hardware.HwServo;

public class Hood {
    private static double MIN = 0.0;
    private static double MAX = 1.0;
    private final static double IDLE_POSITION = 0.75;
    private final HwServo hood;
    public Command cmdIdleHood;

    public Hood(Servo h){
        //Passed Servo
        hood = new HwServo(h);

        //Initialise the position and Scale
        hood.setRange(MIN, MAX);

        //Commands
        cmdIdleHood = Command.build()
                .setStart(this::idle)
                .setDone(() -> true)
                .requiring(hood);
    }

    public void setPosition(double position) {
        hood.setPosition(position);
    }
    public HwServo getServo() {return hood;}

    public void idle(){
        hood.setPosition(IDLE_POSITION);
    }

    public Command cmdSetHood(double p){
        return Command.build()
                .setStart(() -> setPosition(p))
                .setDone(() -> true)
                .requiring(hood);
    }


}
