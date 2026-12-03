package com.sima.experiment;
import org.junit.Test;
import org.jsoup.Jsoup;
import org.jsoup.safety.Safelist;
import static org.junit.Assert.*;
public class ParserTest { @Test public void preservesBenignReview() { assertEquals("Excellent game", Jsoup.parse(Jsoup.clean("<p><b>Excellent game</b></p>", Safelist.basic())).text()); } }
