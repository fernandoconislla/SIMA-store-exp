package com.sima.experiment;

import org.jsoup.Jsoup;
import org.jsoup.safety.Safelist;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Regression test for CVE-2022-36033 from jsoup's upstream advisory/fix.
 * Verifies the actual vulnerable vs patched behavior, not just Maven metadata.
 */
public class JsoupCve202236033Test {
    private static final String BASE_URI = "https://sima.example/";

    @Test
    public void concealedJavascriptProtocolDiffersBetweenVersions() {
        // Adapted from jsoup's upstream fix regression test.
        String html = "<a href=\"ja&Tab;va&Tab;script&colon;alert(1)\">Read the review</a>";
        Safelist safelist = Safelist.basic().preserveRelativeLinks(true);
        String cleaned = Jsoup.clean(html, BASE_URI, safelist);
        boolean dangerousHrefSurvives = Jsoup.parseBodyFragment(cleaned)
                .selectFirst("a").hasAttr("href");

        String version = System.getProperty("jsoupVersion");
        System.out.println("CVE-2022-36033 jsoup=" + version
                + " dangerousHrefSurvives=" + dangerousHrefSurvives
                + " cleaned=" + cleaned);

        if ("1.14.3".equals(version)) {
            assertTrue("Expected the vulnerable sanitizer to retain the crafted href",
                    dangerousHrefSurvives);
        } else if ("1.15.3".equals(version)) {
            assertFalse("Expected patched jsoup to drop the crafted href",
                    dangerousHrefSurvives);
        } else {
            fail("Unexpected version in this controlled experiment: " + version);
        }
    }

    @Test
    public void normalHttpsLinkIsPreservedInBothVersions() {
        String html = "<a href=\"https://sima.example/review/1\">Read the review</a>";
        String cleaned = Jsoup.clean(html, BASE_URI,
                Safelist.basic().preserveRelativeLinks(true));
        assertEquals("https://sima.example/review/1",
                Jsoup.parseBodyFragment(cleaned).selectFirst("a").attr("href"));
    }
}
