package pl.flare.core;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Klient API bota Flare: pyta, którzy z podanych graczy używają launchera (do pokazania logo w nametagu). */
public final class FlareApi {
    private static final Pattern UUID = Pattern.compile("[0-9a-f]{32}");
    private final String base;
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(4)).build();

    public FlareApi(String base) { this.base = base == null ? "" : base.replaceAll("/+$", ""); }

    /** Tylko https albo localhost (testy). */
    public boolean valid() { return base.matches("https://[\\w.-]+(:\\d+)?") || base.matches("http://(localhost|127\\.0\\.0\\.1)(:\\d+)?"); }

    public Set<String> online(Collection<String> uuids) throws IOException, InterruptedException {
        Set<String> out = new LinkedHashSet<>();
        if (!valid() || uuids.isEmpty()) return out;
        StringBuilder body = new StringBuilder("{\"uuids\":[");
        int n = 0;
        for (String u : uuids) {
            if (!UUID.matcher(u).matches() || n >= 150) continue;
            if (n++ > 0) body.append(',');
            body.append('"').append(u).append('"');
        }
        body.append("]}");
        if (n == 0) return out;
        HttpRequest req = HttpRequest.newBuilder(URI.create(base + "/v1/online")).timeout(Duration.ofSeconds(5))
            .header("Content-Type", "application/json").POST(HttpRequest.BodyPublishers.ofString(body.toString())).build();
        HttpResponse<String> res = http.send(req, HttpResponse.BodyHandlers.ofString());
        if (res.statusCode() != 200) return out;
        String text = res.body();
        int i = text.indexOf("\"online\"");
        if (i < 0) return out;
        Matcher m = UUID.matcher(text.substring(i));
        while (m.find()) out.add(m.group());
        return out;
    }
}
