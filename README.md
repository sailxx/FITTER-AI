**English** · [العربية](README.ar.md) · [简体中文](README.zh-CN.md) · [繁體中文](README.zh-TW.md) · [Čeština](README.cs.md) · [Français](README.fr.md) · [Deutsch](README.de.md) · [Ελληνικά](README.el.md) · [Bahasa Indonesia](README.id.md) · [Gaeilge](README.ga.md) · [Italiano](README.it.md) · [日本語](README.ja.md) · [한국어](README.ko.md) · [Polski](README.pl.md) · [Română](README.ro.md) · [Русский](README.ru.md) · [Español](README.es.md) · [Українська](README.uk.md) · [اردو](README.ur.md) · [ئۇيغۇرچە](README.ug.md) · [Tiếng Việt](README.vi.md) · [Português](README.pt.md) · [Türkçe](README.tr.md)

<div align="center">

<br>

<img src="assets/readme/garden-en.png" width="100%" alt="FITTER — Snap your meal. AI counts the calories. An app with widgets: calories and macros from a photo. Also available as a Telegram bot.">

<a href="https://github.com/sailxx/FITTER-AI/releases/latest/download/Fitter.apk"><img src="assets/readme/cta-app.svg" height="52" alt="Download Fitter.apk"></a>
<a href="https://t.me/FitterFoodBot?start=github"><img src="assets/readme/cta-bot.svg" height="52" alt="Open @FitterFoodBot in Telegram"></a>
<a href="https://sailxx.github.io/FITTER-AI/"><img src="assets/readme/cta-site.svg" height="52" alt="FITTER website"></a>

<sub><a href="#-features">Features</a> · <a href="#-how-it-works">How it works</a> · <a href="#-screenshots">Screenshots</a> · <a href="https://t.me/arkhitkovv">Contact</a></sub>

</div>

**Fitter is your friendly, open-source food diary.** Log meals from photos or text, track calories and macros, and keep your progress in sync across Android and Telegram.

> [!IMPORTANT]
> **FITTER estimates calories approximately.** Photo results depend on the ingredients and portion size, and any entry can be corrected by hand. The bot does not replace advice from a doctor or dietitian.

<p align="center"><img src="assets/readme/about-en.svg" width="100%" alt="About FITTER"></p>

## 📸 Screenshots

<div align="center" id="-screenshots">
  <img src="assets/readme/screens-en.svg" width="100%" alt="Fitter for Android: the Today screen in light and dark themes, water, pills and meals">
</div>

## ✨ Features

<p align="center"><img src="assets/readme/features-en.svg" width="100%" alt="FITTER"></p>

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


## 🤖 Commands

<div align="center">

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

</div>

## 🧠 How it works

<div align="center">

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

</div>

| Layer | Technology | Why |
|:---|:---|:---|
| Interface | Telegram Bot API + Mini App | Everyone already has Telegram, nothing to download |
| Server | Cloudflare Workers | Free, 24/7, no servers to manage |
| AI | Google Gemini (Flash / Flash-Lite) | Understands photos, replies in strict JSON |
| Database | Cloudflare Durable Objects and KV | Consistent diary writes and cached data |
| Deploy | GitHub → Cloudflare Builds | Every commit ships to the server by itself |

The whole server is a single file, [`worker.js`](worker.js), with zero dependencies.

[Self-hosting guide](SETUP.md)

## 🔒 Security and privacy

- The webhook only accepts requests with Telegram’s secret header.
- The diary checks Telegram’s cryptographic signature, so nobody can open someone else’s data.
- Keys live in Cloudflare secrets, not in the code.
- Photos are **not stored**: they go to Gemini only for recognition.

More: [privacy policy](https://sailxx.github.io/FITTER-AI/privacy.html).

## 🗺 Roadmap

- [x] **v1** Cloudflare bot, survey, target, photo logging, diary, weight, water, labels and barcodes
- [x] **v2** “What to eat” assistant, pills with reminders, analytics, light and dark theme
- [x] **v2.6** New diary look, macro hints, week chart; redesigned water and pills in the bot
- [x] **v3.0** Product: a standalone Android app with widgets
- [x] **v3.8** English and Russian everywhere: bot, diary, Android app, widgets and website, with a language switch
- [x] **v3.12** One-time Android sign-in codes, device revocation and faster diary sync

Full history: [CHANGELOG.md](CHANGELOG.md) ([in Russian](CHANGELOG.ru.md)).

## ❓ Questions and ideas

Found a bug or have a feature idea? Open an [issue](https://github.com/sailxx/FITTER-AI/issues/new) or message the author on Telegram: [@arkhitkovv](https://t.me/arkhitkovv).

## ⚖️ License

FITTER is released under the **Apache 2.0** license, see [LICENSE](LICENSE). It is an independent project and is not affiliated with Telegram, Google or Cloudflare. All names belong to their owners.

<div align="center">
  <br />
  <img src="docs/fitter-friend.webp" width="82" alt="">
  <br />
  <sub><b>FITTER</b> · One photo. Full control.</sub>
  <br />
</div>
