import 'package:flutter/material.dart';

enum LoginProvider { facebook, gmail, mobile }

Future<void> showLoginDialog({
  required BuildContext context,
  required LoginProvider provider,
  required bool isHindi,
  required ValueChanged<String> onSignedIn,
}) {
  final nameController = TextEditingController();
  final phoneController = TextEditingController();
  String? phoneError;

  final providerName = switch (provider) {
    LoginProvider.facebook => 'Facebook',
    LoginProvider.gmail => 'Gmail',
    LoginProvider.mobile => 'Mobile',
  };

  final accentColor = switch (provider) {
    LoginProvider.facebook => const Color(0xFF0D6CFF),
    LoginProvider.gmail => const Color(0xFFE53935),
    LoginProvider.mobile => const Color(0xFF1DB954),
  };

  return showDialog<void>(
    context: context,
    builder: (dialogContext) {
      return StatefulBuilder(
        builder: (context, setDialogState) {
          return AlertDialog(
            backgroundColor: const Color(0xFF0A1A5E),
            shape: RoundedRectangleBorder(
              borderRadius: BorderRadius.circular(24),
              side: const BorderSide(color: Colors.yellow, width: 1.5),
            ),
            title: Text(
              provider == LoginProvider.mobile
                  ? (isHindi ? 'मोबाइल नंबर से प्रवेश करें' : 'Sign in with Mobile')
                  : (isHindi ? '$providerName डेमो प्रवेश' : '$providerName Preview Login'),
              style: const TextStyle(
                color: Colors.yellow,
                fontWeight: FontWeight.bold,
              ),
            ),
            content: Column(
              mainAxisSize: MainAxisSize.min,
              children: [
                Text(
                  provider == LoginProvider.mobile
                      ? (isHindi
                          ? 'अपना नाम और 10 अंकों का नंबर दर्ज करें'
                          : 'Enter your name and 10-digit mobile number')
                      : (isHindi
                          ? 'लाइव $providerName OAuth कनेक्ट होने तक निकनेम से क्लब आज़माएं।'
                          : 'Live $providerName OAuth is not connected yet. Pick a nickname to enter the club.'),
                  style: const TextStyle(color: Colors.white70, fontSize: 13),
                ),
                const SizedBox(height: 14),
                TextField(
                  controller: nameController,
                  style: const TextStyle(color: Colors.white),
                  decoration: InputDecoration(
                    labelText: isHindi ? 'आपका नाम' : 'Your Name',
                    labelStyle: const TextStyle(color: Colors.yellow),
                    prefixIcon: const Icon(Icons.person, color: Colors.yellow),
                    enabledBorder: const OutlineInputBorder(
                      borderSide: BorderSide(color: Colors.yellow),
                    ),
                    focusedBorder: const OutlineInputBorder(
                      borderSide: BorderSide(color: Colors.yellow, width: 2),
                    ),
                  ),
                ),
                if (provider == LoginProvider.mobile) ...[
                  const SizedBox(height: 12),
                  TextField(
                    controller: phoneController,
                    keyboardType: TextInputType.phone,
                    maxLength: 10,
                    style: const TextStyle(color: Colors.white),
                    onChanged: (_) => setDialogState(() => phoneError = null),
                    decoration: InputDecoration(
                      labelText: isHindi ? 'मोबाइल नंबर' : 'Mobile Number',
                      prefixText: '+91 ',
                      prefixStyle: const TextStyle(
                        color: Colors.yellow,
                        fontWeight: FontWeight.bold,
                      ),
                      prefixIcon: const Icon(Icons.smartphone, color: Colors.yellow),
                      labelStyle: const TextStyle(color: Colors.yellow),
                      errorText: phoneError,
                      enabledBorder: const OutlineInputBorder(
                        borderSide: BorderSide(color: Colors.yellow),
                      ),
                      focusedBorder: const OutlineInputBorder(
                        borderSide: BorderSide(color: Colors.yellow, width: 2),
                      ),
                    ),
                  ),
                ],
              ],
            ),
            actions: [
              TextButton(
                onPressed: () => Navigator.of(dialogContext).pop(),
                child: Text(
                  isHindi ? 'रद्द करें' : 'Cancel',
                  style: const TextStyle(color: Colors.yellow),
                ),
              ),
              ElevatedButton(
                style: ElevatedButton.styleFrom(
                  backgroundColor: accentColor,
                  foregroundColor: Colors.white,
                  shape: RoundedRectangleBorder(
                    borderRadius: BorderRadius.circular(30),
                    side: const BorderSide(color: Colors.yellow),
                  ),
                ),
                onPressed: () {
                  final digits = phoneController.text.replaceAll(RegExp(r'\D'), '');
                  if (provider == LoginProvider.mobile && digits.length != 10) {
                    setDialogState(() {
                      phoneError = isHindi
                          ? 'सही 10 अंकों का नंबर दर्ज करें'
                          : 'Enter a valid 10-digit number';
                    });
                    return;
                  }
                  final fallback = isHindi ? 'दोस्त' : 'Player';
                  final name = nameController.text.trim().isEmpty
                      ? fallback
                      : nameController.text.trim();
                  Navigator.of(dialogContext).pop();
                  onSignedIn(name);
                },
                child: Text(
                  isHindi ? 'क्लब में जाएं' : 'Enter Club',
                  style: const TextStyle(fontWeight: FontWeight.bold),
                ),
              ),
            ],
          );
        },
      );
    },
  );
}
