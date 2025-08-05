# 메모리 덤프 테스트 가이드

## Frida를 사용한 메모리 덤프 테스트

### 1. 사전 준비
```bash
# Frida 설치
pip install frida-tools

# Fridump 설치
git clone https://github.com/Nightbringer21/fridump.git
cd fridump
```

### 2. 메모리 덤프 수행
```bash
# 앱의 프로세스 이름 확인
frida-ps -U | grep anti_memeorydump

# 메모리 덤프
python fridump.py -U -s com.example.anti_memeorydump
```

### 3. 덤프 파일 분석
```bash
# 문자열 추출
strings dump/* | grep -E "(test|1234|password|username)"

# 16진수로 검색
hexdump -C dump/* | grep -E "(74 65 73 74|31 32 33 34)"
```

## 보안 검증 체크리스트

### ✅ String 사용 금지
- [ ] 민감한 데이터에 String 타입 사용하지 않음
- [ ] EditText.getText().toString() 호출 최소화
- [ ] StringBuilder/StringBuffer 대신 char[] 사용

### ✅ 메모리 정리
- [ ] 사용 후 즉시 char[] 배열 덮어쓰기
- [ ] null 할당 전 데이터 덮어쓰기
- [ ] Activity onDestroy()에서 정리 수행

### ✅ 보안 강화
- [ ] 디버거 감지 구현
- [ ] 루팅 감지 구현
- [ ] SSL Pinning 적용
- [ ] 난독화 (ProGuard/R8) 설정

## 추가 보안 권장사항

### 1. Android Keystore 활용
```java
// 하드웨어 기반 키 저장소 사용
KeyGenerator keyGenerator = KeyGenerator.getInstance(
    KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore");
```

### 2. 생체 인증 연동
```java
// BiometricPrompt API 사용
BiometricPrompt biometricPrompt = new BiometricPrompt(this,
    executor, callback);
```

### 3. 네트워크 보안
- Certificate Pinning 구현
- 암호화된 통신 채널 사용
- 중간자 공격(MITM) 방지

### 4. 코드 난독화
```gradle
android {
    buildTypes {
        release {
            minifyEnabled true
            proguardFiles getDefaultProguardFile('proguard-android-optimize.txt'), 
                         'proguard-rules.pro'
        }
    }
}
```

## 한계점 및 주의사항

1. **메모리 스냅샷**: 짧은 순간이라도 메모리에 평문이 존재할 수 있음
2. **시스템 권한**: 루트 권한이 있는 공격자는 모든 메모리 접근 가능
3. **하드웨어 공격**: Cold boot attack 등 물리적 공격에는 취약
4. **성능 트레이드오프**: 보안 강화는 성능 저하를 동반할 수 있음

## 실제 배포 시 고려사항

1. **최소 권한 원칙**: 필요한 권한만 요청
2. **보안 업데이트**: 정기적인 보안 패치 적용
3. **침투 테스트**: 전문가를 통한 보안 검증
4. **보안 인증**: KISA, CC 등 보안 인증 획득 고려