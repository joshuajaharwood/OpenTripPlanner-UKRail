package org.opentripplanner.ext.fixedlinks;

import java.io.Serializable;
import org.opentripplanner.raptor.spi.RaptorConstants;
import org.opentripplanner.raptor.spi.RaptorTransfer;

/**
 * A time-dependent Raptor transfer representing a fixed link: a connection to {@link #stop()} with a
 * fixed {@code durationSec}, available only when the departure falls within a time-of-day window.
 * <p>
 * The window is expressed in seconds since midnight; Raptor times are seconds since
 * {@code transitSearchTimeZero} (midnight of the search date), so membership is a simple modulo
 * check. Outside the window the transfer reports
 * {@link org.opentripplanner.raptor.spi.RaptorConstants#TIME_NOT_SET} (unavailable). The MVP does
 * not let a rider wait for the window to open.
 */
public final class FixedLinkTransfer implements RaptorTransfer, Serializable {

  private static final int SECONDS_PER_DAY = 86_400;

  private final int toStop;
  private final int durationSec;
  private final int c1;
  private final int windowStartSec;
  private final int windowEndSec;
  private final FixedLinkMode mode;

  public FixedLinkTransfer(
    int toStop,
    int durationSec,
    int c1,
    int windowStartSec,
    int windowEndSec,
    FixedLinkMode mode
  ) {
    this.toStop = toStop;
    this.durationSec = durationSec;
    this.c1 = c1;
    this.windowStartSec = windowStartSec;
    this.windowEndSec = windowEndSec;
    this.mode = mode;
  }

  @Override
  public int stop() {
    return toStop;
  }

  @Override
  public int c1() {
    return c1;
  }

  @Override
  public int durationInSeconds() {
    return durationSec;
  }

  @Override
  public boolean isTimeDependent() {
    return true;
  }

  @Override
  public int earliestArrivalTime(int fromStopArrivalTime) {
    return inWindow(fromStopArrivalTime)
      ? fromStopArrivalTime + durationSec
      : RaptorConstants.TIME_NOT_SET;
  }

  @Override
  public int latestDepartureTime(int toStopArrivalTime) {
    int departure = toStopArrivalTime - durationSec;
    return inWindow(departure) ? departure : RaptorConstants.TIME_NOT_SET;
  }

  public FixedLinkMode mode() {
    return mode;
  }

  /**
   * Whether the given Raptor time (seconds since midnight of the search date) falls inside the link's
   * time-of-day window. Handles windows encoded as crossing midnight either by {@code start > end}
   * or by an {@code end} value &ge; 24:00:00.
   */
  private boolean inWindow(int time) {
    int tod = Math.floorMod(time, SECONDS_PER_DAY);
    if (windowEndSec >= SECONDS_PER_DAY) {
      int endTod = windowEndSec - SECONDS_PER_DAY;
      return tod >= windowStartSec || tod <= endTod;
    }
    if (windowStartSec <= windowEndSec) {
      return tod >= windowStartSec && tod <= windowEndSec;
    }
    // start > end: window crosses midnight, e.g. 23:00 -> 01:00
    return tod >= windowStartSec || tod <= windowEndSec;
  }

  @Override
  public String toString() {
    return "FixedLink(" + mode + " " + durationSec + "s ~ " + toStop + ")";
  }
}
