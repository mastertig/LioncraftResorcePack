package dev.mastertig.tigerpack;

import java.io.IOException;
import java.io.StringReader;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.Properties;
import java.util.regex.Pattern;

record ReleasePack(String url, String sha1) {
    static final URI MANIFEST = URI.create(
        "https://github.com/mastertig/LioncraftResorcePack/releases/latest/download/pack.properties"
    );
    static final int MAX_BYTES = 4096;
    private static final Pattern PACK_URL = Pattern.compile(
        "https://github\\.com/(?i:mastertig/LioncraftResorcePack)/releases/download/pack-[0-9a-f]{40}/tiger-resource-pack\\.zip"
    );
    private static final Pattern SHA1 = Pattern.compile("[0-9a-f]{40}");

    static ReleasePack parse(byte[] data) throws IOException {
        if (data.length > MAX_BYTES) {
            throw new IOException("Pack manifest is too large");
        }
        var values = new Properties();
        values.load(new StringReader(new String(data, StandardCharsets.US_ASCII)));
        String url = values.getProperty("url", "");
        String sha1 = values.getProperty("sha1", "");
        if (!PACK_URL.matcher(url).matches() || !SHA1.matcher(sha1).matches()) {
            throw new IOException("Invalid GitHub release ZIP URL or SHA-1");
        }
        return new ReleasePack(url, sha1);
    }
}
