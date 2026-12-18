package com.custodian.field;
public class WeatherLogicTest {
    static int n;
    static void check(boolean b){n++;if(!b)throw new AssertionError("weather assertion "+n);}
    public static void main(String[] args){
        check(WeatherLogic.valid(35,-79));check(!WeatherLogic.valid(91,0));check(!WeatherLogic.valid(Double.NaN,0));
        check(WeatherLogic.fresh(1000,999));check(!WeatherLogic.fresh(1000,1001));check(!WeatherLogic.fresh(WeatherLogic.MAX_AGE+2,1));
        check(WeatherLogic.mode(-1)==2);check(WeatherLogic.mode(3)==0);check(WeatherLogic.celsius(32)==0);check(WeatherLogic.celsius(212)==100);
        check(WeatherLogic.condition(0).equals("Clear"));check(WeatherLogic.condition(95).equals("Thunderstorms"));check(WeatherLogic.condition(-1).isEmpty());
        check(WeatherLogic.effect(0)==0);check(WeatherLogic.effect(45)==3);check(WeatherLogic.effect(63)==1);check(WeatherLogic.effect(85)==2);
        check(WeatherLogic.firstHour(new String[]{"2026-12-17T10:00","2026-12-17T11:00"},"2026-12-17T10:15")==0);
        check(WeatherLogic.firstHour(new String[]{"2026-12-17T23:00","2026-12-18T00:00"},"2026-12-18T00:15")==1);
        check(WeatherLogic.firstHour(new String[]{"2026-12-17T10:00"},"2026-12-18T00:15")==1);
        System.out.println(n+" weather assertions passed");
    }
}
