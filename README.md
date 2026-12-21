**English** · [Русский](README.ru.md)

<details>
<summary>Other languages</summary>

[العربية](README.ar.md) · [简体中文](README.zh-CN.md) · [繁體中文](README.zh-TW.md) · [Čeština](README.cs.md) · [Français](README.fr.md) · [Deutsch](README.de.md) · [Ελληνικά](README.el.md) · [Bahasa Indonesia](README.id.md) · [Gaeilge](README.ga.md) · [Italiano](README.it.md) · [日本語](README.ja.md) · [한국어](README.ko.md) · [Polski](README.pl.md) · [Română](README.ro.md) · [Español](README.es.md) · [Українська](README.uk.md) · [اردو](README.ur.md) · [ئۇيغۇرچە](README.ug.md) · [Tiếng Việt](README.vi.md) · [Português](README.pt.md) · [Türkçe](README.tr.md)

</details>

<div align="center">

<img src="assets/readme/hello-fitter.svg" width="240" alt="Fitter">

<h1>Fitter</h1>

<h3>Big on food. Small on effort.</h3>

<p>Your friendly AI food diary. Send a meal photo or describe what you ate — Fitter estimates calories and macros, helps track your habits, and syncs your diary between Android and Telegram.</p>

<sub>Apache 2.0 · Open source</sub>

<a href="https://github.com/sailxx/FITTER-AI/releases/latest/download/Fitter.apk"><img src="assets/readme/cta-app-en.svg" height="52" alt="Download Fitter.apk"></a> <a href="https://t.me/FitterFoodBot?start=github"><img src="assets/readme/cta-bot-en.svg" height="52" alt="Open @FitterFoodBot in Telegram"></a> <a href="https://sailxx.github.io/FITTER-AI/"><img src="assets/readme/cta-site-en.svg" height="52" alt="FITTER website"></a>

<sub><a href="#features">Features</a> · <a href="#how-it-works">How it works</a> · <a href="#android-app">Android</a> · <a href="https://t.me/arkhitkovv">Contact</a></sub>

</div>

<p align="center"><img src="assets/readme/journey-en.svg" width="100%" alt="Photo or text → AI estimates → editable diary"></p>

## Android app

<p align="center"><img src="assets/readme/android-en.svg" width="100%" alt="Illustrated Fitter app preview in light and dark themes"></p>

Your diary goes wherever you go. Log meals directly in the app, track water, workouts and your daily target, with everything synced to the Telegram bot.

