package com.example.data

enum class QuizTopic(
    val id: String,
    val title: String,
    val subtitle: String,
    val rewardPoints: Int,
) {
    DAILY("daily", "Daily Challenge", "5 fresh questions • Streak bonus", 150),
    SAFETY("safety", "Safety & Smart Play", "Spot scams & protect accounts", 80),
    BUILDING("building", "Game Building", "Studio tools, Luau & physics", 75),
    STYLE("style", "Avatar & Style", "Accessories, themes & classics", 65),
    HISTORY("history", "Classic History", "Iconic milestones & genres", 70),
}

data class QuizQuestion(
    val id: String,
    val topic: QuizTopic,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
)

enum class RewardType {
    THEME_ACCENT,
    BADGE,
    TITLE,
    FRAME,
    TROPHY,
}

data class RewardItem(
    val id: String,
    val title: String,
    val description: String,
    val cost: Int,
    val type: RewardType,
    val payload: String,
)

data class WheelSlice(
    val label: String,
    val points: Int,
)

object ContentCatalog {
    const val DAILY_CHECK_IN_BASE = 50
    const val DAILY_GAME_POINTS_CAP = 300

    val wheelSlices = listOf(
        WheelSlice("+25", 25),
        WheelSlice("+50", 50),
        WheelSlice("+75", 75),
        WheelSlice("+100", 100),
        WheelSlice("+40", 40),
        WheelSlice("+150", 150),
        WheelSlice("+60", 60),
        WheelSlice("+200", 200),
    )

    val rewards = listOf(
        RewardItem(
            id = "accent_cobalt",
            title = "Cyber Cobalt Theme",
            description = "Unlocks the vibrant electric blue Material 3 accent across the whole app.",
            cost = 250,
            type = RewardType.THEME_ACCENT,
            payload = "cobalt",
        ),
        RewardItem(
            id = "frame_neon",
            title = "Diamond Avatar Frame",
            description = "Adds a glowing golden-emerald border around your player crest on Home.",
            cost = 350,
            type = RewardType.FRAME,
            payload = "neon_frame",
        ),
        RewardItem(
            id = "accent_gold",
            title = "Amber Gold Theme",
            description = "Unlocks the prestige golden Material 3 accent palette for champions.",
            cost = 450,
            type = RewardType.THEME_ACCENT,
            payload = "gold",
        ),
        RewardItem(
            id = "badge_crown",
            title = "Golden Crown Badge",
            description = "Displays a gleaming virtual crown icon right beside your player title.",
            cost = 600,
            type = RewardType.BADGE,
            payload = "crown",
        ),
        RewardItem(
            id = "title_explorer",
            title = "Star Explorer Title",
            description = "Equip the custom 'Star Explorer' rank banner on your Home profile.",
            cost = 800,
            type = RewardType.TITLE,
            payload = "Star Explorer",
        ),
        RewardItem(
            id = "trophy_master",
            title = "Master Quizzer Trophy",
            description = "Collector's digital showcase trophy celebrating safe trivia mastery.",
            cost = 1200,
            type = RewardType.TROPHY,
            payload = "Master Quizzer",
        ),
        RewardItem(
            id = "title_legend",
            title = "Arcade Legend Title",
            description = "Equip the rare 'Arcade Legend' rank banner on your Home dashboard.",
            cost = 1600,
            type = RewardType.TITLE,
            payload = "Arcade Legend",
        ),
    )

