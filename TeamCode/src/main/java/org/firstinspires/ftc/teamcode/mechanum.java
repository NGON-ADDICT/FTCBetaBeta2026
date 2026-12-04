package org.firstinspires.ftc.teamcode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;


@TeleOp
public class mechanum extends LinearOpMode{
    DcMotor backLeft;
    DcMotor backRight;
    DcMotor throwWheel;
    DcMotor intake;
    DcMotor frontLeft;
    DcMotor frontRight;
    CRServo windMill;
    CRServo intakeRight;
    CRServo intakeLeft;
    double speed = 0;
    double turn = 0;
    double shoot = 0;
    double inmotor = 0f;
    double inservo = 0f;
    double maxShootPower = 0;
    double defaultMaxPower = .52f;
    double alternateMaxPower = .6f;
    double motorNormalizer =  1;
    double strafe = 0;
    @Override
    public void runOpMode(){
        backLeft = hardwareMap.get(DcMotor.class, "backLeft");
        backRight = hardwareMap.get(DcMotor.class, "backRight");
        throwWheel = hardwareMap.get(DcMotor.class, "throwWheel");
        intake = hardwareMap.get(DcMotor.class, "intake");
        windMill = hardwareMap.get(CRServo.class, "windMill");
        intakeLeft = hardwareMap.get(CRServo.class, "intakeLeft");
        intakeRight = hardwareMap.get(CRServo.class, "intakeRight");
        frontLeft = hardwareMap.get(DcMotor.class, "frontLeft");
        frontRight = hardwareMap.get(DcMotor.class, "frontRight");

        waitForStart();

        backLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        frontLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        frontRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backLeft.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        backRight.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        frontLeft.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        frontRight.setMode(DcMotor.RunMode.RUN_USING_ENCODER);


        while (opModeIsActive()) {
            inmotor = gamepad2.left_trigger;
            inservo = gamepad2.left_bumper ? 1.0f : 0.0f;
            double speed = gamepad1.left_stick_y;
            double turn = gamepad1.right_stick_x;
            double strafe = gamepad1.left_stick_x;
            telemetry.addData("inservo", inservo);
            telemetry.addData("inmotor", inmotor);
            telemetry.addData("shoot", shoot);
            motorNormalizer =    Math.max(Math.abs(speed) + Math.abs(strafe) + Math.abs(turn), 1);
            if(Math.abs(gamepad1.left_stick_y)<0.05){
                speed = 0;
            }
            if(Math.abs(gamepad1.left_stick_x)<0.05){
                strafe = 0;
            }
            if(Math.abs(gamepad1.right_stick_x)<0.05){
                turn = 0;
            }
            if (gamepad2.x) {
                maxShootPower = alternateMaxPower;
                //Sets Speed of Shot
            } else {
                maxShootPower = defaultMaxPower;
            }

            //Checked: Sets shoot speed to the smaller value of either the trigger or the max speed
            //min makes sure the speed never exceeds the max shoot power
            shoot = Math.min(gamepad2.right_trigger, maxShootPower);

            //Creates a Dead Zone to exclude
            if (gamepad2.y){
                throwWheel.setPower(-0.5);
            }else if (shoot > 0.05) {
                throwWheel.setPower(shoot);

            } else {
                throwWheel.setPower(0);
            }
            //Dead Zone turn on intake and side intakes
            if (gamepad2.y){
                intake.setPower(-1);
                intakeLeft.setPower(1);
                intakeRight.setPower(-1);
            } else if(inmotor > 0.05){
                intake.setPower(inmotor);
                intakeLeft.setPower(-.5);
                intakeRight.setPower(.5);
            } else {
                intake.setPower(0);
                intakeLeft.setPower(0);
                intakeRight.setPower(0);
            }



            frontRight.setPower((-speed - strafe + -turn)/motorNormalizer);
            backRight.setPower((speed + -strafe + turn)/motorNormalizer);
            frontLeft.setPower((speed + -strafe - turn)/motorNormalizer);
            backLeft.setPower((-speed - strafe + turn)/motorNormalizer);

            if(gamepad2.y){
                windMill.setPower(-1);
            } else if(inservo > 0.05){
                windMill.setPower(inservo);
            }
            else{
                windMill.setPower(0);
            }
            telemetry.update();
        }
    }
}

