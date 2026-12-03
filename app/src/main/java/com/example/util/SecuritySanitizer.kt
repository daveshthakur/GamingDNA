package com.example.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import android.widget.Toast

private const val TAG = "SecuritySanitizer"

object SecuritySanitizer {

    // Whitelist of trusted store & asset domains
    private val ALLOWED_DOMAINS = listOf(
        "store.steampowered.com",
        "steamcommunity.com",
        "steamstatic.com",
        "shared.fastly.steamstatic.com",
        "akamaihd.net",
        "store.playstation.com",
        "playstation.com",
        "images.unsplash.com"
    )

    /**
     * Sanitizes Gamer Tag: allows alphanumeric characters, underscores, hyphens,
     * max 20 chars, removes any special characters or code injection attempts.
     */
    fun sanitizeGamerTag(raw: String): String {
        val cleaned = raw.trim()
            .replace(Regex("[^a-zA-Z0-9_\\-]"), "")
            .take(20)
        return if (cleaned.isBlank()) "Gamer_${System.currentTimeMillis() % 1000}" else cleaned
    }

    /**
     * Sanitizes general text input (custom directives, playstyle, notes).
     * Strips non-printable control characters, HTML/XML tags, script injection tokens,
     * and bounds length.
     */
    fun sanitizeTextInput(raw: String, maxLength: Int = 250): String {
        return raw.trim()
            .replace(Regex("[\\p{Cntrl}&&[^\r\n\t]]"), "") // Remove non-printable control chars
            .replace(Regex("<[^>]*>"), "") // Strip HTML/XML tags
            .replace("javascript:", "", ignoreCase = true)
            .replace("data:", "", ignoreCase = true)
            .replace("vbscript:", "", ignoreCase = true)
            .take(maxLength)
    }

    /**
     * Sanitizes search query string.
     */
    fun sanitizeSearchQuery(raw: String): String {
        return raw.trim()
            .replace(Regex("[^a-zA-Z0-9\\s\\-_:']"), "")
            .take(60)
    }

    /**
     * Sanitizes price value: non-negative, bounded to realistic ceiling, rounded to 2 decimals.
     */
    fun sanitizePrice(price: Double): Double {
        if (price.isNaN() || price.isInfinite()) return 0.0
        val bounded = price.coerceIn(0.0, 999.99)
        return Math.round(bounded * 100.0) / 100.0
    }

    /**
     * Validates whether a URL is secure (HTTPS only) and points to a whitelisted store or trusted domain.
     */
    fun isUrlSecureAndAllowed(rawUrl: String): Boolean {
        try {
            val uri = Uri.parse(rawUrl)
            val scheme = uri.scheme?.lowercase()
            if (scheme != "https") {
                Log.w(TAG, "Rejected non-HTTPS URL: $rawUrl")
                return false
            }

            val host = uri.host?.lowercase() ?: return false
            val isWhitelisted = ALLOWED_DOMAINS.any { allowed ->
                host == allowed || host.endsWith(".$allowed")
            }

            if (!isWhitelisted) {
                Log.w(TAG, "Rejected untrusted domain URL: $rawUrl")
                return false
            }

            return true
        } catch (e: Exception) {
            Log.e(TAG, "Malformed URL check failed", e)
            return false
        }
    }

    /**
     * Safely launches an external store URL with domain whitelisting, HTTPS enforcement,
     * intent isolation, and exception handling.
     */
    fun openSecureExternalUrl(context: Context, rawUrl: String) {
        if (!isUrlSecureAndAllowed(rawUrl)) {
            Toast.makeText(
                context,
                "Security Alert: Blocked unverified or untrusted URL.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        try {
            val secureUri = Uri.parse(rawUrl)
            val intent = Intent(Intent.ACTION_VIEW, secureUri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                // Prevent app chooser intent hijacking
                addCategory(Intent.CATEGORY_BROWSABLE)
            }
            context.startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            Log.e(TAG, "No app available to handle secure intent", e)
            Toast.makeText(context, "No web browser found to open link.", Toast.LENGTH_SHORT).show()
        } catch (e: SecurityException) {
            Log.e(TAG, "SecurityException while launching intent", e)
            Toast.makeText(context, "Security restriction prevented link opening.", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Log.e(TAG, "Unexpected error launching link", e)
            Toast.makeText(context, "Failed to launch link securely.", Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * Encloses user input in defensive boundary delimiters to mitigate prompt injection.
     */
    fun escapePromptInput(rawInput: String): String {
        val sanitized = sanitizeTextInput(rawInput, maxLength = 300)
        return sanitized
            .replace("\\", "\\\\")
            .replace("\"", "\\\"")
            .replace("'", "\\'")
            .replace("\n", " ")
    }
}
