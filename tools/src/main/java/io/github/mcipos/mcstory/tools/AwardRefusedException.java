package io.github.mcipos.mcstory.tools;

/**
 * An award that is not allowed, with a reason the AI can read.
 */
final class AwardRefusedException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    AwardRefusedException(String reason) {
        super(reason);
    }
}
