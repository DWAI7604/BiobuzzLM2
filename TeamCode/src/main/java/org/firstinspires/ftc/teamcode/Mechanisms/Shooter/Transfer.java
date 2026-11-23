package org.firstinspires.ftc.teamcode.Mechanisms.Shooter;

import com.pedropathing.ivy.Command;
import com.qualcomm.robotcore.hardware.DcMotorEx;

public class Transfer {
    private final DcMotorEx transfer;
    private double idleTransferSpeed;
    private double activeTransferSpeed;
    private double transferSpeed;
    public Command cmdStop;
    public Command cmdIdle;
    public Command cmdActive;

    public Transfer(DcMotorEx t){
        transfer = t;
        setIdleSpeed(0.3);
        setActiveSpeed(0.7);
    }

    private void setPower(double p){
        if (p != transferSpeed){
            transfer.setPower(p);
            transferSpeed = p;
        }
    }
    public void idle(){
        setPower(idleTransferSpeed);
    }

    public void active(){
        setPower(activeTransferSpeed);
    }

    public void stop() {
        setPower(0);
    }


    public double getPower(){
        return transfer.getPower();
    }


    public void setIdleSpeed(double s){
        idleTransferSpeed = s;
    }

    public void setActiveSpeed(double s){
        activeTransferSpeed = s;
    }

    public void commands(){
        cmdIdle = Command.build()
                .setStart(this::idle)
                .setDone(() -> true)
                .requiring(transfer);

        cmdActive = Command.build()
                .setStart(this::active)
                .setDone(() -> true)
                .requiring(transfer);

        cmdStop = Command.build()
                .setStart(this::stop)
                .setDone(() -> true)
                .requiring(transfer);
    }
}
