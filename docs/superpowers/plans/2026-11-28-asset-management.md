# 자산 관리 (1단계) Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 가계부 단위로 계좌별 월 잔액을 직접 기록하고, 순자산과 최근 12개월 추이를 보여 준다.

**Architecture:** 기존 `monthly_budgets`(월 단위 upsert)와 `categories`(비활성화 삭제) 패턴을 그대로 따르는 새 `asset` 도메인을 추가한다. 순자산은 저장하지 않고, 활성 계좌의 잔액 기록을 한 번에 읽어 메모리에서 계산한다(계좌 수십 개, 잔액 수백 건 규모). 프론트는 `/assets` 화면 하나와 대시보드 한 줄을 추가한다.

**Tech Stack:** Kotlin 2.1, Spring Boot 3.4, JPA, PostgreSQL 16, Flyway / React 19, TypeScript 5.8, React Query 5, Tailwind v4, recharts

**Spec:** `docs/superpowers/specs/2026-11-28-asset-management-design.md` (4장)

## Global Constraints

- DB 변경은 Flyway `V11__add_assets.sql` 한 파일. `ddl-auto=validate`이므로 엔티티와 컬럼이 정확히 맞아야 한다. 기존 테이블은 바꾸지 않는다.
- 금액은 `BIGINT`(Kotlin `Long`), 원 단위, 0 이상. 대출도 양수로 저장한다.
- 모든 자산 API는 `budgetBookService.validateMembership(bookId, memberId)`를 먼저 호출한다.
- 오류는 `CoreException(ErrorType.X)`로 던진다.
- 백엔드 테스트는 JUnit 5 + AssertJ, 서비스·파사드는 `IntegrationTest`, 컨트롤러는 `E2ETest` 상속. DB는 Testcontainers 실물, mock 금지.
- 계층 순서: `domain` → `application`(Facade, DTO) → `interfaces`(Controller). 구현체는 `infrastructure`.
- 프론트 순서: `api/` → `types/` → `hooks/` → 화면. Tailwind 유틸리티만, 경로 별칭 `@/`, 금액은 `formatCurrency`, 화면 문구는 한국어.
- 거래 내역과 잔액을 연동하지 않는다. 메뉴 구조를 바꾸지 않는다(항목 1개 추가만).
- 커밋은 저장소 주인의 커밋 규칙을 따른다: 메시지 초안과 파일 목록을 보여 주고 승인받은 뒤, 파일을 하나씩 `git add` 하고 커밋한다. `Co-Authored-By`·AI 문구 금지, 푸시 금지.

## Review Focus

설계 문서가 직접 말하지 않지만 실제 사용에서 걸릴 가능성이 높은 것. 각 항목의 테스트는 해당 태스크에 들어 있다.

1. 계좌 명의자인 멤버가 가계부를 나가거나 내보내진다 → 오류 없이 처리되고 그 계좌는 "공동"으로 남는다. (Task 3)
2. 자산 계좌가 있는 가계부를 삭제한다 → 외래 키 오류 없이 삭제된다. (Task 3)
3. 다른 가계부의 계좌 id로 수정·잔액 입력을 시도한다 → 404. (Task 1, 3)
4. 잔액 음수, 월 0 또는 13, 빈 계좌 이름 → 400. (Task 1, 3)
5. 계좌가 하나도 없는 가계부, 그리고 1월 기준 조회(전월이 전년 12월) → 요약은 전부 0, 추이는 12건이 연도를 넘어 이어진다. (Task 2)

---

## File Structure

**Backend** (`api/src/main/kotlin/com/moasallim/api/`)

| 파일 | 책임 |
|---|---|
| `resources/db/migration/V11__add_assets.sql` | 테이블 2개 (설계 4.3의 SQL 그대로) |
| `domain/asset/AssetType.kt` | 종류 6개와 부채 여부 |
| `domain/asset/AssetAccount.kt` | 계좌 엔티티, 수정·비활성화·명의 해제 |
| `domain/asset/AssetBalance.kt` | 월 잔액 엔티티 |
| `domain/asset/AssetAccountRepository.kt`, `AssetBalanceRepository.kt` | 저장소 인터페이스 |
| `domain/asset/NetWorth.kt` | 계산 결과 값 객체 |
| `domain/asset/AssetService.kt` | 계좌 CRUD, 잔액 upsert, 순자산 계산 |
| `infrastructure/asset/*` | JPA 저장소 2개와 구현체 2개 |
| `application/asset/AssetFacade.kt` + `request/`, `response/` | 멤버십 검증, DTO 변환 |
| `interfaces/api/asset/AssetController.kt` | REST 7개 |
| `support/error/ErrorType.kt` (수정) | `ASSET_ACCOUNT_NOT_FOUND` 추가 |
| `application/budgetbook/BudgetBookFacade.kt` (수정) | 가계부 삭제·멤버 제거 시 자산 정리 |

