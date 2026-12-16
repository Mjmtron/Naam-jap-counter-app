package com.naamjap.counter.notification

object NaamMessages {

    private val messages = listOf(
        // Morning energy
        "🌅 A new hour begins — fill it with Naam.",
        "☀️ The sun moves, and so should your Naam count.",
        "🌄 Dawn blesses those who remember — jap now.",
        "🌻 Each morning hour is a gift. Offer it through Naam.",
        "🌞 Rise with Waheguru's name on your lips.",

        // Gentle nudges
        "🙏 Pause for a moment — Naam is calling you.",
        "💫 One hour has passed. Have you remembered today?",
        "🕰️ Time flows like a river. Let Naam be your anchor.",
        "📿 Your mala is waiting. Even 108 breaths of Naam.",
        "🔔 A gentle bell rings — time for Naam Jap.",

        // Motivational
        "⭐ Every naam you jap is a star lit in your soul.",
        "🌟 Champions of the spirit never miss their hourly jap.",
        "🔥 Keep the flame of Naam burning — tap now.",
        "💪 Discipline in Naam builds discipline in life.",
        "🏆 Your streak grows with every jap. Don't break it now.",

        // Spiritual depth
        "🕉️ Sat Naam — the truest name. Speak it now.",
        "🌊 Let Naam wash over you like a wave of grace.",
        "🪷 The lotus blooms in still water. Still your mind with Naam.",
        "✨ Naam is the light that never dims — kindle it.",
        "🙌 The divine is always listening. Are you speaking?",

        // Evening / nighttime
        "🌙 As the day winds down, let Naam carry you forward.",
        "🌠 Stars appear one by one — let each one be a naam.",
        "🕯️ Light a candle of Naam in the quiet of this hour.",
        "🌌 In the stillness of night, Naam speaks loudest.",
        "🌛 The moon witnesses your jap. Sit and begin.",

        // Playful
        "📱 You checked your phone — now jap before you scroll!",
        "👀 Caught you! Use these 30 seconds for Naam.",
        "😊 Your future self will thank you for this jap.",
        "🤳 Before the next notification — fit in a mala?",
        "⏰ Alarm rang! Not for work — for Naam Jap!",

        // Philosophical
        "🍃 Leaves fall, seasons change — Naam remains eternal.",
        "🌬️ Breath in, Naam. Breath out, Naam. It's that simple.",
        "🪨 Even mountains erode. But the merit of Naam is forever.",
        "⚡ A flash of lightning lasts a second. Make this second Naam.",
        "🌹 Every petal of a rose is a name of the divine.",

        // Urgency & streaks
        "🔥 Your streak is precious — protect it with one jap.",
        "📊 Your count needs you. Open the app and tap.",
        "🎯 One hour, one goal: add to your Naam count.",
        "💎 Diamonds form under pressure. Let this hour pressure you toward Naam.",
        "🚀 A spiritual journey of a million naam starts with one tap.",

        // Compassion & peace
        "❤️ Naam heals what words cannot. Jap with love.",
        "🕊️ Find peace in this hour through the power of Naam.",
        "🤲 Open your hands to the divine — jap Naam now.",
        "🌈 After every storm, Naam is your rainbow.",
        "💙 The greatest gift you can give yourself is remembrance.",

        // Nature imagery
        "🌊 The ocean never stops moving. Neither should your Naam.",
        "🦋 A butterfly is just a caterpillar who kept going. Keep jaaping.",
        "🌳 Roots go deep when nourished daily. Nourish with Naam.",
        "🌾 Fields yield only what is planted. Plant Naam every hour.",
        "🐝 Bees never rest from their purpose. What is yours?",

        // Community & tradition
        "🛕 Gurdwaras ring with Naam constantly. Let your heart ring too.",
        "👴 Your elders kept their paath. Honor them — jap now.",
        "📖 The Gurbani says: remember in every breath. This is one breath.",
        "🎵 Kirtan flows like music. Add your voice through jap.",
        "🙏 A sangat of millions is jaaping right now. Join them.",

        // Late night
        "🌃 The city sleeps but Naam never sleeps. One quiet jap.",
        "🌙 Before you sleep, fill this hour with Naam.",
        "💤 Tomorrow you'll be glad you jaapped tonight.",
        "🌒 In the darkest hour, Naam is the brightest light.",
        "🛏️ Rest will come — but first, one last jap for the hour."
    )

    /**
     * Returns a unique message based on the hour of day + day of year,
     * so each hour gets a different message and it cycles gracefully.
     */
    fun getMessageForNow(): String {
        val cal = java.util.Calendar.getInstance()
        val hour = cal.get(java.util.Calendar.HOUR_OF_DAY)
        val dayOfYear = cal.get(java.util.Calendar.DAY_OF_YEAR)
        // Combine day + hour into a deterministic but varied index
        val index = ((dayOfYear * 24 + hour) % messages.size + messages.size) % messages.size
        return messages[index]
    }

    fun getTitle(): String = "🙏 Naam Jap Reminder"
}
