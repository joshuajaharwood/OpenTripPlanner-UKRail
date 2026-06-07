package org.opentripplanner.ext.fixedlinks;

import java.io.Serializable;
import java.util.List;
import org.opentripplanner.raptor.spi.RaptorTransfer;

/**
 * Holds the fixed-link transfers built from {@code links.txt} during graph build, indexed by stop.
 * It is serialized into the graph and read back when the Raptor transit data is mapped at startup.
 * <p>
 * The transfers are exposed as the core {@link RaptorTransfer} type so consumers do not depend on
 * the sandbox implementation. When the {@code FixedLinks} feature is off the repository is empty.
 */
public interface FixedLinkRepository extends Serializable {
  /** Add a forward transfer departing {@code fromStop}. */
  void addForward(int fromStop, RaptorTransfer transfer);

  /** Add the reverse-search counterpart, indexed by the link's {@code toStop}. */
  void addReversed(int toStop, RaptorTransfer transfer);

  /** Forward transfers departing {@code fromStop} (may be empty). */
  List<RaptorTransfer> forwardTransfers(int fromStop);

  /** Reverse-search transfers for {@code toStop} (may be empty). */
  List<RaptorTransfer> reversedTransfers(int toStop);

  boolean isEmpty();

  /** Total number of forward transfers (one per fixed link). */
  int size();
}
