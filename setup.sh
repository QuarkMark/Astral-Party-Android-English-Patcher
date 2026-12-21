#!/usr/bin/env bash
set -eu
mkdir -p deps out
cd deps
for f in build-tools_r35_linux.zip platform-35_r02.zip; do curl -fSL "https://dl.google.com/android/repository/$f" -o "$f"; done
m=https://repo.maven.apache.org/maven2
for i in api provider shared aidl; do curl -fSL "$m/dev/rikka/shizuku/$i/13.1.5/$i-13.1.5.aar" -o "$i.aar"; done
for j in org/eclipse/jdt/ecj/3.39.0/ecj-3.39.0 org/lz4/lz4-java/1.8.0/lz4-java-1.8.0 org/json/json/20240303/json-20240303;do curl -fSL "$m/$j.jar" -o "${j##*/}.jar"; done
sha256sum -c ../downloads.sha256
for i in *.aar;do unzip -p "$i" classes.jar >"${i%.aar}.jar";done
unzip -qo build-tools_r35_linux.zip
unzip -qo platform-35_r02.zip '*/android.jar'
cd ..
if [ ! -f out/test.jks ];then
 umask 077
 openssl rand -hex 32 >out/pass
 keytool -genkeypair -alias local -keyalg RSA -keysize 3072 -validity 3650 -dname 'CN=Astral EN Local Test' -keystore out/test.jks -storepass:file out/pass
fi
