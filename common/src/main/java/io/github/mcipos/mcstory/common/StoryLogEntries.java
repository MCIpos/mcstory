package io.github.mcipos.mcstory.common;

import io.github.mcengine.mclibs.api.account.Account;
import io.github.mcengine.mclibs.common.log.LogDraft;
import io.github.mcipos.mcstory.api.model.Achievement;
import io.github.mcipos.mcstory.api.model.AwardResult;
import io.github.mcipos.mcstory.api.model.Story;

/** Says what a change of the stories and achievements writes to the log. */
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
            case "award" -> of((Achievement) arguments[0], (AwardResult) answer);
            case "deleteStory" -> result(LogDraft.audit("story.deleted").with("story", arguments[0]), answer);
            case "deleteAchievement" ->
                    result(LogDraft.audit("achievement.deleted").with("achievement", arguments[0]), answer);
            case "retitleAchievement" -> result(LogDraft.audit("achievement.changed")
                    .with("achievement", arguments[0]).with("title", arguments[1]), answer);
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

    private static LogDraft of(Achievement achievement, AwardResult answer) {
        return about(LogDraft.activity("achievement.awarded"), achievement.account()).with("achievement", achievement.key())
                .with("title", answer != null ? answer.achievement().title() : achievement.title()).with("awarded_by", achievement.source())
                .with("result", answer != null && !answer.awarded() ? "already_awarded" : null);
    }

    private static LogDraft about(LogDraft entry, Account account) {
        return account == null ? entry : entry.account(account);
    }
}
