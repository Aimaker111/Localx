# Splitting & Reassembling the LocalX APK

Large compiled APK binaries are **not** stored directly in the project explorer because binary slices bloat workspace syncing and exports.

Instead, run the included helper script after building your APK locally (or after exporting this project):

```bash
# 1. Build the debug APK
./gradlew :app:assembleDebug

# 2. Split it into 15 MB zip parts inside ./apk_parts/
chmod +x scripts/split_apk.sh
./scripts/split_apk.sh app/build/outputs/apk/debug/app-debug.apk 15
```

### Reassembling the APK

**Linux / macOS:**
```bash
cat apk_parts/localx_part_* > localx_apk.zip
unzip localx_apk.zip
```

**Windows (Command Prompt):**
```cmd
copy /b apk_parts\localx_part_* localx_apk.zip
```
Then right-click `localx_apk.zip` → **Extract All…** to retrieve `app-debug.apk`.
