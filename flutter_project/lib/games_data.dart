export 'models/game.dart';
import 'models/game.dart';

// Convenient category helpers matching the exact usage snippet
List<Game> get recentlyPlayedGames =>
    allGames.where((g) => g.category == 'Recently Played').toList();

List<Game> get hotGames =>
    allGames.where((g) => g.category == 'Hot Games').toList();

List<Game> get crystalGames =>
    allGames.where((g) => g.category == 'Crystal Game').toList();

List<Game> get editorsChoiceGames =>
    allGames.where((g) => g.category == "Editor's Choice").toList();

List<Game> get forestTreasureGames =>
    allGames.where((g) => g.category == 'Forest Treasure').toList();

List<Game> get everyonesPlayingGames =>
    allGames.where((g) => g.category == "Everyone's Playing").toList();

List<Game> get girlsGames =>
    allGames.where((g) => g.category == "Girls' Favorites").toList();

List<Game> get boysGames =>
    allGames.where((g) => g.category == "Boys' Favorites").toList();

List<Game> get topRatedGames =>
    allGames.where((g) => g.category == 'Top Rated').toList();

List<Game> get moreGames =>
    allGames.where((g) => g.category == 'More Games').toList();
