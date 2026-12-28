package frc.robot;

import edu.wpi.first.math.MathUtil;
import edu.wpi.first.math.filter.SlewRateLimiter;
import edu.wpi.first.wpilibj.TimedRobot;
import edu.wpi.first.wpilibj.XboxController;

/**
 * Swerve SDS MK3 avec 8 SPARK MAX + NEO, sans CANcoder et sans gyroscope.
 *
 * <p>AVANT D'ALLUMER : mets les 4 roues bien droites vers l'avant, engrenages coniques (bevel gears)
 * tous vers la GAUCHE du robot.
 *
 * <p>Manette Xbox :
 *
 * <ul>
 *   <li>Joystick gauche : avancer, reculer, gauche, droite
 *   <li>Joystick droit : tourner
 *   <li>BACK + START, robot DÉSACTIVÉ : la position actuelle des roues devient 0°
 * </ul>
 *
 * <p>Mode Test, robot sur cales :
 *
 * <ul>
 *   <li>Croix haut : roues à 0° (avant)
 *   <li>Croix gauche : roues à 90° (vers la gauche)
 *   <li>Y maintenu : les roues avancent lentement
 * </ul>
 */
public class Robot extends TimedRobot {
  private final Drivetrain drivetrain = new Drivetrain();
  private final XboxController controller = new XboxController(Constants.CONTROLLER_PORT);

  // Accélération progressive : 3 = de 0 à 100 % en 1/3 de seconde
  private final SlewRateLimiter forwardLimiter = new SlewRateLimiter(3.0);
  private final SlewRateLimiter leftLimiter = new SlewRateLimiter(3.0);
  private final SlewRateLimiter rotationLimiter = new SlewRateLimiter(3.0);

  private double testAngle = 0.0;

  @Override
  public void robotPeriodic() {
    drivetrain.updateDashboard();
  }

  @Override
  public void disabledPeriodic() {
    if (controller.getBackButton() && controller.getStartButton()) {
      drivetrain.zeroTurnEncoders();
    }
  }

  @Override
  public void autonomousPeriodic() {
    drivetrain.stop();
  }

  @Override
  public void teleopInit() {
    forwardLimiter.reset(0.0);
    leftLimiter.reset(0.0);
    rotationLimiter.reset(0.0);
  }

  @Override
  public void teleopPeriodic() {
    // Sur la manette, pousser vers l'avant ou la gauche donne une valeur négative, d'où le signe -
    double forward = forwardLimiter.calculate(joystick(-controller.getLeftY()));
    double left = leftLimiter.calculate(joystick(-controller.getLeftX()));
    double rotation = rotationLimiter.calculate(joystick(-controller.getRightX()));

    drivetrain.drive(
        forward * Constants.MAX_SPEED * Constants.SPEED_SCALE,
        left * Constants.MAX_SPEED * Constants.SPEED_SCALE,
        rotation * Constants.MAX_ANGULAR_SPEED * Constants.SPEED_SCALE);
  }

  @Override
  public void testInit() {
    testAngle = 0.0;
  }

  @Override
  public void testPeriodic() {
    if (controller.getPOV() == 0) {
      testAngle = 0.0;
    } else if (controller.getPOV() == 270) {
      testAngle = 90.0;
    }
    double volts = controller.getYButton() ? 1.0 : 0.0;
    drivetrain.runAll(testAngle, volts);
  }

  private static double joystick(double value) {
    return MathUtil.applyDeadband(value, Constants.DEADBAND);
  }
}
