package org.opentripplanner.ext.fixedlinks.internal;

import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.opentripplanner.ext.fixedlinks.FixedLinkRepository;
import org.opentripplanner.raptor.spi.RaptorTransfer;

@Singleton
public class DefaultFixedLinkRepository implements FixedLinkRepository {

  private final Map<Integer, List<RaptorTransfer>> forward = new HashMap<>();
  private final Map<Integer, List<RaptorTransfer>> reversed = new HashMap<>();
  private int size = 0;

  @Inject
  public DefaultFixedLinkRepository() {}

  @Override
  public void addForward(int fromStop, RaptorTransfer transfer) {
    forward.computeIfAbsent(fromStop, k -> new ArrayList<>()).add(transfer);
    size++;
  }

  @Override
  public void addReversed(int toStop, RaptorTransfer transfer) {
    reversed.computeIfAbsent(toStop, k -> new ArrayList<>()).add(transfer);
  }

  @Override
  public List<RaptorTransfer> forwardTransfers(int fromStop) {
    return forward.getOrDefault(fromStop, List.of());
  }

  @Override
  public List<RaptorTransfer> reversedTransfers(int toStop) {
    return reversed.getOrDefault(toStop, List.of());
  }

  @Override
  public boolean isEmpty() {
    return size == 0;
  }

  @Override
  public int size() {
    return size;
  }
}
