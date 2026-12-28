package com.soma369.laimory.feature.home.viewmodel

import com.soma369.laimory.core.domain.coordinator.AutoCollectionCoordinator
import com.soma369.laimory.core.domain.coordinator.DraftTaskCoordinator
import com.soma369.laimory.core.domain.coordinator.HomeOverlayTurn
import com.soma369.laimory.core.domain.coordinator.TermsAgreementCoordinator
import com.soma369.laimory.core.domain.coordinator.TutorialReplayRequests
import com.soma369.laimory.core.domain.exception.serverMessageOr
import com.soma369.laimory.core.domain.helper.AnalyticsHelper
import com.soma369.laimory.core.domain.helper.GlobalLoadingHelper
import com.soma369.laimory.core.domain.helper.NavigationHelper
import com.soma369.laimory.core.domain.helper.NetworkConnectionChecker
import com.soma369.laimory.core.domain.model.analytics.AnalyticsCreateStopReason
import com.soma369.laimory.core.domain.model.analytics.AnalyticsCreditEntryPoint
import com.soma369.laimory.core.domain.model.analytics.AnalyticsEntryPoint
import com.soma369.laimory.core.domain.model.analytics.AnalyticsEvent
import com.soma369.laimory.core.domain.model.analytics.AnalyticsFailureCode
import com.soma369.laimory.core.domain.model.analytics.AnalyticsItemCounts
import com.soma369.laimory.core.domain.model.analytics.AnalyticsPromptContext
import com.soma369.laimory.core.domain.model.analytics.AnalyticsRecordDayRelation
import com.soma369.laimory.core.domain.model.analytics.AnalyticsTutorial
import com.soma369.laimory.core.domain.model.analytics.AnalyticsTutorialDatePick
import com.soma369.laimory.core.domain.model.analytics.AnalyticsTutorialEntryPoint
import com.soma369.laimory.core.domain.model.analytics.AnalyticsTutorialExitVia
import com.soma369.laimory.core.domain.model.analytics.AnalyticsTutorialPhotoAccess
import com.soma369.laimory.core.domain.model.analytics.AnalyticsTutorialPickMethod
import com.soma369.laimory.core.domain.model.analytics.AnalyticsTutorialRecommendationAction
import com.soma369.laimory.core.domain.model.analytics.AnalyticsTutorialSession
import com.soma369.laimory.core.domain.model.analytics.AnalyticsTutorialStep
import com.soma369.laimory.core.domain.model.collection.CollectionLabAccessGate
import com.soma369.laimory.core.domain.model.collection.ItemType
import com.soma369.laimory.core.domain.model.collection.PhotoCandidate
import com.soma369.laimory.core.domain.model.collection.PhotoPayload
import com.soma369.laimory.core.domain.model.collection.SourceItem
import com.soma369.laimory.core.domain.model.collection.SourceItemRetentionConfig
import com.soma369.laimory.core.domain.model.settings.DefaultRecordRange
import com.soma369.laimory.core.domain.model.terms.TermStage
import com.soma369.laimory.core.domain.model.timeline.CalendarAllDayRecordPolicy
import com.soma369.laimory.core.domain.model.timeline.DailyRecordReadOutcome
import com.soma369.laimory.core.domain.model.timeline.DailyRecordStatus
import com.soma369.laimory.core.domain.model.timeline.DailyTimeline
import com.soma369.laimory.core.domain.model.timeline.DraftPhotoLimitExceededException
import com.soma369.laimory.core.domain.model.timeline.DraftSourceItemSelection
import com.soma369.laimory.core.domain.model.timeline.DraftTaskFailureReason
import com.soma369.laimory.core.domain.model.timeline.DraftTaskTrackingState
import com.soma369.laimory.core.domain.model.timeline.DraftTaskUnavailableReason
import com.soma369.laimory.core.domain.model.timeline.MonthlyDailyRecord
import com.soma369.laimory.core.domain.model.timeline.RecordDateWindow
import com.soma369.laimory.core.domain.model.tutorial.Tutorial
import com.soma369.laimory.core.domain.navigation.CollectionPage
import com.soma369.laimory.core.domain.navigation.CreditPage
import com.soma369.laimory.core.domain.navigation.DraftConsentDetailPage
import com.soma369.laimory.core.domain.navigation.DraftLoadingPage
import com.soma369.laimory.core.domain.navigation.PastRecordsPage
import com.soma369.laimory.core.domain.navigation.StageTermsPage
import com.soma369.laimory.core.domain.navigation.TimelinePage
import com.soma369.laimory.core.domain.usecase.CheckTimelineCreatableUseCase
import com.soma369.laimory.core.domain.usecase.CreateTimelineDraftUseCase
import com.soma369.laimory.core.domain.usecase.GetCalendarEventsInWindowUseCase
import com.soma369.laimory.core.domain.usecase.GetDailyRecordUseCase
import com.soma369.laimory.core.domain.usecase.GetDailyRecordsUseCase
import com.soma369.laimory.core.domain.usecase.GetMonthlyDailyRecordsUseCase
import com.soma369.laimory.core.domain.usecase.GetPhotosInWindowUseCase
import com.soma369.laimory.core.domain.usecase.GetSourceItemsInWindowUseCase
import com.soma369.laimory.core.domain.usecase.ObserveCalendarChangesUseCase
import com.soma369.laimory.core.domain.usecase.ObserveSourceItemsUseCase
import com.soma369.laimory.core.domain.usecase.PrepareSelectedPhotosUseCase
import com.soma369.laimory.core.domain.usecase.PrepareTimelineDraftSelectionUseCase
import com.soma369.laimory.core.domain.usecase.ResolveStayAddressUseCase
import com.soma369.laimory.core.domain.usecase.analytics.LogPermissionEventUseCase
import com.soma369.laimory.core.domain.usecase.credit.GetTimelineCreditUseCase
import com.soma369.laimory.core.domain.usecase.settings.ObserveDefaultRecordRangeUseCase
import com.soma369.laimory.core.domain.usecase.settings.SetDefaultRecordRangeUseCase
import com.soma369.laimory.core.domain.usecase.tutorial.GetTutorialEntryPointUseCase
import com.soma369.laimory.core.domain.usecase.tutorial.MarkTutorialSeenUseCase
import com.soma369.laimory.core.domain.usecase.tutorial.ObserveTutorialSeenUseCase
import com.soma369.laimory.core.domain.usecase.tutorial.RecommendTutorialDatesUseCase
import com.soma369.laimory.core.ui.base.BaseMviViewModel
import com.soma369.laimory.core.ui.permission.DataPermissionEvent
import com.soma369.laimory.core.util.logging.LogDomain
import com.soma369.laimory.core.util.logging.Logger
import com.soma369.laimory.feature.home.draft.DraftConsentPreparation
import com.soma369.laimory.feature.home.draft.DraftConsentSessionStore
import com.soma369.laimory.feature.home.draft.DraftLoadingSessionStore
import com.soma369.laimory.feature.home.draft.DraftSubmission
import com.soma369.laimory.feature.home.draft.DraftSubmissionStore
import com.soma369.laimory.feature.home.draft.DraftSubmitFailureKind
import com.soma369.laimory.feature.home.draft.DraftSubmitFailureMessages
import com.soma369.laimory.feature.home.draft.DraftTaskFailureMessages
import com.soma369.laimory.feature.home.draft.toLoadingSession
import com.soma369.laimory.feature.home.state.DraftConsentTypeGroup
import com.soma369.laimory.feature.home.state.DraftCreateEmptyReason
import com.soma369.laimory.feature.home.state.DraftCreationStatus
import com.soma369.laimory.feature.home.state.DraftRetryMode
import com.soma369.laimory.feature.home.state.DraftWindowPolicy
import com.soma369.laimory.feature.home.state.HomeCoachmarkStep
import com.soma369.laimory.feature.home.state.HomeDatePickerSession
import com.soma369.laimory.feature.home.state.HomeDateRecommendation
import com.soma369.laimory.feature.home.state.HomeDefaultDate
import com.soma369.laimory.feature.home.state.HomePhotoItem
import com.soma369.laimory.feature.home.state.HomeRecommendationPhotoAccess
import com.soma369.laimory.feature.home.state.HomeRecordState
import com.soma369.laimory.feature.home.state.HomeSourceKind
import com.soma369.laimory.feature.home.state.HomeSourcePermissions
import com.soma369.laimory.feature.home.state.HomeTimeField
import com.soma369.laimory.feature.home.state.HomeTimeSheetState
import com.soma369.laimory.feature.home.state.HomeUiIntent
import com.soma369.laimory.feature.home.state.HomeUiSideEffect
import com.soma369.laimory.feature.home.state.HomeUiState
import com.soma369.laimory.feature.home.state.endDay
import com.soma369.laimory.feature.home.state.hasCreatableItems
import com.soma369.laimory.feature.home.state.isDateLocked
import com.soma369.laimory.feature.home.state.isInputLocked
import com.soma369.laimory.feature.home.state.isPhotoSelectionFull
import com.soma369.laimory.feature.home.state.isSelectableRecordDate
import com.soma369.laimory.feature.home.state.locationRawIds
import com.soma369.laimory.feature.home.state.recordRange
import com.soma369.laimory.feature.home.state.refreshSourceSummary
import com.soma369.laimory.feature.home.state.timelineButtonStatus
import com.soma369.laimory.feature.home.state.toCreateConfirm
import com.soma369.laimory.feature.home.state.visiblePhotoSheetCoachmark
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import java.time.Clock
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.YearMonth
import java.time.ZoneId
import javax.inject.Inject

