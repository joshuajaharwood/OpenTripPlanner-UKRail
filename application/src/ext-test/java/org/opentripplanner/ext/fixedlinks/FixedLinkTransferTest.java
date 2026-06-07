package org.opentripplanner.ext.fixedlinks;

import static com.google.common.truth.Truth.assertThat;

import org.junit.jupiter.api.Test;
import org.opentripplanner.raptor.spi.RaptorConstants;

class FixedLinkTransferTest {

  private static final int TO_STOP = 7;
  // 5 minutes
  private static final int DURATION = 300;
  private static final int C1 = 60_000;
  private static final int H08 = 8 * 3600;
  private static final int H09 = 9 * 3600;

  private static FixedLinkTransfer transfer(int windowStart, int windowEnd) {
    return new FixedLinkTransfer(TO_STOP, DURATION, C1, windowStart, windowEnd, FixedLinkMode.TUBE);
  }

  @Test
  void exposesStaticProperties() {
    var t = transfer(H08, H09);
    assertThat(t.stop()).isEqualTo(TO_STOP);
    assertThat(t.durationInSeconds()).isEqualTo(DURATION);
    assertThat(t.c1()).isEqualTo(C1);
    assertThat(t.isTimeDependent()).isTrue();
  }

  @Test
  void forwardInsideWindowAddsDuration() {
    var t = transfer(H08, H09);
    int arriveAt = 8 * 3600 + 600;
    assertThat(t.earliestArrivalTime(arriveAt)).isEqualTo(arriveAt + DURATION);
  }

  @Test
  void forwardOutsideWindowIsUnavailable() {
    var t = transfer(H08, H09);
    int beforeWindow = 7 * 3600 + 3000;
    assertThat(t.earliestArrivalTime(beforeWindow)).isEqualTo(RaptorConstants.TIME_NOT_SET);
    int afterWindow = 9 * 3600 + 600;
    assertThat(t.earliestArrivalTime(afterWindow)).isEqualTo(RaptorConstants.TIME_NOT_SET);
  }

  @Test
  void reverseMirrorsForward() {
    var t = transfer(H08, H09);
    // depart at 08:30 (inside window) => arrive 08:35; reverse asks: arrive-by 08:35
    int departure = 8 * 3600 + 1800;
    int arrival = departure + DURATION;
    assertThat(t.latestDepartureTime(arrival)).isEqualTo(departure);
  }

  @Test
  void reverseOutsideWindowIsUnavailable() {
    var t = transfer(H08, H09);
    // implied departure 07:50 is before the window
    int arrival = 7 * 3600 + 3000 + DURATION;
    assertThat(t.latestDepartureTime(arrival)).isEqualTo(RaptorConstants.TIME_NOT_SET);
  }

  @Test
  void nextDayArrivalUsesTimeOfDay() {
    var t = transfer(H08, H09);
    // 08:10 on the following day (Raptor time > 86400) is still inside the daily window
    int nextDay = 86_400 + 8 * 3600 + 600;
    assertThat(t.earliestArrivalTime(nextDay)).isEqualTo(nextDay + DURATION);
  }

  @Test
  void windowCrossingMidnightViaStartGreaterThanEnd() {
    // 23:00 -> 01:00
    var t = transfer(23 * 3600, 1 * 3600);
    int lateNight = 23 * 3600 + 1800;
    assertThat(t.earliestArrivalTime(lateNight)).isEqualTo(lateNight + DURATION);
    int earlyMorning = 1800;
    assertThat(t.earliestArrivalTime(earlyMorning)).isEqualTo(earlyMorning + DURATION);
    int midday = 12 * 3600;
    assertThat(t.earliestArrivalTime(midday)).isEqualTo(RaptorConstants.TIME_NOT_SET);
  }

  @Test
  void allDayWindowIsAlwaysAvailable() {
    var t = transfer(0, 86_400);
    assertThat(t.earliestArrivalTime(3 * 3600)).isEqualTo(3 * 3600 + DURATION);
    assertThat(t.earliestArrivalTime(20 * 3600)).isEqualTo(20 * 3600 + DURATION);
  }
}
