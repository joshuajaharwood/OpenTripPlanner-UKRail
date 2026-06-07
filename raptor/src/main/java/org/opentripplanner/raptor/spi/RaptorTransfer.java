package org.opentripplanner.raptor.spi;

import org.opentripplanner.utils.time.DurationUtils;

/**
 * Encapsulate information about a transfer path.
 * <p>
 * Most transfers are <em>time-independent</em>: the duration is fixed and is simply added to the
 * arrival time at the from-stop. A transfer may however be <em>time-dependent</em> (for example a
 * connection that is only available within a time-of-day window) by overriding
 * {@link #earliestArrivalTime(int)} / {@link #latestDepartureTime(int)} and returning
 * {@code true} from {@link #isTimeDependent()}.
 */
public interface RaptorTransfer {
  /**
   * Stop index where the path arrives at.
   * The journey origin, destination and transit path board stop must be part of the context;
   * hence not a member attribute of this type.
   */
  int stop();

  /**
   * The generalized cost of this transfer in centi-seconds.
   * <p>
   * This method is called many times, so care needs to be taken that the value is stored, not
   * calculated for each invocation.
   */
  int c1();

  /**
   * The time duration to walk or travel the path in seconds. This is not the entire duration from
   * the journey origin, but just stop to stop.
   */
  int durationInSeconds();

  /**
   * The earliest time the rider can arrive at {@link #stop()} given the time they arrive at the
   * from-stop, used by a <em>forward</em> search.
   * <p>
   * The default implementation is time-independent: {@code fromStopArrivalTime + durationInSeconds()}.
   * Time-dependent transfers override this and may return
   * {@link org.opentripplanner.raptor.spi.RaptorConstants#TIME_NOT_SET} when the transfer is not
   * available for the given arrival time.
   */
  default int earliestArrivalTime(int fromStopArrivalTime) {
    return fromStopArrivalTime + durationInSeconds();
  }

  /**
   * The latest time the rider can depart the from-stop in order to arrive at {@link #stop()} no
   * later than {@code toStopArrivalTime}, used by a <em>reverse</em> search. This is the mirror of
   * {@link #earliestArrivalTime(int)}.
   * <p>
   * The default implementation is time-independent: {@code toStopArrivalTime - durationInSeconds()}.
   * Time-dependent transfers override this and may return
   * {@link org.opentripplanner.raptor.spi.RaptorConstants#TIME_NOT_SET} when the transfer is not
   * available.
   */
  default int latestDepartureTime(int toStopArrivalTime) {
    return toStopArrivalTime - durationInSeconds();
  }

  /**
   * When {@code true}, this transfer is time-dependent: its availability depends on the arrival
   * time, so it does not have a single fixed duration and must not participate in the
   * duration-sorted early-termination optimisation in the standard worker.
   */
  default boolean isTimeDependent() {
    return false;
  }

  /** Call this from toString */
  default String asString() {
    String duration = DurationUtils.durationToStr(durationInSeconds());
    return String.format("On-Street %s ~ %d", duration, stop());
  }
}
