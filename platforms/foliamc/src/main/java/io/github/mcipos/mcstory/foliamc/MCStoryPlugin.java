package io.github.mcipos.mcstory.foliamc;

import io.github.mcipos.mcstory.bukkit.AbstractMCStoryPlugin;
import io.github.mcipos.mcstory.bukkit.scheduler.PlatformScheduler;
import io.github.mcipos.mcstory.foliamc.scheduler.FoliaPlatformScheduler;

/**
 * Folia entry point. Installs the region aware scheduler and inherits the shared
 * bootstrap from {@link AbstractMCStoryPlugin}.
 */
public class MCStoryPlugin extends AbstractMCStoryPlugin {

    /**
     * {@inheritDoc}
     */
    @Override
    protected PlatformScheduler createScheduler() {
        return new FoliaPlatformScheduler(this);
    }
}
