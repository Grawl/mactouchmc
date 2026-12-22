package com.roockydev.mactouchmc;

import java.io.ByteArrayOutputStream;
import java.util.zip.CRC32;

/** Adds a pHYs chunk so AppKit loads the bitmap as a 2x Retina image instead of stretching it. */
public final class PngDpi {
  private static final int PNG_SIGNATURE_LENGTH = 8;
  private static final int IHDR_LENGTH = 13;
  private static final int CHUNK_OVERHEAD = 12;
  private static final int CHUNK_TYPE_AND_LENGTH = 8;
  private static final int IHDR_TYPE_OFFSET = PNG_SIGNATURE_LENGTH + 4;
  private static final int FIRST_NON_IHDR_OFFSET =
      PNG_SIGNATURE_LENGTH + IHDR_LENGTH + CHUNK_OVERHEAD;

  private PngDpi() {}

  public static byte[] withDpi(byte[] png, int dpi) {
    if (png.length < FIRST_NON_IHDR_OFFSET
        || png[IHDR_TYPE_OFFSET] != 'I'
        || png[IHDR_TYPE_OFFSET + 1] != 'H'
        || png[IHDR_TYPE_OFFSET + 2] != 'D'
        || png[IHDR_TYPE_OFFSET + 3] != 'R') {
      return png;
    }

    int pixelsPerMeter = Math.round(dpi / 0.0254F);
    byte[] data = new byte[9];
    writeInt(data, 0, pixelsPerMeter);
    writeInt(data, 4, pixelsPerMeter);
    data[8] = 1;

    byte[] type = {'p', 'H', 'Y', 's'};
    CRC32 crc = new CRC32();
    crc.update(type);
    crc.update(data);
    byte[] chunk = new byte[CHUNK_OVERHEAD + data.length];
    writeInt(chunk, 0, data.length);
    System.arraycopy(type, 0, chunk, 4, 4);
    System.arraycopy(data, 0, chunk, CHUNK_TYPE_AND_LENGTH, data.length);
    writeInt(chunk, CHUNK_TYPE_AND_LENGTH + data.length, (int) crc.getValue());

    ByteArrayOutputStream output = new ByteArrayOutputStream(png.length + chunk.length);
    output.write(png, 0, FIRST_NON_IHDR_OFFSET);
    output.write(chunk, 0, chunk.length);
    output.write(png, FIRST_NON_IHDR_OFFSET, png.length - FIRST_NON_IHDR_OFFSET);
    return output.toByteArray();
  }

  private static void writeInt(byte[] target, int offset, int value) {
    target[offset] = (byte) (value >>> 24);
    target[offset + 1] = (byte) (value >>> 16);
    target[offset + 2] = (byte) (value >>> 8);
    target[offset + 3] = (byte) value;
  }
}
