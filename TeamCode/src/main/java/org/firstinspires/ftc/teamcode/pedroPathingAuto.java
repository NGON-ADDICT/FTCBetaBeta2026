package org.firstinspires.ftc.teamcode;

import com.pedropathing.api.Paths;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.*;
import static com.pedropathing.ivy.groups.Groups.parallel;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.pedro.Constants;

import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;

@Autonomous(name = "FirstTipShootingWithDelay", group = "Autonomous")
public class pedroPathingAuto extends LinearOpMode {

    private Follower follower;

    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(8.6429, 62.0037, 0);
    private final Pose setupshoot = poseFactory.of(56.5413, 9.6176, 270);
    private final Pose parkStart = poseFactory.of(56.5413, 9.6176, 0);
    private final Pose park1 = poseFactory.of(14.3, 91.5, 270);
    private final Pose parkControl1 = poseFactory.of(0, 70.6, 0);

    CRServo windMill;
    DcMotorEx throwWheel;
    // Autonomous routine
    public Command autoRoutine() {
        return sequential(

                parallel(
                        follow(follower, setupshoot()),
                        instant(() -> throwWheel.setVelocity(1225))
                ),
                waitMs(750),
                instant(() -> windMill.setPower(.4)),
                waitMs(7000),

                instant(() -> windMill.setPower(0)),
                instant(() -> throwWheel.setVelocity(0)),

                follow(follower, park1())
        );
    }

    @Override
    public void runOpMode() {
        Scheduler.reset();
        follower = Constants.create(hardwareMap);
        follower.setPose(start);
        follower.update();
        windMill = hardwareMap.get(CRServo.class, "windMill");
        throwWheel = hardwareMap.get(DcMotorEx.class, "throwWheel");
        waitForStart();
        schedule(autoRoutine());

        while (opModeIsActive()) {
            follower.update();
            Scheduler.execute();

            telemetry.addData("x", follower.pose().x());
            telemetry.addData("y", follower.pose().y());
            telemetry.addData("heading", follower.pose().heading());

            if (follower.currentPath() != null) {
                telemetry.addData("Current path distance remaining", follower.distanceToEndpoint());
                telemetry.addData("Path number", follower.pathIndex());
            }

            telemetry.update();
        }
    }

    public Path setupshoot() {
        return Paths.line(start, setupshoot).linear(start, setupshoot);
    }

    public Path park1() {
        return Paths.curve(parkStart, parkControl1, park1).linear(parkStart, park1);
    }
}
