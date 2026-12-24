package com.roockydev.mactouchmc.layout;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class CustomBarLayoutTest {
  @Test
  void keepsFullLabelsWhenEverythingFits() {
    List<String> names = List.of("ПКМ", "Новая кнопка", "Тест");
    CustomBarLayout.Fit fit = CustomBarLayout.fit(names);
    assertEquals(CustomBarLayout.Mode.FULL, fit.mode());
    assertEquals(CustomBarLayout.fullWidth("ПКМ"), fit.width(0));
    assertTrue(fit.totalWidth() <= CustomBarLayout.BAR_WIDTH - CustomBarLayout.INSET);
  }

  @Test
  void countsEveryGapOnceAtTheFullBoundary() {
    List<String> names = List.of("Кнопка 00", "Кнопка 01", "Кнопка 02", "Кнопка 03");
    CustomBarLayout.Fit fit = CustomBarLayout.fit(names);
    assertEquals(CustomBarLayout.Mode.FULL, fit.mode());
    assertEquals(
        CustomBarLayout.BACK_WIDTH
            + CustomBarLayout.GAP
            + 4 * (CustomBarLayout.fullWidth("Кнопка 00") + CustomBarLayout.GAP),
        fit.totalWidth());
    assertEquals(598.0, fit.totalWidth());
  }

  @Test
  void keepsFiveShortButtonsWithLabelsAndTurnsSixIntoIcons() {
    List<String> five = List.of("Кнопка", "Кнопка", "Кнопка", "Кнопка", "Кнопка");
    CustomBarLayout.Fit full = CustomBarLayout.fit(five);
    assertEquals(CustomBarLayout.Mode.FULL, full.mode());
    assertEquals(593.0, full.totalWidth());
    List<String> six = List.of("Кнопка", "Кнопка", "Кнопка", "Кнопка", "Кнопка", "Кнопка");
    assertEquals(CustomBarLayout.Mode.ICON_ONLY, CustomBarLayout.fit(six).mode());
  }

  @Test
  void hidesLabelsWhenFullWidthsDoNotFit() {
    List<String> names = new ArrayList<>();
    for (int index = 0; index < 6; index++) {
      names.add("Длинное название");
    }

    CustomBarLayout.Fit fit = CustomBarLayout.fit(names);
    assertEquals(CustomBarLayout.Mode.ICON_ONLY, fit.mode());
    assertEquals(CustomBarLayout.ICON_WIDTH, fit.width(0));
    assertTrue(fit.totalWidth() <= CustomBarLayout.BAR_WIDTH - CustomBarLayout.INSET);
  }

  @Test
  void compactsThirteenIconsToFit() {
    List<String> names = new ArrayList<>();
    for (int index = 0; index < 13; index++) {
      names.add("Кнопка " + index);
    }

    CustomBarLayout.Fit fit = CustomBarLayout.fit(names);
    assertEquals(CustomBarLayout.Mode.COMPACT, fit.mode());
    assertEquals(CustomBarLayout.COMPACT_WIDTH, fit.width(12));
    assertTrue(fit.totalWidth() <= CustomBarLayout.BAR_WIDTH - CustomBarLayout.INSET);
    assertEquals(
        CustomBarLayout.BACK_WIDTH
            + CustomBarLayout.GAP
            + 13 * (CustomBarLayout.COMPACT_WIDTH + CustomBarLayout.GAP),
        fit.totalWidth());
  }

  @Test
  void emptyBarFitsTrivially() {
    CustomBarLayout.Fit fit = CustomBarLayout.fit(List.of());
    assertEquals(CustomBarLayout.Mode.FULL, fit.mode());
    assertEquals(CustomBarLayout.BACK_WIDTH + CustomBarLayout.GAP, fit.totalWidth());
  }
}
