package io.github.mcipos.mcstory.common;

import io.github.mcengine.mclibs.api.account.Account;
import io.github.mcengine.mclibs.common.log.LogDraft;
import io.github.mcipos.mcstory.api.model.Story;

/** Says what a change of the stories writes to the log. */
public final class StoryLogEntries {

    private StoryLogEntries() {
    }

    /**
     * Describes a call of the storage.
     *
     * @param method    The function of the storage.
     * @param arguments What it was called with.
     * @param answer    What it answered; null when it answered nothing or failed.
     * @return What changed, or null when the call only reads.
     */
    public static LogDraft describe(String method, Object[] arguments, Object answer) {
        return switch (method) {
            case "saveStory" -> of(LogDraft.activity("story.written"), (Story) arguments[0], answer);
            case "updateStory" -> of(LogDraft.audit("story.changed"), (Story) arguments[0], answer);
            case "deleteStory" -> result(LogDraft.audit("story.deleted").with("story", arguments[0]), answer);
            default -> null;
        };
    }

    private static LogDraft of(LogDraft entry, Story story, Object answer) {
        return about(entry, story.account()).with("story", story.id()).with("title", story.title())
                .with("writer", story.source()).with("length", story.content().length())
                .with("result", Boolean.FALSE.equals(answer) ? "refused" : null);
    }

    private static LogDraft result(LogDraft entry, Object answer) {
        return entry.with("result", Boolean.FALSE.equals(answer) ? "refused" : null);
    }

    private static LogDraft about(LogDraft entry, Account account) {
        return account == null ? entry : entry.account(account);
    }
}
