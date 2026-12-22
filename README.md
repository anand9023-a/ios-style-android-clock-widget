# iOS Clock Widget (Android)

A real native **Android home-screen widget app** — not a website, not a
preview, not a Claude Artifact — with 5 iPhone-inspired clock designs built
using `AppWidgetProvider` + `RemoteViews`, exactly like Android's built-in
Clock, Weather or Battery widgets work.

## The 5 widget designs

| # | Name | Size (grid) | Notes |
|---|------|-------------|-------|
| 1 | Large Digital Clock | 4×2 | Big thin-weight time |
| 2 | Minimal Digital Clock | 2×1 | Compact, single line |
| 3 | Analog Clock | 2×2 | Uses Android's native `AnalogClock` view (see note below) |
| 4 | Clock with Date & Weekday | 4×2 | Time + "MONDAY, 22 DEC" |
| 5 | Minimal Mono Clock | 3×1 | Pure black background, white text |

All 5 follow light/dark theme automatically (except the mono design, which is
intentionally always black/white), respect the phone's 12-hour/24-hour
setting, support multiple instances on the home screen at once, and support
resizing where the launcher allows it.

## Why there's no pre-built APK in this repo

Two separate things can't be done from where this project was generated:

1. **No GitHub access** — there's no connected GitHub account here, so the
   repository, commits and Actions run have to be done by you (steps below —
   it's just copy/paste, 5 minutes).
2. **No network/Android SDK in this environment** — so the code was written
   and reviewed carefully but never compiled here. The included GitHub
   Actions workflow (`.github/workflows/android.yml`) builds a real debug APK
   in the cloud the moment you push this to GitHub — no PC or Android Studio
   needed on your side.

If the first cloud build fails, GitHub's Actions log will show exactly which
line failed, and that log is what you'd share to get it fixed.

## How time updates actually work (read this — it's a platform limit, not a bug)

Android does **not** allow home-screen widgets to redraw every second — that
limitation applies to every widget app, not just this one. This project uses
the standard, battery-friendly approach:

- Each widget schedules one shared "inexact repeating" alarm roughly once a
  minute (batched by Android with other apps' alarms to save battery).
- It also listens for the phone's time/timezone/date-change and boot signals,
  so it's always correct even if that once-a-minute alarm drifts by a few
  seconds.
- The **Analog Clock** is the one exception — it uses Android's built-in
  `AnalogClock` view, which ticks itself natively and needs no alarm at all.

The analog widget currently uses Android's **default** clock face (plain dial
+ hands), not a custom iPhone-style face — a custom face needs drawables
sized precisely enough that they really can only be verified by looking at
the rendered widget on your phone. Once it's installed, a custom face can be
added as a follow-up.

## Permissions

Only one: `RECEIVE_BOOT_COMPLETED`, so the minute-tick alarm gets
re-registered after you restart your phone. No internet, location, contacts,
storage or any other permission.

---

## Step 1 — Get this project onto GitHub (you do this part — 5 minutes)

**Option A — GitHub's website, no git needed:**
1. Go to github.com → **New repository** → name it `ios-style-android-clock-widget` → Create.
2. On the new repo's page, click **"uploading an existing file"**.
3. Drag in every file/folder from the project zip you downloaded from this
   chat (keep the folder structure — `.github/`, `app/`, `settings.gradle.kts`, etc.).
4. Commit directly to `main`.

**Option B — git command line (phone Termux or any PC):**
```
cd ios-style-android-clock-widget
git init
git branch -M main
git remote add origin https://github.com/<your-username>/ios-style-android-clock-widget.git
git add .
git commit -m "Initial commit: iOS Clock Widget Android project"
git push -u origin main
```

## Step 2 — Let GitHub Actions build the APK

1. On your repo page, click the **Actions** tab.
2. The "Build Debug APK" workflow runs automatically on your first push.
   (If it doesn't appear, click **"I understand my workflows, go ahead and
   enable them"**, then run it manually via **Run workflow**.)
3. Wait for the green checkmark (first run: ~3–5 minutes).
4. Open the finished run → scroll to **Artifacts** → download
   `ios-clock-widget-debug-apk` (this downloads as a `.zip`).

## Step 3 — Install on your Android phone

1. Extract the downloaded zip — inside is `app-debug.apk`.
2. Open that `.apk` file on your phone (via Files app, or transfer it from
   PC first).
3. Android will warn about installing from an unknown source — tap
   **Settings → allow this source**, then go back and install.
4. Long-press an empty spot on your Home Screen.
5. Tap **Widgets**.
6. Scroll to **iOS Clock Widget**.
7. You'll see all 5 designs listed — drag whichever one you want onto your
   Home Screen.

That's it — live clock widget, no PC or Android Studio required anywhere in
this process.
