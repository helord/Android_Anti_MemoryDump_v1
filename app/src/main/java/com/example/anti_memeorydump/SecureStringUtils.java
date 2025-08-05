package com.example.anti_memeorydump;

import java.util.Arrays;

/**
 * 민감한 char[] 배열을 안전하게 파기(overwrite)하기 위한 유틸리티 클래스입니다.
 */
public final class SecureStringUtils {

    private SecureStringUtils() { /* 인스턴스화 방지 */ }

    /**
     * char 배열의 모든 요소를 널 문자('\0')로 덮어써서 메모리에서 민감한 정보를 제거합니다.
     * @param array 파기할 char 배열. null이 들어와도 안전하게 처리합니다.
     */
    public static void clear(char[] array) {
        if (array != null) {
            Arrays.fill(array, '\0');
        }
    }
}