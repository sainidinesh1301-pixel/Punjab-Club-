class Game {
  final String id;
  final String name;
  final String hindiName;
  final String category;
  final String players;
  final String desc;
  final String icon;
  final String color;

  const Game({
    required this.id,
    required this.name,
    required this.hindiName,
    required this.category,
    required this.players,
    required this.desc,
    required this.icon,
    required this.color,
  });
}

const List<String> gameCategories = [
  'Recently Played',
  'Hot Games',
  'Crystal Game',
  "Editor's Choice",
  'Forest Treasure',
  "Everyone's Playing",
  "Girls' Favorites",
  "Boys' Favorites",
  'Top Rated',
  'More Games',
];

final List<Game> allGames = [
  // RECENTLY PLAYED
  const Game(id: '1', name: 'Flower Court', hindiName: 'फूल कोर्ट', category: 'Recently Played', players: '12,450', desc: 'Flower matching game', icon: 'flower_court.png', color: '#FFB6C1'),
  const Game(id: '2', name: 'Ludo Chat Room', hindiName: 'लूडो चैट रूम', category: 'Recently Played', players: '19,639', desc: 'Ludo with voice chat', icon: 'ludo_chat.png', color: '#FFD93D'),
  const Game(id: '3', name: 'Merge Fellas', hindiName: 'मर्ज फेलास', category: 'Recently Played', players: '8,210', desc: 'Merge puzzle game', icon: 'merge.png', color: '#A5D6A7'),
  const Game(id: '4', name: 'Pick Me', hindiName: 'पिक मी', category: 'Recently Played', players: '9,300', desc: 'Fun pick game', icon: 'pick_me.png', color: '#CE93D8'),
  // HOT GAMES
  const Game(id: '5', name: 'SHEEP FIGHT', hindiName: 'भेड़ लड़ाई', category: 'Hot Games', players: '20,100', desc: 'Sheep fight battle', icon: 'sheep_fight.png', color: '#B2DFDB'),
  const Game(id: '6', name: 'Ludo', hindiName: 'लूडो', category: 'Hot Games', players: '20,862', desc: 'Classic Ludo game', icon: 'ludo.png', color: '#FFCC80'),
  const Game(id: '7', name: 'Hotel Manager', hindiName: 'होटल मैनेजर', category: 'Hot Games', players: '17,271', desc: 'Manage your hotel', icon: 'hotel_manager.png', color: '#90CAF9'),
  const Game(id: '8', name: 'Dominoes', hindiName: 'डोमिनोज', category: 'Hot Games', players: '17,095', desc: 'Classic dominoes', icon: 'dominoes.png', color: '#FFF59D'),
  const Game(id: '9', name: 'HAGO FARM', hindiName: 'हागो फार्म', category: 'Hot Games', players: '15,400', desc: 'Farm game, grow crops', icon: 'hago_farm.png', color: '#A5D6A7'),
  const Game(id: '10', name: 'Frantic Staff', hindiName: 'फ्रैंटिक स्टाफ', category: 'Hot Games', players: '20,810', desc: 'Hospital rush game', icon: 'frantic_staff.png', color: '#B0BEC5'),
  // CRYSTAL GAME
  const Game(id: '11', name: 'Animal Pop', hindiName: 'एनिमल पॉप', category: 'Crystal Game', players: '11,200', desc: 'Pop animals', icon: 'animal_pop.png', color: '#FFCCBC'),
  const Game(id: '12', name: 'Lucky Crystal', hindiName: 'लकी क्रिस्टल', category: 'Crystal Game', players: '14,500', desc: 'Lucky crystal match', icon: 'lucky_crystal.png', color: '#CE93D8'),
  const Game(id: '13', name: 'Ludo Chat Room', hindiName: 'लूडो चैट रूम', category: 'Crystal Game', players: '19,639', desc: 'Ludo with chat', icon: 'ludo_chat.png', color: '#FFD93D'),
  // EDITOR'S CHOICE
  const Game(id: '14', name: 'ACE ARCHER', hindiName: 'ऐस आर्चर', category: "Editor's Choice", players: '13,200', desc: 'Archery game', icon: 'ace_archer.png', color: '#EF9A9A'),
  const Game(id: '15', name: 'KNIFE HIT', hindiName: 'नाइफ हिट', category: "Editor's Choice", players: '18,900', desc: 'Knife throwing', icon: 'knife_hit.png', color: '#FFCC80'),
  const Game(id: '16', name: 'Happy Desserts', hindiName: 'हैप्पी डेजर्ट', category: "Editor's Choice", players: '20,999', desc: 'Dessert making', icon: 'happy_desserts.png', color: '#F48FB1'),
  const Game(id: '17', name: 'Solitaire Spider', hindiName: 'सॉलिटेयर स्पाइडर', category: "Editor's Choice", players: '12,300', desc: 'Card game', icon: 'solitaire.png', color: '#A5D6A7'),
  const Game(id: '18', name: 'Matching Master', hindiName: 'मैचिंग मास्टर', category: "Editor's Choice", players: '16,700', desc: 'Match tiles', icon: 'matching_master.png', color: '#90CAF9'),
  const Game(id: '19', name: 'Oh Sheep!', hindiName: 'ओह शीप!', category: "Editor's Choice", players: '10,800', desc: 'Sheep puzzle', icon: 'oh_sheep.png', color: '#C5E1A5'),
  // GAMES OF FOREST TREASURE
  const Game(id: '20', name: 'Ludo', hindiName: 'लूडो', category: 'Forest Treasure', players: '20,862', desc: 'Forest Ludo', icon: 'ludo.png', color: '#FFCC80'),
  const Game(id: '21', name: 'SHEEP FIGHT', hindiName: 'भेड़ लड़ाई', category: 'Forest Treasure', players: '20,100', desc: 'Forest sheep fight', icon: 'sheep_fight.png', color: '#B2DFDB'),
  const Game(id: '22', name: 'KNIFE HIT', hindiName: 'नाइफ हिट', category: 'Forest Treasure', players: '20,938', desc: 'Forest knife hit', icon: 'knife_hit.png', color: '#FFCC80'),
  // EVERYONE'S PLAYING
  const Game(id: '23', name: 'Pool Winner', hindiName: 'पूल विनर', category: "Everyone's Playing", players: '15,600', desc: 'You are king of pool', icon: 'pool.png', color: '#80CBC4'),
  const Game(id: '24', name: 'Dominoes', hindiName: 'डोमिनोज', category: "Everyone's Playing", players: '20,554', desc: 'Dominoes king', icon: 'dominoes.png', color: '#FFF59D'),
  const Game(id: '25', name: 'Haunted Dorm', hindiName: 'हॉन्टेड डॉर्म', category: "Everyone's Playing", players: '18,200', desc: 'Horror dorm game', icon: 'haunted_dorm.png', color: '#B0BEC5'),
  // GIRLS FAVORITES
  const Game(id: '26', name: 'Sushi Restaurant', hindiName: 'सुशी रेस्टोरेंट', category: "Girls' Favorites", players: '20,001', desc: 'Cook sushi', icon: 'sushi.png', color: '#FFAB91'),
  const Game(id: '27', name: 'Color Me', hindiName: 'कलर मी', category: "Girls' Favorites", players: '19,111', desc: 'Coloring game', icon: 'color_me.png', color: '#F48FB1'),
  const Game(id: '28', name: 'Fashion Shop', hindiName: 'फैशन शॉप', category: "Girls' Favorites", players: '18,017', desc: 'Fashion dress up', icon: 'fashion.png', color: '#CE93D8'),
  // BOYS FAVORITES
  const Game(id: '29', name: "Contractor's Rise", hindiName: 'कॉन्ट्रैक्टर राइज', category: "Boys' Favorites", players: '14,800', desc: 'Build city', icon: 'contractor.png', color: '#FFCC80'),
  const Game(id: '30', name: 'Brawl Garden', hindiName: 'ब्रॉल गार्डन', category: "Boys' Favorites", players: '13,500', desc: 'Garden brawl', icon: 'brawl.png', color: '#A5D6A7'),
  const Game(id: '31', name: 'Mushroom War', hindiName: 'मशरूम वॉर', category: "Boys' Favorites", players: '19,413', desc: 'Mushroom battle', icon: 'mushroom.png', color: '#FFAB91'),
  // TOP RATED
  const Game(id: '32', name: 'Hotel Manager', hindiName: 'होटल मैनेजर', category: 'Top Rated', players: '17,271', desc: 'Top hotel game', icon: 'hotel_manager.png', color: '#90CAF9'),
  const Game(id: '33', name: 'Idle Miner', hindiName: 'आइडल माइनर', category: 'Top Rated', players: '16,042', desc: 'Mining game', icon: 'idle_miner.png', color: '#FFE082'),
  // MORE GAMES
  const Game(id: '34', name: 'Squid Game', hindiName: 'स्क्विड गेम', category: 'More Games', players: '18,689', desc: 'Squid challenge', icon: 'squid.png', color: '#EF9A9A'),
  const Game(id: '35', name: 'Gin Rummy', hindiName: 'जिन रम्मी', category: 'More Games', players: '19,685', desc: 'Card rummy', icon: 'gin_rummy.png', color: '#A5D6A7'),
  const Game(id: '36', name: 'Ice Ball', hindiName: 'आइस बॉल', category: 'More Games', players: '19,805', desc: 'Ice ball puzzle', icon: 'ice_ball.png', color: '#81D4FA'),
  const Game(id: '37', name: 'Matching Master 2', hindiName: 'मैचिंग मास्टर 2', category: 'More Games', players: '18,688', desc: 'Match 2', icon: 'matching2.png', color: '#FFCC80'),
  const Game(id: '38', name: 'Checkers', hindiName: 'चेकर्स', category: 'More Games', players: '12,400', desc: 'Checkers board', icon: 'checkers.png', color: '#BCAAA4'),
  const Game(id: '39', name: 'Survive 100 Days', hindiName: '100 दिन जियो', category: 'More Games', players: '15,900', desc: 'Survival game', icon: 'survive.png', color: '#B0BEC5'),
  const Game(id: '40', name: 'Crazy Taxi', hindiName: 'क्रेजी टैक्सी', category: 'More Games', players: '17,446', desc: 'Taxi driving', icon: 'taxi.png', color: '#FFD54F'),
  const Game(id: '41', name: 'FLOWER PARADISE', hindiName: 'फ्लावर पैराडाइज', category: 'More Games', players: '18,769', desc: 'Flower paradise', icon: 'flower_paradise.png', color: '#F48FB1'),
  const Game(id: '42', name: 'Do-re-mi', hindiName: 'डो-रे-मी', category: 'More Games', players: '17,868', desc: 'Music piano', icon: 'doremi.png', color: '#CE93D8'),
  const Game(id: '43', name: 'Chess', hindiName: 'शतरंज', category: 'More Games', players: '21,000', desc: 'Game of wise people', icon: 'chess.png', color: '#BCAAA4'),
];
