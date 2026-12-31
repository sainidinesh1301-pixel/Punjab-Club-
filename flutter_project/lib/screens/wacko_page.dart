import 'package:flutter/material.dart';
import 'matching_page.dart';

class WackoPage extends StatefulWidget {
  const WackoPage({super.key});

  @override
  State<WackoPage> createState() => _WackoPageState();
}

class _WackoPageState extends State<WackoPage> {
  final PageController _pager = PageController();
  int _currentPage = 0;

  final List<Map<String, dynamic>> _tiers = [
    {
      'title': 'ELEMENTARY',
      'entryFee': 600,
      'reward': 1800,
      'color': Colors.teal,
    },
    {
      'title': 'ADVANCED',
      'entryFee': 6000,
      'reward': 18000,
      'color': Colors.purple,
    },
  ];

  @override
  void dispose() {
    _pager.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final active = _tiers[_currentPage];
    return Scaffold(
      backgroundColor: const Color(0xFF1E90FF),
      appBar: AppBar(
        title: const Text('WACKO ITEM MODE'),
        backgroundColor: Colors.blue.shade900,
        foregroundColor: Colors.white,
      ),
      body: Column(
        children: [
          const SizedBox(height: 14),
          // 4 Players Row (1 player photo + 3 '+' slots)
          Row(
            mainAxisAlignment: MainAxisAlignment.spaceEvenly,
            children: const [
              CircleAvatar(
                radius: 28,
                backgroundColor: Colors.purple,
                child: Text('👩', style: TextStyle(fontSize: 26)),
              ),
              CircleAvatar(radius: 28, child: Icon(Icons.add)),
              CircleAvatar(radius: 28, child: Icon(Icons.add)),
              CircleAvatar(radius: 28, child: Icon(Icons.add)),
            ],
          ),
          const SizedBox(height: 20),
          // Swipeable ELEMENTARY & ADVANCED cards
          SizedBox(
            height: 260,
            child: PageView.builder(
              controller: _pager,
              itemCount: _tiers.length,
              onPageChanged: (idx) => setState(() => _currentPage = idx),
              itemBuilder: (context, idx) {
                final tier = _tiers[idx];
                return Container(
                  margin: const EdgeInsets.symmetric(horizontal: 20, vertical: 8),
                  padding: const EdgeInsets.all(20),
                  decoration: BoxDecoration(
                    color: Colors.white,
                    borderRadius: BorderRadius.circular(20),
                    border: Border.all(color: Colors.amber, width: 3),
                  ),
                  child: Column(
                    mainAxisAlignment: MainAxisAlignment.center,
                    children: [
                      Row(
                        mainAxisAlignment: MainAxisAlignment.center,
                        children: [
                          _diceBox('5'),
                          const SizedBox(width: 14),
                          _diceBox('6'),
                        ],
                      ),
                      const SizedBox(height: 14),
                      Text(
                        tier['title'],
                        style: TextStyle(
                          fontSize: 24,
                          fontWeight: FontWeight.bold,
                          color: tier['color'],
                        ),
                      ),
                      const SizedBox(height: 6),
                      Text(
                        'ENTRY FEE 🪙 ${tier['entryFee']}',
                        style: const TextStyle(fontSize: 16, fontWeight: FontWeight.w600),
                      ),
                      const SizedBox(height: 4),
                      Text(
                        '🎁 REWARD ${tier['reward']}',
                        style: const TextStyle(
                          fontSize: 16,
                          color: Colors.orange,
                          fontWeight: FontWeight.bold,
                        ),
                      ),
                    ],
                  ),
                );
              },
            ),
          ),
          const Spacer(),
          GestureDetector(
            onTap: () {
              Navigator.push(
                context,
                MaterialPageRoute(
                  builder: (_) => MatchingPage(tierTitle: active['title']),
                ),
              );
            },
            child: Container(
              width: double.infinity,
              margin: const EdgeInsets.all(16),
              padding: const EdgeInsets.all(16),
              decoration: BoxDecoration(
                color: Colors.orange,
                borderRadius: BorderRadius.circular(14),
              ),
              alignment: Alignment.center,
              child: const Text(
                'MATCH',
                style: TextStyle(
                  fontSize: 24,
                  fontWeight: FontWeight.bold,
                  color: Colors.white,
                ),
              ),
            ),
          ),
        ],
      ),
    );
  }

  Widget _diceBox(String n) {
    return Container(
      padding: const EdgeInsets.symmetric(horizontal: 18, vertical: 10),
      decoration: BoxDecoration(
        color: Colors.white,
        border: Border.all(width: 2.5, color: Colors.indigo),
        borderRadius: BorderRadius.circular(14),
      ),
      child: Text(
        n,
        style: const TextStyle(fontSize: 40, fontWeight: FontWeight.bold),
      ),
    );
  }
}
