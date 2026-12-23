package com.roockydev.mactouchmc.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class RowScrollTest {
  private static RowScroll scroll(int totalRows) {
    // Track at x=100..104, rows from y=40, 4 visible rows of 36 pt, 10 rows in total.
    return new RowScroll(100, 4, 40, 144, 4, totalRows);
  }

  @Test
  void clampsWheelScrollingToTheAvailableRows() {
    RowScroll scroll = scroll(10);
    assertTrue(scroll.scrollable());
    scroll.scrollBy(1);
    assertEquals(1, scroll.firstRow());
    scroll.scrollBy(100);
    assertEquals(6, scroll.firstRow());
    scroll.scrollBy(-100);
    assertEquals(0, scroll.firstRow());
  }

  @Test
  void hidesTheScrollbarWhenEverythingFits() {
    RowScroll scroll = scroll(4);
    assertFalse(scroll.scrollable());
    scroll.scrollBy(1);
    assertEquals(0, scroll.firstRow());
    assertEquals(0, scroll.maxFirstRow());
  }

  @Test
  void keepsTheThumbInsideTheTrack() {
    RowScroll scroll = scroll(10);
    assertEquals(57, scroll.thumbHeight());
    assertEquals(40, scroll.thumbTop());
    scroll.scrollBy(6);
    assertEquals(40 + 144 - 57, scroll.thumbTop());
  }

  @Test
  void draggingTheThumbKeepsTheGrabOffset() {
    RowScroll scroll = scroll(10);
    assertFalse(scroll.drag(80));
    assertTrue(scroll.startDrag(102, 50, 0));
    // Grabbed 10 px into a 57 px thumb: dragging to the track bottom moves 10 px past the end.
    scroll.scrollBy(0);
    assertEquals(0, scroll.firstRow());
    assertTrue(scroll.drag(40 + 144 + 100));
    assertEquals(6, scroll.firstRow());
    assertTrue(scroll.release());
    assertFalse(scroll.drag(80));
  }

  @Test
  void clickingTheTrackCentersTheThumbOnThePointer() {
    RowScroll scroll = scroll(10);
    assertFalse(scroll.startDrag(90, 60, 0));
    assertFalse(scroll.startDrag(102, 60, 1));
    assertTrue(scroll.startDrag(102, 40 + 144 - 10, 0));
    assertEquals(6, scroll.firstRow());
    assertTrue(scroll.release());
  }

  @Test
  void ignoresTracksWithoutScrollableRows() {
    RowScroll scroll = scroll(4);
    assertFalse(scroll.startDrag(102, 50, 0));
    assertFalse(scroll.drag(80));
    assertFalse(scroll.release());
  }
}
