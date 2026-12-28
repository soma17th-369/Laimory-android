package com.soma369.laimory.feature.settings.viewmodel

import androidx.lifecycle.viewModelScope
import com.soma369.laimory.core.domain.coordinator.TutorialReplayRequests
import com.soma369.laimory.core.domain.helper.AnalyticsHelper
import com.soma369.laimory.core.domain.helper.GlobalLoadingHelper
import com.soma369.laimory.core.domain.helper.MessageHelper
import com.soma369.laimory.core.domain.helper.NavigationHelper
import com.soma369.laimory.core.domain.message.DialogActionStyle
import com.soma369.laimory.core.domain.message.DialogRequest
import com.soma369.laimory.core.domain.message.DialogResult
import com.soma369.laimory.core.domain.message.UserMessage
import com.soma369.laimory.core.domain.model.analytics.AnalyticsCreditEntryPoint
import com.soma369.laimory.core.domain.model.analytics.AnalyticsDedupeKeys
import com.soma369.laimory.core.domain.model.analytics.AnalyticsEvent
import com.soma369.laimory.core.domain.model.analytics.AnalyticsPromptContext
import com.soma369.laimory.core.domain.model.tutorial.Tutorial
import com.soma369.laimory.core.domain.model.user.AccountWithdrawalOutcome
import com.soma369.laimory.core.domain.navigation.CreditPage
import com.soma369.laimory.core.domain.navigation.HomePage
import com.soma369.laimory.core.domain.navigation.InquiryPage
import com.soma369.laimory.core.domain.navigation.LoginPage
import com.soma369.laimory.core.domain.navigation.NoticesPage
import com.soma369.laimory.core.domain.navigation.NotificationSettingsPage
import com.soma369.laimory.core.domain.navigation.ThemeSettingsPage
import com.soma369.laimory.core.domain.navigation.TimelinePage
import com.soma369.laimory.core.domain.usecase.GetDailyRecordsUseCase
import com.soma369.laimory.core.domain.usecase.ObserveLocationTrackingUseCase
import com.soma369.laimory.core.domain.usecase.SetLocationTrackingUseCase
import com.soma369.laimory.core.domain.usecase.analytics.LogPermissionEventUseCase
import com.soma369.laimory.core.domain.usecase.auth.LogoutUseCase
import com.soma369.laimory.core.domain.usecase.auth.ObserveSignedInAccountUseCase
import com.soma369.laimory.core.domain.usecase.credit.GetRemainingCreditsUseCase
import com.soma369.laimory.core.domain.usecase.notice.HasNewNoticeUseCase
import com.soma369.laimory.core.domain.usecase.terms.GetPublicTermLinksUseCase
import com.soma369.laimory.core.domain.usecase.tutorial.RestartTutorialsUseCase
import com.soma369.laimory.core.domain.usecase.user.ObserveUserProfileUseCase
import com.soma369.laimory.core.domain.usecase.user.RefreshUserProfileUseCase
import com.soma369.laimory.core.domain.usecase.user.WithdrawAccountUseCase
import com.soma369.laimory.core.ui.base.BaseMviViewModel
import com.soma369.laimory.core.ui.permission.DataPermissionEvent
import com.soma369.laimory.core.util.logging.LogDomain
import com.soma369.laimory.core.util.logging.Logger
import com.soma369.laimory.feature.settings.credit.CreditBalanceStore
import com.soma369.laimory.feature.settings.state.SettingsUiIntent
import com.soma369.laimory.feature.settings.state.SettingsUiSideEffect
import com.soma369.laimory.feature.settings.state.SettingsUiState
import com.soma369.laimory.feature.settings.state.UsageGuideTimelineTarget
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel
    @Inject
    constructor(
        private val logoutUseCase: LogoutUseCase,
        private val withdrawAccountUseCase: WithdrawAccountUseCase,
        observeSignedInAccount: ObserveSignedInAccountUseCase,
        private val observeUserProfileUseCase: ObserveUserProfileUseCase,
        private val refreshUserProfileUseCase: RefreshUserProfileUseCase,
        private val navigationHelper: NavigationHelper,
        private val messageHelper: MessageHelper,
        private val globalLoadingHelper: GlobalLoadingHelper,
        private val getPublicTermLinks: GetPublicTermLinksUseCase,
        private val hasNewNotice: HasNewNoticeUseCase,
        observeLocationTracking: ObserveLocationTrackingUseCase,
        private val setLocationTracking: SetLocationTrackingUseCase,
        private val logPermissionEvent: LogPermissionEventUseCase,
        private val getRemainingCredits: GetRemainingCreditsUseCase,
        private val creditBalanceStore: CreditBalanceStore,
        private val analyticsHelper: AnalyticsHelper,
        private val restartTutorials: RestartTutorialsUseCase,
        private val tutorialReplayRequests: TutorialReplayRequests,
        private val getDailyRecords: GetDailyRecordsUseCase,
    ) : BaseMviViewModel<SettingsUiState, SettingsUiIntent, SettingsUiSideEffect>(SettingsUiState()) {
        private var logoutConfirmJob: Job? = null
        private var accountDeleteConfirmJob: Job? = null

        /**
         * 잔액 요청 번호. 조회를 시작할 때와 로그아웃할 때 하나씩 올리고, **가장 최근 번호의 응답만** 반영한다.
         *
         * - 같은 계정에서도 화면 복귀마다 조회가 겹친다. 앞선 느린 응답이 나중에 오면 이미 줄어든 최신 잔액을 옛 값으로 덮는다.
         * - 로그아웃 전에 보낸 응답은 이전 계정의 값이다 — 이 ViewModel 은 Activity 수명이라 다른 계정으로 다시 들어와도
         *   같은 상태를 이어 쓴다.
         */
        private var creditRequest = 0

        init {
            viewModelScope.launch {
                observeSignedInAccount().collect { account ->
                    updateState {
                        if (account == null) {
                            // 잔액 자체는 계정 경계에서 저장소가 비운다. 여기선 진행 중인 조회만 버린다.
                            creditRequest++
                            copy(accountProvider = null, isCreditsLoading = true)
                        } else {
                            // 진행 상태는 재인증된 계정을 관찰할 때 해제한다. ViewModel 이 Activity 수명이라
                            // 여기서 안 지우면 새 계정으로 로그인한 뒤에도 계정 항목이 잠긴 채 남는다.
                            copy(accountProvider = account.provider, isLoggingOut = false, isWithdrawing = false)
                        }
                    }
                }
            }
            observeUserProfile()
            viewModelScope.launch {
                creditBalanceStore.balance.collect { balance -> updateState { copy(remainingCredits = balance.remaining) } }
            }
            viewModelScope.launch {
                observeLocationTracking().collect { enabled ->
                    updateState { copy(isLocationCollectionEnabled = enabled) }
                }
            }
        }

        /** 공지를 새로 받아야 해서 다른 화면 동작을 기다리게 하지 않도록 따로 띄운다. */
        private fun refreshNoticeBadge() {
            safeLaunch {
                val hasNew = hasNewNotice()
                updateState { copy(hasNewNotice = hasNew) }
            }
        }

        /**
         * 다시 받아 저장소에 넣는다. 보이던 숫자는 비우지 않는다 — 응답이 오면 조용히 바뀐다. 못 받으면 칸을 `-` 로 둔다(저장소가
         * 비운다). 이전 값을 남겨 두면 줄어든 뒤에도 옛 잔액이 보인다.
         */
        private suspend fun openCredits() {
            analyticsHelper.log(
                AnalyticsEvent.CreditScreenOpened(AnalyticsCreditEntryPoint.SETTINGS, creditBalanceStore.balance.value.remaining),
            )
            navigationHelper.navigateTo(CreditPage)
        }

        private fun refreshCredits() {
            val request = ++creditRequest
            val token = creditBalanceStore.beginRequest()
            updateState { copy(isCreditsLoading = true) }
            safeLaunch {
                val remaining = getRemainingCredits()
                if (request != creditRequest) return@safeLaunch
                creditBalanceStore.updateRemaining(token, remaining)
                updateState { copy(isCreditsLoading = false) }
            }
        }

        /**
         * 약관 주소를 다시 받아 온다. 이미 받았으면 아무것도 하지 않는다.
         *
         * 닉네임과 같은 이유로 화면이 뜰 때마다 부른다 — ViewModel 이 Activity 수명이라 init 에서
         * 한 번만 부르면 첫 조회가 실패한 세션 내내 눌리지 않는 줄로 남는다. 게시된 문서는 앱이
         * 도는 동안 바뀌지 않으므로 한 번 받으면 다시 묻지 않는다.
         */
        private suspend fun refreshTermLinks() {
            if (state.value.hasTermLinks) return
            val links = getPublicTermLinks()
            updateState { copy(termLinks = links) }
        }

        /**
         * 공용 회원 정보를 계정 카드에 반영한다.
         *
         * 닉네임 비우기는 coordinator 가 세션 전이에서 하므로 여기서 따로 지우지 않는다 — 로그아웃하면
         * 공용 상태가 null 이 되어 이 흐름으로 함께 내려온다. 재시도는
         * [SettingsUiIntent.RefreshProfile] 이 맡는다.
         */
        private fun observeUserProfile() {
            viewModelScope.launch {
                observeUserProfileUseCase().collect { profile ->
                    updateState { copy(nickname = profile?.nickname) }
                }
            }
        }

        override suspend fun handleIntent(intent: SettingsUiIntent) {
            when (intent) {
                is SettingsUiIntent.PermissionEvent -> logPermission(intent.event)
                // 화면이 뜰 때마다 부른다. ViewModel 이 Activity 수명이라 init 에서 한 번만 부르면
                // 첫 조회가 실패한 세션 내내 제공자 문구로 남는다.
                SettingsUiIntent.RefreshProfile -> refreshUserProfileUseCase()
                SettingsUiIntent.RefreshTermLinks -> refreshTermLinks()
                SettingsUiIntent.NotificationSettingsClicked ->
                    navigationHelper.navigateTo(NotificationSettingsPage)
                SettingsUiIntent.ThemeSettingsClicked ->
                    navigationHelper.navigateTo(ThemeSettingsPage)
                SettingsUiIntent.NoticesClicked -> navigationHelper.navigateTo(NoticesPage)
                SettingsUiIntent.InquiryClicked -> navigationHelper.navigateTo(InquiryPage)
                SettingsUiIntent.UsageGuideClicked -> openUsageGuide()
                SettingsUiIntent.UsageGuideDismissed -> dismissUsageGuide()
                SettingsUiIntent.ReplayFullTutorial -> replayFullTutorial()
                SettingsUiIntent.ReplayHomeTutorial -> replayHomeTutorial()
                SettingsUiIntent.ReplayTimelineTutorial -> replayTimelineTutorial()
                SettingsUiIntent.RefreshNoticeBadge -> refreshNoticeBadge()
                SettingsUiIntent.RefreshCredits -> refreshCredits()
                SettingsUiIntent.CreditsClicked -> openCredits()
                is SettingsUiIntent.LocationCollectionToggled -> setLocationTracking(intent.enabled)
                SettingsUiIntent.LogoutClicked -> requestLogoutConfirm()
                SettingsUiIntent.LogoutDismissed -> Unit
                SettingsUiIntent.LogoutConfirmed -> logout()
                SettingsUiIntent.AccountDeleteClicked -> requestAccountDeleteConfirm()
                SettingsUiIntent.AccountDeleteDismissed -> Unit
                SettingsUiIntent.AccountDeleteConfirmed -> withdrawAccount()
            }
        }

        /** `사용 방법` 시트를 연다. 타임라인 편집 둘러보기가 열 기록을 함께 받는다. */
        private suspend fun openUsageGuide() {
            // 시트가 그려지기 전에 한 번 더 눌러도 한 번 연 것이다.
            if (state.value.usageGuide != null) return
            updateState { copy(usageGuide = UsageGuideTimelineTarget.Loading) }
            loadUsageGuideTarget()
            analyticsHelper.log(AnalyticsEvent.UsageGuideOpened)
        }

        /** 메뉴를 고르지 않고 시트를 닫았다. 메뉴를 골라 이미 닫힌 뒤 늦게 온 닫기는 세지 않는다. */
        private suspend fun dismissUsageGuide() {
            if (state.value.usageGuide == null) return
            updateState { copy(usageGuide = null) }
            analyticsHelper.log(AnalyticsEvent.UsageGuideDismissed)
        }

        /**
         * 이벤트가 있는 가장 최근 기록을 찾는다. 코치마크는 실제 이벤트 · 메모를 짚으므로 빈 기록은 열지 않는다.
         *
         * 시트가 그사이 닫혔으면 결과를 버린다.
         */
        private fun loadUsageGuideTarget() =
            safeLaunch(onError = { updateUsageGuide(UsageGuideTimelineTarget.Failed) }) {
                val records = getDailyRecords().getOrThrow()
                val latest = records.filter { it.events.isNotEmpty() }.maxByOrNull { it.recordDate }
                updateUsageGuide(
                    latest?.let { UsageGuideTimelineTarget.Available(it.recordDate) } ?: UsageGuideTimelineTarget.Unavailable,
                )
            }

        private fun updateUsageGuide(target: UsageGuideTimelineTarget) {
            updateState { if (usageGuide == null) this else copy(usageGuide = target) }
        }

        /**
         * 봤다는 기록을 모두 지우고 홈으로 간다. 홈이 기록을 관찰하고 있어 추천 날짜 시트부터 다시 띄운다.
         * 다시 시작한 것으로 표시해 두 회차(홈 → 타임라인)가 분석에서 다시 보기로 들어간다.
         */
        private suspend fun replayFullTutorial() {
            updateState { copy(usageGuide = null) }
            restartTutorials()
            navigationHelper.replaceRoot(HomePage)
        }

        private fun replayHomeTutorial() {
            updateState { copy(usageGuide = null) }
            tutorialReplayRequests.request(Tutorial.HOME)
            navigationHelper.replaceRoot(HomePage)
        }

        private fun replayTimelineTutorial() {
            when (val target = state.value.usageGuide) {
                is UsageGuideTimelineTarget.Available -> {
                    updateState { copy(usageGuide = null) }
                    tutorialReplayRequests.request(Tutorial.TIMELINE)
                    navigationHelper.navigateTo(TimelinePage(target.recordDate))
                }
                UsageGuideTimelineTarget.Failed -> {
                    updateState { copy(usageGuide = UsageGuideTimelineTarget.Loading) }
                    loadUsageGuideTarget()
                }
                // 받는 중이거나 기록이 없으면 항목이 막혀 있다.
                UsageGuideTimelineTarget.Loading, UsageGuideTimelineTarget.Unavailable, null -> Unit
            }
        }

        /**
         * 공통 Dialog로 로그아웃 확인을 요청하고 결과를 화면 Intent로 변환한다.
         *
         * intent consumer를 막지 않도록 별도 Job에서 결과를 기다리며, Job 가드와
         * 헬퍼의 활성 단일 정책이 연속 탭의 중복 Dialog를 함께 막는다.
         */
        private fun requestLogoutConfirm() {
            if (state.value.isAccountActionInProgress) return
            if (logoutConfirmJob?.isActive == true) return
            logoutConfirmJob =
                safeLaunch(onError = { error -> if (error !is CancellationException) handleFailure(error) }) {
                    val result =
                        messageHelper.showTwoButtonDialog(
                            DialogRequest.TwoButton(
                                title = "로그아웃할까요?",
                                body = "이 기기에서 로그아웃하고 로그인 화면으로 이동합니다.",
                                primaryLabel = "로그아웃",
                                secondaryLabel = "취소",
                            ),
                        )
                    sendIntent(
                        when (result) {
                            DialogResult.Primary -> SettingsUiIntent.LogoutConfirmed
                            DialogResult.Secondary, DialogResult.Dismissed -> SettingsUiIntent.LogoutDismissed
                        },
                    )
                }
        }

        /**
         * 확인 체크박스가 달린 공통 Dialog 로 계정 삭제 동의를 받는다.
         *
         * 체크 전에는 삭제 버튼이 잠기므로 [DialogResult.Primary] 가 곧 동의를 뜻한다 —
         * 여기서 체크 여부를 따로 확인하지 않는다.
         */
        private fun requestAccountDeleteConfirm() {
            if (state.value.isAccountActionInProgress) return
            if (accountDeleteConfirmJob?.isActive == true) return
            accountDeleteConfirmJob =
                safeLaunch(onError = { error -> if (error !is CancellationException) handleFailure(error) }) {
                    val result =
                        messageHelper.showConsentDialog(
                            DialogRequest.Consent(
                                title = ACCOUNT_DELETE_TITLE,
                                body = ACCOUNT_DELETE_BODY,
                                consentLabel = ACCOUNT_DELETE_CONSENT_LABEL,
                                primaryLabel = "계정 삭제",
                                secondaryLabel = "취소",
                                primaryStyle = DialogActionStyle.DESTRUCTIVE,
                            ),
                        )
                    sendIntent(
                        when (result) {
                            DialogResult.Primary -> SettingsUiIntent.AccountDeleteConfirmed
                            DialogResult.Secondary, DialogResult.Dismissed -> SettingsUiIntent.AccountDeleteDismissed
                        },
                    )
                }
        }

        /**
         * 탈퇴를 요청하고 로그인 Root 로 교체한다.
         *
         * 안내는 Root 교체 **뒤에** 공통 채널로 보낸다 — 이 화면은 그 시점에 이미 사라져 있어
         * 화면 스낵바로는 보이지 않는다.
         *
         * `401` 로 끝난 요청은 완료로 안내하지 않는다. 서버가 만료 세션과 이미 탈퇴한 회원을
         * 구분하지 않으므로 삭제됐다고 단정할 수 없다.
         */
        private suspend fun withdrawAccount() {
            if (state.value.isWithdrawing) return
            Logger.i(LogDomain.USER_ACTION, "회원 탈퇴 요청")
            updateState { copy(isWithdrawing = true) }
            try {
                globalLoadingHelper.withLoading(WITHDRAW_LOADING_KEY) {
                    val outcome = withdrawAccountUseCase().getOrThrow()
                    // 탈퇴가 접수됐으면 이 기기에서 다시 가입하는 것은 새 가입이다. 판정을 지워 한 번 더 나가게 한다.
                    if (outcome == AccountWithdrawalOutcome.Accepted) analyticsHelper.forgetOnce(AnalyticsDedupeKeys.SIGN_UP)
                    navigationHelper.replaceRoot(LoginPage)
                    messageHelper.send(
                        when (outcome) {
                            AccountWithdrawalOutcome.Accepted -> UserMessage.AccountWithdrawalAccepted
                            AccountWithdrawalOutcome.SessionUnavailable -> UserMessage.AccountWithdrawalUnverified
                        },
                    )
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                updateState { copy(isWithdrawing = false) }
                handleFailure(error)
            }
        }

        private suspend fun logout() {
            if (state.value.isLoggingOut) return
            Logger.i(LogDomain.USER_ACTION, "로그아웃 요청")
            updateState { copy(isLoggingOut = true) }
            try {
                // 로그아웃과 인증 Root 교체 동안 앱 전체 입력을 전역 로딩으로 차단한다.
                globalLoadingHelper.withLoading(LOGOUT_LOADING_KEY) {
                    logoutUseCase()
                    navigationHelper.replaceRoot(LoginPage)
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                updateState { copy(isLoggingOut = false) }
                handleFailure(error)
            }
        }

        /** 권한 요청과 결과를 기록한다. 홈·온보딩과 같은 규칙이고 요청한 자리만 다르다. */
        private suspend fun logPermission(event: DataPermissionEvent) {
            when (event) {
                is DataPermissionEvent.Requested -> logPermissionEvent.requested(event.permission, AnalyticsPromptContext.SETTINGS)
                is DataPermissionEvent.Settled ->
                    logPermissionEvent.settled(event.permission, event.state, AnalyticsPromptContext.SETTINGS)
            }
        }

        private companion object {
            const val LOGOUT_LOADING_KEY = "settings-logout"
            const val WITHDRAW_LOADING_KEY = "settings-withdraw"

            const val ACCOUNT_DELETE_TITLE = "계정을 삭제할까요?"

            /**
             * 서버가 실제로 하는 일만 적는다.
             *
             * 탈퇴 접수는 논리 탈퇴와 삭제 작업 등록까지이고 물리 삭제는 이후에 처리되므로 "시간이
             * 걸릴 수 있다"를 밝힌다. 같은 소셜 계정으로 다시 로그인하면 서버가 이전 계정을 복구하지
             * 않고 새 회원을 만들므로 복구 불가를 명시한다. 기기에 남는 수집 원본은 탈퇴로 지워지지
             * 않으므로 지우는 방법을 함께 알린다.
             */
            const val ACCOUNT_DELETE_BODY =
                "계정과 서버에 저장된 기록이 모두 삭제되며 되돌릴 수 없습니다. " +
                    "삭제 처리에는 시간이 걸릴 수 있습니다.\n\n" +
                    "바로 로그아웃되고, 같은 계정으로 다시 로그인해도 이전 기록은 복구되지 않습니다. " +
                    "이 기기에 남아 있는 수집 기록은 앱을 삭제하면 지워집니다."

            const val ACCOUNT_DELETE_CONSENT_LABEL = "위 내용을 확인했으며 계정 삭제에 동의합니다"
        }
    }
