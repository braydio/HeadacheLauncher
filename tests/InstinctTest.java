package com.custodian.field;
import java.util.*;
public class InstinctTest {
 static void check(boolean ok){if(!ok)throw new AssertionError();}
 public static void main(String[] args){
  Map<String,Long> scores=new HashMap<>();scores.put("a",10L);scores.put("b",30L);
  check("a".equals(InstinctRank.choose(Arrays.asList("a","b"),scores,"a")));
  scores.put("b",40L);check("b".equals(InstinctRank.choose(Arrays.asList("a","b"),scores,"a")));
  check("b".equals(InstinctRank.choose(Arrays.asList("b"),scores,"a")));
  check(InstinctRank.score(3,1000,2,1000)>InstinctRank.score(1,1000,0,1000));
  check("42".equals(InstinctUtility.result("6*7")));check("Undefined".equals(InstinctUtility.result("1/0")));
  check("32 f".equals(InstinctUtility.result("0 c to f")));check(InstinctUtility.result("spotify")==null);
  check(InstinctUtility.timer("timer 5m")==300);check(InstinctUtility.timer("timer 99h")==0);
  System.out.println("Instinct tests passed");
 }
}
