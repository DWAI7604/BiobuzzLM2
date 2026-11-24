/*package org.firstinspires.ftc.teamcode.Autos;

import static com.pedropathing.api.Paths.*;
import com.pedropathing.api.Paths;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.*;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.Robot;

@Autonomous(name = "Park + Push", group = "Autonomous")
public class ParkAndPush extends LinearOpMode {

    private Follower f;
    Robot bot;

    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(6.75, 65.25, 0);
    private final Pose startBase = poseFactory.of(12, 96, 0);

    // Autonomous routine
    public Command autoRoutine() {
        return sequential(
                follow(f, startBase())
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

    public Path startBase() {
        return Paths.line(start, startBase).constant(startBase);
    }
}
*/