import 'dart:async';
import 'dart:math';

import 'package:flutter/material.dart';

class _StuckKnife {
  _StuckKnife(this.angleDeg, this.handleColor);
  final double angleDeg;
  final Color handleColor;
}

class _WoodChunk {
  _WoodChunk(this.vx, this.vy, this.rot, this.vRot, this.color, this.w, this.h);
  final double vx;
  final double vy;
  final double rot;
  final double vRot;
  final Color color;
  final double w;
  final double h;
}

class KnifeHitGame extends StatefulWidget {
  const KnifeHitGame({super.key});

  @override
  State<KnifeHitGame> createState() => _KnifeHitGameState();
}

class _KnifeHitGameState extends State<KnifeHitGame>
    with SingleTickerProviderStateMixin {
  late AnimationController _ctrl;
  Timer? _timer;
  int level = 1;
  int timerSec = 120;
  int knivesLeft = 6;
  bool usedSecondChanceOnLevel = false;
  bool shattering = false;
  bool showBossFight = false;
  double shatterT = 0;

  final List<_StuckKnife> stuck = [];
  final List<_WoodChunk> chunks = [];

  @override
  void initState() {
    super.initState();
    _ctrl = AnimationController(
      vsync: this,
      duration: const Duration(milliseconds: 5200),
    )..repeat();
    _loadLevel(1, resetChance: true);
    _timer = Timer.periodic(const Duration(seconds: 1), (_) {
      if (!mounted) return;
      setState(() {
        if (timerSec > 0) timerSec--;
      });
      if (timerSec == 0) {
        _showLoseDialog(endedByTime: true);
      }
    });
  }

  void _loadLevel(int lv, {bool resetChance = true}) {
    level = lv;
    knivesLeft = 6;
    shattering = false;
    shatterT = 0;
    if (resetChance) usedSecondChanceOnLevel = false;
    chunks.clear();
    stuck.clear();
    if (lv == 3 || lv == 6 || lv == 9) {
      stuck.addAll([
        _StuckKnife(20, const Color(0xFFFFD600)),
        _StuckKnife(200, const Color(0xFFE53935)),
      ]);
    } else if (lv == 2) {
      stuck.addAll([
        _StuckKnife(25, const Color(0xFFE53935)),
        _StuckKnife(145, const Color(0xFFFFD600)),
        _StuckKnife(265, const Color(0xFFE53935)),
      ]);
    } else {
      stuck.addAll([
        _StuckKnife(30, const Color(0xFFE53935)),
        _StuckKnife(210, const Color(0xFFFFD600)),
      ]);
    }
    final ms = (5200 - (lv - 1) * 320).clamp(2400, 5200);
    _ctrl.duration = Duration(milliseconds: ms);
    _ctrl.repeat();
  }

  void _showSecondChanceDialog() {
    showDialog<void>(
      context: context,
      barrierDismissible: false,
      builder: (_) => AlertDialog(
        backgroundColor: const Color(0xFF0E2347),
        title: const Text('1 Mauka Aur!', style: TextStyle(color: Colors.amber)),
        content: Text(
          'Chaku takra gaya! Level $level se hi phir se khelne ka 1 mauka mil raha hai.',
          style: const TextStyle(color: Colors.white),
        ),
        actions: [
          TextButton(
            onPressed: () {
              Navigator.pop(context);
              setState(() => _loadLevel(level, resetChance: false));
            },
            child: const Text('Phir Se Khelo', style: TextStyle(color: Colors.amber)),
          ),
        ],
      ),
    );
  }

  void _showLoseDialog({required bool endedByTime}) {
    showDialog<void>(
      context: context,
      barrierDismissible: false,
      builder: (_) => AlertDialog(
        backgroundColor: const Color(0xFF2B0B14),
        title: const Text('LOSE 😢', style: TextStyle(color: Colors.redAccent)),
        content: Text(
          'Koi gal nahi ji! Phir se try karo!\nYOUR LEVEL: Level $level',
          style: const TextStyle(color: Colors.white),
        ),
        actions: [
          TextButton(
            onPressed: () {
              Navigator.pop(context);
              setState(() {
                if (endedByTime) {
                  timerSec = 120;
                  _loadLevel(1, resetChance: true);
                } else {
                  if (timerSec < 15) timerSec = 30;
                  _loadLevel(level, resetChance: true);
                }
              });
            },
            child: const Text('Phir Se Khelo', style: TextStyle(color: Colors.amber)),
          ),
        ],
      ),
    );
  }

  void _throwKnife() {
    if (shattering || knivesLeft <= 0) return;
    final impact = (180 - (_ctrl.value * 360)) % 360;
    final hit = stuck.any((k) {
      final d = (k.angleDeg - impact).abs();
      return d < 18 || d > 342;
    });
    if (hit) {
      if (!usedSecondChanceOnLevel) {
        usedSecondChanceOnLevel = true;
        _showSecondChanceDialog();
      } else {
        _showLoseDialog(endedByTime: false);
      }
      return;
    }

    setState(() {
      stuck.add(_StuckKnife(impact, knivesLeft.isEven ? const Color(0xFFFFD600) : const Color(0xFFE53935)));
      knivesLeft--;
      if (knivesLeft == 0) {
        _triggerShatter();
      }
    });
  }

  Future<void> _triggerShatter() async {
    shattering = true;
    chunks.clear();
    final rnd = Random();
    for (int i = 0; i < 8; i++) {
      final ang = (2 * pi * i) / 8;
      chunks.add(_WoodChunk(
        cos(ang) * 180,
        sin(ang) * 180,
        rnd.nextDouble() * 360,
        rnd.nextDouble() * 6 - 3,
        i.isEven ? const Color(0xFFFFD54F) : const Color(0xFFC58210),
        38,
        24,
      ));
    }
    for (int step = 0; step <= 20; step++) {
      await Future.delayed(const Duration(milliseconds: 28));
      if (!mounted) return;
      setState(() => shatterT = step / 20.0);
    }
    final nextLv = level >= 9 ? 1 : level + 1;
    if (nextLv == 3 || nextLv == 6 || nextLv == 9) {
      setState(() => showBossFight = true);
      await Future.delayed(const Duration(milliseconds: 1100));
      if (!mounted) return;
    }
    setState(() {
      showBossFight = false;
      _loadLevel(nextLv, resetChance: true);
    });
  }

  @override
  void dispose() {
    _timer?.cancel();
    _ctrl.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final isHagoBlack = level == 3 || level == 6 || level == 9;
    return Scaffold(
      backgroundColor: const Color(0xFF061634),
      body: GestureDetector(
        onTap: _throwKnife,
        child: Container(
          decoration: const BoxDecoration(
            gradient: LinearGradient(
              colors: [Color(0xFF0A2450), Color(0xFF061634), Color(0xFF030B1D)],
              begin: Alignment.topCenter,
              end: Alignment.bottomCenter,
            ),
          ),
          child: SafeArea(
            child: Column(
              children: [
                // Solo Top Bar: Back | YOU Level X | Timer 120
                Padding(
                  padding: const EdgeInsets.all(10),
                  child: Row(
                    children: [
                      IconButton(
                        icon: const Icon(Icons.arrow_back, color: Colors.white),
                        onPressed: () => Navigator.pop(context),
                      ),
                      Expanded(
                        child: Container(
                          padding: const EdgeInsets.symmetric(vertical: 6),
                          decoration: BoxDecoration(
                            color: const Color(0xFF1565C0),
                            borderRadius: BorderRadius.circular(12),
                            border: Border.all(color: Colors.lightBlueAccent, width: 2),
                          ),
                          child: Column(children: [
                            const Text('YOU', style: TextStyle(color: Colors.white, fontWeight: FontWeight.bold, fontSize: 11)),
                            Text('Level $level', style: const TextStyle(color: Colors.amber, fontWeight: FontWeight.w900)),
                          ]),
                        ),
                      ),
                      const SizedBox(width: 12),
                      CircleAvatar(
                        radius: 28,
                        backgroundColor: const Color(0xFF0A1630),
                        child: Text('$timerSec', style: const TextStyle(color: Colors.white, fontWeight: FontWeight.w900, fontSize: 18)),
                      ),
                    ],
                  ),
                ),
                Expanded(
                  child: Stack(
                    alignment: Alignment.center,
                    children: [
                      if (!shattering)
                        AnimatedBuilder(
                          animation: _ctrl,
                          builder: (_, __) => Transform.rotate(
                            angle: _ctrl.value * 2 * pi,
                            child: SizedBox(
                              width: 240,
                              height: 240,
                              child: Stack(
                                alignment: Alignment.center,
                                children: [
                                  ...stuck.map((k) => Transform.rotate(
                                        angle: k.angleDeg * pi / 180,
                                        child: Align(
                                          alignment: Alignment.topCenter,
                                          child: Container(
                                            width: 10,
                                            height: 44,
                                            decoration: BoxDecoration(
                                              color: k.handleColor,
                                              borderRadius: BorderRadius.circular(4),
                                              border: Border.all(color: Colors.amber),
                                            ),
                                          ),
                                        ),
                                      )),
                                  Container(
                                    width: 164,
                                    height: 164,
                                    decoration: BoxDecoration(
                                      shape: BoxShape.circle,
                                      color: isHagoBlack
                                          ? const Color(0xFF0A0D12)
                                          : (level == 4 || level == 5 ? const Color(0xFFFFCA28) : const Color(0xFFFFD54F)),
                                      border: Border.all(
                                        color: isHagoBlack ? Colors.orange : const Color(0xFFC58210),
                                        width: 10,
                                      ),
                                    ),
                                    alignment: Alignment.center,
                                    child: isHagoBlack
                                        ? Container(
                                            width: 72,
                                            height: 72,
                                            decoration: const BoxDecoration(shape: BoxShape.circle, color: Color(0xFFFFD600)),
                                            alignment: Alignment.center,
                                            child: const Text('HAGO', style: TextStyle(fontWeight: FontWeight.w900, color: Colors.black)),
                                          )
                                        : Container(
                                            width: 96,
                                            height: 96,
                                            decoration: BoxDecoration(
                                              shape: BoxShape.circle,
                                              border: Border.all(color: const Color(0xFFD98A14), width: 3),
                                            ),
                                          ),
                                  ),
                                ],
                              ),
                            ),
                          ),
                        ),
                      if (shattering)
                        ...chunks.map((c) => Transform.translate(
                              offset: Offset(c.vx * shatterT, c.vy * shatterT),
                              child: Container(
                                width: c.w,
                                height: c.h,
                                decoration: BoxDecoration(color: c.color, borderRadius: BorderRadius.circular(4)),
                              ),
                            )),
                      Positioned(
                        left: 12,
                        child: Column(
                          children: List.generate(
                            6,
                            (i) => Opacity(
                              opacity: i < knivesLeft ? 1 : 0.2,
                              child: const Padding(
                                padding: EdgeInsets.all(3),
                                child: Text('🔪', style: TextStyle(fontSize: 20)),
                              ),
                            ),
                          ),
                        ),
                      ),
                      if (showBossFight)
                        Container(
                          padding: const EdgeInsets.symmetric(horizontal: 28, vertical: 18),
                          decoration: BoxDecoration(
                            color: Colors.red.shade900,
                            borderRadius: BorderRadius.circular(20),
                            border: Border.all(color: Colors.amber, width: 3),
                          ),
                          child: const Column(
                            mainAxisSize: MainAxisSize.min,
                            children: [
                              Text('⚔️', style: TextStyle(fontSize: 48)),
                              Text('BOSS FIGHT', style: TextStyle(color: Colors.amber, fontSize: 24, fontWeight: FontWeight.w900)),
                            ],
                          ),
                        ),
                    ],
                  ),
                ),
                const Text('🔪', style: TextStyle(fontSize: 52)),
                const SizedBox(height: 10),
                const Row(
                  mainAxisAlignment: MainAxisAlignment.spaceEvenly,
                  children: [
                    Text('😢', style: TextStyle(fontSize: 26)),
                    Text('😂', style: TextStyle(fontSize: 26)),
                    Text('😭', style: TextStyle(fontSize: 26)),
                    Text('😡', style: TextStyle(fontSize: 26)),
                  ],
                ),
                const SizedBox(height: 12),
              ],
            ),
          ),
        ),
      ),
    );
  }
}
