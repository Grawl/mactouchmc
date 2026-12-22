package com.roockydev.mactouchmc;

import java.io.ByteArrayOutputStream;
import java.util.zip.CRC32;

/** Adds a pHYs chunk so AppKit loads the bitmap as a 2x Retina image instead of stretching it. */
public final class PngDpi {
   private PngDpi() {
   }

   public static byte[] withDpi(byte[] png, int dpi) {
      int insertAt = 33;
      if (png.length < insertAt || png[12] != 'I' || png[13] != 'H' || png[14] != 'D' || png[15] != 'R') {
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
      byte[] chunk = new byte[4 + 4 + data.length + 4];
      writeInt(chunk, 0, data.length);
      System.arraycopy(type, 0, chunk, 4, 4);
      System.arraycopy(data, 0, chunk, 8, data.length);
      writeInt(chunk, 8 + data.length, (int)crc.getValue());

      ByteArrayOutputStream output = new ByteArrayOutputStream(png.length + chunk.length);
      output.write(png, 0, insertAt);
      output.write(chunk, 0, chunk.length);
      output.write(png, insertAt, png.length - insertAt);
      return output.toByteArray();
   }

   private static void writeInt(byte[] target, int offset, int value) {
      target[offset] = (byte)(value >>> 24);
      target[offset + 1] = (byte)(value >>> 16);
      target[offset + 2] = (byte)(value >>> 8);
      target[offset + 3] = (byte)value;
   }
}
