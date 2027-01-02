package com.custodian.field;
public class IdentityPolicyTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 public static void main(String[] args){check(IdentityPolicy.allowed("favorites"));check(!IdentityPolicy.allowed("sshTarget"));check(!IdentityPolicy.allowed("companionAvatar"));check("long".equals(IdentityPolicy.type("instinct.spotify.last")));check("string".equals(IdentityPolicy.type("instinct.slot.0")));check(IdentityPolicy.accent(3,"manual",12)==3);check(IdentityPolicy.accent(3,"day-night",12)==1);check(IdentityPolicy.compare("v2.3.10","2.3.8")>0);System.out.println("Identity policy passed");}
}
