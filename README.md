# Selgis

Build a separate Android app for each website. In Android Studio, switch the sidebar to **Project** and open **[selgis.properties](selgis.properties)** at the top level. Edit the settings and press **Run**.

```properties
name = Wikipedia
url = https://en.wikipedia.org/
subdomains =
icon = favicon
```

The URL sets both the starting page and the allowed host. Leave `subdomains` empty to stay on that exact host. If a site redirects from `example.org` to `www.example.org`, use `url = https://example.org/` and `subdomains = www`. Only the listed prefixes are added.

Selgis blocks off-site navigation, popups and links to external apps. Sign-in flows that leave the site can fail. The page can still load images, scripts, embedded content and video from other hosts, subject to the bundled blocklist.

## Icon

- `letter` makes an icon from the app's initial without a network request.
- `favicon` sends the hostname to Google's favicon service at build time. Offline builds and failed lookups use the initial. Clean and rebuild to retry.
- `logo.png` uses your own PNG or JPEG, relative to the project root. A square image of at least 192 pixels works well.

## Install another site

Change the settings and run again. Different launch hosts get different application IDs, so the apps can coexist. Changing the name or start path on the same host updates that app. To update the original prototype, uncomment `applicationId = com.example.selgis` and use the same signing key. Remove the override before building another site.

From a terminal, run `./gradlew :app:assembleDebug` or `.\gradlew.bat :app:assembleDebug` on Windows. The APK is at `app/build/outputs/apk/debug/app-debug.apk` and gets replaced on each build.
