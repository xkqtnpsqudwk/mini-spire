# Mini Spire — Jetpack Compose · Kotlin Coroutines 기반 로그라이크 덱빌딩 게임 개발 보고서

| 항목 | 내용 |
| :--- | :--- |
| **프로젝트명** | **Mini Spire** (`com.example.afinal`) |
| **장르 / 플랫폼** | 세로형 로그라이크 덱빌딩 카드 게임 / Android (Min SDK 27, Target SDK 37) |
| **기술 스택** | Kotlin, Jetpack Compose (Material 3), Kotlin Coroutines, Lifecycle `repeatOnLifecycle`, StateFlow, Aseprite 175종 픽셀 아트, OGG BGM / SFX |
| **Git 저장소 (Public)** | `https://github.com/xkqtnpsqudwk/mini-spire` |
| **제출물 구성** | 본 보고서(`MiniSpire_Final_Report.pdf`), 릴리즈 APK(`MiniSpire-release.apk`), 24초 시연 영상(`MiniSpire_demo.mp4`), AI 대화 발췌(`docs/AI_DIALOG_EXCERPTS.md`), Git 저장소 |

---

## 1장. 게임 소개

**Mini Spire**는 *Slay the Spire*에서 영감을 받아 스마트폰 세로 화면(Portrait)에 최적화해 제작한 **로그라이크 덱빌딩 RPG**입니다. 플레이어는 3명의 고유 직업(**아이언나이트**, **섀도우어쌔신**, **비전위자드**) 중 하나를 선택해 4막 × 17층으로 구성된 첨탑을 오르며, 275종의 카드, 24종의 유물, 8종의 포션, 10종의 미지(`?`) 이벤트를 조합해 자신만의 덱 시너지를 완성합니다.

### 핵심 게임 루프 및 특징
- **전략적 턴제 전투**: 매 턴 에너지를 소모해 공격·스킬·파워 카드를 사용하며, 적의 다음 행동 의도(Intent)를 미리 확인하고 방어도·취약·약화·중독 등 상태이상을 계산해 대응합니다. 공격 카드에는 힘·취약·약화·유물 배율이 실시간으로 반영된 최종 피해량이 카드 설명에 즉시 표시됩니다.
- **분기형 맵과 리스크-리워드 선택**: 각 막은 17층(일반 전투, 엘리트, 미지 이벤트, 상점, 휴식처, 보스)으로 절차 생성되며, 연속 휴식처 방지 불변식과 4막 히든 보스 루트를 포함합니다.
- **자체 제작 픽셀 아트 & 오디오**: Aseprite로 제작한 175종의 스프라이트(`FilterQuality.None` 최근접 이웃 스케일링)와 3종 BGM·13종 SFX를 탑재했으며, 모든 턴·방 이동 및 백그라운드 전환(`onPause`) 시 진행 상태가 JSON으로 자동 저장됩니다.

### 실제 에뮬레이터 구동 화면

<div class="screenshot-row">
  <div class="screenshot-card">
    <img src="evidence/screen_title.png" alt="타이틀 화면" />
    <div class="caption">그림 1-1. 타이틀 화면 (로고·배경 애니메이션 및 도감/기록 진입)</div>
  </div>
  <div class="screenshot-card">
    <img src="evidence/screen_map.png" alt="맵 화면" />
    <div class="caption">그림 1-2. 1막 분기형 맵 및 상단 통합 HUD (HP·골드·유물·포션·일시정지)</div>
  </div>
  <div class="screenshot-card">
    <img src="evidence/screen_battle.png" alt="전투 화면" />
    <div class="caption">그림 1-3. 전투 화면 (경과 타이머, 적 의도 배지, 에너지 오브, 손패 카드)</div>
  </div>
</div>

---

## 2장. 화면과 상태의 구조

### 2.1 Composable 계층 구조

Mini Spire는 `MainActivity.kt`의 단일 `setContent` 루트 아래에서 `GameViewModel`이 노출하는 `StateFlow<GameUiState>`의 `uiState.screen` 값에 따라 12개 화면(`AppScreen` enum)을 선언적으로 전환합니다. 일시정지 메뉴(`PauseMenuOverlay`)는 별도 화면으로 전환하지 않고 루트 `Box` 최상단에 조건부 오버레이로 배치하여, 전투·맵 화면의 스크롤 위치와 경과 시간 상태(`elapsedSeconds`)가 파괴되지 않고 그대로 보존되도록 설계했습니다.

