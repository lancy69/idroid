// SPDX-License-Identifier: GPL-3.0-or-later

package dev.idroid.panel;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.EOFException;

public final class CameraMeteringTest {
    public static void main(String[] args) throws Exception {
        byte[] commands = {2, 1, 10, (byte)200, 3, 32, 3, -32, 2, 0, 1, 2, 2, 42};
        DataInputStream in = new DataInputStream(new ByteArrayInputStream(commands));
        CameraMetering af = CameraMetering.read(in.read(), in);
        if (af.kind != CameraMetering.AF || af.sensorX(90) != 200 || af.sensorY(90) != 245
                || af.sensorX(270) != 55 || af.sensorY(270) != 10) throw new AssertionError();
        if (CameraMetering.read(in.read(), in).compensation(1f / 3, -9, 9) != 6) throw new AssertionError();
        if (CameraMetering.read(in.read(), in).compensation(0.5f, -3, 3) != -3) throw new AssertionError();
        if (CameraMetering.read(in.read(), in).kind != CameraMetering.TRIGGER || in.read() != 1)
            throw new AssertionError();
        try {
            CameraMetering.read(in.read(), in);
            throw new AssertionError("accepted truncated region");
        } catch (EOFException expected) {}
    }
}