**Frontend** (`view/src/`)

| 파일 | 책임 |
|---|---|
| `types/asset.ts`, `api/assets.ts`, `hooks/useAssets.ts` | 타입, 호출, React Query 훅 |
| `pages/AssetsPage.tsx` | 자산 화면 |
| `App.tsx`, `components/common/Header.tsx` (수정) | 경로와 메뉴 1개 추가 |
| `pages/DashboardPage.tsx` (수정) | 순자산 한 줄 |

---

### Task 1: 계좌와 월 잔액 저장

**Files:**
- Create: `api/src/main/resources/db/migration/V11__add_assets.sql`
- Create: `domain/asset/{AssetType,AssetAccount,AssetBalance,AssetAccountRepository,AssetBalanceRepository,AssetService}.kt`
- Create: `infrastructure/asset/{AssetAccountJpaRepository,AssetAccountRepositoryImpl,AssetBalanceJpaRepository,AssetBalanceRepositoryImpl}.kt`
- Modify: `support/error/ErrorType.kt` — `SPENDING_GOAL_NOT_FOUND` 블록 뒤에 추가
- Test: `api/src/test/kotlin/com/moasallim/api/domain/asset/AssetServiceTest.kt`

**Interfaces:**
- Consumes: `CoreException`, `ErrorType`
- Produces:

```kotlin
enum class AssetType(val isLiability: Boolean) {
    DEPOSIT(false), SAVINGS(false), INVESTMENT(false), REAL_ESTATE(false), OTHER(false), LOAN(true)
}

// AssetAccount: id, budgetBookId, name, type, ownerMemberId: Long?, sortOrder, isActive, createdAt, updatedAt
// AssetBalance: id, assetAccountId, year, month, amount, updatedAt

class AssetService {
    fun createAccount(budgetBookId: Long, name: String, type: AssetType, ownerMemberId: Long?): AssetAccount
    fun getActiveAccounts(budgetBookId: Long): List<AssetAccount>            // sortOrder, id 오름차순
    fun getAccount(budgetBookId: Long, assetId: Long): AssetAccount         // 없거나 다른 가계부이거나 비활성 → ASSET_ACCOUNT_NOT_FOUND
    fun updateAccount(budgetBookId: Long, assetId: Long, name: String, type: AssetType, ownerMemberId: Long?, sortOrder: Int): AssetAccount
    fun deactivateAccount(budgetBookId: Long, assetId: Long)
    fun setBalance(budgetBookId: Long, assetId: Long, year: Int, month: Int, amount: Long): AssetBalance
}

ErrorType.ASSET_ACCOUNT_NOT_FOUND(HttpStatus.NOT_FOUND, "ASSET_ACCOUNT_NOT_FOUND", "자산 계좌를 찾을 수 없습니다.")
```

`ownerMemberId`는 `budget_book_members.id`다(`transactions.member_id`와 같은 기준). 그 멤버가 이 가계부 소속인지는 Task 3의 파사드가 검증한다.

- [ ] **Step 1: 실패하는 테스트 작성** — `AssetServiceTest : IntegrationTest()`. `setUp`은 `MonthlyBudgetServiceTest`와 같이 멤버와 가계부 2개(`bookId`, `otherBookId`)를 만든다.

