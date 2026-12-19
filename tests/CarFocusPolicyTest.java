package com.custodian.field;
public final class CarFocusPolicyTest {
 static int n;static void check(boolean b){n++;if(!b)throw new AssertionError("car focus "+n);}
 public static void main(String[] args){
  CarFocusPolicy p=new CarFocusPolicy();
  p.observe("car",false,true);check(!p.consume(true,true));
  p.observe("car",true,true);check(!p.consume(false,true));check(p.consume(true,true));
  for(int i=0;i<20;i++){p.observe("car",true,true);check(!p.consume(true,true));}
  p.observe("car",false,true);check(!p.consume(true,true));p.observe("car",true,true);check(p.consume(true,true));
  p.observe("other",true,true);check(!p.consume(true,false));check(!p.consume(true,true));
  p.observe("other",true,false);check(!p.consume(true,true));p.observe("other",true,true);check(p.consume(true,true));
  p.observe("other",false,true);p.observe("other",true,true);p.observe("other",false,true);check(!p.consume(true,true));
  System.out.println(n+" car-focus assertions passed");
 }
}
