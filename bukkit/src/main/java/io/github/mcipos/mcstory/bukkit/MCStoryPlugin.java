package io.github.mcipos.mcstory.bukkit;

import org.bukkit.plugin.java.JavaPlugin;

/**
 * The class the server loads. It only hands the server's calls to {@link MCStoryLifecycle};
 * the API of the plugin is {@code MCStoryProvider}.
 */
public final class MCStoryPlugin extends JavaPlugin {

    private MCStoryLifecycle lifecycle;

    @Override
    public void onEnable() {
        lifecycle = new MCStoryLifecycle(this);
        lifecycle.start();
    }

    @Override
    public void onDisable() {
        lifecycle.stop();
    }
}