```kotlin
@Test @DisplayName("계좌를 만들면 활성 계좌 목록에 나온다")
fun createAccount() {
    val account = assetService.createAccount(bookId, "생활비 통장", AssetType.DEPOSIT, null)
    val accounts = assetService.getActiveAccounts(bookId)
    assertThat(accounts).extracting("id").containsExactly(account.id)
    assertThat(accounts[0].ownerMemberId).isNull()
    assertThat(accounts[0].isActive).isTrue()
}

@Test @DisplayName("같은 달 잔액을 다시 넣으면 덮어쓴다")
fun setBalanceOverwrites() {
    val id = assetService.createAccount(bookId, "생활비 통장", AssetType.DEPOSIT, null).id!!
    val first = assetService.setBalance(bookId, id, 2026, 11, 3_000_000)
    val second = assetService.setBalance(bookId, id, 2026, 11, 3_200_000)
    assertThat(second.id).isEqualTo(first.id)
    assertThat(second.amount).isEqualTo(3_200_000)
}

@Test @DisplayName("비활성화한 계좌는 목록에서 빠지고 잔액 기록은 남는다")
fun deactivateKeepsBalances() {
    val id = assetService.createAccount(bookId, "청약", AssetType.SAVINGS, null).id!!
    assetService.setBalance(bookId, id, 2026, 9, 12_000_000)
    assetService.deactivateAccount(bookId, id)
    assertThat(assetService.getActiveAccounts(bookId)).isEmpty()
    assertThat(assetBalanceRepository.findAllByAssetAccountIdIn(listOf(id))).hasSize(1)
}

@Test @DisplayName("다른 가계부의 계좌 id로는 찾을 수 없다")
fun otherBookAccountNotFound() {
    val id = assetService.createAccount(otherBookId, "남의 통장", AssetType.DEPOSIT, null).id!!
    assertThatThrownBy { assetService.setBalance(bookId, id, 2026, 11, 1) }
        .isInstanceOf(CoreException::class.java).extracting("errorType").isEqualTo(ErrorType.ASSET_ACCOUNT_NOT_FOUND)
    assertThatThrownBy { assetService.updateAccount(bookId, id, "x", AssetType.DEPOSIT, null, 0) }
        .isInstanceOf(CoreException::class.java).extracting("errorType").isEqualTo(ErrorType.ASSET_ACCOUNT_NOT_FOUND)
}

@Test @DisplayName("잘못된 입력은 BAD_REQUEST")
fun invalidInput() {
    val id = assetService.createAccount(bookId, "통장", AssetType.DEPOSIT, null).id!!
    listOf(
        { assetService.setBalance(bookId, id, 2026, 11, -1) },
        { assetService.setBalance(bookId, id, 2026, 0, 100) },
        { assetService.setBalance(bookId, id, 2026, 13, 100) },
        { assetService.createAccount(bookId, "  ", AssetType.DEPOSIT, null) },
        { assetService.createAccount(bookId, "가".repeat(51), AssetType.DEPOSIT, null) },
    ).forEach { call ->
        assertThatThrownBy { call() }.isInstanceOf(CoreException::class.java)
            .extracting("errorType").isEqualTo(ErrorType.BAD_REQUEST)
    }
}
```

- [ ] **Step 2: 실패 확인** — `cd api && ./gradlew test --tests "*AssetServiceTest"` → 컴파일 오류(`AssetService` 없음)로 FAIL.

- [ ] **Step 3: 구현**
  - `V11__add_assets.sql`: 설계 문서 4.3의 SQL을 그대로 쓴다.
  - 엔티티는 `Category`·`MonthlyBudget`과 같은 모양(`companion object { fun create(...) }`). `AssetAccount`에 `update(name, type, ownerMemberId, sortOrder)`, `deactivate()`, `clearOwner()`. `type`은 `var`(종류 수정 허용).
  - 입력 검증은 엔티티의 `create`/`update`/`updateAmount`에서 한다: 이름 `trim()` 후 1~50자, 잔액 0 이상, 월 1~12. 위반 시 `CoreException(ErrorType.BAD_REQUEST)`.
  - 저장소 인터페이스에 필요한 메서드: `AssetAccountRepository { save, findById, findAllByBudgetBookIdAndIsActiveTrue, findAllByOwnerMemberId, deleteAllByBudgetBookId }`, `AssetBalanceRepository { save, findByAssetAccountIdAndYearAndMonth, findAllByAssetAccountIdIn, deleteAllByAssetAccountIdIn }`. 뒤의 세 개(`findAllByOwnerMemberId`, 두 `deleteAll…`)는 Task 3에서 쓴다.
  - `setBalance`는 `MonthlyBudgetService.setMonthlyBudget`과 같은 upsert.

