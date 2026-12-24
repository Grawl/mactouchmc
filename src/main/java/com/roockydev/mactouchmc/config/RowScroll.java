package com.roockydev.mactouchmc.config;

/** Vertical row scroll state shared by the icon picker and the action lists: first row, scrollbar drag and thumb geometry. */
final class RowScroll {
  private final int trackX;
  private final int trackWidth;
  private final int top;
  private final int height;
  private final int visibleRows;
  private final int totalRows;
  private int firstRow;
  private boolean dragging;
  private double grabOffset;

  RowScroll(int trackX, int trackWidth, int top, int height, int visibleRows, int totalRows) {
    this.trackX = trackX;
    this.trackWidth = trackWidth;
    this.top = top;
    this.height = height;
    this.visibleRows = Math.max(1, visibleRows);
    this.totalRows = totalRows;
  }

  int trackX() {
    return this.trackX;
  }

  int trackWidth() {
    return this.trackWidth;
  }

  int top() {
    return this.top;
  }

  int height() {
    return this.height;
  }

  int firstRow() {
    return Math.max(0, Math.min(this.firstRow, this.maxFirstRow()));
  }

  int maxFirstRow() {
    return Math.max(0, this.totalRows - this.visibleRows);
  }

  boolean scrollable() {
    return this.maxFirstRow() > 0;
  }

  int thumbHeight() {
    return Math.max(24, this.height * this.visibleRows / Math.max(1, this.totalRows));
  }

  int thumbTop() {
    int maxFirst = this.maxFirstRow();
    if (maxFirst <= 0) {
      return this.top;
    }

    return this.top
        + (int)
            Math.round((double) (this.height - this.thumbHeight()) * this.firstRow() / maxFirst);
  }

  /** Moves the first visible row down by the given number of rows, clamped to the list. */
  void scrollBy(int rows) {
    this.firstRow = Math.max(0, Math.min(this.maxFirstRow(), this.firstRow() + rows));
  }

  /** Wheel input: positive values scroll up, negative values scroll down. */
  void wheel(double verticalAmount) {
    this.scrollBy((int) -Math.signum(verticalAmount));
  }

  void scrollTo(double mouseY) {
    int maxFirst = this.maxFirstRow();
    double usable = this.height - this.thumbHeight();
    if (maxFirst <= 0 || usable <= 0.0) {
      this.firstRow = 0;
      return;
    }

    double fraction = Math.max(0.0, Math.min(1.0, (mouseY - this.top - this.grabOffset) / usable));
    this.firstRow = (int) Math.round(fraction * maxFirst);
  }

  boolean insideTrack(double mouseX, double mouseY) {
    return mouseX >= this.trackX
        && mouseX < this.trackX + this.trackWidth
        && mouseY >= this.top
        && mouseY < this.top + this.height;
  }

  /** Starts a scrollbar drag when the primary button is pressed on the track; grabbing the thumb keeps the offset. */
  boolean startDrag(double mouseX, double mouseY, int button) {
    if (button != 0 || !this.scrollable() || !this.insideTrack(mouseX, mouseY)) {
      return false;
    }

    int thumbTop = this.thumbTop();
    int thumbHeight = this.thumbHeight();
    boolean onThumb = mouseY >= thumbTop && mouseY < thumbTop + thumbHeight;
    this.grabOffset = onThumb ? mouseY - thumbTop : thumbHeight / 2.0;
    this.dragging = true;
    this.scrollTo(mouseY);
    return true;
  }

  boolean drag(double mouseY) {
    if (!this.dragging) {
      return false;
    }

    this.scrollTo(mouseY);
    return true;
  }

  boolean release() {
    if (!this.dragging) {
      return false;
    }

    this.dragging = false;
    return true;
  }
}
