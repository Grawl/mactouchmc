package com.roockydev.mactouchmc.config;

/** HSV state of the colour picker; hex values are six uppercase RGB digits. */
public final class ColorChooser {
  private float hue;
  private float saturation;
  private float value;

  public ColorChooser(String hex) {
    this.setHex(hex);
  }

  public void setHex(String hex) {
    String normalized = ConfigParser.normalizeColor(hex);
    int rgb = Integer.parseInt(normalized, 16);
    float red = ((rgb >> 16) & 0xFF) / 255.0F;
    float green = ((rgb >> 8) & 0xFF) / 255.0F;
    float blue = (rgb & 0xFF) / 255.0F;
    float maximum = Math.max(red, Math.max(green, blue));
    float minimum = Math.min(red, Math.min(green, blue));
    float delta = maximum - minimum;
    this.value = maximum;
    this.saturation = maximum == 0.0F ? 0.0F : delta / maximum;
    if (delta == 0.0F) {
      this.hue = 0.0F;
    } else if (maximum == red) {
      this.hue = ((green - blue) / delta) % 6.0F;
    } else if (maximum == green) {
      this.hue = (blue - red) / delta + 2.0F;
    } else {
      this.hue = (red - green) / delta + 4.0F;
    }

    this.hue = (this.hue * 60.0F + 360.0F) % 360.0F;
  }

  public String hex() {
    return String.format("%06X", hsvToRgb(this.hue, this.saturation, this.value));
  }

  public int argb() {
    return 0xFF000000 | Integer.parseInt(this.hex(), 16);
  }

  public float hue() {
    return this.hue;
  }

  public float saturation() {
    return this.saturation;
  }

  public float value() {
    return this.value;
  }

  public void setHueFromPosition(double position) {
    this.hue = clamp(position) * 360.0F;
  }

  public void setSaturationValueFromPosition(double x, double y) {
    this.saturation = clamp(x);
    this.value = 1.0F - clamp(y);
  }

  /** RGB (0xRRGGBB) for a hue in degrees and saturation/value in 0-1. */
  public static int hsvToRgb(float hue, float saturation, float value) {
    float normalizedHue = ((hue % 360.0F) + 360.0F) % 360.0F;
    float chroma = value * saturation;
    float section = normalizedHue / 60.0F;
    float secondary = chroma * (1.0F - Math.abs(section % 2.0F - 1.0F));
    float match = value - chroma;
    float red;
    float green;
    float blue;
    if (section < 1.0F) {
      red = chroma;
      green = secondary;
      blue = 0.0F;
    } else if (section < 2.0F) {
      red = secondary;
      green = chroma;
      blue = 0.0F;
    } else if (section < 3.0F) {
      red = 0.0F;
      green = chroma;
      blue = secondary;
    } else if (section < 4.0F) {
      red = 0.0F;
      green = secondary;
      blue = chroma;
    } else if (section < 5.0F) {
      red = secondary;
      green = 0.0F;
      blue = chroma;
    } else {
      red = chroma;
      green = 0.0F;
      blue = secondary;
    }

    return (Math.round((red + match) * 255.0F) << 16)
        | (Math.round((green + match) * 255.0F) << 8)
        | Math.round((blue + match) * 255.0F);
  }

  private static float clamp(double position) {
    return (float) Math.max(0.0, Math.min(1.0, position));
  }
}
