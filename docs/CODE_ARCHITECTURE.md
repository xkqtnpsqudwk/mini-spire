# Mini Spire — 소스 코드 세부 설명서 (`CODE_ARCHITECTURE.md`)

본 문서는 **Mini Spire** 안드로이드 프로젝트의 패키지 구조, 객체지향(OOP) 4대 원칙 적용 내역, 핵심 클래스별 상세 동작 원리를 설명합니다.

---

## 1. 전체 계층 구조 (3-Tier Clean Architecture)

```mermaid
flowchart TD
    UI["UI Layer (Jetpack Compose)<br/>MainActivity · Screens · Components · AssetRegistry · SoundManager"]
    VM["Presentation Layer<br/>GameViewModel (StateFlow&lt;GameUiState&gt;)"]
    DATA["Data Layer<br/>RunRecordRepository · RunSaveRepository (SharedPreferences JSON)"]
    DOMAIN["Domain Layer (Pure Kotlin, Android 무의존)<br/>GameSession · BattleEngine · Deck · Card(275) · Relic(24) · Potion(8) · Enemy(13) · MapNode(6)"]

    UI --> VM
    VM --> DOMAIN
    VM --> DATA
    DOMAIN --> DATA
```

- **`domain/` (순수 Kotlin)**: Android 프레임워크(`Context`, `View` 등)에 전혀 의존하지 않아 JVM JUnit 테스트(52개)로 100% 독립 검증이 가능합니다.
- **`data/` (영속성)**: `SharedPreferences` + `org.json`을 사용해 모험 전적, 승천 해금 단계, 진행 중인 런 자동 저장 스냅샷을 저장/복원합니다.
- **`ui/` (Jetpack Compose)**: 단방향 데이터 흐름(UDF)으로 `GameViewModel`의 `StateFlow<GameUiState>`를 구독해 모든 화면을 선언적으로 렌더링합니다.

---

## 2. OOP 4대 원칙 적용 상세

### ① 캡슐화 (Encapsulation)
- `Combatant.kt`: `_hp`, `_maxHp`, `_block`, `_statusEffects`를 `private`으로 은닉하고 `takeDamage()`, `gainBlock()`, `addStatus()`, `heal()` 등 유효성 검증이 포함된 메서드로만 상태를 변경합니다.
- `Player.kt`: `_energy`, `_gold`, `_masterDeck`, `_relics`, `_potions`(최대 3슬롯)의 불변성(`List` 복사본 반환)을 유지합니다.
- `Deck.kt`: 뽑을 더미(`_drawPile`), 손패(`_hand`), 버린 더미(`_discardPile`), 소멸 더미(`_exhaustPile`)의 이동·셔플·선천성(Innate)·휘발성(Ethereal) 규칙을 내부에 캡슐화합니다.

### ② 상속 (Inheritance)
- `Combatant` → `Player`, `Enemy` → 일반/엘리트 9종 + 4막 보스 4종 (`GuardianBoss`, `CollectorBoss`, `TimeEaterBoss`, `SpireHeartBoss`)
- `Card` → `AttackCard`, `SkillCard`, `PowerCard`, `StatusCard`, `CurseCard` → 총 **275개 구체 카드 클래스**
- `HeroClass` → `IronKnightHero`(아이언나이트), `ShadowRogueHero`(섀도우어쌔신), `ArcaneMageHero`(비전위자드)
- `MapNode` → `BattleNode`, `EliteNode`, `EventNode`, `RestNode`, `ShopNode`, `BossNode`

### ③ 다형성 (Polymorphism)
- **카드 실행 및 수명주기**: `BattleEngine`은 개별 카드 타입을 `when`으로 분기하지 않고 `card.play(context)`, `card.upgrade()`, `card.onDrawn()`, `card.onExhausted()`, `card.onDiscarded()`, `card.onTurnEndInHand()`를 다형적으로 호출합니다.
- **보스 기믹**: `Enemy`의 `onPlayerTurnStart()`, `onPlayerCardPlayed()`, `takeDamage()`, `activeSpriteKey`, `gimmickBadgeText`를 각 보스 서브클래스가 오버라이드해 4막 보스마다 완전히 다른 기믹과 변신 스프라이트를 구현합니다.
- **유물 & 포션**: 24종 `Relic`의 `onBattleStart/onTurnStart/onCardPlayed/onTurnEnd/onBattleEnd`와 8종 `Potion`의 `useInBattle/useOutOfCombat`이 엔진 루프에 자동 연동됩니다.

