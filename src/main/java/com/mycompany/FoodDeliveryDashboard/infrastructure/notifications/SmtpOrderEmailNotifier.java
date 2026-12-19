package com.mycompany.FoodDeliveryDashboard.infrastructure.notifications;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;

/**
 * SMTP sender implemented with JDK classes only (no extra Maven dependency).
 * Configuration is read from environment variables or JVM system properties.
 */
public class SmtpOrderEmailNotifier implements OrderEmailNotifier {

    private static final int TIMEOUT_MILLIS = 15000;

    @Override
    public void sendStatusChangedEmail(String recipientEmail, int orderId,
                                       String oldStatus, String newStatus,
                                       String location, String customerMessage) throws Exception {
        SmtpConfig config = SmtpConfig.load();
        String subject = "تحديث حالة الطلب رقم " + orderId;
        String body = buildArabicMessage(orderId, oldStatus, newStatus, location, customerMessage);
        send(config, recipientEmail, subject, body);
    }

    private String buildArabicMessage(int orderId, String oldStatus,
                                      String newStatus, String location,
                                      String customerMessage) {
        String action;
        if ("Pending".equalsIgnoreCase(oldStatus) && "Approved".equalsIgnoreCase(newStatus)) {
            action = "تم قبول طلبك، وتم تعيين سائق له.";
        } else if ("Pending".equalsIgnoreCase(oldStatus) && "Cancelled".equalsIgnoreCase(newStatus)) {
            action = "نعتذر، تم رفض طلبك.";
        } else if ("Approved".equalsIgnoreCase(oldStatus)
                && "Out For Delivery".equalsIgnoreCase(newStatus)) {
            action = "طلبك خرج الآن للتوصيل.";
        } else if ("Out For Delivery".equalsIgnoreCase(oldStatus)
                && "Completed".equalsIgnoreCase(newStatus)) {
            action = "تم تأكيد توصيل طلبك بنجاح.";
        } else if ("Cancelled".equalsIgnoreCase(newStatus)) {
            action = "تم إلغاء طلبك.";
        } else if ("Approved".equalsIgnoreCase(newStatus)) {
            action = "تمت إعادة تفعيل طلبك وتعيين سائق له.";
        } else {
            action = "تم تحديث حالة طلبك إلى: " + newStatus + ".";
        }

        if (customerMessage != null && !customerMessage.trim().isEmpty()) {
            action = customerMessage;
        }

        StringBuilder message = new StringBuilder();
        message.append("مرحباً،\n\n");
        message.append(action).append("\n\n");
        message.append("رقم الطلب: ").append(orderId).append("\n");
        message.append("الحالة السابقة: ").append(oldStatus).append("\n");
        message.append("الحالة الحالية: ").append(newStatus).append("\n");
        if (location != null && !location.trim().isEmpty()) {
            message.append("موقع التوصيل: ").append(location).append("\n");
        }
        message.append("\nشكراً لاستخدامك خدمتنا.");
        return message.toString();
    }

    private void send(SmtpConfig config, String recipient,
                      String subject, String body) throws Exception {
        if (recipient == null || recipient.trim().isEmpty()) {
            throw new IllegalStateException("The customer has no email address in public.customer.email.");
        }

        try (Socket plainSocket = new Socket()) {
            plainSocket.connect(new InetSocketAddress(config.host, config.port), TIMEOUT_MILLIS);
            plainSocket.setSoTimeout(TIMEOUT_MILLIS);

            if (config.implicitTls) {
                try (SSLSocket secureSocket = upgradeToTls(plainSocket, config.host, config.port)) {
                    BufferedReader reader = readerFor(secureSocket);
                    BufferedWriter writer = writerFor(secureSocket);
                    expect(readResponse(reader), 220, "SMTP greeting");
                    command(writer, reader, "EHLO localhost", 250);
                    deliver(config, recipient, subject, body, reader, writer);
                }
            } else {
                BufferedReader plainReader = readerFor(plainSocket);
                BufferedWriter plainWriter = writerFor(plainSocket);
                expect(readResponse(plainReader), 220, "SMTP greeting");
                command(plainWriter, plainReader, "EHLO localhost", 250);
                command(plainWriter, plainReader, "STARTTLS", 220);
                try (SSLSocket secureSocket = upgradeToTls(plainSocket, config.host, config.port)) {
                    BufferedReader reader = readerFor(secureSocket);
                    BufferedWriter writer = writerFor(secureSocket);
                    command(writer, reader, "EHLO localhost", 250);
                    deliver(config, recipient, subject, body, reader, writer);
                }
            }
        }
    }

    private BufferedReader readerFor(Socket socket) throws IOException {
        return new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
    }

