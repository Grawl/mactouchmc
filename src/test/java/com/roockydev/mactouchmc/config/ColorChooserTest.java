package com.roockydev.mactouchmc.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class ColorChooserTest {
  @Test
  void convertsPrimaryColorsToHsv() {
    ColorChooser red = new ColorChooser("FF0000");
    assertEquals(0.0F, red.hue());
    assertEquals(1.0F, red.saturation());
    assertEquals(1.0F, red.value());
    ColorChooser green = new ColorChooser("00FF00");
    assertEquals(120.0F, green.hue());
    ColorChooser blue = new ColorChooser("0000FF");
    assertEquals(240.0F, blue.hue());
  }

  @Test
  void handlesWhiteBlackAndGrey() {
    ColorChooser white = new ColorChooser("FFFFFF");
    assertEquals(0.0F, white.saturation());
    assertEquals(1.0F, white.value());
    ColorChooser black = new ColorChooser("000000");
    assertEquals(0.0F, black.value());
    assertEquals("000000", black.hex());
    assertEquals("808080", new ColorChooser("808080").hex());
  }

  @Test
  void roundTripsHexValues() {
    for (String hex : new String[] {"FF0000", "00FF00", "0000FF", "336699", "ABCDEF", "123456"}) {
      assertEquals(hex, new ColorChooser(hex).hex());
    }
  }

  @Test
  void updatesFromPickerPositions() {
    ColorChooser chooser = new ColorChooser("FF0000");
    chooser.setSaturationValueFromPosition(0.0, 0.0);
    assertEquals("FFFFFF", chooser.hex());
    chooser.setHueFromPosition(0.5);
    assertEquals(180.0F, chooser.hue());
    chooser.setSaturationValueFromPosition(1.0, 0.0);
    assertEquals("00FFFF", chooser.hex());
    chooser.setSaturationValueFromPosition(0.0, 0.0);
    assertEquals("FFFFFF", chooser.hex());
    chooser.setSaturationValueFromPosition(0.0, 1.0);
    assertEquals("000000", chooser.hex());
    chooser.setSaturationValueFromPosition(1.0, 0.0);
    assertEquals("00FFFF", chooser.hex());
    chooser.setHueFromPosition(-1.0);
    assertEquals(0.0F, chooser.hue());
    chooser.setHueFromPosition(2.0);
    assertEquals(360.0F, chooser.hue());
  }

  @Test
  void buildsOpaqueArgbAndHueSamples() {
    ColorChooser chooser = new ColorChooser("336699");
    assertEquals(0xFF336699, chooser.argb());
    assertEquals(0xFF0000FF, ColorChooser.hsvToRgb(240.0F, 1.0F, 1.0F) | 0xFF000000);
    assertEquals(0xFFFF0000, ColorChooser.hsvToRgb(0.0F, 1.0F, 1.0F) | 0xFF000000);
  }
}