- [ ] **Step 4: 통과 확인** — `./gradlew test --tests "*AssetServiceTest"` → 5건 PASS.

- [ ] **Step 5: 커밋** — `feat(api): 자산 계좌와 월 잔액 저장 추가`

---

### Task 2: 순자산 요약과 추이 계산

**Files:**
- Create: `domain/asset/NetWorth.kt`
- Modify: `domain/asset/AssetService.kt`
- Test: `api/src/test/kotlin/com/moasallim/api/domain/asset/AssetNetWorthTest.kt`

**Interfaces:**
- Consumes: Task 1의 `AssetService`, 두 저장소
- Produces:

```kotlin
data class NetWorth(
    val year: Int, val month: Int,
    val totalAssets: Long, val totalLiabilities: Long, val netWorth: Long,
    val accounts: List<AccountBalance>,          // getActiveAccounts 와 같은 순서
)
data class AccountBalance(val account: AssetAccount, val amount: Long, val balanceYear: Int?, val balanceMonth: Int?)

class AssetService {
    fun getNetWorth(budgetBookId: Long, year: Int, month: Int): NetWorth
    fun getNetWorthTrend(budgetBookId: Long, year: Int, month: Int): List<NetWorth>   // 12건, 오래된 달부터, 마지막이 (year, month)
}
```

- [ ] **Step 1: 실패하는 테스트 작성** — `AssetNetWorthTest : IntegrationTest()`

```kotlin
@Test @DisplayName("순자산 = 자산 합 - 대출 합")
fun netWorth() {
    val deposit = account("생활비", AssetType.DEPOSIT); val loan = account("전세대출", AssetType.LOAN)
    assetService.setBalance(bookId, deposit, 2026, 11, 173_400_000)
    assetService.setBalance(bookId, loan, 2026, 11, 50_000_000)
    val nw = assetService.getNetWorth(bookId, 2026, 11)
    assertThat(nw.totalAssets).isEqualTo(173_400_000)
    assertThat(nw.totalLiabilities).isEqualTo(50_000_000)
    assertThat(nw.netWorth).isEqualTo(123_400_000)
}

@Test @DisplayName("그 달 잔액이 없으면 이전 가장 최근 값을 쓰고, 이후 달 값은 쓰지 않는다")
fun carryForward() {
    val id = account("청약", AssetType.SAVINGS)
    assetService.setBalance(bookId, id, 2026, 7, 10_000_000)
    assetService.setBalance(bookId, id, 2026, 9, 12_000_000)
    assetService.setBalance(bookId, id, 2026, 12, 99_000_000)
    val row = assetService.getNetWorth(bookId, 2026, 11).accounts.single()
    assertThat(row.amount).isEqualTo(12_000_000)
    assertThat(row.balanceYear).isEqualTo(2026); assertThat(row.balanceMonth).isEqualTo(9)
}

@Test @DisplayName("이전 잔액이 하나도 없는 계좌는 0이고 연·월이 null")
fun noBalanceYet() {
    account("새 통장", AssetType.DEPOSIT)
    val row = assetService.getNetWorth(bookId, 2026, 11).accounts.single()
    assertThat(row.amount).isZero(); assertThat(row.balanceYear).isNull(); assertThat(row.balanceMonth).isNull()
}

@Test @DisplayName("비활성 계좌는 과거 달을 포함해 모든 달에서 빠진다")
fun inactiveExcludedEverywhere() {
    val id = account("해지한 적금", AssetType.SAVINGS)
    assetService.setBalance(bookId, id, 2026, 5, 5_000_000)
    assetService.deactivateAccount(bookId, id)
    assertThat(assetService.getNetWorth(bookId, 2026, 5).netWorth).isZero()
    assertThat(assetService.getNetWorthTrend(bookId, 2026, 11)).allMatch { it.netWorth == 0L }
}

@Test @DisplayName("추이는 12건이고 연도를 넘어 오래된 달부터 나온다")
fun trendAcrossYears() {
    val id = account("생활비", AssetType.DEPOSIT)
    assetService.setBalance(bookId, id, 2025, 12, 1_000_000)
    assetService.setBalance(bookId, id, 2026, 2, 3_000_000)
    val trend = assetService.getNetWorthTrend(bookId, 2026, 3)
    assertThat(trend).hasSize(12)
    assertThat(trend.first().year to trend.first().month).isEqualTo(2025 to 4)
    assertThat(trend.last().year to trend.last().month).isEqualTo(2026 to 3)
    assertThat(trend.map { it.netWorth }.takeLast(4)).containsExactly(1_000_000, 1_000_000, 3_000_000, 3_000_000)
    assertThat(trend.first().netWorth).isZero()
}

@Test @DisplayName("계좌가 없는 가계부는 전부 0이고 추이는 12건")
fun emptyBook() {
    val nw = assetService.getNetWorth(bookId, 2026, 1)
    assertThat(nw.netWorth).isZero(); assertThat(nw.accounts).isEmpty()
    assertThat(assetService.getNetWorthTrend(bookId, 2026, 1)).hasSize(12)
}
```

