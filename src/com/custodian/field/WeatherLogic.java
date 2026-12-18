package com.custodian.field;

final class WeatherLogic {
    static final long REFRESH=30*60_000L, MAX_AGE=2*60*60_000L, RETRY=5*60_000L;
    static boolean fresh(long now,long fetched){return fetched>0&&now>=fetched&&now-fetched<=MAX_AGE;}
    static boolean valid(double lat,double lon){return Double.isFinite(lat)&&Double.isFinite(lon)&&Math.abs(lat)<=90&&Math.abs(lon)<=180;}
    static int mode(int m){return Math.floorMod(m,3);}
    static String condition(int code){
        switch(code){
            case 0:return "Clear";case 1:return "Mostly clear";case 2:return "Partly cloudy";case 3:return "Overcast";
            case 45:case 48:return "Fog";case 51:case 53:case 55:case 56:case 57:return "Drizzle";
            case 61:case 63:case 65:case 66:case 67:return "Rain";case 71:case 73:case 75:case 77:return "Snow";
            case 80:case 81:case 82:return "Showers";case 85:case 86:return "Snow showers";
            case 95:case 96:case 99:return "Thunderstorms";default:return "";
        }
    }
    static int effect(int code){if(code==45||code==48)return 3;if(code==71||code==73||code==75||code==77||code==85||code==86)return 2;if(code>=51&&code<=67||code>=80&&code<=82||code>=95&&code<=99)return 1;return 0;}
    static int firstHour(String[] hours,String current){if(current==null||current.length()<13)return 0;String hour=current.substring(0,13);for(int i=0;i<hours.length;i++)if(hours[i].compareTo(hour)>=0)return i;return hours.length;}
    static int celsius(int fahrenheit){return Math.round((fahrenheit-32)*5f/9f);}
}
