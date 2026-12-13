package com.custodian.field;
import java.text.Normalizer;
import java.util.*;
/** Pure deterministic ranking; no Android dependencies. */
public final class SearchRank {
    public static String normalize(String s) {
        return Normalizer.normalize(s == null ? "" : s, Normalizer.Form.NFD)
            .replaceAll("\\p{M}+", "").toLowerCase(Locale.ROOT).replaceAll("[^\\p{L}\\p{N}]+", " ").trim();
    }
    static String compact(String s) { return s.replace(" ", ""); }
    static int edit(String a, String b) {
        int[][] d = new int[a.length()+1][b.length()+1];
        for(int i=0;i<=a.length();i++)d[i][0]=i;
        for(int j=0;j<=b.length();j++)d[0][j]=j;
        for(int i=1;i<=a.length();i++)for(int j=1;j<=b.length();j++) {
            d[i][j]=Math.min(Math.min(d[i-1][j]+1,d[i][j-1]+1),d[i-1][j-1]+(a.charAt(i-1)==b.charAt(j-1)?0:1));
            if(i>1&&j>1&&a.charAt(i-1)==b.charAt(j-2)&&a.charAt(i-2)==b.charAt(j-1))d[i][j]=Math.min(d[i][j],d[i-2][j-2]+1);
        } return d[a.length()][b.length()];
    }
    public static int score(String query,String label,String pkg) {
        String q=compact(normalize(query)), n=normalize(label), s=compact(n);
        if(q.isEmpty())return 0;
        if(q.equals(s))return 120;
        if(s.startsWith(q))return 108;
        for(String w:n.split(" "))if(w.startsWith(q))return 98;
        if(s.contains(q))return 88;
        StringBuilder acronym=new StringBuilder();for(String w:n.split(" "))if(!w.isEmpty())acronym.append(w.charAt(0));
        if(q.length()>=2&&acronym.toString().startsWith(q))return 92;
        if(q.length()>=4){int limit=q.length()>=7?2:1;int best=edit(q,s);for(String w:n.split(" ")) {best=Math.min(best,edit(q,w));if(w.length()>=q.length())best=Math.min(best,edit(q,w.substring(0,q.length())));} if(best<=limit)return 100-10*best;}
        int j=0;for(int i=0;i<s.length()&&j<q.length();i++)if(s.charAt(i)==q.charAt(j))j++;
        if(j==q.length()&&q.length()>=2)return 65+Math.min(8,q.length());
        if(q.length()>=3&&compact(normalize(pkg)).contains(q))return 52;
        return -1;
    }
    /** A finalist must beat the runner-up decisively; weak subsequences never auto-launch. */
    public static boolean finalist(String query,int best,int runnerUp) {
        int len=compact(normalize(query)).length();
        return len>=2 && best>=0 && (best==120 || (len>=3&&best>=98) || (len>=4&&best>=90)) && (runnerUp<0 || best-runnerUp>=14);
    }
    private SearchRank(){}
}
