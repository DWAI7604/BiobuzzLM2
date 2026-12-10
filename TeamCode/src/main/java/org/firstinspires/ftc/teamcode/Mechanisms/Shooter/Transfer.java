package org.firstinspires.ftc.teamcode.Mechanisms.Shooter;

import com.pedropathing.ivy.Command;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.VoltageSensor;

import org.firstinspires.ftc.teamcode.Utils.Hardware.HwMotor;

public class Transfer {
    public enum Mode {
        IDLE,
        ACTIVE,
        STOPPED,
        FLUSH
    }
    HwMotor transfer;
    VoltageSensor voltageSensor;
    private static double IDLE_POWER = 0.12;
    private static double ACTIVE_POWER = 0.55;
    private static double FLUSH_POWER = -0.9;
    public Command cmdStop;
    public Command cmdIdle;
    public Command cmdActive;
    Mode mode = Mode.STOPPED;

    public Transfer(HardwareMap hardwareMap){
        transfer = new HwMotor(hardwareMap.get(DcMotorEx.class, "transfer"));
        voltageSensor = hardwareMap.get(VoltageSensor.class, "Control Hub");
        transfer.setControlMode(HwMotor.ControlMode.RUN_BUILTIN_CONTROL);
        transfer.setEncoderMode(DcMotor.RunMode.RUN_USING_ENCODER);
        transfer.setMaxVelocity(2100.0);
    }

    public void update() {
        transfer.updateFilter();
        switch (mode) {
            case IDLE -> transfer.setPosition(HwMotor.Type.POWER, voltageCorrection(IDLE_POWER));
            case ACTIVE -> transfer.setPosition(HwMotor.Type.POWER, voltageCorrection(ACTIVE_POWER));
            case STOPPED -> transfer.deenergise();
            case FLUSH -> transfer.setPosition(HwMotor.Type.POWER, voltageCorrection(FLUSH_POWER));
        }
    }
    public void setMode(Mode m) {mode = m;}
    public void toggle() {setMode(mode == Mode.IDLE ? Mode.ACTIVE : Mode.IDLE);}

    private double voltageCorrection(double p) {
        double adjust = 12 / voltageSensor.getVoltage();
        return p * adjust;
    }

    Runnable idle = () -> transfer.setPosition(HwMotor.Type.POWER,IDLE_POWER);
    Runnable active = () -> transfer.setPosition(HwMotor.Type.POWER,ACTIVE_POWER);
    Runnable stop = () -> transfer.deenergise();

    public void setIdlePower(double p) {IDLE_POWER = p;}
    public void setActivePower(double p) {ACTIVE_POWER = p;}

    public HwMotor motor(){return transfer;}
    public Mode mode() {return mode;}
    public double idlePower() {return IDLE_POWER;}
    public double activePower() {return ACTIVE_POWER;}

    public void commands(){
        cmdIdle = Command.build()
                .setExecute(idle)
                .setDone(() -> true)
                .requiring(transfer);

        cmdActive = Command.build()
                .setStart(active)
                .setDone(() -> true)
                .requiring(transfer);

        cmdStop = Command.build()
                .setStart(stop)
                .setDone(() -> true)
                .requiring(transfer);
    }
}
