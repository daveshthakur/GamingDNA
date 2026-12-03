package com.example.util

import android.content.Context
import android.content.Intent
import com.example.data.local.WishlistItemEntity
import com.example.data.model.Currencies
import com.example.data.model.Currency
import com.example.data.model.GameItem

object SocialShareHelper {

    /**
     * Shares a single wishlisted game using Android's Intent.ACTION_SEND to messaging/social apps.
     */
    fun shareWishlistGame(
        context: Context,
        item: WishlistItemEntity,
        currency: Currency = Currencies.USD
    ) {
        val currentPriceStr = Currencies.format(item.currentPrice, currency)
        val originalPriceStr = Currencies.format(item.originalPrice, currency)
        val targetAlertStr = Currencies.format(item.targetAlertPrice, currency)

        val storeUrl = when {
            item.steamUrl.isNotBlank() -> item.steamUrl
            item.psStoreUrl.isNotBlank() -> item.psStoreUrl
            else -> "https://store.steampowered.com/search/?term=" + item.title.replace(" ", "+")
        }

        val shareText = buildString {
            append("🎮 Check out this game on my GamingDNA Wishlist!\n\n")
            append("🔥 ${item.title.uppercase()}\n")
            append("💰 Price: $currentPriceStr (-${item.discountPercent}% OFF, was $originalPriceStr)\n")
            if (item.targetAlertPrice > 0) {
                append("🎯 My Target Alert: $targetAlertStr\n")
            }
            if (item.isAllTimeLow) {
                append("⚡ ALL-TIME LOWEST PRICE RECORD!\n")
            }
            if (item.note.isNotBlank()) {
                append("📝 Note: \"${item.note}\"\n")
            }
            if (item.platforms.isNotBlank()) {
                append("🕹️ Platforms: ${item.platforms}\n")
            }
            append("\n🛒 Store Deal Link: $storeUrl\n\n")
            append("— Tracked via GamingDNA: Cyberpunk Game Radar & AI Price Intelligence")
        }

        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "🎮 Deal Alert: ${item.title} ($currentPriceStr)")
            putExtra(Intent.EXTRA_TEXT, shareText)
        }

        val chooser = Intent.createChooser(sendIntent, "Share ${item.title} deal via")
        chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(chooser)
    }

    /**
     * Shares the user's entire wishlist collection using Intent.ACTION_SEND.
     */
    fun shareEntireWishlist(
        context: Context,
        items: List<WishlistItemEntity>,
        currency: Currency = Currencies.USD
    ) {
        if (items.isEmpty()) return

        val shareText = buildString {
            append("📋 MY GAMING DNA WISHLIST (${items.size} Games Tracked)\n")
            append("Here are the games I'm watching for upcoming Steam & PlayStation price drops:\n\n")

            items.forEachIndexed { index, item ->
                val priceStr = Currencies.format(item.currentPrice, currency)
                append("${index + 1}. ${item.title} — $priceStr (-${item.discountPercent}%)")
                if (item.isAllTimeLow) append(" [ALL-TIME LOW]")
                append("\n")
                val link = item.steamUrl.ifBlank { item.psStoreUrl }
                if (link.isNotBlank()) {
                    append("   🔗 $link\n")
                }
            }

            append("\n✨ Curated with GamingDNA: AI Game Price Radar & Matchmaker")
        }

        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "📋 My GamingDNA Wishlist (${items.size} Games)")
            putExtra(Intent.EXTRA_TEXT, shareText)
        }

        val chooser = Intent.createChooser(sendIntent, "Share Wishlist via")
        chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(chooser)
    }

    /**
     * Shares a GameItem directly from the catalog or detail bottom sheet using Intent.ACTION_SEND.
     */
    fun shareGameItem(
        context: Context,
        game: GameItem,
        currency: Currency = Currencies.USD
    ) {
        val currentPriceStr = Currencies.format(game.currentPrice, currency)
        val originalPriceStr = Currencies.format(game.originalPrice, currency)
        val storeUrl = game.steamUrl.ifBlank { game.psStoreUrl }

        val shareText = buildString {
            append("🎮 Deal Recommendation: ${game.title}\n\n")
            append("💰 Current Price: $currentPriceStr (-${game.discountPercent}% OFF, retail $originalPriceStr)\n")
            append("🧬 Match Score: ${game.dnaMatchPercent}% | ${game.tagline}\n")
            append("📊 Price Prediction: ${game.prediction.decision.label} (${game.prediction.analysisDetail})\n")
            if (game.isAllTimeLow) {
                append("⚡ ALL-TIME LOW PRICE!\n")
            }
            if (storeUrl.isNotBlank()) {
                append("\n🛒 Store Link: $storeUrl\n\n")
            }
            append("— Shared from GamingDNA")
        }

        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "🎮 Check out ${game.title} on sale!")
            putExtra(Intent.EXTRA_TEXT, shareText)
        }

        val chooser = Intent.createChooser(sendIntent, "Share ${game.title} deal via")
        chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(chooser)
    }
}