@HiltViewModel
class HomeViewModel
    @Inject
    constructor(
        private val observeSourceItemsUseCase: ObserveSourceItemsUseCase,
        private val prepareTimelineDraftSelectionUseCase: PrepareTimelineDraftSelectionUseCase,
        private val getDailyRecordsUseCase: GetDailyRecordsUseCase,
        private val getMonthlyDailyRecordsUseCase: GetMonthlyDailyRecordsUseCase,
        private val getDailyRecordUseCase: GetDailyRecordUseCase,
        private val getPhotosInWindowUseCase: GetPhotosInWindowUseCase,
        private val prepareSelectedPhotosUseCase: PrepareSelectedPhotosUseCase,
        private val draftConsentSessionStore: DraftConsentSessionStore,
        private val draftTaskCoordinator: DraftTaskCoordinator,
        private val navigationHelper: NavigationHelper,
        private val networkConnectionChecker: NetworkConnectionChecker,
        private val globalLoadingHelper: GlobalLoadingHelper,
        private val autoCollectionCoordinator: AutoCollectionCoordinator,
        private val getSourceItemsInWindowUseCase: GetSourceItemsInWindowUseCase,
        private val getCalendarEventsInWindow: GetCalendarEventsInWindowUseCase,
        private val observeCalendarChanges: ObserveCalendarChangesUseCase,
        private val createTimelineDraftUseCase: CreateTimelineDraftUseCase,
        private val getTimelineCredit: GetTimelineCreditUseCase,
        private val checkTimelineCreatable: CheckTimelineCreatableUseCase,
        private val loadingSessionStore: DraftLoadingSessionStore,
        private val submissionStore: DraftSubmissionStore,
        private val termsCoordinator: TermsAgreementCoordinator,
        private val resolveStayAddress: ResolveStayAddressUseCase,
        private val analyticsHelper: AnalyticsHelper,
        private val logPermissionEvent: LogPermissionEventUseCase,
        private val observeDefaultRecordRange: ObserveDefaultRecordRangeUseCase,
        private val setDefaultRecordRange: SetDefaultRecordRangeUseCase,
        private val observeTutorialSeen: ObserveTutorialSeenUseCase,
        private val getTutorialEntryPoint: GetTutorialEntryPointUseCase,
        private val markTutorialSeen: MarkTutorialSeenUseCase,
        private val recommendTutorialDates: RecommendTutorialDatesUseCase,
        private val homeOverlayTurn: HomeOverlayTurn,
        private val tutorialReplayRequests: TutorialReplayRequests,
        /** UTC 기준이다. 현지 날짜는 [zone] 으로 옮겨서 얻는다. */
        private val clock: Clock,
        retentionConfig: SourceItemRetentionConfig,
        collectionLabAccessGate: CollectionLabAccessGate,
    ) : BaseMviViewModel<HomeUiState, HomeUiIntent, HomeUiSideEffect>(
            LocalDateTime.now(clock.withZone(ZoneId.systemDefault())).let { now ->
                HomeUiState(
                    selectedDate = HomeDefaultDate.of(now),
                    today = now.toLocalDate(),
                    isCollectionLabAccessible = collectionLabAccessGate.isCollectionLabAccessible(),
                    retentionDays = retentionConfig.retentionDays,
                )
            },
        ) {
        /** 기록 창을 자를 시간대. 기기 시간대가 바뀔 수 있어 [HomeUiIntent.RefreshToday] 마다 다시 읽는다. */
        private var zone: ZoneId = ZoneId.systemDefault()

        /** 로컬 DB 에 저장된 수집 항목. 일정은 여기 없고 [calendarItems] 로 따로 읽는다. */
        private var sourceItems: List<SourceItem> = emptyList()

        /** 기록 창에서 캘린더로부터 마지막으로 읽은 일정. 저장하지 않으므로 [observeCalendar] 의 계기마다 다시 읽는다. */
        private var calendarItems: List<SourceItem> = emptyList()

        /** 홈 요약이 세는 전체 항목 — 저장된 것과 캘린더에서 읽은 것을 합친다. */
        private val summaryItems: List<SourceItem> get() = sourceItems + calendarItems

        /** 일정을 다시 읽어 달라는 요청. 읽는 중에 여러 번 와도 한 번이면 된다. */
        private val calendarRefreshRequests =
            MutableSharedFlow<Unit>(extraBufferCapacity = 1, onBufferOverflow = BufferOverflow.DROP_OLDEST)

        /** 화면이 넘긴 캘린더 권한. 바뀔 때마다 캘린더 변경 관찰을 다시 등록한다([watchCalendarChanges]). */
        private val calendarPermission = MutableStateFlow(state.value.permissions.calendar)

        /** 날짜 피커가 이미 받아 온 달. 같은 달을 두 번 부르지 않는다. */
        private val loadedRecordMonths = mutableSetOf<YearMonth>()

        private var photoCandidates: List<PhotoCandidate> = emptyList()
        private var photoAccessGranted = false

        /** 마지막으로 받은 사진 접근. 홈이 처음 보이기 전에는 모른다(null) — 그때 계산한 추천은 허용을 권하지 않는다. */
        private var photoAccess: HomeRecommendationPhotoAccess? = null
        private var recommendationRefreshJob: Job? = null
        private var photoCandidatesJob: Job? = null

        /** 층위를 채우러 이미 물어본 체류. 같은 항목을 반복해서 묻지 않는다. */
        private val attemptedStayRawIds = mutableSetOf<String>()
        private var lastLoadedPhotoWindow: RecordDateWindow? = null
        private var requestedPhotoWindow: RecordDateWindow? = null
        private var preparedPhotoCache: PreparedPhotoCache? = null
        private var dateSource = DateSource.DEFAULT
        private var consentPreparationJob: Job? = null

        /** 작업 번호를 받으려고 보내는 중인 요청. 계정이 바뀌면 취소한다 — 결과가 새 계정 홈에 닿으면 안 된다. */
        private var submissionJob: Job? = null

        /**
         * 확인창이 보여 준 제출 목록. `만들기` 는 이것을 그대로 보낸다.
         *
         * 만들기 때 스토어에서 다시 만들면 안 된다 — 확인창이 떠 있는 동안 수집 갱신이 제외 집합에서 사라진
         * 항목을 걷어 내는데, 준비 스냅샷에는 그 항목이 남아 있어 사용자가 뺐던 것이 확인창에 없던 채로 나간다.
         */
        private var confirmedSubmission: DraftSourceItemSelection? = null

        /**
         * 확인 다이얼로그에서 사진을 고르러 시트로 갔는지. 시트가 닫히면 다이얼로그를 다시 띄운다.
         *
         * 다이얼로그는 새로 만든다 — 떠나기 전 제출 스냅샷을 다시 쓰지 않고, 사진을 바꾼 지금 상태로 준비부터 다시
         * 한다. 다이얼로그가 보여 주는 것과 `만들기` 가 보내는 것이 언제나 같은 스냅샷이다.
         */
        private var resumesCreateAfterPhotoSheet = false

        /**
         * 이번 만들기 시도에서 아직 검토 시작을 남기지 않았는지. 내용 있는 다이얼로그가 처음 뜰 때 한 번 남긴다.
         *
         * 재진입 여부만으로는 가를 수 없다 — 모인 것이 없어 빈 다이얼로그가 뜬 뒤 사진을 골라 돌아오면 재진입이지만,
         * 검토는 그때 처음 시작된다.
         */
        private var isReviewStartPending = false
        private var locationConsentJob: Job? = null

        /** 고른 날짜의 서버 기록 판정. 날짜가 바뀌면 이전 판정을 끊는다. */
        private var recordStateJob: Job? = null

        /**
         * 저장된 기본 범위를 홈에 이미 얹었는지. 첫 값에만 얹는다 — 그 뒤의 방출은 사용자가 방금 저장한 값이라
         * 홈은 이미 그 범위다.
         */
        private var hasAppliedDefaultRange = false

        /**
         * 이 화면에서 사용자가 피커 · 시간 시트로 범위를 확정한 적이 있는지. 범위가 바뀌지 않았어도 확정이면 켠다. 켜져
         * 있으면 늦게 읽힌 기본값이 그 범위를 덮지 않는다.
         */
        private var hasUserRange = false

        /**
         * 추천 시트의 `다른 날 직접 고르기` 로 피커를 열며 잠시 내린 추천. 피커에서 확정하면 코치마크를 시작하고, 그냥 닫으면
         * 이 추천으로 돌아온다.
         */
        private var recommendationBehindPicker: HomeDateRecommendation? = null

        /** 튜토리얼이 연 사진 시트가 닫히면 이을 코치마크 단계. 시트 단계를 마치고 직접 고르는 동안에도 들고 있다. */
        private var coachmarkAfterPhotoSheet: HomeCoachmarkStep? = null

        /** 홈 튜토리얼 회차의 분석 상태. 추천 시트나 코치마크가 처음 뜰 때 회차를 열고, 완료 · 건너뛰기로 닫는다. */
        private val tutorialAnalytics = AnalyticsTutorialSession(AnalyticsTutorial.HOME, clock)

        init {
            observeSummary()
            observeCalendar()
            observeDraftTask()
            observeAccountSession()
            observeSubmissionExclusions()
            observeSelectionLock()
            observeDefaultRange()
            observeSubmission()
            observeTutorial()
            observeTutorialReplay()
        }

        /**
         * 기기에 저장된 기본 범위를 받는다.
         *
         * 홈은 처음 값(06:00~익일 06:00)으로 먼저 그리고, 저장값이 다르면 첫 값을 받을 때 한 번 옮긴다. 제약에
         * 맞지 않는 저장값(정책이 바뀐 뒤 남은 것)은 처음 값으로 대신한다.
         */
        private fun observeDefaultRange() =
            safeLaunch {
                observeDefaultRecordRange().collect { saved ->
                    val range = saved.takeIf(DraftWindowPolicy::accepts) ?: DefaultRecordRange.INITIAL
                    updateState { copy(defaultRange = range) }
                    if (hasAppliedDefaultRange) return@collect
                    hasAppliedDefaultRange = true
                    applyDefaultRange(range)
                }
            }

        /**
         * 저장된 기본 범위로 홈을 옮긴다.
         *
         * 사용자가 이미 범위를 확정했거나 피커를 열어 고르는 중이면 옮기지 않는다 — 고른 것을 늦게 읽힌 값이 덮는다.
         */
        private fun applyDefaultRange(range: DefaultRecordRange) {
            val current = state.value
            if (hasUserRange || current.datePicker != null || current.recordRange == range) return
            updateState {
                copy(startTime = range.startTime, endDay = range.endDay(), endTime = range.endTime)
                    .withSourceSummary(summaryItems, photoCandidates)
            }
            onRecordWindowChanged()
        }

        /** 전송 선택을 바꿀 수 없는 구간을 상세에 알린다. 상세는 이 값으로 토글을 막는다. */
        private fun observeSelectionLock() =
            safeLaunch {
                state
                    .map { it.isInputLocked }
                    .distinctUntilChanged()
                    .collect(draftConsentSessionStore::setSelectionReadOnly)
            }

        /**
         * 상세에서 뺀 항목·위치 스위치가 바뀌면 홈 건수를 다시 센다.
         *
         * 상세는 스토어만 바꾸고 돌아온다. 홈이 수집 갱신을 기다리면, 위치를 끄고 돌아온 화면이
         * 한동안 끄기 전 건수를 그대로 적고 있는다.
         */
        private fun observeSubmissionExclusions() =
            safeLaunch {
                combine(
                    draftConsentSessionStore.excludedRawIds,
                    draftConsentSessionStore.isLocationSendEnabled,
                ) { excluded, isLocationEnabled -> excluded to isLocationEnabled }
                    .drop(1)
                    .collect { updateState { withSourceSummary(summaryItems, photoCandidates) } }
            }

        /**
         * 계정이 바뀌면 위치 동의 판정을 버린다.
         *
         * 이 ViewModel 은 Activity 범위라 계정 경계를 넘어 살아남는데, 판정값만 남으면 새 계정이
         * 동의하지 않았는데도 원천 갱신이 그 값을 보고 `Geocoder` 를 부른다. 진행 중이던 조회도
         * 끊는다 — 이전 계정의 응답이 늦게 도착해 새 계정의 판정으로 앉는다.
         */
        private fun observeAccountSession() =
            safeLaunch {
                draftConsentSessionStore.accountSession.drop(1).collect {
                    locationConsentJob?.cancel()
                    attemptedStayRawIds.clear()
                    // 확인창·고른 사진은 이전 계정의 시도다. 스토어는 이미 비었으므로 남겨 두면 새 계정 홈에
                    // 이전 계정의 썸네일이 다시 뜨고, `만들기` 는 준비 스냅샷이 없어 무반응이다.
                    confirmedSubmission = null
                    resumesCreateAfterPhotoSheet = false
                    isReviewStartPending = false
                    // 이전 계정이 보내던 요청의 결과를 새 계정 홈에서 처리하면 안 된다. 요청을 먼저 끊고 남은 실패를 비운다.
                    submissionJob?.cancel()
                    submissionJob = null
                    submissionStore.reset()
                    loadingSessionStore.clearUnattached()
                    updateState {
                        copy(
                            isLocationConsentGranted = false,
                            createConfirm = null,
                            selectedPhotoIds = emptySet(),
                            pendingPhotoIds = emptySet(),
                            isPhotoSheetVisible = false,
                            isSubmitting = false,
                        )
                    }
                }
            }

        override suspend fun handleIntent(intent: HomeUiIntent) {
            when (intent) {
                HomeUiIntent.RefreshToday -> refreshToday()
                // 버튼만 숨기지 않고 호출 경계에서도 막는다 — release 에는 라우트 자체가 없다.
                HomeUiIntent.NavigateToCollection ->
                    if (state.value.isCollectionLabAccessible) navigationHelper.navigateTo(CollectionPage) else Unit
                HomeUiIntent.OpenPhotoSheet -> startPhotoSelection()
                HomeUiIntent.RequestAdditionalPhotoAccess ->
                    sendEffect(HomeUiSideEffect.RequestPhotoAccess(force = true))
                is HomeUiIntent.ResolvePhotoAccess -> resolvePhotoAccess(intent.granted, intent.limited)
                is HomeUiIntent.RefreshPhotos -> refreshPhotos(intent.hasAccess, intent.limited)
                HomeUiIntent.DismissPhotoSheet -> dismissPhotoSheet()
                is HomeUiIntent.TogglePhoto -> togglePhoto(intent.mediaStoreId)
                HomeUiIntent.ConfirmPhotoSelection -> confirmPhotoSelection()
                HomeUiIntent.ContinueWithoutPhotos -> continueWithoutPhotos()
                HomeUiIntent.ShowDatePicker -> showDatePicker()
                HomeUiIntent.DismissDatePicker -> dismissDatePicker()
                is HomeUiIntent.PickDate -> pickDate(intent.date)
                HomeUiIntent.ConfirmDatePicker -> confirmDatePicker()
                HomeUiIntent.SaveSheetRangeAsDefault -> saveSheetRangeAsDefault()
                is HomeUiIntent.LoadMonthlyRecords -> loadMonthlyRecords(intent.month)
                HomeUiIntent.RefreshRecordState -> refreshSelectedRecord()
                is HomeUiIntent.ShowTimePicker -> showTimeSheet(intent.field)
                is HomeUiIntent.ExpandTimeField ->
                    updateState { copy(timeSheet = timeSheet?.copy(expandedField = intent.field)) }
                is HomeUiIntent.ChangeSheetTime -> changeSheetTime(intent.field, intent.date, intent.time)
                HomeUiIntent.ConfirmTimeSheet -> confirmTimeSheet()
                HomeUiIntent.DismissTimePicker -> updateState { copy(timeSheet = null) }
                HomeUiIntent.CreateDraft -> prepareDraftConsent()
                HomeUiIntent.ConfirmCreateDraft -> confirmCreateDraft()
                HomeUiIntent.DismissCreateConfirm -> dismissCreateConfirm()
                HomeUiIntent.ChargeCredits -> openCredits(AnalyticsCreditEntryPoint.CREATE_CONFIRM_CHARGE)
                HomeUiIntent.OpenCredits -> openCredits(AnalyticsCreditEntryPoint.CREATE_CONFIRM_BALANCE)
                HomeUiIntent.PickPhotosForCreate -> pickPhotosForCreate()
                is HomeUiIntent.PermissionEvent -> logPermission(intent.event)
                is HomeUiIntent.PickRecommendedDate -> pickRecommendedDate(intent.date, intent.method)
                HomeUiIntent.PickOtherRecommendedDate -> pickOtherRecommendedDate()
                is HomeUiIntent.ViewRecommendedCard -> tutorialAnalytics.recommendedCardViewed(intent.index)
                HomeUiIntent.RequestRecommendationPhotoAccess ->
                    logRecommendationAction(AnalyticsTutorialRecommendationAction.REQUEST_PHOTO_ACCESS)
                is HomeUiIntent.SkipDateRecommendation -> skipDateRecommendation(intent.via)
                is HomeUiIntent.ViewPhotoSheetCoachmark -> logPhotoSheetCoachmarkViewed(intent.step)
                HomeUiIntent.NextCoachmark -> nextCoachmark()
                HomeUiIntent.SkipCoachmark -> skipCoachmark()
                HomeUiIntent.PauseTutorial -> logTutorial(tutorialAnalytics.paused())
                HomeUiIntent.RetryDraft -> retryDraft()
                HomeUiIntent.ContinueWaiting -> draftTaskCoordinator.continueWaiting()
                HomeUiIntent.StartNewDraft -> startNewDraft()
                HomeUiIntent.ViewDraft -> viewDraft()
                HomeUiIntent.OpenDraftLoading -> navigationHelper.navigateTo(DraftLoadingPage)
                HomeUiIntent.ConsumeSubmitFailure -> consumeSubmitFailure()
                is HomeUiIntent.RefreshSourcePermissions -> refreshSourcePermissions(intent)
                HomeUiIntent.RefreshLocationConsent -> refreshLocationConsent()
                HomeUiIntent.OpenPastRecords -> navigationHelper.navigateTo(PastRecordsPage)
                is HomeUiIntent.OpenSourceDetail -> openSourceDetail(intent.kind)
                // 건강 상세도 개발 도구다. 화면에서 숨기는 것과 별개로 호출 경계에서 막는다.
                HomeUiIntent.OpenHealthDetail ->
                    if (state.value.isCollectionLabAccessible) {
                        navigationHelper.navigateTo(DraftConsentDetailPage(DraftConsentTypeGroup.HEALTH.name))
                    } else {
                        Unit
                    }
            }
        }

        private fun observeSummary() =
            safeLaunch {
                observeSourceItemsUseCase().collect { items ->
                    sourceItems = items
                    updateState { withSourceSummary(summaryItems, photoCandidates) }
                    // 복귀 시점의 동의 판정만으로는 늦다 — 그때는 수집이 아직 안 실려 머문 곳이
                    // 없고, 실려 들어온 뒤에는 다시 물을 계기가 없어 주소가 영영 안 채워진다.
                    if (state.value.isLocationConsentGranted) resolveStayPlaceAddress()
                }
            }

        /**
         * 기록 창의 일정을 캘린더에서 다시 읽는다.
         *
         * 일정은 저장하지 않으므로 계기마다 읽는다 — 캘린더 내용 변화, 기록 창 변화, 캘린더 권한 변화, 홈 복귀(변경
         * 신호를 놓친 경우). 이 ViewModel 은 Activity 범위라 유형 상세가 떠 있는 동안에도 관찰이 이어져, 상세가
         * 보는 스냅샷도 함께 갱신된다.
         *
         * 새 계기가 오면 읽던 것을 버린다. 버리지 않으면 늦게 끝난 이전 창의 결과가 새 창 위에 앉는다.
         */
        private fun observeCalendar() {
            safeLaunch {
                calendarRefreshRequests
                    .onStart { emit(Unit) }
                    .collectLatest { loadCalendarItems() }
            }
            watchCalendarChanges()
        }

        /**
         * 캘린더 내용이 바뀌면 다시 읽어 달라고 요청한다. **권한이 바뀔 때마다 관찰을 새로 등록한다.**
         *
         * 권한 없이 등록하면 provider 가 거부해 관찰이 그대로 끝난다. 권한을 끌 때는 시스템이 프로세스를 내려 다시
         * 시작되지만, 켤 때는 프로세스가 그대로라 한 번만 등록하면 허용한 뒤의 수정·삭제를 놓친다.
         */
        private fun watchCalendarChanges() =
            safeLaunch {
                calendarPermission.collectLatest {
                    observeCalendarChanges().collect { requestCalendarRefresh() }
                }
            }

        /**
         * 읽기에 실패하면 받아 둔 일정을 그대로 둔다. 실패를 알리지 않는다 — 카드는 다음 계기에 다시 읽고, 만들기는
         * 그때 다시 읽어 실패를 알린다([readCalendarForSubmission]).
         */
        private suspend fun loadCalendarItems() {
            val current = state.value
            val window = current.recordDateWindow(zone) ?: return
            calendarItems =
                try {
                    getCalendarEventsInWindow(window, current.selectedDate, zone)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    // 예외 메시지에 일정 제목이 실릴 수 있어 종류만 남긴다.
                    Logger.w(LogDomain.COLLECTION, "홈 일정 조회 실패: ${e::class.simpleName}")
                    return
                }
            updateState { withSourceSummary(summaryItems, photoCandidates) }
        }

        private fun requestCalendarRefresh() {
            calendarRefreshRequests.tryEmit(Unit)
        }

        private fun observeDraftTask() =
            safeLaunch {
                draftTaskCoordinator.state.collect { trackingState ->
                    val previousWindow = state.value.recordDateWindow(zone)
                    val previousDate = state.value.selectedDate
                    val wasInProgress = state.value.draftStatus.isDateLocked
                    updateState {
                        if (dateSource == DateSource.USER) {
                            withDraftTrackingForSelectedDate(trackingState)
                        } else {
                            withDraftTracking(trackingState)
                        }
                    }
                    if (state.value.recordDateWindow(zone) != previousWindow) {
                        onRecordWindowChanged()
                    }
                    // 작업 날짜로 맞춰졌으면 이전 날짜의 판정을 버린다.
                    val isDateAligned = state.value.selectedDate != previousDate
                    if (isDateAligned) {
                        // 결과를 기다리는 날이라 기본 날짜가 바뀌어도 옮기지 않는다.
                        dateSource = DateSource.TASK
                        updateState { copy(selectedRecord = cachedRecordState(selectedDate)) }
                    }
                    // 생성 중에는 단건 조회를 건너뛰므로 추적이 끝나면(완료·실패·만료) 다시 봐야 한다. 앱을 다시 켜면
                    // 복원한 작업이 생성 중으로 시작했다가 서버에서 이미 만료돼 `Unavailable` 로 끝나는데, 그때도
                    // 서버에는 내용 있는 초안이 남아 있다.
                    val hasLeftProgress = wasInProgress && !state.value.draftStatus.isDateLocked
                    if (isDateAligned || hasLeftProgress || trackingState is DraftTaskTrackingState.Success) {
                        refreshSelectedRecord()
                    }
                }
            }

        /**
         * 최종 생성 전에 미리 수집을 시작한다. 결과를 기다리지 않는다.
         *
         * 조율자가 유형별 최신성으로 중복을 막으므로 여러 진입점에서 불려도 작업은 하나다.
         * 저장 결과는 [ObserveSourceItemsUseCase] 흐름으로 홈 요약에 반영된다.
         */
        private fun startAutoCollectionAhead() {
            safeLaunch(onError = { }) { autoCollectionCoordinator.refresh() }
        }

        /**
         * 초안 만들기의 시작. 사진 선택 시트를 연다.
         *
         * 기본 날짜(오늘)를 그대로 쓰면 날짜 확정을 거치지 않으므로 여기서 선행 수집을 건다 —
         * 사진을 고르는 동안 수집이 돌아, 확인 화면에서 기다리는 시간이 짧아진다.
         */
        private fun startPhotoSelection() {
            // 생성 중·완성된 날도 연다. 시트가 읽기 전용으로 그려지고 선택 변경은 아래 토글들이 막는다.
            startAutoCollectionAhead()
            sendEffect(HomeUiSideEffect.RequestPhotoAccess())
        }

        private fun resolvePhotoAccess(
            granted: Boolean,
            limited: Boolean,
        ) {
            photoAccessGranted = granted
            updatePhotoAccess(granted, limited)
            if (!granted) {
                // 거부됐다고 시트를 안 열면 초안 만들기를 눌렀는데 아무 일도 일어나지 않는다.
                // 열어서 왜 비었는지 알리고 설정으로 나가거나 사진 없이 이어 가게 둔다.
                updateState {
                    copy(
                        isPhotoSheetVisible = true,
                        isPhotoAccessDenied = true,
                        isPhotoLoading = false,
                        pendingPhotoIds = emptySet(),
                    )
                }
                return
            }
            updateState {
                copy(
                    isPhotoSheetVisible = true,
                    isPhotoAccessDenied = false,
                    pendingPhotoIds = selectedPhotoIds,
                    isPhotoLoading = true,
                    isPhotoAccessLimited = limited,
                )
            }
            loadPhotoCandidates(force = true)
        }

        private fun refreshPhotos(
            hasAccess: Boolean,
            limited: Boolean,
        ) {
            photoAccessGranted = hasAccess
            updatePhotoAccess(hasAccess, limited)
            if (!hasAccess) {
                val wasSheetVisible = state.value.isPhotoSheetVisible
                clearPhotoCandidates()
                // 설정에 다녀와 허용하지 않고 돌아오면 여기서 시트가 닫힌다. 튜토리얼이 연 시트였으면 이어 가야 한다 —
                // 시트 단계에 남겨 두면 홈은 그 단계를 그리지 않아 안내가 사라지고, 튜토리얼도 끝나지 않는다.
                if (wasSheetVisible) resumeCoachmarkAfterPhotoSheet()
                return
            }
            // 거부 안내의 `설정 열기` 로 나갔다 허용하고 돌아오는 경로다. 복귀는
            // `ResolvePhotoAccess` 가 아니라 이 갱신으로 들어오므로, 여기서 풀지 않으면 사진을
            // 불러오고도 시트가 계속 거부 안내를 띄운다.
            updateState { copy(isPhotoAccessLimited = limited, isPhotoAccessDenied = false) }
            loadPhotoCandidates(force = true)
        }

        private fun togglePhoto(mediaStoreId: Long) {
            val current = state.value
            if (current.isInputLocked) return
            if (current.availablePhotos.none { it.mediaStoreId == mediaStoreId }) return
            // 상한 안내는 시트·크게 보기가 선택 상태로 직접 그린다. 스낵바는 두 창 뒤 홈에 떠 보이지 않고, 시트를
            // 닫은 뒤에야 드러나 엉뚱한 때 읽힌다.
            if (mediaStoreId !in current.pendingPhotoIds && current.isPhotoSelectionFull) return
            updateState {
                copy(
                    pendingPhotoIds =
                        if (mediaStoreId in pendingPhotoIds) {
                            pendingPhotoIds - mediaStoreId
                        } else {
                            pendingPhotoIds + mediaStoreId
                        },
                )
            }
        }

        /** 고르던 것을 버리고 닫는다. 확정해 둔 선택은 그대로다. */
        private fun dismissPhotoSheet() {
            updateState { copy(isPhotoSheetVisible = false, isPhotoAccessDenied = false, pendingPhotoIds = emptySet()) }
            resumeCreateAfterPhotoSheet()
            resumeCoachmarkAfterPhotoSheet()
        }

        /** 고른 사진을 홈에 돌려주고 닫는다. */
        private fun confirmPhotoSelection() = closePhotoSheet { pendingPhotoIds }

        /** 고르지 않고 닫는다. 이전에 고른 것도 비운다. */
        private fun continueWithoutPhotos() = closePhotoSheet { emptySet() }

        /**
         * 사진 시트를 닫는다. **생성으로 넘어가지 않는다.**
         *
         * 종전에는 시트가 만들기 흐름의 첫 단계라 확정하면 곧장 다음 화면으로 갔다. 이제 사진은
         * 홈 카드에서 고르는 것이라, 확정은 고른 결과를 홈에 돌려주고 닫는 일까지다 — 만들기는
         * 사용자가 CTA 를 눌러 시작한다.
         */
        private fun closePhotoSheet(selected: HomeUiState.() -> Set<Long>) {
            if (state.value.isInputLocked) return
            preparedPhotoCache = null
            updateState {
                copy(
                    selectedPhotoIds = selected(),
                    pendingPhotoIds = emptySet(),
                    isPhotoSheetVisible = false,
                    isPhotoAccessDenied = false,
                    draftStatus = DraftCreationStatus.IDLE,
                    draftRetryMode = null,
                    draftMessage = null,
                ).withSourceSummary(summaryItems, photoCandidates)
            }
            resumeCreateAfterPhotoSheet()
            resumeCoachmarkAfterPhotoSheet()
        }

        /**
         * 확인 다이얼로그에서 사진을 고르러 간다. 다이얼로그와 제출용 스냅샷을 거두고 사진 시트를 연다.
         *
         * 취소가 아니라 만들기 흐름 안의 한 걸음이라 중단으로 기록하지 않는다. 시트가 닫히면
         * [resumeCreateAfterPhotoSheet] 가 이어 간다.
         */
        private fun pickPhotosForCreate() {
            if (confirmedSubmission == null) return
            closeCreateConfirm()
            draftConsentSessionStore.clearPreparation()
            resumesCreateAfterPhotoSheet = true
            startPhotoSelection()
        }

        /**
         * 다이얼로그에서 사진을 고르러 왔다면, 시트가 어떻게 닫혔든(선택 완료·사진 없이 계속·닫기) 다이얼로그를
         * 새로 만들어 다시 띄운다. 그만두려면 다이얼로그의 `취소` 를 누른다.
         */
        private fun resumeCreateAfterPhotoSheet() {
            if (!resumesCreateAfterPhotoSheet) return
            resumesCreateAfterPhotoSheet = false
            prepareDraftConsent(isResume = true)
        }

        /**
         * 홈 튜토리얼을 띄울 때를 기다린다. 보지 않았고 처리하지 않은 팝업 공지가 없으면 추천 날짜 시트를 띄운다.
         *
         * 공지가 먼저 와 있으면 공지를 모두 처리한 뒤에, 앱 시작 스플래시가 덮고 있으면 사라진 뒤에 띄운다([HomeOverlayTurn]).
         * debug 초기화로 보지 않은 상태가 되면 다시 띄운다 — 이 ViewModel 은 Activity 범위라 수집 실험실에 가 있어도 관찰이
         * 이어지고, 시트는 홈이 그릴 때 보인다.
         */
        private fun observeTutorial() =
            safeLaunch {
                combine(observeTutorialSeen(Tutorial.HOME), homeOverlayTurn.blocksTutorial) { seen, blocked ->
                    !seen && !blocked
                }.distinctUntilChanged()
                    .collectLatest { canStart -> if (canStart) showDateRecommendation() }
            }

        /**
         * 추천을 계산해 시트를 띄운다. 실패하면 띄우지 않는다 — 튜토리얼 때문에 홈이 막히면 안 된다.
         *
         * 다른 창(사진 시트·날짜 피커·확인 다이얼로그)이 떠 있거나 만드는 중이면 닫힐 때까지 기다린다. 고르는 도중에 날짜를
         * 옮기면 안 된다. 이미 기록이 있는 날은 추천하지 않으므로 최근 한 달의 기록 상태부터 받는다 — 못 받은 달은 거르지 않는다.
         */
        private suspend fun showDateRecommendation() {
            try {
                state.first { it.dateRecommendation == null && it.canShowTutorial }
                // 공지를 기다리는 사이 이미 끝낸 시도가 다시 불릴 수 있다. 저장된 값으로 한 번 더 본다.
                if (observeTutorialSeen(Tutorial.HOME).first()) return
                val recommendation = recommendDates()
                // 계산하는 사이 다른 창이 떴으면 처음부터 다시 기다린다.
                if (!state.value.canShowTutorial) return showDateRecommendation()
                val entryPoint = getTutorialEntryPoint(Tutorial.HOME)
                homeOverlayTurn.setTutorialActive(true)
                logTutorial(tutorialAnalytics.begin(entryPoint, stepCount = FIRST_RUN_STEP_COUNT))
                updateState { copy(dateRecommendation = recommendation) }
                logTutorial(tutorialAnalytics.stepViewed(AnalyticsTutorialStep.HOME_DATE_RECOMMENDATION))
                // 계산하는 사이 사진 접근이 바뀌었으면 바뀐 접근으로 다시 센다.
                if (photoAccess != null && photoAccess != recommendation.photoAccess) refreshRecommendation()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Logger.w(LogDomain.MVI, "튜토리얼 추천 날짜를 만들지 못함: ${e::class.simpleName}")
            }
        }

        /** 최근 한 달의 기록 상태를 받고 추천을 계산한다. 계산을 시작할 때의 사진 접근을 함께 싣는다. */
        private suspend fun recommendDates(): HomeDateRecommendation {
            val access = photoAccess ?: HomeRecommendationPhotoAccess.FULL
            val today = LocalDate.now(clock.withZone(zone))
            recommendationMonths(today).forEach { month ->
                try {
                    fetchMonthlyRecords(month)
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    // 기록이 있는 날을 다 거르지 못할 뿐이다. 그 날을 고르면 홈이 기존 기록을 보여 준다.
                }
            }
            val current = state.value
            val dates =
                recommendTutorialDates(
                    today = today,
                    zone = zone,
                    range = current.defaultRange,
                    retentionDays = current.retentionDays,
                    excludedDates = current.savedRecordDates + current.draftRecordDates,
                )
            return HomeDateRecommendation(dates = dates, photoAccess = access)
        }

        /**
         * 사진 접근을 받았다(복귀 · 권한 요청 결과). 추천 화면이 떠 있으면 그 자리에서 다시 센다 — 허용하고 돌아오면 닫지
         * 않고 바로 카드가 보여야 한다. 일부 허용은 접근이 그대로여도 사진을 더 골랐을 수 있어 다시 센다.
         */
        private fun updatePhotoAccess(
            granted: Boolean,
            limited: Boolean,
        ) {
            val access =
                when {
                    !granted -> HomeRecommendationPhotoAccess.NONE
                    limited -> HomeRecommendationPhotoAccess.LIMITED
                    else -> HomeRecommendationPhotoAccess.FULL
                }
            photoAccess = access
            val shown = state.value.dateRecommendation ?: return
            if (access == shown.photoAccess && access != HomeRecommendationPhotoAccess.LIMITED) return
            refreshRecommendation()
        }

        private fun refreshRecommendation() {
            recommendationRefreshJob?.cancel()
            recommendationRefreshJob =
                safeLaunch {
                    val refreshed = recommendDates()
                    // 계산하는 사이 고르거나 건너뛰었으면 다시 띄우지 않는다.
                    if (state.value.dateRecommendation != null) updateState { copy(dateRecommendation = refreshed) }
                }
        }

        /**
         * 설정 `사용 방법 › 홈 화면 둘러보기`. 추천 시트 없이 **지금 날짜 그대로** 코치마크만 짚는다.
         *
         * 처음 볼 때와 같이 다른 창 · 만드는 중 · 처리하지 않은 팝업 공지가 있으면 기다린다. 봤다는 기록은 건드리지 않는다.
         */
        private fun observeTutorialReplay() =
            safeLaunch {
                tutorialReplayRequests.pending.filter { it == Tutorial.HOME }.collectLatest {
                    combine(state, homeOverlayTurn.blocksTutorial) { current, blocked ->
                        !blocked && current.dateRecommendation == null && current.canShowTutorial
                    }.first { it }
                    if (!tutorialReplayRequests.consume(Tutorial.HOME)) return@collectLatest
                    homeOverlayTurn.setTutorialActive(true)
                    logTutorial(
                        tutorialAnalytics.begin(AnalyticsTutorialEntryPoint.SETTINGS_HOME, stepCount = HomeCoachmarkStep.entries.size),
                    )
                    startHomeCoachmark()
                }
            }

        /** 추천이 거슬러 보는 날짜(어제부터 29일 전)가 걸친 달. */
        private fun recommendationMonths(today: LocalDate): List<YearMonth> =
            listOf(
                today.minusDays(RecommendTutorialDatesUseCase.LOOKBACK_DAYS - 1L),
                today.minusDays(1),
            ).map(YearMonth::from).distinct()

        /**
         * 추천한 날을 골랐다. 날짜 피커에서 다른 날을 고른 것과 같다 — 그 날과 기본 범위로 확정한다. 그 날 위에서 코치마크를
         * 시작한다.
         */
        private fun pickRecommendedDate(
            date: LocalDate,
            method: AnalyticsTutorialPickMethod,
        ) {
            val rank = state.value.dateRecommendation?.dates?.indexOfFirst { it.date == date }?.takeIf { it >= 0 }
            if (rank != null) {
                logRecommendationAction(
                    AnalyticsTutorialRecommendationAction.PICK_RECOMMENDED,
                    pick = AnalyticsTutorialDatePick(rank = rank + 1, method = method),
                )
            }
            if (!closeDateRecommendation()) return
            val current = state.value
            val canMove =
                !current.isDateLocked &&
                    isSelectableRecordDate(date, LocalDate.now(clock.withZone(zone)), current.retentionDays)
            if (canMove) {
                val range = current.defaultRange
                commitDatePicker(
                    HomeDatePickerSession(date = date, startTime = range.startTime, endDay = range.endDay(), endTime = range.endTime),
                )
            }
            startHomeCoachmark()
        }

        /**
         * `다른 날 직접 고르기`. 추천 시트를 내리고 날짜 피커를 연다. 피커에서 날짜를 확정하면 그 날 위에서 코치마크를 시작하고,
         * 그냥 닫으면 추천 시트로 돌아온다. 튜토리얼을 끝내는 길은 건너뛰기뿐이다.
         */
        private fun pickOtherRecommendedDate() {
            val recommendation = state.value.dateRecommendation ?: return
            showDatePicker()
            // 피커를 열지 못했으면(만드는 중) 시트를 그대로 둔다.
            if (state.value.datePicker == null) return
            logRecommendationAction(AnalyticsTutorialRecommendationAction.PICK_OTHER_DATE)
            recommendationBehindPicker = recommendation
            updateState { copy(dateRecommendation = null) }
        }

        /** `다른 날 직접 고르기` 로 연 피커를 확정 없이 닫았다. 내려 둔 추천 시트를 다시 띄운다. */
        private fun returnToRecommendation() {
            val recommendation = recommendationBehindPicker ?: return
            recommendationBehindPicker = null
            updateState { copy(dateRecommendation = recommendation) }
        }

        /** 추천 시트의 `건너뛰기` · 뒤로가기. 코치마크 없이 홈 튜토리얼을 마친다. 튜토리얼을 끝내는 길은 이것뿐이다. */
        private fun skipDateRecommendation(via: AnalyticsTutorialExitVia) {
            if (state.value.dateRecommendation == null) return
            logRecommendationAction(AnalyticsTutorialRecommendationAction.SKIP)
            logTutorial(tutorialAnalytics.skip(AnalyticsTutorialStep.HOME_DATE_RECOMMENDATION, via))
            closeDateRecommendation()
            finishHomeTutorial()
        }

        /** 코치마크에서 뒤로가기. 지금 단계에서 건너뛴 것으로 남기고 홈 튜토리얼을 마친다. */
        private fun skipCoachmark() {
            val step = state.value.homeCoachmark ?: return
            logTutorial(tutorialAnalytics.skip(step.analyticsStep, AnalyticsTutorialExitVia.BACK))
            finishHomeTutorial()
        }

        /** 추천 시트에서 고른 행동을 남긴다. 그때 보이던 추천의 카드 수와 사진 접근을 함께 싣는다. */
        private fun logRecommendationAction(
            action: AnalyticsTutorialRecommendationAction,
            pick: AnalyticsTutorialDatePick? = null,
        ) {
            val recommendation = state.value.dateRecommendation ?: return
            logTutorial(
                tutorialAnalytics.dateRecommendationAction(
                    action = action,
                    recommendedCount = recommendation.dates.size,
                    photoAccess = recommendation.photoAccess.analyticsValue,
                    pick = pick,
                ),
            )
        }

        /** 튜토리얼 이벤트를 보낸다. 회차가 없어 만들지 않았으면(null) 아무것도 하지 않는다. */
        private fun logTutorial(event: AnalyticsEvent?) {
            event ?: return
            safeLaunch { analyticsHelper.log(event) }
        }

        /**
         * 추천 시트를 닫는다. 홈 튜토리얼은 아직 이어진다 — 팝업 공지는 코치마크까지 마칠 때까지 기다린다.
         *
         * @return 시트가 떠 있어 닫았는지. 이미 닫힌 뒤 늦게 온 입력은 무시한다.
         */
        private fun closeDateRecommendation(): Boolean {
            if (state.value.dateRecommendation == null) return false
            updateState { copy(dateRecommendation = null) }
            return true
        }

        /** `다른 날 직접 고르기` 로 연 피커에서 날짜를 확정했다. 그 날 위에서 코치마크를 시작한다. */
        private fun startCoachmarkAfterPicker() {
            if (recommendationBehindPicker == null) return
            recommendationBehindPicker = null
            startHomeCoachmark()
        }

        private fun startHomeCoachmark() = showHomeCoachmark(HomeCoachmarkStep.entries.first())

        /**
         * 코치마크 [step] 을 띄우고 보인 것으로 남긴다. 단계를 띄우는 길은 모두 이것을 거친다.
         *
         * 사진 시트 위 단계는 여기서 세지 않는다. 시트는 권한 확인 뒤에 열리고, 열려도 짚을 사진이 없으면(거부 · 불러오는 중 · 빈 범위)
         * 코치마크를 그리지 않는다 — 시트가 실제로 그린 때 [logPhotoSheetCoachmarkViewed] 로 센다.
         */
        private fun showHomeCoachmark(step: HomeCoachmarkStep) {
            updateState { copy(homeCoachmark = step) }
            if (!step.isInPhotoSheet) logTutorial(tutorialAnalytics.stepViewed(step.analyticsStep))
        }

        /** 사진 시트가 코치마크 [step] 을 그렸다. 지금 그릴 단계가 아니면(늦게 온 알림) 세지 않는다. 회차마다 장별로 한 번이다. */
        private fun logPhotoSheetCoachmarkViewed(step: HomeCoachmarkStep) {
            if (state.value.visiblePhotoSheetCoachmark != step) return
            logTutorial(tutorialAnalytics.stepViewed(step.analyticsStep))
        }

        private fun nextCoachmark() {
            val step = state.value.homeCoachmark ?: return
            val next = HomeCoachmarkStep.entries.getOrNull(step.ordinal + 1)
            when {
                next == null -> {
                    logTutorial(tutorialAnalytics.complete())
                    finishHomeTutorial()
                }
                next.isInPhotoSheet && state.value.isInputLocked ->
                    // 사진을 바꿀 수 없는 날은 시트를 열지 않고 시트 단계를 건너뛴다.
                    showHomeCoachmark(HomeCoachmarkStep.entries.first { it > step && !it.isInPhotoSheet })
                step == HomeCoachmarkStep.PHOTO -> openPhotoSheetInTutorial(sheetStep = next)
                // 시트 단계를 마쳤다. 코치마크를 걷고 직접 고르게 한다 — 시트가 닫히면 이어 간다.
                step.isInPhotoSheet && !next.isInPhotoSheet -> {
                    coachmarkAfterPhotoSheet = next
                    updateState { copy(homeCoachmark = null) }
                }
                else -> showHomeCoachmark(next)
            }
        }

        /**
         * 사진 단계를 지나며 실제 사진 시트를 열고 시트 위 첫 단계([sheetStep])로 간다. 홈 사진 카드만 짚으면 고르는 곳을 보지 못한다.
         *
         * 권한이 없으면 평소처럼 고지·요청을 거쳐 거부 안내 시트가 열린다. 그때는 짚을 사진이 없어 시트가 코치마크를 그리지 않는다.
         * 어느 길이든 시트가 닫히면 시트 다음 단계부터 잇는다([resumeCoachmarkAfterPhotoSheet]).
         */
        private fun openPhotoSheetInTutorial(sheetStep: HomeCoachmarkStep) {
            coachmarkAfterPhotoSheet = HomeCoachmarkStep.entries.first { it > sheetStep && !it.isInPhotoSheet }
            showHomeCoachmark(sheetStep)
            startPhotoSelection()
        }

        /** 튜토리얼이 연 사진 시트가 닫혔다. 골랐든 그냥 닫았든 코치마크를 잇는다 — 시트를 닫는 것으로는 튜토리얼이 끝나지 않는다. */
        private fun resumeCoachmarkAfterPhotoSheet() {
            val step = coachmarkAfterPhotoSheet ?: return
            coachmarkAfterPhotoSheet = null
            showHomeCoachmark(step)
        }

        /**
         * 홈 튜토리얼을 마치고 본 것으로 남긴다. 끝까지 봤든 중간에 건너뛰었든 다시 띄우지 않는다. 기다리던 팝업 공지가 이제 뜬다.
         *
         * 마치기 전에 앱을 내리면 기록이 남지 않아 다음에 추천 시트부터 다시 뜬다.
         */
        private fun finishHomeTutorial() {
            recommendationBehindPicker = null
            coachmarkAfterPhotoSheet = null
            updateState { copy(dateRecommendation = null, homeCoachmark = null) }
            homeOverlayTurn.setTutorialActive(false)
            safeLaunch { markTutorialSeen(Tutorial.HOME) }
        }

        /**
         * 날짜 피커를 연다.
         *
         * 받아 둔 달을 비워 다시 조회하게 한다 — 이 화면에서 초안을 만들어 저장하고 돌아오면
         * 그 날짜가 저장됨으로 바뀌는데, 한 번 받은 값을 계속 쓰면 초안 도트로 남는다.
         * 표시하던 날짜는 지우지 않는다(다시 받는 사이 비었다 차면 격자가 깜빡인다).
         */
        private fun showDatePicker() {
            if (state.value.isDateLocked) return
            loadedRecordMonths.clear()
            updateState {
                copy(
                    datePicker =
                        HomeDatePickerSession(
                            date = selectedDate,
                            startTime = startTime,
                            endDay = endDay,
                            endTime = endTime,
                        ),
                )
            }
        }

        /** 피커를 닫는다. 세션 전체를 버리므로 아무것도 확정되지 않고 기록 창도 그대로다. */
        private fun dismissDatePicker() {
            updateState { copy(datePicker = null, timeSheet = null) }
            returnToRecommendation()
        }

        /**
         * 피커 안에서 날짜를 고른다. 범위도 그 날짜에 맞춘다.
         *
         * 다른 날짜는 저장된 기본값으로 돌아간다 — `이 날만` 으로 바꾼 범위는 그 날짜에만 쓴 것이다. 지금 홈 날짜로
         * 되돌아오면 지금 범위를 다시 보여 준다. 같은 날짜를 다시 누르면 그대로 둔다. 기본값으로 쓰려면 시간 시트의
         * `항상 이 시간으로` 가 곧바로 저장하므로, 피커 안에 저장을 기다리는 임시 기본값은 없다.
         */
        private fun pickDate(date: LocalDate) {
            val session = state.value.datePicker ?: return
            if (date == session.date) return
            if (!isSelectableRecordDate(date, LocalDate.now(clock.withZone(zone)), state.value.retentionDays)) return
            updateState {
                val range = if (date == selectedDate) recordRange else defaultRange
                copy(
                    datePicker =
                        session.copy(
                            date = date,
                            startTime = range.startTime,
                            endDay = range.endDay(),
                            endTime = range.endTime,
                        ),
                )
            }
        }

        /** 피커의 확인. 날짜와 범위를 한 번에 확정한다. */
        private fun confirmDatePicker() {
            val current = state.value
            val session = current.datePicker ?: return
            // 피커를 연 뒤 생성이 시작됐으면 날짜를 옮기지 않는다. 확인이 아무 일도 안 하면 닫히지 않은
            // 다이얼로그만 남으므로 세션을 버린다.
            if (current.isDateLocked) return dismissDatePicker()
            commitDatePicker(session)
            startCoachmarkAfterPicker()
        }

        /**
         * 세션을 홈 상태로 옮기고 피커를 닫는다.
         *
         * 날짜와 범위를 **한 번의 상태 갱신**으로 옮긴다. 따로 옮기면 그 사이 한 번은 새 날짜 + 옛 범위의 창으로
         * 카드를 센다. 기록 창이 바뀐 경우에만 창 갱신을 한 번 부른다.
         */
        private fun commitDatePicker(
            session: HomeDatePickerSession,
            keepsPickerOpen: Boolean = false,
        ) {
            // 피커로 고른 날짜는 사용자가 범위를 지정한 것이라 기본 날짜가 바뀌어도 옮기지 않는다.
            // 지금 날짜를 그대로 다시 골라도 마찬가지다.
            dateSource = DateSource.USER
            // 날짜를 확정한 시점부터 미리 긁어 둬야 최종 생성에서 기다리는 시간이 짧다.
            startAutoCollectionAhead()
            val isDateChanged = session.date != state.value.selectedDate
            val isRangeChanged = !session.hasRangeOf(state.value.startTime, state.value.endDay, state.value.endTime)
            // 바뀌었는지와 따로 본다. 보이던 범위를 그대로 확인해도 사용자가 고른 것이라 늦게 읽힌 기본값이 덮으면 안 된다.
            hasUserRange = true
            updateState {
                // 시간 시트에서 확정하면 시트만 닫고 피커는 확정한 값으로 열어 둔다.
                val closed = copy(datePicker = session.takeIf { keepsPickerOpen }, timeSheet = null)
                if (!isDateChanged && !isRangeChanged) return@updateState closed
                // 범위는 세션이 이미 날짜에 맞춰 두었다(다른 날짜는 기본값, 그 뒤에 고쳤으면 고친 값).
                val next =
                    closed.copy(
                        selectedDate = session.date,
                        startTime = session.startTime,
                        endDay = session.endDay,
                        endTime = session.endTime,
                        // 같은 날 범위만 바꿨으면 방금 끝난 완료 표시는 그대로 둔다 — 기록은 그대로 있다.
                        draftStatus =
                            if (!isDateChanged && draftStatus == DraftCreationStatus.SUCCESS) draftStatus else DraftCreationStatus.IDLE,
                        draftRetryMode = null,
                        draftMessage = null,
                        selectedRecord = if (isDateChanged) cachedRecordState(session.date) else selectedRecord,
                    ).withSourceSummary(summaryItems, photoCandidates)
                if (isDateChanged) next.withDraftTrackingForSelectedDate(draftTaskCoordinator.state.value) else next
            }
            if (!isDateChanged && !isRangeChanged) return
            onRecordWindowChanged()
            if (isDateChanged) refreshSelectedRecord()
        }

        /**
         * 피커가 보여 주는 달의 기록 상태를 받는다.
         *
         * 실패는 조용히 넘긴다 — 못 받으면 그 달은 도트 없이 남는다. 여기서 오류를 띄우면 날짜를
         * 고르려던 흐름만 끊긴다.
         */
        private fun loadMonthlyRecords(month: YearMonth) {
            // 실행 전에 표시한다. 같은 달 요청이 연달아 오면 앞의 조회가 시작되기 전이라도 한 번만 부른다.
            if (!loadedRecordMonths.add(month)) return
            safeLaunch(onError = { loadedRecordMonths.remove(month) }) { fetchMonthlyRecords(month) }
        }

        /**
         * 한 달의 기록을 받아 초안·저장 날짜로 나눠 담는다.
         *
         * 그 달의 이전 결과를 걷어내고 다시 채운다 — 다른 화면에서 저장하거나 지웠을 수 있다. 상태를
         * 모르는 기록(필드 누락·미지 literal)은 어느 쪽에도 넣지 않는다 — 모르는 값을 초안으로 읽으면
         * 열어 볼 것이 없는 날을 열게 한다.
         */
        private suspend fun fetchMonthlyRecords(month: YearMonth) {
            loadedRecordMonths.add(month)
            val records =
                try {
                    getMonthlyDailyRecordsUseCase(month).getOrThrow()
                } catch (error: Throwable) {
                    // 못 받은 달을 받은 것으로 남기면 피커가 그 달을 다시 부르지 않는다.
                    loadedRecordMonths.remove(month)
                    throw error
                }
            val saved = records.datesWith(DailyRecordStatus.SAVED)
            val drafts = records.datesWith(DailyRecordStatus.DRAFT)
            updateState {
                copy(
                    savedRecordDates = savedRecordDates.filterNotTo(mutableSetOf()) { YearMonth.from(it) == month } + saved,
                    draftRecordDates = draftRecordDates.filterNotTo(mutableSetOf()) { YearMonth.from(it) == month } + drafts,
                )
            }
        }

        private fun List<MonthlyDailyRecord>.datesWith(status: DailyRecordStatus): Set<LocalDate> =
            filter { it.status == status }.mapTo(mutableSetOf(), MonthlyDailyRecord::recordDate)

        /**
         * 고른 날짜의 서버 기록을 다시 판정한다. CTA `타임라인 확인하기` 의 근거다.
         *
         * 판정은 **고른 날짜의 단건 조회 하나**로 한다. 응답에 저장 상태와 이벤트가 함께 오므로 월별 조회를
         * 기다리지 않는다 — 기다리면 왕복이 둘이라 버튼이 한 박자 늦게 바뀐다. 이벤트까지 보는 이유는
         * 서버가 생성 요청을 받으면 AI 로 보내기 전에 기록부터 만들고, 실패한 작업이 남긴 빈 기록도 지우지
         * 않기 때문이다. 월별 조회는 달력 도트를 위해 따로 새로 받는다.
         *
         * 판정이 끝나기 전에 날짜가 바뀌면 결과를 버린다. 실패하면 받아 둔 판정을 그대로 둔다.
         */
        private fun refreshSelectedRecord() {
            val date = state.value.selectedDate
            safeLaunch(onError = {}) { fetchMonthlyRecords(YearMonth.from(date)) }
            recordStateJob?.cancel()
            // 생성 중인 날짜는 CTA 가 제작중으로 먼저 잡는다. 아직 이벤트가 없을 기록을 묻지 않는다.
            if (state.value.draftStatus.isDateLocked) return
            recordStateJob = safeLaunch(onError = {}) { applySelectedRecord(date, recordStateOf(date)) }
        }

        private suspend fun recordStateOf(date: LocalDate): HomeRecordState =
            when (val outcome = getDailyRecordUseCase(date).getOrThrow()) {
                is DailyRecordReadOutcome.Record -> outcome.value.toHomeRecordState()
                DailyRecordReadOutcome.Unavailable -> HomeRecordState.NONE
            }

        /** 상태를 모르는 기록은 저장으로 확인되지 않았으므로 초안으로 본다([DailyTimeline] 계약). */
        private fun DailyTimeline.toHomeRecordState(): HomeRecordState =
            when {
                status == DailyRecordStatus.SAVED -> HomeRecordState.SAVED
                events.isEmpty() -> HomeRecordState.EMPTY_DRAFT
                else -> HomeRecordState.DRAFT
            }

        private fun applySelectedRecord(
            date: LocalDate,
            record: HomeRecordState,
        ) {
            updateState { if (selectedDate == date) copy(selectedRecord = record) else this }
        }

        /**
         * 받아 둔 달로 곧바로 판정한다. 날짜를 옮기는 순간에 쓰고, 단건 조회가 뒤이어 바로잡는다.
         *
         * 초안은 이벤트를 확인하기 전에도 **먼저 연다.** 확인까지 기다리면 달력에서 초안 날짜를 골랐는데
         * `만들기` 가 한 박자 머물다 바뀐다(실기기 확인). 빈 초안은 생성이 실패해 남은 것이라 드물고,
         * 그때만 `확인하기` 가 잠깐 보였다가 `만들기` 로 돌아간다.
         */
        private fun HomeUiState.cachedRecordState(date: LocalDate): HomeRecordState =
            when (date) {
                in savedRecordDates -> HomeRecordState.SAVED
                in draftRecordDates -> HomeRecordState.DRAFT
                else -> HomeRecordState.NONE
            }

        /**
         * 카드 건수를 다시 센다.
         *
         * 전송 예정 수(N)는 후보 수만으로 알 수 없다 — 타입별 상한과 정제를 거친 뒤의 값이라
         * 선택 정책을 돌려야 나온다. **측정 리포트는 발행하지 않는다**(제출 시점만 발행).
         *
         * 제외 집합은 세션 스토어가 소유한다 — 홈이 본문 건수를 세고 상세가 토글하므로 한쪽이
         * 가지면 다른 쪽이 못 본다.
         */
        private fun HomeUiState.withSourceSummary(
            allItems: List<SourceItem>,
            photoCandidates: List<PhotoCandidate>,
        ): HomeUiState {
            // 받아 둔 일정은 조회가 실패하면 이전 날짜의 것으로 남는다. 시간 지정 일정은 아래 창 판정이 거르지만
            // 종일 일정은 날짜로 거르므로 여기서 이 날짜 기준으로 다시 거른다.
            val items = allItems.inRecordOf(selectedDate)
            val window = recordDateWindow(zone)
            val selection =
                window?.let { prepareTimelineDraftSelectionUseCase(it, items, reportsMeasurement = false).getOrNull() }
            // 카드가 CTA 전에도 상세를 열 수 있도록 스냅샷을 상시로 유지한다. 같은 내용이면
            // 스토어가 갱신 번호를 올리지 않으므로 여기서 몇 번 불러도 상세가 흔들리지 않는다.
            if (window != null && selection != null) {
                draftConsentSessionStore.updateSelection(selectedDate, zone, window, selection)
            } else {
                draftConsentSessionStore.clearSelection()
            }
            return refreshSourceSummary(
                items = items,
                photoCandidates = photoCandidates,
                zone = zone,
                selection = selection,
                // 카드의 `M개 중 N개` 는 실제 제출과 같은 규칙으로 세야 한다. 위치를 통째로
                // 끈 경우가 제외 집합에 들어 있지 않아, 집합만 보면 0건을 보내면서 카드는
                // `1개 중 1개` 라고 적는다.
                excludedRawIds = selection?.let(draftConsentSessionStore::excludedRawIdsFor).orEmpty(),
            )
        }

        /** [recordDate] 기록에 넣을 수 없는 종일 일정을 뺀다([CalendarAllDayRecordPolicy]). */
        private fun List<SourceItem>.inRecordOf(recordDate: LocalDate): List<SourceItem> =
            filter { CalendarAllDayRecordPolicy.belongsTo(it, recordDate, zone) }

        private fun moveToDate(date: LocalDate) {
            updateState {
                if (date == selectedDate) return@updateState this
                // 범위는 건드리지 않는다. 기본 날짜로 옮기는 것은 피커로 확정한 적이 없을 때뿐이라 범위는 이미
                // 기본값이다(범위를 바꾸는 길은 피커의 확인 하나이고, 그것이 날짜 출처를 USER 로 바꾼다).
                val next =
                    copy(
                        selectedDate = date,
                        draftStatus = DraftCreationStatus.IDLE,
                        draftRetryMode = null,
                        draftMessage = null,
                        selectedRecord = cachedRecordState(date),
                    )
                next
                    .withSourceSummary(summaryItems, photoCandidates)
                    .withDraftTrackingForSelectedDate(draftTaskCoordinator.state.value)
            }
            onRecordWindowChanged()
            refreshSelectedRecord()
        }

        /**
         * 달력상 오늘과 기본 날짜를 다시 계산한다.
         *
         * 이 ViewModel 은 Activity 범위라 생성 때 정한 날짜가 앱이 살아 있는 내내 남는다. 그러면 다음 날
         * 돌아와도 어제 창으로 카드를 세고, 모르는 채 어제 초안을 만든다. 그래서 복귀와 날짜가 바뀌는
         * 시각마다 부르고, 날짜를 고르지 않은 사람만 기본 날짜로 옮긴다.
         *
         * 옮기지 않는 경우:
         * - 피커로 고른 날짜, 진행 중인 작업에 맞춘 날짜 — 사용자가 지정했거나 결과를 기다리는 날이다.
         * - 제출·생성 중 — 확정한 스냅샷의 날짜와 화면이 어긋난다.
         * - 날짜에 묶인 시트(사진·시간·날짜 피커)가 열려 있을 때 — 고르는 도중에 재료가 바뀐다. 다음 복귀에서 옮긴다.
         */
        private fun refreshToday() {
            val currentZone = ZoneId.systemDefault()
            val isZoneChanged = currentZone != zone
            zone = currentZone
            val now = LocalDateTime.now(clock.withZone(zone))
            updateState { if (today == now.toLocalDate()) this else copy(today = now.toLocalDate()) }
            // 변경 신호는 provider 마다 알리는 방식이 달라 놓칠 수 있다. 복귀마다 다시 읽어 맞춘다.
            requestCalendarRefresh()

            val current = state.value
            val defaultDate = HomeDefaultDate.of(now)
            val canMove =
                dateSource == DateSource.DEFAULT &&
                    !current.isDateLocked &&
                    !current.isPhotoSheetVisible &&
                    current.timeSheet == null &&
                    current.datePicker == null
            when {
                canMove && current.selectedDate != defaultDate -> moveToDate(defaultDate)
                // 같은 날짜라도 시간대가 바뀌면 기록 창의 시각이 달라진다.
                isZoneChanged -> onRecordWindowChanged()
            }
        }

        /** 날짜 피커 세션의 범위로 시트를 연다. 임시로 고른 날짜를 기준으로 당일·익일을 센다. */
        private fun showTimeSheet(field: HomeTimeField) {
            val session = state.value.datePicker ?: return
            updateState {
                copy(
                    timeSheet =
                        HomeTimeSheetState(
                            recordDate = session.date,
                            startTime = session.startTime,
                            endDay = session.endDay,
                            endTime = session.endTime,
                            expandedField = field,
                        ),
                )
            }
        }

        /**
         * 종료 줄의 날짜 롤러가 당일·익일 선택을 겸하므로 고른 날짜를 그대로 종료 일시로 받는다.
         *
         * 시작을 늦추면 최소 길이 때문에 종료 하한이 밀리므로, 이미 고른 종료가 범위 밖이 되면
         * 경계로 붙여 둔다 — 그대로 두면 롤러에 없는 값이 남아 확인만 막힌다.
         */
        private fun changeSheetTime(
            field: HomeTimeField,
            date: LocalDate,
            time: LocalTime,
        ) {
            updateState {
                val sheet = timeSheet ?: return@updateState this
                val next =
                    when (field) {
                        HomeTimeField.START -> sheet.withStartTime(time)
                        HomeTimeField.END -> sheet.withEnd(date.atTime(time))
                    }
                copy(timeSheet = next)
            }
        }

        /**
         * 시트의 확인(`확인` · `이 날만`). **피커에서 고른 날짜와 이 범위를 곧바로 확정하고 시트만 닫는다.** 피커는 확정한
         * 값으로 열어 둔다(사용자 결정).
         *
         * 시트에서 고른 범위를 피커의 확인까지 한 번 더 눌러야 반영하면, 피커를 취소·바깥 탭으로 닫는 순간 고른 범위가
         * 말없이 버려져 다시 열면 옛 범위가 나온다(실기기 제보: 06:00 으로 바꿨는데 다시 열면 05:45). 그래서 시트 버튼이
         * 곧 확정이고, 그 뒤 피커를 취소해도 되돌리지 않는다. 날짜만 바꿀 때는 지금처럼 피커의 확인을 쓴다.
         */
        private fun confirmTimeSheet() {
            val current = state.value
            val sheet = current.timeSheet ?: return
            val session = current.datePicker ?: return
            if (!sheet.isConfirmEnabled) return
            val confirmed = session.copy(startTime = sheet.startTime, endDay = sheet.endDay, endTime = sheet.endTime)
            // 피커를 연 뒤 생성이 시작됐으면 날짜를 옮기지 않는다(피커 확인과 같은 규칙).
            if (current.isDateLocked) return dismissDatePicker()
            commitDatePicker(confirmed, keepsPickerOpen = true)
        }

        /**
         * 시트의 `항상 이 시간으로`. `이 날만` 처럼 곧바로 확정하고, 더해서 기본값으로 저장한다. 저장에 실패해도 이번
         * 범위로는 쓰이고 실패만 알린다.
         */
        private fun saveSheetRangeAsDefault() {
            val sheet = state.value.timeSheet ?: return
            if (!sheet.isConfirmEnabled) return
            confirmTimeSheet()
            safeLaunch {
                setDefaultRecordRange(sheet.range).onFailure {
                    sendEffect(HomeUiSideEffect.ShowSnackbar("기본값으로 저장하지 못했어요. 다시 시도해 주세요."))
                }
            }
        }

        /**
         * 전송 스냅샷을 확정하고 동의 화면으로 이동한다.
         *
         * 사진 업로드·초안 생성 API 는 여기서 호출하지 않는다 — 동의 화면에서 필수 동의를 모두
         * 완료하고 CTA 를 선택한 경우에만 시작된다. 사진 상한 초과·접근 불가 사진 같은 입력
         * 오류는 동의 화면으로 이동하지 않고 홈에서 바로 수정하도록 안내한다.
         */
        private fun prepareDraftConsent(isResume: Boolean = false) {
            if (state.value.isInputLocked) return
            if (consentPreparationJob?.isActive == true) return
            // 제출이 이미 시작됐으면 중복 진입하지 않는다. **상시 스냅샷이 아니라 제출용
            // 스냅샷을 본다** — 상시 쪽은 늘 들어 있으므로 그것을 보면 CTA 가 영구히 막힌다.
            if (draftConsentSessionStore.preparation.value != null) return
            val current = state.value
            val window = current.recordDateWindow(zone)
            if (window == null) {
                sendEffect(HomeUiSideEffect.ShowSnackbar("종료 시각은 시작 시각보다 뒤로 설정해주세요."))
                return
            }
            // 연결이 없으면 확인 다이얼로그 · 로딩 화면으로 가지 않고 여기서 알린다. 보낸 뒤 끊기는 경우는 로딩 화면이 알린다.
            if (!networkConnectionChecker.isConnected()) {
                sendEffect(HomeUiSideEffect.ShowSnackbar(DraftSubmitFailureMessages.NETWORK))
                return
            }
            // `데이터 0건` 판정은 자동 수집과 최신 조회 뒤([showCreateConfirm])로 미룬다. 여기서 끊으면 아직 한 번도
            // 수집하지 않은 사용자가 수집 기회를 갖기 전에 생성이 막힌다.
            val shouldDiscardPreviousTask = current.draftRetryMode == DraftRetryMode.NEW_DRAFT
            val recordDate = current.selectedDate
            val dayRelation = AnalyticsRecordDayRelation.of(recordDate, clock)
            consentPreparationJob =
                safeLaunch(
                    onError = ::handleDraftCreationFailure,
                ) {
                    // 다이얼로그에서 사진을 고르고 돌아온 것은 같은 만들기의 이어짐이다. 시작을 두 번 세지 않는다.
                    if (!isResume) {
                        analyticsHelper.log(
                            AnalyticsEvent.TimelineCreateStarted(
                                recordDayRelation = dayRelation,
                                recordDate = recordDate,
                                tutorialFlowId = tutorialAnalytics.takeFlowIdForCreate(),
                            ),
                        )
                        isReviewStartPending = true
                    }
                    val isAutoCollectionIncomplete = awaitAutoCollection()
                    val selectedPhotoItems = prepareSelectedPhotos(current) ?: return@safeLaunch
                    // 화면이 들고 있던 관찰 결과 대신 저장소를 다시 읽어 수집분이 반영된 값을 쓴다.
                    val collected = getSourceItemsInWindowUseCase(window).filter { it.payload !is PhotoPayload }
                    // 일정도 카드가 받아 둔 값 대신 지금 다시 읽는다. 카드는 읽기 실패를 알리지 않고 이전 값을 들고 있다.
                    val freshCalendarEvents = readCalendarForSubmission(window, recordDate)
                    if (isAutoCollectionIncomplete || freshCalendarEvents == null) {
                        sendEffect(HomeUiSideEffect.ShowSnackbar("일부 데이터를 최신 상태로 불러오지 못했어요."))
                    }
                    // 읽지 못하면 카드가 마지막으로 읽어 둔 일정으로 계속한다. 일정을 빼고 준비하면 스토어가 목록에서
                    // 사라진 항목을 제외 집합에서도 걷어 내, 한 번의 조회 실패로 사용자가 뺀 일정이 다음 시도에 되살아난다.
                    // 받아 둔 일정은 다른 날짜로 읽은 것일 수 있어 이 날짜의 종일 규칙으로 다시 거른다.
                    val calendarEvents = freshCalendarEvents ?: calendarItems.inRecordOf(recordDate)
                    val selection =
                        prepareTimelineDraftSelectionUseCase(
                            window,
                            collected + calendarEvents + selectedPhotoItems,
                        ).getOrElse {
                            handleDraftCreationFailure(it)
                            return@safeLaunch
                        }
                    draftConsentSessionStore.prepare(
                        recordDate = current.selectedDate,
                        zone = zone,
                        window = window,
                        selection = selection,
                        discardActiveTask = shouldDiscardPreviousTask,
                    )
                    showCreateConfirm()
                }
        }

        /**
         * 확인 다이얼로그를 띄운다. 제출은 다이얼로그의 `만들기`([confirmCreateDraft])가 한다.
         *
         * 화면을 한 장 더 두지 않는다 — 보낼 데이터를 보여 주고 유형 상세로 들어가는 일은 이미
         * 홈 카드가 하므로, 남는 것은 "이 건수로 만들겠습니까" 라는 마지막 확인뿐이다.
         *
         * **보낼 것이 없어도 띄운다.** 처음부터 없었든 사용자가 모두 뺐든, 스낵바 한 줄로 끝내면 무엇을 하면 되는지
         * 모른 채 홈에 남는다. 빈 다이얼로그는 `만들기` 를 끄고 `사진 고르기` 로 이어 갈 길을 보여 준다.
         *
         * **기록이 너무 적은 날도 `만들기` 를 끈다.** 판정은 서버의 생성 가능 확인이 한다. 보낼 목록이 바뀌면 다이얼로그가
         * 이 함수로 다시 뜨므로(사진을 바꾸고 돌아올 때 등) 그때마다 새 목록으로 다시 묻는다.
         */
        private suspend fun showCreateConfirm() {
            val preparation = draftConsentSessionStore.preparation.value ?: return
            val accountSession = draftConsentSessionStore.accountSession.value
            // 확인한 목록 그대로 보여 주고 제출한다. 기다리는 사이 목록이 바뀌면 아래에서 새 목록으로 다시 묻는다.
            val submission = submissionOf(preparation)
            // 크레딧 · 생성 가능 여부를 받은 **뒤에** 띄운다. 먼저 띄우고 나중에 채우면 `만들기` 가 `충전하러 가기` 로 바뀌거나
            // 꺼져, 누르려던 것과 다른 버튼을 누르게 된다. 둘 다 못 받으면 막지 않는 쪽으로 띄운다(판정은 서버의 -1021 · 생성 요청).
            // 빈 다이얼로그는 어차피 만들 수 없어 묻지 않는다 — 서버도 만들 수 없다고 한다.
            val (credit, isCreatable) =
                if (submission.hasCreatableItems()) {
                    coroutineScope {
                        val credit = async { getTimelineCredit() }
                        val isCreatable = async { checkTimelineCreatable(submission.items, preparation.zone) }
                        credit.await() to isCreatable.await()
                    }
                } else {
                    null to false
                }
            // 기다리는 동안(최대 3초) 홈 입력은 잠기지 않는다. 그사이 날짜 · 범위를 바꿨거나 계정이 바뀌었으면 이 시도는
            // 낡았다 — 띄우면 홈에 보이는 날짜와 다른 날짜로 제출되거나 이전 계정의 확인창이 되살아난다.
            if (!isStillCurrent(preparation, accountSession)) {
                if (draftConsentSessionStore.preparation.value?.attemptId == preparation.attemptId) {
                    draftConsentSessionStore.clearPreparation()
                }
                return
            }
            // 기다리는 사이 상세에서 항목을 빼거나 위치 전송을 껐을 수 있다. 바뀌기 전 목록을 띄우면 방금 뺀 것이 제출되고,
            // 판정도 바뀐 목록의 것이 아니다. 새 목록으로 처음부터 다시 묻는다.
            if (submissionOf(preparation).items != submission.items) return showCreateConfirm()
            val recordDate = preparation.recordDate
            val dayRelation = AnalyticsRecordDayRelation.of(recordDate, clock)
            val emptyReason =
                emptyReasonOf(preparation, submission)
                    ?: DraftCreateEmptyReason.INSUFFICIENT_DATA.takeUnless { isCreatable }
            if (emptyReason != null) {
                // 중단은 닫을 때 남긴다([dismissCreateConfirm]). 여기서 남기면 사진을 골라 이어 간 사용자도 중단으로 센다.
                confirmedSubmission = submission
                updateState { copy(createConfirm = submission.toCreateConfirm(credit, emptyReason)) }
                return
            }
            // 사진도 센다(스펙의 "최초 snapshot 수"). 사진은 여기서 뺄 수 없어 뺀 수에는 영향이 없고, 자동 수집만의
            // 제외율은 묶음별 건수에서 사진을 빼고 계산한다.
            if (isReviewStartPending) {
                isReviewStartPending = false
                analyticsHelper.log(
                    AnalyticsEvent.TimelineEventReviewStarted(dayRelation, recordDate, preparation.selection.analyticsCounts().total),
                )
            }
            confirmedSubmission = submission
            updateState { copy(createConfirm = submission.toCreateConfirm(credit)) }
        }

        /** [preparation] 이 아직 지금 홈의 시도인지 — 같은 준비 · 같은 계정 · 홈에 보이는 날짜와 범위 그대로. */
        private fun isStillCurrent(
            preparation: DraftConsentPreparation,
            accountSession: Long,
        ): Boolean {
            val current = state.value
            return draftConsentSessionStore.preparation.value?.attemptId == preparation.attemptId &&
                draftConsentSessionStore.accountSession.value == accountSession &&
                current.selectedDate == preparation.recordDate &&
                current.recordDateWindow(zone) == preparation.window
        }

        /** 확인 다이얼로그의 `만들기`. 다이얼로그가 보여 준 목록을 그대로 제출한다. */
        private suspend fun confirmCreateDraft() {
            val submission = confirmedSubmission ?: return
            // 만들 수 없는 다이얼로그는 버튼이 꺼져 있다. 눌림이 새어 들어와도 보내지 않는다.
            if (state.value.createConfirm?.isEmpty != false) return
            closeCreateConfirm()
            val preparation = draftConsentSessionStore.preparation.value ?: return
            analyticsHelper.log(
                AnalyticsEvent.TimelineEventReviewCompleted(
                    recordDayRelation = AnalyticsRecordDayRelation.of(preparation.recordDate, clock),
                    recordDate = preparation.recordDate,
                    initialCounts = preparation.selection.analyticsCounts(),
                    finalCounts = submission.analyticsCounts(),
                ),
            )
            // 다이얼로그가 떠 있는 동안 끊겼을 수 있다. 시작도 못 할 요청으로 로딩 화면에 보내지 않고 홈에서 알린다.
            // 다이얼로그는 닫는다 — 열어 두면 스낵바가 그 뒤에 가린다. 고른 사진 · 범위는 홈에 남아 다시 누르면 된다.
            if (!networkConnectionChecker.isConnected()) {
                analyticsHelper.log(
                    AnalyticsEvent.TimelineCreateRequestFailed(
                        recordDayRelation = AnalyticsRecordDayRelation.of(preparation.recordDate, clock),
                        recordDate = preparation.recordDate,
                        failureCode = AnalyticsFailureCode.NETWORK,
                    ),
                )
                draftConsentSessionStore.clearPreparation()
                sendEffect(HomeUiSideEffect.ShowSnackbar(DraftSubmitFailureMessages.NETWORK))
                return
            }
            startSubmission(preparation, submission)
        }

        /**
         * 요청을 보내기 전에 곧바로 로딩 화면으로 넘어간다. 사진 업로드 · 초안 생성 요청은 그 뒤에 이어서 한다.
         *
         * 서버가 작업 번호를 줄 때까지 홈에 머물면 사진이 많을수록 멈춘 듯이 보인다. 로딩 화면이 쓸 사진 · 건수는
         * 제출 목록만으로 만들 수 있으므로 먼저 넣는다. 요청은 이 ViewModel(Activity 수명)의 코루틴이 계속 보내고,
         * 진행 · 실패는 [DraftSubmissionStore] 로 로딩 화면과 함께 본다.
         */
        private fun startSubmission(
            preparation: DraftConsentPreparation,
            submission: DraftSourceItemSelection,
        ) {
            val startedAt = clock.instant()
            loadingSessionStore.start(
                submission.toLoadingSession(taskId = null, recordDate = preparation.recordDate, submittedAt = startedAt),
            )
            submissionStore.begin(preparation.recordDate, startedAt)
            // 여기부터 응답까지 입력을 잠근다. 그동안 날짜를 바꾸면 요청은 이전 스냅샷으로 진행된다.
            updateState { copy(isSubmitting = true) }
            navigationHelper.navigateTo(DraftLoadingPage)
            val accountSession = draftConsentSessionStore.accountSession.value
            submissionJob =
                safeLaunch(
                    onError = { error ->
                        // 계정 전환으로 끊은 것은 실패가 아니다. 다시 기록하면 비운 저장소에 이전 계정의 실패가 돌아온다.
                        if (error !is CancellationException && isSameAccount(accountSession)) onSubmitFailed(preparation, error)
                    },
                ) { submitDraft(preparation, submission, accountSession) }
        }

        /** 요청을 보낸 계정이 아직 그대로인지. 취소가 응답보다 늦게 닿아도 이전 계정의 결과를 버린다. */
        private fun isSameAccount(accountSession: Long): Boolean = draftConsentSessionStore.accountSession.value == accountSession

        /**
         * 확인 다이얼로그에서 크레딧 화면으로 간다 — 크레딧 줄, 또는 크레딧이 모자랄 때 `만들기` 자리에 오는 `충전하러 가기`.
         * 다이얼로그를 닫는다. 만들지 않았으니 취소와 같게 정리한다. 충전 자체는 아직 열지 않아 그 화면이 준비 중이라고 알린다.
         *
         * 잔액은 다이얼로그가 보여 준 값을 싣는다 — 닫으면 사라지므로 닫기 전에 읽는다.
         */
        private suspend fun openCredits(entryPoint: AnalyticsCreditEntryPoint) {
            if (confirmedSubmission == null) return
            val remainingCredits = state.value.createConfirm?.credit?.remaining
            dismissCreateConfirm()
            analyticsHelper.log(AnalyticsEvent.CreditScreenOpened(entryPoint, remainingCredits))
            navigationHelper.navigateTo(CreditPage)
        }

        /**
         * 취소·바깥 탭·뒤로가기는 모두 만들지 않는다. **제출용 스냅샷만 버리고** 홈 선택은 남긴다 —
         * 취소 한 번에 빼려던 일정·알림이 되살아나면 안 된다.
         */
        private suspend fun dismissCreateConfirm() {
            if (confirmedSubmission == null) return
            // 다이얼로그가 보여 준 이유를 쓴다. 서버 판정(기록이 너무 적음)은 목록만 봐서는 다시 알 수 없다.
            val emptyReason = state.value.createConfirm?.emptyReason
            closeCreateConfirm()
            val preparation = draftConsentSessionStore.preparation.value ?: return
            analyticsHelper.log(
                AnalyticsEvent.TimelineCreateStopped(
                    // 만들 수 없는 다이얼로그를 닫은 것은 그 이유로 그만둔 것이다.
                    when (emptyReason) {
                        null -> AnalyticsCreateStopReason.CANCELLED
                        DraftCreateEmptyReason.NO_DATA -> AnalyticsCreateStopReason.NO_DATA
                        DraftCreateEmptyReason.ALL_EXCLUDED -> AnalyticsCreateStopReason.ALL_EXCLUDED
                        DraftCreateEmptyReason.INSUFFICIENT_DATA -> AnalyticsCreateStopReason.INSUFFICIENT_DATA
                    },
                    AnalyticsRecordDayRelation.of(preparation.recordDate, clock),
                    preparation.recordDate,
                ),
            )
            draftConsentSessionStore.clearPreparation()
        }

        /**
         * [submission] 으로는 만들 수 없을 때 그 이유. 만들 수 있으면 null.
         *
         * 제외 **전** 스냅샷을 함께 본다 — 제출 목록만 보면 처음부터 없던 것과 사용자가 모두 뺀 것이 구분되지 않는다.
         * 건강만 남은 것도 만들 수 없다(걸음만으로는 만들지 않는다).
         */
        private fun emptyReasonOf(
            preparation: DraftConsentPreparation,
            submission: DraftSourceItemSelection,
        ): DraftCreateEmptyReason? =
            when {
                submission.hasCreatableItems() -> null
                preparation.selection.hasCreatableItems() -> DraftCreateEmptyReason.ALL_EXCLUDED
                else -> DraftCreateEmptyReason.NO_DATA
            }

        private fun closeCreateConfirm() {
            confirmedSubmission = null
            updateState { copy(createConfirm = null) }
        }

        /**
         * 제출 목록은 **소유자인 스토어**를 읽어 만든다. 위치가 꺼져 있으면 이 시점 스냅샷의 위치 항목
         * 전체를 함께 뺀다 — 스위치를 끈 뒤 수집된 것까지 덮어야 어긋나지 않는다.
         */
        private fun submissionOf(preparation: DraftConsentPreparation): DraftSourceItemSelection {
            val excluded =
                draftConsentSessionStore.excludedRawIds.value +
                    if (draftConsentSessionStore.isLocationSendEnabled.value) {
                        emptySet()
                    } else {
                        preparation.selection.locationRawIds()
                    }
            return preparation.selection.excluding(excluded)
        }

        private suspend fun submitDraft(
            preparation: DraftConsentPreparation,
            submission: DraftSourceItemSelection,
            accountSession: Long,
        ) {
            val photoCount = submission.items.count { it.itemType == ItemType.PHOTO }
            Logger.i(
                LogDomain.USER_ACTION,
                "초안 생성 요청: 항목 ${submission.items.size}건(사진 ${photoCount}건), 기존 작업 폐기=${preparation.discardActiveTask}",
            )
            if (preparation.discardActiveTask) draftTaskCoordinator.discard()
            // 무응답(SocketTimeoutException)은 유스케이스가 Result 로 바꾸지 않고 던진다. 같은 실패 경로로 모은다.
            val result =
                try {
                    createTimelineDraftUseCase(preparation.recordDate, preparation.zone, preparation.window, submission)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Result.failure(e)
                }
            if (!isSameAccount(accountSession)) return
            result
                .onSuccess { handle ->
                    analyticsHelper.log(
                        AnalyticsEvent.TimelineCreateRequested(
                            recordDayRelation = AnalyticsRecordDayRelation.of(preparation.recordDate, clock),
                            recordDate = preparation.recordDate,
                            itemCount = submission.items.size,
                        ),
                    )
                    // 추적을 먼저 시작하고 요청 상태를 비운다. 반대로 하면 그 사이 로딩 화면이 아무 작업도 없는 화면을 본다.
                    draftTaskCoordinator.start(handle.taskId, preparation.recordDate)
                    loadingSessionStore.attachTask(handle.taskId)
                    submissionStore.succeed()
                    draftConsentSessionStore.clearAfterSubmission()
                    updateState { copy(isSubmitting = false) }
                }.onFailure { error -> onSubmitFailed(preparation, error) }
        }

        /**
         * 작업 번호를 받지 못했다. 잠금을 풀고 실패를 [DraftSubmissionStore] 에 남긴다.
         *
         * 돌아간 뒤의 처리(사진 시트 · 약관 화면 · 실패 카드)는 지금 하지 않는다 — 로딩 화면이 떠 있으면 홈은 보이지
         * 않는다. 홈이 다시 보일 때 [consumeSubmitFailure] 가 한다. 로딩 화면에서 뒤로 나와 홈에 있었다면 곧바로 한다.
         */
        private fun onSubmitFailed(
            preparation: DraftConsentPreparation,
            error: Throwable,
        ) {
            safeLaunch {
                analyticsHelper.log(
                    AnalyticsEvent.TimelineCreateRequestFailed(
                        recordDayRelation = AnalyticsRecordDayRelation.of(preparation.recordDate, clock),
                        recordDate = preparation.recordDate,
                        failureCode = AnalyticsFailureCode.from(error),
                    ),
                )
            }
            draftConsentSessionStore.clearPreparation()
            // 실패하면 잠금을 푼다. 남겨 두면 다시 시도할 수도, 날짜를 바꿀 수도 없다.
            updateState { copy(isSubmitting = false) }
            submissionStore.fail(preparation.recordDate, error)
        }

        /**
         * 홈이 보일 때 남은 요청 실패를 꺼내 돌아간 뒤의 처리를 한다. 화면이 [HomeUiState.hasPendingSubmitFailure] 를
         * 보고 부른다.
         *
         * 무응답 · 연결 끊김 · 알 수 없는 실패는 서버가 요청을 받았을 수 있다(초안 생성 POST 에 멱등 키가 없다). 홈 CTA 는 서버
         * 판정이므로 기록 상태를 한 번 다시 읽어, 실제로 만들어지고 있으면 그것을 보여 준다.
         */
        private fun consumeSubmitFailure() {
            // 로딩 화면이 떠 있으면 그 화면이 안내한다. 전환 중 홈이 먼저 꺼내 가면 로딩 화면은 안내할 것을 잃는다.
            if (submissionStore.isLoadingShown.value) return
            val failed = submissionStore.consume() ?: return
            loadingSessionStore.clearUnattached()
            handleDraftSubmitFailure(failed.error, failed.kind, announced = failed.shownOnLoading)
            if (failed.kind in KINDS_SERVER_MAY_HAVE_RECEIVED) refreshSelectedRecord()
        }

        private fun observeSubmission() =
            safeLaunch {
                combine(submissionStore.submission, submissionStore.isLoadingShown) { submission, loadingShown ->
                    submission is DraftSubmission.Failed && !loadingShown
                }.distinctUntilChanged()
                    .collect { pending -> updateState { copy(hasPendingSubmitFailure = pending) } }
            }

        /** 홈 카드에서 연 권한 요청. 온보딩·설정과 같은 규칙으로 기록한다. */
        private suspend fun logPermission(event: DataPermissionEvent) {
            when (event) {
                is DataPermissionEvent.Requested -> logPermissionEvent.requested(event.permission, AnalyticsPromptContext.HOME)
                is DataPermissionEvent.Settled ->
                    logPermissionEvent.settled(event.permission, event.state, AnalyticsPromptContext.HOME)
            }
        }

        private fun DraftSourceItemSelection.analyticsCounts(): AnalyticsItemCounts = AnalyticsItemCounts.of(items.map { it.itemType })

        /**
         * 제출 실패의 돌아간 뒤 처리. 어느 경우든 **제출용 스냅샷만 버리고**([onSubmitFailed]) 홈 선택 상태는 남긴다.
         *
         * [announced] 면 로딩 화면이 이미 같은 문구를 보여 줬으므로 스낵바 · 공통 오류 안내로 되풀이하지 않는다.
         */
        private fun handleDraftSubmitFailure(
            error: Throwable,
            kind: DraftSubmitFailureKind,
            announced: Boolean,
        ) {
            when (kind) {
                // 서버가 단계 동의를 다시 요구한다 — 약관이 개정됐거나 구버전으로 온보딩을 마친
                // 계정이다. 받는 자리로 보내되 **자동으로 재개하지 않는다.**
                DraftSubmitFailureKind.TERMS_REQUIRED ->
                    navigationHelper.navigateTo(StageTermsPage(DRAFT_CONSENT_STAGES.map(TermStage::name)))

                // 이미 그 날짜 기록에 들어간 항목만 다시 보낸 경우다. 실패로만 보이면 이유를 알 수 없다.
                DraftSubmitFailureKind.NO_NEW_ITEMS ->
                    if (!announced) sendEffect(HomeUiSideEffect.ShowSnackbar(error.serverMessageOr(NO_NEW_ITEMS_MESSAGE)))

                // 다이얼로그가 크레딧을 못 받았거나 그사이 다른 생성이 끝나 잔액이 줄었다. 서버가 아무것도 만들기 전에
                // 거절하므로 기록을 다시 읽을 필요가 없다.
                DraftSubmitFailureKind.INSUFFICIENT_CREDIT ->
                    if (!announced) {
                        sendEffect(HomeUiSideEffect.ShowSnackbar(error.serverMessageOr(DraftSubmitFailureMessages.INSUFFICIENT_CREDIT)))
                    }

                // 스냅샷 확정 뒤 사진이 삭제되거나 권한이 바뀐 경우 — 같은 사진으로는 복구되지
                // 않으므로 고르는 자리를 다시 연다.
                DraftSubmitFailureKind.PHOTO_ACCESS -> {
                    handleUnavailablePhotos(emptySet())
                    startPhotoSelection()
                }

                // 실패 카드 없이 연결만 알린다 — 만들기 전에 막을 때와 같은 모습이다. 로딩 화면은 이 실패를 안내하지 않고
                // 곧바로 돌아오므로 늘 여기서 알린다. 서버가 받았을 수 있어 기록은 [consumeSubmitFailure] 가 다시 읽는다.
                DraftSubmitFailureKind.NETWORK -> sendEffect(HomeUiSideEffect.ShowSnackbar(DraftSubmitFailureMessages.NETWORK))

                DraftSubmitFailureKind.PHOTO_LIMIT,
                DraftSubmitFailureKind.TIMEOUT,
                DraftSubmitFailureKind.OTHER,
                -> handleDraftCreationFailure(error, announced)
            }
        }

        /**
         * 최종 생성 직전 자동 수집의 최신성을 확인한다.
         *
         * 날짜 확정·시트 진입에서 미리 시작했으므로 정상 경로에서는 대부분 즉시 통과한다.
         * 그래도 첫 실행처럼 아직 한 번도 못 긁은 경우가 있어 상한을 두고 기다린다.
         *
         * 상한을 넘기거나 일부 유형이 실패하면 **기존 저장 데이터로 계속한다.** 수집 때문에 생성
         * 자체가 막히면 안 된다. 다만 최신이 아닐 수 있다는 것은 알려 준다 — 일정 조회 실패와 묶어 한 번만
         * 알리도록 결과만 돌려준다.
         *
         * @return 일부 유형을 최신으로 만들지 못했는지
         */
        private suspend fun awaitAutoCollection(): Boolean =
            globalLoadingHelper
                .withLoading(AUTO_COLLECTION_LOADING_KEY) {
                    autoCollectionCoordinator.refresh(AUTO_COLLECTION_TIMEOUT_MILLIS)
                }.isIncomplete

        /**
         * 제출할 일정을 캘린더에서 읽는다. 실패하면 null 이다.
         *
         * 실패해도 생성을 막지 않고 카드가 마지막으로 읽어 둔 일정으로 계속한다 — 자동 수집 실패 때 기존 데이터로
         * 계속하는 것과 같은 기준이다.
         */
        private suspend fun readCalendarForSubmission(
            window: RecordDateWindow,
            recordDate: LocalDate,
        ): List<SourceItem>? =
            try {
                getCalendarEventsInWindow(window, recordDate, zone)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Logger.w(LogDomain.COLLECTION, "제출 일정 조회 실패: ${e::class.simpleName}")
                null
            }

        private suspend fun prepareSelectedPhotos(current: HomeUiState): List<SourceItem>? {
            val selectedIds =
                current.availablePhotos
                    .asSequence()
                    .filter { it.mediaStoreId in current.selectedPhotoIds }
                    .map(HomePhotoItem::mediaStoreId)
                    .toList()
            if (selectedIds.isEmpty()) return emptyList()

            preparedPhotoCache
                ?.takeIf { it.ids == selectedIds.toSet() }
                ?.let { return it.items }

            val prepared = prepareSelectedPhotosUseCase(selectedIds)
            if (prepared.unavailableIds.isNotEmpty()) {
                handleUnavailablePhotos(prepared.unavailableIds)
                return null
            }
            preparedPhotoCache =
                PreparedPhotoCache(
                    ids = selectedIds.toSet(),
                    items = prepared.items,
                )
            return prepared.items
        }

        private fun handleUnavailablePhotos(unavailableIds: Set<Long>) {
            photoCandidates = photoCandidates.filterNot { it.id in unavailableIds }
            preparedPhotoCache = null
            val message = "선택한 사진 ${unavailableIds.size}장에 접근할 수 없어요. 사진을 다시 선택해주세요."
            updateState {
                val remainingSelectedIds = selectedPhotoIds - unavailableIds
                copy(
                    selectedPhotoIds = remainingSelectedIds,
                    pendingPhotoIds = remainingSelectedIds,
                    draftStatus = DraftCreationStatus.FAILED,
                    draftRetryMode = DraftRetryMode.NEW_DRAFT,
                    draftMessage = message,
                    isPhotoSheetVisible = true,
                ).withSourceSummary(summaryItems, photoCandidates)
            }
            sendEffect(HomeUiSideEffect.ShowSnackbar(message))
        }

        private fun handleDraftCreationFailure(
            error: Throwable,
            announced: Boolean = false,
        ) {
            // 준비·제출 어느 쪽에서 튀어나왔든 잠금을 푼다. 남겨 두면 다시 시도할 길이 없다.
            updateState { copy(isSubmitting = false) }
            if (error is DraftPhotoLimitExceededException) {
                val message = "${error.message}\n${DraftSubmitFailureMessages.PHOTO_LIMIT_SUFFIX}"
                updateState {
                    copy(
                        draftStatus = DraftCreationStatus.FAILED,
                        draftRetryMode = DraftRetryMode.NEW_DRAFT,
                        draftMessage = message,
                        isPhotoSheetVisible = true,
                        pendingPhotoIds = selectedPhotoIds,
                    )
                }
                if (!announced) sendEffect(HomeUiSideEffect.ShowSnackbar(message))
                return
            }

            updateState {
                copy(
                    draftStatus = DraftCreationStatus.FAILED,
                    draftRetryMode = DraftRetryMode.NEW_DRAFT,
                    draftMessage = error.serverMessageOr(DraftSubmitFailureMessages.OTHER),
                )
            }
            // 로딩 화면이 이미 알렸으면 공통 오류 안내를 또 띄우지 않는다.
            if (!announced) handleFailure(error)
        }

        private fun loadPhotoCandidates(force: Boolean) {
            if (!photoAccessGranted) return
            val window = state.value.recordDateWindow(zone) ?: return
            if (!force && window == requestedPhotoWindow) return
            if (!force && window == lastLoadedPhotoWindow) {
                photoCandidatesJob?.cancel()
                photoCandidatesJob = null
                requestedPhotoWindow = null
                updateState {
                    withSourceSummary(summaryItems, photoCandidates)
                        .copy(isPhotoLoading = false, hasLoadedPhotoCandidates = true)
                }
                return
            }

            photoCandidatesJob?.cancel()
            requestedPhotoWindow = window
            photoCandidatesJob =
                safeLaunch(
                    onError = { error ->
                        if (error !is CancellationException && requestedPhotoWindow == window) {
                            requestedPhotoWindow = null
                            updateState { copy(isPhotoLoading = false) }
                            handleFailure(error)
                        }
                    },
                ) {
                    updateState { copy(isPhotoLoading = true) }
                    val candidates = getPhotosInWindowUseCase(window)
                    photoCandidates = candidates
                    lastLoadedPhotoWindow = window
                    requestedPhotoWindow = null
                    preparedPhotoCache =
                        preparedPhotoCache?.takeIf { cache ->
                            val availableIds = candidates.mapTo(mutableSetOf(), PhotoCandidate::id)
                            cache.ids.all(availableIds::contains)
                        }
                    updateState {
                        withSourceSummary(summaryItems, candidates)
                            .copy(isPhotoLoading = false, hasLoadedPhotoCandidates = true)
                    }
                }
        }

        private fun onRecordWindowChanged() {
            preparedPhotoCache = null
            requestCalendarRefresh()
            // 새 창의 후보를 받기 전이다. 받아 둔 게 없다고 "사진이 없다" 고 말하지 않게 한다.
            updateState { withSourceSummary(summaryItems, photoCandidates).copy(hasLoadedPhotoCandidates = false) }
            loadPhotoCandidates(force = false)
        }

        private fun clearPhotoCandidates() {
            photoCandidatesJob?.cancel()
            photoCandidatesJob = null
            photoCandidates = emptyList()
            lastLoadedPhotoWindow = null
            requestedPhotoWindow = null
            preparedPhotoCache = null
            updateState {
                copy(
                    isPhotoLoading = false,
                    hasLoadedPhotoCandidates = false,
                    isPhotoSheetVisible = false,
                    isPhotoAccessLimited = false,
                ).withSourceSummary(summaryItems, emptyList())
            }
        }

        private fun retryDraft() {
            when (state.value.draftRetryMode) {
                DraftRetryMode.POLLING -> draftTaskCoordinator.retry()
                DraftRetryMode.NEW_DRAFT -> prepareDraftConsent()
                null -> Unit
            }
        }

        private fun startNewDraft() =
            safeLaunch {
                draftTaskCoordinator.discard()
            }

        /**
         * 고른 날짜의 타임라인을 연다.
         *
         * 추적 중인 작업의 완료에 기대지 않는다 — 앱을 다시 켜면 완료 표시가 없고, 서버 기록만으로도
         * `타임라인 확인하기` 가 뜬다. 완료 표시가 있을 때도 고른 날짜가 곧 작업 날짜다(홈이 맞춘다).
         */
        private fun viewDraft() {
            val current = state.value
            if (current.timelineButtonStatus != DraftCreationStatus.SUCCESS) return
            navigationHelper.navigateTo(TimelinePage(current.selectedDate, AnalyticsEntryPoint.HOME))
        }

        /**
         * 원천 카드에서 상세로 들어간다.
         *
         * 사진만 시트로 간다 — 고른 사진이 정본이라 목록에서 빼는 것이 아니라 다시 고르는 일이다.
         * 나머지는 유형 상세로 가고, 상세는 홈이 상시로 유지하는 스냅샷을 읽는다.
         *
         * 제출·생성 중과 완성된 날도 연다. 무엇이 모였는지는 언제든 볼 수 있어야 한다 — 상세와 시트가 읽기 전용으로
         * 뜨고, 지금 기기에 모인 것이라 보낸 내용과 다를 수 있다고 알린다.
         */
        private fun openSourceDetail(kind: HomeSourceKind) {
            if (kind == HomeSourceKind.PHOTO) {
                startPhotoSelection()
                return
            }
            navigationHelper.navigateTo(DraftConsentDetailPage(kind.detailGroup().name))
        }

        private fun HomeSourceKind.detailGroup(): DraftConsentTypeGroup =
            when (this) {
                HomeSourceKind.PHOTO -> DraftConsentTypeGroup.PHOTO
                HomeSourceKind.CALENDAR -> DraftConsentTypeGroup.CALENDAR
                HomeSourceKind.LOCATION -> DraftConsentTypeGroup.LOCATION
                HomeSourceKind.NOTIFICATION -> DraftConsentTypeGroup.NOTIFICATION
            }

        private fun refreshSourcePermissions(intent: HomeUiIntent.RefreshSourcePermissions) {
            // 권한을 켜거나 끈 것은 캘린더 내용 변화가 아니라 관찰 신호가 오지 않는다. 끄면 카드가 바로 비어야 한다.
            if (intent.calendar != state.value.permissions.calendar) requestCalendarRefresh()
            calendarPermission.value = intent.calendar
            updateState {
                copy(
                    permissions =
                        HomeSourcePermissions(
                            photo = intent.photo,
                            calendar = intent.calendar,
                            location = intent.location,
                            notification = intent.notification,
                        ),
                )
            }
        }

        /**
         * 저장된 위치정보 약관 동의를 판정하고, 허용되면 가장 오래 머문 곳의 주소를 채운다.
         *
         * 알아내기 전과 조회 실패는 모두 "허용되지 않음"이다 — `Geocoder` 는 좌표를 기기 밖으로
         * 보내므로 모르는 상태에서 부르지 않는다(#330).
         */
        private fun refreshLocationConsent() {
            // 앞선 조회가 남아 있으면 끊는다. 늦게 도착한 이전 판정이 최신 판정을 덮어쓴다.
            locationConsentJob?.cancel()
            locationConsentJob =
                safeLaunch(onError = {}) {
                    val isGranted =
                        termsCoordinator
                            .requirementOf(TermStage.TIMELINE_LOCATION)
                            .getOrNull()
                            ?.isSatisfied == true
                    updateState { copy(isLocationConsentGranted = isGranted) }
                    if (isGranted) resolveStayPlaceAddress()
                }
        }

        /**
         * 위치 카드가 `오산시 부산동` 두 층위를 쓰는데 층위가 비어 있으면 채운다.
         *
         * 한 줄 주소가 있어도 층위가 없으면 다시 묻는다 — 예전에 한 줄만 저장된 항목을 해석
         * 완료로 보면 새 체류와 기존 저장분이 서로 다른 모양으로 뜬다. 해석 결과는 저장되므로
         * 항목당 한 번이고, 같은 항목을 반복해서 묻지 않는다.
         *
         * 부르는 자리가 둘이다 — 동의를 판정한 직후와 수집이 실려 요약이 바뀔 때. 둘 중 어느
         * 쪽이 먼저인지 정해져 있지 않아서다. [attemptedStayRawIds] 가 겹치는 호출을 막는다.
         */
        private suspend fun resolveStayPlaceAddress() {
            val place = state.value.summary.stayPlace ?: return
            if (!place.needsResolution) return
            if (!attemptedStayRawIds.add(place.rawId)) return
            val resolved = resolveStayAddress(place.rawId, place.latitude, place.longitude) ?: return
            updateState {
                // 해석하는 사이 창이나 수집이 바뀌었으면 지금 화면의 장소가 아니다.
                if (summary.stayPlace?.rawId != place.rawId) {
                    this
                } else {
                    copy(
                        summary =
                            summary.copy(
                                stayPlace =
                                    summary.stayPlace.copy(
                                        city = resolved.city,
                                        district = resolved.district,
                                        line = resolved.line,
                                    ),
                            ),
                    )
                }
            }
        }

        private fun HomeUiState.withDraftTracking(trackingState: DraftTaskTrackingState): HomeUiState {
            val trackingTask = (trackingState as? DraftTaskTrackingState.WithTask)?.task
            val alignedState =
                if (trackingTask != null && trackingTask.recordDate != selectedDate) {
                    copy(selectedDate = trackingTask.recordDate)
                        .withSourceSummary(summaryItems, photoCandidates)
                } else {
                    this
                }
            return when (trackingState) {
                DraftTaskTrackingState.Idle -> alignedState.resetDraftPresentation()
                is DraftTaskTrackingState.Processing ->
                    alignedState.copy(
                        draftStatus = DraftCreationStatus.PROCESSING,
                        draftRetryMode = null,
                        draftMessage = processingMessage(trackingState.elapsedSeconds),
                    )

                is DraftTaskTrackingState.LongRunning ->
                    alignedState.copy(
                        draftStatus = DraftCreationStatus.LONG_RUNNING,
                        draftRetryMode = null,
                        draftMessage =
                            "초안 생성 시작 후 ${trackingState.elapsedSeconds / 60}분이 지났어요. " +
                                "계속 기다리거나 다시 만들 수 있어요.",
                    )

                is DraftTaskTrackingState.Success ->
                    alignedState.copy(
                        draftStatus = DraftCreationStatus.SUCCESS,
                        draftRetryMode = null,
                        draftMessage = "초안이 준비됐어요.",
                    )

                is DraftTaskTrackingState.Failed ->
                    alignedState.copy(
                        draftStatus = DraftCreationStatus.FAILED,
                        draftRetryMode = DraftRetryMode.NEW_DRAFT,
                        draftMessage =
                            when (trackingState.reason) {
                                DraftTaskFailureReason.NO_EVENTS -> DraftTaskFailureMessages.NO_EVENTS
                                else -> DraftTaskFailureMessages.OTHER
                            },
                    )

                is DraftTaskTrackingState.RetryableError ->
                    alignedState.copy(
                        draftStatus = DraftCreationStatus.FAILED,
                        draftRetryMode = DraftRetryMode.POLLING,
                        draftMessage = "네트워크 상태를 확인한 뒤 상태를 다시 확인해주세요.",
                    )

                is DraftTaskTrackingState.Unavailable ->
                    alignedState.copy(
                        draftStatus = DraftCreationStatus.FAILED,
                        draftRetryMode = DraftRetryMode.NEW_DRAFT,
                        draftMessage =
                            when (trackingState.reason) {
                                DraftTaskUnavailableReason.TASK -> "초안 작업 정보를 찾을 수 없어요. 다시 만들어주세요."
                                DraftTaskUnavailableReason.RESULT -> "완료된 초안 결과를 찾을 수 없어요. 다시 만들어주세요."
                            },
                    )
            }
        }

        private fun HomeUiState.withDraftTrackingForSelectedDate(trackingState: DraftTaskTrackingState): HomeUiState {
            val trackingTask = (trackingState as? DraftTaskTrackingState.WithTask)?.task
            return if (trackingTask?.recordDate == selectedDate) {
                withDraftTracking(trackingState)
            } else {
                resetDraftPresentation()
            }
        }

        private fun HomeUiState.resetDraftPresentation(): HomeUiState =
            copy(
                draftStatus = DraftCreationStatus.IDLE,
                draftRetryMode = null,
                draftMessage = null,
            )

        private fun processingMessage(elapsedSeconds: Long?): String =
            when {
                elapsedSeconds == null -> "초안을 만들고 있어요."
                elapsedSeconds < 60L -> "초안을 만들고 있어요. ${elapsedSeconds}초 지났어요."
                else -> "초안을 만들고 있어요. ${elapsedSeconds / 60}분 지났어요."
            }

        private data class PreparedPhotoCache(
            val ids: Set<Long>,
            val items: List<SourceItem>,
        )

        /**
         * 튜토리얼을 띄워도 되는지. 다른 창이 떠 있거나 제출 · 생성 중이면 기다린다.
         *
         * 기록이 있는 날의 입력 잠금([isInputLocked])으로는 막지 않는다 — 그 잠금은 만들 것이 없다는 뜻일 뿐이라, 오늘 기록이
         * 있는 사람에게 튜토리얼이 영영 뜨지 않게 된다. 추천에서 날을 고르면 그 날로 옮겨 가므로 지금 날짜의 기록과 무관하다.
         */
        private val HomeUiState.canShowTutorial: Boolean
            get() =
                !isDateLocked &&
                    datePicker == null &&
                    timeSheet == null &&
                    !isPhotoSheetVisible &&
                    createConfirm == null &&
                    homeCoachmark == null

        /** 지금 고른 날짜가 어디서 왔는지. 기본 날짜만 [refreshToday] 가 옮긴다. */
        private enum class DateSource {
            /** 아무도 고르지 않아 [HomeDefaultDate] 를 따른다. */
            DEFAULT,

            /** 사용자가 피커로 골랐다. */
            USER,

            /** 진행 중인 초안 작업의 날짜에 맞췄다. */
            TASK,
        }

        private companion object {
            /** 추천 날짜 장부터 뜨는 홈 튜토리얼(처음 · 처음부터 따라 하기)이 짚을 장의 수 — 추천 날짜 장 하나와 코치마크 단계들. */
            val FIRST_RUN_STEP_COUNT = HomeCoachmarkStep.entries.size + 1

            /** 이어 붙일 새 항목이 없을 때(-1013) 안내. 로딩 화면도 같은 문구를 쓴다. */
            const val NO_NEW_ITEMS_MESSAGE = DraftSubmitFailureMessages.NO_NEW_ITEMS

            /**
             * 서버가 초안 생성 요청을 받았을 수 있는 실패. 돌아간 뒤 기록 상태를 다시 읽는다 — 홈 CTA 는 서버 판정이라, 실제로
             * 만들어지고 있으면 그것을 보여 줘야 같은 날을 두 번 만들지 않는다. 연결 실패도 응답을 읽다 끊긴 경우가 같은
             * 예외라 여기에 든다.
             */
            val KINDS_SERVER_MAY_HAVE_RECEIVED =
                setOf(DraftSubmitFailureKind.TIMEOUT, DraftSubmitFailureKind.NETWORK, DraftSubmitFailureKind.OTHER)

            /**
             * `-3001` 을 받았을 때 다시 받아야 할 후보 단계.
             *
             * 오류가 어느 단계인지 알려 주지 않으므로 온보딩이 받는 것과 **같은 집합**을 싣고,
             * 실제로 남은 것만 받는 판단은 약관 화면이 다시 조회해서 한다.
             */
            val DRAFT_CONSENT_STAGES = listOf(TermStage.TIMELINE_FIRST_CREATE, TermStage.TIMELINE_LOCATION)
            const val AUTO_COLLECTION_LOADING_KEY = "home-auto-collection"

            /**
             * 최종 생성에서 자동 수집을 기다리는 상한.
             *
             * 날짜 확정·시트 진입에서 미리 시작하므로 정상 경로에서는 거의 걸리지 않는다.
             * 상한을 넘기면 기존 저장 데이터로 생성을 이어 간다 — 수집이 느리다고 생성이 막히면 안 된다.
             */
            const val AUTO_COLLECTION_TIMEOUT_MILLIS = 10_000L
        }
    }

