package party.en.local;
final class Changes {
 static String describe(String previous,String now,String lastEnglish,int count){
  if(!previous.isEmpty()&&!previous.equals(now))
   return count==2?"Game updated. English is still active.":"Game update detected. Apply English to refresh the translation.";
  if(count==1)return "Mixed resources. Apply English or restore Japanese before playing.";
  if(count==2)return "English detected. Both resources match.";
  if(!lastEnglish.isEmpty()&&!lastEnglish.equals(now))return "Game files changed since the last English patch. Apply English to refresh.";
  if(lastEnglish.equals(now))return "The game replaced the English files. Apply English to refresh.";
  return "No recognized English patch. Apply English to verify and patch the original files.";
 }
}
