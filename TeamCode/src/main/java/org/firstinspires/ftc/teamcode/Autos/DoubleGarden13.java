/*package org.firstinspires.ftc.teamcode.Autos;

import com.pedropathing.api.Paths;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.groups.Groups.deadline;
import static com.pedropathing.ivy.groups.Groups.parallel;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.pedropathing.paths.interpolator.Interpolator;

import org.firstinspires.ftc.teamcode.Robot;

@Autonomous(name = "1:3 Double Garden", group = "Autonomous")
public class DoubleGarden13 extends LinearOpMode {

    private Follower f;
    Robot bot;

    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(41.25, 8.5, -90);
    private final Pose startGarden = poseFactory.of(6.75, 8.5, -90);
    private final Pose startGardenControl1 = poseFactory.of(6.75, 22.75, 0);
    private final Pose gardenPush = poseFactory.of(12.75, 88.75, -90);
    private final Pose gardenPushControl1 = poseFactory.of(24.75, 69.75, 0);
    private final Pose gardenPushControl2 = poseFactory.of(3.75, 57.75, 0);
    private final Pose gardenPushControl3 = poseFactory.of(5.75, 58.75, 0);
    private final Pose gardenPushSegment1Heading = poseFactory.of(12.75, 88.75, -90);
    private final Pose gardenPushSegment2Start = poseFactory.of(12.75, 88.75, -90);
    private final Pose gardenPushSegment2End = poseFactory.of(12.75, 88.75, -100);
    private final Pose gardenPushSegment4Start = poseFactory.of(12.75, 88.75, -81.9982);
    private final Pose gardenPushSegment4End = poseFactory.of(12.75, 88.75, -90);
    private final Pose gardenPushSegment5Heading = poseFactory.of(12.75, 88.75, -90);
    private final Pose pushHive2 = poseFactory.of(32.75, 128.75, 90);
    private final Pose pushHive2Control1 = poseFactory.of(32.75, 74.75, 0);
    private final Pose pushHive2Segment1Start = poseFactory.of(32.75, 128.75, -90);
    private final Pose pushHive2Segment1End = poseFactory.of(32.75, 128.75, 67);
    private final Pose hive2Flower2 = poseFactory.of(46.75, 125.75, 90);
    private final Pose hive2Flower2Control1 = poseFactory.of(46.75, 113.75, 0);
    private final Pose flower2Flower1 = poseFactory.of(13.75, 46.75, 180);
    private final Pose flower2Flower1Control1 = poseFactory.of(30.75, 116.75, 0);
    private final Pose flower2Flower1Control2 = poseFactory.of(30.75, 46.75, 0);
    private final Pose flower2Flower1Segment1Start = poseFactory.of(13.75, 46.75, 90);
    private final Pose flower2Flower1Segment1End = poseFactory.of(13.75, 46.75, -108);
    private final Pose flower2Flower1Segment3Start = poseFactory.of(13.75, 46.75, -106.0917);
    private final Pose flower2Flower1Segment3End = poseFactory.of(13.75, 46.75, 180);
    private final Pose flower2Flower1Segment4Heading = poseFactory.of(13.75, 46.75, 180);
    private final Pose flower1Hive2 = poseFactory.of(32.75, 128.75, -90);
    private final Pose flower1Hive2Control1 = poseFactory.of(32.75, 46.75, 0);
    private final Pose hive2Base = poseFactory.of(10.75, 119.75, 0);
    private final Pose hive2BaseControl1 = poseFactory.of(10.75, 134.75, 0);
    private final Pose hive2BaseSegment1Start = poseFactory.of(10.75, 119.75, -90);
    private final Pose hive2BaseSegment1End = poseFactory.of(10.75, 119.75, 0);
    private final Pose hive2BaseSegment2Heading = poseFactory.of(10.75, 119.75, 0);

    // Autonomous routine
    public Command autoRoutine() {
        return sequential(
                bot.cmdStart,
                bot.cmdBlockerDown,
                waitMs(250),
                bot.cmdIdleShooter,
                bot.cmdIntake,
                waitMs(100),
                bot.cmdShoot,
                deadline(waitMs(3000),follow(f, startGarden())),
                bot.cmdNulltake,
                deadline(waitMs(5000),follow(f, gardenPush())),
                follow(f, pushHive2()),
                bot.cmdDepollinatorDown,
                bot.cmdIntake,
                bot.cmdShoot,
                deadline(waitMs(3000),follow(f, hive2Flower2())),
                bot.cmdShoot,
                bot.cmdNulltake,
                parallel(
                        deadline(waitMs(6000),follow(f, flower2Flower1())),
                        sequential(waitMs(250), bot.cmdDepollinatorUp),
                        sequential(waitMs(1000), bot.cmdDepollinatorDown),
                        sequential(waitMs(1250), bot.cmdIntake)),
                parallel(
                        follow(f, flower1Hive2()),
                        sequential(waitMs(250), bot.cmdDepollinatorUp)),
                bot.cmdShoot,
                bot.cmdStop,
                follow(f, hive2Base())
        );
    }

    @Override
    public void runOpMode() {
        bot = new Robot(hardwareMap,gamepad1,gamepad2,telemetry);
        bot.commands();
        Scheduler.reset();
        f = bot.follower;
        f.setPose(start);
        f.update();

        waitForStart();
        bot.start();
        schedule(autoRoutine());

        while (opModeIsActive()) {
            bot.positionUpdate();
            bot.updateAimpoint();
            f.update();
            Scheduler.execute();

            telemetry.addData("x", f.pose().x());
            telemetry.addData("y", f.pose().y());
            telemetry.addData("heading", f.pose().heading());

            if (f.currentPath() != null) {
                telemetry.addData("Current path distance remaining", f.distanceToEndpoint());
                telemetry.addData("Path number", f.pathIndex());
            }

            telemetry.update();
        }
        bot.stop();
    }

    public Path startGarden() {
        return Paths.curve(start, startGardenControl1, startGarden).constant(startGarden);
    }

    public Path gardenPush() {
        return Paths.curve(startGarden, gardenPushControl1, gardenPushControl2, gardenPushControl3, gardenPush).heading(Interpolator.piecewise().until(0.0699, Interpolator.constant(gardenPushSegment1Heading)).until(0.2231, Interpolator.linear(gardenPushSegment2Start, gardenPushSegment2End)).until(0.5236, Interpolator.tangent.reverse()).until(0.7032, Interpolator.linear(gardenPushSegment4Start, gardenPushSegment4End)).until(1, Interpolator.constant(gardenPushSegment5Heading)));
    }

    public Path pushHive2() {
        return Paths.curve(gardenPush, pushHive2Control1, pushHive2).heading(Interpolator.piecewise().until(0.2968, Interpolator.linear(pushHive2Segment1Start, pushHive2Segment1End)).until(1, Interpolator.tangent));
    }

    public Path hive2Flower2() {
        return Paths.curve(pushHive2, hive2Flower2Control1, hive2Flower2).constant(hive2Flower2);
    }

    public Path flower2Flower1() {
        return Paths.curve(hive2Flower2, flower2Flower1Control1, flower2Flower1Control2, flower2Flower1).heading(Interpolator.piecewise().until(0.3214, Interpolator.linear(flower2Flower1Segment1Start, flower2Flower1Segment1End)).until(0.7297, Interpolator.tangent).until(0.9433, Interpolator.linear(flower2Flower1Segment3Start, flower2Flower1Segment3End)).until(1, Interpolator.constant(flower2Flower1Segment4Heading)));
    }

    public Path flower1Hive2() {
        return Paths.curve(flower2Flower1, flower1Hive2Control1, flower1Hive2).reverseTangent();
    }

    public Path hive2Base() {
        return Paths.curve(flower1Hive2, hive2BaseControl1, hive2Base).heading(Interpolator.piecewise().until(0.707, Interpolator.linear(hive2BaseSegment1Start, hive2BaseSegment1End)).until(1, Interpolator.constant(hive2BaseSegment2Heading)));
    }
}
*/