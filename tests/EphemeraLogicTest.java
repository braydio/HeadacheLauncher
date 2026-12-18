package com.custodian.field;
public class EphemeraLogicTest {
 static int n;static void check(boolean ok){n++;if(!ok)throw new AssertionError("ephemera "+n);}
 public static void main(String[] args){
  check(EphemeraLogic.days(0)==0);check(EphemeraLogic.days(7)==7);check(EphemeraLogic.days(-1)==0);check(EphemeraLogic.days(8)==0);
  check(EphemeraLogic.expired(7*EphemeraLogic.DAY+1,1,7));check(!EphemeraLogic.expired(7*EphemeraLogic.DAY,1,7));check(!EphemeraLogic.expired(99,1,0));check(!EphemeraLogic.expired(1,99,1));
  check(EphemeraLogic.category("Pictures/Screenshots/",false).equals("Screenshots"));
  check(EphemeraLogic.category("Movies/Screen recordings/",true).equals("Screen recordings"));
  check(EphemeraLogic.category("DCIM/Camera/",false).isEmpty());check(EphemeraLogic.category("Pictures/Screenshots backup/",false).isEmpty());
  check(EphemeraLogic.mediaUri("content://media/external/images/media/42"));check(!EphemeraLogic.mediaUri("content://evil/external/images/media/42"));
  check(EphemeraLogic.verified(0,0,"HEADACHE_OK abc\n","abc"));check(!EphemeraLogic.verified(1,0,"HEADACHE_OK abc","abc"));check(!EphemeraLogic.verified(0,1,"HEADACHE_OK abc","abc"));check(!EphemeraLogic.verified(0,0,"HEADACHE_OK def","abc"));
  check(EphemeraLogic.ownedName("01234567-1234-1234-1234-0123456789ab.jpg"));check(!EphemeraLogic.ownedName("../secret.jpg"));check(EphemeraLogic.ext("video/mp4").equals("mp4"));
  check(ReactiveLogic.command("cleanup").equals("ephemera"));check(ReactiveLogic.command("scratch camera").equals("scratch"));check(ReactiveLogic.command("update launcher").equals("updateLauncher"));
  System.out.println(n+" Ephemera assertions passed");
 }
}
