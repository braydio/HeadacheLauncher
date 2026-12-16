package com.custodian.field;
public final class ReactiveLogicTest {
 static int count;static void check(boolean ok){count++;if(!ok)throw new AssertionError(count);}
 public static void main(String[] args){check(ReactiveLogic.percent(-1)==0);check(ReactiveLogic.percent(105)==100);check(ReactiveLogic.drag(50,120,240)==100);check(ReactiveLogic.drag(50,-120,240)==0);check(ReactiveLogic.drag(50,24,240)==60);check(ReactiveLogic.target("user@archdesk"));check(ReactiveLogic.target("user@192.168.0.2"));check(!ReactiveLogic.target("-x@host"));check(!ReactiveLogic.target("u@host;cmd"));check(!ReactiveLogic.target("user@host -o x"));check(!ReactiveLogic.target(""));check(ReactiveLogic.command(" SSH ").equals("ssh"));check(ReactiveLogic.command("ssh host").isEmpty());check(ReactiveLogic.command("spotify").isEmpty());System.out.println(count+" reactive assertions passed");}
}