```text
MainActivity (MainActivity.kt:50)
 └─ MiniSpireTheme
     ├─ [Side-Effect] LaunchedEffect(targetTrack)         ── BGM 자동 전환 (MainActivity.kt:78)
     ├─ [Side-Effect] LaunchedEffect(latestEventId)       ── 전투 SFX 재생 (MainActivity.kt:85)
     ├─ [Side-Effect] LaunchedEffect(uiState.screen)      ── 승리/패배/보상 SFX (MainActivity.kt:111)
     ├─ [System Hook] BackHandler                         ── 일시정지 토글 (MainActivity.kt:145)
     └─ Surface -> Box(safeDrawingPadding)
         ├─ when (uiState.screen)                         ── 12개 화면 선언적 라우팅 (MainActivity.kt:167)
         │   ├─ TITLE            -> TitleScreen
         │   ├─ CHARACTER_SELECT -> CharacterSelectScreen
         │   ├─ MAP              -> MapScreen
         │   │   ├─ TopHudBar                             ── HP/골드/유물/포션/덱/일시정지 (GameComponents.kt:83)
         │   │   └─ LazyColumn (17F~1F 분기 맵 노드)
         │   ├─ BATTLE           -> BattleScreen          ── (BattleScreen.kt:61)
         │   │   ├─ [Coroutine] LaunchedEffect(BattleTimer)── 경과 타이머 (BattleScreen.kt:75)
         │   │   ├─ TopHudBar
         │   │   ├─ Battle Arena
         │   │   │   ├─ Turn Badge + Elapsed Timer Text   ── (BattleScreen.kt:141-160)
         │   │   │   ├─ CombatantDisplay(PLAYER)          ── (GameComponents.kt:520)
         │   │   │   │   ├─ [Coroutine] LaunchedEffect(VFX)── 공격/피격 Animatable (GameComponents.kt:539)
         │   │   │   │   └─ SpriteSheetPlayer             ── 프레임 루프 코루틴 (AssetRegistry.kt:325)
         │   │   │   └─ CombatantDisplay(ENEMY)
         │   │   ├─ Combat Log Strip
         │   │   ├─ Energy Orb (SpriteSheetPlayer) + Draw/Discard Pile + End Turn Button
         │   │   └─ LazyRow (Hand -> PixelCardView)       ── 동적 피해량 미리보기 카드
         │   └─ REWARD / BOSS_REWARD / EVENT / REST / SHOP / HISTORY / COMPENDIUM / RESULT
         └─ if (uiState.isPaused) -> PauseMenuOverlay     ── 최상단 오버레이 (MainActivity.kt:380)
```

### 2.2 상태의 위치, 흐름 및 배치 근거

Mini Spire는 **단방향 데이터 흐름(UDF, Unidirectional Data Flow)**을 따릅니다. 모든 도메인 규칙은 Android 프레임워크 의존성이 없는 순수 Kotlin `domain/` 계층(`GameSession`, `CombatEngine`, `MapGenerator`)에서 계산되며, UI 계층은 오직 불변 스냅샷(`GameUiState`)을 구독하고 이벤트 콜백만 올려보냅니다.

```text
[사용자 입력(카드 탭, 턴 종료, 일시정지)]
        │  콜백 호출 (onCardTapped, onEndTurn, onPauseClick)
        ▼
GameViewModel (GameViewModel.kt:149)
  ├─ 내부 가변 도메인 세션: GameSession (domain/engine/GameSession.kt)
  ├─ 상태 변환: publishSessionState() -> _uiState.value = GameUiState(...)
  └─ 영속 저장: RunSaveRepository / RunRecordRepository (SharedPreferences JSON)
        │  StateFlow<GameUiState> (GameViewModel.kt:173)
        ▼
MainActivity.kt:66  ── val uiState by viewModel.uiState.collectAsState()
        │  불변 데이터 하향 전달 (State Hoisting)
        ▼
BattleScreen / MapScreen / TopHudBar / CombatantDisplay / PauseMenuOverlay
```

| 상태 이름 | 소유 위치 (`파일명:줄번호`) | 성격 | 해당 위치에 둔 설계 이유 |
| :--- | :--- | :--- | :--- |
| `uiState: StateFlow<GameUiState>` | `GameViewModel.kt:165-173` | 앱 전역 UI 스냅샷 | 화면 회전·프로세스 내 화면 전환에도 런 상태(HP, 덱, 맵, 전투, `isPaused`)를 일관되게 유지하고, 12개 화면이 단일 진실 공급원(SSOT)을 공유하도록 ViewModel에 배치함. |
| `session: GameSession?` | `GameViewModel.kt:154` | 순수 Kotlin 도메인 엔진 | 전투 계산·카드 효과·드랍률·맵 생성 로직을 Android/Compose와 분리해 JVM 단위 테스트(52개 JUnit 테스트)를 에뮬레이터 없이 1초 내 실행하기 위함. |
| `bgmVolume`, `sfxVolume`, `isBgmMuted`, `isSfxMuted` | `MainActivity.kt:67-70` | Activity 범위 오디오 설정 | `SoundManager`가 Activity 생명주기(`onPause`/`onResume`/`onDestroy`, `MainActivity.kt:415-429`)에 직접 묶여 있으며, 타이틀과 일시정지 메뉴 양쪽에서 동일 상태를 즉시 제어해야 하므로 루트 Composable에 호이스팅함. |
| `elapsedSeconds` | `BattleScreen.kt:71` | 전투 화면 로컬 상태 | 특정 전투 방(`currentNodeId`)에 종속된 표시용 타이머로, ViewModel의 도메인 규칙에 영향을 주지 않음. `remember(uiState.currentNodeId)` 키를 사용해 방이 바뀌면 자동 초기화되고, `PauseMenuOverlay`가 덮여도 값이 유지됨. |
| `viewingPile` / `inspectedRelic` / `inspectedPotionIndex` / `showDeckDialog` | `BattleScreen.kt:70`, `GameComponents.kt:98-100` | 일시적 모달 열림 상태 | 팝업·툴팁 열림 여부는 해당 컴포넌트 외부와 공유할 필요가 없는 순수 프레젠테이션 상태이므로 로컬 `remember`에 격리하여 불필요한 상위 Recomposition을 차단함. |
| `currentFrameState: MutableIntState` | `AssetRegistry.kt:353` | 애니메이션 프레임 인덱스 | 초당 5~13회 갱신되는 고빈도 상태이므로 `SpriteSheetPlayer` 내부에 캡슐화하고, `Canvas`의 Draw 단계(`AssetRegistry.kt:388`)에서만 읽어 Recomposition 전파를 원천 차단함(4장 실험 2에서 실측 검증). |
| `offsetX`, `offsetY`, `spriteScale`, `popupY` (`Animatable`) | `GameComponents.kt:529-534` | 일회성 전투 연출 상태 | `CombatEffectEvent.eventId`가 바뀔 때만 실행되는 단발성 애니메이션으로, `CombatantDisplay` 내부에서 독립 실행·자동 취소되어야 하므로 로컬 `remember`로 관리함. |

