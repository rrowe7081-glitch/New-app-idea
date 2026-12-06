package com.example.data

import android.util.Xml
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.xmlpull.v1.XmlPullParser
import java.io.StringReader
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit

enum class NewsTopic(val label: String) {
    POLICY("Policy"),
    STRAINS("Strains"),
    SCIENCE("Science"),
    CULTURE("Culture")
}

data class NewsArticle(
    val id: String,
    val title: String,
    val summary: String,
    val sourceName: String,
    val publishedAtMillis: Long,
    val publishedLabel: String,
    val articleUrl: String,
    val imageUrl: String,
    val topic: NewsTopic
)

internal data class FeedSource(
    val name: String,
    val url: String,
    val defaultTopic: NewsTopic
)

class CannabisNewsRepository(
    private val client: OkHttpClient = defaultHttpClient()
) {
    private val feedSources = listOf(
        FeedSource("Marijuana Moment", "https://www.marijuanamoment.net/feed/", NewsTopic.POLICY),
        FeedSource("Leafly News", "https://www.leafly.com/news/feed", NewsTopic.STRAINS),
        FeedSource("NORML", "https://norml.org/blog/feed/", NewsTopic.POLICY),
        FeedSource(
            "Cannabis Wire",
            "https://news.google.com/rss/search?q=cannabis+OR+marijuana+legalization+OR+strains&hl=en-US&gl=US&ceid=US:en",
            NewsTopic.CULTURE
        )
    )

    val knownSourceNames: List<String>
        get() = feedSources.map { it.name }

    suspend fun fetchLatestNews(): Result<List<NewsArticle>> = withContext(Dispatchers.IO) {
        try {
            val allBatches = feedSources.map { source ->
                async { fetchSingleFeed(source) }
            }.awaitAll()

            val combined = allBatches.flatten()
            if (combined.isEmpty()) {
                return@withContext Result.failure(IllegalStateException("Unable to load live cannabis news feeds."))
            }

            val deduped = combined
                .distinctBy { it.articleUrl.lowercase(Locale.US) }
                .distinctBy { it.title.lowercase(Locale.US).replace(Regex("[^a-z0-9]"), "") }
                .sortedByDescending { it.publishedAtMillis }
                .take(60)

            Result.success(deduped)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun fetchSingleFeed(source: FeedSource): List<NewsArticle> {
        return try {
            val request = Request.Builder()
                .url(source.url)
                .header("User-Agent", "TerpKit/1.0 (+https://terpkit.app)")
                .header("Accept", "application/rss+xml, application/atom+xml, application/xml, text/xml")
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return emptyList()
                val xmlBody = response.body?.string().orEmpty()
                if (xmlBody.isBlank()) return emptyList()
                parseRssOrAtom(xmlBody, source)
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    internal fun parseRssOrAtom(xml: String, source: FeedSource): List<NewsArticle> {
        val articles = mutableListOf<NewsArticle>()
        val parser = Xml.newPullParser()
        parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
        parser.setInput(StringReader(xml))

        var insideEntry = false
        var currentTag = ""
        var title = ""
        var link = ""
        var description = ""
        var contentEncoded = ""
        var pubDate = ""
        var itemSourceName = ""
        var imageUrl = ""
        val categories = mutableListOf<String>()

        var eventType = parser.eventType
        while (eventType != XmlPullParser.END_DOCUMENT) {
            when (eventType) {
                XmlPullParser.START_TAG -> {
                    val tagName = parser.name.orEmpty().lowercase(Locale.US)
                    currentTag = tagName
                    if (tagName == "item" || tagName == "entry") {
                        insideEntry = true
                        title = ""
                        link = ""
                        description = ""
                        contentEncoded = ""
                        pubDate = ""
                        itemSourceName = ""
                        imageUrl = ""
                        categories.clear()
                    } else if (insideEntry) {
                        when (tagName) {
                            "link" -> {
                                val href = parser.getAttributeValue(null, "href").orEmpty()
                                val rel = parser.getAttributeValue(null, "rel").orEmpty()
                                if (href.isNotBlank() && (rel.isBlank() || rel == "alternate") && link.isBlank()) {
                                    link = href
                                }
                            }
                            "media:content", "media:thumbnail", "enclosure" -> {
                                val mediaUrl = parser.getAttributeValue(null, "url").orEmpty()
                                val type = parser.getAttributeValue(null, "type").orEmpty()
                                if (imageUrl.isBlank() && isHttpUrl(mediaUrl) && (type.isBlank() || type.startsWith("image"))) {
                                    imageUrl = mediaUrl
                                }
                            }
                        }
                    }
                }
                XmlPullParser.TEXT -> {
                    if (insideEntry) {
                        val text = parser.text.orEmpty()
                        when (currentTag) {
                            "title" -> title += text
                            "link" -> if (text.isNotBlank() && link.isBlank()) link += text
                            "description", "summary" -> description += text
                            "content:encoded", "content" -> contentEncoded += text
                            "pubdate", "published", "updated", "dc:date" -> pubDate += text
                            "source" -> itemSourceName += text
                            "category" -> if (text.isNotBlank()) categories.add(text.trim())
                        }
                    }
                }
                XmlPullParser.END_TAG -> {
                    val tagName = parser.name.orEmpty().lowercase(Locale.US)
                    if (tagName == "item" || tagName == "entry") {
                        insideEntry = false
                        val cleanTitleRaw = decodeHtmlEntities(stripHtmlTags(title)).trim()
                        val cleanLink = link.trim()
                        if (cleanTitleRaw.isNotBlank() && isHttpUrl(cleanLink)) {
                            var resolvedSource = decodeHtmlEntities(itemSourceName).trim().ifBlank { source.name }
                            var resolvedTitle = cleanTitleRaw
                            // Google News titles often end with " - Source Name"
                            if (resolvedTitle.contains(" - ")) {
                                val lastDash = resolvedTitle.lastIndexOf(" - ")
                                val tail = resolvedTitle.substring(lastDash + 3).trim()
                                if (tail.length in 2..40 && itemSourceName.isNotBlank()) {
                                    resolvedTitle = resolvedTitle.substring(0, lastDash).trim()
                                } else if (tail.length in 2..40 && source.name == "Cannabis Wire") {
                                    resolvedSource = tail
                                    resolvedTitle = resolvedTitle.substring(0, lastDash).trim()
                                }
                            }

                            val rawBody = contentEncoded.ifBlank { description }
                            if (imageUrl.isBlank()) {
                                imageUrl = extractFirstImageUrl(rawBody)
                            }
                            val cleanSummary = decodeHtmlEntities(stripHtmlTags(description.ifBlank { contentEncoded }))
                                .replace(Regex("\\s+"), " ")
                                .trim()
                                .take(420)
                                .let { summaryText ->
                                    if (summaryText.equals(resolvedTitle, ignoreCase = true)) {
                                        "Read the full story from $resolvedSource for complete details and context."
                                    } else {
                                        summaryText.ifBlank {
                                            "Latest cannabis report published by $resolvedSource."
                                        }
                                    }
                                }

                            val parsedMillis = parseDateMillis(pubDate.trim())
                            val topic = classifyTopic(
                                title = resolvedTitle,
                                summary = cleanSummary,
                                categories = categories,
                                fallback = source.defaultTopic
                            )

                            articles.add(
                                NewsArticle(
                                    id = "${cleanLink.hashCode()}_${articles.size}",
                                    title = resolvedTitle,
                                    summary = cleanSummary,
                                    sourceName = resolvedSource,
                                    publishedAtMillis = parsedMillis,
                                    publishedLabel = formatRelativeDate(parsedMillis),
                                    articleUrl = cleanLink,
                                    imageUrl = imageUrl.takeIf { isHttpUrl(it) }.orEmpty(),
                                    topic = topic
                                )
                            )
                        }
                    }
                    currentTag = ""
                }
            }
            eventType = parser.next()
        }

        return articles
    }

    private fun classifyTopic(
        title: String,
        summary: String,
        categories: List<String>,
        fallback: NewsTopic
    ): NewsTopic {
        val text = "$title ${categories.joinToString(" ")} $summary".lowercase(Locale.US)
        val policyScore = countKeywordMatches(
            text,
            listOf(
                "legaliz", "bill", "senate", "congress", "dea", "reschedul", "schedule iii",
                "governor", "law", "ban", "regulat", "policy", "vote", "ballot", "decriminal",
                "state", "federal", "norml", "tax", "license", "court", "expung"
            )
        )
        val strainScore = countKeywordMatches(
            text,
            listOf(
                "strain", "cultivar", "terpene", "indica", "sativa", "hybrid", "genetics",
                "breeder", "harvest", "flower", "thc", "cbd", "cbn", "cbg", "phenotype",
                "trichome", "kush", "haze", "og", "rosin", "hash"
            )
        )
        val scienceScore = countKeywordMatches(
            text,
            listOf(
                "study", "research", "clinical", "trial", "scientist", "university", "medical",
                "patient", "pain", "anxiety", "sleep", "brain", "endocannabinoid", "health",
                "journal", "published", "therapy", "doctor", "cannabinoid"
            )
        )
        val cultureScore = countKeywordMatches(
            text,
            listOf(
                "culture", "festival", "420", "dispensary", "brand", "music", "art", "chef",
                "edible", "lounge", "market", "industry", "sales", "consumer", "lifestyle"
            )
        )

        val scores = listOf(
            NewsTopic.POLICY to policyScore,
            NewsTopic.STRAINS to strainScore,
            NewsTopic.SCIENCE to scienceScore,
            NewsTopic.CULTURE to cultureScore
        )
        val best = scores.maxByOrNull { it.second }
        return if (best != null && best.second > 0) best.first else fallback
    }

    private fun countKeywordMatches(text: String, keywords: List<String>): Int {
        var count = 0
        for (kw in keywords) {
            if (text.contains(kw)) count++
        }
        return count
    }

    private fun extractFirstImageUrl(html: String): String {
        val match = Regex("""<img[^>]+src=["']([^"']+)["']""", RegexOption.IGNORE_CASE).find(html)
        return match?.groupValues?.getOrNull(1)?.trim().orEmpty()
    }

    private fun stripHtmlTags(raw: String): String {
        return raw.replace(Regex("<[^>]*>"), " ")
    }

    private fun decodeHtmlEntities(input: String): String {
        var text = input
            .replace("&amp;", "&")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
            .replace("&apos;", "'")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&nbsp;", " ")
            .replace("&rsquo;", "’")
            .replace("&lsquo;", "‘")
            .replace("&rdquo;", "”")
            .replace("&ldquo;", "“")
            .replace("&mdash;", "—")
            .replace("&ndash;", "–")
            .replace("&hellip;", "…")
        text = Regex("&#(\\d+);").replace(text) { m ->
            val code = m.groupValues[1].toIntOrNull()
            if (code != null && code in 32..65535) code.toChar().toString() else ""
        }
        text = Regex("&#x([0-9a-fA-F]+);").replace(text) { m ->
            val code = m.groupValues[1].toIntOrNull(16)
            if (code != null && code in 32..65535) code.toChar().toString() else ""
        }
        return text
    }

    private fun parseDateMillis(rawDate: String): Long {
        if (rawDate.isBlank()) return System.currentTimeMillis()
        val formats = listOf(
            "EEE, dd MMM yyyy HH:mm:ss Z",
            "EEE, dd MMM yyyy HH:mm:ss zzz",
            "yyyy-MM-dd'T'HH:mm:ssXXX",
            "yyyy-MM-dd'T'HH:mm:ss'Z'",
            "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'"
        )
        for (pattern in formats) {
            try {
                val sdf = SimpleDateFormat(pattern, Locale.US).apply {
                    timeZone = TimeZone.getTimeZone("UTC")
                }
                val parsed = sdf.parse(rawDate)
                if (parsed != null) return parsed.time
            } catch (_: Exception) {
                // try next pattern
            }
        }
        return System.currentTimeMillis()
    }

    private fun formatRelativeDate(timestampMs: Long): String {
        val diffMs = (System.currentTimeMillis() - timestampMs).coerceAtLeast(0L)
        val minutes = TimeUnit.MILLISECONDS.toMinutes(diffMs)
        val hours = TimeUnit.MILLISECONDS.toHours(diffMs)
        val days = TimeUnit.MILLISECONDS.toDays(diffMs)
        return when {
            minutes < 5 -> "Just now"
            minutes < 60 -> "${minutes}m ago"
            hours < 24 -> "${hours}h ago"
            days < 7 -> "${days}d ago"
            else -> SimpleDateFormat("MMM d", Locale.getDefault()).format(Date(timestampMs))
        }
    }

    private fun isHttpUrl(url: String): Boolean {
        val lower = url.trim().lowercase(Locale.US)
        return lower.startsWith("https://") || lower.startsWith("http://")
    }

    companion object {
        private fun defaultHttpClient(): OkHttpClient = OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .build()
    }
}
