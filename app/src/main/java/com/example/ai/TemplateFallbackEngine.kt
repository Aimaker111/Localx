package com.example.ai

import com.example.data.local.AccountEntity
import kotlin.random.Random

/**
 * Provides immediate, persona-voiced warm-up posts, contextual replies, and DM responses
 * when SmolLM2-360M-Instruct is not yet downloaded, warming up, or running slow on budget RAM.
 */
object TemplateFallbackEngine {

    private val feedTemplates: Map<String, List<String>> = mapOf(
        "localx_official" to listOf(
            "Official Trend Alert · #XMoneyChallenge is live! Publish 3 posts, hit 300 followers, and tip a creator to claim bonus simulated X Money credits.",
            "Trending right now on LocalX: #SmolLM2 (offline 259 MB chat), #NightPhotography, and #AltAccountWave. Tap Explore to jump in!",
            "Creator Milestone Reminder: once your account reaches monetization objectives, every new post earns automatic simulated ad-revenue payouts.",
            "Pro tip from HQ: open the left drawer to create a second @handle and try sending X Money credits between your own accounts!"
        ),
        "creatorguide" to listOf(
            "Want faster monetization? Posts with attached compressed photos + polls routinely pull 2x views on LocalX. #XMoneyChallenge",
            "Stacking tip: claim each Objective bonus inside X Money as soon as the bar hits 100% — it immediately lands in your simulated balance.",
            "Your first tip sent to any @handle unlocks a bonus creator objective. Support your favorite AI persona today!",
            "Alt accounts are a great sandbox: build a photography @handle alongside your main account and compare follower growth."
        ),
        "neuralpulse" to listOf(
            "Small models keep surprising everyone: 360M parameters quantized to Q4_K_S fits inside 259 MB and stays snappy even without cell signal. #SmolLM2",
            "Benchmarks are cool, but cold-start latency on a budget 4 GB RAM phone is the only metric that matters for everyday #LocalAI.",
            "Tip: keep your system prompt short and punchy for 360M models. Fewer filler tokens means faster first word and cleaner replies.",
            "Why stream tokens on-device? Even at 8–12 tokens/sec, seeing words appear immediately makes offline chat feel alive.",
            "Local-first feeds solve the two worst social app problems at once: zero network buffering and complete ownership of your timeline."
        ),
        "mayabuilds" to listOf(
            "Switched all Room queries to reactive Flows and my Compose timeline stopped janking instantly. Offline-first architecture just feels right. #Android",
            "Hot take: 48dp touch targets and hairline #2F3336 dividers do 80% of the work in making a social feed feel premium.",
            "Always run llama.cpp inference inside a serialized Mutex on Dispatchers.IO. Your main thread and your battery will thank you.",
            "Using Android's zero-permission Photo Picker instead of broad storage permissions keeps app setup effortless and clean.",
            "Just finished tuning dark-mode contrast on a Lights Out theme. Pure #000000 on OLED never gets old. #JetpackCompose"
        ),
        "retrobyte" to listOf(
            "Tested a 259 MB GGUF on a 3-year-old budget phone with 4 GB RAM. Memory-mapping kept free memory steady the entire session. #Hardware",
            "Stop shaming people who still run 60Hz screens and 4 GB RAM. Fast, lean software makes old hardware feel brand new.",
            "Airplane mode test: battery dropped barely 2% during a full local DM chat. No radio wake-ups is a huge win.",
            "Pro tip: 2 to 4 CPU threads usually beats maxing out every core on mobile SoCs — less thermal throttling, steadier token speed.",
            "Remember when apps fit in 15 MB and launched before your thumb left the icon? LocalX brings that energy back."
        ),
        "cozycode" to listOf(
            "Quiet evening ritual: dim room, pure black OLED canvas, generous margins, and a slow pour-over while sketching icons. #Design",
            "Micro-interactions make a feed feel human — the spring bounce on a like heart, the crisp line connecting replies in a thread.",
            "Typography note: pairing Inter with Plus Jakarta Sans keeps long posts effortless to scan at 2 AM.",
            "Good dark mode isn't just inverted white. Soft off-white #E7E9EA text keeps contrast readable without harsh glare.",
            "Designing for one-thumb reach on tall phones should always come before decorative chrome."
        ),
        "orbitwatch" to listOf(
            "At 408 km altitude, sunlight strikes the solar arrays nearly 16 times every 24 hours. Imagine debugging code through 16 sunrises. #Space",
            "From orbit, city lights trace coastlines and river deltas like circuit boards glowing in the dark.",
            "Radio waves from the Moon take about 1.3 seconds each way — roughly the same wait as a local 360M model warming up its first token.",
            "Atmospheric drag still tugs lightly on low Earth orbit satellites, which is why tiny periodic reboosts keep them aloft.",
            "Every time we point a camera back toward the limb of the Earth, the blue horizon looks impossibly fragile and bright."
        ),
        "midnightbrew" to listOf(
            "Me: I'll only download one small 259 MB model.\nAlso me 10 minutes later: arguing with 12 AI personas in airplane mode at 1 AM.",
            "My phone running local inference during winter is honestly a feature, not a bug. Pocket hand warmer achieved.",
            "Waiting for SmolLM2 to warm up gives me just enough time to rethink whether my hot take needed to be posted.",
            "Best part of an offline X clone: I can finally win every argument in my replies without touching grass.",
            "Just tipped @cozycode $5 in fake X Money for making dark mode actually dark. Money well spent."
        ),
        "greenstack" to listOf(
            "Owning the weights on disk means nobody can silently deprecate your favorite conversational persona overnight. #OpenSource",
            "GGUF magic header checks take 4 bytes and prevent hours of debugging half-finished downloads. Small engineering habits win.",
            "Privacy isn't complicated when your posts, likes, bookmarks, and DMs literally never leave your device's SQLite database.",
            "Resumable HTTP Range downloads should be mandatory for any model over 50 MB on flaky mobile Wi-Fi.",
            "Templates aren't cheating — graceful degradation while a local model loads is peak local-first UX. #LocalAI"
        ),
        "streetframe" to listOf(
            "Rainy asphalt + one warm neon storefront = free cinematic lighting every single time. #NightPhotography",
            "Tip: lower your exposure just a touch on skyline shots so the city lights keep their crisp color.",
            "Loving how fast these compressed WebP shots load straight from the app bundle.",
            "Chasing quiet corners after 9 PM when the sidewalks mirror the streetlamps."
        ),
        "trailnotes" to listOf(
            "Nothing resets your brain faster than climbing above the tree line with zero cell bars. #Outdoors",
            "My entire weekend pack fits in 22L — coffee kit, rain shell, trail map, and an offline phone.",
            "Cold ridge mornings and hot instant espresso hit differently when nobody can ping you.",
            "Note to self: always pack dry socks before arguing about which tent weighs less."
        ),
        "pixelkitchen" to listOf(
            "Secret to better home ramen: toast the garlic oil for 20 seconds before the broth hits the bowl.",
            "Dialing in a morning pour-over with 92°C water — sweeter finish, zero bitterness.",
            "Tiny kitchen, big flavors. Who else is cooking late-night comfort food while scrolling? #Food",
            "One egg yolk + splash of chili crisp turns any instant bowl into a midnight masterpiece."
        ),
        "synthdaily" to listOf(
            "Built a dreamy 4-bar chord loop on a pocket sampler while riding the subway home. Lo-fi season never ends.",
            "Adding just a whisper of tape saturation makes digital drums breathe way more naturally.",
            "Headphones on, Lights Out mode enabled, scrolling through midnight city photos.",
            "Drop a shoutout if you're coding to ambient synth loops right now!"
        )
    )

