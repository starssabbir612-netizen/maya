package com.maya.app;

import java.io.*;
import java.security.MessageDigest;
import java.util.*;
import javax.net.ssl.*;

class EdgeTts {
    static final String TOKEN = "6A5AA1D4EAFF4E9FB37E23D68491D6F4";
    static final String VOICE = "bn-BD-NabanitaNeural";

    static String sha256Hex(String s) throws Exception {
        byte[] h = MessageDigest.getInstance("SHA-256").digest(s.getBytes("US-ASCII"));
        StringBuilder sb = new StringBuilder();
        for (byte b : h) sb.append(String.format("%02X", b));
        return sb.toString();
    }

    static String esc(String t) {
        return t.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    static void send(OutputStream out, String msg) throws IOException {
        byte[] p = msg.getBytes("UTF-8");
        ByteArrayOutputStream f = new ByteArrayOutputStream();
        f.write(0x81);
        if (p.length < 126) {
            f.write(0x80 | p.length);
        } else {
            f.write(0x80 | 126);
            f.write(p.length >> 8);
            f.write(p.length & 0xFF);
        }
        byte[] m = new byte[4];
        new Random().nextBytes(m);
        f.write(m);
        for (int i = 0; i < p.length; i++) f.write(p[i] ^ m[i % 4]);
        out.write(f.toByteArray());
        out.flush();
    }

    static void readFully(InputStream in, byte[] b) throws IOException {
        int o = 0;
        while (o < b.length) {
            int n = in.read(b, o, b.length - o);
            if (n < 0) throw new IOException("closed");
            o += n;
        }
    }

    static byte[] synth(String text) throws Exception {
        long t = System.currentTimeMillis() / 1000L + 11644473600L;
        t -= t % 300;
        t *= 10000000L;
        String gec = sha256Hex(t + TOKEN);
        String conn = UUID.randomUUID().toString().replace("-", "");
        String muid = UUID.randomUUID().toString().replace("-", "").toUpperCase();
        String path = "/consumer/speech/synthesize/readaloud/edge/v1?TrustedClientToken=" + TOKEN
                + "&ConnectionId=" + conn + "&Sec-MS-GEC=" + gec
                + "&Sec-MS-GEC-Version=1-143.0.3650.75";
        SSLSocket s = (SSLSocket) SSLSocketFactory.getDefault().createSocket("speech.platform.bing.com", 443);
        s.setSoTimeout(15000);
        try {
            OutputStream out = s.getOutputStream();
            InputStream in = new BufferedInputStream(s.getInputStream());
            byte[] kb = new byte[16];
            new Random().nextBytes(kb);
            String key = android.util.Base64.encodeToString(kb, android.util.Base64.NO_WRAP);
            String req = "GET " + path + " HTTP/1.1\r\n"
                    + "Host: speech.platform.bing.com\r\n"
                    + "Upgrade: websocket\r\nConnection: Upgrade\r\n"
                    + "Sec-WebSocket-Key: " + key + "\r\nSec-WebSocket-Version: 13\r\n"
                    + "Origin: chrome-extension://jdiccldimpdaibmpdkjnbmckianbfold\r\n"
                    + "Pragma: no-cache\r\nCache-Control: no-cache\r\n"
                    + "Accept-Encoding: identity\r\n"
                    + "Cookie: muid=" + muid + ";\r\n"
                    + "User-Agent: Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36 Edg/143.0.0.0\r\n\r\n";
            out.write(req.getBytes("US-ASCII"));
            out.flush();
            StringBuilder hd = new StringBuilder();
            while (!hd.toString().endsWith("\r\n\r\n")) {
                int c = in.read();
                if (c < 0) throw new IOException("no handshake");
                hd.append((char) c);
            }
            if (!hd.toString().startsWith("HTTP/1.1 101")) throw new IOException("edge tts " + hd.substring(0, Math.min(20, hd.length())));
            String ts = new Date().toString();
            send(out, "X-Timestamp:" + ts + "\r\nContent-Type:application/json; charset=utf-8\r\nPath:speech.config\r\n\r\n"
                    + "{\"context\":{\"synthesis\":{\"audio\":{\"metadataoptions\":{\"sentenceBoundaryEnabled\":\"false\",\"wordBoundaryEnabled\":\"false\"},\"outputFormat\":\"audio-24khz-48kbitrate-mono-mp3\"}}}}");
            String ssml = "<speak version='1.0' xmlns='http://www.w3.org/2001/10/synthesis' xml:lang='bn-BD'><voice name='" + VOICE + "'>" + esc(text) + "</voice></speak>";
            send(out, "X-RequestId:" + conn + "\r\nContent-Type:application/ssml+xml\r\nX-Timestamp:" + ts + "Z\r\nPath:ssml\r\n\r\n" + ssml);
            ByteArrayOutputStream audio = new ByteArrayOutputStream();
            while (true) {
                int b0 = in.read();
                int b1 = in.read();
                if (b0 < 0 || b1 < 0) break;
                int op = b0 & 0x0F;
                long len = b1 & 0x7F;
                if (len == 126) {
                    len = (in.read() << 8) | in.read();
                } else if (len == 127) {
                    len = 0;
                    for (int i = 0; i < 8; i++) len = (len << 8) | in.read();
                }
                byte[] pl = new byte[(int) len];
                readFully(in, pl);
                if (op == 8) break;
                if (op == 1) {
                    if (new String(pl, "UTF-8").contains("Path:turn.end")) break;
                } else if (op == 2 && pl.length > 2) {
                    int hl = ((pl[0] & 0xFF) << 8) | (pl[1] & 0xFF);
                    if (2 + hl <= pl.length && new String(pl, 2, hl, "UTF-8").contains("Path:audio")) {
                        audio.write(pl, 2 + hl, pl.length - 2 - hl);
                    }
                }
            }
            if (audio.size() == 0) throw new IOException("edge tts empty");
            return audio.toByteArray();
        } finally {
            try { s.close(); } catch (Exception ignored) {}
        }
    }
}
