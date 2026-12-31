# Punjab Club (Flutter Project)

यह प्रोजेक्ट आपके दिए हुए **PunjabClubApp / PunjabClubLogin** को आधार बनाकर तैयार किया गया है—इसमें शामिल हैं:
- `lib/main.dart`: हिंदी / English टॉगल, शेर + बच्चे हीरो इमेज, Facebook / Gmail / Mobile लॉगिन बटन और Golden Temple फ़ूटर
- `lib/widgets/login_dialogs.dart`: 10-अंकों का Mobile Number वैलिडेशन और Facebook / Gmail डेमो प्रवेश डायलॉग
- `lib/screens/club_lobby_screen.dart`: एनिमेटेड Lucky Dice Roller, 6 गेम्स लॉबी और लोकल चैट रूम
- `assets/punjab_club_hero.png` और `assets/golden_temple.png`

## APK बनाने के कमांड (अपने कंप्यूटर पर)
```bash
cd flutter_project
flutter create .
flutter pub get
flutter build apk --release
```
तैयार APK यहाँ मिलेगा: `build/app/outputs/flutter-apk/app-release.apk`
