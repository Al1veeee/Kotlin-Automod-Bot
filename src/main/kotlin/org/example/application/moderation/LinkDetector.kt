package org.example.application.moderation

import java.util.regex.Pattern

class LinkDetector {
    private val linkPattern = Pattern.compile(
        """https?:\/\/(www\.)?[-a-zA-Z0-9@:%._\+~#=]{1,256}\.[a-zA-Z0-9()]{1,6}\b([-a-zA-Z0-9()@:%_\+.~#?&//=]*)""",
        Pattern.CASE_INSENSITIVE,
    )

    fun containsLink(text: String): Boolean = linkPattern.matcher(text).find()
}
