# Mini Spire — Project Guide (`ANTIGRAVITY.md`)

**Mini Spire** is a portrait-mode Android roguelike deckbuilding game inspired by *Slay the Spire*, built in **Kotlin + Jetpack Compose** (`package com.example.afinal`).

---

## 1. Architecture & OOP Design Rules

The codebase strictly separates pure-Kotlin game logic from Android UI and persistence, adhering to the **4 Pillars of OOP**:

- **Encapsulation**: `Combatant`, `Player`, `Deck`, `BattleEngine`, and `GameSession` guard all mutable state (`hp`, `block`, `energy`, `gold`, `masterDeck`, `relics`, `statusEffects`) behind validated domain methods.
- **Inheritance**:
  - `Combatant` → `Player`, `Enemy` (`SlimeEnemy`, `GoblinEnemy`, `SkeletonKnightElite`, `GuardianBoss`, `CollectorBoss`, `TimeEaterBoss`, `SpireHeartBoss`)
  - `Card` → `AttackCard`, `SkillCard`, `PowerCard`, `StatusCard`, `CurseCard` (275 concrete card classes)
  - `HeroClass` → `IronKnightHero`, `ShadowRogueHero`, `ArcaneMageHero`
  - `MapNode` → `BattleNode`, `EliteNode`, `RestNode`, `ShopNode`, `BossNode`
- **Polymorphism**: `Card.play()`, `Card.upgrade()`, `Card.onDrawn/onExhausted/onDiscarded/onTurnEndInHand`, `StatusEffect` hooks, `Relic` lifecycle hooks (`onBattleStart`, `onTurnStart`, `onCardPlayed`, `onTurnEnd`, `onBattleEnd`), `Enemy.decideNextIntent/onPlayerCardPlayed`, and `MapNode.enter()` execute polymorphically without type-switching in the engine.
- **Abstraction**: `Relic`, `StatusEffect`, `EnemyIntent`, `RunRecordRepository`, and `RunSaveRepository` define clean interfaces decoupled from concrete implementations.

### Package Layout (`app/src/main/java/com/example/afinal/`)
- `domain/card/` — `Card.kt`, `Cards.kt` (`CardCatalog` + rarity drop tables), `KnightCards.kt` (75), `RogueCards.kt` (75), `MageCards.kt` (75), `SharedCards.kt` (30), `StatusAndCurseCards.kt` (8 Status + 12 Curse)
- `domain/status/` — `StatusEffect.kt` (all buff/debuff/archetype status effects)
- `domain/relic/` — `Relic.kt` (`RelicCatalog`, 24 relics across Starter/Common/Uncommon/Rare/Boss)
- `domain/enemy/` — `Enemy.kt` (normal/elite enemies + 4 Act Bosses with unique gimmicks + `EnemyFactory`)
- `domain/intent/` — `EnemyIntent.kt`
- `domain/map/` — `MapNode.kt` (`MapGenerator`: 4 Acts × 17 Floors, strict zero-consecutive-Rest invariant)
- `domain/engine/` — `Deck.kt`, `BattleEngine.kt`, `GameSession.kt` (full run loop + save/restore snapshots)
- `domain/model/` — `Combatant.kt`, `Player.kt`, `HeroClass.kt`, `BattleContext.kt`, `RunRecord.kt`
- `data/` — `RunRecordRepository.kt` (run history), `RunSaveRepository.kt` (auto-save & continue JSON persistence)
- `ui/assets/` — `AssetRegistry.kt` (`ConcurrentHashMap<Int, ImageBitmap>` cache, `PixelImage`, `SpriteSheetPlayer`, 9-slice `PixelPanel`, `PixelButton`)
- `ui/audio/` — `SoundManager.kt` (`MediaPlayer` BGM + `SoundPool` SFX + persistent volume sliders & mute)
- `ui/theme/` — `MiniSpireTheme.kt` (color palette + 3-tier pixel typography)
- `ui/viewmodel/` — `GameViewModel.kt` (`StateFlow<GameUiState>`, combat feedback events, auto-save triggers)
- `ui/components/` — `GameComponents.kt` (`TopHudBar`, `CombatantDisplay`, `PixelCardView`, `DeckViewerDialog`), `PauseMenuOverlay.kt` (pause menu + `AudioVolumeControls`)
- `ui/screens/` — `TitleAndHistoryScreens.kt`, `CharacterSelectScreen.kt`, `MapScreen.kt`, `BattleScreen.kt`, `EventAndResultScreens.kt`, `CompendiumScreen.kt`

---

## 2. Game Systems & Content Inventory

### Playable Hero Classes
| Class | ID | Max HP | Starter Relic | Playstyle |
|---|---|---:|---|---|
| **아이언나이트** (`IronKnightHero`) | `knight` | 80 | 불타는 피 (승리 시 HP +6) | 힘·방어도·소멸·자해 |
| **섀도우어쌔신** (`ShadowRogueHero`) | `rogue` | 70 | 독사의 송곳니 (전투 시작 시 적 중독 3) | 단검·맹독·버리기·회피 |
| **비전위자드** (`ArcaneMageHero`) | `mage` | 75 | 마력의 수정 (첫 턴 에너지 +1, 드로우 +1) | 번개·서리·파워·이중 시전 |