    val allQuestions = listOf(
        // Safety & Smart Play
        QuizQuestion(
            id = "s1",
            topic = QuizTopic.SAFETY,
            prompt = "A website promises '10,000 Free Robux' if you enter your password. What should you do?",
            options = listOf(
                "Use a second password just in case",
                "Close it immediately — it's a phishing scam",
                "Share it with friends to test first",
                "Enter only your username and birthday",
            ),
            correctIndex = 1,
            explanation = "No real platform or third-party app ever gives free currency in exchange for your password. Always close phishing sites immediately.",
        ),
        QuizQuestion(
            id = "s2",
            topic = QuizTopic.SAFETY,
            prompt = "Which setting gives your gaming account the strongest extra protection against hackers?",
            options = listOf(
                "Making your username longer",
                "Turning on Two-Step Verification (2FA)",
                "Changing your avatar color weekly",
                "Using the same password everywhere",
            ),
            correctIndex = 1,
            explanation = "Two-Step Verification requires a unique confirmation code on top of your password, keeping intruders out even if a password leaks.",
        ),
        QuizQuestion(
            id = "s3",
            topic = QuizTopic.SAFETY,
            prompt = "Someone in chat asks for your browser '.ROBLOSECURITY' cookie to give you a rare item. What is that?",
            options = listOf(
                "A harmless gift delivery code",
                "A secret session key that lets them steal your account",
                "Your public friend invite link",
                "A graphic settings file",
            ),
            correctIndex = 1,
            explanation = "Never share cookies, tokens, or verification codes with anyone. They grant full access to your account without needing your password.",
        ),
        QuizQuestion(
            id = "s4",
            topic = QuizTopic.SAFETY,
            prompt = "What is the safest way to handle suspicious spam messages promising unlimited coins?",
            options = listOf(
                "Reply 'STOP' repeatedly",
                "Click the link to unsubscribe",
                "Ignore, block, and report the account",
                "Forward the link to a group chat",
            ),
            correctIndex = 2,
            explanation = "Blocking and reporting helps moderators remove scam bots faster, and never clicking unknown links keeps your device safe.",
        ),
        QuizQuestion(
            id = "s5",
            topic = QuizTopic.SAFETY,
            prompt = "Which of these makes the strongest password?",
            options = listOf(
                "gamer1234",
                "MyName2026",
                "A long random phrase with mixed symbols",
                "qwertyuiop",
            ),
            correctIndex = 2,
            explanation = "Long, unique passphrases combining unrelated words, numbers, and symbols are dramatically harder to guess or crack.",
        ),
        QuizQuestion(
            id = "s6",
            topic = QuizTopic.SAFETY,
            prompt = "If an app claims it is a 'safe fan trivia rewards app', what should it NEVER ask for?",
            options = listOf(
                "Your quiz answer choice",
                "Your favorite game genre",
                "Your real game password or payment PIN",
                "Whether you prefer light or dark mode",
            ),
            correctIndex = 2,
            explanation = "Legitimate fan quiz apps only track virtual in-app points and never ask for external account passwords or payment PINs.",
        ),

        // Game Building
        QuizQuestion(
            id = "b1",
            topic = QuizTopic.BUILDING,
            prompt = "Which scripting language is built into modern block-world creator studios for scripting gameplay?",
            options = listOf("Luau", "COBOL", "Assembly", "CSS"),
            correctIndex = 0,
            explanation = "Luau is a fast, small, safe, gradually typed scripting language derived from Lua 5.1, designed for interactive experiences.",
        ),
        QuizQuestion(
            id = "b2",
            topic = QuizTopic.BUILDING,
            prompt = "What property prevents a platform block from falling down due to gravity?",
            options = listOf("CanCollide", "Anchored", "Reflectance", "CastShadow"),
            correctIndex = 1,
            explanation = "Setting Anchored to true locks a part in place so physics and gravity won't move or knock it over.",
        ),
        QuizQuestion(
            id = "b3",
            topic = QuizTopic.BUILDING,
            prompt = "What does an 'Obby' stand for in popular community game genres?",
            options = listOf("Object Builder", "Obstacle Course", "Online Lobby", "Open Battle"),
            correctIndex = 1,
            explanation = "Obby is short for 'Obstacle Course', where players jump across platforms, avoid hazards, and hit checkpoints.",
        ),
        QuizQuestion(
            id = "b4",
            topic = QuizTopic.BUILDING,
            prompt = "Which service stores shared data safely so players don't lose progress between visits?",
            options = listOf("SoundService", "DataStoreService", "Lighting", "Debris"),
            correctIndex = 1,
            explanation = "DataStoreService lets creators save player stats, virtual coins, and unlocked items across play sessions.",
        ),
        QuizQuestion(
            id = "b5",
            topic = QuizTopic.BUILDING,
            prompt = "What happens when you set Transparency to 1 and CanCollide to false on a part?",
            options = listOf(
                "It turns into a solid neon wall",
                "It becomes invisible and players walk right through it",
                "It explodes on touch",
                "It deletes the whole map",
            ),
            correctIndex = 1,
            explanation = "Transparency = 1 hides the part visually, while CanCollide = false lets characters pass through it like air.",
        ),
        QuizQuestion(
            id = "b6",
            topic = QuizTopic.BUILDING,
            prompt = "Which lighting property adjusts the overall brightness of sunlight in a 3D scene?",
            options = listOf("Brightness", "WalkSpeed", "JumpPower", "Elasticity"),
            correctIndex = 0,
            explanation = "Lighting.Brightness controls how intensely the sun and global illumination light up the world.",
        ),

        // Avatar & Style
        QuizQuestion(
            id = "a1",
            topic = QuizTopic.STYLE,
            prompt = "What classic accessory style is famous for featuring a gleaming top hat with floating sparkles?",
            options = listOf("Sparkle Time Top Hat", "Cardboard Box", "Wooden Bucket", "Traffic Cone"),
            correctIndex = 0,
            explanation = "Sparkle Time accessories are iconic collector-style items known for their shiny texture and shimmering particle effects.",
        ),
        QuizQuestion(
            id = "a2",
            topic = QuizTopic.STYLE,
            prompt = "Which character rig type added elbows, knees, and smoother articulated animations?",
            options = listOf("R6", "R15", "R2", "Block1"),
            correctIndex = 1,
            explanation = "R15 uses 15 body parts instead of R6's 6, allowing expressive joints, custom emotes, and layered clothing.",
        ),
        QuizQuestion(
            id = "a3",
            topic = QuizTopic.STYLE,
            prompt = "What visual category lets jackets and hoodies stretch cleanly over almost any avatar body shape?",
            options = listOf("Flat Decals", "Layered Clothing", "Wireframes", "Skyboxes"),
            correctIndex = 1,
            explanation = "3D Layered Clothing wraps dynamically around avatars so outfits don't clip awkwardly across different shapes.",
        ),
        QuizQuestion(
            id = "a4",
            topic = QuizTopic.STYLE,
            prompt = "In classic block avatars, what icon color combo was famously known as the 'Noob' default outfit?",
            options = listOf(
                "Yellow head/arms, blue torso, green legs",
                "All neon pink with purple stripes",
                "Black cape and silver visor",
                "Red hoodie and gray shorts",
            ),
            correctIndex = 0,
            explanation = "The iconic classic color palette featured bright yellow skin, a cobalt blue torso, and bright green legs.",
        ),
        QuizQuestion(
            id = "a5",
            topic = QuizTopic.STYLE,
            prompt = "What item slot sits right behind your character's shoulders, like wings or jetpacks?",
            options = listOf("Face", "Back Accessory", "Neck", "Shoes"),
            correctIndex = 1,
            explanation = "Back Accessories attach to the torso's back attachment point—perfect for wings, backpacks, capes, and guitars.",
        ),
        QuizQuestion(
            id = "a6",
            topic = QuizTopic.STYLE,
            prompt = "What is the best tip for making a clean, memorable avatar outfit?",
            options = listOf(
                "Stack 15 random bright colors together",
                "Pick a cohesive 2–3 color palette and matching theme",
                "Hide every accessory behind a giant cube",
                "Remove your face and animations",
            ),
            correctIndex = 1,
            explanation = "Sticking to 2–3 complementary colors and one clear theme makes any avatar look instantly polished and intentional.",
        ),

        // Classic History
        QuizQuestion(
            id = "h1",
            topic = QuizTopic.HISTORY,
            prompt = "In what year did the classic user-generated block gaming platform officially launch to the public?",
            options = listOf("2001", "2006", "2012", "2018"),
            correctIndex = 1,
            explanation = "After early prototyping starting in 2004, the platform officially launched to the public in September 2006.",
        ),
        QuizQuestion(
            id = "h2",
            topic = QuizTopic.HISTORY,
            prompt = "What were the nostalgic secondary daily-login virtual tickets called before they were retired in 2016?",
            options = listOf("Tix (Tickets)", "Stars", "Credits", "Emeralds"),
            correctIndex = 0,
            explanation = "Longtime players fondly remember Tix (Tickets), which were awarded daily and retired in April 2016 to simplify the economy.",
        ),
        QuizQuestion(
            id = "h3",
            topic = QuizTopic.HISTORY,
            prompt = "What genre involves buying droppers and conveyor upgrades to build a bustling base?",
            options = listOf("Tycoon", "Rhythm", "Crossword", "Visual Novel"),
            correctIndex = 0,
            explanation = "Tycoon games are timeless classics where players expand factories, parks, or bases using steady passive income.",
        ),
        QuizQuestion(
            id = "h4",
            topic = QuizTopic.HISTORY,
            prompt = "Which beloved classic spring feature let early players jump extra high in obbies?",
            options = listOf("Gravity Coil", "Flashlight", "Umbrella", "Paintbrush"),
            correctIndex = 0,
            explanation = "The classic Gravity Coil reduced gravity on the player while equipped, creating effortless bouncy leaps.",
        ),
        QuizQuestion(
            id = "h5",
            topic = QuizTopic.HISTORY,
            prompt = "What popular social genre lets players adopt pets, decorate houses, and roleplay with friends?",
            options = listOf("Roleplay & Life Sim", "Tower Defense", "Chess Puzzle", "Flight Sim"),
            correctIndex = 0,
            explanation = "Roleplay and life simulation worlds bring millions of friends together to trade, decorate, and tell stories.",
        ),
        QuizQuestion(
            id = "h6",
            topic = QuizTopic.HISTORY,
            prompt = "What classic item spawned a blue-and-yellow tool that boosted running speed with a zappy sound?",
            options = listOf("Speed Coil", "Subspace Tripmine", "Cheezburger", "Bloxy Cola"),
            correctIndex = 0,
            explanation = "The Speed Coil paired with the Gravity Coil as one of the most iconic classic gear items in obby history.",
        ),
    )

    fun questionsForTopic(topic: QuizTopic, daySeed: Int): List<QuizQuestion> {
        if (topic == QuizTopic.DAILY) {
            // Deterministic 5-question mix for today including at least 1 Safety question!
            val shuffled = allQuestions.sortedBy { q ->
                ((q.id.hashCode() * 31) xor (daySeed * 7919))
            }
            val safety = allQuestions.filter { it.topic == QuizTopic.SAFETY }
            val safetyPick = safety[Math.abs(daySeed) % safety.size]
            val others = shuffled.filter { it.id != safetyPick.id }.take(4)
            return listOf(safetyPick) + others
        }
        return allQuestions.filter { it.topic == topic }.shuffled()
    }
}
