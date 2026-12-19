package com.mycompany.FoodDeliveryDashboard.infrastructure.notifications;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.nio.file.Files;
import java.security.KeyStore;
import java.security.cert.X509Certificate;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for {@link SmtpOrderEmailNotifier}. A tiny fake SMTP server runs on localhost,
 * so no real e-mail is sent. Settings are passed as Java system properties.
 */
class SmtpOrderEmailNotifierTest {

    private final SmtpOrderEmailNotifier notifier = new SmtpOrderEmailNotifier();
    private ServerSocket server;
    private final List<String> received = Collections.synchronizedList(new ArrayList<String>());

    @AfterEach
    void tearDown() throws IOException {
        for (String key : new String[]{"ORDER_SMTP_HOST", "ORDER_SMTP_USERNAME", "ORDER_SMTP_PASSWORD",
                "ORDER_SMTP_FROM", "ORDER_SMTP_PORT"}) {
            System.clearProperty(key);
        }
        if (server != null) {
            server.close();
        }
    }

    private void configure(String port) {
        System.setProperty("ORDER_SMTP_HOST", "127.0.0.1");
        System.setProperty("ORDER_SMTP_USERNAME", "shop@food.com");
        System.setProperty("ORDER_SMTP_PASSWORD", "secret");
        if (port != null) {
            System.setProperty("ORDER_SMTP_PORT", port);
        }
    }

    /** Starts a fake SMTP server that sends the given lines, one answer per client command. */
    private int startServer(String greeting, String... answers) throws IOException {
        server = new ServerSocket(0);
        Thread thread = new Thread(() -> {
            try (Socket client = server.accept();
                 BufferedReader in = new BufferedReader(new InputStreamReader(client.getInputStream(),
                         StandardCharsets.UTF_8));
                 PrintWriter out = new PrintWriter(client.getOutputStream(), true)) {
                if (greeting != null) {
                    out.print(greeting + "\r\n");
                    out.flush();
                }
                for (String answer : answers) {
                    String command = in.readLine();
                    if (command == null) {
                        return;
                    }
                    received.add(command);
                    if (answer != null) {
                        out.print(answer + "\r\n");
                        out.flush();
                    }
                }
            } catch (IOException ignored) {
                // test finished
            }
        });
        thread.setDaemon(true);
        thread.start();
        return server.getLocalPort();
    }

