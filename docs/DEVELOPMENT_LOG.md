# Mini Spire — 작업 진행 기록 (`DEVELOPMENT_LOG.md`)

**프로젝트명**: Mini Spire (안드로이드 세로형 로그라이크 덱빌딩 게임)  
**GitHub 저장소 (Public)**: https://github.com/xkqtnpsqudwk/mini-spire  
**기술 스택**: Kotlin 2.2 · Jetpack Compose (Material 3) · Gradle (AGP 9.5) · Aseprite · JUnit 4  
**최종 산출물**: `MiniSpire-release.apk` (`2.58 MB`, R8 최적화·서명 완료) · `MiniSpire_Final_Report.pdf` · `MiniSpire_demo.mp4` · JUnit **52/52 통과**

---

## 단계별 개발 진행 기록

### Phase 1. 게임 기획, Figma UI 시안 및 코어 엔진 구축
- **OOP 4대 원칙 기반 순수 Kotlin 도메인 설계**: `Combatant`, `Player`, `Enemy`, `Card`, `Deck`, `BattleEngine`, `GameSession`, `MapGenerator`, `Relic`, `StatusEffect` 계층 분리
- **Aseprite 픽셀아트 파이프라인 구축**: 코드 내 도형 드로잉 대신 모든 UI/캐릭터/적/카드/VFX를 Aseprite로 제작하고 `FilterQuality.None`으로 선명하게 렌더링 (`AssetRegistry.kt`)
- **기본 게임 루프 완성**: 타이틀 → 직업 선택 → 분기형 맵 → 턴제 전투 → 보상 → 휴식처 → 상점 → 결과/전적 화면 및 하드웨어 뒤로가기 일시정지 메뉴(`PauseMenuOverlay`) 구현
- **9-Slice `PixelPanel` & 가독성 개선**: 패널 높이 변화 시 테두리 왜곡을 제거하고 버튼 텍스트 대비 및 상점 레이아웃 정렬 수정

### Phase 2. 4막 보스 기믹·애니메이션 & 히든 4막 시스템
- **4종 막 보스 고유 기믹 구현** (`Enemy.kt`, `BossGimmickTest.kt`):
  - 1막 *첨탑의 가디언*: 누적 30 피해 시 방어 태세 변신(전용 스프라이트 전환 + 방어도 + 가시)
  - 2막 *심연의 수집가*: 영혼 불꽃 3중첩 대저주 의식 (한 턴 15 피해로 방해 가능)
  - 3막 *시간의 포식자*: 12장 카드 시계(시간 왜곡으로 강제 턴 종료 + 힘/방어 강화)
  - 히든 4막 *첨탑의 심장*: 죽음의 고동(카드 사용마다 피해) + 무적 장벽(턴당 40 피해 상한)
- **히든 4막 비공개 연출**: 3종 열쇠(붉은·초록·푸른 열쇠) 조건을 UI에서 직접 스포일러하지 않고, 첫 열쇠 발견 전까지 HUD 슬롯을 숨김 처리

### Phase 3. 275장 마스터 카드 카탈로그 설계 및 전량 구현
- **6개 분리 CSV 시트 설계** (`docs/cards/`, UTF-8-BOM, 총 275장):
  - `01_knight_cards.csv` (75장) · `02_rogue_cards.csv` (75장) · `03_mage_cards.csv` (75장)
  - `04_shared_colorless_cards.csv` (30장) · `05_status_cards.csv` (8장) · `06_curse_cards.csv` (12장)
- **단계별 구현 및 전용 전투 VFX 시트 제작**:
  1. **공용 30장 + 상태이상 8장 + 저주 12장** (`SharedCards.kt`, `StatusAndCurseCards.kt`) + 전용 VFX 8종 + 상태/저주 카드 프레임
  2. **아이언나이트 75장** (`KnightCards.kt`) — 소멸·자해·방어·이중타격 훅 + 전용 VFX 6종
  3. **섀도우어쌔신 75장** (`RogueCards.kt`) — 단검·맹독·버리기(`onDiscarded`)·무형/회피 훅 + 전용 VFX 6종
  4. **비전위자드 75장** (`MageCards.kt`) — 번개·서리·파워·메아리·마력 완충·이중 시전 훅 + 전용 VFX 6종
- **직업 카드 분리**: 직업 전용 카드와 공용 유틸리티 카드를 `CardAffiliation`으로 엄격히 분리

