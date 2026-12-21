set -e
bt=deps/android-15
$bt/aapt2 compile --dir app/res -o out/res.zip
$bt/aapt2 link -I deps/android-35/android.jar --manifest app/AndroidManifest.xml -A app/assets -o out/unsigned.apk out/res.zip
(cd out && zip -q unsigned.apk classes.dex)
$bt/zipalign -f 4 out/unsigned.apk out/aligned.apk
$bt/apksigner sign --ks out/test.jks --ks-pass file:out/pass --out AstralEN-0.1.4.apk out/aligned.apk
$bt/apksigner verify --verbose AstralEN-0.1.4.apk
