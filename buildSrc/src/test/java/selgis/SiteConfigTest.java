package selgis;

import org.junit.Test;

import static org.junit.Assert.*;

public class SiteConfigTest {
    @Test public void launchHostIsEnough() throws Exception {
        var site = SiteConfig.parse("name = Göteborg\nurl = https://NEWS.example.org:443/read?q=a&n=2#top");
        assertEquals("Göteborg", site.name());
        assertEquals("https://NEWS.example.org:443/read?q=a&n=2#top", site.url());
        assertEquals("news.example.org", site.allowedHosts());
        assertEquals("letter", site.icon());
    }

    @Test public void subdomainsFollowTheSite() throws Exception {
        var site = SiteConfig.parse("name = News\nurl = https://news.org\nsubdomains = WWW, m, www");
        assertEquals("news.org,www.news.org,m.news.org", site.allowedHosts());
    }

    @Test public void rejectsInvalidLaunchUrls() {
        for (String url : new String[] {"", "http://news.org", "https://news.org:123", "https://user@news.org",
                "https://news.org:", "https://news.org.", "https:///empty", "https://example.org/a b"}) {
            assertThrows(url, IllegalArgumentException.class, () -> SiteConfig.parse("name = News\nurl = " + url));
        }
    }

    @Test public void cannotAddAnotherSiteOrAWildcard() {
        for (String value : new String[] {"other.org", "*", "https://host", "a, , b", "-test", "www/"}) {
            assertThrows(value, IllegalArgumentException.class, () ->
                    SiteConfig.parse("name = News\nurl = https://news.org\nsubdomains = " + value));
        }
    }

    @Test public void installsPerHostUnlessExplicitlyPinned() throws Exception {
        var site = SiteConfig.parse("name = News\nurl = https://a-b.org");
        var renamed = SiteConfig.parse("name = Read\nurl = https://a-b.org/today");
        var other = SiteConfig.parse("name = News\nurl = https://a.b.org");
        assertEquals(site.applicationId(), renamed.applicationId());
        assertNotEquals(site.applicationId(), other.applicationId());
        var pinned = SiteConfig.parse("name = News\nurl = https://news.org\napplicationId = com.example.selgis\nicon = my logo.png");
        assertEquals("com.example.selgis", pinned.applicationId());
        assertEquals("my logo.png", pinned.icon());
    }

    @Test public void flagsTyposAndMissingNames() {
        for (String config : new String[] {"", "name =  ", "name = News\nicons = favicon",
                "name = News\napplicationId = 123.invalid"}) {
            assertThrows(IllegalArgumentException.class, () -> SiteConfig.parse("url = https://news.org\n" + config));
        }
    }
}