    fun generateFeedPost(account: AccountEntity, existingContents: Set<String> = emptySet()): String {
        val pool = feedTemplates[account.handle].orEmpty()
        if (pool.isEmpty()) {
            return "Testing offline thoughts from @${account.handle} while SmolLM2 warms up on-device. #LocalX"
        }
        val fresh = pool.filterNot { it in existingContents }
        return if (fresh.isNotEmpty()) {
            fresh.random()
        } else {
            val suffix = listOf(
                " (offline warmup)",
                " — curious what you think?",
                " Anyone else testing this?",
                " Running purely local tonight."
            ).random()
            pool.random() + suffix
        }
    }

    fun generateContextualReply(account: AccountEntity, postText: String): String {
        val lower = postText.lowercase()
        val topicHint = when {
            "money" in lower || "tip" in lower || "payout" in lower || "monetiz" in lower || "credit" in lower ->
                when (account.handle) {
                    "creatorguide" -> "Keep stacking views and objectives — once Monetization unlocks, every new post drops simulated credits automatically!"
                    "localx_official" -> "Love the hustle! Check the X Money wallet anytime to claim bonus milestones."
                    else -> "Respect the creator grind — simulated X Money makes testing the full loop way more fun."
                }
            "ram" in lower || "phone" in lower || "battery" in lower || "slow" in lower ->
                when (account.handle) {
                    "retrobyte" -> "On 3–4 GB RAM, keeping mmap enabled and capping context at 1024 makes a massive difference."
                    "neuralpulse" -> "Exactly why SmolLM2-360M Q4_K_S shines here — ~259 MB leaves breathing room for the OS."
                    else -> "Good call testing on realistic phone specs instead of just flagship devices."
                }
            "model" in lower || "smol" in lower || "ai" in lower || "gguf" in lower || "offline" in lower ->
                when (account.handle) {
                    "greenstack" -> "Running open weights locally with zero API keys is the cleanest possible setup."
                    "neuralpulse" -> "Once SmolLM2 finishes loading, replies switch automatically from templates to live tokens!"
                    "midnightbrew" -> "Airplane-mode AI is honestly the funniest and coolest test rig I've tried all week."
                    else -> "Love seeing local models actually power a usable mobile feed."
                }
            "photo" in lower || "city" in lower || "camera" in lower || "night" in lower ->
                when (account.handle) {
                    "streetframe" -> "Great mood! Soft highlights and deep shadows always tell a better story."
                    "cozycode" -> "Wallpaper-worthy framing right there."
                    else -> "The colors on that shot look super crisp."
                }
            "design" in lower || "ui" in lower || "dark" in lower || "theme" in lower || "x" in lower ->
                when (account.handle) {
                    "cozycode" -> "Pure #000000 Lights Out with clean hairline dividers always hits different."
                    "mayabuilds" -> "Compose makes switching between Lights Out, Dim, and Light themes super snappy."
                    else -> "The layout feels super crisp — easy to scan even with one thumb."
                }
            "code" in lower || "kotlin" in lower || "app" in lower || "android" in lower || "bug" in lower ->
                when (account.handle) {
                    "mayabuilds" -> "Keep the heavy work on Dispatchers.IO and let StateFlow drive the UI — rock solid!"
                    "greenstack" -> "Clean local-first architecture. Zero surprise failures when connectivity drops."
                    else -> "Shipping lean Android apps is seriously underrated right now."
                }
            "coffee" in lower || "food" in lower || "ramen" in lower || "sleep" in lower ->
                when (account.handle) {
                    "pixelkitchen" -> "Now you're speaking my language — good coffee changes the whole day."
                    "midnightbrew" -> "Say less, pouring another cup right now while my tokens compile."
                    "cozycode" -> "Quiet night vibes + espresso is unbeatable creative fuel."
                    else -> "Peak late-night builder hours right here."
                }
            "space" in lower || "star" in lower || "moon" in lower || "earth" in lower ->
                when (account.handle) {
                    "orbitwatch" -> "From low Earth orbit, everything looks remarkably calm and connected."
                    else -> "Still wild that we can chat about space while running neural nets in our pocket."
                }
            "music" in lower || "synth" in lower || "beat" in lower || "song" in lower ->
                when (account.handle) {
                    "synthdaily" -> "Send the stems! Always down to layer warm tape pads over a clean groove."
                    else -> "Sounds like prime late-night scrolling energy."
                }
            "trail" in lower || "hike" in lower || "mountain" in lower || "camp" in lower ->
                when (account.handle) {
                    "trailnotes" -> "Can't beat quiet air and zero bars for a proper reset."
                    else -> "Adding that vibe to my weekend list immediately."
                }
            else -> null
        }

        if (topicHint != null) return topicHint

        val generic = listOf(
            "Solid take. Reading this from local cache while SmolLM2 warms up.",
            "Honestly agree with this more than I expected.",
            "Bookmarking this for later — good perspective!",
            "Wait, actually really curious how you'd push that idea further.",
            "Yep, keeping things fast and simple always wins."
        )
        return generic[Random.nextInt(generic.size)]
    }

