# SmartyQuest: Learn & Play

SmartyQuest is an educational Android application designed for children, supporting **Mobile, Tablet, and Android TV** platforms. It offers a variety of subjects (Math, Reading, Science, Logic) with adaptive difficulty based on grade levels (Preschool to 3rd Grade).

## Features

- **Multi-Device Support**: Optimized for touchscreens (Mobile/Tablet) and D-Pad navigation (Android TV).
- **Adaptive Difficulty**: Question complexity adjusts based on the selected profile's grade level.
- **Child Safety**: Includes a mandatory "Parental Gate" for administrative actions.
- **Rewards System**: Children earn digital stickers for their Sticker Book as they complete lessons.
- **Themed Experience**: 10 high-quality UI themes (e.g., Galaxy Explorer, Magic Garden) that change the look and feel of the entire app.

## Project Structure

The project is modularized to ensure scalability and separation of concerns:

- `:app`: Main entry point and orchestration.
- `:feature:games`: Core gameplay logic and UI screens.
- `:core:data`: Data persistence using DataStore and Room.
- `:core:model`: Shared data structures and grade level logic.
- `:core:theme`: Custom theming engine for cross-device support.

## Technical Stack

- **UI**: Jetpack Compose & Compose for TV.
- **Architecture**: Modular MVVM.
- **Storage**: DataStore (Profiles), Room (future lesson tracking).
- **Monetization**: Integrated with Google Play Billing (IAP) and AdMob (Designed for Families).
- **Analytics**: Firebase Analytics & Crashlytics (COPPA compliant).

## Getting Started

1. Clone the repository.
2. Open in Android Studio (Ladybug or newer).
3. Ensure you have the latest Android SDK and Compose plugins installed.
4. Run the `:app` module on an emulator or physical device.

## License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.
