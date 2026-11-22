package org.firstinspires.ftc.teamcode.Mechanisms.Shooter;

import com.qualcomm.robotcore.hardware.DcMotorEx;

public class Transfer {
    private final DcMotorEx transfer;
    private double idleTransferSpeed;
    private double activeTransferSpeed;
    private double transferSpeed;
    private int transferDirection;

    public Transfer(DcMotorEx t){
        transfer = t;
        setIdleSpeed(0.3);
        setActiveSpeed(0.7);
        setDirection(1);
    }

    private void setPower(double p){
        if (p != transferSpeed){
            transfer.setPower(p);
        }
    }
    public void idle(){
        if (transferSpeed != idleTransferSpeed) {
            transfer.setPower(idleTransferSpeed * transferDirection);
            transferSpeed = idleTransferSpeed * transferDirection;
        }
    }
    public void active(){
        if (transferSpeed != activeTransferSpeed) {
            transfer.setPower(activeTransferSpeed * transferDirection);
            transferSpeed = activeTransferSpeed * transferDirection;
        }
    }

    public void reverse(){
        transferDirection *= -1;
    }
    public void setDirection(int d){
        transferDirection = d;
    }
    public double getPower(){
        return transfer.getPower();
    }

    public int getDirection(){
        return transferDirection;
    }

    public void setIdleSpeed(double s){
        idleTransferSpeed = s;
    }

    public void setActiveSpeed(double s){
        activeTransferSpeed = s;
    }

}