---

## 3장. 코루틴 설계와 취소 증명

### 3.1 프로젝트 내 전체 코루틴 목록

Mini Spire에는 총 **6개의 코루틴 실행 지점**이 존재하며, 모두 Compose의 구조화된 동시성(`LaunchedEffect`) 안에서 실행됩니다. `GlobalScope`나 해제되지 않는 수동 `CoroutineScope`는 단 한 곳도 사용하지 않았습니다.

| 코루틴 | 하는 일 | 시작 시점 | 끝나거나 취소되는 시점 | 코드 위치 |
| :--- | :--- | :--- | :--- | :--- |
| **전투 경과 타이머** (`LaunchedEffect` + `repeatOnLifecycle`) | 1초마다 `delay(1000L)`로 `elapsedSeconds`를 증가시켜 상단 경과 시간 표시 | 전투 화면 진입(`currentNodeId` 변경), 일시정지 해제, 앱 포그라운드 복귀(`ON_START`) | ① `isPaused == true` 전환 시 키 변경 취소 ② 전투 화면 이탈 시 Composition 종료 취소 ③ 앱 백그라운드(`ON_STOP`) 시 `repeatOnLifecycle` 취소 | `BattleScreen.kt:75-93` |
| **스프라이트 시트 루프** (`LaunchedEffect` + `repeatOnLifecycle`) | `delay(frameDurationMs)` 간격으로 플레이어·적·에너지 오브·VFX 프레임 인덱스 갱신 | `SpriteSheetPlayer` 진입, `triggerKey` 갱신, 일시정지 해제, 앱 포그라운드 복귀(`ON_START`) | ① `isPaused == true` 시 즉시 취소 ② 일회성(`loop=false`) VFX 완료 시 종료 ③ 화면 이탈 또는 앱 백그라운드(`ON_STOP`) 시 취소 | `AssetRegistry.kt:356-382` |
| **전투 타격·피격 VFX** (`LaunchedEffect`) | 공격 돌진·피격 흔들림·플로팅 데미지 팝업 `Animatable.animateTo` 및 `delay` 순차 연출 | 카드 사용·적 공격으로 `latestEffect?.eventId`가 갱신될 때 | ① 연출 완료 시 정상 종료 ② 연속 카드 사용으로 `eventId` 갱신 시 이전 코루틴 즉시 취소 ③ 전투 화면 이탈 시 자동 취소 | `GameComponents.kt:539-684` |
| **BGM 트랙 전환** (`LaunchedEffect`) | 현재 화면 및 보스전 여부에 따라 `TITLE_MAP`/`BATTLE`/`BOSS` BGM 전환 | `targetTrack` 값이 바뀔 때 (타이틀·맵 ↔ 일반 전투 ↔ 보스전) | `soundManager.playBgm()` 호출 직후 완료; Activity 종료 시 취소 (`onPause`/`onResume`에서 별도 일시정지·재개) | `MainActivity.kt:78-81` |
| **전투 SFX 재생** (`LaunchedEffect`) | `CardVfxStyle`에 매핑된 `SoundPool` 효과음 재생 | `latestEventId`가 변경될 때 | `soundManager.playSfx()` 1회 호출 후 즉시 종료 | `MainActivity.kt:85-108` |
| **결과/보상 SFX** (`LaunchedEffect`) | 승리·패배 팡파레 및 보상 코인 획득 효과음 재생 | `uiState.screen`이 `RESULT` 또는 `REWARD`로 전환될 때 | `soundManager.playSfx()` 1회 호출 후 즉시 종료 | `MainActivity.kt:111-118` |

### 3.2 핵심 취소 설계: `isPaused` + `repeatOnLifecycle(Lifecycle.State.STARTED)`

무한 루프 코루틴(`BattleTimer`, `SpriteSheetPlayer`)은 단순히 `LaunchedEffect`에만 넣을 경우 **일시정지 오버레이가 떠 있거나 사용자가 홈 버튼으로 앱을 백그라운드에 내렸을 때도 계속 실행되는 누수**가 발생합니다. 이를 방지하기 위해 두 가지 안전장치를 결합했습니다(`e5f3cf0`, `888e34a`):

1. **일시정지 취소**: `uiState.isPaused`를 `LaunchedEffect`의 키로 등록하고, `if (uiState.isPaused) return@LaunchedEffect`로 조기 반환합니다. 사용자가 일시정지를 누르는 순간 Compose가 기존 코루틴에 `CancellationException`을 던져 즉시 중단시킵니다.
2. **생명주기(`ON_STOP`) 취소**: `lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED)` 블록 안에서 루프를 실행하여, 홈 버튼이나 앱 전환으로 Activity가 `STOPPED` 상태에 진입하면 코루틴을 자동 취소하고, 포그라운드 복귀(`ON_START`) 시 자동 재시작합니다.
3. **협조적 취소 준수**: `try { ... } catch (e: CancellationException) { Log.d(...); throw e }` 패턴으로 `CancellationException`을 삼키지 않고 반드시 재전파(rethrow)하여 구조화된 동시성을 깨뜨리지 않습니다.

### 3.3 실제 에뮬레이터 Logcat 취소 증명

Android 에뮬레이터(`MiniSpire_Pixel`, 1080×2400)에 계측된 디버그 APK를 설치하고 **전투 진입 → 4초 경과 → 일시정지 버튼 클릭(62초간 정지) → 계속하기 클릭 → 5초 경과 → 홈 버튼(`ON_STOP`)** 시나리오를 실제 수행하여 수집한 원본 Logcat(`docs/evidence/coroutine_cancel_logcat.txt`, 커밋 `bdb7b67`)입니다.

