package com.pcia.util;

import java.security.SecureRandom;
import java.util.Base64;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

public final class CSRFUtil {

    public static final String TOKEN_ATTR = "csrfToken";
    public static final String TOKEN_PARAM = "csrfToken";

    private static final SecureRandom RANDOM = new SecureRandom();

    private CSRFUtil() {
    }

    public static String getOrCreateToken(HttpSession session) {
        String token = (String) session.getAttribute(TOKEN_ATTR);
        if (token == null || token.isEmpty()) {
            byte[] bytes = new byte[32];
            RANDOM.nextBytes(bytes);
            token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
            session.setAttribute(TOKEN_ATTR, token);
        }
        return token;
    }

    public static boolean isValid(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return false;
        }
        String sessionToken = (String) session.getAttribute(TOKEN_ATTR);
        String requestToken = request.getParameter(TOKEN_PARAM);
        if (sessionToken == null || requestToken == null) {
            return false;
        }
        return java.security.MessageDigest.isEqual(
                sessionToken.getBytes(java.nio.charset.StandardCharsets.UTF_8),
                requestToken.getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }
}