/** 코치마크 단계의 분석 장. 화면 단계와 따로 두어 전송값을 고정한다. */
private val HomeCoachmarkStep.analyticsStep: AnalyticsTutorialStep
    get() =
        when (this) {
            HomeCoachmarkStep.DATE -> AnalyticsTutorialStep.HOME_DATE
            HomeCoachmarkStep.PHOTO -> AnalyticsTutorialStep.HOME_PHOTO
            HomeCoachmarkStep.PHOTO_SHEET_LIST -> AnalyticsTutorialStep.HOME_PHOTO_SHEET_LIST
            HomeCoachmarkStep.PHOTO_SHEET_DONE -> AnalyticsTutorialStep.HOME_PHOTO_SHEET_DONE
            HomeCoachmarkStep.SOURCES -> AnalyticsTutorialStep.HOME_SOURCES
            HomeCoachmarkStep.CREATE -> AnalyticsTutorialStep.HOME_CREATE
        }

private val HomeRecommendationPhotoAccess.analyticsValue: AnalyticsTutorialPhotoAccess
    get() =
        when (this) {
            HomeRecommendationPhotoAccess.FULL -> AnalyticsTutorialPhotoAccess.FULL
            HomeRecommendationPhotoAccess.LIMITED -> AnalyticsTutorialPhotoAccess.LIMITED
            HomeRecommendationPhotoAccess.NONE -> AnalyticsTutorialPhotoAccess.NONE
        }