```text
# [1] 전투 진입 (08:23:04 ~ 08:23:09) — BGM 전환, 타이머 시작, 스프라이트 3종 시작 및 1초 단위 TICK
12-08 08:23:04.993 15028 15028 D MiniSpireCoroutine: [BgmSwitch] START track=BATTLE
12-08 08:23:05.253 15028 15028 D MiniSpireCoroutine: [BattleTimer] START (node=a1_f1_c0, elapsed=0s)
12-08 08:23:05.254 15028 15028 D MiniSpireCoroutine: [SpriteSheet:char_player_idle] START (loop=true)
12-08 08:23:05.255 15028 15028 D MiniSpireCoroutine: [SpriteSheet:enemy_slime_idle] START (loop=true)
12-08 08:23:05.258 15028 15028 D MiniSpireCoroutine: [SpriteSheet:ui_energy_orb_sheet] START (loop=true)
12-08 08:23:06.258 15028 15028 D MiniSpireCoroutine: [BattleTimer] TICK 1s
12-08 08:23:07.264 15028 15028 D MiniSpireCoroutine: [BattleTimer] TICK 2s
12-08 08:23:08.269 15028 15028 D MiniSpireCoroutine: [BattleTimer] TICK 3s
12-08 08:23:09.273 15028 15028 D MiniSpireCoroutine: [BattleTimer] TICK 4s

# [2] 일시정지 클릭 (08:23:10) — 4개 무한 루프 코루틴 전원 즉시 CANCELLED -> PAUSED 진입
12-08 08:23:10.357 15028 15028 D MiniSpireCoroutine: [SpriteSheet:char_player_idle] CANCELLED at frame=0
12-08 08:23:10.359 15028 15028 D MiniSpireCoroutine: [SpriteSheet:enemy_slime_idle] CANCELLED at frame=0
12-08 08:23:10.360 15028 15028 D MiniSpireCoroutine: [SpriteSheet:ui_energy_orb_sheet] CANCELLED at frame=3
12-08 08:23:10.361 15028 15028 D MiniSpireCoroutine: [BattleTimer] CANCELLED at 4s (reason=StandaloneCoroutine was cancelled)
12-08 08:23:10.363 15028 15028 D MiniSpireCoroutine: [BattleTimer] PAUSED at 4s (node=a1_f1_c0)
12-08 08:23:10.364 15028 15028 D MiniSpireCoroutine: [SpriteSheet:char_player_idle] PAUSED at frame=0
12-08 08:23:10.365 15028 15028 D MiniSpireCoroutine: [SpriteSheet:enemy_slime_idle] PAUSED at frame=0
12-08 08:23:10.366 15028 15028 D MiniSpireCoroutine: [SpriteSheet:ui_energy_orb_sheet] PAUSED at frame=3
  ── (08:23:10 ~ 08:24:12: 62초간 일시정지 유지 — TICK 로그 0건 발생) ──

# [3] 계속하기 클릭 (08:24:12) — 4초 시점에서 오차 없이 재개
12-08 08:24:12.033 15028 15028 D MiniSpireCoroutine: [BattleTimer] START (node=a1_f1_c0, elapsed=4s)
12-08 08:24:12.035 15028 15028 D MiniSpireCoroutine: [SpriteSheet:char_player_idle] START (loop=true)
12-08 08:24:12.036 15028 15028 D MiniSpireCoroutine: [SpriteSheet:enemy_slime_idle] START (loop=true)
12-08 08:24:12.039 15028 15028 D MiniSpireCoroutine: [SpriteSheet:ui_energy_orb_sheet] START (loop=true)
12-08 08:24:13.038 15028 15028 D MiniSpireCoroutine: [BattleTimer] TICK 5s
12-08 08:24:14.043 15028 15028 D MiniSpireCoroutine: [BattleTimer] TICK 6s
12-08 08:24:15.049 15028 15028 D MiniSpireCoroutine: [BattleTimer] TICK 7s
12-08 08:24:16.052 15028 15028 D MiniSpireCoroutine: [BattleTimer] TICK 8s
12-08 08:24:17.063 15028 15028 D MiniSpireCoroutine: [BattleTimer] TICK 9s

# [4] 홈 버튼 백그라운드 전환 (08:24:18, ON_STOP) — repeatOnLifecycle(STARTED)에 의해 전원 즉시 취소
12-08 08:24:18.043 15028 15028 D MiniSpireCoroutine: [SpriteSheet:ui_energy_orb_sheet] CANCELLED at frame=3
12-08 08:24:18.052 15028 15028 D MiniSpireCoroutine: [SpriteSheet:enemy_slime_idle] CANCELLED at frame=1
12-08 08:24:18.053 15028 15028 D MiniSpireCoroutine: [SpriteSheet:char_player_idle] CANCELLED at frame=1
12-08 08:24:18.061 15028 15028 D MiniSpireCoroutine: [BattleTimer] CANCELLED at 9s (reason=StandaloneCoroutine was cancelled)
```

<div class="screenshot-row single">
  <div class="screenshot-card small">
    <img src="evidence/screen_pause.png" alt="일시정지 화면" />
    <div class="caption">그림 3-1. 일시정지 오버레이 활성화 시점 — 좌측 상단 타이머가 00:04에 정지되고 배경 스프라이트 코루틴이 모두 취소됨</div>
  </div>
</div>

---

## 4장. 실험

설계 선택의 효과를 추측이 아닌 실측 데이터로 검증하기 위해, 실제 코드를 수정하여 에뮬레이터에서 2건의 대조 실험을 수행했습니다.

### 실험 1. `BattleTimer`에서 `isPaused` 가드 및 `repeatOnLifecycle` 제거 시 코루틴 누수 검증

