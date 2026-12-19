package com.mycompany.FoodDeliveryDashboard.testsupport;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLConnection;
import java.net.URLStreamHandler;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;

/**
 * Replaces real HTTP/HTTPS calls with canned answers, so the map services
 * (OpenStreetMap, SerpApi, Google Maps) can be tested without internet access
 * and without API keys.
 *
 * <p>Usage: {@code FakeHttp.respond(url -> FakeHttp.ok("{...}"))}. Every request URL
 * is recorded in {@link #requests()}.</p>
 */
public final class FakeHttp {

    /** A canned HTTP answer. */
    public static final class Response {
        final int code;
        final String body;

        Response(int code, String body) {
            this.code = code;
            this.body = body;
        }
    }

    private static volatile Function<String, Response> handler = url -> new Response(500, "{}");
    private static final List<String> REQUESTS = Collections.synchronizedList(new ArrayList<String>());
    private static boolean installed;

    private FakeHttp() {
    }

    /** Installs the fake handler (once per JVM) and sets how requests are answered. */
    public static synchronized void respond(Function<String, Response> newHandler) {
        if (!installed) {
            URL.setURLStreamHandlerFactory(protocol ->
                    "http".equals(protocol) || "https".equals(protocol) ? new Handler() : null);
            installed = true;
        }
        handler = newHandler;
        REQUESTS.clear();
    }

    public static Response ok(String body) {
        return new Response(200, body);
    }

    public static Response status(int code, String body) {
        return new Response(code, body);
    }

    /** URLs requested since the last {@link #respond} call. */
    public static List<String> requests() {
        synchronized (REQUESTS) {
            return new ArrayList<String>(REQUESTS);
        }
    }

    private static final class Handler extends URLStreamHandler {
        @Override
        protected URLConnection openConnection(URL url) {
            return new FakeConnection(url);
        }
    }

    private static final class FakeConnection extends HttpURLConnection {
        private Response response;
        private final ByteArrayOutputStream sent = new ByteArrayOutputStream();

        FakeConnection(URL url) {
            super(url);
        }

        private Response response() {
            if (response == null) {
                REQUESTS.add(url.toString());
                response = handler.apply(url.toString());
            }
            return response;
        }

        @Override
        public void connect() {
            connected = true;
        }

        @Override
        public void disconnect() {
            connected = false;
        }

        @Override
        public boolean usingProxy() {
            return false;
        }

        @Override
        public int getResponseCode() {
            return response().code;
        }

        @Override
        public InputStream getInputStream() {
            return stream();
        }

        @Override
        public InputStream getErrorStream() {
            Response r = response();
            return r.body == null ? null : stream();
        }

        private InputStream stream() {
            Response r = response();
            return new ByteArrayInputStream((r.body == null ? "" : r.body).getBytes(StandardCharsets.UTF_8));
        }

        @Override
        public OutputStream getOutputStream() {
            return sent;
        }
    }
}
