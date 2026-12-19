package selgis;

import java.io.IOException;
import java.io.StringReader;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Properties;
import java.util.Set;

public record SiteConfig(String name, String url, String host, String allowedHosts,
                         String icon, String applicationId) {
    public static SiteConfig parse(String text) throws IOException {
        var settings = new Properties();
        settings.load(new StringReader(text));
        var keys = Set.of("name", "url", "subdomains", "icon", "applicationId");
        for (String key : settings.stringPropertyNames()) {
            require(keys.contains(key), "unknown setting '" + key + "'");
        }

        String name = settings.getProperty("name", "").strip();
        require(!name.isEmpty() && name.chars().noneMatch(Character::isISOControl),
                "enter a single-line app name");

        URI url;
        try {
            url = new URI(settings.getProperty("url", "").strip());
        } catch (URISyntaxException ex) {
            throw new IllegalArgumentException("selgis.properties: invalid url", ex);
        }
        String host = url.getHost();
        require("https".equalsIgnoreCase(url.getScheme()) && host != null &&
                (host.equals(url.getRawAuthority()) || (host + ":443").equals(url.getRawAuthority())) &&
                host.length() <= 253 && host.matches("[a-zA-Z0-9.-]+") && !host.endsWith("."),
                "use an HTTPS url with a hostname, no credentials and no custom port");

        host = host.toLowerCase(Locale.ROOT);
        var hosts = new LinkedHashSet<String>();
        hosts.add(host);
        String prefixes = settings.getProperty("subdomains", "").strip();
        if (!prefixes.isEmpty()) {
            for (String entry : prefixes.split(",", -1)) {
                String prefix = entry.strip().toLowerCase(Locale.ROOT);
                String fullHost = prefix + "." + host;
                require(prefix.matches("[a-z0-9](?:[a-z0-9-]{0,61}[a-z0-9])?") && fullHost.length() <= 253,
                        "subdomains must be individual labels like www, m");
                hosts.add(fullHost);
            }
        }

        // Encode dots and hyphens differently so a-b.org and a.b.org install separately.
        String id = settings.getProperty("applicationId", "").strip();
        if (id.isEmpty()) {
            id = "com.example.selgis.site_" + host.replace("-", "__").replace('.', '_');
        }
        require(id.matches("[A-Za-z][A-Za-z0-9_]*(\\.[A-Za-z][A-Za-z0-9_]*)+") && id.length() <= 223,
                "set a valid Android applicationId with at least two dot-separated segments");

        String icon = settings.getProperty("icon", "letter").strip();
        return new SiteConfig(name, url.toASCIIString(), host, String.join(",", hosts),
                icon.isEmpty() ? "letter" : icon, id);
    }

    private static void require(boolean valid, String message) {
        if (!valid) throw new IllegalArgumentException("selgis.properties: " + message);
    }
}
