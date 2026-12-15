package org.firstinspires.ftc.teamcode.Mechanisms.Shooter;

import com.pedropathing.ivy.Command;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.Utils.Hardware.HwServo;

import java.util.OptionalDouble;

public class Hood {
    private static double MIN = 0.6;
    private static double MAX = 0.95;
    private final static double IDLE_POSITION = 0.75;
    double targetPosition = IDLE_POSITION;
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
    public HwServo servo() {return hood;}

    public void idle(){
        hood.setPosition(IDLE_POSITION);
    }
    public void setTargetPosition(double t) {targetPosition = t;}
    public boolean isReady() {
        if (hood.getPosition() < targetPosition - 0.05 || hood.getPosition() > targetPosition + 0.05) {
            return false;
        } else {
            return true;
        }
    }

    public Command cmdSetHood(double p){
        return Command.build()
                .setStart(() -> setPosition(p))
                .setDone(() -> true)
                .requiring(hood);
    }


}
