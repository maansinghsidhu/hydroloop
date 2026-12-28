# 개인정보 처리방침 — HydroLoop (`com.northfield.hydroloop`)

**발효일:** 2026년 12월 28일  
**개발자:** Northfield Software LTD (`support@northfieldsoftware.co.uk`)

## 1. 오프라인 우선 아키텍처
HydroLoop은 기본적으로 100% 오프라인으로 작동합니다. 모든 바닥 난방 계산, PEX 루프 레이아웃, 매니폴드 구역 및 밸런싱 일정은 Android Room 및 Preferences DataStore를 사용하여 기기에 로컬로 저장됩니다. HydroLoop는 **민감한 런타임 권한을 전혀 요청하지 않습니다** (위치, 연락처, 마이크 또는 광범위한 저장소 접근 없음).

## 2. 선택적 클라우드 동기화 및 인증 (프로)
다중 기기 백업을 활성화하기 위해 설정에서 Google에 선택적으로 로그인하는 경우:
- 인증은 Google Credential Manager 및 Firebase Authentication(ID 플랫폼 테넌트 `hydroloop-kpk3z`)을 통해 처리됩니다.
- 수력 작업 백업 및 설정은 비공개 사용자 경로의 Cloud Firestore(`hydroloop` 데이터베이스) 아래에 엄격하게 저장되며 제3자와 공유되거나 광고에 사용되지 않습니다.
- 설정에서 언제든지 로그아웃하거나 동기화된 데이터를 삭제할 수 있습니다.

## 3. 선택적 AI 사진 기반 밸런스 어시스턴트 (프로)
AI 구역 추출을 위해 Android 사진 선택기를 사용하여 매니폴드 또는 평면도 사진을 선택하면, 선택한 이미지와 프롬프트 컨텍스트가 TLS를 통해 Firebase AI Logic(`gemini-2.5-flash`)으로 전송되어 방사 구역 권장 사항만을 생성합니다.

## 4. 구독 및 결제
인앱 구독 및 평생 잠금 해제는 Google Play Billing을 통해 안전하게 처리됩니다. Northfield Software LTD는 신용카드나 은행 계좌 정보를 수집하거나 저장하지 않습니다.

## 5. 연락처
질문 또는 데이터 삭제 요청: **support@northfieldsoftware.co.uk**
