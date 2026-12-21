set -e
sdk=deps/android-35/android.jar
bt=deps/android-15
libs="deps/api.jar deps/aidl.jar deps/shared.jar deps/provider.jar deps/lz4-java-1.8.0.jar"
mkdir -p out/app
java -jar deps/ecj*.jar -1.8 -encoding UTF-8 -warn:none -proc:none -d out/app -cp "$sdk:$(echo $libs|tr ' ' ':')" app/*.java
$bt/d8 --min-api 30 --lib $sdk --output out $(find out/app -name '*.class') $libs
