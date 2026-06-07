package org.opentripplanner.ext.fixedlinks;

/**
 * The subtype of a fixed link, as found in the {@code mode} column of {@code links.txt}. It is used
 * to tag the resulting transfer so the leg can be rendered with the correct subtype (e.g. TUBE).
 */
public enum FixedLinkMode {
  TUBE,
  METRO,
  BUS,
  FERRY,
  WALK,
  TRANSFER;

  public static FixedLinkMode fromToken(String token) {
    try {
      return valueOf(token.trim().toUpperCase());
    } catch (IllegalArgumentException e) {
      throw new IllegalArgumentException("Unknown fixed-link mode: '" + token + "'");
    }
  }
}
