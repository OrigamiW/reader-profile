package io.github.origamiw.reader;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record Profile(
        @NotBlank(message = "Enter a display name.")
        @Size(max = 40, message = "Use at most 40 characters for the display name.")
        @Pattern(regexp = SINGLE_LINE, message = "Enter a display name on one line.")
        String displayName,

        @NotNull(message = "Provide contact information or an empty string.")
        @Size(max = 100, message = "Use at most 100 characters for contact information.")
        @Pattern(regexp = SINGLE_LINE, message = "Enter contact information on one line.")
        String contactInfo,

        @NotNull(message = "Provide a signature or an empty string.")
        @Size(max = 160, message = "Use at most 160 characters for the signature.")
        @Pattern(regexp = "[^\\p{Cs}\\p{Cc}&&[^\\n]]*", message = "Remove control characters from the signature.")
        String signature,

        @NotNull(message = "Choose an avatar.")
        @Pattern(regexp = "fern|sun|moon|wave", message = "Choose fern, sun, moon or wave.")
        String avatar
) {
    private static final String SINGLE_LINE = "[^\\p{Cc}\\p{Cs}\\p{Zl}\\p{Zp}]*";

    static final Profile SAMPLE = new Profile(
            "Alex Morgan", "alex@example.com", "One chapter at a time.", "fern");

    public Profile {
        displayName = trim(displayName);
        contactInfo = trim(contactInfo);
        signature = signature == null ? null : trim(signature.replace("\r\n", "\n").replace('\r', '\n'));
    }

    private static String trim(String text) {
        if (text == null) {
            return null;
        }
        // Match spaces pasted from a browser, including nonbreaking spaces.
        return text.replace('\u00A0', ' ').replace('\u2007', ' ').replace('\u202F', ' ').strip();
    }
}
