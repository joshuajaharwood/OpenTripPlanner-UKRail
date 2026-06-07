package org.opentripplanner.ext.fixedlinks.configure;

import dagger.Binds;
import dagger.Module;
import org.opentripplanner.ext.fixedlinks.FixedLinkRepository;
import org.opentripplanner.ext.fixedlinks.internal.DefaultFixedLinkRepository;

@Module
public interface FixedLinkRepositoryModule {
  @Binds
  FixedLinkRepository bindRepository(DefaultFixedLinkRepository repo);
}
