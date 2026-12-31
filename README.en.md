# Schedule

**Does today actually fit? A local-first day planner that puts tasks, your class timetable and daily energy on one timeline.**

**Try it first:** [open in the browser](https://streamfish-lab.github.io/daycat/) · [open with demo data](https://streamfish-lab.github.io/daycat/?demo=1) (no timetable import needed)

Minimal, fully local, no ads. Android gets an APK; iPhone uses the web app (add to Home Screen, nothing to install).
Offline-first: no sign-up, no account, your data stays on your own phone.

中文 → [README.md](README.md)

<p align="center">
  <img src="docs/today.png" width="212" alt="Today">
  <img src="docs/day.png" width="212" alt="Day">
  <img src="docs/tasks.png" width="212" alt="Tasks">
</p>

<p align="center"><sub>Today · Day · Tasks (Chinese UI; the app switches between 中文 and English in Settings)</sub></p>

<p align="center">
  <img src="docs/grid-wake.png" width="212" alt="Timetable · Wake">
  <img src="docs/grid-ink.png" width="212" alt="Timetable · Ink">
  <img src="docs/grid-paper.png" width="212" alt="Timetable · Paper">
</p>

<p align="center"><sub>Timetable looks (three of seven shown)</sub></p>

---

## What problem it solves

An ordinary to-do list only tells you what is left. Schedule answers a different question: **does today actually fit?**

Everything costs energy. A day starts at 100; finishing something spends a little; what is left is your headroom. Each day on the calendar is tinted by the state you ended in, so you know you are overbooked in the morning, not at midnight.

## Features

- **One timeline** — tasks, classes and free time on the same line; 7:00–23:00 is adjustable
- **Energy budget** — each item costs energy by length + priority; the day starts at 100 and drops as you tick things off
- **Timetable** — its own 5th tab: 8 periods per screen, swipe between teaching weeks, only that week's classes show up; cards pick name / room / teacher by available height
- **Timetable import** — drop in the Excel / CSV your school exports (or paste the table); grids, detail sheets and messy cells are all parsed, period times and term start are detected
- **AI import (optional)** — any format goes: AI reads a screenshot, photo or export and puts it straight into the timetable, undo is one tap; needs your own API key in Settings, everything else works without it
- **Timetable looks** — 7 styles: solid cards, paper, ink, sticky notes, wake, vivid, macaron
- **Quick add** — one sentence adds a task; date, time, length, deadline, reminder, repeat and priority are understood offline
- **Task types** — one-off / repeating (daily, chosen weekdays, monthly dates) / deadline only; repeats come back on their own
- **Subtasks** — hang steps under one task; energy splits across them (or set your own), ticking the last one finishes the task
- **Reminders** — multiple per task, 1–1440 minutes early, delivered through the system exact-alarm API
- **Home-screen widget** — the whole week at a glance, three fixed sizes (4×4 / 4×5 / 4×6), follows the theme
- **Themes** — system / light / dark / mist blue (unlocks after 30 completed tasks)
- **Notes** — rich text, search, pin multiple, manual save
- **Progress** — a year-long heatmap (one square per day), 7-day average completion, shareable card
- **Also** — optional AI text recognition (8 providers), auto-scheduling, completion animation, bundled Noto Sans SC, bilingual UI

## Install

### Android

**Download: [Releases](../../releases) → `Schedule.apk` → install.** That is all three steps.

When Android shows a "not filed with MIIT" warning: that is the manufacturer's filing check, not a virus alert. Tap "Install anyway".

Signing certificate SHA-256:

```
45:A0:B3:CD:A3:03:E0:49:2C:E1:1B:4E:DC:B8:80:28:E9:9D:11:9A:12:02:5F:F7:04:F1:03:9E:A2:4B:6F:A4
```

### iPhone

**No app to install. Open in Safari, add to Home Screen.**

1. Open <https://streamfish-lab.github.io/daycat/> in Safari
2. Tap the Share button
3. Scroll down, pick **Add to Home Screen**

| | Android app | iPhone web app |
|---|---|---|
| UI, data storage, offline use | same | same |
| Reminders | system exact alarms, rings when locked | export to system calendar |
| Home-screen widget | yes | no |
| Auto backup | weekly | manual export |
| Updates | in-app prompt | auto on open |

Don't delete the Home Screen icon — on iOS that deletes the data with it. Export a backup in Settings before switching phones.

## Privacy

No sign-up, no account, nothing collected. All data lives in the device's local storage. See [PRIVACY.md](PRIVACY.md).

Without AI configured, the only network request is the update check: a read-only GET for the version number in `version.json`, no user data attached. AI recognition is off by default and only runs after you enter your own API key in Settings; your text or image goes straight to the provider you picked, never through a server of ours (there is none).

## Known limitations and issues

- Only tested on Android 13/14 (vivo); other devices are unverified
- Reminders rely on the system "exact alarm" permission; some ROMs also need battery optimisation off for the app
- Home-screen widgets are three fixed sizes, **not resizable and not swipeable** (tap opens the app)
- **iPhone web app has no background reminders, no widget, no auto backup** — reminders must be exported to the calendar
- Not filed with MIIT, so Android shows an install warning
- **Daily / repeating tasks deleted before 2.2.0 that left no record cannot be recovered** (since 2.2.0 past days are kept)
- The AI features are optional and need your own API key
- Timetable parsing covers the formats seen so far; if a file fails, sending the file to the author helps more than a screenshot
- Docs, changelog and FAQ inside the app are Chinese-first (the app UI itself is bilingual)

## Project layout

```
app-src/        Android shell (WebView) + all Java sources
  assets/www/   the whole front end: index.html (HTML + CSS + JS), cats/, fonts/, icons/
  res/          icons, layouts, widget config
docs/           web app copy for GitHub Pages + docs + screenshots
scripts/        build_apk.sh (no Gradle: aapt2 + javac + d8), helper scripts
version.json    version code and update notes read by the app
```

All UI logic lives in `app-src/assets/www/index.html`; `docs/index.html` must always be the same file.

Chinese docs: [README.md](README.md) · [更新日志.md](更新日志.md) (user-facing changelog) · [CHANGELOG.md](CHANGELOG.md) (detailed) · [docs/DEVELOPMENT.md](docs/DEVELOPMENT.md) (dev log)

## License

MIT, see [LICENSE](LICENSE). Excel parsing by [SheetJS](https://sheetjs.com/) (Apache-2.0).
