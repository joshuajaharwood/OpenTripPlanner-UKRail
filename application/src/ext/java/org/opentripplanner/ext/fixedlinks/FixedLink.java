package org.opentripplanner.ext.fixedlinks;

/**
 * One row of {@code links.txt}: a fixed-duration connection from {@code fromStopId} to
 * {@code toStopId}, available within a time-of-day window.
 * <p>
 * NOTE: the MVP honors only the time-of-day window. The date-range and day-of-week columns of
 * {@code links.txt} are intentionally not modelled here yet (see the package docs / follow-up).
 *
 * @param fromStopId    GTFS stop id of the origin (must exist in the feed's stops.txt)
 * @param toStopId      GTFS stop id of the destination
 * @param mode          the link subtype (TUBE, METRO, WALK, ...)
 * @param durationSec   travel time in seconds (authoritative; not derived from walk speed)
 * @param startTimeSec  window start, seconds since midnight
 * @param endTimeSec    window end, seconds since midnight (may exceed 86400, or be &lt; start when
 *                      the window crosses midnight)
 */
public record FixedLink(
  String fromStopId,
  String toStopId,
  FixedLinkMode mode,
  int durationSec,
  int startTimeSec,
  int endTimeSec
) {}