    @Test
    void missingConfigurationIsReported() {
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> notifier.sendStatusChangedEmail("c@mail.com", 1, "Pending", "Approved", "Nablus", null));
        assertTrue(ex.getMessage().contains("ORDER_SMTP_HOST"));
    }

    @Test
    void invalidPortIsReported() {
        configure("abc");

        assertThrows(IllegalStateException.class,
                () -> notifier.sendStatusChangedEmail("c@mail.com", 1, "Pending", "Approved", "Nablus", null));
    }

    @Test
    void emptyRecipientIsRejected() {
        configure("2525");

        assertThrows(IllegalStateException.class,
                () -> notifier.sendStatusChangedEmail(" ", 1, "Pending", "Cancelled", null, ""));
        assertThrows(IllegalStateException.class,
                () -> notifier.sendStatusChangedEmail(null, 1, "Approved", "Out For Delivery", " ", null));
    }

    @Test
    void serverThatRejectsStartTlsCausesError() throws Exception {
        int port = startServer("220 fake smtp ready", "250-hello\r\n250 STARTTLS", "454 TLS not available");
        configure(String.valueOf(port));
        System.setProperty("ORDER_SMTP_FROM", "orders@food.com");

        IOException ex = assertThrows(IOException.class, () -> notifier.sendStatusChangedEmail(
                "c@mail.com", 7, "Out For Delivery", "Completed", "Nablus", "تم التوصيل"));

        assertTrue(ex.getMessage().contains("STARTTLS"));
        assertTrue(received.contains("EHLO localhost"));
    }

    @Test
    void badGreetingIsReported() throws Exception {
        int port = startServer("hello there");
        configure(String.valueOf(port));

        IOException ex = assertThrows(IOException.class, () -> notifier.sendStatusChangedEmail(
                "c@mail.com", 2, "Pending", "Cancelled", "Nablus", null));
        assertTrue(ex.getMessage().contains("SMTP greeting"));
    }

    @Test
    void closedConnectionIsReported() throws Exception {
        int port = startServer(null);
        configure(String.valueOf(port));

        IOException ex = assertThrows(IOException.class, () -> notifier.sendStatusChangedEmail(
                "c@mail.com", 3, "Cancelled", "Approved", "Nablus", null));
        assertTrue(ex.getMessage().contains("closed the connection"));
    }

    @Test
    void everyStatusMessageIsBuiltBeforeSending() throws Exception {
        String[][] changes = {
            {"Pending", "Approved"}, {"Pending", "Cancelled"}, {"Approved", "Out For Delivery"},
            {"Out For Delivery", "Completed"}, {"Approved", "Cancelled"}, {"Cancelled", "Approved"},
            {"Pending", "Something"}
        };
        for (String[] change : changes) {
            int port = startServer("x");
            configure(String.valueOf(port));
            assertThrows(IOException.class, () -> notifier.sendStatusChangedEmail(
                    "c@mail.com", 4, change[0], change[1], "Nablus", null));
            server.close();
        }
    }

    @Test
    void defaultPortIsUsedWhenNoneIsConfigured() {
        configure(null);
        System.setProperty("ORDER_SMTP_HOST", "invalid.host.for.tests.invalid");

        assertThrows(Exception.class, () -> notifier.sendStatusChangedEmail(
                "c@mail.com", 5, "Pending", "Approved", "Nablus", null));
    }

    // ------------------------------------------------------------ full send over STARTTLS

    private static final char[] STORE_PASSWORD = "changeit".toCharArray();

    /** Creates a throw-away self-signed certificate for the fake SMTP server (uses the JDK keytool). */
    private static SSLContext serverTlsContext() throws Exception {
        File dir = Files.createTempDirectory("smtp-tls").toFile();
        File store = new File(dir, "server.p12");
        String keytool = System.getProperty("java.home") + File.separator + "bin" + File.separator + "keytool";
        Process process = new ProcessBuilder(keytool, "-genkeypair", "-alias", "smtp", "-keyalg", "RSA",
                "-keysize", "2048", "-dname", "CN=localhost", "-validity", "2", "-storetype", "PKCS12",
                "-keystore", store.getAbsolutePath(), "-storepass", "changeit", "-keypass", "changeit")
                .redirectErrorStream(true).start();
        process.getInputStream().readAllBytes();
        if (process.waitFor() != 0) {
            throw new IllegalStateException("keytool failed");
        }
        KeyStore keyStore = KeyStore.getInstance("PKCS12");
        try (InputStream in = new FileInputStream(store)) {
            keyStore.load(in, STORE_PASSWORD);
        }
        KeyManagerFactory kmf = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());
        kmf.init(keyStore, STORE_PASSWORD);
        SSLContext context = SSLContext.getInstance("TLS");
        context.init(kmf.getKeyManagers(), null, null);
        return context;
    }

    /** Client side for the test only: trusts the fake server's self-signed certificate. */
    private static SSLContext trustAllContext() throws Exception {
        TrustManager trustAll = new X509TrustManager() {
            @Override public void checkClientTrusted(X509Certificate[] chain, String authType) { }
            @Override public void checkServerTrusted(X509Certificate[] chain, String authType) { }
            @Override public X509Certificate[] getAcceptedIssuers() { return new X509Certificate[0]; }
        };
        SSLContext context = SSLContext.getInstance("TLS");
        context.init(null, new TrustManager[]{trustAll}, null);
        return context;
    }

    /**
     * Fake SMTP server: plain greeting, STARTTLS, then the whole conversation over TLS.
     * {@code authAnswer} lets a test reject the login.
     */
    private int startTlsServer(SSLContext tls, String authAnswer) throws IOException {
        server = new ServerSocket(0);
        Thread thread = new Thread(() -> {
            try (Socket plain = server.accept()) {
                BufferedReader in = new BufferedReader(new InputStreamReader(plain.getInputStream(),
                        StandardCharsets.UTF_8));
                PrintWriter out = new PrintWriter(plain.getOutputStream(), true);
                out.print("220 fake smtp ready\r\n");
                out.flush();
                received.add(in.readLine());
                out.print("250-hello\r\n250 STARTTLS\r\n");
                out.flush();
                received.add(in.readLine());
                out.print("220 go ahead\r\n");
                out.flush();
                try (SSLSocket secure = (SSLSocket) tls.getSocketFactory()
                        .createSocket(plain, null, plain.getPort(), true)) {
                    secure.setUseClientMode(false);
                    secure.startHandshake();
                    BufferedReader sin = new BufferedReader(new InputStreamReader(secure.getInputStream(),
                            StandardCharsets.UTF_8));
                    PrintWriter sout = new PrintWriter(secure.getOutputStream(), true);
                    String[] answers = {"250 hello again", "334 VXNlcm5hbWU6", "334 UGFzc3dvcmQ6", authAnswer,
                        "250 ok", "250 ok", "354 send data"};
                    for (String answer : answers) {
                        received.add(sin.readLine());
                        sout.print(answer + "\r\n");
                        sout.flush();
                    }
                    String line;
                    while ((line = sin.readLine()) != null && !".".equals(line)) {
                        received.add(line);
                    }
                    sout.print("250 queued\r\n");
                    sout.flush();
                    received.add(sin.readLine());
                    sout.print("221 bye\r\n");
                    sout.flush();
                }
            } catch (IOException ignored) {
                // test finished
            }
        });
        thread.setDaemon(true);
        thread.start();
        return server.getLocalPort();
    }

    @Test
    void sendsCompleteEmailOverStartTls() throws Exception {
        SSLContext serverTls = serverTlsContext();
        SSLContext previous = SSLContext.getDefault();
        SSLContext.setDefault(trustAllContext());
        try {
            int port = startTlsServer(serverTls, "235 authenticated");
            configure(String.valueOf(port));
            System.setProperty("ORDER_SMTP_FROM", "orders@food.com");

            notifier.sendStatusChangedEmail("customer@mail.com", 9, "Approved", "Out For Delivery",
                    "Rafidia, Nablus", null);

            assertTrue(received.contains("STARTTLS"));
            assertTrue(received.contains("AUTH LOGIN"));
            assertTrue(received.contains("MAIL FROM:<orders@food.com>"));
            assertTrue(received.contains("RCPT TO:<customer@mail.com>"));
            assertTrue(received.contains("Content-Type: text/plain; charset=UTF-8"));
            assertTrue(received.contains("QUIT"));
        } finally {
            SSLContext.setDefault(previous);
        }
    }

    @Test
    void rejectedLoginIsReported() throws Exception {
        SSLContext serverTls = serverTlsContext();
        SSLContext previous = SSLContext.getDefault();
        SSLContext.setDefault(trustAllContext());
        try {
            int port = startTlsServer(serverTls, "535 authentication failed");
            configure(String.valueOf(port));

            IOException ex = assertThrows(IOException.class, () -> notifier.sendStatusChangedEmail(
                    "customer@mail.com", 10, "Pending", "Approved", "Nablus", null));
            assertTrue(ex.getMessage().contains("535"));
        } finally {
            SSLContext.setDefault(previous);
        }
    }

    @Test
    void failedTlsHandshakeIsReported() throws Exception {
        int port = startServer("220 ready", "250 hello", "220 go ahead", "this is not TLS");
        configure(String.valueOf(port));

        assertThrows(IOException.class, () -> notifier.sendStatusChangedEmail(
                "customer@mail.com", 11, "Pending", "Approved", "Nablus", null));
    }
}
