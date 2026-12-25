package io.github.mcipos.mcstory.tools;

import io.github.mcengine.mclibs.api.agent.AgentTool;

import java.util.List;

/**
 * What every MCStory tool has in common: the texts the AI and the permission
 * check read, and the server port it works through.
 */
abstract class StoryTool implements AgentTool {

    /**
     * The server port.
     */
    final StoryToolPort port;

    private final String name;
    private final String permission;
    private final String description;
    private final String schema;
    private final boolean confirmation;

    /**
     * Creates the tool.
     *
     * @param port        The server port.
     * @param name        The name the AI calls the tool by.
     * @param permission  The node a player needs before the tool is offered or run for them.
     * @param description What the tool does, written for the AI.
     * @param schema      The JSON schema of the arguments.
     */
    StoryTool(StoryToolPort port, String name, String permission, String description, String schema) {
        this(port, name, permission, description, schema, false);
    }

    /**
     * Creates the tool.
     *
     * @param port         The server port.
     * @param name         The name the AI calls the tool by.
     * @param permission   The node a player needs before the tool is offered or run for them.
     * @param description  What the tool does, written for the AI.
     * @param schema       The JSON schema of the arguments.
     * @param confirmation Whether a person has to confirm each call.
     */
    StoryTool(StoryToolPort port, String name, String permission, String description, String schema,
              boolean confirmation) {
        this.port = port;
        this.name = name;
        this.permission = permission;
        this.description = description;
        this.schema = schema;
        this.confirmation = confirmation;
    }

    @Override
    public final String getName() {
        return name;
    }

    @Override
    public final String getDescription() {
        return description;
    }

    @Override
    public final String getParametersJsonSchema() {
        return schema;
    }

    @Override
    public final List<String> getCategories() {
        return StoryTools.CATEGORIES;
    }

    @Override
    public final String getPermission() {
        return permission;
    }

    @Override
    public final boolean needsConfirmation() {
        return confirmation;
    }
}
