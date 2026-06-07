package org.opentripplanner.ext.fixedlinks;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Reads {@code links.txt}. It is not part of GTFS, so the GTFS reader cannot load it; the file is a
 * simple unquoted CSV, so a plain split on commas is sufficient.
 */
final class FixedLinksReader {

  private FixedLinksReader() {}

  static List<FixedLink> read(InputStream in) {
    try (var reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
      String header = reader.readLine();
      if (header == null) {
        return List.of();
      }
      Map<String, Integer> col = headerIndex(header);
      List<FixedLink> links = new ArrayList<>();
      String raw;
      while ((raw = reader.readLine()) != null) {
        if (raw.isBlank()) {
          continue;
        }
        String[] f = raw.split(",", -1);
        links.add(
          new FixedLink(
            f[col.get("from_stop_id")].trim(),
            f[col.get("to_stop_id")].trim(),
            FixedLinkMode.fromToken(f[col.get("mode")]),
            Integer.parseInt(f[col.get("duration")].trim()),
            toSeconds(f[col.get("start_time")].trim()),
            toSeconds(f[col.get("end_time")].trim())
          )
        );
      }
      return links;
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  private static Map<String, Integer> headerIndex(String headerLine) {
    String[] cols = headerLine.split(",", -1);
    Map<String, Integer> index = new HashMap<>();
    for (int i = 0; i < cols.length; i++) {
      // Strip a possible UTF-8 BOM from the first column name.
      index.put(cols[i].trim().replace("﻿", ""), i);
    }
    return index;
  }

  /** Parses a GTFS "HH:MM:SS" time (hours may exceed 23) to seconds since midnight. */
  static int toSeconds(String hhmmss) {
    String[] p = hhmmss.split(":");
    if (p.length != 3) {
      throw new IllegalArgumentException("Invalid time: '" + hhmmss + "'");
    }
    return Integer.parseInt(p[0]) * 3600 + Integer.parseInt(p[1]) * 60 + Integer.parseInt(p[2]);
  }
}
