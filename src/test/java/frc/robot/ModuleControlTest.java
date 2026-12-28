package frc.robot;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import frc.robot.ModuleControl.Request;

class ModuleControlTest {
    final ModuleControl c = new ModuleControl();
    Request request(int mask, double drive, double steer) {
        return c.update(true, true, mask, drive, steer, 0x1fe, 1.0);
    }
    void stopped(Request r) {
        assertEquals(0, r.id());
        assertEquals(0, r.duty());
    }
    void arm(int mask) {
        stopped(request(0,0,0));
        stopped(request(mask,0,0));
    }

    @Test void mappingAndLimits() {
        int[] drive = {8,6,2,4}, steer = {7,5,1,3};
        for (int i=0; i<4; ++i) {
            int mask = 1 << i;
            for (int sign : new int[]{-1,1}) {
                arm(mask);
                Request d = request(mask,sign,0);
                assertEquals(drive[i], d.id());
                assertEquals(-sign*0.10, d.duty(), 1e-9);
                arm(mask);
                Request s = request(mask,0,sign);
                assertEquals(steer[i], s.id());
                assertEquals(sign*0.05, s.duty(), 1e-9);
            }
        }
    }

    @Test void neutralAndSingleSelection() {
        stopped(request(1,0,0));
        stopped(request(1,-1,0));
        stopped(request(0,0,0));
        stopped(request(2,0,1));
        arm(1);
        stopped(request(1,0.1,0.1));
        assertEquals(8,request(1,-1,0).id());
        stopped(request(3,-1,0));
        stopped(request(1,-1,0));
        arm(2);
        stopped(request(2,1,1));
        arm(4);
        stopped(request(8,0,1));
        arm(8);
        assertEquals(3,request(8,0,-1).id());
        stopped(request(8,1,0));
        arm(4);
        assertEquals(2,request(4,-1,0).id());
        stopped(request(0,-1,0));
        stopped(request(4,-1,0));
    }

    @Test void pulseTimeoutAndRearm() {
        arm(1);
        assertEquals(7,request(1,0,1).id());
        stopped(c.update(true,true,1,0,1,0x1fe,1.35));
        stopped(request(1,0,1));
        arm(1);
        assertEquals(8,request(1,1,0).id());
        stopped(c.update(true,true,1,1,0,0x1fe,3.0));
        stopped(request(1,1,0));
    }

    @Test void interruptions() {
        for (int i=0;i<4;i++) {
            arm(1);
            assertEquals(8,request(1,1,0).id());
            stopped(c.update(i!=0,i!=1,1,i==2?Double.NaN:1,0,i==3?0xfe:0x1fe,1.1));
            stopped(request(1,1,0));
        }
    }
}