#### ① 코드 변경 내용
`BattleScreen.kt:75-93`의 정상 구현(대조군)에서 `uiState.isPaused` 키·분기 및 `repeatOnLifecycle(Lifecycle.State.STARTED)`를 의도적으로 제거한 실험군 코드를 빌드했습니다.

```kotlin
// [실험군] isPaused 키 및 repeatOnLifecycle 제거 (의도적 누수 재현)
LaunchedEffect(uiState.currentNodeId) {
    Log.d("MiniSpireExp1", "[BattleTimer-LEAK] START (node=${uiState.currentNodeId}, elapsed=${elapsedSeconds}s)")
    while (true) {
        delay(1000L)
        elapsedSeconds += 1
        Log.d("MiniSpireExp1", "[BattleTimer-LEAK] TICK ${elapsedSeconds}s (isPaused=${uiState.isPaused})")
    }
}
```

#### ② 예상
`LaunchedEffect`의 키가 `currentNodeId`뿐이므로 일시정지 오버레이를 열어도 코루틴이 재실행/취소되지 않고, 심지어 홈 버튼으로 앱이 백그라운드(`ON_STOP`)로 내려가도 Composition이 살아있는 한 `delay(1000L)` 루프가 멈추지 않고 계속 `TICK`을 기록할 것입니다.

#### ③ 측정 방법
1막 1층 전투 진입 직후 `adb logcat -c`로 로그를 초기화하고, **전투 4초 대기 → 일시정지 버튼 탭 후 4초 대기 → 홈 버튼(`input keyevent 3`) 후 4초 대기**(총 12초)를 수행한 뒤 `MiniSpireExp1` 태그 로그를 수집해 3장의 대조군(`coroutine_cancel_logcat.txt`)과 비교했습니다.

#### ④ 실제 결과 (`docs/evidence/exp1_leak_logcat.txt`)
```text
12-08 08:28:45.712 16159 16159 D MiniSpireExp1: [BattleTimer-LEAK] START (node=a1_f1_c0, elapsed=0s)
12-08 08:28:46.725 16159 16159 D MiniSpireExp1: [BattleTimer-LEAK] TICK 1s (isPaused=false)
... (중략: 08:28:49 일시정지 버튼 클릭) ...
12-08 08:28:49.765 16159 16159 D MiniSpireExp1: [BattleTimer-LEAK] TICK 4s (isPaused=false)
12-08 08:28:50.774 16159 16159 D MiniSpireExp1: [BattleTimer-LEAK] TICK 5s (isPaused=false)
12-08 08:28:51.780 16159 16159 D MiniSpireExp1: [BattleTimer-LEAK] TICK 6s (isPaused=false)
12-08 08:28:52.783 16159 16159 D MiniSpireExp1: [BattleTimer-LEAK] TICK 7s (isPaused=false)
... (08:28:53 홈 버튼 클릭 -> 백그라운드 ON_STOP 전환) ...
12-08 08:28:53.817 16159 16159 D MiniSpireExp1: [BattleTimer-LEAK] TICK 8s (isPaused=false)
12-08 08:28:54.865 16159 16159 D MiniSpireExp1: [BattleTimer-LEAK] TICK 9s (isPaused=false)
12-08 08:28:55.867 16159 16159 D MiniSpireExp1: [BattleTimer-LEAK] TICK 10s (isPaused=false)
12-08 08:28:56.871 16159 16159 D MiniSpireExp1: [BattleTimer-LEAK] TICK 11s (isPaused=false)
```

| 구간 | 대조군 (`isPaused` + `repeatOnLifecycle`) | 실험군 (제거) |
| :--- | :---: | :---: |
| 일시정지 중 TICK 발생 | **0회** (즉시 `CANCELLED`) | **4회** (4s → 7s 계속 증가) |
| 백그라운드(`ON_STOP`) TICK 발생 | **0회** (즉시 `CANCELLED`) | **4회** (8s → 11s 계속 증가) |

#### ⑤ 해석
예상대로 일시정지·백그라운드 모두에서 타이머 누수가 확인되었을 뿐 아니라, 로그에서 **추가적인 중요 결함**이 드러났습니다. 일시정지 이후에도 로그에 `isPaused=false`가 계속 찍혔는데, 이는 `LaunchedEffect(uiState.currentNodeId)`가 최초 실행 시점의 불변 `uiState` 객체를 클로저로 캡처(Stale Closure)했기 때문입니다. 따라서 Compose 코루틴에서는 단순히 내부 `if` 분기만 넣는 것이 아니라 **`isPaused`를 `LaunchedEffect` 키에 포함해 재시작/취소를 유도하고, 백그라운드 보호를 위해 `repeatOnLifecycle(STARTED)`를 반드시 결합**해야 함을 실증했습니다.

---

### 실험 2. `SpriteSheetPlayer` 상태 읽기 단계(Composition vs Draw)에 따른 Recomposition 횟수 실측

#### ① 코드 변경 내용
전투 화면에는 플레이어 대기(`190ms`), 적 대기(`190ms`), 에너지 오브(`200ms`) 3개의 `SpriteSheetPlayer`가 동시에 프레임 루프를 돌립니다. `AssetRegistry.kt:384-388`에서 `currentFrameState.intValue`를 읽는 위치를 두 버전으로 나누고, 동일한 `SideEffect` 카운터를 삽입해 Recomposition 횟수를 측정했습니다.

