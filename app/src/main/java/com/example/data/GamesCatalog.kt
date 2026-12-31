package com.example.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Agriculture
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.ColorLens
import androidx.compose.material.icons.rounded.Construction
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Hotel
import androidx.compose.material.icons.rounded.LocalFlorist
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Nightlight
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Park
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SportsCricket
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.SportsMartialArts
import androidx.compose.material.icons.rounded.SportsScore
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.Workspaces
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

data class GameItem(
    val id: String,
    val name: String,
    val hindiName: String,
    val category: String,
    val players: String,
    val desc: String,
    val iconFile: String,
    val colorHex: String,
    val iconVector: ImageVector
) {
    val pastelColor: Color
        get() = try {
            Color(android.graphics.Color.parseColor(colorHex))
        } catch (_: IllegalArgumentException) {
            Color(0xFFFFD93D)
        }

    fun displayName(isHindi: Boolean): String = if (isHindi) hindiName else name
}

object GamesCatalog {

    val categories: List<String> = listOf(
        "Recently Played",
        "Hot Games",
        "Crystal Game",
        "Editor's Choice",
        "Forest Treasure",
        "Everyone's Playing",
        "Girls' Favorites",
        "Boys' Favorites",
        "Top Rated",
        "More Games"
    )

    fun categoryLabel(category: String, isHindi: Boolean): String {
        if (!isHindi) return category
        return when (category) {
            "All" -> "सभी"
            "Recently Played" -> "हाल ही में खेले गए"
            "Hot Games" -> "हॉट गेम्स"
            "Crystal Game" -> "क्रिस्टल गेम"
            "Editor's Choice" -> "एडिटर्स चॉइस"
            "Forest Treasure" -> "फ़ॉरेस्ट ट्रेज़र"
            "Everyone's Playing" -> "सब खेल रहे हैं"
            "Girls' Favorites" -> "गर्ल्स फ़ेवरेट"
            "Boys' Favorites" -> "बॉयज़ फ़ेवरेट"
            "Top Rated" -> "टॉप रेटेड"
            "More Games" -> "और गेम्स"
            else -> category
        }
    }

