package org.opentripplanner.ext.fixedlinks;

import java.io.IOException;
import java.util.List;
import org.opentripplanner.core.model.id.FeedScopedId;
import org.opentripplanner.graph_builder.issue.api.DataImportIssueStore;
import org.opentripplanner.graph_builder.model.GraphBuilderModule;
import org.opentripplanner.gtfs.graphbuilder.GtfsBundle;
import org.opentripplanner.raptor.spi.RaptorCostConverter;
import org.opentripplanner.transit.model.site.StopLocation;
import org.opentripplanner.transit.service.SiteRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Reads the {@code links.txt} file inside each GTFS bundle and adds the fixed links as
 * time-dependent {@link FixedLinkTransfer}s to the {@link FixedLinkRepository}. Runs at graph build
 * time only when the {@code FixedLinks} feature is enabled.
 */
public class FixedLinksGraphBuilderModule implements GraphBuilderModule {

  private static final Logger LOG = LoggerFactory.getLogger(FixedLinksGraphBuilderModule.class);

  private static final String LINKS_FILE = "links.txt";

  private final List<GtfsBundle> gtfsBundles;
  private final SiteRepository siteRepository;
  private final FixedLinkRepository repository;
  private final DataImportIssueStore issueStore;

  public FixedLinksGraphBuilderModule(
    List<GtfsBundle> gtfsBundles,
    SiteRepository siteRepository,
    FixedLinkRepository repository,
    DataImportIssueStore issueStore
  ) {
    this.gtfsBundles = gtfsBundles;
    this.siteRepository = siteRepository;
    this.repository = repository;
    this.issueStore = issueStore;
  }

  @Override
  public void buildGraph() {
    int total = 0;
    int skipped = 0;

    for (GtfsBundle bundle : gtfsBundles) {
      var source = bundle.getCsvInputSource();
      String feedId = bundle.getFeedId();
      List<FixedLink> links;
      try {
        if (!source.hasResource(LINKS_FILE)) {
          continue;
        }
        try (var in = source.getResource(LINKS_FILE)) {
          links = FixedLinksReader.read(in);
        }
      } catch (IOException e) {
        throw new RuntimeException("Failed to read " + LINKS_FILE + " from " + feedId, e);
      }

      for (FixedLink link : links) {
        StopLocation from = siteRepository.getStopLocation(
          new FeedScopedId(feedId, link.fromStopId())
        );
        StopLocation to = siteRepository.getStopLocation(new FeedScopedId(feedId, link.toStopId()));
        if (from == null || to == null) {
          skipped++;
          continue;
        }
        int c1 = RaptorCostConverter.toRaptorCost(link.durationSec());

        repository.addForward(
          from.getIndex(),
          new FixedLinkTransfer(
            to.getIndex(),
            link.durationSec(),
            c1,
            link.startTimeSec(),
            link.endTimeSec(),
            link.mode()
          )
        );
        repository.addReversed(
          to.getIndex(),
          new FixedLinkTransfer(
            from.getIndex(),
            link.durationSec(),
            c1,
            link.startTimeSec(),
            link.endTimeSec(),
            link.mode()
          )
        );
        total++;
      }
    }

    LOG.info(
      "Added {} fixed links as time-dependent transfers ({} skipped, unknown stop).",
      total,
      skipped
    );
    if (skipped > 0) {
      issueStore.add(
        "FixedLinkUnknownStop",
        "%d fixed links were skipped because they reference a stop not in the feed.",
        skipped
      );
    }
  }
}
