# Swerve module bench | WPILib 2026 | Team 11098

## ⚠️ ATTENTION AUX CAN ID

**Vérifie chaque CAN ID dans REV Hardware Client avant de déployer.** Un mauvais ID peut faire bouger le mauvais moteur. Fais le premier essai robot sur cales, roues en l'air.

IDs utilisés par cette branche (`src/main/java/frc/robot/ModuleControl.java`) :

| Module | Traction | Direction |
| --- | --- | --- |
| Avant gauche | 8 | 7 |
| Avant droite | 6 | 5 |
| Arrière gauche | 2 | 1 |
| Arrière droite | 4 | 3 |

**Les IDs ne sont pas les mêmes** dans la branche `swerve-encodeur-roue`.

Open this folder in WPILib VS Code. This is a standalone Teleop diagnostic, never a floor drive program. Deploy Robot Code replaces the running project on the roboRIO. To return to the full robot, disable and redeploy Swerve-Teleop-CANcoder.

## Prepare with power off

Secure the robot on stable stands with all wheels off the ground. Confirm free steering travel and cable clearance. Keep people clear. Resolve any wiring or power faults first. Check that all devices are brushless SPARK MAX controllers with unique IDs as below and no other devices follow them. These settings come from the original project. Inversion is enabled for the two left drives and all steering motors. The test requests brake mode and 20 A smart current limits without persisting its configuration.

| Hold | Corner | Drive CAN | Steer CAN |
| --- | --- | --- | --- |
| A | Front left | 8 | 7 |
| B | Front right | 6 | 5 |
| X | Back left | 2 | 1 |
| Y | Back right | 4 | 3 |

## Run one motor per press

1. With Driver Station disabled, verify the Logitech gamepad in slot 0, XInput mode. Check buttons 1-4 and axes 1 (left Y), 4 (right X). In SmartDashboard check Bench/Left Y, Bench/Right X, and Bench/Button mask (A=1, B=2, X=4, Y=8).
2. With both sticks centered and buttons released, enable Teleoperated. Look for Ready in Bench/Status.
3. Hold one face button with sticks centered until armed. Move only one stick gently. Left up/down rolls the wheel (10% duty maximum, 2 seconds). Right left/right turns the module (5% duty maximum, 0.35 seconds). These are open-loop commands, not speed or angle limits. No CANcoders or gyro are used. There is no automatic centering.
4. Release the button to stop. Disable immediately if motion is unexpected. Release all face buttons and center both sticks between pulses. Disable before approaching the robot. Avoid repeated steering in one direction that could twist cables.
5. Bench/Active CAN ID is zero when stopped. Bench/Duty shows the request. Bench/<ID>/Config, Healthy and Applied show controller status, not measured wheel travel. Check wiring and configuration with power off if needed. Restart after resolving a configuration failure.

The selected motor must pass its configuration and health checks. An unrelated faulty module does not block other corners. The test only checks individual motor response, not steering calibration or drivetrain readiness. Run gradlew.bat test to repeat software tests.
