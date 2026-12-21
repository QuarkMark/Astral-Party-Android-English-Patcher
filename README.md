# Astral EN 0.1.4

An unofficial English localization tool for the Japanese Android edition of Astral Party. It builds the translation on your device using the game's existing localization data. No game files are bundled.

[Download Astral EN 0.1.4 beta](https://github.com/QuarkMark/Astral-Party-Android-English-Patcher/raw/v0.1.4-beta/releases/AstralEN-0.1.4.apk)

## Development disclosure

QuarkMark developed this patcher with AI assistance from OpenAI’s ChatGPT for code, debugging, tests and documentation. The English text comes primarily from the game’s official localization. The patcher also supplies “List” for missing labels.

## Quick start

1. Install the Japanese game, finish downloading its resources and close it after your match.
2. Start [Shizuku](https://shizuku.rikka.app/), open Astral EN and select **Connect & scan**. Allow access if you trust this build.
3. Select **Apply English** and wait for verification. Keep the app open until both writes finish.
4. Select **Launch Game**. Use **Restore Japanese** to undo the patch before clearing app data or changing signing keys.

## Changes in 0.1.4

- Launch the Japanese game directly from the patcher.
- Follow the current processing stage with a progress bar. Progress is weighted by stage, not bytes downloaded.
- Scan for installed game updates and changes to the two translation bundles. The first scan establishes a baseline. Scan after game updates. No background polling, automatic writes or APK self-updates.
- View attribution and dependency license texts under **Credits & licenses**.

## Compatibility and recovery


Unofficial personal test build for the Japanese game com.feimo.astralpartyjpn, Android 11+ primary user, Shizuku. No game assets or signing credentials included. Keep the original manual patch ZIP as an independent recovery copy.

Finish downloading the game, leave any active match and close the game. Start Shizuku and tap Connect & scan. Grant access only if you trust this build. Scan reads local files. Apply English and Restore Japanese both ask before closing the game and writing. Apply on a recognized manual 3.3.0 installation prepares local backups without changing the installed patch. Restore can also recover that exact manual version with an internet connection. For app-installed patches the backup is local. Never clear app data or uninstall while relying on it.

The app checks on demand. It uses the highest local catalog version and the matching cached files. It queries selist.feimogames.com over HTTPS on port 7878 and downloads matching resources from seresjp.feimogames.com. No game files or account credentials are uploaded. No reboot receiver or unattended updates. New resource IDs, incompatible server responses, differing local cache compression or format changes can interrupt generation. Do not use with other mods. Version 0.1.4 opens both existing files before writing in place, verifies the results and attempts rollback on errors. Do not interrupt the write. If direct installation fails, Save ZIP exports the selected pair to Downloads. A process kill between them may leave a mixed state. Scan and restore before launching if interrupted. If unavailable, use the exact matching Original folder from your manual ZIP. Game policy is unverified.

## Build

Linux x86_64 with Java 21 runtime and keytool, openssl, curl, zip and unzip. Review Android SDK licensing before downloading. Run bash setup.sh, bash compile.sh, then bash package.sh. Keep out/test.jks and out/pass private for updates. Different signing keys require uninstalling first. Restore before uninstalling.

## Fixture tests

Optional bash test.sh uses your own 3.3.0 files. Place the Android catalog at upload/catalog_3.3.0.json, Japanese bundle at upload/01-__data, game data at upload/03-__data, Steam English bundle at upload/__data and Steam catalog at /tmp/livecat. These are Unity cache files. The test generates out/0 and out/1 then exercises Store on a disposable directory. The Android UI, binder, and network are outside these JVM tests. See app/assets/credits.txt for licensing.

Run `bash check.sh` after setup to test update detection without any game files.

## Publishing builds

Upload the extracted source tree to GitHub. Keep the generated out/ directory private and securely back up your own signing credentials for future releases. Publish signed APKs separately under Releases. This source archive does not contain the private key used for development APKs. A self-signed build with a new key cannot update those builds in place.

## Credits and licensing

- [MayNut's Korean patch builder](https://github.com/maynut02/astral-party-korean-patch) and [auto patcher](https://github.com/maynut02/astral-party-auto-patcher) informed resource discovery, data formats, and installation. MIT.
- [Shizuku API](https://github.com/RikkaApps/Shizuku-API), RikkaW and contributors. MIT.
- [LZ4 Java](https://github.com/lz4/lz4-java). Apache 2.0.
- Astral Party and its original localization belong to their respective owners. This project is unofficial and unaffiliated.

See [third-party notices](notices/). Those licenses apply to the respective upstream components. Original patcher code is available under the [MIT License](LICENSE).
