import 'package:flutter/material.dart';
import 'screens/club_lobby_screen.dart';
import 'widgets/login_dialogs.dart';

void main() => runApp(const PunjabClubApp());

class PunjabClubApp extends StatelessWidget {
  const PunjabClubApp({super.key});

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      title: 'Punjab Club',
      debugShowCheckedModeBanner: false,
      theme: ThemeData(
        colorScheme: ColorScheme.fromSeed(
          seedColor: const Color(0xFF0239D8),
          brightness: Brightness.dark,
        ),
        useMaterial3: true,
      ),
      home: const PunjabClubLogin(),
    );
  }
}

class PunjabClubLogin extends StatefulWidget {
  const PunjabClubLogin({super.key});

  @override
  State<PunjabClubLogin> createState() => _PunjabClubLoginState();
}

class _PunjabClubLoginState extends State<PunjabClubLogin> {
  bool isHindi = true;

  String get tFb => isHindi ? 'Facebook से Login' : 'Login with Facebook';
  String get tGmail => isHindi ? 'Gmail से Login' : 'Login with Gmail';
  String get tMobile => isHindi ? 'Mobile Number से Login' : 'Login with Mobile';

  void _openLoginFlow(LoginProvider provider) {
    showLoginDialog(
      context: context,
      provider: provider,
      isHindi: isHindi,
      onSignedIn: (playerName) {
        Navigator.of(context).push(
          MaterialPageRoute<void>(
            builder: (_) => ClubLobbyScreen(
              initialIsHindi: isHindi,
              playerName: playerName,
              onLanguageChanged: (value) {
                setState(() => isHindi = value);
              },
            ),
          ),
        );
      },
    );
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      body: Container(
        decoration: const BoxDecoration(
          gradient: LinearGradient(
            colors: [
              Color(0xFF001484),
              Color(0xFF0239D8),
              Color(0xFF00168A),
            ],
            stops: [0.0, 0.55, 1.0],
            begin: Alignment.topCenter,
            end: Alignment.bottomCenter,
          ),
        ),
        child: SafeArea(
          bottom: false,
          child: SingleChildScrollView(
            child: Column(
              children: [
                // Hero Artwork with interactive Hindi | English pill overlay
                Stack(
                  children: [
                    Image.asset(
                      'assets/punjab_club_hero.png',
                      width: double.infinity,
                      fit: BoxFit.fitWidth,
                    ),
                    Positioned(
                      top: 6,
                      right: 10,
                      child: GestureDetector(
                        onTap: () => setState(() => isHindi = !isHindi),
                        child: Container(
                          decoration: BoxDecoration(
                            color: const Color(0xFF001C8C),
                            border: Border.all(
                              color: const Color(0xFF4CA6FF),
                              width: 1.5,
                            ),
                            borderRadius: BorderRadius.circular(30),
                          ),
                          child: Row(
                            mainAxisSize: MainAxisSize.min,
                            children: [
                              Container(
                                padding: const EdgeInsets.symmetric(
                                  horizontal: 14,
                                  vertical: 7,
                                ),
                                decoration: BoxDecoration(
                                  color: isHindi ? Colors.yellow : Colors.transparent,
                                  borderRadius: BorderRadius.circular(30),
                                ),
                                child: Text(
                                  'हिंदी',
                                  style: TextStyle(
                                    color: isHindi ? Colors.black : Colors.white,
                                    fontWeight: FontWeight.bold,
                                    fontSize: 15,
                                  ),
                                ),
                              ),
                              Container(
                                padding: const EdgeInsets.symmetric(
                                  horizontal: 12,
                                  vertical: 7,
                                ),
                                decoration: BoxDecoration(
                                  color: !isHindi ? Colors.yellow : Colors.transparent,
                                  borderRadius: BorderRadius.circular(30),
                                ),
                                child: Text(
                                  'English',
                                  style: TextStyle(
                                    color: !isHindi ? Colors.black : Colors.white,
                                    fontWeight: FontWeight.bold,
                                    fontSize: 15,
                                  ),
                                ),
                              ),
                            ],
                          ),
                        ),
                      ),
                    ),
                  ],
                ),
                const SizedBox(height: 8),

                // 3 Glossy Login Buttons
                _glossyBtn(
                  colors: const [
                    Color(0xFF288CFF),
                    Color(0xFF0055EE),
                    Color(0xFF003EC2),
                  ],
                  badge: const Text(
                    'f',
                    style: TextStyle(
                      fontSize: 27,
                      fontWeight: FontWeight.w900,
                      color: Color(0xFF004AD8),
                    ),
                  ),
                  label: tFb,
                  onTap: () => _openLoginFlow(LoginProvider.facebook),
                ),
                const SizedBox(height: 10),
                _glossyBtn(
                  colors: const [
                    Color(0xFFFF3A45),
                    Color(0xFFE60012),
                    Color(0xFFB5000E),
                  ],
                  badge: const Text(
                    'G',
                    style: TextStyle(
                      fontSize: 24,
                      fontWeight: FontWeight.w900,
                      color: Color(0xFFE60012),
                    ),
                  ),
                  label: tGmail,
                  onTap: () => _openLoginFlow(LoginProvider.gmail),
                ),
                const SizedBox(height: 10),
                _glossyBtn(
                  colors: const [
                    Color(0xFF42DF55),
                    Color(0xFF07B322),
                    Color(0xFF008A17),
                  ],
                  badge: const Icon(
                    Icons.smartphone,
                    color: Color(0xFF079E20),
                    size: 25,
                  ),
                  label: tMobile,
                  onTap: () => _openLoginFlow(LoginProvider.mobile),
                ),
                const SizedBox(height: 16),

                const Padding(
                  padding: EdgeInsets.symmetric(horizontal: 42),
                  child: Row(
                    children: [
                      Expanded(
                        child: Divider(color: Color(0xFFFFD84D), thickness: 1.5),
                      ),
                      Padding(
                        padding: EdgeInsets.symmetric(horizontal: 14),
                        child: Text(
                          'OR',
                          style: TextStyle(
                            color: Colors.white,
                            fontSize: 18,
                            fontWeight: FontWeight.bold,
                          ),
                        ),
                      ),
                      Expanded(
                        child: Divider(color: Color(0xFFFFD84D), thickness: 1.5),
                      ),
                    ],
                  ),
                ),
                const SizedBox(height: 6),

                const Padding(
                  padding: EdgeInsets.symmetric(horizontal: 18),
                  child: Row(
                    mainAxisAlignment: MainAxisAlignment.center,
                    children: [
                      Icon(Icons.sports_esports, color: Colors.white, size: 30),
                      SizedBox(width: 8),
                      Flexible(
                        child: Text(
                          'Play Games  •  Chat & Make Friends',
                          textAlign: TextAlign.center,
                          style: TextStyle(
                            color: Colors.white,
                            fontSize: 14,
                            fontWeight: FontWeight.bold,
                            fontStyle: FontStyle.italic,
                          ),
                        ),
                      ),
                      SizedBox(width: 8),
                      Icon(Icons.chat_bubble, color: Colors.white, size: 26),
                    ],
                  ),
                ),
                const SizedBox(height: 10),

                // Golden Temple silhouette footer + badge
                Stack(
                  alignment: Alignment.bottomCenter,
                  children: [
                    Image.asset(
                      'assets/golden_temple.png',
                      width: double.infinity,
                      fit: BoxFit.fitWidth,
                    ),
                    Container(
                      margin: const EdgeInsets.only(bottom: 10),
                      padding: const EdgeInsets.symmetric(
                        horizontal: 20,
                        vertical: 7,
                      ),
                      decoration: BoxDecoration(
                        color: const Color(0xFF02104F),
                        borderRadius: BorderRadius.circular(30),
                        border: Border.all(
                          color: const Color(0xFFFFD84D),
                          width: 2,
                        ),
                      ),
                      child: const Row(
                        mainAxisSize: MainAxisSize.min,
                        children: [
                          Icon(Icons.star, color: Colors.yellow, size: 18),
                          SizedBox(width: 8),
                          Text(
                            'By Punjab Club',
                            style: TextStyle(
                              color: Colors.yellow,
                              fontWeight: FontWeight.bold,
                              fontSize: 15,
                            ),
                          ),
                          SizedBox(width: 8),
                          Icon(Icons.star, color: Colors.yellow, size: 18),
                        ],
                      ),
                    ),
                  ],
                ),
              ],
            ),
          ),
        ),
      ),
    );
  }

  Widget _glossyBtn({
    required List<Color> colors,
    required Widget badge,
    required String label,
    required VoidCallback onTap,
  }) {
    return Padding(
      padding: const EdgeInsets.symmetric(horizontal: 24),
      child: Material(
        color: Colors.transparent,
        borderRadius: BorderRadius.circular(32),
        child: InkWell(
          onTap: onTap,
          borderRadius: BorderRadius.circular(32),
          child: Container(
            height: 56,
            decoration: BoxDecoration(
              gradient: LinearGradient(
                colors: colors,
                begin: Alignment.topCenter,
                end: Alignment.bottomCenter,
              ),
              borderRadius: BorderRadius.circular(32),
              border: Border.all(color: const Color(0xFFFFD84D), width: 1.8),
              boxShadow: const [
                BoxShadow(
                  color: Colors.black38,
                  blurRadius: 6,
                  offset: Offset(0, 3),
                ),
              ],
            ),
            child: Row(
              children: [
                const SizedBox(width: 10),
                Container(
                  width: 40,
                  height: 40,
                  decoration: const BoxDecoration(
                    color: Colors.white,
                    shape: BoxShape.circle,
                  ),
                  alignment: Alignment.center,
                  child: badge,
                ),
                Expanded(
                  child: Text(
                    label,
                    textAlign: TextAlign.center,
                    style: const TextStyle(
                      color: Colors.white,
                      fontSize: 18,
                      fontWeight: FontWeight.bold,
                    ),
                  ),
                ),
                const Icon(
                  Icons.arrow_forward_ios,
                  color: Colors.white,
                  size: 18,
                ),
                const SizedBox(width: 12),
              ],
            ),
          ),
        ),
      ),
    );
  }
}