(`account(name, type)`은 `assetService.createAccount(bookId, name, type, null).id!!`를 돌려주는 테스트 내부 도우미.)

- [ ] **Step 2: 실패 확인** — `./gradlew test --tests "*AssetNetWorthTest"` → `getNetWorth` 없음으로 FAIL.

- [ ] **Step 3: 구현** — 활성 계좌를 읽고 `findAllByAssetAccountIdIn`으로 잔액 전체를 한 번에 읽는다. 달 비교는 `year * 12 + month` 정수로 한다. 계좌별로 "기준 달 이하 중 최댓값"의 잔액을 고른다. `getNetWorthTrend`도 잔액을 한 번만 읽고 12개 달에 같은 계산을 적용한다(달마다 DB를 다시 읽지 않는다).

- [ ] **Step 4: 통과 확인** — `./gradlew test --tests "*AssetNetWorthTest"` → 6건 PASS.

- [ ] **Step 5: 커밋** — `feat(api): 순자산 요약 및 12개월 추이 계산 추가`

---

### Task 3: API와 가계부 정리 연동

**Files:**
- Create: `application/asset/AssetFacade.kt`
- Create: `application/asset/request/{AssetAccountCreateRequest,AssetAccountUpdateRequest,AssetBalanceRequest}.kt`
- Create: `application/asset/response/{AssetAccountResponse,AssetBalanceResponse,AssetSummaryResponse,AssetTrendResponse}.kt`
- Create: `interfaces/api/asset/AssetController.kt`
- Modify: `domain/asset/AssetService.kt` — `clearOwner`, `deleteAllByBudgetBookId` 추가
- Modify: `application/budgetbook/BudgetBookFacade.kt` — `delete`(54행 부근), 멤버 제거·탈퇴 메서드
- Test: `api/src/test/kotlin/com/moasallim/api/interfaces/api/asset/AssetControllerTest.kt`
- Test: `api/src/test/kotlin/com/moasallim/api/application/budgetbook/BudgetBookFacadeTest.kt` (기존 파일에 2건 추가)

**Interfaces:**
- Consumes: Task 1·2의 `AssetService`, `NetWorth`; `BudgetBookService.validateMembership`, `getBudgetBookMemberById`, `getMembers`
- Produces (JSON 필드 이름이 프론트와의 계약이다):

```kotlin
class AssetService {
    fun clearOwner(bookMemberId: Long)                 // 그 멤버 명의 계좌의 ownerMemberId 를 null 로
    fun deleteAllByBudgetBookId(budgetBookId: Long)    // 잔액 먼저, 계좌 다음
}

data class AssetAccountCreateRequest(val name: String, val type: AssetType, val ownerMemberId: Long? = null)
data class AssetAccountUpdateRequest(val name: String, val type: AssetType, val ownerMemberId: Long? = null, val sortOrder: Int = 0)
data class AssetBalanceRequest(val amount: Long)

data class AssetAccountResponse(val id: Long, val name: String, val type: AssetType, val ownerMemberId: Long?, val ownerNickname: String?, val sortOrder: Int)
data class AssetBalanceResponse(val assetId: Long, val year: Int, val month: Int, val amount: Long)
data class AssetSummaryResponse(
    val year: Int, val month: Int,
    val netWorth: Long, val totalAssets: Long, val totalLiabilities: Long,
    val previousNetWorth: Long, val change: Long,
    val accounts: List<Account>,
) { data class Account(val id: Long, val name: String, val type: AssetType, val ownerMemberId: Long?, val ownerNickname: String?,
                       val balance: Long, val balanceYear: Int?, val balanceMonth: Int?) }
data class AssetTrendResponse(val year: Int, val month: Int, val netWorth: Long, val totalAssets: Long, val totalLiabilities: Long)
```

