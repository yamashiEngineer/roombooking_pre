package com.example.roombooking.util;

import jakarta.servlet.http.HttpSession;

public class SessionUtil {
    private static final String LOGIN_USER_ID_KEY = "loginUserId";

    public static Long getLoginUserId(HttpSession session)
    {
        // 本来は session.getAttribute("loginUserId") などをしますが、今は固定値を返します
        // 開発用のショートカット（強制的にID 1 を返す
        return 1L;
//        return (Long) session.getAttribute(LOGIN_USER_ID_KEY);

    }

    public static void setLoginUserId(HttpSession session, Long userId) {
        session.setAttribute(LOGIN_USER_ID_KEY, userId);
    }

    public static void invalidate(HttpSession session) {
        session.invalidate();
    }
}