### Phase 4. 사운드/BGM, 275장 도감, 24종 유물 확장 및 앱 브랜딩
- **사운드 & BGM (`SoundManager.kt`)**:
  - 다크 판타지 칩튠 BGM 3종(타이틀/맵, 일반전투, 보스전) + 유니티 에셋 스토어에서 선별·최적화한 효과음 13종(22050Hz 모노 PCM) 연동
  - 타이틀 & 일시정지 메뉴에 **실시간 BGM/SFX 볼륨 슬라이더(0~100%) + 원터치 음소거** 추가
- **유물 24종 확장 (`Relic.kt`)**: 기본 3 · 일반 9 · 고급 7 · 희귀 3 · 보스 2종 + Aseprite 신규 유물 아이콘 12종 등록
- **첨탑 도감 (`CompendiumScreen.kt`)**: 275장 카드(소속/타입 필터 + 강화 미리보기 + 상세 팝업) + 24종 유물 + 8종 포션 도감 완성
- **브랜딩 & UI 디테일**: 앱 이름 `Mini Spire` 변경, Aseprite 432×432 Adaptive 런처 아이콘 적용, 카드 헤더 아이콘/이름 겹침 수정, HUD 유물·포션·열쇠 구분선 추가

### Phase 5. 자동 저장/이어하기, 소형 픽셀 폰트 & 슬더슬 밸런스 튜닝
- **자동 저장 & 이어하기 (`RunSaveRepository.kt`)**: 진행 중인 런 전체 상태를 JSON으로 영속화, 타이틀 화면 `이어하기` 버튼 및 요약 정보 표시
- **3단계 한글 픽셀 폰트 도입**: 대형 제목(`NeoDunggeunmo`), 본문(`Galmuri11`), 카드 소형 텍스트(`Galmuri9`) 적용으로 작은 글씨 가독성 대폭 향상
- **슬더슬(Ascension 0) 기준 밸런스 정합화**:
  - 등급별 드랍 확률표 적용 (`일반 60/37/3%`, `엘리트 50/40/10%`, `보스 희귀 100%`, `상점 직업 2 + 공용 1`)
  - 막당 **17층** 구성(16층 휴식 · 17층 보스), 상점 카드 제거 비용 점진 상승(`75→100→125G`), 막 클리어 HP 전회복, 직업별 HP/시작 덱 조정
  - 직업명 통일 (`아이언나이트` · `섀도우어쌔신` · `비전위자드`) 및 전반적 게임 안내 문구 개선

### Phase 6. 5대 핵심 시스템 확장 (포션 · 이벤트 · UX · 몬스터 · 승천)
- **포션 시스템 (`Potion.kt`)**: 8종 물약 + HUD 3슬롯 벨트 + 전투 드랍/상점 판매 + Aseprite 아이콘 8종
- **미지(`?`) 랜덤 이벤트 (`RandomEvent.kt`, `EventScreen`)**: 10종 선택지 이벤트 + `?` 맵 노드 아이콘
- **전투 UX & 보스 보상**: 뽑을/버린 더미 카드 열람 팝업, 상태이상 툴팁 팝업, 실시간 공격 피해 미리보기, 1·2막 보스 처치 후 **희귀 카드 3택 + 보스 유물 선택** `BossRewardScreen`
- **막별 신규 몬스터 6종**: 광신도·턱벌레(1막), 심연 백부장·어둠의 암살자(2막), 비전 파수꾼·공허의 기사(3막) + Aseprite 4프레임 아이들 시트 6종 (누적 **175 PNG**)
- **승천(Ascension) 0~5단계**: 클리어 시 순차 해금, 단계별 난이도 페널티 및 전적·저장 연동

### Phase 7. 7대 성능·용량 최적화 및 최종 릴리즈 빌드
- **런타임 최적화**: 전역 `ImageBitmap` 캐시, 17층 맵 `graphicsLayer` 리컴포지션 제거, `SpriteSheetPlayer` Draw-Only 격리, 전투 중 자동 저장 스로틀링, 보상 풀 캐싱
- **APK 경량화**: 미사용 `appcompat`/XML `material` 제거, BGM OGG Vorbis 압축(-84%), `Galmuri9/11` 한글/영문/기호 서브셋팅(-51%), R8 코드·리소스 축소(`isMinifyEnabled`, `isShrinkResources`)
- **결과**: 최종 서명 APK 용량 **`17.27 MB` → `2.58 MB` (-85% 절감)**, 전체 **52/52 JUnit 테스트 통과**, 실기/에뮬레이터 설치 및 실행 검증 완료
