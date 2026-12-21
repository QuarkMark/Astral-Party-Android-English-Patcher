package party.en.local;
class CheckUpdates {
 public static void main(String[] args){
  String old="3.3.0/1/a/b";
  String update="3.3.0/1/a/c";
  assert Changes.describe("",old,"",0).startsWith("No recognized");
  assert Changes.describe(old,update,old,0).startsWith("Game update");
  assert Changes.describe(old,update,old,2).contains("still active");
  assert Changes.describe(old,old,old,0).contains("replaced");
  assert Changes.describe(old,old,old,1).contains("Mixed");
  assert Changes.describe(old,old,old,2).contains("Both");
  System.out.println("Six update checks passed");
 }
}
