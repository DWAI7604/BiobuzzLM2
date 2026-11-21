package org.firstinspires.ftc.teamcode.Mechanisms.Shooter;

import com.qualcomm.robotcore.hardware.DcMotorEx;

public class Transfer {
    private DcMotorEx transfer;
    private double idleTransferSpeed = 0.3;
    private double activeTransferSpeed = 0.7;
    private double transferSpeed = 0.3;
    private int transferDirection = 1;

    public Transfer(DcMotorEx t){
        transfer = t;
    }

    public void setTransferPower(double p){
        if (p != transferSpeed){
            transfer.setPower(p);
        }
    }
    public void idleTransfer(){
        if (transferSpeed != idleTransferSpeed) {
            transfer.setPower(idleTransferSpeed * transferDirection);
            transferSpeed = idleTransferSpeed * transferDirection;
        }
    }
    public void activeTransfer(){
        if (transferSpeed != activeTransferSpeed) {
            transfer.setPower(activeTransferSpeed * transferDirection);
            transferSpeed = activeTransferSpeed * transferDirection;
        }
    }

    public void reverseTransfer(){
        transferDirection *= -1;
    }
    public double getTransferPower(){
        return transfer.getPower();
    }

    public int getTransferDirection(){
        return transferDirection;
    }

}
