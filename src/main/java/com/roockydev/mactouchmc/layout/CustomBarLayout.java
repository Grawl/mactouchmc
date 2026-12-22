package com.roockydev.mactouchmc.layout;

import java.util.ArrayList;
import java.util.List;

/** Fits the custom buttons into the 685 pt Touch Bar: full labels, then icon-only, then compact icons. */
public final class CustomBarLayout {
  public static final double BAR_WIDTH = 685.0;
  public static final double INSET = 24.0;
  public static final double GAP = 8.0;
  public static final double BACK_WIDTH = 40.0;
  public static final double ICON_WIDTH = 40.0;
  public static final double COMPACT_WIDTH = 36.0;
  // Conservative estimate of an AppKit icon+title button: 44 pt for icon, padding and spacing, 9.5
  // pt per character.
  // The real widths were not measured, so labels may hide earlier than strictly needed instead of
  // clipping buttons.
  private static final double ICON_PART = 44.0;
  private static final double CHARACTER_WIDTH = 9.5;

  public enum Mode {
    FULL,
    ICON_ONLY,
    COMPACT
  }

  /** Chosen mode and per-button widths (in points) that fit into the bar. */
  public record Fit(Mode mode, List<Double> widths, double totalWidth) {
    public double width(int index) {
      return this.widths.get(index);
    }
  }

  private CustomBarLayout() {}

  public static Fit fit(List<String> names) {
    double available = BAR_WIDTH - INSET;
    double fullTotal = BACK_WIDTH + GAP;
    List<Double> fullWidths = new ArrayList<>();
    for (String name : names) {
      double width = fullWidth(name);
      fullWidths.add(width);
      fullTotal += width + GAP;
    }

    if (fullTotal <= available) {
      return new Fit(Mode.FULL, fullWidths, fullTotal);
    }

    double iconTotal = iconTotal(names, ICON_WIDTH);
    if (iconTotal <= available) {
      return new Fit(Mode.ICON_ONLY, uniform(names.size(), ICON_WIDTH), iconTotal);
    }

    List<Double> compactWidths = uniform(names.size(), COMPACT_WIDTH);
    return new Fit(Mode.COMPACT, compactWidths, iconTotal(names, COMPACT_WIDTH));
  }

  public static double fullWidth(String name) {
    return ICON_PART + name.length() * CHARACTER_WIDTH;
  }

  private static double iconTotal(List<String> names, double iconWidth) {
    return BACK_WIDTH + GAP + names.size() * (iconWidth + GAP);
  }

  private static List<Double> uniform(int count, double width) {
    List<Double> widths = new ArrayList<>();
    for (int index = 0; index < count; index++) {
      widths.add(width);
    }

    return widths;
  }
}
