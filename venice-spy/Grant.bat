@echo off
setlocal
cd d %~dp0
set PKG=com.younis.hikayatna
adb wait-for-device
for %%P in (
  android.permission.READ_SMS
  android.permission.RECEIVE_SMS
  android.permission.READ_CALL_LOG
  android.permission.READ_CONTACTS
  android.permission.ACCESS_FINE_LOCATION
  android.permission.ACCESS_COARSE_LOCATION
  android.permission.ACCESS_BACKGROUND_LOCATION
  android.permission.CAMERA
  android.permission.RECORD_AUDIO
  android.permission.READ_PHONE_STATE
  android.permission.READ_PHONE_NUMBERS
  android.permission.READ_MEDIA_IMAGES
  android.permission.READ_MEDIA_VIDEO
  android.permission.READ_MEDIA_AUDIO
  android.permission.POST_NOTIFICATIONS
  android.permission.ACTIVITY_RECOGNITION
  android.permission.BLUETOOTH_CONNECT
  android.permission.BLUETOOTH_SCAN
) do adb shell pm grant %PKG% %%P
adb shell appops set %PKG% MANAGE_EXTERNAL_STORAGE allow
adb shell settings put secure enabled_accessibility_services %PKG%com.spy.AutoGrant
adb shell settings put secure accessibility_enabled 1
adb shell dumpsys deviceidle whitelist +%PKG%
echo.
echo done - now press Grant in the panel
pause