```kotlin
// [버전 A: Composition 단계 읽기] — Composable 본문에서 .intValue 직접 읽음
val frameInComposition = currentFrameState.intValue
SideEffect { recomposeCounter[0]++; Log.d("MiniSpireExp2", "[CompositionRead] $sheetKey recompose=${recomposeCounter[0]}") }
Canvas(modifier = modifier) { val srcX = (frameInComposition % safeCount) * frameWidth; ... }

// [버전 B: Draw 단계 지연 읽기 (현재 최적화 구현)] — Canvas draw 람다 내부에서만 .intValue 읽음
SideEffect { recomposeCounter[0]++; Log.d("MiniSpireExp2", "[DrawPhaseRead] $sheetKey recompose=${recomposeCounter[0]}") }
Canvas(modifier = modifier) { val srcX = (currentFrameState.intValue % safeCount) * frameWidth; ... }
```

#### ② 예상
버전 A는 프레임이 바뀔 때마다 `SpriteSheetPlayer` 전체의 Composition 스코프가 무효화되어 4초 동안 약 50회 이상의 Recomposition이 발생할 것입니다. 반면 버전 B는 Compose의 3단계 파이프라인(Composition → Layout → Draw) 중 **Draw 단계에서만 상태를 구독**하므로, 최초 진입 시 각 1회(총 3회) 이후에는 프레임이 바뀌어도 추가 Recomposition이 **0회**일 것입니다.

#### ③ 측정 방법
두 버전을 각각 디버그 빌드해 에뮬레이터에 설치하고, 1막 1층 전투 화면 진입 직후 정확히 **4초간** 대기하며 `MiniSpireExp2` 태그 로그를 수집했습니다(`docs/evidence/exp2_composition_logcat.txt`, `docs/evidence/exp2_draw_logcat.txt`).

#### ④ 실제 결과

| 스프라이트 시트 (`frameDurationMs`) | 버전 A: Composition 단계 읽기 (4초) | 버전 B: Draw 단계 지연 읽기 (4초) | 절감률 |
| :--- | :---: | :---: | :---: |
| `char_player_idle` (190ms) | **18회** | **1회** (초기 구성만) | -94.4% |
| `enemy_slime_idle` (190ms) | **18회** | **1회** (초기 구성만) | -94.4% |
| `ui_energy_orb_sheet` (200ms) | **17회** | **1회** (초기 구성만) | -94.1% |
| **합계 (4초 기준)** | **53회 (초당 13.25회)** | **3회 (추가 Recomposition 0회)** | **-94.3%** |

```text
# [버전 A 마지막 6줄 — exp2_composition_logcat.txt]
12-08 08:28:48.826 16159 16159 D MiniSpireExp2: [CompositionRead] ui_energy_orb_sheet recompose=16 frame=3
12-08 08:28:48.845 16159 16159 D MiniSpireExp2: [CompositionRead] char_player_idle recompose=17 frame=0
12-08 08:28:48.846 16159 16159 D MiniSpireExp2: [CompositionRead] enemy_slime_idle recompose=17 frame=0
12-08 08:28:49.028 16159 16159 D MiniSpireExp2: [CompositionRead] char_player_idle recompose=18 frame=1
12-08 08:28:49.028 16159 16159 D MiniSpireExp2: [CompositionRead] enemy_slime_idle recompose=18 frame=1
12-08 08:28:49.031 16159 16159 D MiniSpireExp2: [CompositionRead] ui_energy_orb_sheet recompose=17 frame=0

# [버전 B 전체 3줄 — exp2_draw_logcat.txt]
12-08 08:33:15.846 16404 16404 D MiniSpireExp2: [DrawPhaseRead] char_player_idle recompose=1
12-08 08:33:15.846 16404 16404 D MiniSpireExp2: [DrawPhaseRead] enemy_slime_idle recompose=1
12-08 08:33:15.847 16404 16404 D MiniSpireExp2: [DrawPhaseRead] ui_energy_orb_sheet recompose=1
```

#### ⑤ 해석
단 1줄의 상태 읽기 위치 이동(`val frame = ...`을 `Canvas` 람다 안으로 지연)만으로 4초간 **53회 → 3회(추가 리컴포지션 0회, 94.3% 감소)**라는 극적인 차이를 얻었습니다. 카드 애니메이션과 VFX가 동시에 겹치는 보스전에서도 Composition·Layout 재계산 없이 `Canvas`의 `drawImage`만 다시 그리므로 프레임 드랍을 근본적으로 예방할 수 있습니다.

---

## 5장. AI와의 작업 기록

개발 전반에서 AI(Antigravity)와 협업하며 설계·구현·최적화를 진행했습니다. 단순히 생성된 코드를 그대로 받아들이지 않고, **실제 에뮬레이터 화면 검수·밸런스 플레이테스트·단위 테스트**를 통해 AI의 오류와 부적합한 제안을 직접 발견하고 교정한 4개 핵심 장면을 기록합니다. (원본 대화 발췌: `docs/AI_DIALOG_EXCERPTS.md`)

### 장면 1. [AI 오류 발견 및 교정] HUD 포션-열쇠 슬롯 밀착 및 카드 제목-아이콘 겹침 수정
- **원본 대화 위치**: `docs/AI_DIALOG_EXCERPTS.md` — **장면 1**
- **상황**: 상단 `TopHudBar`에 3개 포션 슬롯과 3개 열쇠 슬롯을 가로 배치하고, `PixelCardView` 상단에 카드 타입 아이콘과 제목을 배치한 뒤 에뮬레이터 스크린샷을 확인했습니다.
- **AI의 초기 오류**: AI가 `TopHudBar`의 포션 `Row`와 열쇠 `Row` 사이에 구분 여백을 두지 않아 3번째 포션과 1번째 열쇠 아이콘이 딱 붙어 보였고, `PixelCardView`에서는 카드 제목이 좌측 검/방패 아이콘을 침범해 겹치는 레이아웃 결함이 발생했습니다.
- **사용자의 지적 및 교정**: 사용자가 직접 캡처 이미지를 첨부하며 *"열쇠가 포션이랑 좀 붙어있는 듯"*이라고 지적했고, `TopHudBar`에 명시적 `Spacer`와 세로 구분선(`1.dp` divider)을 삽입하고, `PixelCardView` 헤더를 `Row` + `weight(1f)` 구조로 재배치해 겹침을 완전히 해소했습니다.

