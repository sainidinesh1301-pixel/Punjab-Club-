import 'dart:math';
import 'package:flutter/material.dart';
import '../models/game.dart';
import 'knife_hit_game.dart';

class ClubLobbyScreen extends StatefulWidget {
  final bool initialIsHindi;
  final String playerName;
  final ValueChanged<bool> onLanguageChanged;

  const ClubLobbyScreen({
    super.key,
    required this.initialIsHindi,
    required this.playerName,
    required this.onLanguageChanged,
  });

  @override
  State<ClubLobbyScreen> createState() => _ClubLobbyScreenState();
}

class _ClubLobbyScreenState extends State<ClubLobbyScreen> {
  late bool isHindi;
  int selectedTab = 0;
  String selectedCategory = 'All';
  String searchQuery = '';
  int lastDiceRoll = 6;
  double diceTurns = 0;
  final List<_ChatMsg> messages = [];
  final TextEditingController chatController = TextEditingController();
  final TextEditingController searchController = TextEditingController();
  final Random _random = Random();

  @override
  void initState() {
    super.initState();
    isHindi = widget.initialIsHindi;
  }

  @override
  void dispose() {
    chatController.dispose();
    searchController.dispose();
    super.dispose();
  }

  Color _parseColor(String hex) {
    final cleaned = hex.replaceAll('#', '');
    return Color(int.parse('FF$cleaned', radix: 16));
  }

  void _toggleLanguage(bool next) {
    setState(() => isHindi = next);
    widget.onLanguageChanged(next);
  }

  void _rollDice() {
    setState(() {
      lastDiceRoll = _random.nextInt(6) + 1;
      diceTurns += 1;
    });
  }

  void _sendMessage() {
    final text = chatController.text.trim();
    if (text.isEmpty) return;
    setState(() {
      messages.add(_ChatMsg(sender: widget.playerName, text: text));
      chatController.clear();
    });
  }

