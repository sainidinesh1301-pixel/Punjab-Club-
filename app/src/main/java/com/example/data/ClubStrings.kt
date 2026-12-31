package com.example.data

data class ClubStrings(
    val isHindi: Boolean
) {
    val playGames: String get() = "Play Games"
    val makeFriends: String get() = "Make Friends"
    val loginFacebook: String get() = if (isHindi) "Facebook से Login" else "Login with Facebook"
    val loginGmail: String get() = if (isHindi) "Gmail से Login" else "Login with Gmail"
    val loginMobile: String get() = if (isHindi) "Mobile Number से Login" else "Login with Mobile Number"
    val loginInstagram: String get() = if (isHindi) "Instagram से Login" else "Login with Instagram"
    val loginSnapchat: String get() = if (isHindi) "Snapchat से Login" else "Login with Snapchat"
    val orLabel: String get() = "OR"
    val bottomTagline: String
        get() = "Play Games  •  Chat & Make Friends"
    val byPunjabClub: String
        get() = if (isHindi) "By Punjab Club" else "By Punjab Club"
    val swagTagline: String get() = "Punjab Da Swag"

    // Mobile Login Sheet
    val mobileSheetTitle: String
        get() = if (isHindi) "मोबाइल नंबर से प्रवेश करें" else "Sign in with Mobile Number"
    val mobileSheetSubtitle: String
        get() = if (isHindi) "अपना नाम और 10 अंकों का नंबर दर्ज करके तुरंत खेलें" else "Enter your name and 10-digit number to enter the club"
    val nameLabel: String get() = if (isHindi) "आपका नाम" else "Your Name"
    val namePlaceholder: String get() = if (isHindi) "जैसे: सिमरन" else "e.g., Simran"
    val phoneLabel: String get() = if (isHindi) "मोबाइल नंबर" else "Mobile Number"
    val phoneError: String
        get() = if (isHindi) "कृपया सही 10 अंकों का मोबाइल नंबर लिखें" else "Please enter a valid 10-digit mobile number"
    val continueAction: String get() = if (isHindi) "आगे बढ़ें" else "Enter Club"
    val cancelAction: String get() = if (isHindi) "रद्द करें" else "Cancel"

    // Social Login Preview Sheet
    fun socialTitle(provider: String): String =
        if (isHindi) "$provider डेमो प्रवेश" else "$provider Preview Sign-In"
    fun socialSubtitle(provider: String): String =
        if (isHindi) {
            "लाइव $provider OAuth अभी कनेक्ट नहीं है। एक निकनेम चुनें और तुरंत पंजाब क्लब आज़माएं।"
        } else {
            "Live $provider OAuth is not connected yet. Pick a nickname to preview Punjab Club right away."
        }
    val enterAsGuest: String get() = if (isHindi) "क्लब में जाएं" else "Continue to Club"

    // Lobby
    val tabGames: String get() = if (isHindi) "गेम्स" else "Games"
    val tabChat: String get() = if (isHindi) "चैट" else "Chat"
    val welcomePrefix: String get() = if (isHindi) "सत श्री अकाल," else "Welcome,"
    val defaultPlayer: String get() = if (isHindi) "दोस्त" else "Player"
    val logoutLabel: String get() = if (isHindi) "बाहर निकलें" else "Logout"
    val diceCardTitle: String get() = if (isHindi) "लकी पासा रोलर" else "Lucky Dice Roller"
    val diceCardSubtitle: String
        get() = if (isHindi) "रोल करें और दोस्तों के साथ मज़े करें" else "Tap to roll and play with friends"
    val rollButton: String get() = if (isHindi) "पासा घुमाएं" else "Roll Dice"
    val rolledFmtPrefix: String get() = if (isHindi) "आपका नंबर:" else "You rolled:"
    val popularGamesTitle: String get() = if (isHindi) "लोकप्रिय गेम्स" else "Popular Games"
    val playersCountSuffix: String get() = if (isHindi) "खिलाड़ी" else "players"
    val playNow: String get() = if (isHindi) "खेलें" else "Play"
    val chatHeader: String get() = if (isHindi) "पंजाब क्लब चैट रूम" else "Punjab Club Chat Room"
    val chatSubtitle: String
        get() = if (isHindi) "ऑन-डिवाइस संदेश बोर्ड — नमस्ते कहें!" else "Local club message board — say hello!"
    val chatPlaceholder: String
        get() = if (isHindi) "अपना संदेश लिखें..." else "Type a message..."
    val sendLabel: String get() = if (isHindi) "भेजें" else "Send"
    val youLabel: String get() = if (isHindi) "आप" else "You"
    val chatEmpty: String
        get() = if (isHindi) "अभी कोई संदेश नहीं है। बातचीत शुरू करें!" else "No messages yet. Start the conversation!"
    val previewNote: String
        get() = if (isHindi) "डेमो लॉबी — लाइव सर्वर कनेक्ट होने पर दोस्त ऑनलाइन दिखेंगे" else "Preview lobby — online players appear once live server is connected"
}