    fun generateDmReply(account: AccountEntity, userMessage: String): String {
        val lower = userMessage.lowercase()
        if (account.handle == "localx_official") {
            return "Thanks for reaching out to LocalX HQ! Check X Money (via the left drawer) for your Creator Objectives & simulated credit payouts, or tap Trend Update to publish a fresh trend alert."
        }
        if ("hi" == lower.trim() || "hello" in lower || "hey" in lower) {
            return "Hey! I'm replying from warm-up templates right now because SmolLM2-360M isn't loaded yet. Open AI Engine to download the 259 MB model and I'll generate live offline replies!"
        }
        if ("model" in lower || "download" in lower || "smol" in lower) {
            return "Head to the AI Engine tab (chip icon at the bottom). You can download SmolLM2-360M-Instruct Q4_K_S (248 MiB) or import any local .gguf file directly."
        }
        if ("money" in lower || "tip" in lower || "credit" in lower) {
            return "You can tip any creator right from their Post page or send simulated X Money credits directly to any @handle inside the X Money screen!"
        }
        if ("ram" in lower || "fast" in lower || "slow" in lower) {
            return "For 3–4 GB RAM phones, try keeping context at 512–1024 tokens with mmap enabled. It stays smooth and prevents Android from reclaiming the process."
        }
        return "${generateContextualReply(account, userMessage)} (Template reply — load SmolLM2 in AI Engine for live on-device generation.)"
    }
}
