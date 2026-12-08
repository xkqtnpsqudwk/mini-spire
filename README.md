# Mini Spire

**Mini Spire**는 *Slay the Spire*에서 영감을 받아 **Kotlin + Jetpack Compose**로 제작한 세로형 안드로이드 픽셀아트 로그라이크 덱빌딩 게임입니다.

- **GitHub 저장소 (Public)**: https://github.com/xkqtnpsqudwk/mini-spire
- **개발 보고서 (PDF)**: `MiniSpire_Final_Report.pdf` (`docs/REPORT.md`)
- **시연 영상 (MP4)**: `MiniSpire_demo.mp4` (24초)
- **AI 대화 발췌**: `docs/AI_DIALOG_EXCERPTS.md`

---

## 주요 특징

- **3개 플레이어블 직업**
  - **아이언나이트** (`80 HP`, 시작 유물 *불타는 피*) — 힘 · 방어도 · 소멸 · 자해 아키타입
  - **섀도우어쌔신** (`70 HP`, 시작 유물 *독사의 송곳니*) — 단검 · 맹독 · 버리기 · 회피 아키타입
  - **비전위자드** (`75 HP`, 시작 유물 *마력의 수정*) — 번개 · 서리 · 파워 · 이중 시전 아키타입
- **총 275장 카드 풀 & 슬더슬 등급별 드랍 확률표** ([`docs/cards/`](docs/cards/))
  - 직업 전용 225장 (각 75장) + 공용(무색) 30장 + 상태이상 8장 + 저주 12장
  - 일반 전투(일반 60% / 고급 37% / 희귀 3%), 엘리트(50/40/10%), 보스(희귀 100%), 상점(직업 2 + 공용 1)
- **24종 유물 & 8종 포션(3슬롯 벨트) & 10종 미지(`?`) 랜덤 이벤트**
- **4막 × 17층 분기형 던전 맵 & 고유 보스 기믹**
  - 1막 *첨탑의 가디언*(모드 전환 변신), 2막 *심연의 수집가*(영혼 불꽃 의식), 3막 *시간의 포식자*(12장 시간 왜곡), 히든 종막 *첨탑의 심장*(죽음의 고동 + 턴당 40 피해 상한)
  - 1·2막 보스 처치 시 **희귀 카드 3택 + 보스 유물 선택** 보상 화면
- **승천(Ascension) 0~5단계 해금 난이도**
- **275장 카드 · 24종 유물 · 8종 포션 도감** (소속/타입 필터 + 강화 미리보기)
- **자동 저장 & 이어하기** (`SharedPreferences` JSON 스냅샷)
- **레트로 픽셀아트 & 오디오**
  - Aseprite 제작 픽셀아트 175종 (`FilterQuality.None` + 전역 `ImageBitmap` 캐시)
  - 3단계 한글 도트 폰트 (`NeoDunggeunmo` · `Galmuri11` · `Galmuri9`)
  - 칩튠 BGM 3종 + 효과음 13종 + 실시간 볼륨 슬라이더/음소거

---

## OOP 4대 원칙 기반 아키텍처

순수 Kotlin `domain/` 계층과 `data/` 영속성 계층, Jetpack Compose `ui/` 계층을 완전히 분리했습니다.

| 원칙 | 적용 예시 |
|---|---|
| **캡슐화 (Encapsulation)** | `Combatant`, `Player`, `Deck`, `BattleEngine`, `GameSession`의 내부 상태를 검증된 도메인 메서드로만 변경 |
| **상속 (Inheritance)** | `Combatant → Player / Enemy`, `Card → Attack / Skill / Power / Status / CurseCard`, `HeroClass`, `MapNode` |
| **다형성 (Polymorphism)** | 275장 카드의 `play()` / `upgrade()` / 수명주기 훅, 24종 유물 훅, 8종 포션 `useInBattle()`, 4종 보스 기믹, 6종 맵 노드 `enter()` |
| **추상화 (Abstraction)** | `Relic`, `StatusEffect`, `Potion`, `EnemyIntent`, `RunRecordRepository`, `RunSaveRepository` 인터페이스 분리 |

---

## 빌드 및 실행

### 요구 사항
- Android Studio (AGP 9.5+, Kotlin 2.2+, JDK 17+)
- Android API 27+ 기기 또는 에뮬레이터

### 명령어 (Windows PowerShell)

```powershell
# 전체 JUnit 단위 테스트 실행 (52개 테스트)
.\gradlew.bat :app:testDebugUnitTest --console=plain

# 디버그 APK 빌드
.\gradlew.bat :app:assembleDebug --console=plain

# 에뮬레이터/기기에 설치 및 실행
adb install -r app\build\outputs\apk\debug\app-debug.apk
adb shell am start -n com.example.afinal/.MainActivity
```

프로젝트 루트의 `MiniSpire-debug.apk` 파일로도 즉시 설치할 수 있습니다.
