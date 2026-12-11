# YT Auto: troubleshooting

**English** · [Português (Brasil)](troubleshooting.pt-BR.md) · [Español](troubleshooting.es.md)

Back to the [README](../README.md).

- [YT Auto doesn't show up in the car, or the car shows only the player](#yt-auto-doesnt-show-up-in-the-car-or-the-car-shows-only-the-player)
  - [Why it happens](#why-it-happens)
  - [Step 1. Check the banner in the phone app](#step-1-check-the-banner-in-the-phone-app)
  - [Step 2. Reinstall with KingInstaller (default method)](#step-2-reinstall-with-kinginstaller-default-method)
  - [Step 3. Reinstall with KingInstaller's Shizuku method](#step-3-reinstall-with-kinginstallers-shizuku-method)
  - [Step 4. If Shizuku doesn't work either](#step-4-if-shizuku-doesnt-work-either)
  - [Step 5. Turn on Unknown sources in Android Auto](#step-5-turn-on-unknown-sources-in-android-auto)
  - [Step 6. Check the launcher in the car](#step-6-check-the-launcher-in-the-car)
- [Other problems](#other-problems)
- [Still stuck? Open an issue](#still-stuck-open-an-issue)

## YT Auto doesn't show up in the car, or the car shows only the player

Symptoms:

- YT Auto is not in the car's app list, not even under **Customize launcher** > **Hidden apps**.
- Or the car shows only a media player (tabs like History and Subscriptions, no video), and the phone says
  **"Open YT Auto from the car's app list"**.

### Why it happens

Android Auto shows the full app (the video screen) only for apps it believes came from the Play Store. YT Auto is not
on the Play Store, so it must be installed in a way that records the **Play Store as its installer**. That is what
KingInstaller does.

Opening the `.apk` directly, installing it from a file manager or browser, or a plain `adb install` records the
phone's package installer instead, and the car falls back to the player. **This also applies to every update.**

Go through the steps in order and stop as soon as it works. After each step, force-stop Android Auto (or restart the
phone) and reconnect to the car.

### Step 1. Check the banner in the phone app

<img src="help/app-banner.jpg" alt="YT Auto banner: YT Auto isn't registered as from the Play Store" width="360">

Open **YT Auto** on the phone. If the banner above shows at the top, the Play Store was not recorded as the
installer:

- **"Reinstall with KingInstaller"**: you installed YT Auto another way. Go to step 2.
- **"YT Auto isn't registered as from the Play Store ... pick another method (Shizuku or Root)"**: KingInstaller is on
  the phone but its default method didn't work on this phone. Go to step 3.

No banner? The installer is right; go to step 5 and step 6.

### Step 2. Reinstall with KingInstaller (default method)

1. Download the latest YT Auto `.apk` from [Releases](https://github.com/begati/yt-auto/releases) and the latest
   KingInstaller `.apk` from <https://github.com/fcaronte/KingInstaller/releases>.
2. Install KingInstaller by opening its APK normally (allow "install unknown apps" for your browser or file manager if
   asked).
3. Open KingInstaller, tap **Select APK to install** and pick the YT Auto `.apk`.
4. Leave the methods (Oppo/Realme/OnePlus, Root, Shizuku) **off**, tap **Install as king** and confirm.
5. Look at the red line at the top of KingInstaller. It worked when it reads **"Installed by: com.android.vending"**
   and "Requested by" is a package installer (not `com.android.shell`).
   **"Installed by: com.google.android.packageinstaller"** (or "may NOT be compatible with AA") means this method
   doesn't work on your phone: go to step 3.

On **Oppo, realme and OnePlus** phones, try KingInstaller's **Oppo/Realme/OnePlus** method first (turn it on, then
Install as king). On a **rooted** phone, the **Root** method is the simplest (see step 4).

### Step 3. Reinstall with KingInstaller's Shizuku method

[Shizuku](https://shizuku.rikka.app/) lets KingInstaller install apps with more permissions, without root and without
a computer. It needs a Wi-Fi network (any network, internet is not required) for Android's **Wireless debugging**.

On **Xiaomi, Redmi and POCO** (HyperOS, MIUI), this is the step that works: a user confirmed it on a Xiaomi
([#15](https://github.com/begati/yt-auto/issues/15)), and KingInstaller's author on a POCO F6 with Android 16. What
made it work, all in this step:

1. Turn on the two extra Xiaomi switches from 3.2 (**Install via USB** and **USB debugging (Security settings)**).
2. Set Shizuku's battery saver to **No restrictions** (3.2), pair it and start it (3.3).
3. Uninstall YT Auto and reinstall it with the Shizuku method (3.4).

If HyperOS still keeps Shizuku from starting, go to step 4.

If you turned on the Shizuku switch in KingInstaller and got **"Shizuku is not running"**, it's because the Shizuku app
itself must be installed and started first. That's this step.

#### 3.1 Install Shizuku

Download it from the [Play Store](https://play.google.com/store/apps/details?id=moe.shizuku.privileged.api) or from
<https://github.com/RikkaApps/Shizuku/releases> and open it. Allow its notifications: pairing happens through a
notification.

<img src="help/shizuku-off.jpg" alt="Shizuku is not running, with Pairing and Start buttons" width="300">

#### 3.2 Turn on Developer options

Tap the build number 7 times, then open Developer options. Where they are depends on the brand:

| Phone | Tap 7 times | Developer options |
|---|---|---|
| Xiaomi, Redmi, POCO (HyperOS, MIUI) | Settings > About phone > **OS version** (or MIUI version) | Settings > Additional settings > Developer options |
| Samsung (One UI) | Settings > About phone > Software information > **Build number** | Settings > Developer options (at the bottom) |
| Pixel, Motorola, Nokia | Settings > About phone > **Build number** | Settings > System > Developer options |
| OnePlus, OPPO, realme (OxygenOS, ColorOS) | Settings > About device > Version > **Build number** | Settings > Additional settings (or System settings) > Developer options |

Names can change a bit between versions; the settings search finds "Build number" and "Developer options".

In Developer options, turn on **USB debugging**.

**Xiaomi, Redmi and POCO only:** also turn on **Install via USB** and **USB debugging (Security settings)**, if present
(they may ask you to sign in to a Mi account and to have a SIM card in the phone). Without them, Android refuses
installs made through Shizuku. In Settings > Apps > Shizuku > Battery saver, choose **No restrictions**,
so HyperOS doesn't kill Shizuku in the background.

#### 3.3 Pair and start Shizuku

<img src="help/shizuku-pairing.jpg" alt="Shizuku pairing steps, with a notification searching for the pairing service" width="300" align="right">

1. Connect the phone to a Wi-Fi network.
2. In Shizuku, under **Start via Wireless debugging**, tap **Pairing**. Shizuku shows the steps and a notification
   "Searching for pairing service".
3. Tap **Developer options** on that screen, then tap the **words** "Wireless debugging" (not only the switch) to
   open its page, and turn it on.
4. Tap **Pair device with pairing code**. A six-digit code shows.
5. Without closing that dialog, pull down the notification shade, open Shizuku's notification, tap **Enter pairing
   code** and type the code. Shizuku says the pairing worked.
6. Go back to Shizuku and tap **Start**. After a few seconds it shows **"Shizuku is running"**.

Pairing is needed only once. After the phone restarts, Shizuku stops: Wi-Fi on, Wireless debugging on, Shizuku >
**Start** again. You only need it running when you install or update YT Auto.

<br clear="right">

<img src="help/shizuku-on.jpg" alt="Shizuku is running" width="300">

#### 3.4 Install YT Auto through Shizuku

<img src="help/king-ready.jpg" alt="KingInstaller with the YT Auto APK selected and the Shizuku method on" width="300" align="right">

1. **Uninstall YT Auto** (long press its icon > App info > Uninstall). This clears the old installer record. You'll need
   to sign in again and redo your settings.
2. Open KingInstaller and turn on **Shizuku** under Installation Method. Shizuku asks **"Allow KingInstaller to access
   Shizuku?"**: tap **Allow all the time**.
3. Tap **Select APK to install** and pick the YT Auto `.apk`.
4. Tap **Install as king** and confirm the install.
5. Check the red line at the top of KingInstaller: it should say **"Installed by: com.android.vending"**, and
   "Requested by" must not be `com.android.shell`. In YT Auto,
   the banner from step 1 is gone.

If **Install as king** does nothing with Shizuku on (no install screen, YT Auto doesn't show up or the line doesn't
change), this method doesn't work on your phone (KingInstaller's author reports this on stock Android 13 and newer with
Google's package installer, and on Samsung): go to step 4.

<br clear="right">

### Step 4. If Shizuku doesn't work either

On some phones, no KingInstaller method without root records what Android Auto checks. Your options:

- **Rooted phone:** in KingInstaller turn on **Root** and tap Install as king. On HyperOS and MIUI ROMs that don't
  ship Google's package installer, the root module [AA-Installer](https://github.com/Forsigh/AA-Installer) (Magisk,
  KernelSU or APatch) adds it, so installs get the record Android Auto checks. With LSPosed, KingInstaller's menu also
  points to **XLauncher**, a module that unlocks every app in Android Auto whatever its installer.
- **No root:** go to step 5 (Unknown sources in Android Auto). It's the option left without root.

Don't use `adb install -i com.android.vending` from a computer: the Play Store shows as "Installed by", but the shell
(`com.android.shell`) shows as "Requested by", and Android Auto 14 and newer rejects that.

### Step 5. Turn on Unknown sources in Android Auto

If no install method works on your phone (for example GrapheneOS), you can tell Android Auto to accept apps that
didn't come from the Play Store:

<img src="help/aa-menu.jpg" alt="Android Auto settings, menu with Developer settings" width="300" align="right">

1. Open Android Auto's settings on the phone (Settings > Connected devices > Android Auto, or search for "Android
   Auto"; on GrapheneOS: Settings > Apps > Android Auto).
2. Scroll to the bottom and tap **Version** about 10 times, until it asks **"Allow development settings?"**. Tap **OK**.
3. Tap **⋮** (top right) > **Developer settings**.
4. Scroll down and turn on **Unknown sources**. Turning on developer mode alone is not enough.
5. Restart the phone and reconnect to the car.

<br clear="right">

<img src="help/aa-unknown.jpg" alt="Android Auto developer settings with Unknown sources" width="300">

### Step 6. Check the launcher in the car

1. In Android Auto's settings on the phone, open **Customize launcher**. Scroll the whole list, including **Hidden
   apps**, and make sure **YT Auto** is ticked.
2. In the car, open YT Auto from the **app list** (the grid icon), not from the media card or the media button.

## Other problems

**The phone says "Videos play only in the car".** That's normal: the phone is the remote control. The video plays on
the car screen.

**"App not installed" or "package conflicts with an existing package".** The installed YT Auto was signed by someone
else (another build or a fork). Uninstall it and install again.

**YT Auto showed up in the car before and disappeared after an update.** The update was installed outside
KingInstaller. Reinstall with KingInstaller (step 2 or 3). Every update must go the same way.

**No turn instruction over the video.** It needs notification access: in the phone app's settings, turn on On-screen
navigation and allow it. Google Maps posts its turn notification only when the route starts on the phone; a route
started on the car screen shows no turn (Waze works either way).

**I can't sign in on the car.** Sign-in works only on the phone (banner at the top of the phone app); the car uses the
same account.

**A YouTube feature stopped working.** YT Auto uses YouTube's mobile site, so a change on YouTube's side can break
something. Update to the [latest version](https://github.com/begati/yt-auto/releases/latest); if it's still broken,
open an issue.

## Still stuck? Open an issue

[Open an issue](https://github.com/begati/yt-auto/issues/new/choose) with:

- the YT Auto version, and the Android Auto version (Android Auto settings > Version, a number like 15.6.x);
- the phone model and Android version;
- how you installed YT Auto, and which of the steps above you tried, with what each one showed;
- the "Installed by" line in KingInstaller, and whether the banner from step 1 still shows;
- screenshots of the phone and a photo of the car screen.