### Master Card Catalog (275 Cards — `docs/cards/`)
- `01_knight_cards.csv` (75), `02_rogue_cards.csv` (75), `03_mage_cards.csv` (75)
- `04_shared_colorless_cards.csv` (30), `05_status_cards.csv` (8), `06_curse_cards.csv` (12)
- **Rarity Distribution**: 11 Basic, 70 Common, 114 Uncommon, 60 Rare, 8 Special, 12 Curse.
- **Drop Tables (`CardCatalog`)**:
  - Normal Battle (3 class cards): Common 60% / Uncommon 37% / Rare 3%
  - Elite Battle (3 class cards): Common 50% / Uncommon 40% / Rare 10%
  - Boss Reward: Rare 100%
  - Shop (3 cards): 2 Class cards (54/37/9%) + 1 Shared/Colorless utility card (75% Uncommon / 25% Rare)
  - Shop Card Removal scales `75G → 100G → 125G → ... (+25G/use)`.

### 4 Acts × 17 Floors & Hidden Act 4
- **Act 1 Boss**: `GuardianBoss` (140 HP) — Mode Shift at 30 cumulative damage (transforms sprite + Block + Thorns).
- **Act 2 Boss**: `CollectorBoss` (200 HP) — Soul Flame 3-stack ritual (disrupted by 15+ damage in one turn).
- **Act 3 Boss**: `TimeEaterBoss` (260 HP) — Time Warp forces turn end on every 12th card played.
- **Hidden Act 4 Boss**: `SpireHeartBoss` (320 HP) — Beat of Death + Invincible (40 HP/turn damage cap).
  - **Design Rule**: Never spoil Hidden Act 4 unlock conditions in UI text. Key icons remain hidden in `TopHudBar` until the first key is discovered.
- Act Boss clear restores **100% HP** (Ascension 0 baseline) and awards a Boss Relic on Act 1 & 2.

---

## 3. Visual Assets, Audio & Typography Conventions

- **No Procedural Sprites**: All visual assets (175 PNGs in `app/src/main/res/drawable-nodpi/`) are authored in **Aseprite** (editable `.aseprite` files live in `assets_src/`, never inside `res/`).
- **Crisp Pixel Rendering**: Always render sprites with `FilterQuality.None` via `PixelImage`, `SpriteSheetPlayer`, or `PixelPanel` in `AssetRegistry.kt` (backed by an in-memory `ImageBitmap` cache).
- **Adaptive Launcher Icon**: `mipmap-anydpi/ic_launcher.xml` & `ic_launcher_round.xml` point to `drawable-nodpi/ic_launcher_bg.png` and `ic_launcher_fg.png` (432×432).
- **3-Tier Korean Pixel Typography (`app/src/main/res/font/`)**:
  - `pixel_font.ttf` (NeoDunggeunmo) → `PixelDisplayFont` (large titles/headlines)
  - `galmuri11.ttf` (Galmuri11) → `PixelBodyFont` (general body, HUD, buttons, relic descriptions)
  - `galmuri9.ttf` (Galmuri9) → `PixelCompactFont` (compact card titles & card descriptions; avoid faux-bold on 9px text)
- **Audio (`app/src/main/res/raw/`)**:
  - 3 looping chiptune BGM tracks (`bgm_title.wav`, `bgm_battle.wav`, `bgm_boss.wav`)
  - 13 SoundPool-optimized SFX (`sfx_*.wav`, 22050Hz mono 16-bit PCM)
  - Live BGM/SFX volume sliders & mute toggles in `TitleScreen` and `PauseMenuOverlay`.

---

## 4. Build, Test & Deploy Commands (Windows)

```powershell
# Run all 49 JUnit unit tests (pure Kotlin domain + save/load + drop-rate stats)
.\gradlew.bat :app:testDebugUnitTest --console=plain

# Build debug APK and export to project root
.\gradlew.bat :app:assembleDebug --console=plain
Copy-Item "app\build\outputs\apk\debug\app-debug.apk" "MiniSpire-debug.apk" -Force

# Install & launch on running Android emulator
& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" -s emulator-5554 install -r "MiniSpire-debug.apk"
& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" -s emulator-5554 shell am start -n com.example.afinal/.MainActivity
```

### Unit Test Suites (`app/src/test/java/com/example/afinal/domain/`)
- `BattleEngineTest.kt`, `GameSessionTest.kt`, `BossGimmickTest.kt`
- `SharedStatusCurseTest.kt`, `KnightCardsTest.kt`, `RogueCardsTest.kt`, `MageCardsTest.kt`
- `RelicExpansionTest.kt`, `RunSaveAndContinueTest.kt`, `CardDropRateTest.kt`
