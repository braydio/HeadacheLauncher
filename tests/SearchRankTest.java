import com.custodian.field.SearchRank;
public class SearchRankTest {
 static int s(String q,String a){return SearchRank.score(q,a,"");}
 static void check(boolean b,String msg){if(!b)throw new AssertionError(msg);}
 public static void main(String[] a){
 check(s("chr","Chrome")>s("chr","Calendar"),"prefix");
 check(SearchRank.finalist("chr",s("chr","Chrome"),-1),"unique prefix");
 check(!SearchRank.finalist("ca",s("ca","Calendar"),s("ca","Camera")),"ambiguity");
 check(!SearchRank.finalist("cal",s("cal","Calendar"),s("cal","Calculator")),"two prefixes");
 check(SearchRank.finalist("calen",s("calen","Calendar"),s("calen","Calculator")),"unique longer prefix");
 check(SearchRank.finalist("chorme",s("chorme","Chrome"),-1),"transposition");
 check(!SearchRank.finalist("c",s("c","Chrome"),-1),"one letter");
 check(!SearchRank.finalist("gm",s("gm","Gmail"),-1),"weak subsequence");
 check(s("cafe","Café")==120,"accent");
 check(!SearchRank.finalist("maps",120,120),"duplicate label");
 check(s("xyz","Chrome")==-1,"no match");
 check(s("ytm","YouTube Music")>=0,"subsequence");
 check(!SearchRank.finalist("ytm",s("ytm","YouTube Music"),-1),"weak fuzzy not automatic");
 System.out.println("SearchRank: 13 substantive assertions passed");
 }
}
