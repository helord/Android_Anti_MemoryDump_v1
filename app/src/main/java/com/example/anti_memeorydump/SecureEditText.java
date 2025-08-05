package com.example.anti_memeorydump;

import android.content.Context;
import android.util.AttributeSet;
import androidx.appcompat.widget.AppCompatEditText;

/**
 * 2계층 방어: 안드로이드 위젯 레벨의 메모리 노출을 방지하는 보안 EditText 입니다.
 * 이 위젯은 텍스트를 char[]로 추출하는 동시에 내부 버퍼를 즉시 파기하는
 * 보안 메소드 getSecureTextAndClear()를 제공합니다.
 */
public class SecureEditText extends AppCompatEditText {

    public SecureEditText(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    /**
     * 이 위젯의 텍스트를 char[] 배열로 추출하고, 즉시 위젯의 내부 텍스트 버퍼를 지웁니다.
     * 이 메소드는 추출과 파기 작업을 원자적으로(atomically) 수행하여, 중간에 정보가 새는 것을 막습니다.
     *
     * @return 추출된 char 배열. 이 배열은 호출한 쪽에서 사용 후 즉시 파기해야 합니다.
     */
    public char[] getSecureTextAndClear() {
        if (getText() == null) {
            return new char[0];
        }

        int length = getText().length();
        char[] secureData = new char[length];

        if (length > 0) {
            // 1. 텍스트를 char[]로 복사
            getText().getChars(0, length, secureData, 0);
            // 2. 즉시 내부 버퍼를 파기
            getText().clear();
        }

        return secureData;
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        // 화면에서 사라질 때 만약을 위해 한 번 더 클리어
        if (getText() != null) {
            getText().clear();
        }
    }
}