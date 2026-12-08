# Mini Spire — AI와의 작업 대화 발췌 기록

- **GitHub 저장소 (Public)**: https://github.com/xkqtnpsqudwk/mini-spire
- 본 문서는 개발 보고서 **5장. AI와의 작업 기록**에 인용된 4개 핵심 장면의 실제 대화 맥락과 수정 내역을 정리한 발췌 파일입니다.

---

## 장면 1. [AI 오류 발견 및 교정] HUD 포션-열쇠 슬롯 밀착 및 카드 제목-아이콘 겹침 수정
- **관련 보고서 항목**: 5장 — 장면 1
- **관련 파일**: `app/src/main/java/com/example/afinal/ui/components/GameComponents.kt` (`TopHudBar`, `PixelCardView`)

### 대화 발췌
> **[사용자]** *(에뮬레이터 상단 HUD 크롭 이미지 첨부)*
> "열쇠?가 포션이랑 좀 붙어있는 듯 이부분이랑 1번 2번 진행하고 3번은 설명 더 해줘"
>
> **[AI 분석 및 초기 오류 인정]**
> "첨부하신 스크린샷을 확인해보니 `TopHudBar`에서 3번째 포션 슬롯(`ic_potion_*`)과 1번째 열쇠 슬롯(`ic_key_*`) 사이에 구분 여백이 부족해 시각적으로 하나의 그룹처럼 붙어 보입니다. 또한 `PixelCardView` 상단에서 카드 제목이 좌측 아이콘 영역과 겹칠 수 있는 레이아웃이 확인되었습니다."
>
> **[적용된 수정]**
> 1. `TopHudBar`의 포션 `Row`와 열쇠 `Row` 사이에 `Spacer(8.dp)` + 세로 구분선(`1.dp`, `StoneBorder`) + `Spacer(8.dp)`를 추가하여 시각적 그룹을 명확히 분리.
> 2. `PixelCardView` 헤더를 `Row` + `Modifier.weight(1f)` + `TextOverflow.Ellipsis`로 개편하여 긴 한글 카드명도 좌측 타입 아이콘과 겹치지 않도록 수정.

---

## 장면 2. [AI 설계 부적합 판정 및 재설계] 50층 단일 구조 → 4막 × 17층 구조 재설계
- **관련 보고서 항목**: 5장 — 장면 2
- **관련 파일**: `app/src/main/java/com/example/afinal/domain/map/MapGenerator.kt`, `app/src/main/java/com/example/afinal/domain/engine/GameSession.kt`

### 대화 발췌
> **[AI 초기 제안]**
> "단일 50층 타워로 맵을 생성하고, 덱 크기에 비례해 피해를 주는 `정신 폭발(Mind Blast)` 카드를 공용 레어 카드로 배치했습니다."
>
> **[사용자 피드백 / 밸런스 검증]**
> "50층까지 올라가면 덱이 너무 커져서 `정신 폭발` 같은 카드 밸런스가 무너지고, 막 전환 느낌도 약하다. Slay the Spire처럼 막(Act) 단위로 나누고 각 막마다 보스와 테마를 다르게 가자."
>
> **[적용된 재설계]**
> - `MapGenerator.TOTAL_FLOORS = 17` 기반의 **4막 × 17층 분기형 맵**으로 전면 개편.
> - 연속 휴식처 방지 불변식(`MapGeneratorTest.kt`로 검증) 및 4막 히든 보스 루트(열쇠 3종 수집) 추가.
> - 각 막 보스(수호자, 영혼 등불, 시간 포식자, 히든 보스)에 고유 기믹 배지 구현.

---

## 장면 3. [AI 협업 + 단위 테스트로 버그 차단] 275장 카드 CSV 전수 구현 및 `메아리 형태` 버그 수정
- **관련 보고서 항목**: 5장 — 장면 3
- **관련 파일**: `app/src/main/java/com/example/afinal/domain/engine/CombatEngine.kt`, `app/src/test/java/com/example/afinal/CardBehaviorTest.kt`

### 대화 발췌
> **[사용자]**
> "3직업 + 공용 + 상태/저주 카드 CSV 명세에 있는 275장을 전부 실제 동작하도록 구현하고 누락이나 버그가 없는지 테스트로 검증해."
>
> **[AI 구현 및 테스트 중 발견된 오류]**
> "275장 카드 구현 후 `CardBehaviorTest`를 실행한 결과, `메아리 형태(Echo Form)` 파워 카드가 시전된 턴에 `echoFormTriggeredThisTurn` 플래그가 파워 카드 자체에 소비되거나 재발동되는 엣지 케이스가 발생했습니다."
>
> **[적용된 수정]**
> - `CombatEngine.playCard()`에서 `메아리 형태` 파워 부여 시점과 첫 카드 2회 시전 트리거 조건을 분리하고, 턴 시작 시 플래그를 리셋하도록 수정.
> - `CardBehaviorTest`, `CardDropRateTest`, `MapGeneratorTest` 등 **52/52 JUnit 테스트 100% 통과** 및 6개 CSV 전 항목 `implemented=Y` 검증 완료.

---

## 장면 4. [AI 최적화 제안 검증 및 선별 적용] 7대 최적화 및 R8 ProGuard 규칙 보완
- **관련 보고서 항목**: 5장 — 장면 4
- **관련 파일**: `app/build.gradle.kts`, `app/proguard-rules.pro`, `app/src/main/java/com/example/afinal/ui/assets/AssetRegistry.kt`

### 대화 발췌
> **[사용자]**
> "그렇게 하기 전에 먼저 최적화 할 수 있는 부분이 더 남았는지 분석해" → "전부 진행하자"
>
> **[AI 분석 및 제안]**
> "7가지 추가 최적화 포인트가 있습니다: ① R8 코드 축소/난독화 및 리소스 축소, ② `AssetRegistry` 비트맵 캐시(`ConcurrentHashMap`), ③ `SpriteSheetPlayer` Draw 단계 지연 읽기, ④ 한글 픽셀 폰트 서브세팅, ⑤ WAV/MP3 → OGG 변환, ⑥ 불필요한 `remember` 키 정리, ⑦ 릴리즈 키스토어 서명."
>
> **[검증 중 발견된 리스크 및 보완]**
> - R8 활성화 시 `RunSaveRepository`가 JSON 복원에 사용하는 `SessionPhase.valueOf()`, `ActKey.valueOf()`, `NodeType.valueOf()`가 난독화로 깨질 수 있음을 사전 포착.
> - `app/proguard-rules.pro`에 해당 Enum 3종의 `values()`/`valueOf(String)` `-keep` 규칙을 명시하여 릴리즈 APK 용량을 **17.2 MB → 2.58 MB(-85%)**로 줄이면서도 자동 저장·복원 무결성을 유지함.
