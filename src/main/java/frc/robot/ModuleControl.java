package frc.robot;

/** One button, one motor, one bounded pulse per press. */
final class ModuleControl {
    enum Corner {
        FRONT_LEFT(1, 8, 7, true), FRONT_RIGHT(2, 6, 5, false),
        BACK_LEFT(3, 2, 1, true), BACK_RIGHT(4, 4, 3, false);

        final int button, drive, steer;
        final boolean invertDrive;
        Corner(int button, int drive, int steer, boolean invertDrive) {
            this.button = button;
            this.drive = drive;
            this.steer = steer;
            this.invertDrive = invertDrive;
        }
    }

    record Request(int id, double duty, String status) {}
    private static final double DEAD = 0.12;
    private boolean ready;
    private Corner selected;
    private int active;
    private double endTime;

    Request reset(String message) {
        ready = false;
        selected = null;
        active = 0;
        return new Request(0, 0, message);
    }

    private static boolean valid(double value) {
        return Double.isFinite(value) && Math.abs(value) <= 1;
    }

    Request update(boolean enabled, boolean connected, int buttons, double y, double x,
                   int healthyMask, double now) {
        if (!enabled) return reset("Teleop disabled");
        if (!connected || !valid(x) || !valid(y) || !Double.isFinite(now))
            return reset("Check port 0 and stick axes");

        boolean drive = Math.abs(y) > DEAD;
        boolean steer = Math.abs(x) > DEAD;
        if (buttons == 0) {
            if (drive || steer) return reset("Center sticks");
            reset("Stopped");
            ready = true;
            return new Request(0, 0, "Ready - hold A, B, X or Y");
        }
        if (!ready || Integer.bitCount(buttons) != 1 || (buttons & ~15) != 0)
            return reset("Release buttons and center sticks");

        Corner corner = Corner.values()[Integer.numberOfTrailingZeros(buttons)];
        if (selected == null) {
            if (drive || steer) return reset("Center before selecting");
            selected = corner;
        }
        if (selected != corner || (drive && steer))
            return reset("Release buttons and center sticks");

        if (!drive && !steer) {
            if (active != 0) return reset("Pulse ended - release button");
            return new Request(0, 0, corner + " armed");
        }
        int id = drive ? corner.drive : corner.steer;
        if ((healthyMask & (1 << id)) == 0) return reset("Check SPARK " + id);
        if (active == 0) {
            active = id;
            endTime = now + (drive ? 2.0 : 0.35);
        }
        if (active != id || now >= endTime) return reset("Pulse ended - release button");
        double axis = drive ? -y : x;
        double duty = (Math.abs(axis) - DEAD) / (1 - DEAD) * (drive ? 0.10 : 0.05);
        return new Request(id, Math.copySign(duty, axis), corner + (drive ? " drive" : " steer"));
    }
}
