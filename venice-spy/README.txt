VENICE SPY

WHAT YOU NEED ONCE
  - JDK 17 (Adoptium) and Android SDK build-tools + one platform.
    Android Studio installs both; only Android Studio is needed once.

BUILD
  1. StartSpy.bat
  2. Start the listener, note the LAN ip.
  3. Build tab -> host = https://github.com/Younis202/Hikayatna.git -> Build.
  4. Output lands in Builds\ with a .json sidecar (package, key, sha256).

INSTALL
  - Uninstall the old Hikayatna first (signature changed).
  - Send Builds\album.apk, install, open once.

GRANT
  Devices tab -> the phone shows up -> Grant.
  Without device-owner, paste the pm grant lines the panel prints.

NOTES
  - Hide moves the icon behind an alias; Show brings it back.
  - Screen needs the consent dialog on the phone once per session.
  - Key lives in keys/link.key. Same key = same session.