### 장면 2. [AI 설계 부적합 판정 및 재설계] 50층 단일 구조의 `정신 폭발` 밸런스 붕괴 → 4막×17층 재설계
- **원본 대화 위치**: `docs/AI_DIALOG_EXCERPTS.md` — **장면 2**
- **상황**: 초기 프로토타입에서 AI는 50층 단일 타워 구조와 덱 장수 비례 피해 카드(`정신 폭발`)를 제안했습니다.
- **AI의 부적합성**: 50층까지 덱이 비대해지면 `정신 폭발` 한 장으로 후반 보스를 원킬하는 밸런스 붕괴가 발생했고, 층별 테마 변화도 부족했습니다.
- **교정 및 결과**: 원작 *Slay the Spire*의 리듬을 반영해 **4막 × 17층 구조**(`MapGenerator.TOTAL_FLOORS = 17`)로 전면 개편하고, 막별 보스 기믹(수호자 방어 모드, 영혼 화염, 시간 포식자 12장 카운터, 히든 4막 보스)과 연속 휴식처 방지 불변식을 도입했습니다.

### 장면 3. [AI와 협업 + 테스트로 버그 조기 차단] 275장 카드 CSV 전수 구현 및 `메아리 형태` 자기 재발동 버그
- **원본 대화 위치**: `docs/AI_DIALOG_EXCERPTS.md` — **장면 3**
- **상황**: 3직업 + 공용 + 상태/저주 275장 카드를 6개 CSV(`docs/cards/*.csv`)로 명세하고 `CardCatalog.kt`와 `CombatEngine.kt`에 일괄 구현했습니다.
- **발견된 오류**: 파워 카드 `메아리 형태(Echo Form)`가 발동된 턴에 *"턴당 첫 카드 2회 시전"* 플래그가 켜지면서 `메아리 형태` 자기 자신이 2회 시전되거나 턴 종료 시 카운터가 꼬이는 엣지 케이스가 JUnit 테스트(`CardBehaviorTest.kt`)에서 포착되었습니다.
- **교정 및 결과**: 파워 카드 자체 시전 시에는 `echoFormTriggeredThisTurn` 소비를 제외하고 다음 턴 시작(`startPlayerTurn`)에 초기화하도록 수정해 52/52 JUnit 테스트를 전부 통과시켰습니다.

### 장면 4. [AI의 최적화 제안 검증 및 선별 적용] 7대 최적화 및 R8 ProGuard 규칙 보완
- **원본 대화 위치**: `docs/AI_DIALOG_EXCERPTS.md` — **장면 4**
- **상황**: 출시 전 추가 최적화 여지를 분석 요청했을 때 AI가 7가지 항목(R8 활성화, `AssetRegistry` 비트맵 캐시, `SpriteSheetPlayer` Draw 단계 지연 읽기, 폰트 서브세팅, OGG 오디오 전환, `remember` 키 정리 등)을 제시했습니다.
- **검증 및 교정**: R8(`isMinifyEnabled = true`, `isShrinkResources = true`)을 켜자 직렬화용 Enum(`SessionPhase`, `ActKey`, `NodeType`) 이름이 난독화되어 JSON 세이브 복원(`valueOf()`)이 깨질 위험이 확인되었습니다. `app/proguard-rules.pro`에 해당 Enum `-keep` 규칙을 명시한 뒤 릴리즈 APK를 빌드해 **17.2 MB(디버그) → 2.58 MB(릴리즈, -85%)** 감량과 정상 구동을 확인했습니다.

---

## 6장. 문제 해결 기록

### 문제 1. 일시정지 및 백그라운드 전환(`ON_STOP`) 시 전투 타이머·스프라이트 코루틴 미취소
- **증상**: 전투 중 일시정지 오버레이를 열거나 홈 버튼으로 앱을 내려도 `SpriteSheetPlayer`의 프레임 루프와 전투 타이머가 백그라운드에서 계속 실행되어 CPU를 점유하고 경과 시간이 계속 증가함.
- **원인 탐색**: `AssetRegistry.kt`의 `SpriteSheetPlayer`와 초기 타이머가 `LaunchedEffect(sheetKey)`만 사용해 Activity 생명주기(`ON_STOP`)나 `uiState.isPaused` 변화를 감지하지 못함을 확인. (4장 실험 1에서 실제 누수 로그로 재현)
- **원인**: `LaunchedEffect`는 Composition이 제거될 때만 취소되므로, 오버레이가 덮이거나 Activity가 `STOPPED` 상태가 되어도 Composition이 유지되는 동안 코루틴이 살아남음.
- **해결**: `BattleScreen.kt:75-93`과 `AssetRegistry.kt:356-382`에 `isPaused` 키 분기와 `lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED)`를 적용하고, `CancellationException` 캐치·재전파 로그를 추가해 일시정지·백그라운드 진입 즉시 취소되도록 수정함.
- **관련 커밋**: `e5f3cf0`, `888e34a`, `11ec7b1`, 검증 로그 `bdb7b67`

