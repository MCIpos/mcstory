package io.github.mcipos.mcstory.spigotmc;

import io.github.mcipos.mcstory.bukkit.AbstractMCStoryPlugin;
import io.github.mcipos.mcstory.bukkit.scheduler.BukkitPlatformScheduler;
import io.github.mcipos.mcstory.bukkit.scheduler.PlatformScheduler;

/**
 * SpigotMC entry point. Installs the classic Bukkit scheduler and inherits the
 * shared bootstrap from {@link AbstractMCStoryPlugin}.
 */
public class MCStoryPlugin extends AbstractMCStoryPlugin {

    /**
     * {@inheritDoc}
     */
    @Override
    protected PlatformScheduler createScheduler() {
        return new BukkitPlatformScheduler(this);
    }
}