### ④ 추상화 (Abstraction)
- `Relic`, `StatusEffect`, `Potion`, `EnemyIntent`, `RunRecordRepository`, `RunSaveRepository`를 인터페이스로 추상화해 테스트용 `InMemory*` 구현체와 실제 Android `SharedPrefs*` 구현체를 쉽게 교체할 수 있습니다.

---

## 3. 패키지 및 파일별 세부 역할

### `domain/card/` (275장 카드 시스템)
| 파일 | 역할 |
|---|---|
| `Card.kt` | 추상 `Card` 기반 클래스, `CardType`, `CardAffiliation`, `CardRarity`, `CardVfxStyle`(51종), `CardAnimMotion`(10종) 정의 |
| `Cards.kt` | 핵심 기본/공용 카드 + `CardCatalog` (275장 O(1) ID 팩토리 `createById`, 슬더슬 등급별 가중치 드랍 테이블 `randomRewardChoices`, 상점 슬롯 분리 `generateShopCards`) |
| `KnightCards.kt` | **아이언나이트** 전용 75장 카드 (힘·방어도·소멸·자해 아키타입) |
| `RogueCards.kt` | **섀도우어쌔신** 전용 75장 카드 (단검·맹독·버리기·회피 아키타입) |
| `MageCards.kt` | **비전위자드** 전용 75장 카드 (번개·서리·파워·이중 시전 아키타입) |
| `SharedCards.kt` | **공용/무색** 30장 유틸리티 카드 (상점 전용 슬롯 등장) |
| `StatusAndCurseCards.kt` | **상태이상** 8장 + **저주** 12장 (뽑기·턴 종료·제거 시 페널티 훅 구현) |

### `domain/engine/` & `domain/model/` (전투·런 엔진)
| 파일 | 역할 |
|---|---|
| `BattleEngine.kt` | 턴제 전투 상태 머신: 턴 시작 → 드로우 → 카드/포션 사용 → 이중 시전/파워 훅 → 턴 종료(중독·연소·폭탄·번개) → 적 의도 실행 → 승패 판정 |
| `BattleContext.kt` | 카드·유물·포션·적이 엔진 내부를 직접 만지지 않고 안전하게 상호작용하도록 제공하는 퍼사드(Facade) |
| `Deck.kt` | 4개 카드 더미 관리, 선천성 첫 패 보장, 덱 소진 시 자동 리셔플, 휘발성 자동 소멸 |
| `GameSession.kt` | 4막 × 17층 전체 런 상태 머신 (`MAP`, `BATTLE`, `REWARD`, `BOSS_REWARD`, `EVENT`, `REST`, `SHOP`, `VICTORY`, `DEFEAT`), 승천 0~5 적용, `toSaveSnapshot()` / `fromSaveSnapshot()` |
| `Combatant.kt` / `Player.kt` | 전투원 공통 스탯(HP·방어도·버퍼·상태이상) 및 플레이어 확장(에너지·골드·마스터 덱·유물·3슬롯 포션) |
| `HeroClass.kt` | 3개 직업 정의 (`IronKnightHero`, `ShadowRogueHero`, `ArcaneMageHero`), 시작 덱·시작 유물·직업 보상 풀 제공 |

### `domain/enemy/`, `domain/map/`, `domain/relic/`, `domain/potion/`, `domain/event/`, `domain/status/`
| 파일 | 역할 |
|---|---|
| `Enemy.kt` / `EnemyIntent.kt` | 9종 일반·엘리트 몬스터 + 4막 보스 기믹 + 승천 난이도 스케일링(`EnemyFactory`) |
| `MapNode.kt` | `MapGenerator`: 막당 17층 분기형 맵 생성 (1층 전투 · 6/12층 상점 · 8/13층 엘리트 · 16층 휴식 · 17층 보스, **연속 휴식처 0회 불변 규칙** 보장) |
| `Relic.kt` | 24종 유물(기본 3 · 일반 9 · 고급 7 · 희귀 3 · 보스 2) 및 `RelicCatalog` |
| `Potion.kt` | 8종 물약(화염·방어·힘·에너지·회복·맹독·신속·약화) 및 `PotionCatalog` |
| `RandomEvent.kt` | 10종 미지(`?`) 리스크-리턴 선택지 이벤트 (`RandomEventCatalog`) |
| `StatusEffect.kt` | 취약·약화·힘·민첩·중독·가시·금속화·면역·마력 완충·망령화·메아리의 형상 등 30+ 상태이상 |

