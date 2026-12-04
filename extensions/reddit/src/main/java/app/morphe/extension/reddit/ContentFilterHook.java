package app.morphe.extension.reddit;

import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;

public class ContentFilterHook {

    // Blacklisted words, phrases, and pronoun tags
    private static final List<String> BLOCKED_TERMS = Arrays.asList(
        "lgbt", "lgbtq", "lgbtq+", "transgender", "trans rights", "i'm trans",
        "coming out", "gay", "lesbian", "bisexual", "nonbinary", "non-binary",
        "queer", "pride flag", "they/them", "them/they", "she/they", "he/they",
        "it/its", "it/it", "pronouns"
    );

    // Subreddits to block from opening
    private static final List<String> BLOCKED_SUBREDDITS = Arrays.asList(
        "lgbt", "trans", "asktransgender", "gay", "lesbian", "actuallesbians",
        "gaybros", "bisexual", "nonbinary", "traaaaaaannnnnnnnnns", "egg_irl"
    );

    // Snoo accessory / flag asset keywords to replace with default Reddit Snoo
    private static final List<String> BLOCKED_ASSET_KEYS = Arrays.asList(
        "pride", "rainbow", "trans_flag", "lgbt", "flag_heart", "progress_flag"
    );

    private static final String DEFAULT_AVATAR_URL =
        "https://www.redditstatic.com/avatars/defaults/v2/avatar_default_1.png";

    private static final Pattern CENSOR_PATTERN;

    static {
        StringBuilder regex = new StringBuilder("(?i)\\b(");
        for (int i = 0; i < BLOCKED_TERMS.size(); i++) {
            regex.append(Pattern.quote(BLOCKED_TERMS.get(i)));
            if (i < BLOCKED_TERMS.size() - 1) {
                regex.append("|");
            }
        }
        regex.append(")\\b");
        CENSOR_PATTERN = Pattern.compile(regex.toString());
    }

    public static CharSequence sanitizeText(CharSequence input) {
        if (input == null) return null;
        String text = input.toString();
        if (text.isEmpty()) return input;
        return CENSOR_PATTERN.matcher(text).replaceAll("[CENSORED]");
    }

    public static boolean isBlockedSubreddit(String subredditName) {
        if (subredditName == null) return false;
        String cleaned = subredditName.toLowerCase().replace("r/", "").trim();
        for (String blocked : BLOCKED_SUBREDDITS) {
            if (cleaned.equals(blocked) || cleaned.contains(blocked)) {
                return true;
            }
        }
        return false;
    }

    public static String filterAssetUrl(String url) {
        if (url == null) return null;
        String lower = url.toLowerCase();
        for (String key : BLOCKED_ASSET_KEYS) {
            if (lower.contains(key)) {
                return DEFAULT_AVATAR_URL;
            }
        }
        return url;
    }
}