  void _openGameDialog(Game game) {
    if (game.name.toUpperCase() == 'KNIFE HIT') {
      Navigator.of(context).push(
        MaterialPageRoute<void>(builder: (_) => const KnifeHitGame()),
      );
      return;
    }
    showDialog<void>(
      context: context,
      builder: (ctx) => AlertDialog(
        backgroundColor: const Color(0xFF0A1A5E),
        shape: RoundedRectangleBorder(
          borderRadius: BorderRadius.circular(24),
          side: const BorderSide(color: Colors.yellow, width: 1.5),
        ),
        title: Text(
          isHindi ? game.hindiName : game.name,
          style: const TextStyle(color: Colors.yellow, fontWeight: FontWeight.bold),
        ),
        content: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            Chip(
              backgroundColor: _parseColor(game.color),
              label: Text(
                '${game.category}  •  ${game.players}',
                style: const TextStyle(color: Colors.black, fontWeight: FontWeight.bold),
              ),
            ),
            const SizedBox(height: 8),
            Text(game.desc, style: const TextStyle(color: Colors.white)),
          ],
        ),
        actions: [
          TextButton(
            onPressed: () => Navigator.of(ctx).pop(),
            child: Text(isHindi ? 'बंद करें' : 'Close', style: const TextStyle(color: Colors.yellow)),
          ),
          ElevatedButton.icon(
            style: ElevatedButton.styleFrom(
              backgroundColor: const Color(0xFF1DB954),
              foregroundColor: Colors.white,
            ),
            onPressed: () {
              _rollDice();
              Navigator.of(ctx).pop();
            },
            icon: const Icon(Icons.casino),
            label: Text(isHindi ? 'अभी खेलें' : 'Play'),
          ),
        ],
      ),
    );
  }

  @override
  Widget build(BuildContext context) {
    final q = searchQuery.trim().toLowerCase();
    final filtered = allGames.where((g) {
      final matchesCat = selectedCategory == 'All' || g.category == selectedCategory;
      final matchesQ = q.isEmpty ||
          g.name.toLowerCase().contains(q) ||
          g.hindiName.toLowerCase().contains(q) ||
          g.desc.toLowerCase().contains(q);
      return matchesCat && matchesQ;
    }).toList();

    final chips = ['All', ...gameCategories];

    return Scaffold(
      body: Container(
        decoration: const BoxDecoration(
          gradient: LinearGradient(
            colors: [Color(0xFF0A1A8A), Color(0xFF1A3AD6), Color(0xFF0A1A8A)],
            begin: Alignment.topCenter,
            end: Alignment.bottomCenter,
          ),
        ),
        child: SafeArea(
          bottom: false,
          child: Column(
            children: [
              // Header
              Container(
                color: const Color(0xFF0A1A5E),
                padding: const EdgeInsets.fromLTRB(16, 12, 8, 12),
                child: Column(
                  children: [
                    Row(
                      children: [
                        Expanded(
                          child: Column(
                            crossAxisAlignment: CrossAxisAlignment.start,
                            children: [
                              Text(
                                isHindi ? 'सत श्री अकाल,' : 'Welcome,',
                                style: const TextStyle(color: Colors.white70, fontSize: 13),
                              ),
                              Text(
                                widget.playerName,
                                style: const TextStyle(
                                  color: Colors.yellow,
                                  fontWeight: FontWeight.bold,
                                  fontStyle: FontStyle.italic,
                                  fontSize: 22,
                                ),
                              ),
                            ],
                          ),
                        ),
                        GestureDetector(
                          onTap: () => _toggleLanguage(!isHindi),
                          child: Container(
                            decoration: BoxDecoration(
                              border: Border.all(color: Colors.yellow),
                              borderRadius: BorderRadius.circular(30),
                            ),
                            child: Row(
                              children: [
                                Container(
                                  padding: const EdgeInsets.symmetric(horizontal: 10, vertical: 6),
                                  decoration: BoxDecoration(
                                    color: isHindi ? Colors.yellow : Colors.transparent,
                                    borderRadius: BorderRadius.circular(30),
                                  ),
                                  child: Text(
                                    'हिंदी',
                                    style: TextStyle(
                                      color: isHindi ? Colors.black : Colors.white,
                                      fontWeight: FontWeight.bold,
                                    ),
                                  ),
                                ),
                                Container(
                                  padding: const EdgeInsets.symmetric(horizontal: 10, vertical: 6),
                                  decoration: BoxDecoration(
                                    color: !isHindi ? Colors.yellow : Colors.transparent,
                                    borderRadius: BorderRadius.circular(30),
                                  ),
                                  child: Text(
                                    'EN',
                                    style: TextStyle(
                                      color: !isHindi ? Colors.black : Colors.white,
                                      fontWeight: FontWeight.bold,
                                    ),
                                  ),
                                ),
                              ],
                            ),
                          ),
                        ),
                        IconButton(
                          icon: const Icon(Icons.logout, color: Colors.yellow),
                          onPressed: () => Navigator.of(context).pop(),
                        ),
                      ],
                    ),
                    const SizedBox(height: 10),
                    Row(
                      children: [
                        Expanded(
                          child: _tabBtn(
                            label: '${isHindi ? "गेम्स" : "Games"} (${allGames.length})',
                            icon: Icons.videogame_asset,
                            selected: selectedTab == 0,
                            onTap: () => setState(() => selectedTab = 0),
                          ),
                        ),
                        const SizedBox(width: 10),
                        Expanded(
                          child: _tabBtn(
                            label: isHindi ? 'चैट' : 'Chat',
                            icon: Icons.chat_bubble,
                            selected: selectedTab == 1,
                            onTap: () => setState(() => selectedTab = 1),
                          ),
                        ),
                      ],
                    ),
                  ],
                ),
              ),

              Expanded(
                child: selectedTab == 0
                    ? ListView(
                        padding: const EdgeInsets.all(14),
                        children: [
                          TextField(
                            controller: searchController,
                            style: const TextStyle(color: Colors.white),
                            onChanged: (v) => setState(() => searchQuery = v),
                            decoration: InputDecoration(
                              filled: true,
                              fillColor: const Color(0xFF0A1A5E),
                              prefixIcon: const Icon(Icons.search, color: Colors.yellow),
                              hintText: isHindi ? 'गेम खोजें...' : 'Search 43 games...',
                              hintStyle: const TextStyle(color: Colors.white60),
                              enabledBorder: OutlineInputBorder(
                                borderRadius: BorderRadius.circular(30),
                                borderSide: const BorderSide(color: Colors.yellow),
                              ),
                              focusedBorder: OutlineInputBorder(
                                borderRadius: BorderRadius.circular(30),
                                borderSide: const BorderSide(color: Colors.yellow, width: 2),
                              ),
                            ),
                          ),
                          const SizedBox(height: 10),
                          SizedBox(
                            height: 40,
                            child: ListView.separated(
                              scrollDirection: Axis.horizontal,
                              itemCount: chips.length,
                              separatorBuilder: (_, __) => const SizedBox(width: 8),
                              itemBuilder: (context, index) {
                                final cat = chips[index];
                                final selected = cat == selectedCategory;
                                return ChoiceChip(
                                  label: Text(cat),
                                  selected: selected,
                                  selectedColor: Colors.yellow,
                                  backgroundColor: const Color(0xFF122699),
                                  labelStyle: TextStyle(
                                    color: selected ? Colors.black : Colors.white,
                                    fontWeight: FontWeight.bold,
                                  ),
                                  onSelected: (_) => setState(() => selectedCategory = cat),
                                );
                              },
                            ),
                          ),
                          const SizedBox(height: 14),
                          // Dice Banner
                          Container(
                            padding: const EdgeInsets.all(14),
                            decoration: BoxDecoration(
                              color: const Color(0xFF122699),
                              borderRadius: BorderRadius.circular(22),
                              border: Border.all(color: Colors.yellow, width: 1.5),
                            ),
                            child: Row(
                              children: [
                                AnimatedRotation(
                                  turns: diceTurns,
                                  duration: const Duration(milliseconds: 450),
                                  child: Container(
                                    width: 56,
                                    height: 56,
                                    decoration: BoxDecoration(
                                      color: Colors.yellow,
                                      borderRadius: BorderRadius.circular(16),
                                    ),
                                    alignment: Alignment.center,
                                    child: Text(
                                      '$lastDiceRoll',
                                      style: const TextStyle(
                                        fontSize: 28,
                                        fontWeight: FontWeight.bold,
                                        color: Colors.black,
                                      ),
                                    ),
                                  ),
                                ),
                                const SizedBox(width: 14),
                                Expanded(
                                  child: Text(
                                    isHindi ? 'लकी पासा: $lastDiceRoll' : 'Lucky Dice: $lastDiceRoll',
                                    style: const TextStyle(
                                      color: Colors.yellow,
                                      fontSize: 16,
                                      fontWeight: FontWeight.bold,
                                    ),
                                  ),
                                ),
                                ElevatedButton.icon(
                                  onPressed: _rollDice,
                                  style: ElevatedButton.styleFrom(
                                    backgroundColor: const Color(0xFF1DB954),
                                    foregroundColor: Colors.white,
                                  ),
                                  icon: const Icon(Icons.casino),
                                  label: Text(isHindi ? 'रोल' : 'Roll'),
                                ),
                              ],
                            ),
                          ),
                          const SizedBox(height: 14),
                          GridView.builder(
                            shrinkWrap: true,
                            physics: const NeverScrollableScrollPhysics(),
                            itemCount: filtered.length,
                            gridDelegate: const SliverGridDelegateWithFixedCrossAxisCount(
                              crossAxisCount: 2,
                              mainAxisSpacing: 10,
                              crossAxisSpacing: 10,
                              childAspectRatio: 1.85,
                            ),
                            itemBuilder: (context, i) {
                              final g = filtered[i];
                              return InkWell(
                                onTap: () => _openGameDialog(g),
                                borderRadius: BorderRadius.circular(18),
                                child: Container(
                                  padding: const EdgeInsets.all(10),
                                  decoration: BoxDecoration(
                                    color: _parseColor(g.color),
                                    borderRadius: BorderRadius.circular(18),
                                  ),
                                  child: Column(
                                    crossAxisAlignment: CrossAxisAlignment.start,
                                    mainAxisAlignment: MainAxisAlignment.center,
                                    children: [
                                      Text(
                                        isHindi ? g.hindiName : g.name,
                                        maxLines: 1,
                                        overflow: TextOverflow.ellipsis,
                                        style: const TextStyle(
                                          color: Colors.black,
                                          fontWeight: FontWeight.bold,
                                          fontSize: 14,
                                        ),
                                      ),
                                      Text(
                                        g.desc,
                                        maxLines: 1,
                                        overflow: TextOverflow.ellipsis,
                                        style: const TextStyle(color: Colors.black87, fontSize: 11),
                                      ),
                                      const SizedBox(height: 4),
                                      Text(
                                        '👥 ${g.players}',
                                        style: const TextStyle(
                                          color: Color(0xFF0A1A5E),
                                          fontWeight: FontWeight.bold,
                                          fontSize: 11,
                                        ),
                                      ),
                                    ],
                                  ),
                                ),
                              );
                            },
                          ),
                        ],
                      )
                    : Column(
                        children: [
                          Expanded(
                            child: messages.isEmpty
                                ? Center(
                                    child: Text(
                                      isHindi
                                          ? 'अभी कोई संदेश नहीं है। बातचीत शुरू करें!'
                                          : 'No messages yet. Say hello!',
                                      style: const TextStyle(color: Colors.white70, fontSize: 15),
                                    ),
                                  )
                                : ListView.builder(
                                    padding: const EdgeInsets.all(16),
                                    itemCount: messages.length,
                                    itemBuilder: (context, index) {
                                      final msg = messages[index];
                                      return Align(
                                        alignment: Alignment.centerRight,
                                        child: Container(
                                          margin: const EdgeInsets.only(bottom: 8),
                                          padding: const EdgeInsets.symmetric(
                                            horizontal: 14,
                                            vertical: 10,
                                          ),
                                          decoration: BoxDecoration(
                                            color: Colors.yellow,
                                            borderRadius: BorderRadius.circular(18),
                                          ),
                                          child: Column(
                                            crossAxisAlignment: CrossAxisAlignment.end,
                                            children: [
                                              Text(
                                                msg.sender,
                                                style: const TextStyle(
                                                  fontSize: 11,
                                                  fontWeight: FontWeight.bold,
                                                  color: Color(0xFF0A1A5E),
                                                ),
                                              ),
                                              Text(
                                                msg.text,
                                                style: const TextStyle(
                                                  fontSize: 15,
                                                  color: Colors.black,
                                                ),
                                              ),
                                            ],
                                          ),
                                        ),
                                      );
                                    },
                                  ),
                          ),
                          Padding(
                            padding: const EdgeInsets.fromLTRB(16, 8, 16, 20),
                            child: Row(
                              children: [
                                Expanded(
                                  child: TextField(
                                    controller: chatController,
                                    style: const TextStyle(color: Colors.white),
                                    onSubmitted: (_) => _sendMessage(),
                                    decoration: InputDecoration(
                                      filled: true,
                                      fillColor: const Color(0xFF0A1A5E),
                                      hintText: isHindi ? 'अपना संदेश लिखें...' : 'Type a message...',
                                      hintStyle: const TextStyle(color: Colors.white60),
                                      enabledBorder: OutlineInputBorder(
                                        borderRadius: BorderRadius.circular(30),
                                        borderSide: const BorderSide(color: Colors.yellow),
                                      ),
                                      focusedBorder: OutlineInputBorder(
                                        borderRadius: BorderRadius.circular(30),
                                        borderSide: const BorderSide(color: Colors.yellow, width: 2),
                                      ),
                                    ),
                                  ),
                                ),
                                const SizedBox(width: 8),
                                CircleAvatar(
                                  radius: 25,
                                  backgroundColor: Colors.yellow,
                                  child: IconButton(
                                    icon: const Icon(Icons.send, color: Colors.black),
                                    onPressed: _sendMessage,
                                  ),
                                ),
                              ],
                            ),
                          ),
                        ],
                      ),
              ),
            ],
          ),
        ),
      ),
    );
  }

  Widget _tabBtn({
    required String label,
    required IconData icon,
    required bool selected,
    required VoidCallback onTap,
  }) {
    return InkWell(
      onTap: onTap,
      borderRadius: BorderRadius.circular(30),
      child: Container(
        height: 46,
        decoration: BoxDecoration(
          color: selected ? Colors.yellow : const Color(0xFF122699),
          borderRadius: BorderRadius.circular(30),
          border: Border.all(color: Colors.yellow, width: 1.5),
        ),
        child: Row(
          mainAxisAlignment: MainAxisAlignment.center,
          children: [
            Icon(icon, color: selected ? Colors.black : Colors.white, size: 20),
            const SizedBox(width: 8),
            Text(
              label,
              style: TextStyle(
                color: selected ? Colors.black : Colors.white,
                fontWeight: FontWeight.bold,
                fontSize: 15,
              ),
            ),
          ],
        ),
      ),
    );
  }
}

class _ChatMsg {
  final String sender;
  final String text;
  const _ChatMsg({required this.sender, required this.text});
}
