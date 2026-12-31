package com.custodian.field;
import java.util.Locale;
final class InstinctUtility {
    static String result(String raw){
        String s=raw.trim().toLowerCase(Locale.ROOT);
        try{
            java.util.regex.Matcher m=java.util.regex.Pattern.compile("=?\\s*(-?\\d+(?:\\.\\d+)?)\\s*([+*/-])\\s*(-?\\d+(?:\\.\\d+)?)").matcher(s);
            if(m.matches()){double a=Double.parseDouble(m.group(1)),b=Double.parseDouble(m.group(3));double v;switch(m.group(2)){case "+":v=a+b;break;case "-":v=a-b;break;case "*":v=a*b;break;default:if(b==0)return "Undefined";v=a/b;}return format(v);}
            m=java.util.regex.Pattern.compile("(-?\\d+(?:\\.\\d+)?)\\s*(km|mi|kg|lb|cm|in|c|f)\\s+(?:to|in)\\s+(km|mi|kg|lb|cm|in|c|f)").matcher(s);
            if(m.matches()){double v=Double.parseDouble(m.group(1));String pair=m.group(2)+":"+m.group(3);switch(pair){case "km:mi":v/=1.609344;break;case "mi:km":v*=1.609344;break;case "kg:lb":v/=0.45359237;break;case "lb:kg":v*=0.45359237;break;case "cm:in":v/=2.54;break;case "in:cm":v*=2.54;break;case "c:f":v=v*9/5+32;break;case "f:c":v=(v-32)*5/9;break;default:return null;}return format(v)+" "+m.group(3);}
        }catch(RuntimeException ignored){}return null;
    }
    static String format(double v){return Double.isFinite(v)?java.math.BigDecimal.valueOf(v).round(new java.math.MathContext(10)).stripTrailingZeros().toPlainString():"Undefined";}
    static int timer(String raw){java.util.regex.Matcher m=java.util.regex.Pattern.compile("timer\\s+(\\d{1,5})\\s*(s|m|h|sec|min|hr)?").matcher(raw.trim().toLowerCase(Locale.ROOT));if(!m.matches())return 0;long n=Long.parseLong(m.group(1));String u=m.group(2);n*=u==null||u.startsWith("m")?60:u.startsWith("h")?3600:1;return n>0&&n<=86400?(int)n:0;}
}
