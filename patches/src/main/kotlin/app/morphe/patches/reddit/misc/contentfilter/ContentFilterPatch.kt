package app.morphe.patches.reddit.misc.contentfilter

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.fingerprint
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

// 1. Fingerprint for Text/Post/Comment rendering
internal val textRenderFingerprint = fingerprint {
    returns("V")
    parameters("Ljava/lang/CharSequence;")
    custom { method, classDef ->
        classDef.type.contains("reddit") &&
        method.name == "setText"
    }
}

// 2. Fingerprint for Subreddit Navigation / Viewing
internal val subredditOpenFingerprint = fingerprint {
    returns("V")
    parameters("Ljava/lang/String;")
    strings("subreddit_name", "r/")
}

// 3. Fingerprint for Snoo Avatar & Icon Asset URLs
internal val avatarAssetFingerprint = fingerprint {
    returns("Ljava/lang/String;")
    strings("styles.redditmedia.com", "i.redd.it", "snoo")
}

@Suppress("unused")
val contentFilterPatch = bytecodePatch(
    name = "Custom Keyword and Subreddit Filter",
    description = "Censors specified terms, blocks restricted subreddits, and replaces flagged avatar/icon assets."
) {
    compatibleWith("com.reddit.frontpage")

    execute {
        // Hook 1: Text & Pronoun Censoring
        textRenderFingerprint.method.addInstructions(
            0,
            """
                invoke-static {p1}, Lapp/morphe/extension/reddit/ContentFilterHook;->sanitizeText(Ljava/lang/CharSequence;)Ljava/lang/CharSequence;
                move-result-object p1
            """
        )

        // Hook 2: Subreddit Access Blocker
        subredditOpenFingerprint.method.addInstructions(
            0,
            """
                invoke-static {p1}, Lapp/morphe/extension/reddit/ContentFilterHook;->isBlockedSubreddit(Ljava/lang/String;)Z
                move-result v0
                if-eqz v0, :allow_sub
                return-void
                :allow_sub
                nop
            """
        )

        // Hook 3: Avatar / Banner / Emoji Asset Replacement
        avatarAssetFingerprint.method.let { method ->
            val returnIndex = method.implementation!!.instructions.indexOfLast {
                it.opcode == Opcode.RETURN_OBJECT
            }
            val register = method.getInstruction<OneRegisterInstruction>(returnIndex).registerA

            method.addInstructions(
                returnIndex,
                """
                    invoke-static {v$register}, Lapp/morphe/extension/reddit/ContentFilterHook;->filterAssetUrl(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v$register
                """
            )
        }
    }
}
