// SPDX-License-Identifier: GPL-3.0-or-later
package dev.idroid.panel;

import java.io.DataInputStream;
import java.io.IOException;

/** Guest camera control stream, shared with the one-byte shutter command. */
final class CameraMetering {
    static final int TRIGGER = 0, AF = 1, AE = 2, BIAS = 3;
    final int kind, x, y;

    private CameraMetering(int kind, int x, int y) {
        this.kind = kind;
        this.x = x;
        this.y = y;
    }

    static CameraMetering read(int command, DataInputStream in) throws IOException {
        if (command == 3) return new CameraMetering(BIAS, in.readByte(), 0);
        if (command != 2) throw new IOException("Unknown camera control");
        int kind = in.readUnsignedByte();
        if (kind == TRIGGER) return new CameraMetering(kind, 0, 0);
        if (kind != AF && kind != AE) throw new IOException("Unknown metering region");
        return new CameraMetering(kind, in.readUnsignedByte(), in.readUnsignedByte());
    }

    int compensation(float step, int min, int max) {
        return Math.max(min, Math.min(max, Math.round(x / (16f * step))));
    }

    // Invert the rotation applied to the guest's landscape stream.
    int sensorX(int degrees) {
        return degrees == 90 ? y : degrees == 180 ? 255 - x : degrees == 270 ? 255 - y : x;
    }

    int sensorY(int degrees) {
        return degrees == 90 ? 255 - x : degrees == 180 ? 255 - y : degrees == 270 ? x : y;
    }
}
