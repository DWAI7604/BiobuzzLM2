package org.firstinspires.ftc.teamcode.Mechanisms.Shooter;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.seattlesolvers.solverslib.controller.PIDFController;

import org.firstinspires.ftc.teamcode.pedro.Constants;

public class Flywheel {
    private double TPS = -1;
    private final DcMotorEx flywheel1;
    private final DcMotorEx flywheel2;
    private double idleTPS;


    public Flywheel(DcMotorEx f1, DcMotorEx f2){
        //Motor Inits
        flywheel1 = f1;
        flywheel2 = f2;

        //Configs
        flywheel1.setDirection(DcMotorEx.Direction.REVERSE);
        flywheel2.setDirection(DcMotorEx.Direction.FORWARD);
        flywheel1.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        flywheel2.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
    }

    public void setTPS(double t){
        if ((TPS != -1 )&& (Math.floor(TPS*10)) != TPS*10) {
            flywheel1.setVelocity(t);
            flywheel2.setVelocity(t);
            TPS = t;
        }
    }

    public double getTPS(){
        return TPS;
    }

    public double measureTPS(){
        return (flywheel1.getVelocity() + flywheel2.getVelocity()) / 2;
    }

    private void idle(){
        setTPS(idleTPS);
    }
    private void setIdleTPS(double t){
        idleTPS = t;
    }
}
