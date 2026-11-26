package org.firstinspires.ftc.teamcode.Utils.Hardware;

import com.qualcomm.robotcore.hardware.Servo;

public class HwServo {
    Servo servo;
    double lastPosition = 0.0;
    private static double INCREMENT = 0.01;
    public HwServo(Servo s) {
        servo = s;}

    public void setRange(double min, double max) {servo.scaleRange(min, max);}
    public void setDirection(Servo.Direction d) {servo.setDirection(d);}
    public void setPosition(double p) {
        if (lastPosition != p && (p >= 0 && p <= 1)) {
            servo.setPosition(p);
            lastPosition = p;
        }
    }
    public void increment(int i) {setPosition(getPosition() + (i * INCREMENT));}
    public void setIncrement(double i) {INCREMENT = i;}
    public double getPosition() {return lastPosition;}
    public Servo getServo() {return servo;}
}
