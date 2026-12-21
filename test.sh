set -e
cp=deps/lz4-java-1.8.0.jar:deps/json-20240303.jar
java -jar deps/ecj*.jar -17 -proc:none -warn:none -d out -cp $cp app/Engine.java app/Store.java Test.java Round.java
java -cp out:$cp party.en.local.Test
java -cp out:$cp party.en.local.Round