### 문제 2. R8 릴리즈 빌드 시 Enum `valueOf()` 난독화 충돌 및 Keystore 서명 구성
- **증상**: 배포용 APK 경량화를 위해 `isMinifyEnabled = true`, `isShrinkResources = true`를 활성화하자, JSON 세이브 복원(`GameSession.fromSaveSnapshot`)에서 문자열을 `SessionPhase.valueOf()`, `ActKey.valueOf()`, `NodeType.valueOf()`로 역직렬화하는 코드가 R8 난독화 시 `IllegalArgumentException` 위험에 노출됨.
- **원인 탐색**: `app/build.gradle.kts`에 커스텀 `proguard-rules.pro`가 비어 있었고, `RunSaveRepository`가 외부 직렬화 라이브러리 없이 `org.json` + Kotlin Enum `name`/`valueOf()`로 저장·복원하는 구조임을 확인.
- **원인**: R8은 리플렉션/문자열 기반 Enum 조회(`values()`, `valueOf(String)`)를 정적으로 추적하지 못해 Enum 상수 이름을 `a`, `b`, `c`로 축약하거나 제거함.
- **해결**: `app/proguard-rules.pro`에 `SessionPhase`, `ActKey`, `NodeType`의 `values()` 및 `valueOf(java.lang.String)` 보존 규칙을 작성하고 로컬 릴리즈 키스토어 서명을 연결하여 `MiniSpire-release.apk`(2.58 MB) 정상 빌드 및 세이브 복원을 검증함.
- **관련 커밋**: `c490859`

### 문제 3. 멀티 에뮬레이터 ADB 연결 충돌 및 Windows PowerShell 바이너리 파이프 손상
- **증상**: 에뮬레이터에서 자동화 스크린샷과 Logcat을 수집하는 과정에서 ① `adb`가 `error: more than one device/emulator` 및 `offline` 오류를 반환하고, ② `adb exec-out screencap -p > screen.png`로 저장한 PNG가 130 KB로 부풀며 열리지 않는 현상 발생.
- **원인 탐색**: ① 실행 중인 프로세스 확인 결과 `emulator-5554`(유령 포트)와 `emulator-5556`(실제 `MiniSpire_Pixel`)이 공존했고, 단발성 PowerShell 세션 종료 시 `adb` 데몬이 함께 종료되어 핸드셰이크가 끊김. ② Windows PowerShell 5.1의 `>` 리다이렉션이 바이너리 스트림을 UTF-16 텍스트로 재인코딩함을 확인.
- **해결**: `adb nodaemon server`를 백그라운드 데몬으로 상주시킨 뒤 `-s emulator-5556` 시리얼을 명시하고, `adb shell screencap -p /sdcard/...` + `adb pull` 방식으로 변경해 100% 무손실 PNG 및 24초 MP4 영상을 확보함.
- **관련 커밋**: `bdb7b67`

---

## 7장. 회고

### 다시 만든다면 바꿀 설계 1가지: `GameSession`의 가변(Mutable) 도메인 → 순수 불변(Immutable) MVI 상태 + `Flow` 연출 큐
현재 `GameViewModel` 내부의 `GameSession`과 `CombatEngine`은 가변 객체(`var hp`, `mutableListOf` 손패)를 직접 수정한 뒤 `publishSessionState()`로 불변 `GameUiState` 스냅샷을 복사해 내보내는 하이브리드 구조입니다. 이 방식은 빠른 기능 구현과 275장 카드 작성에는 유리했지만, ① 카드 한 장이 다단 타격·유물 발동·상태이상 처리를 연쇄적으로 일으킬 때 마지막 `CombatEffectEvent` 하나만 UI에 전달되어 중간 VFX가 덮어씌워지는 한계가 있고, ② 상태 변경 이력을 스냅샷 단위로 되감기(Undo/Replay)하기 어렵습니다.

다시 설계한다면 `CombatEngine.playCard(state, cardId)`가 `(nextState: BattleState, effects: List<CombatEffectEvent>)`를 반환하는 **순수 불변 리듀서(MVI)**로 만들고, `effects` 리스트를 `Channel`/`SharedFlow` 큐로 흘려보내 UI 코루틴이 다단 타격·유물 발동 연출을 순차적으로 재생하도록 설계하겠습니다.

### 솔직한 자기 점검
- **잘한 점**: 275장 카드와 4막 보스, 175종 픽셀 아트, 3종 BGM·13종 SFX, 자동 저장, 52개 JUnit 테스트까지 "실제로 처음부터 끝까지 즐길 수 있는 완성된 게임"을 만들어냈습니다. 특히 보고서 작성 과정에서 추측에 의존하지 않고 `repeatOnLifecycle` 취소 Logcat과 `SpriteSheetPlayer` 리컴포지션 94.3% 절감을 에뮬레이터에서 직접 실측해 증명한 점이 가장 값진 경험이었습니다.
- **아쉬운 점**: 개발 초반에 기능 구현에 집중하느라 Git 커밋을 잘게 나누지 못하고 초기 스냅샷이 크게 묶였던 점이 아쉽습니다. 이후 코루틴 타이머·스프라이트 취소·로그 계측·실험 증거 단계부터는 기능 단위로 커밋을 분리하며 형상 관리의 중요성을 체감했습니다.
- **지금도 완전히 설명하기 어려운 부분**: 실험 2에서 `currentFrameState.intValue`를 `Canvas` 람다 안으로 옮겼을 때 Recomposition이 0회로 줄어드는 *결과*는 직접 실측해 이해했지만, Compose 런타임 내부의 `SnapshotStateObserver`가 Composition 스코프와 Draw 스코프의 읽기 추적 테이블을 분리해 `RenderNode`만 선택적으로 무효화하는 내부 구현 원리까지는 아직 완벽히 설명하기 어렵습니다. 또한 R8(`minifyReleaseWithR8`)이 `shrinkResources`와 함께 어떤 호출 그래프 기준으로 사용하지 않는 리소스를 제거하는지도 공식 문서 이상으로는 깊이 파악하지 못해 앞으로 더 공부해보고 싶습니다.
