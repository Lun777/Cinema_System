package com.server.rules;

public class Validator {
    private static final String EMAIL_PATTERN = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$";
    private static final String PHONE_PATTERN = "^\\+[1-9]\\d{7,14}$";
    private static final String ICON_URL_PATTERN = "(?i).+\\.(png|jpe?g)$";

    public static boolean checkEmail(String email) {
        return email.matches(EMAIL_PATTERN);
    }

    public static boolean checkPhone(String phone) {

        return phone.matches(PHONE_PATTERN);
    }

    public static boolean checkIconURL(String icon) {
        return icon.matches(ICON_URL_PATTERN);
    }
}
