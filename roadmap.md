# Educational App Roadmap: SmartyQuest: Learn & Play

## 1. Core Engine (Priority 1)
* **Architecture**: Jetpack Compose + Compose for TV for cross-device UI.
* **Profiles**: Multi-profile system using DataStore for local, offline storage.
* **Safety**: Mandatory Parental Gate (math/logic puzzles) for any administrative actions (Profile creation, Rating, Feedback).

## 2. Gameplay & Logic (Priority 2)
* **Design Pattern**: Create a `ThemeWrapper` in Compose. Data classes should hold theme data: `primaryColor`, `characterPack` (Sprite IDs), `fontStyle`, and `focusShape`.
* **Adaptive Difficulty**: Use JSON configuration files to map grade levels to game parameters (e.g., number ranges, time limits).
* **Navigation**: Follow "D-pad first" design: single rows (2-3 items) or 2x2 grids (4 items max) to ensure navigation is never more than 2 clicks away.

## 3. Monetization & Growth (Priority 3)
* **AdMob**: Integrate with DFF (Designed for Families) certification.
* **Remote Config**: Manage ad frequency (e.g., `min_session_seconds`, `ad_offset_days`) to balance UX.
* **ASO**: Optimize store presence with keyword-rich titles (e.g., "Junior Genius: Preschool Math & Reading") and high-contrast, character-based icons.

## 4. Polish & Refine (Priority 4)
* **Localization**: Use Android `Locale` and `values-xx` folders for 20-language support.
* **Feedback**: Use the official In-App Review API for ratings; use simple icon-based feedback for suggestions.
* **Updates**: Use the Google Play In-App Updates API for seamless version control.

## 5. UI Themes (10 Total)
### Boys (5)
1. **Galaxy Explorer** (Space/Neon)
2. **Jungle Adventurer** (Nature/Earthy)
3. **Speed Racer** (Cars/High-Contrast)
4. **Dinosaur Dig** (Prehistoric/Greens & Browns)
5. **Construction Zone** (Building/Yellows & Oranges)

### Girls (5)
1. **Magic Garden** (Nature/Pastels)
2. **Ocean Explorer** (Aquatic/Teals & Corals)
3. **Artisan Atelier** (Arts & Crafts/Bright Primary Colors)
4. **Unicorn Castle** (Fantasy/Pinks & Golds)
5. **Sweet Bakery** (Treats/Mint & Bubblegum)

## 6. Premium/In-App Purchases (IAP)
* **Ad-Free Upgrade**: When ads are integrated, offer a one-time In-App Purchase to "Remove All Ads."
* **Implementation**: Use the Google Play Billing Library to manage the purchase entitlement.
* **Architecture**: Once purchased, update the DataStore profile to flag `isPremium = true` and bypass the AdMob loading logic entirely.
* **UX**: Display the "Remove Ads" option contextually when an ad is shown or inside the Parental Gate settings.

## 7. Data Storage & Backend Placeholders
* **Offline-First**: Use DataStore/Room as the single source of truth.
* **Future BE**: Create LocalDataSource and RemoteDataSource interfaces.
* **Security**: Encrypt sensitive data locally; ensure COPPA/GDPR-K compliance (no PII).

## 8. Target SDKs & Responsive Architecture
* **Target SDKs**: Mobile targets Android 16 (API 36); Android TV targets Android 14 (API 34).
* **Responsive Layouts**: Use `WindowSizeClass` to detect devices.
* **TV**: `TvLazyRow` / `TvLazyColumn`.
* **Mobile/Tablet**: `LazyVerticalGrid` / `LazyColumn`.

## 9. Core TV Design Principles
* **Focus States**: Visual scaling (1.1x), thick bright borders.
* **Zero Readability Barriers**: Use emojis or vector graphics for actions instead of text.
* **Color-Coding**: Navigation icons match the theme.

## 10. Curriculum & Game Ideas
* **Math**: The Number Climber (counting/grid arithmetic), Math Maze, Time & Clocks (match analog to digital).
* **Reading**: Word Builder (letter matching/sentences), Story Sequencing, Alphabet Recognition, Spelling.
* **Language**: Vocab Grid (Memory Match), The Language Gardener.
* **Logic**: The Shape Shifter (tangrams), The Pattern Bridge, Directional Logic (e.g., "Code the Robot" using Up, Down, Left, Right commands to reach a goal).
* **Science & Nature**: Sorting mechanics (e.g., Mammals vs. Birds, Healthy Food vs. Junk Food), Life Cycles (sequencing cards).
* **World Discovery**: Geography matching (Flags to Continents, Landmarks).
* **Music & Patterns**: Auditory memory games (e.g., "Simon Says" style pattern matching).

## 11. Reward System
* **Sticker Book**: Earn digital stickers for a persistent collection wall.

## 12. Scalability & Future Extensions
* **Audio/Video Placeholders**: Nullable fields and layout placeholders for future voice instructions, sound effects, and video tutorials.
* **Modular Codebase**: Structure into separate modules (e.g., `core:theme`, `core:data`, `feature:math`, `feature:language`).
* **Dynamic Content Delivery Placeholder**: Asset management system allowing future themes, character packs, or lesson configurations to be downloaded dynamically.

## 13. Refined Interaction & Compliance Details
* **Age-Specific Choice Limits & UX**:
  * *Preschool (Ages 3-5)*: Max 2 choices (True/False or A/B). Auto-Submit on select.
  * *K-1st Grade*: Max 3 choices placed in a single horizontal row. Auto-Submit.
  * *2nd-3rd Grade*: 3 to 4 choices. If 4 choices, strictly use a 2x2 grid. Can introduce a manual "Lock it in!" confirm button.
* **Privacy & Analytics (COPPA/DFF)**: Firebase Analytics Advertising ID (AAID) collection disabled upon initialization. Firebase Crashlytics enabled (no PII).
* **Remote Config Ad Rules**: Gating metrics: `{"min_opens": 3, "min_session_seconds": 60, "ad_offset_days": 1}`.
* **Distribution**: Publish as Android App Bundle (AAB) to split TV and Mobile assets.
