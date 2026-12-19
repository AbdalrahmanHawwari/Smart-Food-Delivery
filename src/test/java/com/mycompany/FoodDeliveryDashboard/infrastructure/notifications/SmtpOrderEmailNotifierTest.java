package com.mycompany.FoodDeliveryDashboard.infrastructure.notifications;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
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
}
