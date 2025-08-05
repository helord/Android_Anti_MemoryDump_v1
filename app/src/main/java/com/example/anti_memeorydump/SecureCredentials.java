package com.example.anti_memeorydump;

import java.util.Arrays;

/**
 * 사용자 아이디와 패스워드를 char[] 형태로 안전하게 관리하고,
 * 사용 후 자동으로 메모리에서 제거하는 클래스입니다.
 * AutoCloseable 인터페이스를 구현하여 try-with-resources 구문과 함께 사용할 수 있습니다.
 */
public class SecureCredentials implements AutoCloseable {

    private final char[] username;
    private final char[] password;
    private boolean destroyed = false;

    /**
     * SecureCredentials 객체를 생성합니다.
     * @param username 사용자 아이디 char 배열
     * @param password 패스워드 char 배열
     */
    public SecureCredentials(char[] username, char[] password) {
        this.username = username;
        this.password = password;
    }

    public char[] getUsername() {
        if (destroyed) {
            throw new IllegalStateException("자격 증명이 이미 파기되었습니다.");
        }
        return username;
    }

    public char[] getPassword() {
        if (destroyed) {
            throw new IllegalStateException("자격 증명이 이미 파기되었습니다.");
        }
        return password;
    }

    /**
     * 자격 증명 데이터를 메모리에서 안전하게 제거합니다.
     */
    public void destroy() {
        if (!destroyed) {
            SecureStringUtils.clear(username);
            SecureStringUtils.clear(password);
            destroyed = true;
        }
    }

    /**
     * try-with-resources 구문을 위해 AutoCloseable.close()를 구현합니다.
     * 자원 해제 시 destroy()를 호출하여 메모리를 정리합니다.
     */
    @Override
    public void close() {
        destroy();
    }
}
