import 'dart:async';
import 'package:flutter/material.dart';

class MatchingPage extends StatefulWidget {
  final String tierTitle;
  const MatchingPage({super.key, this.tierTitle = 'ELEMENTARY'});

  @override
  State<MatchingPage> createState() => _MatchingPageState();
}

class _MatchingPageState extends State<MatchingPage> {
  Timer? _timer;

  @override
  void initState() {
    super.initState();
    _timer = Timer(const Duration(seconds: 3), () {
      if (!mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('Game Shuru (${widget.tierTitle})! 🎲')),
      );
    });
  }

  @override
  void dispose() {
    _timer?.cancel();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      backgroundColor: Colors.blue.shade700,
      body: Stack(
        children: [
          Center(
            child: Text(
              'VS',
              style: TextStyle(
                fontSize: 80,
                fontWeight: FontWeight.bold,
                color: Colors.purple,
                shadows: const [Shadow(blurRadius: 20, color: Colors.white)],
              ),
            ),
          ),
          Positioned(
            top: 90,
            left: 0,
            right: 0,
            child: Center(
              child: Container(
                padding: const EdgeInsets.symmetric(horizontal: 20, vertical: 8),
                decoration: BoxDecoration(
                  color: Colors.white30,
                  borderRadius: BorderRadius.circular(20),
                ),
                child: const Text(
                  'MATCHING...',
                  style: TextStyle(
                    color: Colors.white,
                    fontSize: 20,
                    fontWeight: FontWeight.bold,
                  ),
                ),
              ),
            ),
          ),
          const Positioned(
            top: 190,
            left: 0,
            right: 0,
            child: Center(
              child: CircleAvatar(radius: 35, child: Text('🐯', style: TextStyle(fontSize: 30))),
            ),
          ),
          const Positioned(
            left: 30,
            top: 340,
            child: CircleAvatar(
              radius: 35,
              backgroundColor: Colors.purple,
              child: Text('🧑', style: TextStyle(fontSize: 30)),
            ),
          ),
          const Positioned(
            right: 30,
            top: 340,
            child: CircleAvatar(radius: 35, child: Text('🐼', style: TextStyle(fontSize: 30))),
          ),
          const Positioned(
            bottom: 100,
            left: 0,
            right: 0,
            child: Center(
              child: CircleAvatar(radius: 35, child: Text('🦊', style: TextStyle(fontSize: 30))),
            ),
          ),
        ],
      ),
    );
  }
}