### `data/` (영속성)
| 파일 | 역할 |
|---|---|
| `RunRecordRepository.kt` | 완료된 모험 전적(최대 30건) 및 최대 해금 승천 단계(`0~5`) 저장 |
| `RunSaveRepository.kt` | 진행 중인 런 전체(직업·HP·골드·강화 덱·유물·포션·17층 맵·열쇠·승천)를 JSON으로 자동 저장 및 이어하기 복원 |

### `ui/` (Jetpack Compose & 멀티미디어)
| 파일 | 역할 |
|---|---|
| `MainActivity.kt` | 앱 진입점, 화면 라우팅(`AppScreen`), 하드웨어 뒤로가기(`BackHandler`), BGM/SFX 자동 연동, `onPause()` 자동 저장 |
| `GameViewModel.kt` | `GameSession` ↔ UI 브릿지, `StateFlow<GameUiState>` 발행, 전투 VFX 이벤트 생성, 스로틀링 자동 저장 |
| `AssetRegistry.kt` | 175종 Aseprite PNG 레지스트리, `ConcurrentHashMap<Int, ImageBitmap>` 캐시, `FilterQuality.None` 렌더링, Draw-Only 격리 `SpriteSheetPlayer`, 9-Slice `PixelPanel` |
| `SoundManager.kt` | `MediaPlayer`(OGG 루프 BGM 3종) + `SoundPool`(22050Hz 모노 SFX 13종) + 실시간 볼륨 슬라이더/음소거 저장 |
| `MiniSpireTheme.kt` | 다크 판타지 팔레트 + 3단계 한글 픽셀 폰트(`NeoDunggeunmo` / `Galmuri11` / `Galmuri9`) |
| `GameComponents.kt` | `TopHudBar`(유물·포션·열쇠 구분선), `CombatantDisplay`(애니메이션·VFX·상태이상 툴팁), `PixelCardView`, `DeckViewerDialog` |
| `PauseMenuOverlay.kt` | 일시정지 메뉴 오버레이 + 공용 `AudioVolumeControls` / `AudioSettingsDialog` |
| `screens/*.kt` | 타이틀/전적(`TitleAndHistoryScreens`), 직업/승천 선택(`CharacterSelectScreen`), 17층 맵(`MapScreen`), 전투/실시간 예상피해(`BattleScreen`), 보상/보스보상/이벤트/휴식/상점/결과(`EventAndResultScreens`), 275장·24유물·8포션 도감(`CompendiumScreen`) |

---

## 4. 단위 테스트 구성 (`app/src/test/java/com/example/afinal/domain/`)

총 **52개 JUnit 테스트**로 도메인 규칙을 자동 검증합니다:
- `BattleEngineTest.kt` — 기본 전투 루프, 취약/약화/중독/방어도/드로우/셔플
- `GameSessionAndMapTest.kt` — 17층 맵 불변 규칙(연속 휴식처 0회), 직업 분리, 휴식/상점 흐름
- `BossGimmickTest.kt` — 4막 보스 고유 기믹(가디언 변신, 수집가 영혼불꽃, 시간 포식자 12장 시계, 심장 죽음의 고동/40 상한)
- `SharedStatusCurseTest.kt`, `KnightCardsTest.kt`, `RogueCardsTest.kt`, `MageCardsTest.kt` — 275장 전체 카드 ID/업그레이드 및 핵심 아키타입 콤보 검증
- `RelicExpansionTest.kt`, `CardDropRateTest.kt` — 24종 유물 훅 및 3,000회 통계 드랍률 검증
- `RunSaveAndContinueTest.kt`, `ExpansionFeaturesTest.kt` — 저장/이어하기 라운드트립, 포션·이벤트·신규 몬스터·보스보상·승천 0~5 검증
