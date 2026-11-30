package com.mailserver;

public final class SMTPConfig {
    public static final String HOST = "smtp.gmail.com";
    public static final int PORT = 587;

    public static final String USERNAME = "thanhtv2.24it@vku.udn.vn"; // email
    public static final String APP_PASSWORD = "agsf mcir omqi embu"; // app password

    private SMTPConfig() {
    }

    public static boolean isConfigured() {
        return !USERNAME.isBlank() && !APP_PASSWORD.isBlank();
    }
}