| Method | Path (`/api/v1/budget-books/{bookId}/assets` 기준) | 응답 |
|---|---|---|
| POST | `` | 200 `AssetAccountResponse` |
| GET | `` | 200 `List<AssetAccountResponse>` |
| PATCH | `/{assetId}` | 200 `AssetAccountResponse` |
| DELETE | `/{assetId}` | 204 |
| PUT | `/{assetId}/balances/{year}/{month}` | 200 `AssetBalanceResponse` |
| GET | `/summary?year=&month=` | 200 `AssetSummaryResponse` |
| GET | `/trend?year=&month=` | 200 `List<AssetTrendResponse>` |

- `previousNetWorth`는 전월(1월이면 전년 12월)의 `getNetWorth().netWorth`, `change = netWorth - previousNetWorth`.
- `ownerMemberId`가 있으면 그 `BudgetBookMember`가 이 `bookId` 소속인지 확인하고, 아니면 `BUDGET_BOOK_MEMBER_NOT_FOUND`.
- `ownerNickname`은 `BudgetBookFacade.getMembers`가 화면용 이름을 고르는 것과 같은 규칙을 쓴다.
- 응답 상태 코드는 `CategoryController`의 생성·삭제와 다르면 그쪽 관례를 따르고 표를 고친다.

- [ ] **Step 1: 실패하는 테스트 작성** — `AssetControllerTest : E2ETest()` (`MonthlyBudgetControllerTest`와 같은 `setUp`). 기대 값:

```kotlin
@Test @DisplayName("계좌 생성 후 목록 조회")           // POST → GET, $.length()==1, $[0].name=="생활비 통장", $[0].type=="DEPOSIT"
@Test @DisplayName("잔액 입력 후 요약에 반영")          // DEPOSIT 3_200_000 + LOAN 1_000_000 (2026/11), 전월 DEPOSIT 3_000_000
    // summary?year=2026&month=11 → netWorth 2_200_000, totalAssets 3_200_000, totalLiabilities 1_000_000,
    //                              previousNetWorth 3_000_000, change -800_000, accounts.length()==2
@Test @DisplayName("추이는 12건")                      // trend?year=2026&month=11 → $.length()==12, $[11].month==11
@Test @DisplayName("계좌 삭제 후 목록과 요약에서 빠짐")  // DELETE 204 → GET length 0, summary.netWorth 0
@Test @DisplayName("멤버가 아니면 403")                // 다른 멤버가 만든 가계부의 bookId 로 GET → status 403, $.code=="BUDGET_BOOK_ACCESS_DENIED"
@Test @DisplayName("다른 가계부의 계좌 id 는 404")       // PUT balances → 404
@Test @DisplayName("음수 잔액과 13월은 400")            // PUT amount=-1 → 400, PUT .../2026/13 → 400
@Test @DisplayName("이 가계부 멤버가 아닌 명의자는 404") // POST ownerMemberId=다른 가계부의 bookMember id → 404
```

오류 응답의 JSON 모양(`$.code` 경로)은 기존 `ControllerAdvice`와 다른 컨트롤러 테스트에서 확인해 맞춘다. 403 테스트용 "다른 멤버의 가계부"는 `MemberRepository`로 멤버를 하나 더 저장하고 `BudgetBookFacade.create(그멤버Id, …)`로 만든다.

`BudgetBookFacadeTest`에 추가:

```kotlin
@Test @DisplayName("자산 계좌와 잔액이 있는 가계부도 삭제된다")
    // 계좌 생성 + 잔액 입력 → budgetBookFacade.delete(bookId, ownerId) 가 예외 없이 끝나고 getActiveAccounts(bookId) 가 비어 있다
@Test @DisplayName("계좌 명의자인 멤버를 내보내면 그 계좌는 공동이 된다")
    // 두 번째 멤버 참여 → 그 bookMember 를 owner 로 계좌 생성 → 내보내기 → 예외 없음, 계좌의 ownerMemberId == null, 계좌는 여전히 활성
```