    private BufferedWriter writerFor(Socket socket) throws IOException {
        return new BufferedWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8));
    }

    /** Authenticates and sends one message over an already secured SMTP connection. */
    private void deliver(SmtpConfig config, String recipient, String subject, String body,
                         BufferedReader reader, BufferedWriter writer) throws IOException {
        command(writer, reader, "AUTH LOGIN", 334);
        command(writer, reader, Base64.getEncoder().encodeToString(
                config.username.getBytes(StandardCharsets.UTF_8)), 334);
        command(writer, reader, Base64.getEncoder().encodeToString(
                config.password.getBytes(StandardCharsets.UTF_8)), 235);

        command(writer, reader, "MAIL FROM:<" + config.from + ">", 250);
        command(writer, reader, "RCPT TO:<" + recipient.trim() + ">", 250, 251);
        command(writer, reader, "DATA", 354);

        String encodedBody = Base64.getMimeEncoder(
                76, "\r\n".getBytes(StandardCharsets.US_ASCII))
                .encodeToString(body.getBytes(StandardCharsets.UTF_8));

        writer.write("From: <" + config.from + ">\r\n");
        writer.write("To: <" + recipient.trim() + ">\r\n");
        writer.write("Subject: =?UTF-8?B?" + Base64.getEncoder().encodeToString(
                subject.getBytes(StandardCharsets.UTF_8)) + "?=\r\n");
        writer.write("MIME-Version: 1.0\r\n");
        writer.write("Content-Type: text/plain; charset=UTF-8\r\n");
        writer.write("Content-Transfer-Encoding: base64\r\n");
        writer.write("\r\n");
        writer.write(encodedBody);
        writer.write("\r\n.\r\n");
        writer.flush();
        expect(readResponse(reader), 250, "message submission");
        command(writer, reader, "QUIT", 221);
    }

    private SSLSocket upgradeToTls(Socket socket, String host, int port) throws IOException {
        SSLSocketFactory factory = (SSLSocketFactory) SSLSocketFactory.getDefault();
        SSLSocket sslSocket = (SSLSocket) factory.createSocket(socket, host, port, true);
        try {
            sslSocket.setSoTimeout(TIMEOUT_MILLIS);
            sslSocket.startHandshake();
            return sslSocket;
        } catch (IOException ex) {
            sslSocket.close();
            throw ex;
        }
    }

    private void command(BufferedWriter writer, BufferedReader reader,
                         String command, int expectedCode) throws IOException {
        command(writer, reader, command, new int[]{expectedCode});
    }

    private void command(BufferedWriter writer, BufferedReader reader,
                         String command, int expectedCode1, int expectedCode2) throws IOException {
        command(writer, reader, command, new int[]{expectedCode1, expectedCode2});
    }

    private void command(BufferedWriter writer, BufferedReader reader,
                         String command, int[] expectedCodes) throws IOException {
        writer.write(command);
        writer.write("\r\n");
        writer.flush();
        expect(readResponse(reader), expectedCodes, command);
    }

    private String readResponse(BufferedReader reader) throws IOException {
        StringBuilder response = new StringBuilder();
        String line;
        do {
            line = reader.readLine();
            if (line == null) throw new IOException("SMTP server closed the connection unexpectedly.");
            if (response.length() > 0) response.append('\n');
            response.append(line);
        } while (line.length() >= 4 && line.charAt(3) == '-');
        return response.toString();
    }

    private void expect(String response, int expectedCode, String operation) throws IOException {
        expect(response, new int[]{expectedCode}, operation);
    }

    private void expect(String response, int[] expectedCodes, String operation) throws IOException {
        int actualCode = -1;
        if (response != null && response.length() >= 3) {
            try { actualCode = Integer.parseInt(response.substring(0, 3)); }
            catch (NumberFormatException ignored) { }
        }
        for (int expected : expectedCodes) {
            if (actualCode == expected) return;
        }
        throw new IOException("SMTP " + operation + " failed. Server response: " + response);
    }

    private static class SmtpConfig {
        private final String host;
        private final int port;
        private final String username;
        private final String password;
        private final String from;
        private final boolean implicitTls;

        private SmtpConfig(String host, int port, String username,
                           String password, String from, boolean implicitTls) {
            this.host = host;
            this.port = port;
            this.username = username;
            this.password = password;
            this.from = from;
            this.implicitTls = implicitTls;
        }

        private static SmtpConfig load() {
            String host = setting("ORDER_SMTP_HOST");
            String username = setting("ORDER_SMTP_USERNAME");
            String password = setting("ORDER_SMTP_PASSWORD");
            String from = setting("ORDER_SMTP_FROM");
            String portValue = setting("ORDER_SMTP_PORT");

            if (host == null || username == null || password == null) {
                throw new IllegalStateException(
                        "Email is not configured. Set ORDER_SMTP_HOST, ORDER_SMTP_USERNAME, "
                        + "ORDER_SMTP_PASSWORD and ORDER_SMTP_FROM as environment variables."
                );
            }
            if (from == null) from = username;

            int port = 587;
            if (portValue != null) {
                try { port = Integer.parseInt(portValue); }
                catch (NumberFormatException ex) {
                    throw new IllegalStateException("ORDER_SMTP_PORT must be a valid port number.");
                }
            }
            boolean implicitTls = port == 465;
            return new SmtpConfig(host, port, username, password, from, implicitTls);
        }

        private static String setting(String name) {
            String value = System.getProperty(name);
            if (value == null || value.trim().isEmpty()) value = System.getenv(name);
            return value == null || value.trim().isEmpty() ? null : value.trim();
        }
    }
}
