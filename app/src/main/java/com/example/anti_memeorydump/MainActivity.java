package com.example.anti_memeorydump;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

/**
 * PasswordInputController를 사용하여 제로 트러스트 입력을 구현하는 최종 MainActivity 입니다.
 */
public class MainActivity extends AppCompatActivity {

    private EditText usernameEditText;
    private EditText passwordEditText;
    private PasswordInputController passwordController;
    private TextView resultTextView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        usernameEditText = findViewById(R.id.usernameEditText);
        passwordEditText = findViewById(R.id.passwordEditText);
        Button loginButton = findViewById(R.id.loginButton);
        resultTextView = findViewById(R.id.resultTextView);

        // 핵심: PasswordInputController를 password EditText에 연결합니다.
        passwordController = new PasswordInputController(passwordEditText);
        passwordEditText.addTextChangedListener(passwordController);

        loginButton.setOnClickListener(v -> {
            char[] username = null;
            char[] password = null;

            try {
                // 아이디는 일반적인 방식으로 가져옵니다 (보안 불필요).
                username = usernameEditText.getText().toString().toCharArray();

                // 패스워드는 컨트롤러를 통해 안전하게 가져옵니다.
                password = passwordController.getSecurePassword();

                if (username.length == 0 || password.length == 0) {
                    resultTextView.setText("아이디와 패스워드를 입력하세요.");
                    return;
                }

                // --- 실제 보안 로직 수행 --- //
                // 이 블록 안에서만 username과 password를 사용합니다.
                // 예: authenticate(username, password);
                // -------------------------- //

                // 모든 작업이 끝났음을 보고
                resultTextView.setText(getFinalReport(username.length, password.length));

            } finally {
                // 사용한 모든 char[] 변수를 즉시 파기합니다.
                SecureStringUtils.clear(username);
                SecureStringUtils.clear(password);

                // EditText 필드를 비웁니다.
                usernameEditText.getText().clear();
                // 컨트롤러를 통해 패스워드 관련 모든 정보를 파기합니다.
                passwordController.destroy();
            }
        });
    }

    private String getFinalReport(int usernameLen, int passwordLen) {
        return "=== 제로 트러스트 입력 처리 보고서 ===\n\n" +
                "1. 입력 가로채기: 사용자가 입력한 패스워드(" + passwordLen + "자)가 EditText에 저장되기 전에 가로채서 안전한 내부 버퍼로 옮겼습니다.\n\n" +
                "2. 화면 마스킹: EditText 화면에는 '●' 문자만 표시하여, 시스템 서비스가 실제 데이터를 읽어갈 수 없도록 했습니다.\n\n" +
                "3. 데이터 즉시 파기: 로그인 검증 로직 수행 직후, 컨트롤러의 내부 버퍼와 로컬 변수를 포함한 모든 민감 데이터를 즉시 파기했습니다.\n\n" +
                "----------------------------------------\n" +
                "결론: 이제 평문 패스워드는 애플리케이션 메모리와 안드로이드 프레임워크 캐시 어디에도 존재하지 않아야 합니다. \n" +
                "지금 즉시 메모리 덤프를 수행하여 최종 확인해주십시오.";
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // 액티비티 종료 시 컨트롤러의 모든 정보를 확실하게 파기합니다.
        if (passwordController != null) {
            passwordController.destroy();
        }
    }
}