- [ ] **Step 2: 실패 확인** — `./gradlew test --tests "*AssetControllerTest" --tests "*BudgetBookFacadeTest"` → 새 테스트 FAIL(컨트롤러 없음 / 외래 키 위반).

- [ ] **Step 3: 구현** — 파사드는 `MonthlyBudgetFacade`, 컨트롤러는 `MonthlyBudgetController` 모양. `BudgetBookFacade.delete`에 `assetService.deleteAllByBudgetBookId(bookId)`를 `budgetBookService.delete` 앞에 넣는다. 멤버 제거·탈퇴는 `budget_book_members` 행을 지우기 전에 `assetService.clearOwner(bookMember.id)`를 호출한다(호출 위치가 `BudgetBookService` 안이면 파사드에서 대상 `BudgetBookMember`를 먼저 찾아 호출한다).

- [ ] **Step 4: 통과 확인** — `./gradlew test` → 전체 PASS (기존 113건 + 신규).

- [ ] **Step 5: 커밋** — `feat(api): 자산 API 추가 및 가계부 삭제·멤버 제거 연동`

---

### Task 4: 자산 화면

**Files:**
- Create: `view/src/types/asset.ts`, `view/src/api/assets.ts`, `view/src/hooks/useAssets.ts`, `view/src/pages/AssetsPage.tsx`
- Modify: `view/src/App.tsx` — `/annual` 라우트 뒤에 `/assets` 추가(`ProtectedRoute`로 감싼다)
- Modify: `view/src/components/common/Header.tsx:6-16` — `NAV_ITEMS`에서 `대시보드` 다음에 `{ path: '/assets', label: '자산' }`

**Interfaces:**
- Consumes: Task 3의 JSON 계약, `useMembers(bookId)`(`BudgetBookMemberResponse.id`가 `ownerMemberId`), `useBudgetBookContext().currentBookId`, `formatCurrency`
- Produces:

```ts
export type AssetType = 'DEPOSIT' | 'SAVINGS' | 'INVESTMENT' | 'REAL_ESTATE' | 'OTHER' | 'LOAN';
export const ASSET_TYPE_LABELS: Record<AssetType, string> = {
  DEPOSIT: '입출금', SAVINGS: '예·적금', INVESTMENT: '투자', REAL_ESTATE: '부동산·보증금', OTHER: '기타', LOAN: '대출',
};
// AssetAccountResponse, AssetAccountRequest, AssetSummaryResponse, AssetSummaryAccount, AssetTrendResponse — Task 3 DTO 와 같은 필드

export function useAssetSummary(bookId: number | null, year: number, month: number)   // queryKey ['assetSummary', bookId, year, month]
export function useAssetTrend(bookId: number | null, year: number, month: number)     // queryKey ['assetTrend', bookId, year, month]
export function useCreateAsset(bookId: number | null)
export function useUpdateAsset(bookId: number | null)
export function useDeleteAsset(bookId: number | null)
export function useSetAssetBalance(bookId: number | null)   // mutate({ assetId, year, month, amount })
```

모든 뮤테이션은 성공 시 `['assetSummary', bookId]`, `['assetTrend', bookId]`를 무효화한다.

화면 동작(설계 4.5):
- 위쪽에 월 이동(◀ ▶), 순자산과 전월 대비 증감(늘면 ▲, 줄면 ▼, 같으면 표시 없음), 자산 합과 부채 합.
- 최근 12개월 순자산 막대 그래프(recharts, x축 `M월`).
- 계좌 목록은 `ASSET_TYPE_LABELS` 순서로 종류별 묶음. 계좌가 없는 종류는 숨긴다. 각 줄: 이름, 명의(`ownerNickname`, 없으면 "공동"), 잔액, 수정 버튼.
- 잔액 수정은 그 줄에서 바로 입력하고 저장한다. 저장 대상은 화면에서 선택한 달이다.
- `balanceYear/Month`가 선택한 달과 다르면 `9월값`(연도가 다르면 `2025년 12월값`), 둘 다 null이면 `미입력`을 작게 표시한다.
- 계좌 추가·수정은 이름, 종류, 명의(공동 + 멤버 목록)를 받는다. 삭제는 확인 후 실행한다.
- 계좌가 하나도 없으면 "계좌를 추가해 자산 관리를 시작하세요" 안내와 추가 버튼만 보인다.
- `currentBookId`가 없으면 `/books`로 보낸다(다른 페이지와 동일).