    val allGames: List<GameItem> = listOf(
        // RECENTLY PLAYED (Cricket, Cat Merge, Carrom, Animal Pop, Dominoes & Fruit Match first)
        GameItem("44", "Punjab Club Cricket", "पंजाब क्लब क्रिकेट", "Recently Played", "24,500", "20 Teams • 1 Over Bat & Bowl", "cricket.png", "#81C784", Icons.Rounded.SportsCricket),
        GameItem("41", "Cat Merge", "बिल्ली मिलाओ", "Recently Played", "19,200", "Merge cats for fun • LV1 to LV10", "cat_merge.png", "#F48FB1", Icons.Rounded.Pets),
        GameItem("40", "Carrom", "कैरम पार्टी रूम", "Recently Played", "22,400", "Party Room wooden Carrom board", "carrom.png", "#FFCC80", Icons.Rounded.Workspaces),
        GameItem("36", "Animal Pop", "एनिमल पॉप", "Recently Played", "11,200", "Pop animals", "animal_pop.png", "#CE93D8", Icons.Rounded.Pets),
        GameItem("38", "Dominoes", "डोमिनोज", "Recently Played", "17,095", "4-Player Domino table", "dominoes.png", "#81C784", Icons.Rounded.GridView),
        GameItem("37", "Fruit Tile Match VS", "फ्रूट टाइल मैच VS", "Recently Played", "18,450", "1v1 fruit & vegetable tile match", "fruit_match.png", "#A5D6A7", Icons.Rounded.Restaurant),
        GameItem("1", "Flower Court", "फूल कोर्ट", "Recently Played", "12,450", "Flower matching game", "flower_court.png", "#FFB6C1", Icons.Rounded.LocalFlorist),
        GameItem("ludo_lord_recent", "Ludo Lord", "लूडो लॉर्ड", "Recently Played", "32,450", "Online, Local, Computer & Lucky Wheel", "ludo_lord.png", "#5C6BC0", Icons.Rounded.Casino),
        GameItem("3", "Merge Fellas", "मर्ज फेलास", "Recently Played", "8,210", "Merge puzzle game", "merge.png", "#A5D6A7", Icons.Rounded.Extension),
        GameItem("4", "Pick Me", "पिक मी", "Recently Played", "9,300", "Fun pick game", "pick_me.png", "#CE93D8", Icons.Rounded.TouchApp),

        // HOT GAMES (Cricket, LUDO LORD & BHED YUDH)
        GameItem("45", "Punjab Club Cricket", "पंजाब क्लब क्रिकेट", "Hot Games", "24,500", "20 International Teams • 1 Over Bat & Bowl", "cricket.png", "#81C784", Icons.Rounded.SportsCricket),
        GameItem("ludo_lord_hot", "Ludo Lord", "लूडो लॉर्ड", "Hot Games", "32,450", "Online • Local • Computer • Team Up • Lucky Wheel", "ludo_lord.png", "#5C6BC0", Icons.Rounded.Casino),
        GameItem("5", "PUNJAB BHED YUDH", "भेड़ युद्ध", "Hot Games", "20,100", "5-Lane Sheep Battle", "sheep_fight.png", "#A5D6A7", Icons.Rounded.Pets),
        GameItem("7", "Hotel Manager", "होटल मैनेजर", "Hot Games", "17,271", "Manage your hotel", "hotel_manager.png", "#90CAF9", Icons.Rounded.Hotel),
        GameItem("35", "Fruit Tile Match VS", "फ्रूट टाइल मैच VS", "Hot Games", "18,450", "1v1 fruit & vegetable tile match", "fruit_match.png", "#A5D6A7", Icons.Rounded.Restaurant),
        GameItem("8", "Dominoes", "डोमिनोज", "Hot Games", "17,095", "Classic dominoes", "dominoes.png", "#FFF59D", Icons.Rounded.GridView),
        GameItem("9", "HAGO FARM", "हागो फार्म", "Hot Games", "15,400", "Farm game, grow crops", "hago_farm.png", "#A5D6A7", Icons.Rounded.Agriculture),
        GameItem("10", "Frantic Staff", "फ्रैंटिक स्टाफ", "Hot Games", "20,810", "Hospital rush game", "frantic_staff.png", "#B0BEC5", Icons.Rounded.LocalHospital),

        // CRYSTAL GAME
        GameItem("11", "Animal Pop", "एनिमल पॉप", "Crystal Game", "11,200", "Pop animals", "animal_pop.png", "#FFCCBC", Icons.Rounded.Pets),
        GameItem("12", "Lucky Crystal", "लकी क्रिस्टल", "Crystal Game", "14,500", "Lucky crystal match", "lucky_crystal.png", "#CE93D8", Icons.Rounded.Diamond),

        // EDITOR'S CHOICE
        GameItem("14", "ACE ARCHER", "ऐस आर्चर", "Editor's Choice", "13,200", "Archery game", "ace_archer.png", "#EF9A9A", Icons.Rounded.TrackChanges),
        GameItem("15", "KNIFE HIT", "नाइफ हिट", "Editor's Choice", "18,900", "Knife throwing", "knife_hit.png", "#FFCC80", Icons.Rounded.SportsMartialArts),
        GameItem("16", "Happy Desserts", "हैप्पी डेजर्ट", "Editor's Choice", "20,999", "Dessert making", "happy_desserts.png", "#F48FB1", Icons.Rounded.Cake),
        GameItem("17", "Solitaire Spider", "सॉलिटेयर स्पाइडर", "Editor's Choice", "12,300", "Card game", "solitaire.png", "#A5D6A7", Icons.Rounded.Style),
        GameItem("18", "Matching Master", "मैचिंग मास्टर", "Editor's Choice", "16,700", "Match tiles", "matching_master.png", "#90CAF9", Icons.Rounded.AutoAwesome),
        GameItem("19", "Oh Sheep!", "ओह शीप!", "Editor's Choice", "10,800", "Sheep puzzle", "oh_sheep.png", "#C5E1A5", Icons.Rounded.Pets),

        // GAMES OF FOREST TREASURE
        GameItem("21", "SHEEP FIGHT", "भेड़ लड़ाई", "Forest Treasure", "20,100", "Forest sheep fight", "sheep_fight.png", "#B2DFDB", Icons.Rounded.Park),
        GameItem("22", "KNIFE HIT", "नाइफ हिट", "Forest Treasure", "20,938", "Forest knife hit", "knife_hit.png", "#FFCC80", Icons.Rounded.SportsMartialArts),

        // EVERYONE'S PLAYING
        GameItem("23", "Pool Winner", "पूल विनर", "Everyone's Playing", "15,600", "You are king of pool", "pool.png", "#80CBC4", Icons.Rounded.Workspaces),
        GameItem("24", "Dominoes", "डोमिनोज", "Everyone's Playing", "20,554", "Dominoes king", "dominoes.png", "#FFF59D", Icons.Rounded.GridView),
        GameItem("25", "Haunted Dorm", "हॉन्टेड डॉर्म", "Everyone's Playing", "18,200", "Horror dorm game", "haunted_dorm.png", "#B0BEC5", Icons.Rounded.Nightlight),

        // GIRLS' FAVORITES
        GameItem("26", "Sushi Restaurant", "सुशी रेस्टोरेंट", "Girls' Favorites", "20,001", "Cook sushi", "sushi.png", "#FFAB91", Icons.Rounded.Restaurant),
        GameItem("27", "Color Me", "कलर मी", "Girls' Favorites", "19,111", "Coloring game", "color_me.png", "#F48FB1", Icons.Rounded.ColorLens),
        GameItem("28", "Fashion Shop", "फैशन शॉप", "Girls' Favorites", "18,017", "Fashion dress up", "fashion.png", "#CE93D8", Icons.Rounded.Checkroom),

        // BOYS' FAVORITES
        GameItem("29", "Contractor's Rise", "कॉन्ट्रैक्टर राइज", "Boys' Favorites", "14,800", "Build city", "contractor.png", "#FFCC80", Icons.Rounded.Construction),
        GameItem("30", "Brawl Garden", "ब्रॉल गार्डन", "Boys' Favorites", "13,500", "Garden brawl", "brawl.png", "#A5D6A7", Icons.Rounded.SportsEsports),
        GameItem("31", "Mushroom War", "मशरूम वॉर", "Boys' Favorites", "19,413", "Mushroom battle", "mushroom.png", "#FFAB91", Icons.Rounded.Shield),

        // TOP RATED
        GameItem("32", "Hotel Manager", "होटल मैनेजर", "Top Rated", "17,271", "Top hotel game", "hotel_manager.png", "#90CAF9", Icons.Rounded.EmojiEvents),
        GameItem("33", "Idle Miner", "आइडल माइनर", "Top Rated", "16,042", "Mining game", "idle_miner.png", "#FFE082", Icons.Rounded.Diamond),

        // MORE GAMES
        GameItem("34", "Squid Game", "स्क्विड गेम", "More Games", "18,689", "Squid challenge", "squid.png", "#EF9A9A", Icons.Rounded.SportsScore),
        GameItem("35", "Gin Rummy", "जिन रम्मी", "More Games", "19,685", "Card rummy", "gin_rummy.png", "#A5D6A7", Icons.Rounded.Style),
        GameItem("36", "Ice Ball", "आइस बॉल", "More Games", "19,805", "Ice ball puzzle", "ice_ball.png", "#81D4FA", Icons.Rounded.WaterDrop),
        GameItem("37", "Matching Master 2", "मैचिंग मास्टर 2", "More Games", "18,688", "Match 2", "matching2.png", "#FFCC80", Icons.Rounded.Palette),
        GameItem("38", "Checkers", "चेकर्स", "More Games", "12,400", "Checkers board", "checkers.png", "#BCAAA4", Icons.Rounded.GridView),
        GameItem("39", "Survive 100 Days", "100 दिन जियो", "More Games", "15,900", "Survival game", "survive.png", "#B0BEC5", Icons.Rounded.Shield),
        GameItem("40", "Crazy Taxi", "क्रेजी टैक्सी", "More Games", "17,446", "Taxi driving", "taxi.png", "#FFD54F", Icons.Rounded.DirectionsCar),
        GameItem("41", "FLOWER PARADISE", "फ्लावर पैराडाइज", "More Games", "18,769", "Flower paradise", "flower_paradise.png", "#F48FB1", Icons.Rounded.LocalFlorist),
        GameItem("42", "Do-re-mi", "डो-रे-मी", "More Games", "17,868", "Music piano", "doremi.png", "#CE93D8", Icons.Rounded.MusicNote),
        GameItem("43", "Chess", "शतरंज", "More Games", "21,000", "Game of wise people", "chess.png", "#BCAAA4", Icons.Rounded.Psychology)
    )

    fun gamesInCategory(category: String): List<GameItem> =
        allGames.filter { it.category == category }
}
