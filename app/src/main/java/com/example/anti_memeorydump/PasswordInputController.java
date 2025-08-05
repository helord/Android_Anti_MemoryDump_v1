package com.example.anti_memeorydump;

import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;

import java.util.Arrays;

/**
 * EditText에 입력되는 비밀번호를 가로채서 안전한 char[] 버퍼에 저장하고,
 * EditText 자체에는 마스킹 문자('●')만 남기는 컨트롤러입니다.
 */
public class PasswordInputController implements TextWatcher {

    private final EditText targetEditText;
    private char[] internalBuffer; // 실제 비밀번호를 저장하는 안전한 버퍼
    private boolean isEditing = false; // 무한 루프 방지 플래그

    public PasswordInputController(EditText editText) {
        this.targetEditText = editText;
        this.internalBuffer = new char[0];
    }

    @Override
    public void beforeTextChanged(CharSequence s, int start, int count, int after) {
        // Do nothing
    }

    @Override
    public void onTextChanged(CharSequence s, int start, int before, int count) {
        // Do nothing
    }

    @Override
    public void afterTextChanged(Editable s) {
        if (isEditing) {
            return; // 마스킹 문자로 교체하는 동안에는 재귀 호출 방지
        }

        isEditing = true;

        // 현재 EditText의 텍스트를 char[]로 변환 (이것이 실제 사용자 입력)
        char[] userInput = s.toString().toCharArray();

        // 실제 비밀번호를 내부 버퍼에 업데이트
        updateInternalBuffer(userInput);

        // EditText의 화면을 마스킹 문자로 교체
        applyMask(s);

        // 사용이 끝난 사용자 입력 배열은 즉시 파기
        SecureStringUtils.clear(userInput);

        isEditing = false;
    }

    private void updateInternalBuffer(char[] userInput) {
        // 기존 버퍼 파기
        SecureStringUtils.clear(internalBuffer);
        // 새 사용자 입력을 내부 버퍼로 복사
        internalBuffer = Arrays.copyOf(userInput, userInput.length);
    }

    private void applyMask(Editable s) {
        char[] mask = new char[s.length()];
        Arrays.fill(mask, '●');
        s.replace(0, s.length(), String.valueOf(mask));
        SecureStringUtils.clear(mask);
    }

    /**
     * 컨트롤러가 안전하게 보관하고 있는 실제 비밀번호 char[]를 반환합니다.
     * 이 메소드를 호출한 쪽에서 사용 후 반드시 반환된 배열을 파기해야 합니다.
     * @return 실제 비밀번호가 담긴 char 배열의 복사본
     */
    public char[] getSecurePassword() {
        return Arrays.copyOf(internalBuffer, internalBuffer.length);
    }

    /**
     * 컨트롤러가 관리하는 모든 민감 정보를 파기합니다.
     */
    public void destroy() {
        SecureStringUtils.clear(internalBuffer);
        if (targetEditText.getText() != null) {
            targetEditText.getText().clear();
        }
    }
}