- [ ] **Step 1: 타입·호출·훅 작성** — `api/budgets.ts`, `hooks/useBudget.ts`와 같은 모양.
- [ ] **Step 2: `AssetsPage.tsx`와 라우트·메뉴 추가** — 레이아웃과 스타일은 `GoalsPage.tsx`를 기준으로 맞춘다.
- [ ] **Step 3: 빌드 확인** — `cd view && npx tsc --noEmit -p . && npm run build` → 오류 없이 끝난다.
- [ ] **Step 4: 직접 확인** — `cd api && ./gradlew bootRun`, `cd view && npm run dev` 후 `http://localhost:3000/assets`에서:
  1. 입출금 계좌와 대출 계좌를 추가한다 → 목록에 종류별로 나온다.
  2. 이번 달 잔액을 넣는다 → 순자산이 (입출금 − 대출)로 바뀌고 그래프 마지막 막대가 바뀐다.
  3. ▶로 다음 달로 간다 → 같은 금액이 `N월값` 표시와 함께 보인다.
  4. 계좌를 삭제한다 → 목록과 순자산에서 빠진다.

  로그인에는 `set -a; source api/.env.local; set +a`로 구글 로그인 값을 불러와야 한다. 확인한 화면을 캡처해 보고에 첨부한다.
- [ ] **Step 5: 커밋** — `feat(view): 자산 화면 추가`

---

### Task 5: 대시보드 순자산 한 줄

**Files:**
- Modify: `view/src/pages/DashboardPage.tsx` — `QuickInput` 바로 위(140행 부근)

**Interfaces:**
- Consumes: `useAssetSummary(bookId, year, month)`(페이지가 이미 가진 `year`, `month`), `formatCurrency`, `react-router-dom`의 `Link`

- [ ] **Step 1: 구현** — `순자산 ₩123,400,000 ▲ ₩2,100,000` 한 줄. 전체가 `/assets`로 가는 링크다. 요약의 `accounts`가 비어 있으면 금액 대신 "자산 계좌를 추가해 보세요"를 보여 준다. 로딩 중에는 이 줄을 그리지 않는다.
- [ ] **Step 2: 빌드 확인** — `cd view && npx tsc --noEmit -p . && npm run build` → 오류 없음.
- [ ] **Step 3: 직접 확인** — 대시보드에서 한 줄이 보이고, 누르면 자산 화면으로 가고, 자산 화면에서 잔액을 바꾼 뒤 돌아오면 숫자가 바뀌어 있다.
- [ ] **Step 4: 커밋** — `feat(view): 대시보드에 순자산 요약 추가`

---

## 완료 기준 대응표

| 설계 4.1 완료 기준 | 검증 |
|---|---|
| 1 계좌 생성 → 목록 | Task 1 `createAccount`, Task 3 "계좌 생성 후 목록 조회" |
| 2 잔액 입력·덮어쓰기 | Task 1 `setBalanceOverwrites`, Task 3 "잔액 입력 후 요약에 반영" |
| 3 순자산 = 자산 − 대출 | Task 2 `netWorth` |
| 4 이전 값 사용 / 미입력 | Task 2 `carryForward`, `noBalanceYet` |
| 5 최근 12개월 추이 | Task 2 `trendAcrossYears`, Task 3 "추이는 12건" |
| 6 삭제 시 제외, 기록 보존 | Task 1 `deactivateKeepsBalances`, Task 2 `inactiveExcludedEverywhere` |
| 7 비멤버 거부 | Task 3 "멤버가 아니면 403" |
| 8 자산 화면 | Task 4 Step 3~4 (빌드 + 직접 확인) |
| 9 대시보드 한 줄 | Task 5 Step 2~3 (빌드 + 직접 확인) |

## 이번 계획에 넣지 않은 것

- 가계부 삭제 시 정기지출·목표·관리비 등 다른 신규 기능의 데이터가 정리되지 않는 기존 문제. 자산만 처리한다.
- 프론트 테스트 도구 도입.
