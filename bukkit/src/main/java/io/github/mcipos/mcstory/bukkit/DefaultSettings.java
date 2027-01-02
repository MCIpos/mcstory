package io.github.mcipos.mcstory.bukkit;

/** Every setting of this plugin with its default. The database of MCLibs holds what differs. */
public final class DefaultSettings {

    /** YAML with a comment above each setting, which the AI reads. */
    public static final String YAML = """
        # What players are told in the chat. A change counts without a restart.
        alerts:
          # true or false: a new story tells about them.
          story_written: true

        # -----------------------------------------------------------------------------
        #  Archive storage
        # -----------------------------------------------------------------------------
        #  type: sqlite (default, a local file in the plugin folder) or central (the
        #  MCEngine central server configured under central_server).
        # -----------------------------------------------------------------------------
        database:
          type: sqlite
          sqlite:
            # File name inside the plugin data folder
            file: "mcstory.db"

        # Central server keeping the archive for the whole network, used when
        # database.type is "central". Every game server on the network points at the
        # same MCEngine/server-axum deployment.
        central_server:
          # Base URL of the central server (no trailing slash). It must use https,
          # except for a server on this machine.
          url: "https://server.com"
          # An issued key of the central server ("mcc_..."), recommended: one per game
          # server, scoped to what its plugins need. It signs each request and is never
          # sent. The master key (MCCENTRAL_SERVER_API_KEY) works too.
          token: ""
          # HTTP request timeout in seconds
          timeout_seconds: 10

        # -----------------------------------------------------------------------------
        #  Chronicle
        # -----------------------------------------------------------------------------
        #  Raw events wait in memory; every interval_seconds MCStory's agent reads up
        #  to batch_size of them and writes the stories they deserve.
        #  When more than queue_capacity events wait, new ones are dropped.
        # -----------------------------------------------------------------------------
        chronicle:
          enabled: true
          interval_seconds: 300
          batch_size: 25
          queue_capacity: 500

        # Which server events MCStory reports to itself. Other plugins add their own
        # through the MCStoryProvider service.
        capture:
          advancements: true
          deaths: true
          first_joins: true
        """;

    private DefaultSettings() {
    }
}