**[Download Fitter.apk](https://github.com/sailxx/FITTER-AI/releases/latest/download/Fitter.apk)** · Android 8.0+ · [Release notes](https://github.com/sailxx/FITTER-AI/releases/latest)

1. Install the APK on your Android device.
2. Tap “Sign in with Telegram” and get a one-time code from the bot.
3. Enter the code in the app and continue using your diary.

<details>
<summary>Explore all Android features and app illustrations</summary>

- Today screen with calories, macros, water, pills and meals.
- Eight customizable widgets: Calories, Today, Water, Macros, Week, Pills, Remaining and Food photo.
- Log meals by text, camera or gallery image.
- Live synchronization with the Telegram bot.
- AI meal suggestions and weekly reviews.
- Workout journal with 140+ exercises, custom exercises, sets, weights and reps.

<p align="center"><img src="assets/readme/screens-en.svg" width="100%" alt="Fitter Android Today screen, water and pills"></p>

</details>

## Features

<p align="center"><img src="assets/readme/features-en.svg" width="100%" alt="Example chicken bowl estimate: 480 kcal and macros"></p>

**Food logging.** Snap meals, type what you ate, or scan a barcode. Edit amounts any time.

**Daily habits.** Track water, weight, reminders and achievements with a personal daily target.

**AI guidance.** Get meal suggestions and weekly insights based on your diary.

**FITTER estimates calories approximately.** Photo results depend on the ingredients and portion size, and any entry can be corrected by hand. The bot does not replace advice from a doctor or dietitian.

<details>
<summary>Read all features</summary>

**Logging food**

- Dish recognition from a photo: foods, grams and macros per 100 g
- A photo caption works as a hint: “this is 200 g of rice”
- Log by text: “ate 2 eggs and toast”
- Edit the name or grams and the AI recalculates macros
- Delete entries in one tap

**Packaged food**

- Photo of a nutrition label: the bot copies the values exactly
- Barcode reading and lookup in Open Food Facts
- Or just send the barcode digits

**Goals and progress**

- A 6-question survey and a daily target by the Mifflin–St Jeor formula
- Goals: lose weight, maintain or gain muscle
- Daily and weekly summaries: eaten, left, where you went over
- Weight tracking with a chart and automatic target updates

**Water and pills**

- Water target of 30 ml per kg of body weight, +250 and +500 ml buttons
- Reminders every 30 minutes to 2 hours, quiet at night
- Vitamins and medicines by time of intake
- “Taken”, “In 30 min” and “Skip” buttons

**AI assistant**

- “What to eat”: 3 options that fit your remaining calories and protein
- Any option goes into the diary with one button
- Weekly review with a score, praise and 3 tips
- Answers to nutrition questions that take your target into account

**Habits**

- A daily streak you won’t want to break
- 13 achievements: streaks, days on target, water, labels, weight
- Celebration animations when you hit your target

**Diary (Mini App)**

- Calorie ring, week calendar and week chart, macro cards with hints
- Water glass with a wave and ±250 ml buttons
- Log food by text, including past days
- Light and dark theme

**Design and reliability**

- Its own icon set, FITTER Icons
- Automatic fallback to a backup Gemini model
- 24-second AI timeout: a clear reply instead of endless loading
- A daily request limit protects the free quota

</details>

## Commands

<p align="center"><img src="assets/readme/commands-en.svg" width="100%" alt="Fitter commands grouped by use"></p>

Start with `/start`. Use `/today` for your diary, `/water` for hydration, or `/advice` for meal ideas.

<details>
<summary>All bot commands</summary>

| Command | What it does |
|:---|:---|
| `/start` | Introduction and survey |
| `/today` · `/week` | Today’s summary and the last 7 days |
| `/water` · `/remind` | Today’s water and reminders |
| `/advice` | What to eat: 3 AI suggestions |
| `/pills` | Pills: mark, add, delete |
| `/weight 72.5` | Log your weight |
| `/profile` | Profile and daily target |
| `/awards` · `/analysis` | Achievements and AI weekly review |
| `/app` | Open the diary |
| `/reset` · `/help` | Retake the survey and help |
| `/devices` | View and disconnect signed-in Android devices |
| `/delete` | Delete all your data |

</details>

## How it works

<p align="center"><img src="assets/readme/engine-en.svg" width="100%" alt="Telegram, Cloudflare Worker, Gemini and diary storage"></p>

Cloudflare Workers handles the bot and synchronizes the diary. Gemini estimates nutrition, and Durable Objects and KV store diary data.

<details>
<summary>Architecture and technology</summary>

```mermaid
sequenceDiagram
    autonumber
    actor U as You
    participant T as Telegram
    participant W as FITTER (Cloudflare Worker)
    participant G as Google Gemini
    participant D as Diary storage

    U->>T: Photo of a meal
    T->>W: Webhook
    W->>G: Photo + instructions
    G-->>W: Foods, grams, macros (JSON)
    W->>D: Save the meal
    W->>T: Card with macros and ✏️ buttons
    T-->>U: Reply in ~8 seconds
```

| Layer | Technology | Why |
|:---|:---|:---|
| Interface | Telegram Bot API + Mini App + Android | Telegram bot and diary, plus a native Android app |
| Server | Cloudflare Workers | Free, 24/7, no servers to manage |
| AI | Google Gemini (Flash / Flash-Lite) | Understands photos, replies in strict JSON |
| Database | Cloudflare Durable Objects and KV | Consistent diary writes and cached data |
| Deploy | GitHub → Cloudflare Builds | Every commit ships to the server by itself |

The whole server is a single file, [`worker.js`](worker.js), with zero dependencies.

[Self-hosting guide](SETUP.md)

</details>

[Self-host Fitter](SETUP.md) · [Source code](worker.js)

## Security and privacy

<p align="center"><img src="assets/readme/privacy-en.svg" width="100%" alt="Your diary stays yours"></p>

- The webhook only accepts requests with Telegram’s secret header.
- The diary checks Telegram’s cryptographic signature, so nobody can open someone else’s data.
- Keys live in Cloudflare secrets, not in the code.
- Photos are **not stored**: they go to Gemini only for recognition.

More: [privacy policy](https://sailxx.github.io/FITTER-AI/privacy.html).

## Roadmap

<p align="center"><img src="assets/readme/growth-en.svg" width="100%" alt="Fitter release milestones"></p>

<details>
<summary>Release history</summary>

- [x] **v1** Cloudflare bot, survey, target, photo logging, diary, weight, water, labels and barcodes
- [x] **v2** “What to eat” assistant, pills with reminders, analytics, light and dark theme
- [x] **v2.6** New diary look, macro hints, week chart; redesigned water and pills in the bot
- [x] **v3.0** Product: a standalone Android app with widgets
- [x] **v3.8** English and Russian everywhere: bot, diary, Android app, widgets and website, with a language switch
- [x] **v3.12** One-time Android sign-in codes, device revocation and faster diary sync

Full history: [CHANGELOG.md](CHANGELOG.md) ([in Russian](CHANGELOG.ru.md)).

</details>

[Full changelog](CHANGELOG.md) · [Latest release](https://github.com/sailxx/FITTER-AI/releases/latest)

## Questions and ideas

<p align="center"><img src="assets/readme/community-en.svg" width="100%" alt="Open source community"></p>

Found a bug or have a feature idea? Open an [issue](https://github.com/sailxx/FITTER-AI/issues/new) or message the author on Telegram: [@arkhitkovv](https://t.me/arkhitkovv).

## License

FITTER is released under the **Apache 2.0** license, see [LICENSE](LICENSE). It is an independent project and is not affiliated with Telegram, Google or Cloudflare. All names belong to their owners.
