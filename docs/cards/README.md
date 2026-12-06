# Mini Spire 마스터 카드 카탈로그 (총 275장)

Slay the Spire의 카드 볼륨(캐릭터당 75장 + 무색 공용 + 상태이상 + 저주)을 기준으로, 구현 전 **6개의 시트(CSV)**로 분리해 설계한 마스터 카드 목록입니다.
모든 CSV 파일은 **UTF-8 with BOM** 인코딩으로 저장되어 Microsoft Excel / Google Sheets에서 한글 깨짐 없이 바로 열립니다.

## 시트별 구성

| 파일명 | 분류 | 카드 수 | 주요 아키타입 / 역할 |
| :--- | :--- | :---: | :--- |
| `01_knight_cards.csv` | 철갑 용사 (`KNIGHT`) | **75장** | 힘 스케일링, 방어도/방패 강타, 자해·흡혈, 소멸 시너지 |
| `02_rogue_cards.csv` | 그림자 도적 (`ROGUE`) | **75장** | 0비용 단검/연타, 중독 스택, 버리기·드로우, 회피·약화 |
| `03_mage_cards.csv` | 비전 마법사 (`MAGE`) | **75장** | 번개·유성 원소 폭딜, 서리·가시 방어, 에너지 증폭, 파워 시너지 |
| `04_shared_colorless_cards.csv` | 공용 / 무색 (`SHARED`) | **30장** | 전 직업 공용 유틸(방어·드로우·에너지·디버프·정화·강화) |
| `05_status_cards.csv` | 상태이상 (`STATUS`) | **8장** | 전투 중 적이 덱/손패에 섞어 넣는 방해 카드 (화상, 어지러움, 상처, 점액, 공허 등) |
| `06_curse_cards.csv` | 저주 (`CURSE`) | **12장** | 마스터 덱에 영구 추가되어 상점 제거가 필요한 패널티 카드 (부상, 후회, 고통, 부패 등) |
| **합계** | | **275장** | 중복 ID 0건, 중복 한글명 0건 |

## CSV 컬럼 명세
`card_id, name_ko, name_en, affiliation, type, rarity, cost, upgraded_cost, base_effect, upgraded_effect, keywords, vfx_style, anim_motion, art_sprite_key, shop_price, implemented`

* `implemented`: 현재 앱에 구현 완료된 카드(`Y`, 26장) vs CSV 기획 완료·구현 예정 카드(`N`, 249장)
* `cost = -1`: 사용 불가(Unplayable) 상태이상/저주 카드
