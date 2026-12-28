package com.soma369.laimory.feature.home.viewmodel

import com.soma369.laimory.core.domain.coordinator.AutoCollectionCoordinator
import com.soma369.laimory.core.domain.coordinator.DraftTaskCoordinator
import com.soma369.laimory.core.domain.coordinator.HomeOverlayTurn
import com.soma369.laimory.core.domain.coordinator.TermsAgreementCoordinator
import com.soma369.laimory.core.domain.coordinator.TutorialReplayRequests
import com.soma369.laimory.core.domain.exception.ApiException
import com.soma369.laimory.core.domain.helper.GlobalLoadingHelper
import com.soma369.laimory.core.domain.helper.MessageHelper
import com.soma369.laimory.core.domain.helper.NavigationHelper
import com.soma369.laimory.core.domain.message.UserMessage
import com.soma369.laimory.core.domain.model.analytics.AnalyticsCreateStopReason
import com.soma369.laimory.core.domain.model.analytics.AnalyticsCreditEntryPoint
import com.soma369.laimory.core.domain.model.analytics.AnalyticsEntryPoint
import com.soma369.laimory.core.domain.model.analytics.AnalyticsEvent
import com.soma369.laimory.core.domain.model.analytics.AnalyticsFailureCode
import com.soma369.laimory.core.domain.model.analytics.AnalyticsPermissionState
import com.soma369.laimory.core.domain.model.analytics.AnalyticsPermissionType
import com.soma369.laimory.core.domain.model.analytics.AnalyticsPromptContext
import com.soma369.laimory.core.domain.model.analytics.AnalyticsSourceGroup
import com.soma369.laimory.core.domain.model.analytics.AnalyticsTutorial
import com.soma369.laimory.core.domain.model.analytics.AnalyticsTutorialEntryMode
import com.soma369.laimory.core.domain.model.analytics.AnalyticsTutorialEntryPoint
import com.soma369.laimory.core.domain.model.analytics.AnalyticsTutorialExitVia
import com.soma369.laimory.core.domain.model.analytics.AnalyticsTutorialPhotoAccess
import com.soma369.laimory.core.domain.model.analytics.AnalyticsTutorialPickMethod
import com.soma369.laimory.core.domain.model.analytics.AnalyticsTutorialRecommendationAction
import com.soma369.laimory.core.domain.model.analytics.AnalyticsTutorialStep
import com.soma369.laimory.core.domain.model.collection.AutoCollectionResult
import com.soma369.laimory.core.domain.model.collection.CalendarPayload
import com.soma369.laimory.core.domain.model.collection.HealthPayload
import com.soma369.laimory.core.domain.model.collection.ItemType
import com.soma369.laimory.core.domain.model.collection.NotificationPrivacyPolicy
import com.soma369.laimory.core.domain.model.collection.PhotoCandidate
import com.soma369.laimory.core.domain.model.collection.PhotoPayload
import com.soma369.laimory.core.domain.model.collection.ResolvedAddress
import com.soma369.laimory.core.domain.model.collection.SourceItem
import com.soma369.laimory.core.domain.model.collection.SourceItemRetentionConfig
import com.soma369.laimory.core.domain.model.collection.SourceName
import com.soma369.laimory.core.domain.model.collection.StayPayload
import com.soma369.laimory.core.domain.model.credit.CreditCosts
import com.soma369.laimory.core.domain.model.credit.TimelineCredit
import com.soma369.laimory.core.domain.model.settings.DefaultRecordRange
import com.soma369.laimory.core.domain.model.terms.TermDocument
import com.soma369.laimory.core.domain.model.terms.TermRequirement
import com.soma369.laimory.core.domain.model.terms.TermStage
import com.soma369.laimory.core.domain.model.terms.TermStageRequirement
import com.soma369.laimory.core.domain.model.terms.TermType
import com.soma369.laimory.core.domain.model.terms.TermsGateState
import com.soma369.laimory.core.domain.model.timeline.ActiveDraftTask
import com.soma369.laimory.core.domain.model.timeline.CreateTimelineEventCommand
import com.soma369.laimory.core.domain.model.timeline.DailyRecordStatus
import com.soma369.laimory.core.domain.model.timeline.DailyTimeline
import com.soma369.laimory.core.domain.model.timeline.DraftSourceItemSelectionPolicy
import com.soma369.laimory.core.domain.model.timeline.DraftSourceItemSelectionReporter
import com.soma369.laimory.core.domain.model.timeline.DraftTaskCompletion
import com.soma369.laimory.core.domain.model.timeline.DraftTaskHandle
import com.soma369.laimory.core.domain.model.timeline.DraftTaskSnapshot
import com.soma369.laimory.core.domain.model.timeline.DraftTaskTrackingState
import com.soma369.laimory.core.domain.model.timeline.DraftTaskUnavailableReason
import com.soma369.laimory.core.domain.model.timeline.MonthlyDailyRecord
import com.soma369.laimory.core.domain.model.timeline.RecordDateWindow
import com.soma369.laimory.core.domain.model.timeline.TimelineEmotion
import com.soma369.laimory.core.domain.model.timeline.TimelineEvent
import com.soma369.laimory.core.domain.model.timeline.TimelineEventType
import com.soma369.laimory.core.domain.model.timeline.TimelineItem
import com.soma369.laimory.core.domain.model.timeline.TimelineItemType
import com.soma369.laimory.core.domain.model.timeline.UpdateTimelineEventCommand
import com.soma369.laimory.core.domain.model.tutorial.Tutorial
import com.soma369.laimory.core.domain.navigation.CreditPage
import com.soma369.laimory.core.domain.navigation.DraftConsentDetailPage
import com.soma369.laimory.core.domain.navigation.DraftLoadingPage
import com.soma369.laimory.core.domain.navigation.Page
import com.soma369.laimory.core.domain.navigation.PastRecordsPage
import com.soma369.laimory.core.domain.navigation.StageTermsPage
import com.soma369.laimory.core.domain.navigation.TimelinePage
import com.soma369.laimory.core.domain.provider.LocationAddressResolver
import com.soma369.laimory.core.domain.repository.CreditRepository
import com.soma369.laimory.core.domain.repository.DefaultRecordRangeRepository
import com.soma369.laimory.core.domain.repository.SourceItemRepository
import com.soma369.laimory.core.domain.repository.StayAddressRepository
import com.soma369.laimory.core.domain.repository.TimelineDraftRepository
import com.soma369.laimory.core.domain.repository.TimelineRecordRepository
import com.soma369.laimory.core.domain.repository.TutorialRepository
import com.soma369.laimory.core.domain.source.CalendarSource
import com.soma369.laimory.core.domain.source.PhotoSource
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
import com.soma369.laimory.core.ui.permission.DataPermissionEvent
import com.soma369.laimory.core.ui.permission.DataSourceStatus
import com.soma369.laimory.feature.home.draft.DraftConsentSessionStore
import com.soma369.laimory.feature.home.draft.DraftLoadingSessionStore
import com.soma369.laimory.feature.home.draft.DraftSubmission
import com.soma369.laimory.feature.home.draft.DraftSubmissionStore
import com.soma369.laimory.feature.home.draft.DraftSubmitFailureKind
import com.soma369.laimory.feature.home.state.DraftConsentTypeGroup
import com.soma369.laimory.feature.home.state.DraftCreateConfirm
import com.soma369.laimory.feature.home.state.DraftCreateEmptyReason
import com.soma369.laimory.feature.home.state.DraftCreationStatus
import com.soma369.laimory.feature.home.state.DraftEndDay
import com.soma369.laimory.feature.home.state.HomeCoachmarkStep
import com.soma369.laimory.feature.home.state.HomeRecommendationPhotoAccess
import com.soma369.laimory.feature.home.state.HomeRecordState
import com.soma369.laimory.feature.home.state.HomeSourceKind
import com.soma369.laimory.feature.home.state.HomeTimeField
import com.soma369.laimory.feature.home.state.HomeUiIntent
import com.soma369.laimory.feature.home.state.HomeUiSideEffect
import com.soma369.laimory.feature.home.state.recordRange
import com.soma369.laimory.feature.home.state.timelineButtonStatus
import com.soma369.laimory.feature.home.state.visiblePhotoSheetCoachmark
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.io.IOException
import java.net.SocketTimeoutException
import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.YearMonth
import java.time.ZoneId
import java.util.ArrayDeque

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val sourceRepository = FakeSourceItemRepository()
    private val autoCollectionCoordinator = FakeAutoCollectionCoordinator()
    private var isCollectionLabAccessible = true
    private var isNetworkConnected = true
    private val recordRepository = FakeTimelineRecordRepository()
    private val photoSource = FakePhotoSource()
    private val calendarSource = FakeCalendarSource()
    private val sessionStore = DraftConsentSessionStore()
    private val draftTaskCoordinator = FakeDraftTaskCoordinator()
    private val navigationHelper = RecordingNavigationHelper()
    private val loadingSessionStore = DraftLoadingSessionStore()
    private val submissionStore = DraftSubmissionStore()
    private val confirmDialog = ConfirmDialogRecorder()
    private val draftRepository = FakeDraftRepository()
    private val creditRepository = FakeCreditRepository()
    private val termsCoordinator = FakeHomeTermsCoordinator()
    private val addressResolver = FakeHomeAddressResolver()
    private val analyticsHelper = RecordingAnalyticsHelper()
    private val retentionDays = 30
    private val defaultRangeRepository = FakeDefaultRecordRangeRepository()

    /** 기본은 이미 본 상태다. 튜토리얼 시트가 다른 시험의 흐름에 끼어들지 않게 한다. */
    private val tutorialRepository = FakeTutorialRepository(seen = true)
    private val homeOverlayTurn = HomeOverlayTurn()
    private val tutorialReplayRequests = TutorialReplayRequests()

    /** 기본은 오늘 정오다. 06:00 기본 날짜 규칙이 기존 테스트의 '오늘'을 흔들지 않게 한다. */
    private val clock = MutableClock(LocalDate.now(ZoneId.systemDefault()).atTime(12, 0))

    @Test
    fun `빈 범위에서는 만들기를 눌러도 로딩으로 이동하지 않는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createViewModel()
            runCurrent()

            createDraft(viewModel)

            assertEquals(0, draftRepository.createCount)
            assertTrue(navigationHelper.destinations.isEmpty())
            assertEquals(DraftCreationStatus.IDLE, viewModel.state.value.draftStatus)
        }

    @Test
    fun `CTA 는 확인 다이얼로그를 띄우고 만들기를 고르면 로딩으로 간다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val zone = ZoneId.systemDefault()
            sourceRepository.items.value = listOf(todayItem("first"))
            val viewModel = createViewModel()
            runCurrent()

            createDraft(viewModel)

            // 화면을 한 장 더 두지 않고 다이얼로그 → 로딩이다.
            assertEquals(listOf<Page>(DraftLoadingPage), navigationHelper.destinations)
            val confirm = confirmDialog.shown.single()
            assertEquals(1, confirm.counts.single { it.group == DraftConsentTypeGroup.CALENDAR }.count)
            assertTrue(confirm.photoUris.isEmpty())
            assertNull(viewModel.state.value.createConfirm)
            assertEquals(listOf("first"), draftRepository.createdItems.map(SourceItem::rawId))
            assertEquals(LocalDate.now(zone), loadingSessionStore.session.value?.recordDate)
        }

    @Test
    fun `확인 다이얼로그는 고른 사진과 일정·위치·알림 칸을 싣는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            sourceRepository.items.value = listOf(todayItem("calendar"))
            photoSource.candidates = listOf(todayPhotoCandidate(1L))
            val viewModel = createViewModel()
            runCurrent()
            viewModel.sendIntent(HomeUiIntent.ResolvePhotoAccess(granted = true))
            runCurrent()
            viewModel.sendIntent(HomeUiIntent.TogglePhoto(mediaStoreId = 1L))
            viewModel.sendIntent(HomeUiIntent.ConfirmPhotoSelection)
            runCurrent()
            confirmDialog.answer = ConfirmAnswer.HOLD

            createDraft(viewModel)

            val confirm = viewModel.state.value.createConfirm
            assertNotNull(confirm)
            assertEquals(1, confirm!!.photoUris.size)
            // 0건이어도 칸은 둔다. 건강은 보낼 때만 붙는다.
            assertEquals(
                listOf(DraftConsentTypeGroup.CALENDAR, DraftConsentTypeGroup.LOCATION, DraftConsentTypeGroup.NOTIFICATION),
                confirm.counts.map { it.group },
            )
            assertEquals(listOf(1, 0, 0), confirm.counts.map { it.count })
            assertEquals(0, draftRepository.createCount)
        }

    @Test
    fun `확인 다이얼로그를 닫으면 만들지 않고 다이얼로그를 거둔다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            confirmDialog.answer = ConfirmAnswer.CANCEL
            sourceRepository.items.value = listOf(todayItem("first"))
            val viewModel = createViewModel()
            runCurrent()

            createDraft(viewModel)

            assertNull(viewModel.state.value.createConfirm)
            assertNull(sessionStore.preparation.value)
            assertEquals(0, draftRepository.createCount)
            assertTrue(navigationHelper.destinations.isEmpty())
        }

    @Test
    fun `확인 다이얼로그는 이번 비용과 남은 크레딧을 싣는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            creditRepository.remaining = 42
            confirmDialog.answer = ConfirmAnswer.HOLD
            sourceRepository.items.value = listOf(todayItem("calendar"))
            val viewModel = createViewModel()
            runCurrent()

            createDraft(viewModel)

            val confirm = viewModel.state.value.createConfirm!!
            assertEquals(TimelineCredit(cost = 1, remaining = 42), confirm.credit)
            assertFalse(confirm.isCreditShort)
        }

    @Test
    fun `크레딧을 못 받으면 줄 없이 띄우고 만들기는 막지 않는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            // 운영 서버에 API 가 없는 404 · 크레딧 행이 없는 500. 판정은 서버의 -1021 에 맡긴다.
            creditRepository.failure = ApiException.ServerException(rawCode = 500)
            sourceRepository.items.value = listOf(todayItem("calendar"))
            val viewModel = createViewModel()
            runCurrent()

            createDraft(viewModel)

            assertNull(confirmDialog.shown.single().credit)
            assertFalse(confirmDialog.shown.single().isCreditShort)
            assertEquals(1, draftRepository.createCount)
        }

    @Test
    fun `크레딧을 기다리는 사이 날짜를 바꾸면 이전 날짜의 확인창을 띄우지 않는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            // 기다리는 동안 홈 입력은 잠기지 않는다. 띄우면 홈에 보이는 날짜와 다른 날짜로 제출된다.
            val today = LocalDate.now(ZoneId.systemDefault())
            val gate = CompletableDeferred<Unit>()
            creditRepository.gate = gate
            sourceRepository.items.value = listOf(todayItem("calendar"))
            val viewModel = createViewModel()
            runCurrent()
            viewModel.sendIntent(HomeUiIntent.CreateDraft)
            runCurrent()
            assertNull(viewModel.state.value.createConfirm)

            viewModel.sendIntent(HomeUiIntent.ShowDatePicker)
            viewModel.sendIntent(HomeUiIntent.PickDate(today.minusDays(2)))
            viewModel.sendIntent(HomeUiIntent.ConfirmDatePicker)
            runCurrent()
            gate.complete(Unit)
            runCurrent()

            assertNull(viewModel.state.value.createConfirm)
            assertNull(sessionStore.preparation.value)
            assertEquals(0, draftRepository.createCount)
        }

    @Test
    fun `확인을 기다리는 사이 항목을 빼면 뺀 목록으로 다시 묻고 그 목록을 제출한다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            // 기다리는 동안 홈 입력은 잠기지 않는다. 바뀌기 전 목록을 띄우면 방금 뺀 일정이 제출된다.
            val gate = CompletableDeferred<Unit>()
            creditRepository.gate = gate
            sourceRepository.items.value = listOf(todayItem("a"), todayItem("b"))
            confirmDialog.answer = ConfirmAnswer.HOLD
            val viewModel = createViewModel()
            runCurrent()
            viewModel.sendIntent(HomeUiIntent.CreateDraft)
            runCurrent()
            assertNull(viewModel.state.value.createConfirm)

            sessionStore.toggleExcluded("a")
            runCurrent()
            gate.complete(Unit)
            runCurrent()

            val confirm = viewModel.state.value.createConfirm!!
            assertEquals(1, confirm.counts.single { it.group == DraftConsentTypeGroup.CALENDAR }.count)
            assertEquals(listOf("b"), draftRepository.checkedItems.last().map { it.rawId })

            viewModel.sendIntent(HomeUiIntent.ConfirmCreateDraft)
            runCurrent()

            assertEquals(listOf("b"), draftRepository.createdItems.map { it.rawId })
        }

    @Test
    fun `확인을 기다리는 사이 모두 빼면 모두 뺐다는 빈 다이얼로그를 띄운다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val gate = CompletableDeferred<Unit>()
            creditRepository.gate = gate
            sourceRepository.items.value = listOf(todayItem("a"))
            confirmDialog.answer = ConfirmAnswer.HOLD
            val viewModel = createViewModel()
            runCurrent()
            viewModel.sendIntent(HomeUiIntent.CreateDraft)
            runCurrent()

            sessionStore.toggleExcluded("a")
            runCurrent()
            gate.complete(Unit)
            runCurrent()

            assertEquals(DraftCreateEmptyReason.ALL_EXCLUDED, viewModel.state.value.createConfirm!!.emptyReason)
            assertEquals(0, draftRepository.createCount)
        }

    @Test
    fun `크레딧을 기다리는 사이 계정이 바뀌면 이전 계정의 확인창을 띄우지 않는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val gate = CompletableDeferred<Unit>()
            creditRepository.gate = gate
            sourceRepository.items.value = listOf(todayItem("calendar"))
            val viewModel = createViewModel()
            runCurrent()
            viewModel.sendIntent(HomeUiIntent.CreateDraft)
            runCurrent()

            sessionStore.clearAll()
            runCurrent()
            gate.complete(Unit)
            runCurrent()

            assertNull(viewModel.state.value.createConfirm)
            assertNull(sessionStore.preparation.value)
            assertEquals(0, draftRepository.createCount)
        }

    @Test
    fun `잔액이 충분해도 크레딧 줄을 누르면 만들지 않고 크레딧 화면으로 간다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            confirmDialog.answer = ConfirmAnswer.HOLD
            sourceRepository.items.value = listOf(todayItem("calendar"))
            val viewModel = createViewModel()
            runCurrent()
            createDraft(viewModel)
            assertFalse(viewModel.state.value.createConfirm!!.isCreditShort)

            viewModel.sendIntent(HomeUiIntent.OpenCredits)
            runCurrent()

            assertNull(viewModel.state.value.createConfirm)
            assertNull(sessionStore.preparation.value)
            assertEquals(0, draftRepository.createCount)
            assertEquals(listOf<Page>(CreditPage), navigationHelper.destinations)
            assertEquals(
                AnalyticsEvent.CreditScreenOpened(
                    AnalyticsCreditEntryPoint.CREATE_CONFIRM_BALANCE,
                    remainingCredits = creditRepository.remaining,
                ),
                analyticsHelper.logged.last(),
            )
        }

    @Test
    fun `크레딧이 모자라면 충전하러 가기는 만들지 않고 크레딧 화면으로 간다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            creditRepository.remaining = 0
            confirmDialog.answer = ConfirmAnswer.HOLD
            sourceRepository.items.value = listOf(todayItem("calendar"))
            val viewModel = createViewModel()
            runCurrent()
            createDraft(viewModel)
            assertTrue(viewModel.state.value.createConfirm!!.isCreditShort)
            val effects = mutableListOf<HomeUiSideEffect>()
            backgroundScope.launch { viewModel.sideEffect.collect { effects += it } }

            viewModel.sendIntent(HomeUiIntent.ChargeCredits)
            runCurrent()

            assertNull(viewModel.state.value.createConfirm)
            assertNull(sessionStore.preparation.value)
            assertEquals(0, draftRepository.createCount)
            assertEquals(listOf<Page>(CreditPage), navigationHelper.destinations)
            assertTrue(effects.isEmpty())
            assertEquals(
                AnalyticsEvent.CreditScreenOpened(AnalyticsCreditEntryPoint.CREATE_CONFIRM_CHARGE, remainingCredits = 0),
                analyticsHelper.logged.last(),
            )
        }

    @Test
    fun `서버가 크레딧 부족으로 거절하면 기록을 다시 읽지 않고 이유를 알린다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            // 다이얼로그가 크레딧을 못 받았거나 그사이 다른 생성으로 잔액이 줄었다. 서버는 아무것도 만들기 전에 거절한다.
            creditRepository.failure = ApiException.NetworkException()
            draftRepository.createFailure = ApiException.UnauthorizedException(rawCode = 403, errorCode = -1021, message = "크레딧")
            sourceRepository.items.value = listOf(todayItem("calendar"))
            val viewModel = createViewModel()
            runCurrent()
            createDraft(viewModel)
            val failed = submissionStore.submission.value as DraftSubmission.Failed
            assertEquals(DraftSubmitFailureKind.INSUFFICIENT_CREDIT, failed.kind)
            val before = recordRepository.dailyRecordCallCount
            val effects = mutableListOf<HomeUiSideEffect>()
            backgroundScope.launch { viewModel.sideEffect.collect { effects += it } }

            leaveLoading()
            viewModel.sendIntent(HomeUiIntent.ConsumeSubmitFailure)
            runCurrent()

            assertEquals(before, recordRepository.dailyRecordCallCount)
            assertEquals(
                listOf<HomeUiSideEffect>(HomeUiSideEffect.ShowSnackbar("크레딧이 부족해 타임라인을 만들 수 없어요.")),
                effects,
            )
        }

    @Test
    fun `확인창이 떠 있는 동안 원천이 갱신돼도 보여 준 목록 그대로 제출한다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            // 제외한 A 가 수집 결과에서 사라지면 제외 집합에서도 걷힌다. 만들기 때 제출 목록을 다시
            // 만들면 준비 스냅샷에 남은 A 가 확인창에 없던 채로 되살아난다.
            sourceRepository.items.value = listOf(todayItem("a"), todayItem("b"))
            val viewModel = createViewModel()
            runCurrent()
            sessionStore.toggleExcluded("a")
            confirmDialog.answer = ConfirmAnswer.HOLD
            createDraft(viewModel)
            assertEquals(1, viewModel.state.value.createConfirm!!.counts.sumOf { it.count })

            sourceRepository.items.value = listOf(todayItem("b"))
            runCurrent()
            viewModel.sendIntent(HomeUiIntent.ConfirmCreateDraft)
            runCurrent()

            assertEquals(listOf("b"), draftRepository.createdItems.map(SourceItem::rawId))
        }

    @Test
    fun `계정이 바뀌면 떠 있던 확인창과 고른 사진을 거둔다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            sourceRepository.items.value = listOf(todayItem("calendar"))
            photoSource.candidates = listOf(todayPhotoCandidate(1L))
            val viewModel = createViewModel()
            runCurrent()
            viewModel.sendIntent(HomeUiIntent.ResolvePhotoAccess(granted = true))
            runCurrent()
            viewModel.sendIntent(HomeUiIntent.TogglePhoto(mediaStoreId = 1L))
            viewModel.sendIntent(HomeUiIntent.ConfirmPhotoSelection)
            runCurrent()
            confirmDialog.answer = ConfirmAnswer.HOLD
            createDraft(viewModel)
            assertNotNull(viewModel.state.value.createConfirm)

            sessionStore.clearAll()
            runCurrent()

            assertNull(viewModel.state.value.createConfirm)
            assertEquals(emptySet<Long>(), viewModel.state.value.selectedPhotoIds)
        }

    @Test
    fun `빈 범위면 빈 확인 다이얼로그를 띄우고 만들기는 보내지 않는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            confirmDialog.answer = ConfirmAnswer.HOLD
            val viewModel = createViewModel()
            runCurrent()
            val effects = mutableListOf<HomeUiSideEffect>()
            backgroundScope.launch { viewModel.sideEffect.collect { effects += it } }

            createDraft(viewModel)

            val confirm = viewModel.state.value.createConfirm!!
            assertEquals(DraftCreateEmptyReason.NO_DATA, confirm.emptyReason)
            assertEquals(listOf(0, 0, 0), confirm.counts.map { it.count })
            // 만들 수 없으니 크레딧 줄도 없다.
            assertNull(confirm.credit)
            assertTrue(effects.isEmpty())

            viewModel.sendIntent(HomeUiIntent.ConfirmCreateDraft)
            runCurrent()

            assertEquals(0, draftRepository.createCount)
            assertTrue(navigationHelper.destinations.isEmpty())
            assertNotNull(viewModel.state.value.createConfirm)
        }

    @Test
    fun `빈 확인 다이얼로그를 닫으면 데이터 없음으로 중단을 기록한다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            confirmDialog.answer = ConfirmAnswer.CANCEL
            val viewModel = createViewModel()
            runCurrent()

            createDraft(viewModel)

            val events = analyticsHelper.logged
            assertEquals(listOf("TimelineCreateStarted", "TimelineCreateStopped"), events.map { it::class.simpleName })
            assertEquals(AnalyticsCreateStopReason.NO_DATA, (events.last() as AnalyticsEvent.TimelineCreateStopped).reason)
            assertNull(viewModel.state.value.createConfirm)
            assertNull(sessionStore.preparation.value)
        }

    @Test
    fun `걸음만 모였으면 만들 거리가 없다고 보고 건강 칸 없이 빈 다이얼로그를 띄운다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            sourceRepository.items.value = listOf(todayHealthItem("steps", HealthPayload.Metric.STEPS))
            val viewModel = createViewModel()
            runCurrent()

            createDraft(viewModel)

            val confirm = confirmDialog.shown.single()
            assertEquals(DraftCreateEmptyReason.NO_DATA, confirm.emptyReason)
            assertTrue(confirm.counts.none { it.group == DraftConsentTypeGroup.HEALTH })
            assertEquals(0, draftRepository.createCount)
        }

    @Test
    fun `서버가 받지 않는 수면만 모였으면 모두 제외했다고 하지 않고 빈 다이얼로그를 띄운다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            sourceRepository.items.value = listOf(todayHealthItem("sleep", HealthPayload.Metric.SLEEP))
            confirmDialog.answer = ConfirmAnswer.HOLD
            val viewModel = createViewModel()
            runCurrent()
            val effects = mutableListOf<HomeUiSideEffect>()
            backgroundScope.launch { viewModel.sideEffect.collect { effects += it } }

            createDraft(viewModel)

            assertEquals(DraftCreateEmptyReason.NO_DATA, viewModel.state.value.createConfirm!!.emptyReason)
            assertTrue(effects.isEmpty())
        }

    @Test
    fun `모인 것을 홈에서 모두 뺐으면 모두 뺐다는 빈 다이얼로그를 띄우고 닫으면 모두 제외로 중단을 기록한다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            sourceRepository.items.value = listOf(todayItem("a"), todayHealthItem("steps", HealthPayload.Metric.STEPS))
            confirmDialog.answer = ConfirmAnswer.CANCEL
            val viewModel = createViewModel()
            runCurrent()
            sessionStore.toggleExcluded("a")
            val effects = mutableListOf<HomeUiSideEffect>()
            backgroundScope.launch { viewModel.sideEffect.collect { effects += it } }

            createDraft(viewModel)

            // 걸음만 남은 것도 모두 뺀 것이다. 건강 칸은 붙지 않는다.
            val confirm = confirmDialog.shown.single()
            assertEquals(DraftCreateEmptyReason.ALL_EXCLUDED, confirm.emptyReason)
            assertTrue(confirm.counts.none { it.group == DraftConsentTypeGroup.HEALTH })
            assertNull(confirm.credit)
            assertTrue(effects.isEmpty())
            assertEquals(0, draftRepository.createCount)
            val stopped = analyticsHelper.logged.last() as AnalyticsEvent.TimelineCreateStopped
            assertEquals(AnalyticsCreateStopReason.ALL_EXCLUDED, stopped.reason)
        }

    @Test
    fun `빈 다이얼로그에서 사진을 골라 돌아오면 만들기가 켜지고 그때 검토 시작을 남긴다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            photoSource.candidates = listOf(todayPhotoCandidate(1L))
            confirmDialog.answer = ConfirmAnswer.HOLD
            val viewModel = createViewModel()
            runCurrent()
            createDraft(viewModel)
            assertTrue(viewModel.state.value.createConfirm!!.isEmpty)

            viewModel.sendIntent(HomeUiIntent.PickPhotosForCreate)
            viewModel.sendIntent(HomeUiIntent.ResolvePhotoAccess(granted = true))
            runCurrent()
            viewModel.sendIntent(HomeUiIntent.TogglePhoto(mediaStoreId = 1L))
            viewModel.sendIntent(HomeUiIntent.ConfirmPhotoSelection)
            runCurrent()

            val confirm = viewModel.state.value.createConfirm!!
            assertFalse(confirm.isEmpty)
            assertEquals(1, confirm.photoUris.size)
            assertEquals(
                listOf("TimelineCreateStarted", "TimelineEventReviewStarted"),
                analyticsHelper.logged.map { it::class.simpleName },
            )

            viewModel.sendIntent(HomeUiIntent.ConfirmCreateDraft)
            runCurrent()

            assertEquals(1, draftRepository.createCount)
        }

    @Test
    fun `서버가 기록이 너무 적다고 하면 건수는 그대로 두고 만들기를 끈다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            sourceRepository.items.value = listOf(todayItem("a"))
            draftRepository.creatable = { false }
            // 크레딧이 모자라도 `충전하러 가기` 로 보내지 않는다. 충전해도 만들 수 없다.
            creditRepository.remaining = 0
            confirmDialog.answer = ConfirmAnswer.HOLD
            val viewModel = createViewModel()
            runCurrent()

            createDraft(viewModel)

            val confirm = viewModel.state.value.createConfirm!!
            assertEquals(DraftCreateEmptyReason.INSUFFICIENT_DATA, confirm.emptyReason)
            assertEquals(1, confirm.counts.single { it.group == DraftConsentTypeGroup.CALENDAR }.count)
            assertNotNull(confirm.credit)
            assertFalse(confirm.isCreditShort)
            assertEquals(listOf(listOf("a")), draftRepository.checkedItems.map { items -> items.map { it.rawId } })
            // 아직 만들 수 있는 다이얼로그를 본 적이 없다. 검토 시작은 남기지 않는다.
            assertEquals(listOf("TimelineCreateStarted"), analyticsHelper.logged.map { it::class.simpleName })

            viewModel.sendIntent(HomeUiIntent.ConfirmCreateDraft)
            runCurrent()

            assertEquals(0, draftRepository.createCount)
            assertNotNull(viewModel.state.value.createConfirm)
        }

    @Test
    fun `기록이 너무 적어 꺼진 다이얼로그를 닫으면 데이터 부족으로 중단을 기록한다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            sourceRepository.items.value = listOf(todayItem("a"))
            draftRepository.creatable = { false }
            confirmDialog.answer = ConfirmAnswer.CANCEL
            val viewModel = createViewModel()
            runCurrent()

            createDraft(viewModel)

            val stopped = analyticsHelper.logged.last() as AnalyticsEvent.TimelineCreateStopped
            assertEquals(AnalyticsCreateStopReason.INSUFFICIENT_DATA, stopped.reason)
            assertNull(viewModel.state.value.createConfirm)
        }

    @Test
    fun `보낼 것이 없으면 생성 가능 확인을 묻지 않는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            confirmDialog.answer = ConfirmAnswer.HOLD
            val viewModel = createViewModel()
            runCurrent()

            createDraft(viewModel)

            assertEquals(DraftCreateEmptyReason.NO_DATA, viewModel.state.value.createConfirm!!.emptyReason)
            assertTrue(draftRepository.checkedItems.isEmpty())
        }

    @Test
    fun `생성 가능 확인에 실패하면 만들기를 막지 않는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            sourceRepository.items.value = listOf(todayItem("a"))
            draftRepository.creatable = { throw ApiException.ClientException(rawCode = 404) }
            val viewModel = createViewModel()
            runCurrent()

            createDraft(viewModel)

            assertNull(confirmDialog.shown.single().emptyReason)
            assertEquals(1, draftRepository.createCount)
        }

    @Test
    fun `기록이 적어 꺼진 다이얼로그에서 사진을 골라 돌아오면 새 목록으로 다시 묻고 만들기가 켜진다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            sourceRepository.items.value = listOf(todayItem("a"))
            photoSource.candidates = listOf(todayPhotoCandidate(1L))
            draftRepository.creatable = { items -> items.any { it.itemType == ItemType.PHOTO } }
            confirmDialog.answer = ConfirmAnswer.HOLD
            val viewModel = createViewModel()
            runCurrent()
            createDraft(viewModel)
            assertEquals(DraftCreateEmptyReason.INSUFFICIENT_DATA, viewModel.state.value.createConfirm!!.emptyReason)

            viewModel.sendIntent(HomeUiIntent.PickPhotosForCreate)
            viewModel.sendIntent(HomeUiIntent.ResolvePhotoAccess(granted = true))
            runCurrent()
            viewModel.sendIntent(HomeUiIntent.TogglePhoto(mediaStoreId = 1L))
            viewModel.sendIntent(HomeUiIntent.ConfirmPhotoSelection)
            runCurrent()

            assertEquals(2, draftRepository.checkedItems.size)
            assertTrue(draftRepository.checkedItems.last().any { it.itemType == ItemType.PHOTO })
            val confirm = viewModel.state.value.createConfirm!!
            assertNull(confirm.emptyReason)

            viewModel.sendIntent(HomeUiIntent.ConfirmCreateDraft)
            runCurrent()

            assertEquals(1, draftRepository.createCount)
        }

    @Test
    fun `만들기까지 가면 시작·검토 시작·검토 완료·요청 접수를 차례로 기록한다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            sourceRepository.items.value = listOf(todayItem("first"), todayItem("second"))
            val viewModel = createViewModel()
            runCurrent()

            createDraft(viewModel)

            val events = analyticsHelper.logged
            assertEquals(
                listOf("TimelineCreateStarted", "TimelineEventReviewStarted", "TimelineEventReviewCompleted", "TimelineCreateRequested"),
                events.map { it::class.simpleName },
            )
            val completed = events.filterIsInstance<AnalyticsEvent.TimelineEventReviewCompleted>().single()
            assertEquals(2, completed.initialCounts.total)
            assertEquals(2, completed.finalCounts.total)
            assertEquals(0, completed.netRemovedItemCount)
            assertEquals(2, completed.finalCounts.countOf(AnalyticsSourceGroup.CALENDAR))
            assertEquals(0, completed.finalCounts.countOf(AnalyticsSourceGroup.PHOTO))
            // 요청 건수는 보낸 목록 그대로라 확정 때의 최종 건수와 같다.
            assertEquals(completed.finalCounts.total, events.filterIsInstance<AnalyticsEvent.TimelineCreateRequested>().single().itemCount)
        }

    @Test
    fun `확인 창에서 취소하면 검토 완료 대신 취소로 중단을 기록한다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            confirmDialog.answer = ConfirmAnswer.CANCEL
            sourceRepository.items.value = listOf(todayItem("first"))
            val viewModel = createViewModel()
            runCurrent()

            createDraft(viewModel)

            val events = analyticsHelper.logged
            assertEquals(
                listOf("TimelineCreateStarted", "TimelineEventReviewStarted", "TimelineCreateStopped"),
                events.map { it::class.simpleName },
            )
            assertEquals(AnalyticsCreateStopReason.CANCELLED, (events.last() as AnalyticsEvent.TimelineCreateStopped).reason)
        }

    @Test
    fun `생성 요청이 실패하면 실패 코드와 함께 기록한다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            draftRepository.createFailure = ApiException.NetworkException()
            sourceRepository.items.value = listOf(todayItem("first"))
            val viewModel = createViewModel()
            runCurrent()

            createDraft(viewModel)

            val failed = analyticsHelper.logged.filterIsInstance<AnalyticsEvent.TimelineCreateRequestFailed>().single()
            assertEquals(AnalyticsFailureCode.NETWORK, failed.failureCode)
            assertTrue(analyticsHelper.logged.none { it is AnalyticsEvent.TimelineCreateRequested })
        }

    @Test
    fun `홈 카드의 권한 결과를 홈 자리로 기록한다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createViewModel()
            runCurrent()

            viewModel.sendIntent(
                HomeUiIntent.PermissionEvent(
                    DataPermissionEvent.Settled(AnalyticsPermissionType.CALENDAR, AnalyticsPermissionState.DENIED),
                ),
            )
            runCurrent()

            assertEquals(
                listOf(
                    AnalyticsEvent.PermissionResult(
                        AnalyticsPermissionType.CALENDAR,
                        AnalyticsPermissionState.DENIED,
                        AnalyticsPromptContext.HOME,
                    ),
                ),
                analyticsHelper.logged,
            )
        }

    @Test
    fun `제출이 시작된 뒤에는 중복 진입하지 않는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            sourceRepository.items.value = listOf(todayItem("first"))
            val viewModel = createViewModel()
            runCurrent()

            // 다이얼로그가 떠 있는 동안 CTA 를 또 눌러도 준비를 다시 시작하지 않는다.
            confirmDialog.answer = ConfirmAnswer.HOLD
            createDraft(viewModel)
            createDraft(viewModel)

            assertEquals(1, confirmDialog.shown.size)
            assertEquals(0, draftRepository.createCount)
        }

    @Test
    fun `취소한 뒤 다시 누르면 새 시도로 준비한다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            confirmDialog.answer = ConfirmAnswer.CANCEL
            sourceRepository.items.value = listOf(todayItem("first"))
            val viewModel = createViewModel()
            runCurrent()

            createDraft(viewModel)
            createDraft(viewModel)

            // 취소는 제출용 스냅샷만 버린다. 다시 누르면 새 시도로 확인부터 다시 묻는다.
            assertEquals(2, confirmDialog.shown.size)
            assertEquals(0, draftRepository.createCount)
            assertNull(sessionStore.preparation.value)
        }

    @Test
    fun `생성 추적 중에는 설정 변경과 동의 준비를 무시한다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            sourceRepository.items.value = listOf(todayItem("first"))
            draftTaskCoordinator.emitProcessing(LocalDate.now(ZoneId.systemDefault()))
            val viewModel = createViewModel()
            runCurrent()

            viewModel.openTimeSheet(HomeTimeField.END)
            createDraft(viewModel)

            assertEquals(DraftCreationStatus.PROCESSING, viewModel.state.value.draftStatus)
            // 추적 중에는 시각 시트를 열지도 못한다.
            assertNull(viewModel.state.value.timeSheet)
            assertEquals(DraftEndDay.NEXT_DAY, viewModel.state.value.endDay)
            assertNull(sessionStore.preparation.value)
            assertTrue(navigationHelper.destinations.isEmpty())
        }

    @Test
    fun `월별 기록을 초안과 저장 날짜로 나눠 모은다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            // 달력 도트 색이 둘로 갈린다. 상태를 모르는 기록은 어느 쪽에도 넣지 않는다.
            val month = YearMonth.from(LocalDate.now(ZoneId.systemDefault()))
            val saved = month.atDay(3)
            val draft = month.atDay(4)
            val unknown = month.atDay(5)
            recordRepository.monthlyRecords =
                mapOf(
                    month to
                        listOf(
                            MonthlyDailyRecord(saved, DailyRecordStatus.SAVED, null),
                            MonthlyDailyRecord(draft, DailyRecordStatus.DRAFT, null),
                            MonthlyDailyRecord(unknown, null, null),
                        ),
                )
            val viewModel = createViewModel()
            runCurrent()

            viewModel.sendIntent(HomeUiIntent.LoadMonthlyRecords(month))
            runCurrent()

            assertEquals(setOf(saved), viewModel.state.value.savedRecordDates)
            assertEquals(setOf(draft), viewModel.state.value.draftRecordDates)
        }

    @Test
    fun `같은 달을 두 번 요청해도 한 번만 조회한다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val month = YearMonth.from(LocalDate.now(ZoneId.systemDefault()))
            val viewModel = createViewModel()
            runCurrent()

            viewModel.sendIntent(HomeUiIntent.LoadMonthlyRecords(month))
            viewModel.sendIntent(HomeUiIntent.LoadMonthlyRecords(month))
            runCurrent()

            assertEquals(1, recordRepository.monthlyCallCount)
        }

    @Test
    fun `피커를 다시 열면 받아 둔 달을 다시 조회한다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            // 이 화면에서 만든 초안을 저장하고 돌아오면 그 날짜가 저장됨으로 바뀐다.
            val month = YearMonth.from(LocalDate.now(ZoneId.systemDefault()))
            val viewModel = createViewModel()
            runCurrent()
            viewModel.sendIntent(HomeUiIntent.LoadMonthlyRecords(month))
            runCurrent()

            viewModel.sendIntent(HomeUiIntent.ShowDatePicker)
            viewModel.sendIntent(HomeUiIntent.LoadMonthlyRecords(month))
            runCurrent()

            assertEquals(2, recordRepository.monthlyCallCount)
        }

    @Test
    fun `20장을 고르면 21번째는 고르지 않고 하나를 해제하면 다시 고를 수 있다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            photoSource.candidates = (1L..21L).map(::todayPhotoCandidate)
            val viewModel = createViewModel()
            runCurrent()

            viewModel.sendIntent(HomeUiIntent.ResolvePhotoAccess(granted = true))
            runCurrent()
            (1L..21L).forEach { viewModel.sendIntent(HomeUiIntent.TogglePhoto(mediaStoreId = it)) }
            runCurrent()

            val full = viewModel.state.value
            assertTrue(full.isPhotoSheetVisible)
            assertEquals(21, full.availablePhotos.size)
            assertEquals((1L..20L).toSet(), full.pendingPhotoIds)
            assertNull(sessionStore.preparation.value)

            // 한꺼번에 비우는 버튼이 없으므로 한 장 해제로 자리가 나야 한다.
            viewModel.sendIntent(HomeUiIntent.TogglePhoto(mediaStoreId = 1L))
            viewModel.sendIntent(HomeUiIntent.TogglePhoto(mediaStoreId = 21L))
            runCurrent()

            assertEquals((2L..21L).toSet(), viewModel.state.value.pendingPhotoIds)
        }

    @Test
    fun `사진 권한을 거절하면 거부 상태로 시트를 열되 MediaStore를 조회하지 않는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            // 시트를 안 열면 초안 만들기를 눌렀는데 아무 일도 일어나지 않는 것으로 보인다.
            val viewModel = createViewModel()
            runCurrent()

            viewModel.sendIntent(HomeUiIntent.ResolvePhotoAccess(granted = false))
            runCurrent()

            val state = viewModel.state.value
            assertTrue(state.isPhotoSheetVisible)
            assertTrue(state.isPhotoAccessDenied)
            assertFalse(state.isPhotoLoading)
            assertTrue(photoSource.requestedWindows.isEmpty())
        }

    @Test
    fun `설정에서 권한을 허용하고 돌아오면 거부 상태가 풀린다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            // 복귀는 `ResolvePhotoAccess` 가 아니라 `RefreshPhotos` 로 들어온다. 여기서 풀지
            // 않으면 사진을 불러오고도 시트가 계속 거부 안내를 띄운다.
            photoSource.candidates = listOf(todayPhotoCandidate(1L))
            val viewModel = createViewModel()
            runCurrent()
            viewModel.sendIntent(HomeUiIntent.ResolvePhotoAccess(granted = false))
            runCurrent()
            assertTrue(viewModel.state.value.isPhotoAccessDenied)

            viewModel.sendIntent(HomeUiIntent.RefreshPhotos(hasAccess = true))
            runCurrent()

            assertFalse(viewModel.state.value.isPhotoAccessDenied)
            assertEquals(1, viewModel.state.value.availablePhotos.size)
        }

    @Test
    fun `저장된 날짜도 고를 수 있고 CTA 가 확인하기가 된다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            // 저장된 날을 막으면 그 날의 기록을 홈에서 열 길이 없다. 고르면 저장된 기록을 연다.
            val saved = LocalDate.now(ZoneId.systemDefault()).minusDays(1)
            recordRepository.monthlyRecords =
                mapOf(YearMonth.from(saved) to listOf(MonthlyDailyRecord(saved, DailyRecordStatus.SAVED, null)))
            recordRepository.dailyRecordByDate =
                mapOf(saved to pastTimeline(dailyRecordId = 1L, date = saved).copy(status = DailyRecordStatus.SAVED))
            val viewModel = createViewModel()
            runCurrent()

            viewModel.selectDate(saved)
            runCurrent()

            assertEquals(saved, viewModel.state.value.selectedDate)
            assertEquals(HomeRecordState.SAVED, viewModel.state.value.selectedRecord)
            assertEquals(DraftCreationStatus.SUCCESS, viewModel.state.value.timelineButtonStatus)
        }

    @Test
    fun `보존 기간 밖 날짜는 확정해도 기록 날짜로 반영되지 않는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            // 수집 데이터가 이미 지워진 날이다. 피커가 막지만 경계에서 한 번 더 막는다.
            val today = LocalDate.now(ZoneId.systemDefault())
            val viewModel = createViewModel()
            runCurrent()

            viewModel.selectDate(today.minusDays(retentionDays.toLong()))
            runCurrent()

            assertEquals(today, viewModel.state.value.selectedDate)
        }

    @Test
    fun `06시 전에 처음 열면 어제를 기본 날짜로 두고 오늘은 달력 날짜로 둔다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val today = LocalDate.now(ZoneId.systemDefault())
            clock.set(today.atTime(5, 59))

            val viewModel = createViewModel()
            runCurrent()

            assertEquals(today.minusDays(1), viewModel.state.value.selectedDate)
            assertEquals(today, viewModel.state.value.today)
        }

    @Test
    fun `06시가 지나면 날짜를 고르지 않은 홈은 오늘로 옮기고 카드도 오늘 창으로 센다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val today = LocalDate.now(ZoneId.systemDefault())
            sourceRepository.items.value = listOf(todayItem("first"))
            clock.set(today.atTime(5, 59))
            val viewModel = createViewModel()
            runCurrent()
            assertEquals(0, viewModel.state.value.summary.calendar.candidate)

            clock.set(today.atTime(6, 0))
            viewModel.sendIntent(HomeUiIntent.RefreshToday)
            runCurrent()

            assertEquals(today, viewModel.state.value.selectedDate)
            assertEquals(1, viewModel.state.value.summary.calendar.candidate)
        }

    @Test
    fun `자정을 넘기면 오늘만 바뀌고 기본 날짜는 06시까지 그대로다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val today = LocalDate.now(ZoneId.systemDefault())
            clock.set(today.atTime(23, 59))
            val viewModel = createViewModel()
            runCurrent()

            clock.set(today.plusDays(1).atStartOfDay())
            viewModel.sendIntent(HomeUiIntent.RefreshToday)
            runCurrent()

            // 어제 23:59 에 보던 날짜는 00:00 에도 기본 날짜(어제)와 같아 옮길 것이 없다.
            assertEquals(today, viewModel.state.value.selectedDate)
            assertEquals(today.plusDays(1), viewModel.state.value.today)
        }

    @Test
    fun `피커로 고른 날짜는 06시가 지나도 옮기지 않는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val today = LocalDate.now(ZoneId.systemDefault())
            clock.set(today.atTime(5, 59))
            val viewModel = createViewModel()
            runCurrent()
            // 기본 날짜와 같은 날을 다시 골라도 사용자가 지정한 범위다.
            viewModel.selectDate(today.minusDays(1))
            runCurrent()

            clock.set(today.atTime(6, 0))
            viewModel.sendIntent(HomeUiIntent.RefreshToday)
            runCurrent()

            assertEquals(today.minusDays(1), viewModel.state.value.selectedDate)
        }

    @Test
    fun `생성 중이면 06시가 지나도 날짜를 옮기지 않는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val today = LocalDate.now(ZoneId.systemDefault())
            clock.set(today.atTime(5, 59))
            val viewModel = createViewModel()
            runCurrent()
            draftTaskCoordinator.emitProcessing(today.minusDays(1))
            runCurrent()

            clock.set(today.atTime(6, 0))
            viewModel.sendIntent(HomeUiIntent.RefreshToday)
            runCurrent()

            assertEquals(today.minusDays(1), viewModel.state.value.selectedDate)
        }

    @Test
    fun `진행 중인 작업 날짜에 맞춘 홈은 기본 날짜가 바뀌어도 옮기지 않는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val today = LocalDate.now(ZoneId.systemDefault())
            val taskDate = today.minusDays(2)
            val viewModel = createViewModel()
            runCurrent()
            draftTaskCoordinator.emitSuccess(taskDate)
            runCurrent()
            assertEquals(taskDate, viewModel.state.value.selectedDate)

            clock.set(today.plusDays(1).atTime(6, 0))
            viewModel.sendIntent(HomeUiIntent.RefreshToday)
            runCurrent()

            assertEquals(taskDate, viewModel.state.value.selectedDate)
        }

    @Test
    fun `날짜 피커가 열려 있으면 06시가 지나도 옮기지 않고 닫은 뒤 복귀에서 옮긴다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val today = LocalDate.now(ZoneId.systemDefault())
            clock.set(today.atTime(5, 59))
            val viewModel = createViewModel()
            runCurrent()
            viewModel.sendIntent(HomeUiIntent.ShowDatePicker)
            runCurrent()

            clock.set(today.atTime(6, 0))
            viewModel.sendIntent(HomeUiIntent.RefreshToday)
            runCurrent()
            assertEquals(today.minusDays(1), viewModel.state.value.selectedDate)
            assertTrue(viewModel.state.value.datePicker != null)

            viewModel.sendIntent(HomeUiIntent.DismissDatePicker)
            viewModel.sendIntent(HomeUiIntent.RefreshToday)
            runCurrent()
            assertEquals(today, viewModel.state.value.selectedDate)
        }

    @Test
    fun `사진 후보를 불러온 뒤에만 불러옴으로 표시하고 기록 창이 바뀌면 다시 내린다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val today = LocalDate.now(ZoneId.systemDefault())
            val viewModel = createViewModel()
            runCurrent()
            assertFalse(viewModel.state.value.hasLoadedPhotoCandidates)

            viewModel.sendIntent(HomeUiIntent.RefreshPhotos(hasAccess = true))
            runCurrent()
            assertTrue(viewModel.state.value.hasLoadedPhotoCandidates)

            val gate = CompletableDeferred<List<PhotoCandidate>>()
            photoSource.candidateGates.add(gate)
            viewModel.selectDate(today.minusDays(1))
            runCurrent()
            // 새 창의 후보를 받기 전이다.
            assertFalse(viewModel.state.value.hasLoadedPhotoCandidates)

            gate.complete(emptyList())
            runCurrent()
            assertTrue(viewModel.state.value.hasLoadedPhotoCandidates)
        }

    @Test
    fun `사진 없이 닫으면 선택만 비우고 생성으로 넘어가지 않는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            sourceRepository.items.value = listOf(todayItem("calendar"))
            photoSource.candidates = listOf(todayPhotoCandidate(1L))
            val viewModel = createViewModel()
            runCurrent()
            viewModel.sendIntent(HomeUiIntent.ResolvePhotoAccess(granted = true))
            runCurrent()
            viewModel.sendIntent(HomeUiIntent.TogglePhoto(mediaStoreId = 1L))
            runCurrent()

            viewModel.sendIntent(HomeUiIntent.ContinueWithoutPhotos)
            runCurrent()

            val state = viewModel.state.value
            assertFalse(state.isPhotoSheetVisible)
            assertEquals(emptySet<Long>(), state.selectedPhotoIds)
            assertTrue(navigationHelper.destinations.isEmpty())
            assertTrue(confirmDialog.shown.isEmpty())
        }

    @Test
    fun `사진 선택을 확정하면 홈에 돌려주고 닫기만 한다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            // 사진은 카드에서 고르는 것이다. 확정이 만들기를 시작하면 고르기만 하려던 사용자가
            // 곧장 다음 화면을 마주한다.
            sourceRepository.items.value = listOf(todayItem("calendar"))
            photoSource.candidates = listOf(todayPhotoCandidate(1L))
            val viewModel = createViewModel()
            runCurrent()
            viewModel.sendIntent(HomeUiIntent.ResolvePhotoAccess(granted = true))
            runCurrent()
            viewModel.sendIntent(HomeUiIntent.TogglePhoto(mediaStoreId = 1L))

            viewModel.sendIntent(HomeUiIntent.ConfirmPhotoSelection)
            runCurrent()

            assertEquals(setOf(1L), viewModel.state.value.selectedPhotoIds)
            assertFalse(viewModel.state.value.isPhotoSheetVisible)
            assertTrue(navigationHelper.destinations.isEmpty())
            // 확인 다이얼로그는 CTA 만 띄운다. 고르고 닫았을 뿐인데 물으면 흐름이 어긋난다.
            assertTrue(confirmDialog.shown.isEmpty())
        }

    @Test
    fun `제한 접근 사진 추가 요청은 권한 런처를 강제로 다시 연다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createViewModel()
            val effect = async { viewModel.sideEffect.first() }
            runCurrent()

            viewModel.sendIntent(HomeUiIntent.RequestAdditionalPhotoAccess)
            runCurrent()

            assertEquals(HomeUiSideEffect.RequestPhotoAccess(force = true), effect.await())
        }

    @Test
    fun `사진 선택 취소는 기존 확정 선택을 변경하지 않는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            photoSource.candidates = listOf(todayPhotoCandidate(1L), todayPhotoCandidate(2L))
            val viewModel = createViewModel()
            runCurrent()

            viewModel.sendIntent(HomeUiIntent.ResolvePhotoAccess(granted = true))
            runCurrent()
            viewModel.sendIntent(HomeUiIntent.TogglePhoto(mediaStoreId = 1L))
            viewModel.sendIntent(HomeUiIntent.ConfirmPhotoSelection)
            runCurrent()
            viewModel.sendIntent(HomeUiIntent.ResolvePhotoAccess(granted = true))
            runCurrent()
            viewModel.sendIntent(HomeUiIntent.TogglePhoto(mediaStoreId = 2L))
            viewModel.sendIntent(HomeUiIntent.DismissPhotoSheet)
            runCurrent()

            assertEquals(setOf(1L), viewModel.state.value.selectedPhotoIds)
            assertEquals(emptySet<Long>(), viewModel.state.value.pendingPhotoIds)
        }

    @Test
    fun `기록 창 변경과 foreground 복귀는 현재 범위로 사진을 다시 조회한다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val zone = ZoneId.systemDefault()
            val today = LocalDate.now(zone)
            val viewModel = createViewModel()
            runCurrent()

            viewModel.sendIntent(HomeUiIntent.RefreshPhotos(hasAccess = true, limited = true))
            runCurrent()
            viewModel.selectStartTime(LocalTime.of(9, 0))
            runCurrent()
            viewModel.sendIntent(HomeUiIntent.RefreshPhotos(hasAccess = true, limited = true))
            runCurrent()

            assertEquals(3, photoSource.requestedWindows.size)
            assertEquals(today.atTime(9, 0).atZone(zone).toInstant(), photoSource.requestedWindows[1].start)
            assertEquals(today.plusDays(1).atTime(6, 0).atZone(zone).toInstant(), photoSource.requestedWindows[1].end)
            assertTrue(viewModel.state.value.isPhotoAccessLimited)
        }

    @Test
    fun `연속된 기록 창 변경은 이전 사진 조회를 취소하고 마지막 결과만 반영한다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val firstResult = CompletableDeferred<List<PhotoCandidate>>()
            val latestResult = CompletableDeferred<List<PhotoCandidate>>()
            photoSource.candidateGates += firstResult
            photoSource.candidateGates += latestResult
            val viewModel = createViewModel()
            runCurrent()

            viewModel.sendIntent(HomeUiIntent.RefreshPhotos(hasAccess = true))
            runCurrent()
            viewModel.selectStartTime(LocalTime.of(9, 0))
            runCurrent()

            latestResult.complete(listOf(todayPhotoCandidate(2L)))
            runCurrent()
            firstResult.complete(listOf(todayPhotoCandidate(1L)))
            runCurrent()

            assertEquals(2, photoSource.requestedWindows.size)
            assertEquals(listOf(2L), viewModel.state.value.availablePhotos.map { it.mediaStoreId })
        }

    // --- 확인 다이얼로그에서 사진 고르기 ---

    @Test
    fun `확인 다이얼로그에서 사진 고르기를 누르면 다이얼로그를 거두고 사진 시트를 연다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            sourceRepository.items.value = listOf(todayItem("calendar"))
            photoSource.candidates = listOf(todayPhotoCandidate(1L))
            confirmDialog.answer = ConfirmAnswer.HOLD
            val viewModel = createViewModel()
            runCurrent()
            createDraft(viewModel)
            assertNotNull(viewModel.state.value.createConfirm)
            val effect = async { viewModel.sideEffect.first() }
            runCurrent()

            viewModel.sendIntent(HomeUiIntent.PickPhotosForCreate)
            runCurrent()

            assertNull(viewModel.state.value.createConfirm)
            assertNull(sessionStore.preparation.value)
            assertEquals(HomeUiSideEffect.RequestPhotoAccess(), effect.await())
            // 취소가 아니라 같은 만들기의 한 걸음이다.
            assertTrue(analyticsHelper.logged.none { it is AnalyticsEvent.TimelineCreateStopped })
        }

    @Test
    fun `시트에서 사진을 고르면 확인 다이얼로그가 새 사진으로 다시 뜨고 만들기는 그 사진까지 보낸다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            sourceRepository.items.value = listOf(todayItem("calendar"))
            photoSource.candidates = listOf(todayPhotoCandidate(1L))
            confirmDialog.answer = ConfirmAnswer.HOLD
            val viewModel = createViewModel()
            runCurrent()
            createDraft(viewModel)
            assertTrue(viewModel.state.value.createConfirm!!.photoUris.isEmpty())

            viewModel.sendIntent(HomeUiIntent.PickPhotosForCreate)
            viewModel.sendIntent(HomeUiIntent.ResolvePhotoAccess(granted = true))
            runCurrent()
            assertTrue(viewModel.state.value.isPhotoSheetVisible)
            viewModel.sendIntent(HomeUiIntent.TogglePhoto(mediaStoreId = 1L))
            viewModel.sendIntent(HomeUiIntent.ConfirmPhotoSelection)
            runCurrent()

            assertEquals(1, viewModel.state.value.createConfirm?.photoUris?.size)
            // 이어진 만들기라 시작·검토 시작을 다시 세지 않는다.
            assertEquals(1, analyticsHelper.logged.count { it is AnalyticsEvent.TimelineCreateStarted })
            assertEquals(1, analyticsHelper.logged.count { it is AnalyticsEvent.TimelineEventReviewStarted })

            viewModel.sendIntent(HomeUiIntent.ConfirmCreateDraft)
            runCurrent()

            assertEquals(
                setOf("calendar", "prepared-photo-1"),
                draftRepository.createdItems.mapTo(mutableSetOf(), SourceItem::rawId),
            )
        }

    @Test
    fun `시트를 고르지 않고 닫아도 확인 다이얼로그로 돌아온다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            sourceRepository.items.value = listOf(todayItem("calendar"))
            photoSource.candidates = listOf(todayPhotoCandidate(1L))
            confirmDialog.answer = ConfirmAnswer.HOLD
            val viewModel = createViewModel()
            runCurrent()
            createDraft(viewModel)

            viewModel.sendIntent(HomeUiIntent.PickPhotosForCreate)
            viewModel.sendIntent(HomeUiIntent.ResolvePhotoAccess(granted = true))
            runCurrent()
            viewModel.sendIntent(HomeUiIntent.DismissPhotoSheet)
            runCurrent()

            assertFalse(viewModel.state.value.isPhotoSheetVisible)
            assertNotNull(viewModel.state.value.createConfirm)
            assertEquals(0, draftRepository.createCount)
        }

    @Test
    fun `사진 없이 계속을 눌러도 확인 다이얼로그로 돌아오고 고른 사진은 비운다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            sourceRepository.items.value = listOf(todayItem("calendar"))
            photoSource.candidates = listOf(todayPhotoCandidate(1L))
            val viewModel = createViewModel()
            runCurrent()
            viewModel.sendIntent(HomeUiIntent.ResolvePhotoAccess(granted = true))
            runCurrent()
            viewModel.sendIntent(HomeUiIntent.TogglePhoto(mediaStoreId = 1L))
            viewModel.sendIntent(HomeUiIntent.ConfirmPhotoSelection)
            runCurrent()
            confirmDialog.answer = ConfirmAnswer.HOLD
            createDraft(viewModel)
            assertEquals(1, viewModel.state.value.createConfirm?.photoUris?.size)

            viewModel.sendIntent(HomeUiIntent.PickPhotosForCreate)
            viewModel.sendIntent(HomeUiIntent.ResolvePhotoAccess(granted = true))
            runCurrent()
            viewModel.sendIntent(HomeUiIntent.ContinueWithoutPhotos)
            runCurrent()

            assertEquals(0, viewModel.state.value.createConfirm?.photoUris?.size)
        }

    @Test
    fun `다이얼로그를 다시 띄워도 상세에서 뺀 항목은 빠진 채로 보낸다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            // 다시 만들 때 옛 제출 목록을 재사용하거나 제외를 걷어 내면 사용자가 뺀 항목이 되살아난다(#431 회귀).
            sourceRepository.items.value = listOf(todayItem("cal-1"), todayItem("cal-2"))
            photoSource.candidates = listOf(todayPhotoCandidate(1L))
            confirmDialog.answer = ConfirmAnswer.HOLD
            val viewModel = createViewModel()
            runCurrent()
            sessionStore.toggleExcluded("cal-2")
            runCurrent()
            createDraft(viewModel)

            viewModel.sendIntent(HomeUiIntent.PickPhotosForCreate)
            viewModel.sendIntent(HomeUiIntent.ResolvePhotoAccess(granted = true))
            runCurrent()
            viewModel.sendIntent(HomeUiIntent.TogglePhoto(mediaStoreId = 1L))
            viewModel.sendIntent(HomeUiIntent.ConfirmPhotoSelection)
            runCurrent()
            val calendar = viewModel.state.value.createConfirm?.counts?.single { it.group == DraftConsentTypeGroup.CALENDAR }
            assertEquals(1, calendar?.count)

            viewModel.sendIntent(HomeUiIntent.ConfirmCreateDraft)
            runCurrent()

            assertEquals(
                setOf("cal-1", "prepared-photo-1"),
                draftRepository.createdItems.mapTo(mutableSetOf(), SourceItem::rawId),
            )
        }

    @Test
    fun `다이얼로그 없이 연 사진 시트는 닫아도 다이얼로그를 띄우지 않는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            sourceRepository.items.value = listOf(todayItem("calendar"))
            photoSource.candidates = listOf(todayPhotoCandidate(1L))
            val viewModel = createViewModel()
            runCurrent()

            viewModel.sendIntent(HomeUiIntent.OpenPhotoSheet)
            viewModel.sendIntent(HomeUiIntent.ResolvePhotoAccess(granted = true))
            runCurrent()
            viewModel.sendIntent(HomeUiIntent.TogglePhoto(mediaStoreId = 1L))
            viewModel.sendIntent(HomeUiIntent.ConfirmPhotoSelection)
            runCurrent()

            assertNull(viewModel.state.value.createConfirm)
            assertTrue(confirmDialog.shown.isEmpty())
        }

    @Test
    fun `선택한 MediaStore 사진만 Room 저장 없이 전송 스냅샷에 합친다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            sourceRepository.items.value =
                listOf(
                    todayItem("calendar"),
                    todayPhotoItem(99L),
                )
            photoSource.candidates = listOf(todayPhotoCandidate(1L), todayPhotoCandidate(2L))
            val viewModel = createViewModel()
            runCurrent()

            viewModel.sendIntent(HomeUiIntent.ResolvePhotoAccess(granted = true))
            runCurrent()
            viewModel.sendIntent(HomeUiIntent.TogglePhoto(mediaStoreId = 2L))
            viewModel.sendIntent(HomeUiIntent.ConfirmPhotoSelection)
            runCurrent()
            createDraft(viewModel)

            val items = draftRepository.createdItems
            assertEquals(
                setOf("calendar", "prepared-photo-2"),
                items.mapTo(mutableSetOf(), SourceItem::rawId),
            )
            assertFalse(items.any { it.sourceKey == "99" })
            assertEquals(listOf(2L), photoSource.collectedRequests.single())
        }

    @Test
    fun `선택 사진이 삭제되면 만들지 않고 재선택을 유도한다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            sourceRepository.items.value = listOf(todayItem("calendar"))
            photoSource.candidates = listOf(todayPhotoCandidate(1L), todayPhotoCandidate(2L))
            val viewModel = createViewModel()
            runCurrent()
            viewModel.sendIntent(HomeUiIntent.ResolvePhotoAccess(granted = true))
            runCurrent()
            viewModel.sendIntent(HomeUiIntent.TogglePhoto(mediaStoreId = 1L))
            viewModel.sendIntent(HomeUiIntent.TogglePhoto(mediaStoreId = 2L))
            runCurrent()
            viewModel.sendIntent(HomeUiIntent.ConfirmPhotoSelection)
            runCurrent()
            photoSource.unavailableIds = setOf(1L)

            // 삭제는 CTA 시점 준비에서 드러난다 — 시트는 이제 고르고 닫히기만 한다.
            createDraft(viewModel)

            assertNull(sessionStore.preparation.value)
            assertTrue(navigationHelper.destinations.isEmpty())
            assertEquals(DraftCreationStatus.FAILED, viewModel.state.value.draftStatus)
            assertTrue(viewModel.state.value.isPhotoSheetVisible)
            assertEquals(setOf(2L), viewModel.state.value.selectedPhotoIds)
            assertEquals(setOf(2L), viewModel.state.value.pendingPhotoIds)
            assertTrue(viewModel.state.value.draftMessage.orEmpty().contains("접근할 수 없어요"))
        }

    @Test
    fun `생성 추적 중 새 데이터만 수신해도 추적 상태를 유지한다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            sourceRepository.items.value = listOf(todayItem("first"))
            draftTaskCoordinator.emitProcessing(LocalDate.now(ZoneId.systemDefault()))
            val viewModel = createViewModel()
            runCurrent()

            sourceRepository.items.value = listOf(todayItem("first"), todayItem("second"))
            runCurrent()

            assertEquals(DraftCreationStatus.PROCESSING, viewModel.state.value.draftStatus)
        }

    @Test
    fun `SUCCESS 초안 보기는 작업을 유지하고 타임라인 화면으로 이동한다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val recordDate = LocalDate.now(ZoneId.systemDefault())
            sourceRepository.items.value = listOf(todayItem("first"))
            val viewModel = createViewModel()
            runCurrent()

            draftTaskCoordinator.emitSuccess(recordDate)
            runCurrent()
            viewModel.sendIntent(HomeUiIntent.ViewDraft)
            runCurrent()

            assertEquals(0, draftTaskCoordinator.discardCount)
            assertEquals(
                listOf<Page>(TimelinePage(recordDate = recordDate, entryPoint = AnalyticsEntryPoint.HOME)),
                navigationHelper.destinations,
            )
        }

    @Test
    fun `추적 작업이 없어도 내용 있는 초안이 있으면 확인하기로 그 날짜를 연다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            // 앱을 다시 켜면 코디네이터의 완료 표시가 없다. 서버 기록만으로 되찾아야 한다.
            val today = LocalDate.now(ZoneId.systemDefault())
            recordRepository.monthlyRecords =
                mapOf(YearMonth.from(today) to listOf(MonthlyDailyRecord(today, DailyRecordStatus.DRAFT, null)))
            recordRepository.dailyRecordByDate = mapOf(today to pastTimeline(dailyRecordId = 1L, date = today))
            val viewModel = createViewModel()
            runCurrent()

            viewModel.sendIntent(HomeUiIntent.RefreshRecordState)
            runCurrent()
            viewModel.sendIntent(HomeUiIntent.ViewDraft)
            runCurrent()

            assertEquals(DraftCreationStatus.IDLE, viewModel.state.value.draftStatus)
            assertEquals(DraftCreationStatus.SUCCESS, viewModel.state.value.timelineButtonStatus)
            assertEquals(
                listOf<Page>(TimelinePage(recordDate = today, entryPoint = AnalyticsEntryPoint.HOME)),
                navigationHelper.destinations,
            )
        }

    @Test
    fun `이벤트가 없는 초안은 만들기로 남는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            // 서버는 생성 요청을 받으면 AI 로 보내기 전에 기록부터 만들고, 실패해도 지우지 않는다.
            val today = LocalDate.now(ZoneId.systemDefault())
            recordRepository.monthlyRecords =
                mapOf(YearMonth.from(today) to listOf(MonthlyDailyRecord(today, DailyRecordStatus.DRAFT, null)))
            recordRepository.dailyRecordByDate =
                mapOf(today to pastTimeline(dailyRecordId = 1L, date = today, events = emptyList()))
            val viewModel = createViewModel()
            runCurrent()

            viewModel.sendIntent(HomeUiIntent.RefreshRecordState)
            runCurrent()

            assertEquals(HomeRecordState.EMPTY_DRAFT, viewModel.state.value.selectedRecord)
            assertEquals(DraftCreationStatus.IDLE, viewModel.state.value.timelineButtonStatus)
        }

    @Test
    fun `생성 중인 날짜는 서버에 초안이 있어도 제작중이고 단건 조회를 하지 않는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val today = LocalDate.now(ZoneId.systemDefault())
            recordRepository.monthlyRecords =
                mapOf(YearMonth.from(today) to listOf(MonthlyDailyRecord(today, DailyRecordStatus.DRAFT, null)))
            draftTaskCoordinator.emitProcessing(today)
            val viewModel = createViewModel()
            runCurrent()

            viewModel.sendIntent(HomeUiIntent.RefreshRecordState)
            runCurrent()

            assertEquals(DraftCreationStatus.PROCESSING, viewModel.state.value.timelineButtonStatus)
            assertEquals(0, recordRepository.dailyRecordCallCount)
        }

    @Test
    fun `작업 정보를 잃어도 내용 있는 초안이 있으면 확인하기다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            // 하루 넘게 꺼져 있다 켜면 끝난 작업이 서버에서 만료돼 추적은 실패로 끝난다. 기록은 멀쩡하다.
            val today = LocalDate.now(ZoneId.systemDefault())
            recordRepository.monthlyRecords =
                mapOf(YearMonth.from(today) to listOf(MonthlyDailyRecord(today, DailyRecordStatus.DRAFT, null)))
            recordRepository.dailyRecordByDate = mapOf(today to pastTimeline(dailyRecordId = 1L, date = today))
            draftTaskCoordinator.emitUnavailable(today)
            val viewModel = createViewModel()
            runCurrent()

            viewModel.sendIntent(HomeUiIntent.RefreshRecordState)
            runCurrent()

            assertEquals(DraftCreationStatus.FAILED, viewModel.state.value.draftStatus)
            assertEquals(DraftCreationStatus.SUCCESS, viewModel.state.value.timelineButtonStatus)
        }

    @Test
    fun `달력의 초안 날짜를 고르면 단건 조회를 기다리지 않고 바로 확인하기가 된다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            // 조회를 기다리면 `만들기` 가 한 박자 머물다 바뀐다. 달력이 받아 둔 기록으로 먼저 바꾼다.
            val draft = LocalDate.now(ZoneId.systemDefault()).minusDays(1)
            val month = YearMonth.from(draft)
            recordRepository.monthlyRecords =
                mapOf(month to listOf(MonthlyDailyRecord(draft, DailyRecordStatus.DRAFT, null)))
            recordRepository.dailyRecordByDate =
                mapOf(draft to pastTimeline(dailyRecordId = 1L, date = draft, events = emptyList()))
            val viewModel = createViewModel()
            runCurrent()
            viewModel.sendIntent(HomeUiIntent.LoadMonthlyRecords(month))
            runCurrent()
            val gate = CompletableDeferred<Unit>()
            recordRepository.dailyRecordGate = gate

            viewModel.selectDate(draft)
            runCurrent()
            assertEquals(DraftCreationStatus.SUCCESS, viewModel.state.value.timelineButtonStatus)

            // 단건 조회가 빈 초안이라고 알려 주면 만들기로 되돌린다.
            gate.complete(Unit)
            runCurrent()
            assertEquals(DraftCreationStatus.IDLE, viewModel.state.value.timelineButtonStatus)
        }

    @Test
    fun `월별 조회를 기다리지 않고 단건 조회 하나로 판정한다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            // 앱을 다시 켠 직후엔 받아 둔 달이 없다. 왕복이 하나여야 버튼이 늦지 않다.
            val today = LocalDate.now(ZoneId.systemDefault())
            recordRepository.dailyRecordByDate =
                mapOf(today to pastTimeline(dailyRecordId = 1L, date = today).copy(status = DailyRecordStatus.SAVED))
            val viewModel = createViewModel()
            runCurrent()

            viewModel.sendIntent(HomeUiIntent.RefreshRecordState)
            runCurrent()

            assertEquals(HomeRecordState.SAVED, viewModel.state.value.selectedRecord)
        }

    @Test
    fun `복원한 작업이 생성 중에서 만료로 끝나면 서버 기록을 다시 판정한다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            // 앱을 다시 켜면 저장된 작업이 생성 중으로 복원되고, 그동안 홈 복귀의 판정은 단건 조회를 건너뛴다.
            // 폴링이 서버에서 이미 만료됐다고 알려 주면 그때 다시 봐야 초안을 되찾는다.
            val today = LocalDate.now(ZoneId.systemDefault())
            recordRepository.monthlyRecords =
                mapOf(YearMonth.from(today) to listOf(MonthlyDailyRecord(today, DailyRecordStatus.DRAFT, null)))
            recordRepository.dailyRecordByDate = mapOf(today to pastTimeline(dailyRecordId = 1L, date = today))
            draftTaskCoordinator.emitProcessing(today)
            val viewModel = createViewModel()
            runCurrent()
            viewModel.sendIntent(HomeUiIntent.RefreshRecordState)
            runCurrent()
            assertEquals(0, recordRepository.dailyRecordCallCount)

            draftTaskCoordinator.emitUnavailable(today)
            runCurrent()

            assertEquals(1, recordRepository.dailyRecordCallCount)
            assertEquals(DraftCreationStatus.SUCCESS, viewModel.state.value.timelineButtonStatus)
        }

    @Test
    fun `SUCCESS 카드 본문에서 날짜 선택을 요청하면 이동하지 않고 모달을 연다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            sourceRepository.items.value = listOf(todayItem("first"))
            val viewModel = createViewModel()
            runCurrent()
            draftTaskCoordinator.emitSuccess(LocalDate.now(ZoneId.systemDefault()))
            runCurrent()

            viewModel.sendIntent(HomeUiIntent.ShowDatePicker)
            runCurrent()

            assertTrue(viewModel.state.value.datePicker != null)
            assertTrue(navigationHelper.destinations.isEmpty())
        }

    @Test
    fun `SUCCESS 후 다른 날짜를 선택하면 해당 날짜의 새 초안 상태로 전환한다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val draftDate = LocalDate.now(ZoneId.systemDefault())
            val otherDate = draftDate.minusDays(1)
            sourceRepository.items.value = listOf(todayItem("first"))
            val viewModel = createViewModel()
            runCurrent()
            draftTaskCoordinator.emitSuccess(draftDate)
            runCurrent()

            viewModel.selectDate(otherDate)
            runCurrent()

            assertEquals(otherDate, viewModel.state.value.selectedDate)
            assertEquals(DraftCreationStatus.IDLE, viewModel.state.value.draftStatus)
            assertTrue(navigationHelper.destinations.isEmpty())
        }

    @Test
    fun `polling 오류에서 다시 시도하면 동의 준비가 아니라 상태 조회를 재개한다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            sourceRepository.items.value = listOf(todayItem("first"))
            draftTaskCoordinator.emitRetryableError(LocalDate.now(ZoneId.systemDefault()))
            val viewModel = createViewModel()
            runCurrent()

            viewModel.sendIntent(HomeUiIntent.RetryDraft)
            runCurrent()

            assertEquals(1, draftTaskCoordinator.retryCount)
            assertTrue(navigationHelper.destinations.isEmpty())
            assertNull(sessionStore.preparation.value)
        }

    @Test
    fun `과거 날짜 활성 작업이 있으면 홈 재진입 시 해당 날짜와 처리 상태를 복원한다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val activeDate = LocalDate.now(ZoneId.systemDefault()).minusDays(12)
            draftTaskCoordinator.emitProcessing(activeDate)

            val viewModel = createViewModel()
            runCurrent()

            assertEquals(activeDate, viewModel.state.value.selectedDate)
            assertEquals(DraftCreationStatus.PROCESSING, viewModel.state.value.draftStatus)
        }

    @Test
    fun `사용자가 다른 날짜를 선택한 뒤 기존 작업이 재개돼도 선택 날짜를 되돌리지 않는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val activeDate = LocalDate.now(ZoneId.systemDefault())
            val selectedDate = activeDate.minusDays(1)
            sourceRepository.items.value = listOf(todayItem("first"))
            draftTaskCoordinator.emitRetryableError(activeDate)
            val viewModel = createViewModel()
            runCurrent()

            viewModel.selectDate(selectedDate)
            runCurrent()
            draftTaskCoordinator.emitProcessing(activeDate)
            runCurrent()

            assertEquals(selectedDate, viewModel.state.value.selectedDate)
            assertEquals(DraftCreationStatus.IDLE, viewModel.state.value.draftStatus)
        }

    // --- 날짜 피커 세션 · 기록 범위 ---

    @Test
    fun `시트 확인은 피커에서 고른 날짜와 범위를 곧바로 확정하고 시트만 닫는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            // 피커의 확인을 한 번 더 누르게 하면, 피커를 바깥 탭으로 닫는 순간 고른 범위가 말없이 버려진다.
            val today = LocalDate.now(ZoneId.systemDefault())
            val viewModel = createViewModel()
            runCurrent()
            viewModel.sendIntent(HomeUiIntent.ShowDatePicker)
            viewModel.sendIntent(HomeUiIntent.PickDate(today.minusDays(2)))
            viewModel.sendIntent(HomeUiIntent.ShowTimePicker(HomeTimeField.START))
            viewModel.sendIntent(HomeUiIntent.ChangeSheetTime(HomeTimeField.START, today.minusDays(2), LocalTime.of(9, 0)))

            viewModel.sendIntent(HomeUiIntent.ConfirmTimeSheet)
            runCurrent()

            val state = viewModel.state.value
            assertNull(state.timeSheet)
            // 피커는 확정한 값으로 열어 둔다.
            assertEquals(today.minusDays(2), state.datePicker?.date)
            assertEquals(LocalTime.of(9, 0), state.datePicker?.startTime)
            assertEquals(today.minusDays(2), state.selectedDate)
            assertEquals(LocalTime.of(9, 0), state.startTime)
        }

    @Test
    fun `시트에서 확정한 뒤 피커를 취소해도 되돌리지 않는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val today = LocalDate.now(ZoneId.systemDefault())
            val viewModel = createViewModel()
            runCurrent()
            viewModel.openTimeSheet(HomeTimeField.START)
            viewModel.sendIntent(HomeUiIntent.ChangeSheetTime(HomeTimeField.START, today, LocalTime.of(9, 0)))
            viewModel.sendIntent(HomeUiIntent.ConfirmTimeSheet)
            runCurrent()

            viewModel.sendIntent(HomeUiIntent.DismissDatePicker)
            runCurrent()

            assertNull(viewModel.state.value.datePicker)
            assertEquals(LocalTime.of(9, 0), viewModel.state.value.startTime)
        }

    @Test
    fun `이 날만 바꿔 둔 날의 범위를 시트에서 고치면 다시 열어도 고친 범위다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            // 실기기 제보: 05:45 로 둔 날을 06:00 으로 고쳤는데 다시 열면 05:45 가 나왔다.
            val today = LocalDate.now(ZoneId.systemDefault())
            val viewModel = createViewModel()
            runCurrent()
            viewModel.selectStartTime(LocalTime.of(5, 45))
            runCurrent()

            viewModel.openTimeSheet(HomeTimeField.START)
            viewModel.sendIntent(HomeUiIntent.ChangeSheetTime(HomeTimeField.START, today, LocalTime.of(6, 0)))
            viewModel.sendIntent(HomeUiIntent.ConfirmTimeSheet)
            runCurrent()
            viewModel.sendIntent(HomeUiIntent.ShowDatePicker)
            runCurrent()

            assertEquals(LocalTime.of(6, 0), viewModel.state.value.datePicker?.startTime)
        }

    @Test
    fun `시트를 확인 없이 닫고 피커를 취소하면 날짜와 범위가 모두 그대로이고 기록 창도 다시 읽지 않는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val today = LocalDate.now(ZoneId.systemDefault())
            val viewModel = createViewModel()
            runCurrent()
            viewModel.sendIntent(HomeUiIntent.RefreshPhotos(hasAccess = true))
            runCurrent()
            val before = viewModel.state.value.selectedDate
            assertTrue(viewModel.state.value.hasLoadedPhotoCandidates)

            viewModel.openTimeSheet(HomeTimeField.START)
            viewModel.sendIntent(HomeUiIntent.ChangeSheetTime(HomeTimeField.START, today, LocalTime.of(9, 0)))
            viewModel.sendIntent(HomeUiIntent.DismissTimePicker)
            viewModel.sendIntent(HomeUiIntent.PickDate(today.minusDays(2)))
            runCurrent()
            viewModel.sendIntent(HomeUiIntent.DismissDatePicker)
            runCurrent()

            val state = viewModel.state.value
            assertNull(state.datePicker)
            assertNull(state.timeSheet)
            assertEquals(before, state.selectedDate)
            assertEquals(LocalTime.of(6, 0), state.startTime)
            // 기록 창이 바뀌지 않았으니 사진 후보를 다시 받으러 가지 않는다.
            assertTrue(state.hasLoadedPhotoCandidates)
        }

    @Test
    fun `날짜와 범위를 함께 바꾸면 한 번에 확정한다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val today = LocalDate.now(ZoneId.systemDefault())
            val viewModel = createViewModel()
            runCurrent()

            viewModel.sendIntent(HomeUiIntent.ShowDatePicker)
            viewModel.sendIntent(HomeUiIntent.PickDate(today.minusDays(2)))
            viewModel.sendIntent(HomeUiIntent.ShowTimePicker(HomeTimeField.START))
            viewModel.sendIntent(HomeUiIntent.ChangeSheetTime(HomeTimeField.START, today.minusDays(2), LocalTime.of(9, 0)))
            viewModel.sendIntent(HomeUiIntent.ConfirmTimeSheet)
            runCurrent()
            viewModel.sendIntent(HomeUiIntent.ConfirmDatePicker)
            runCurrent()

            val state = viewModel.state.value
            assertEquals(today.minusDays(2), state.selectedDate)
            assertEquals(LocalTime.of(9, 0), state.startTime)
        }

    @Test
    fun `이 날만 바꾼 범위는 다른 날짜를 고르면 기본값으로 돌아간다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            // `이 날만` 으로 바꾼 범위는 그 날짜에만 쓴 것이다.
            val today = LocalDate.now(ZoneId.systemDefault())
            val viewModel = createViewModel()
            runCurrent()
            viewModel.openTimeSheet(HomeTimeField.START)
            viewModel.sendIntent(HomeUiIntent.ChangeSheetTime(HomeTimeField.START, today, LocalTime.of(9, 0)))
            viewModel.sendIntent(HomeUiIntent.ChangeSheetTime(HomeTimeField.END, today.plusDays(1), LocalTime.of(3, 0)))
            viewModel.sendIntent(HomeUiIntent.ConfirmTimeSheet)
            viewModel.sendIntent(HomeUiIntent.ConfirmDatePicker)
            runCurrent()
            assertEquals(LocalTime.of(9, 0), viewModel.state.value.startTime)

            viewModel.sendIntent(HomeUiIntent.ShowDatePicker)
            viewModel.sendIntent(HomeUiIntent.PickDate(today.minusDays(2)))
            runCurrent()
            assertEquals(DefaultRecordRange.INITIAL, viewModel.state.value.datePicker?.range)

            viewModel.sendIntent(HomeUiIntent.ConfirmDatePicker)
            runCurrent()

            val state = viewModel.state.value
            assertEquals(today.minusDays(2), state.selectedDate)
            assertEquals(DefaultRecordRange.INITIAL, state.recordRange)
            assertEquals(0, defaultRangeRepository.saveCount)
        }

    @Test
    fun `피커에서 지금 날짜로 되돌아오면 지금 범위를 다시 보여 준다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val today = LocalDate.now(ZoneId.systemDefault())
            val viewModel = createViewModel()
            runCurrent()
            viewModel.selectStartTime(LocalTime.of(9, 0))
            runCurrent()
            val current = viewModel.state.value.selectedDate

            viewModel.sendIntent(HomeUiIntent.ShowDatePicker)
            viewModel.sendIntent(HomeUiIntent.PickDate(today.minusDays(2)))
            viewModel.sendIntent(HomeUiIntent.PickDate(current))
            runCurrent()

            assertEquals(LocalTime.of(9, 0), viewModel.state.value.datePicker?.startTime)
        }

    @Test
    fun `저장된 기본값으로 돌아가는 범위는 기기에 저장한 값이다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val today = LocalDate.now(ZoneId.systemDefault())
            val saved = DefaultRecordRange(LocalTime.of(7, 0), endsNextDay = true, endTime = LocalTime.of(2, 0))
            defaultRangeRepository.saved.value = saved
            val viewModel = createViewModel()
            runCurrent()
            viewModel.selectStartTime(LocalTime.of(10, 0))
            runCurrent()

            viewModel.selectDate(today.minusDays(2))
            runCurrent()

            assertEquals(saved, viewModel.state.value.recordRange)
        }

    @Test
    fun `시트를 닫으면 고르던 값만 버리고 피커 세션은 남는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val today = LocalDate.now(ZoneId.systemDefault())
            val viewModel = createViewModel()
            runCurrent()

            viewModel.openTimeSheet(HomeTimeField.START)
            viewModel.sendIntent(HomeUiIntent.PickDate(today.minusDays(1)))
            viewModel.sendIntent(HomeUiIntent.ChangeSheetTime(HomeTimeField.START, today, LocalTime.of(9, 0)))
            viewModel.sendIntent(HomeUiIntent.DismissTimePicker)
            runCurrent()

            val session = viewModel.state.value.datePicker
            assertNull(viewModel.state.value.timeSheet)
            // 뒤로가기 한 번이 피커까지 닫으면 고른 날짜가 함께 사라진다.
            assertNotNull(session)
            assertEquals(today.minusDays(1), session?.date)
            assertEquals(LocalTime.of(6, 0), session?.startTime)
            assertEquals(LocalTime.of(6, 0), viewModel.state.value.startTime)
        }

    @Test
    fun `피커를 취소하면 열린 시트까지 함께 닫는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createViewModel()
            runCurrent()

            viewModel.openTimeSheet(HomeTimeField.END)
            viewModel.sendIntent(HomeUiIntent.DismissDatePicker)
            runCurrent()

            assertNull(viewModel.state.value.datePicker)
            assertNull(viewModel.state.value.timeSheet)
        }

    @Test
    fun `종료 날짜 롤러가 당일과 익일을 겸한다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val today = LocalDate.now(ZoneId.systemDefault())
            val viewModel = createViewModel()
            runCurrent()

            viewModel.openTimeSheet(HomeTimeField.END)
            viewModel.sendIntent(HomeUiIntent.ChangeSheetTime(HomeTimeField.END, today, LocalTime.of(23, 0)))
            viewModel.sendIntent(HomeUiIntent.ConfirmTimeSheet)
            viewModel.sendIntent(HomeUiIntent.ConfirmDatePicker)
            runCurrent()

            assertEquals(DraftEndDay.SAME_DAY, viewModel.state.value.endDay)
            assertEquals(LocalTime.of(23, 0), viewModel.state.value.endTime)
            assertNotNull(viewModel.state.value.recordDateWindow(ZoneId.systemDefault()))

            viewModel.openTimeSheet(HomeTimeField.END)
            viewModel.sendIntent(HomeUiIntent.ChangeSheetTime(HomeTimeField.END, today.plusDays(1), LocalTime.of(2, 0)))
            viewModel.sendIntent(HomeUiIntent.ConfirmTimeSheet)
            viewModel.sendIntent(HomeUiIntent.ConfirmDatePicker)
            runCurrent()

            assertEquals(DraftEndDay.NEXT_DAY, viewModel.state.value.endDay)
            assertEquals(LocalTime.of(2, 0), viewModel.state.value.endTime)
        }

    @Test
    fun `시작을 늦추면 종료가 최소 6시간 뒤로 따라 밀린다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val today = LocalDate.now(ZoneId.systemDefault())
            val viewModel = createViewModel()
            runCurrent()

            viewModel.openTimeSheet(HomeTimeField.START)
            viewModel.sendIntent(HomeUiIntent.ChangeSheetTime(HomeTimeField.END, today.plusDays(1), LocalTime.of(0, 0)))
            viewModel.sendIntent(HomeUiIntent.ChangeSheetTime(HomeTimeField.START, today, LocalTime.of(23, 55)))
            runCurrent()

            // 고른 종료(익일 00:00)는 최소 길이를 못 채우므로 하한인 익일 05:55 로 붙는다.
            val sheet = viewModel.state.value.timeSheet
            assertEquals(DraftEndDay.NEXT_DAY, sheet?.endDay)
            assertEquals(LocalTime.of(5, 55), sheet?.endTime)
            assertEquals(true, sheet?.isConfirmEnabled)
        }

    @Test
    fun `6시간을 못 채우는 조합은 확인해도 반영되지 않는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val today = LocalDate.now(ZoneId.systemDefault())
            val viewModel = createViewModel()
            runCurrent()
            viewModel.selectStartTime(LocalTime.of(9, 0))
            runCurrent()

            viewModel.openTimeSheet(HomeTimeField.END)
            viewModel.sendIntent(HomeUiIntent.ChangeSheetTime(HomeTimeField.END, today, LocalTime.of(14, 0)))
            viewModel.sendIntent(HomeUiIntent.ConfirmTimeSheet)
            runCurrent()

            // 확인이 막히므로 시트는 열린 채 남고 세션·기록 범위도 그대로다.
            assertEquals(false, viewModel.state.value.timeSheet?.isConfirmEnabled)
            assertEquals(LocalTime.of(6, 0), viewModel.state.value.datePicker?.endTime)
            assertEquals(DraftEndDay.NEXT_DAY, viewModel.state.value.endDay)
            assertEquals(LocalTime.of(6, 0), viewModel.state.value.endTime)
        }

    @Test
    fun `기록이 있는 날도 범위는 필터라 바꿔 확정할 수 있고 CTA 는 그 기록을 연다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            // 범위는 카드가 보여 줄 데이터를 거르는 필터다. 기록이 있는 날의 CTA 는 기록을 열 뿐이라 막을 이유가 없다.
            val today = LocalDate.now(ZoneId.systemDefault())
            val saved = today.minusDays(1)
            recordRepository.dailyRecordByDate =
                mapOf(saved to pastTimeline(dailyRecordId = 1L, date = saved).copy(status = DailyRecordStatus.SAVED))
            val viewModel = createViewModel()
            runCurrent()
            viewModel.selectDate(saved)
            runCurrent()
            assertEquals(DraftCreationStatus.SUCCESS, viewModel.state.value.timelineButtonStatus)

            viewModel.openTimeSheet(HomeTimeField.START)
            viewModel.sendIntent(HomeUiIntent.ChangeSheetTime(HomeTimeField.START, saved, LocalTime.of(9, 0)))
            viewModel.sendIntent(HomeUiIntent.ConfirmTimeSheet)
            viewModel.sendIntent(HomeUiIntent.ConfirmDatePicker)
            runCurrent()

            val state = viewModel.state.value
            assertEquals(saved, state.selectedDate)
            assertEquals(LocalTime.of(9, 0), state.startTime)
            assertEquals(DraftCreationStatus.SUCCESS, state.timelineButtonStatus)
        }

    @Test
    fun `날짜도 범위도 그대로 확인하면 피커만 닫고 기록 창을 다시 읽지 않는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createViewModel()
            runCurrent()
            viewModel.sendIntent(HomeUiIntent.RefreshPhotos(hasAccess = true))
            runCurrent()

            viewModel.sendIntent(HomeUiIntent.ShowDatePicker)
            viewModel.sendIntent(HomeUiIntent.ConfirmDatePicker)
            runCurrent()

            assertNull(viewModel.state.value.datePicker)
            assertTrue(viewModel.state.value.hasLoadedPhotoCandidates)
        }

    // --- 기본 기록 범위 ---

    @Test
    fun `저장한 기본값이 없으면 06시부터 익일 06시로 시작한다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val zone = ZoneId.systemDefault()
            val viewModel = createViewModel()
            runCurrent()

            val state = viewModel.state.value
            assertEquals(LocalTime.of(6, 0), state.startTime)
            assertEquals(DraftEndDay.NEXT_DAY, state.endDay)
            assertEquals(LocalTime.of(6, 0), state.endTime)
            val window = state.recordDateWindow(zone)
            assertEquals(state.selectedDate.atTime(6, 0).atZone(zone).toInstant(), window?.start)
            assertEquals(state.selectedDate.plusDays(1).atTime(6, 0).atZone(zone).toInstant(), window?.end)
        }

    @Test
    fun `저장한 기본값이 있으면 그 범위로 시작하고 그 창으로 사진을 찾는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val zone = ZoneId.systemDefault()
            defaultRangeRepository.saved.value = DefaultRecordRange(LocalTime.of(9, 0), endsNextDay = true, endTime = LocalTime.of(3, 0))
            val viewModel = createViewModel()
            runCurrent()
            viewModel.sendIntent(HomeUiIntent.RefreshPhotos(hasAccess = true))
            runCurrent()

            val state = viewModel.state.value
            assertEquals(LocalTime.of(9, 0), state.startTime)
            assertEquals(DraftEndDay.NEXT_DAY, state.endDay)
            assertEquals(LocalTime.of(3, 0), state.endTime)
            assertEquals(state.selectedDate.atTime(9, 0).atZone(zone).toInstant(), photoSource.requestedWindows.last().start)
        }

    @Test
    fun `제약에 맞지 않는 저장값은 처음 값으로 대신한다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            // 정책이 바뀌면 예전에 저장한 값이 최소 길이를 못 채울 수 있다. 그대로 얹으면 만들기가 막힌다.
            defaultRangeRepository.saved.value = DefaultRecordRange(LocalTime.of(9, 0), endsNextDay = false, endTime = LocalTime.of(10, 0))
            val viewModel = createViewModel()
            runCurrent()

            val state = viewModel.state.value
            assertEquals(LocalTime.of(6, 0), state.startTime)
            assertEquals(LocalTime.of(6, 0), state.endTime)
            assertEquals(DefaultRecordRange.INITIAL, state.defaultRange)
        }

    @Test
    fun `이미 범위를 확정했으면 늦게 읽힌 기본값이 덮지 않는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val gate = CompletableDeferred<Unit>()
            defaultRangeRepository.readGate = gate
            defaultRangeRepository.saved.value = DefaultRecordRange(LocalTime.of(9, 0), endsNextDay = true, endTime = LocalTime.of(3, 0))
            val viewModel = createViewModel()
            runCurrent()
            viewModel.selectStartTime(LocalTime.of(7, 0))
            runCurrent()

            gate.complete(Unit)
            runCurrent()

            assertEquals(LocalTime.of(7, 0), viewModel.state.value.startTime)
        }

    @Test
    fun `보이던 범위를 그대로 확정해도 늦게 읽힌 기본값이 덮지 않는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            // 바뀐 게 없다고 확정이 아닌 것은 아니다. 사용자는 보이는 06:00 을 골랐다.
            val gate = CompletableDeferred<Unit>()
            defaultRangeRepository.readGate = gate
            defaultRangeRepository.saved.value = DefaultRecordRange(LocalTime.of(9, 0), endsNextDay = true, endTime = LocalTime.of(3, 0))
            val viewModel = createViewModel()
            runCurrent()
            viewModel.selectStartTime(LocalTime.of(6, 0))
            runCurrent()

            gate.complete(Unit)
            runCurrent()

            assertEquals(LocalTime.of(6, 0), viewModel.state.value.startTime)
            assertEquals(LocalTime.of(6, 0), viewModel.state.value.endTime)
        }

    @Test
    fun `시트에서 항상 이 시간으로를 누르면 곧바로 확정·저장하고 피커의 다른 날짜도 그 범위로 시작한다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val today = LocalDate.now(ZoneId.systemDefault())
            val viewModel = createViewModel()
            runCurrent()
            viewModel.openTimeSheet(HomeTimeField.START)
            viewModel.sendIntent(HomeUiIntent.ChangeSheetTime(HomeTimeField.START, today, LocalTime.of(5, 0)))

            viewModel.sendIntent(HomeUiIntent.SaveSheetRangeAsDefault)
            runCurrent()

            assertNull(viewModel.state.value.timeSheet)
            assertEquals(LocalTime.of(5, 0), viewModel.state.value.startTime)
            assertEquals(LocalTime.of(5, 0), defaultRangeRepository.saved.value.startTime)
            assertEquals(LocalTime.of(5, 0), viewModel.state.value.defaultRange.startTime)

            // 피커는 열려 있다. 거기서 다른 날짜를 골라도 새 기본값이다.
            viewModel.sendIntent(HomeUiIntent.PickDate(today.minusDays(2)))
            runCurrent()
            assertEquals(LocalTime.of(5, 0), viewModel.state.value.datePicker?.startTime)

            val next = createViewModel()
            runCurrent()
            assertEquals(LocalTime.of(5, 0), next.state.value.startTime)
        }

    @Test
    fun `이 날만은 기본값을 저장하지 않는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val today = LocalDate.now(ZoneId.systemDefault())
            val viewModel = createViewModel()
            runCurrent()
            viewModel.openTimeSheet(HomeTimeField.START)
            viewModel.sendIntent(HomeUiIntent.ChangeSheetTime(HomeTimeField.START, today, LocalTime.of(5, 0)))
            viewModel.sendIntent(HomeUiIntent.ConfirmTimeSheet)
            viewModel.sendIntent(HomeUiIntent.ConfirmDatePicker)
            runCurrent()

            assertEquals(LocalTime.of(5, 0), viewModel.state.value.startTime)
            assertEquals(0, defaultRangeRepository.saveCount)
            assertEquals(DefaultRecordRange.INITIAL, viewModel.state.value.defaultRange)
        }

    @Test
    fun `항상 이 시간으로 저장에 실패해도 범위는 쓰고 실패를 알린다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            defaultRangeRepository.saveFailure = IOException("disk full")
            val today = LocalDate.now(ZoneId.systemDefault())
            val viewModel = createViewModel()
            val effect = async { viewModel.sideEffect.first() }
            runCurrent()
            viewModel.openTimeSheet(HomeTimeField.START)
            viewModel.sendIntent(HomeUiIntent.ChangeSheetTime(HomeTimeField.START, today, LocalTime.of(5, 0)))
            viewModel.sendIntent(HomeUiIntent.SaveSheetRangeAsDefault)
            runCurrent()

            assertEquals(LocalTime.of(5, 0), viewModel.state.value.startTime)
            assertEquals(DefaultRecordRange.INITIAL, viewModel.state.value.defaultRange)
            assertTrue(effect.await() is HomeUiSideEffect.ShowSnackbar)
        }

    @Test
    fun `확정할 수 없는 범위는 항상 이 시간으로도 저장하지 않는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val today = LocalDate.now(ZoneId.systemDefault())
            val viewModel = createViewModel()
            runCurrent()
            viewModel.selectStartTime(LocalTime.of(9, 0))
            runCurrent()
            viewModel.openTimeSheet(HomeTimeField.END)
            viewModel.sendIntent(HomeUiIntent.ChangeSheetTime(HomeTimeField.END, today, LocalTime.of(14, 0)))
            viewModel.sendIntent(HomeUiIntent.SaveSheetRangeAsDefault)
            runCurrent()

            assertNotNull(viewModel.state.value.timeSheet)
            assertEquals(0, defaultRangeRepository.saveCount)
        }

    /** 피커로 날짜만 고르고 확정한다. 범위를 건드리지 않아 판정을 기다리지 않는다. */
    private fun HomeViewModel.selectDate(date: LocalDate) {
        sendIntent(HomeUiIntent.ShowDatePicker)
        sendIntent(HomeUiIntent.PickDate(date))
        sendIntent(HomeUiIntent.ConfirmDatePicker)
    }

    /** 헤더 범위 칩이 없어졌으므로 시트는 날짜 피커의 범위 칩에서만 열린다. */
    private fun HomeViewModel.openTimeSheet(field: HomeTimeField) {
        sendIntent(HomeUiIntent.ShowDatePicker)
        sendIntent(HomeUiIntent.ShowTimePicker(field))
    }

    /** 시각 시트를 열어 시작 시각만 바꾸고 피커까지 확정하는 흐름. */
    private fun HomeViewModel.selectStartTime(time: LocalTime) {
        openTimeSheet(HomeTimeField.START)
        sendIntent(HomeUiIntent.ChangeSheetTime(HomeTimeField.START, LocalDate.now(ZoneId.systemDefault()), time))
        sendIntent(HomeUiIntent.ConfirmTimeSheet)
        sendIntent(HomeUiIntent.ConfirmDatePicker)
    }

    // --- 자동 수집 연동 ---

    @Test
    fun `날짜를 확정하면 최종 생성 전에 미리 수집한다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createViewModel()
            runCurrent()
            val before = autoCollectionCoordinator.refreshCount

            // 고정 날짜를 쓰면 시간이 지나 보존 기간 밖으로 밀려나 선택 자체가 막힌다.
            viewModel.selectDate(LocalDate.now(ZoneId.systemDefault()).minusDays(2))
            runCurrent()

            assertTrue(autoCollectionCoordinator.refreshCount > before)
        }

    @Test
    fun `기본 날짜로 사진 선택을 열어도 미리 수집한다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            // 오늘을 그대로 쓰면 날짜 확정을 거치지 않아 선행 수집 기회가 없다. 사진을 고르는
            // 동안 수집이 돌아야 확인 화면에서 기다리는 시간이 짧다.
            val viewModel = createViewModel()
            runCurrent()
            val before = autoCollectionCoordinator.refreshCount

            viewModel.sendIntent(HomeUiIntent.OpenPhotoSheet)
            runCurrent()

            assertTrue(autoCollectionCoordinator.refreshCount > before)
        }

    @Test
    fun `저장 데이터가 없어도 자동 수집 기회를 갖기 전에 생성을 끊지 않는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createViewModel()
            runCurrent()
            val before = autoCollectionCoordinator.refreshCount

            createDraft(viewModel)

            assertTrue(autoCollectionCoordinator.refreshCount > before)
        }

    @Test
    fun `일정은 저장소가 아니라 캘린더에서 읽어 카드와 제출에 함께 싣는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            calendarSource.events = listOf(todayCalendarEvent("cal-1"))
            val viewModel = createViewModel()
            runCurrent()

            assertEquals(1, viewModel.state.value.summary.calendar.candidate)

            createDraft(viewModel)

            assertEquals(listOf("cal-1"), draftRepository.createdItems.map(SourceItem::rawId))
        }

    @Test
    fun `아직 시작하지 않은 오늘 일정도 기록 창 안이면 카드와 제출에 싣는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            // 시계는 12:00 이고 일정은 20:00 에 시작한다.
            calendarSource.events = listOf(todayCalendarEvent("cal-evening", hour = 20))
            val viewModel = createViewModel()
            runCurrent()

            assertEquals(1, viewModel.state.value.summary.calendar.candidate)

            createDraft(viewModel)

            assertEquals(listOf("cal-evening"), draftRepository.createdItems.map(SourceItem::rawId))
        }

    @Test
    fun `종일 일정은 그 날짜 기록에만 싣고 내일 종일 일정은 창과 겹쳐도 뺀다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            // 기본 창은 오늘 06:00 ~ 내일 06:00 이라 내일 종일 일정(내일 00:00 ~)과 겹친다.
            val today = LocalDate.now(ZoneId.systemDefault())
            calendarSource.events =
                listOf(
                    calendarAllDayEvent("all-day-today", today),
                    calendarAllDayEvent("all-day-tomorrow", today.plusDays(1)),
                )
            val viewModel = createViewModel()
            runCurrent()

            assertEquals(1, viewModel.state.value.summary.calendar.candidate)

            createDraft(viewModel)

            assertEquals(listOf("all-day-today"), draftRepository.createdItems.map(SourceItem::rawId))
        }

    @Test
    fun `캘린더에서 일정을 지우면 다시 읽어 카드에서 뺀다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            calendarSource.events = listOf(todayCalendarEvent("cal-1"))
            val viewModel = createViewModel()
            runCurrent()
            assertEquals(1, viewModel.state.value.summary.calendar.candidate)

            calendarSource.events = emptyList()
            calendarSource.changes.emit(Unit)
            runCurrent()

            assertEquals(0, viewModel.state.value.summary.calendar.candidate)
        }

    @Test
    fun `캘린더 권한이 바뀌면 관찰 신호가 없어도 다시 읽는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createViewModel()
            runCurrent()
            val before = calendarSource.requestedWindows.size

            // 권한을 끄면 provider 가 빈 목록을 준다. 끄는 것은 캘린더 내용 변화가 아니라 신호가 오지 않는다.
            calendarSource.events = listOf(todayCalendarEvent("cal-1"))
            viewModel.sendIntent(
                HomeUiIntent.RefreshSourcePermissions(
                    photo = DataSourceStatus.DENIED,
                    calendar = DataSourceStatus.GRANTED,
                    location = DataSourceStatus.DENIED,
                    notification = DataSourceStatus.DENIED,
                ),
            )
            runCurrent()

            assertTrue(calendarSource.requestedWindows.size > before)
            assertEquals(1, viewModel.state.value.summary.calendar.candidate)
        }

    @Test
    fun `일정 조회에 실패하면 알리되 카드가 마지막으로 읽은 일정으로 생성을 이어 간다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            sourceRepository.items.value = listOf(todayStay("stay-1"))
            calendarSource.events = listOf(todayCalendarEvent("cal-1"))
            val viewModel = createViewModel()
            val effects = mutableListOf<HomeUiSideEffect>()
            backgroundScope.launch { viewModel.sideEffect.collect { effects += it } }
            runCurrent()

            calendarSource.failure = IllegalStateException("provider")
            createDraft(viewModel)

            assertEquals(listOf<Page>(DraftLoadingPage), navigationHelper.destinations)
            // 카드에 보이던 일정이 확인창에서 사라지지 않는다.
            assertEquals(setOf("cal-1", "stay-1"), draftRepository.createdItems.map(SourceItem::rawId).toSet())
            assertTrue(effects.contains(HomeUiSideEffect.ShowSnackbar("일부 데이터를 최신 상태로 불러오지 못했어요.")))
        }

    @Test
    fun `날짜를 바꾼 뒤 일정 조회에 실패해도 받아 둔 다른 날짜의 종일 일정은 카드와 제출에 싣지 않는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            // 오늘 종일 일정을 받아 둔 뒤 조회가 실패한다. 어제 기록(어제 06:00 ~ 오늘 06:00)은 오늘 00:00 ~ 06:00 이
            // 겹치지만 종일 일정은 날짜로 넣으므로 빠져야 한다.
            val today = LocalDate.now(ZoneId.systemDefault())
            val yesterdayStay =
                todayStay("stay-yesterday").let {
                    it.copy(startAt = it.startAt.minus(Duration.ofDays(1)), endAt = it.endAt?.minus(Duration.ofDays(1)))
                }
            sourceRepository.items.value = listOf(yesterdayStay)
            calendarSource.events = listOf(calendarAllDayEvent("all-day-today", today))
            val viewModel = createViewModel()
            runCurrent()
            assertEquals(1, viewModel.state.value.summary.calendar.candidate)

            calendarSource.failure = IllegalStateException("provider")
            viewModel.selectDate(today.minusDays(1))
            runCurrent()

            assertEquals(0, viewModel.state.value.summary.calendar.candidate)

            createDraft(viewModel)

            assertEquals(listOf("stay-yesterday"), draftRepository.createdItems.map(SourceItem::rawId))
        }

    @Test
    fun `일정 조회가 한 번 실패해도 사용자가 뺀 일정은 다음 시도에서도 빠진다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            // 실패한 조회로 일정이 빠진 목록을 준비하면 스토어가 제외 집합에서 그 일정을 걷어 내 선택이 풀린다.
            sourceRepository.items.value = listOf(todayStay("stay-1"))
            calendarSource.events = listOf(todayCalendarEvent("cal-excluded"))
            val viewModel = createViewModel()
            runCurrent()
            sessionStore.toggleExcluded("cal-excluded")

            calendarSource.failure = IllegalStateException("provider")
            confirmDialog.answer = ConfirmAnswer.CANCEL
            createDraft(viewModel)

            calendarSource.failure = null
            confirmDialog.answer = ConfirmAnswer.CREATE
            createDraft(viewModel)

            assertEquals(listOf("stay-1"), draftRepository.createdItems.map(SourceItem::rawId))
        }

    @Test
    fun `권한 없이 시작했다가 허용하면 캘린더 변경 관찰을 다시 등록한다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            // 권한 없이 등록하면 provider 가 거부해 관찰이 끝난다. 허용해도 프로세스는 그대로라 다시 등록해야 한다.
            calendarSource.isObservable = false
            val viewModel = createViewModel()
            runCurrent()

            calendarSource.isObservable = true
            calendarSource.events = listOf(todayCalendarEvent("cal-1"))
            viewModel.sendIntent(
                HomeUiIntent.RefreshSourcePermissions(
                    photo = DataSourceStatus.DENIED,
                    calendar = DataSourceStatus.GRANTED,
                    location = DataSourceStatus.DENIED,
                    notification = DataSourceStatus.DENIED,
                ),
            )
            runCurrent()
            assertEquals(1, viewModel.state.value.summary.calendar.candidate)

            // 허용한 뒤의 수정·삭제는 복귀 없이 관찰 신호만으로 반영돼야 한다.
            calendarSource.events = emptyList()
            calendarSource.changes.emit(Unit)
            runCurrent()

            assertEquals(0, viewModel.state.value.summary.calendar.candidate)
        }

    @Test
    fun `최신 확보에 실패하면 알리되 기존 데이터로 생성을 이어 간다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            sourceRepository.items.value = listOf(todayItem("cal-1"))
            autoCollectionCoordinator.result = AutoCollectionResult(timedOut = true)
            val viewModel = createViewModel()
            runCurrent()

            createDraft(viewModel)

            assertEquals(listOf<Page>(DraftLoadingPage), navigationHelper.destinations)
        }

    @Test
    fun `수집 실험실을 열 수 없으면 진입 요청을 무시한다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            isCollectionLabAccessible = false
            val viewModel = createViewModel()
            runCurrent()

            viewModel.sendIntent(HomeUiIntent.NavigateToCollection)
            runCurrent()

            assertTrue(navigationHelper.destinations.isEmpty())
        }

    @Test
    fun `건강 상세를 열 수 없으면 진입 요청을 무시한다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            isCollectionLabAccessible = false
            val viewModel = createViewModel()
            runCurrent()

            viewModel.sendIntent(HomeUiIntent.OpenHealthDetail)
            runCurrent()

            assertTrue(navigationHelper.destinations.isEmpty())
        }

    @Test
    fun `보지 않았으면 사진을 많이 찍은 날을 추천하는 시트를 띄운다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            tutorialRepository.seen.value = false
            val today = LocalDate.now(ZoneId.systemDefault())
            photoSource.captured = capturedPhotosOn(today.minusDays(3), count = 2) + capturedPhotosOn(today.minusDays(5), count = 4)
            val viewModel = createViewModel()
            runCurrent()

            val recommendation = viewModel.state.value.dateRecommendation
            assertNotNull(recommendation)
            assertEquals(listOf(today.minusDays(5), today.minusDays(3)), recommendation!!.dates.map { it.date })
            assertTrue(homeOverlayTurn.isTutorialActive.value)
        }

    @Test
    fun `지금 날짜에 저장한 기록이 있어도 추천 시트를 띄운다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val today = LocalDate.now(ZoneId.systemDefault())
            recordRepository.monthlyRecords =
                mapOf(YearMonth.from(today) to listOf(MonthlyDailyRecord(today, DailyRecordStatus.SAVED, null)))
            recordRepository.dailyRecordByDate =
                mapOf(today to pastTimeline(dailyRecordId = 1L, date = today).copy(status = DailyRecordStatus.SAVED))
            photoSource.captured = capturedPhotosOn(today.minusDays(2), count = 1)
            val viewModel = createViewModel()
            viewModel.sendIntent(HomeUiIntent.RefreshRecordState)
            runCurrent()
            assertEquals(DraftCreationStatus.SUCCESS, viewModel.state.value.timelineButtonStatus)

            tutorialRepository.seen.value = false
            runCurrent()

            assertEquals(listOf(today.minusDays(2)), viewModel.state.value.dateRecommendation?.dates?.map { it.date })
        }

    @Test
    fun `이미 봤으면 추천 시트를 띄우지 않는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            photoSource.captured = capturedPhotosOn(LocalDate.now(ZoneId.systemDefault()).minusDays(1), count = 1)
            val viewModel = createViewModel()
            runCurrent()

            assertNull(viewModel.state.value.dateRecommendation)
            assertFalse(homeOverlayTurn.isTutorialActive.value)
        }

    @Test
    fun `찍은 사진이 없어도 직접 고르기를 할 수 있게 빈 추천 시트를 띄운다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            tutorialRepository.seen.value = false
            val viewModel = createViewModel()
            runCurrent()

            assertEquals(emptyList<Any>(), viewModel.state.value.dateRecommendation?.dates)
        }

    @Test
    fun `처리하지 않은 팝업 공지가 있으면 공지를 마칠 때까지 추천 시트를 미룬다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            tutorialRepository.seen.value = false
            homeOverlayTurn.setPendingNotices(true)
            val viewModel = createViewModel()
            runCurrent()
            assertNull(viewModel.state.value.dateRecommendation)

            homeOverlayTurn.setPendingNotices(false)
            runCurrent()

            assertNotNull(viewModel.state.value.dateRecommendation)
        }

    @Test
    fun `앱 시작 스플래시가 덮고 있으면 사라질 때까지 추천 시트를 미룬다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            tutorialRepository.seen.value = false
            homeOverlayTurn.setSplashVisible(true)
            val viewModel = createViewModel()
            runCurrent()
            assertNull(viewModel.state.value.dateRecommendation)

            homeOverlayTurn.setSplashVisible(false)
            runCurrent()

            assertNotNull(viewModel.state.value.dateRecommendation)
        }

    @Test
    fun `이미 기록이 있는 날은 추천하지 않는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            tutorialRepository.seen.value = false
            val today = LocalDate.now(ZoneId.systemDefault())
            val recorded = today.minusDays(2)
            photoSource.captured = capturedPhotosOn(recorded, count = 5) + capturedPhotosOn(today.minusDays(4), count = 1)
            recordRepository.monthlyRecords =
                mapOf(YearMonth.from(recorded) to listOf(MonthlyDailyRecord(recorded, DailyRecordStatus.SAVED, null)))
            val viewModel = createViewModel()
            runCurrent()

            assertEquals(listOf(today.minusDays(4)), viewModel.state.value.dateRecommendation?.dates?.map { it.date })
        }

    @Test
    fun `추천한 날을 고르면 그 날과 기본 범위로 홈을 옮기고 코치마크를 시작한다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            tutorialRepository.seen.value = false
            val today = LocalDate.now(ZoneId.systemDefault())
            val picked = today.minusDays(3)
            photoSource.captured = capturedPhotosOn(picked, count = 2)
            val viewModel = createViewModel()
            runCurrent()

            viewModel.sendIntent(HomeUiIntent.PickRecommendedDate(picked, AnalyticsTutorialPickMethod.CARD))
            runCurrent()

            val state = viewModel.state.value
            assertNull(state.dateRecommendation)
            assertEquals(picked, state.selectedDate)
            assertEquals(DefaultRecordRange.INITIAL, state.recordRange)
            assertEquals(HomeCoachmarkStep.entries.first(), state.homeCoachmark)
            // 코치마크를 마칠 때까지는 튜토리얼이 이어진다 — 팝업 공지도 기다린다.
            assertFalse(tutorialRepository.seen.value)
            assertTrue(homeOverlayTurn.isTutorialActive.value)
        }

    @Test
    fun `코치마크를 끝까지 넘기면 홈 튜토리얼을 마친다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            tutorialRepository.seen.value = false
            val picked = LocalDate.now(ZoneId.systemDefault()).minusDays(2)
            photoSource.captured = capturedPhotosOn(picked, count = 1)
            val viewModel = createViewModel()
            runCurrent()
            viewModel.sendIntent(HomeUiIntent.PickRecommendedDate(picked, AnalyticsTutorialPickMethod.CARD))
            runCurrent()

            val visited = mutableListOf<HomeCoachmarkStep>()
            repeat(HomeCoachmarkStep.entries.size) {
                viewModel.state.value.homeCoachmark?.let(visited::add)
                viewModel.sendIntent(HomeUiIntent.NextCoachmark)
                runCurrent()
                // 시트 단계를 마치면 직접 고르는 동안 코치마크가 걷힌다. 시트를 닫아야 다음 단계가 뜬다.
                if (viewModel.state.value.homeCoachmark == null && homeOverlayTurn.isTutorialActive.value) {
                    viewModel.sendIntent(HomeUiIntent.DismissPhotoSheet)
                    runCurrent()
                }
            }

            assertEquals(HomeCoachmarkStep.entries, visited)
            assertNull(viewModel.state.value.homeCoachmark)
            assertTrue(tutorialRepository.seen.value)
            assertFalse(homeOverlayTurn.isTutorialActive.value)
        }

    @Test
    fun `코치마크를 건너뛰면 홈 튜토리얼을 마친다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            tutorialRepository.seen.value = false
            val picked = LocalDate.now(ZoneId.systemDefault()).minusDays(2)
            photoSource.captured = capturedPhotosOn(picked, count = 1)
            val viewModel = createViewModel()
            runCurrent()
            viewModel.sendIntent(HomeUiIntent.PickRecommendedDate(picked, AnalyticsTutorialPickMethod.CARD))
            runCurrent()

            viewModel.sendIntent(HomeUiIntent.SkipCoachmark)
            runCurrent()

            assertNull(viewModel.state.value.homeCoachmark)
            assertTrue(tutorialRepository.seen.value)
            assertFalse(homeOverlayTurn.isTutorialActive.value)
        }

    @Test
    fun `사진 단계를 넘기면 실제 사진 시트를 열고 시트 위에서 사진 목록과 버튼을 차례로 짚는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = startCoachmarkAtPhotoStep()

            viewModel.sendIntent(HomeUiIntent.NextCoachmark)
            runCurrent()
            // 시트는 권한을 확인한 뒤 열린다(화면이 확인하고 돌려준다).
            viewModel.sendIntent(HomeUiIntent.ResolvePhotoAccess(granted = true))
            runCurrent()
            assertTrue(viewModel.state.value.isPhotoSheetVisible)
            assertEquals(HomeCoachmarkStep.PHOTO_SHEET_LIST, viewModel.state.value.homeCoachmark)

            viewModel.sendIntent(HomeUiIntent.NextCoachmark)
            runCurrent()
            assertEquals(HomeCoachmarkStep.PHOTO_SHEET_DONE, viewModel.state.value.homeCoachmark)

            // 시트 단계를 마치면 코치마크를 걷어 직접 고르게 한다. 튜토리얼은 이어진다.
            viewModel.sendIntent(HomeUiIntent.NextCoachmark)
            runCurrent()
            val state = viewModel.state.value
            assertNull(state.homeCoachmark)
            assertTrue(state.isPhotoSheetVisible)
            assertTrue(homeOverlayTurn.isTutorialActive.value)
            assertFalse(tutorialRepository.seen.value)
        }

    @Test
    fun `튜토리얼이 연 사진 시트에서 고르고 완료하면 고른 사진을 남기고 다음 단계부터 잇는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = startCoachmarkAtPhotoStep()
            viewModel.sendIntent(HomeUiIntent.NextCoachmark)
            runCurrent()
            viewModel.sendIntent(HomeUiIntent.ResolvePhotoAccess(granted = true))
            runCurrent()
            repeat(2) {
                viewModel.sendIntent(HomeUiIntent.NextCoachmark)
                runCurrent()
            }
            val photoId = viewModel.state.value.availablePhotos.first().mediaStoreId

            viewModel.sendIntent(HomeUiIntent.TogglePhoto(photoId))
            viewModel.sendIntent(HomeUiIntent.ConfirmPhotoSelection)
            runCurrent()

            val state = viewModel.state.value
            assertEquals(setOf(photoId), state.selectedPhotoIds)
            assertFalse(state.isPhotoSheetVisible)
            assertEquals(HomeCoachmarkStep.SOURCES, state.homeCoachmark)
        }

    @Test
    fun `짚을 사진이 없는 시트를 닫아도 튜토리얼은 다음 단계부터 이어진다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = startCoachmarkAtPhotoStep()
            viewModel.sendIntent(HomeUiIntent.NextCoachmark)
            runCurrent()
            // 거부되면 거부 안내 시트가 열리고, 시트는 짚을 사진이 없어 코치마크를 그리지 않는다.
            viewModel.sendIntent(HomeUiIntent.ResolvePhotoAccess(granted = false))
            runCurrent()

            viewModel.sendIntent(HomeUiIntent.DismissPhotoSheet)
            runCurrent()

            assertEquals(HomeCoachmarkStep.SOURCES, viewModel.state.value.homeCoachmark)
            assertFalse(tutorialRepository.seen.value)
            assertTrue(homeOverlayTurn.isTutorialActive.value)
        }

    @Test
    fun `거부 안내에서 설정에 다녀와 허용하지 않고 돌아와 시트가 닫혀도 튜토리얼은 다음 단계부터 이어진다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = startCoachmarkAtPhotoStep()
            viewModel.sendIntent(HomeUiIntent.NextCoachmark)
            runCurrent()
            viewModel.sendIntent(HomeUiIntent.ResolvePhotoAccess(granted = false))
            runCurrent()

            // 복귀 갱신이 권한 없음을 보고 시트를 닫는다. 닫기 버튼을 거치지 않는 길이다.
            viewModel.sendIntent(HomeUiIntent.RefreshPhotos(hasAccess = false, limited = false))
            runCurrent()

            assertFalse(viewModel.state.value.isPhotoSheetVisible)
            assertEquals(HomeCoachmarkStep.SOURCES, viewModel.state.value.homeCoachmark)
            assertTrue(homeOverlayTurn.isTutorialActive.value)
        }

    @Test
    fun `시트가 열리기 전 복귀 갱신은 튜토리얼 시트 단계를 건너뛰지 않는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = startCoachmarkAtPhotoStep()
            viewModel.sendIntent(HomeUiIntent.NextCoachmark)
            runCurrent()

            // 권한 창이 떠 있는 동안의 복귀다. 시트가 아직 안 열렸으니 닫힌 것으로 치지 않는다.
            viewModel.sendIntent(HomeUiIntent.RefreshPhotos(hasAccess = false, limited = false))
            runCurrent()
            assertEquals(HomeCoachmarkStep.PHOTO_SHEET_LIST, viewModel.state.value.homeCoachmark)

            viewModel.sendIntent(HomeUiIntent.ResolvePhotoAccess(granted = true))
            runCurrent()
            assertTrue(viewModel.state.value.isPhotoSheetVisible)
            assertEquals(HomeCoachmarkStep.PHOTO_SHEET_LIST, viewModel.state.value.homeCoachmark)
        }

    @Test
    fun `시트 위 코치마크에서 건너뛰면 시트는 남기고 튜토리얼만 마친다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = startCoachmarkAtPhotoStep()
            viewModel.sendIntent(HomeUiIntent.NextCoachmark)
            runCurrent()
            viewModel.sendIntent(HomeUiIntent.ResolvePhotoAccess(granted = true))
            runCurrent()

            viewModel.sendIntent(HomeUiIntent.SkipCoachmark)
            runCurrent()
            assertTrue(tutorialRepository.seen.value)
            assertTrue(viewModel.state.value.isPhotoSheetVisible)

            // 마친 뒤 시트를 닫아도 코치마크가 되살아나지 않는다.
            viewModel.sendIntent(HomeUiIntent.DismissPhotoSheet)
            runCurrent()
            assertNull(viewModel.state.value.homeCoachmark)
        }

    @Test
    fun `직접 연 사진 시트를 닫아도 코치마크를 띄우지 않는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            photoSource.candidates = listOf(todayPhotoCandidate(1L))
            val viewModel = createViewModel()
            runCurrent()
            viewModel.sendIntent(HomeUiIntent.OpenPhotoSheet)
            viewModel.sendIntent(HomeUiIntent.ResolvePhotoAccess(granted = true))
            runCurrent()

            viewModel.sendIntent(HomeUiIntent.DismissPhotoSheet)
            runCurrent()

            assertNull(viewModel.state.value.homeCoachmark)
        }

    @Test
    fun `추천한 날을 고른 뒤에는 기본 날짜가 바뀌어도 그 날에 머문다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            tutorialRepository.seen.value = false
            val today = LocalDate.now(ZoneId.systemDefault())
            val picked = today.minusDays(3)
            photoSource.captured = capturedPhotosOn(picked, count = 2)
            val viewModel = createViewModel()
            runCurrent()
            viewModel.sendIntent(HomeUiIntent.PickRecommendedDate(picked, AnalyticsTutorialPickMethod.CARD))
            runCurrent()

            viewModel.sendIntent(HomeUiIntent.RefreshToday)
            runCurrent()

            assertEquals(picked, viewModel.state.value.selectedDate)
        }

    @Test
    fun `다른 날 직접 고르기는 날짜 피커를 열고 고른 뒤 코치마크를 시작한다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            tutorialRepository.seen.value = false
            val picked = LocalDate.now(ZoneId.systemDefault()).minusDays(4)
            val viewModel = createViewModel()
            runCurrent()

            viewModel.sendIntent(HomeUiIntent.PickOtherRecommendedDate)
            runCurrent()
            assertNull(viewModel.state.value.dateRecommendation)
            assertNotNull(viewModel.state.value.datePicker)
            // 피커에서 고르는 동안에는 짚지 않는다.
            assertNull(viewModel.state.value.homeCoachmark)

            viewModel.sendIntent(HomeUiIntent.PickDate(picked))
            viewModel.sendIntent(HomeUiIntent.ConfirmDatePicker)
            runCurrent()

            assertEquals(picked, viewModel.state.value.selectedDate)
            assertEquals(HomeCoachmarkStep.entries.first(), viewModel.state.value.homeCoachmark)
            assertFalse(tutorialRepository.seen.value)
        }

    @Test
    fun `다른 날 피커를 확정 없이 닫으면 코치마크 없이 추천 시트로 돌아온다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            tutorialRepository.seen.value = false
            photoSource.captured = capturedPhotosOn(LocalDate.now(ZoneId.systemDefault()).minusDays(2), count = 3)
            val viewModel = createViewModel()
            runCurrent()
            val recommendation = viewModel.state.value.dateRecommendation
            val before = viewModel.state.value.selectedDate
            viewModel.sendIntent(HomeUiIntent.PickOtherRecommendedDate)
            runCurrent()

            viewModel.sendIntent(HomeUiIntent.DismissDatePicker)
            runCurrent()

            val state = viewModel.state.value
            assertEquals(recommendation, state.dateRecommendation)
            assertNull(state.datePicker)
            assertNull(state.homeCoachmark)
            assertEquals(before, state.selectedDate)
            assertFalse(tutorialRepository.seen.value)
            assertTrue(homeOverlayTurn.isTutorialActive.value)
        }

    @Test
    fun `직접 연 날짜 피커는 코치마크를 띄우지 않는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createViewModel()
            runCurrent()

            viewModel.sendIntent(HomeUiIntent.ShowDatePicker)
            viewModel.sendIntent(HomeUiIntent.DismissDatePicker)
            runCurrent()

            assertNull(viewModel.state.value.homeCoachmark)
        }

    @Test
    fun `사진 권한이 없으면 추천 화면이 허용을 권한다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            tutorialRepository.seen.value = false
            val viewModel = createViewModel()
            runCurrent()

            viewModel.sendIntent(HomeUiIntent.RefreshPhotos(hasAccess = false))
            runCurrent()

            val recommendation = viewModel.state.value.dateRecommendation
            assertEquals(HomeRecommendationPhotoAccess.NONE, recommendation?.suggestedPhotoAccess)
        }

    @Test
    fun `사진 권한을 허용하고 돌아오면 추천 화면을 닫지 않고 다시 센다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            tutorialRepository.seen.value = false
            val picked = LocalDate.now(ZoneId.systemDefault()).minusDays(2)
            val viewModel = createViewModel()
            viewModel.sendIntent(HomeUiIntent.RefreshPhotos(hasAccess = false))
            runCurrent()
            assertTrue(viewModel.state.value.dateRecommendation!!.dates.isEmpty())

            photoSource.captured = capturedPhotosOn(picked, count = 4)
            viewModel.sendIntent(HomeUiIntent.RefreshPhotos(hasAccess = true))
            runCurrent()

            val recommendation = viewModel.state.value.dateRecommendation!!
            assertEquals(listOf(picked), recommendation.dates.map { it.date })
            assertNull(recommendation.suggestedPhotoAccess)
            assertTrue(homeOverlayTurn.isTutorialActive.value)
        }

    @Test
    fun `일부만 허용해 추천이 비면 더 허용을 권하고, 사진을 더 고르고 돌아오면 다시 센다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            tutorialRepository.seen.value = false
            val picked = LocalDate.now(ZoneId.systemDefault()).minusDays(3)
            val viewModel = createViewModel()
            viewModel.sendIntent(HomeUiIntent.RefreshPhotos(hasAccess = true, limited = true))
            runCurrent()
            assertEquals(HomeRecommendationPhotoAccess.LIMITED, viewModel.state.value.dateRecommendation?.suggestedPhotoAccess)

            // 접근은 그대로 일부 허용이지만 고른 사진이 늘었다.
            photoSource.captured = capturedPhotosOn(picked, count = 2)
            viewModel.sendIntent(HomeUiIntent.RefreshPhotos(hasAccess = true, limited = true))
            runCurrent()

            assertEquals(listOf(picked), viewModel.state.value.dateRecommendation?.dates?.map { it.date })
        }

    @Test
    fun `추천 시트를 건너뛰면 코치마크 없이 마치고 다시 띄우지 않는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            tutorialRepository.seen.value = false
            photoSource.captured = capturedPhotosOn(LocalDate.now(ZoneId.systemDefault()).minusDays(1), count = 1)
            val viewModel = createViewModel()
            runCurrent()
            val before = viewModel.state.value.selectedDate

            viewModel.sendIntent(HomeUiIntent.SkipDateRecommendation(AnalyticsTutorialExitVia.BUTTON))
            runCurrent()

            assertNull(viewModel.state.value.dateRecommendation)
            assertNull(viewModel.state.value.homeCoachmark)
            assertEquals(before, viewModel.state.value.selectedDate)
            assertTrue(tutorialRepository.seen.value)
            assertFalse(homeOverlayTurn.isTutorialActive.value)
        }

    @Test
    fun `튜토리얼을 초기화하면 추천 시트를 다시 띄운다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            tutorialRepository.seen.value = false
            val viewModel = createViewModel()
            runCurrent()
            viewModel.sendIntent(HomeUiIntent.SkipDateRecommendation(AnalyticsTutorialExitVia.BUTTON))
            runCurrent()

            tutorialRepository.resetAll()
            runCurrent()

            assertNotNull(viewModel.state.value.dateRecommendation)
        }

    @Test
    fun `다른 창이 떠 있으면 닫힐 때까지 추천 시트를 미룬다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createViewModel()
            runCurrent()
            viewModel.sendIntent(HomeUiIntent.ShowDatePicker)
            runCurrent()

            tutorialRepository.resetAll()
            runCurrent()
            assertNull(viewModel.state.value.dateRecommendation)

            viewModel.sendIntent(HomeUiIntent.DismissDatePicker)
            runCurrent()

            assertNotNull(viewModel.state.value.dateRecommendation)
        }

    @Test
    fun `홈 화면 둘러보기는 추천 시트 없이 지금 날짜로 코치마크만 짚는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createViewModel()
            runCurrent()
            val before = viewModel.state.value.selectedDate

            tutorialReplayRequests.request(Tutorial.HOME)
            runCurrent()

            val state = viewModel.state.value
            assertNull(state.dateRecommendation)
            assertEquals(before, state.selectedDate)
            assertEquals(HomeCoachmarkStep.entries.first(), state.homeCoachmark)
            assertTrue(homeOverlayTurn.isTutorialActive.value)
            assertNull(tutorialReplayRequests.pending.value)
        }

    @Test
    fun `저장한 기록이 있는 날짜에서도 홈 화면 둘러보기를 시작한다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val today = LocalDate.now(ZoneId.systemDefault())
            recordRepository.monthlyRecords =
                mapOf(YearMonth.from(today) to listOf(MonthlyDailyRecord(today, DailyRecordStatus.SAVED, null)))
            recordRepository.dailyRecordByDate =
                mapOf(today to pastTimeline(dailyRecordId = 1L, date = today).copy(status = DailyRecordStatus.SAVED))
            val viewModel = createViewModel()
            viewModel.sendIntent(HomeUiIntent.RefreshRecordState)
            runCurrent()
            assertEquals(DraftCreationStatus.SUCCESS, viewModel.state.value.timelineButtonStatus)

            tutorialReplayRequests.request(Tutorial.HOME)
            runCurrent()

            assertEquals(HomeCoachmarkStep.entries.first(), viewModel.state.value.homeCoachmark)
            assertNull(tutorialReplayRequests.pending.value)
        }

    @Test
    fun `홈 화면 둘러보기는 만드는 중이면 끝날 때까지 기다린다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createViewModel()
            runCurrent()
            draftTaskCoordinator.emitProcessing(viewModel.state.value.selectedDate)
            runCurrent()

            tutorialReplayRequests.request(Tutorial.HOME)
            runCurrent()

            assertNull(viewModel.state.value.homeCoachmark)
            assertEquals(Tutorial.HOME, tutorialReplayRequests.pending.value)
        }

    @Test
    fun `홈 화면 둘러보기는 처리하지 않은 공지와 다른 창이 끝날 때까지 기다린다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createViewModel()
            runCurrent()
            homeOverlayTurn.setPendingNotices(true)
            viewModel.sendIntent(HomeUiIntent.ShowDatePicker)
            runCurrent()

            tutorialReplayRequests.request(Tutorial.HOME)
            runCurrent()
            assertNull(viewModel.state.value.homeCoachmark)

            homeOverlayTurn.setPendingNotices(false)
            runCurrent()
            assertNull(viewModel.state.value.homeCoachmark)

            viewModel.sendIntent(HomeUiIntent.DismissDatePicker)
            runCurrent()
            assertEquals(HomeCoachmarkStep.entries.first(), viewModel.state.value.homeCoachmark)
        }

    @Test
    fun `다시 본 홈 코치마크를 마쳐도 봤다는 기록은 그대로다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createViewModel()
            runCurrent()
            tutorialReplayRequests.request(Tutorial.HOME)
            runCurrent()

            viewModel.sendIntent(HomeUiIntent.SkipCoachmark)
            runCurrent()

            assertNull(viewModel.state.value.homeCoachmark)
            assertTrue(tutorialRepository.seen.value)
            assertFalse(homeOverlayTurn.isTutorialActive.value)
            // 추천 시트가 다시 뜨지 않는다.
            assertNull(viewModel.state.value.dateRecommendation)
        }

    @Test
    fun `추천 시트가 뜨면 처음 보는 회차를 열고 추천 장을 본 것으로 남긴다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            tutorialRepository.seen.value = false
            photoSource.captured = capturedPhotosOn(LocalDate.now(ZoneId.systemDefault()).minusDays(2), count = 1)
            createViewModel()
            runCurrent()

            val events = tutorialEvents()
            val begin = events[0] as AnalyticsEvent.TutorialBegin
            assertEquals(AnalyticsTutorial.HOME, begin.tutorial)
            assertEquals(AnalyticsTutorialEntryPoint.AUTO, begin.entryPoint)
            assertEquals(HomeCoachmarkStep.entries.size + 1, begin.stepCount)
            assertEquals(
                AnalyticsEvent.TutorialStepViewed(
                    begin.flowId,
                    AnalyticsTutorialEntryMode.FIRST_RUN,
                    AnalyticsTutorialStep.HOME_DATE_RECOMMENDATION,
                ),
                events[1],
            )
            assertEquals(2, events.size)
        }

    @Test
    fun `추천한 날을 고르면 순위와 넘겨 본 카드 수를 남기고 코치마크 첫 단계를 본 것으로 남긴다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            tutorialRepository.seen.value = false
            val today = LocalDate.now(ZoneId.systemDefault())
            photoSource.captured = capturedPhotosOn(today.minusDays(5), count = 4) + capturedPhotosOn(today.minusDays(3), count = 2)
            val viewModel = createViewModel()
            runCurrent()

            viewModel.sendIntent(HomeUiIntent.ViewRecommendedCard(0))
            viewModel.sendIntent(HomeUiIntent.ViewRecommendedCard(1))
            viewModel.sendIntent(HomeUiIntent.PickRecommendedDate(today.minusDays(3), AnalyticsTutorialPickMethod.CARD))
            runCurrent()

            val action = tutorialEvents().filterIsInstance<AnalyticsEvent.TutorialDateRecommendationAction>().single()
            assertEquals(AnalyticsTutorialRecommendationAction.PICK_RECOMMENDED, action.action)
            assertEquals(2, action.pick?.rank)
            assertEquals(AnalyticsTutorialPickMethod.CARD, action.pick?.method)
            assertEquals(2, action.recommendedCount)
            assertEquals(2, action.cardsViewed)
            assertEquals(AnalyticsTutorialPhotoAccess.FULL, action.photoAccess)
            assertEquals(AnalyticsTutorialStep.HOME_DATE, viewedSteps().last())
        }

    @Test
    fun `카드 아래 날짜 버튼으로 고르면 카드와 같이 그 날로 옮기고 버튼으로 고른 것으로 남긴다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            tutorialRepository.seen.value = false
            val picked = LocalDate.now(ZoneId.systemDefault()).minusDays(3)
            photoSource.captured = capturedPhotosOn(picked, count = 2)
            val viewModel = createViewModel()
            runCurrent()

            viewModel.sendIntent(HomeUiIntent.PickRecommendedDate(picked, AnalyticsTutorialPickMethod.BUTTON))
            runCurrent()

            assertEquals(picked, viewModel.state.value.selectedDate)
            assertEquals(HomeCoachmarkStep.entries.first(), viewModel.state.value.homeCoachmark)
            val action = tutorialEvents().filterIsInstance<AnalyticsEvent.TutorialDateRecommendationAction>().single()
            assertEquals(AnalyticsTutorialPickMethod.BUTTON, action.pick?.method)
            assertEquals(1, action.pick?.rank)
        }

    @Test
    fun `코치마크를 끝까지 넘기면 모든 장을 한 번씩 본 것으로 남기고 완료를 남긴다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            tutorialRepository.seen.value = false
            val picked = LocalDate.now(ZoneId.systemDefault()).minusDays(2)
            photoSource.captured = capturedPhotosOn(picked, count = 1)
            photoSource.candidates = photoSource.captured
            val viewModel = createViewModel()
            runCurrent()
            viewModel.sendIntent(HomeUiIntent.PickRecommendedDate(picked, AnalyticsTutorialPickMethod.CARD))
            runCurrent()

            repeat(HomeCoachmarkStep.entries.size) {
                viewModel.sendIntent(HomeUiIntent.NextCoachmark)
                runCurrent()
                viewModel.sendIntent(HomeUiIntent.ResolvePhotoAccess(granted = true))
                runCurrent()
                // 시트 위 단계는 시트가 그린 때 화면이 알린다.
                viewModel.state.value.visiblePhotoSheetCoachmark?.let {
                    viewModel.sendIntent(HomeUiIntent.ViewPhotoSheetCoachmark(it))
                    runCurrent()
                }
                if (viewModel.state.value.homeCoachmark == null && homeOverlayTurn.isTutorialActive.value) {
                    viewModel.sendIntent(HomeUiIntent.DismissPhotoSheet)
                    runCurrent()
                }
            }

            assertEquals(AnalyticsTutorialStep.entries.filter { it.tutorial == AnalyticsTutorial.HOME }, viewedSteps())
            val events = tutorialEvents()
            val complete = events.last() as AnalyticsEvent.TutorialComplete
            assertEquals((events.first() as AnalyticsEvent.TutorialBegin).flowId, complete.flowId)
            assertTrue(events.none { it is AnalyticsEvent.TutorialSkip })
        }

    @Test
    fun `사진 시트 장은 시트가 코치마크를 그린 때에만 한 번 본 것으로 남긴다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = startCoachmarkAtPhotoStep()

            // 다음을 눌러도 권한을 확인하는 동안은 시트가 없다.
            viewModel.sendIntent(HomeUiIntent.NextCoachmark)
            runCurrent()
            assertEquals(HomeCoachmarkStep.PHOTO_SHEET_LIST, viewModel.state.value.homeCoachmark)
            assertFalse(AnalyticsTutorialStep.HOME_PHOTO_SHEET_LIST in viewedSteps())

            viewModel.sendIntent(HomeUiIntent.ResolvePhotoAccess(granted = true))
            runCurrent()
            assertFalse(AnalyticsTutorialStep.HOME_PHOTO_SHEET_LIST in viewedSteps())

            // 다시 그려져(구성 변경 등) 또 알려도 한 번이다.
            repeat(2) {
                viewModel.sendIntent(HomeUiIntent.ViewPhotoSheetCoachmark(HomeCoachmarkStep.PHOTO_SHEET_LIST))
                runCurrent()
            }
            assertEquals(1, viewedSteps().count { it == AnalyticsTutorialStep.HOME_PHOTO_SHEET_LIST })
            // 아직 띄우지 않은 다음 장의 알림은 받지 않는다.
            viewModel.sendIntent(HomeUiIntent.ViewPhotoSheetCoachmark(HomeCoachmarkStep.PHOTO_SHEET_DONE))
            runCurrent()
            assertFalse(AnalyticsTutorialStep.HOME_PHOTO_SHEET_DONE in viewedSteps())
        }

    @Test
    fun `사진 권한을 거부해 시트가 코치마크를 그리지 않으면 시트 장을 본 것으로 남기지 않는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = startCoachmarkAtPhotoStep()
            viewModel.sendIntent(HomeUiIntent.NextCoachmark)
            runCurrent()
            viewModel.sendIntent(HomeUiIntent.ResolvePhotoAccess(granted = false))
            runCurrent()
            // 거부 안내 시트는 코치마크를 그리지 않는다. 늦게 온 알림이 있어도 세지 않는다.
            viewModel.sendIntent(HomeUiIntent.ViewPhotoSheetCoachmark(HomeCoachmarkStep.PHOTO_SHEET_LIST))
            runCurrent()

            viewModel.sendIntent(HomeUiIntent.DismissPhotoSheet)
            runCurrent()

            assertEquals(HomeCoachmarkStep.SOURCES, viewModel.state.value.homeCoachmark)
            assertEquals(
                listOf(
                    AnalyticsTutorialStep.HOME_DATE_RECOMMENDATION,
                    AnalyticsTutorialStep.HOME_DATE,
                    AnalyticsTutorialStep.HOME_PHOTO,
                    AnalyticsTutorialStep.HOME_SOURCES,
                ),
                viewedSteps(),
            )
        }

    @Test
    fun `뒤로가기로 추천 시트를 닫으면 건너뛴 행동과 추천 장 건너뛰기를 남긴다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            tutorialRepository.seen.value = false
            photoSource.captured = capturedPhotosOn(LocalDate.now(ZoneId.systemDefault()).minusDays(1), count = 1)
            val viewModel = createViewModel()
            runCurrent()

            viewModel.sendIntent(HomeUiIntent.SkipDateRecommendation(AnalyticsTutorialExitVia.BACK))
            runCurrent()

            val events = tutorialEvents()
            val action = events.filterIsInstance<AnalyticsEvent.TutorialDateRecommendationAction>().single()
            assertEquals(AnalyticsTutorialRecommendationAction.SKIP, action.action)
            val skip = events.last() as AnalyticsEvent.TutorialSkip
            assertEquals(AnalyticsTutorialStep.HOME_DATE_RECOMMENDATION, skip.step)
            assertEquals(AnalyticsTutorialExitVia.BACK, skip.via)
        }

    @Test
    fun `코치마크를 뒤로가기로 닫으면 그 단계에서 건너뛴 것으로 남긴다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            tutorialRepository.seen.value = false
            val picked = LocalDate.now(ZoneId.systemDefault()).minusDays(2)
            photoSource.captured = capturedPhotosOn(picked, count = 1)
            val viewModel = createViewModel()
            runCurrent()
            viewModel.sendIntent(HomeUiIntent.PickRecommendedDate(picked, AnalyticsTutorialPickMethod.CARD))
            viewModel.sendIntent(HomeUiIntent.NextCoachmark)
            runCurrent()

            viewModel.sendIntent(HomeUiIntent.SkipCoachmark)
            runCurrent()

            val skip = tutorialEvents().last() as AnalyticsEvent.TutorialSkip
            assertEquals(AnalyticsTutorialStep.HOME_PHOTO, skip.step)
            assertEquals(AnalyticsTutorialExitVia.BACK, skip.via)
            // 회차가 닫혀 늦게 온 입력은 남기지 않는다.
            viewModel.sendIntent(HomeUiIntent.SkipCoachmark)
            runCurrent()
            assertEquals(1, tutorialEvents().count { it is AnalyticsEvent.TutorialSkip })
        }

    @Test
    fun `추천 시트에서 사진 권한을 요청하면 그때의 접근과 추천 수를 남긴다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            tutorialRepository.seen.value = false
            val viewModel = createViewModel()
            runCurrent()
            viewModel.sendIntent(HomeUiIntent.RefreshPhotos(hasAccess = false))
            runCurrent()

            viewModel.sendIntent(HomeUiIntent.RequestRecommendationPhotoAccess)
            runCurrent()

            val action = tutorialEvents().filterIsInstance<AnalyticsEvent.TutorialDateRecommendationAction>().single()
            assertEquals(AnalyticsTutorialRecommendationAction.REQUEST_PHOTO_ACCESS, action.action)
            assertEquals(AnalyticsTutorialPhotoAccess.NONE, action.photoAccess)
            assertEquals(0, action.recommendedCount)
            assertEquals(0, action.cardsViewed)
            assertNull(action.pick)
        }

    @Test
    fun `다른 날 직접 고르기를 남기고 피커를 닫았다 다시 열어도 추천 장은 다시 남기지 않는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            tutorialRepository.seen.value = false
            photoSource.captured = capturedPhotosOn(LocalDate.now(ZoneId.systemDefault()).minusDays(2), count = 3)
            val viewModel = createViewModel()
            runCurrent()

            viewModel.sendIntent(HomeUiIntent.PickOtherRecommendedDate)
            runCurrent()
            viewModel.sendIntent(HomeUiIntent.DismissDatePicker)
            runCurrent()

            val actions = tutorialEvents().filterIsInstance<AnalyticsEvent.TutorialDateRecommendationAction>()
            assertEquals(listOf(AnalyticsTutorialRecommendationAction.PICK_OTHER_DATE), actions.map { it.action })
            assertEquals(listOf(AnalyticsTutorialStep.HOME_DATE_RECOMMENDATION), viewedSteps())
        }

    @Test
    fun `홈 화면 둘러보기는 다시 보기 회차로 열고 추천 장 없이 코치마크부터 남긴다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            createViewModel()
            runCurrent()

            tutorialReplayRequests.request(Tutorial.HOME)
            runCurrent()

            val begin = tutorialEvents().first() as AnalyticsEvent.TutorialBegin
            assertEquals(AnalyticsTutorialEntryPoint.SETTINGS_HOME, begin.entryPoint)
            assertEquals(HomeCoachmarkStep.entries.size, begin.stepCount)
            assertEquals(listOf(AnalyticsTutorialStep.HOME_DATE), viewedSteps())
        }

    @Test
    fun `튜토리얼을 닫은 뒤 첫 만들기 시작에만 그 회차 토큰을 싣는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            tutorialRepository.seen.value = false
            photoSource.captured = capturedPhotosOn(LocalDate.now(ZoneId.systemDefault()).minusDays(1), count = 1)
            sourceRepository.items.value = listOf(todayItem("a"))
            confirmDialog.answer = ConfirmAnswer.CANCEL
            val viewModel = createViewModel()
            runCurrent()
            viewModel.sendIntent(HomeUiIntent.SkipDateRecommendation(AnalyticsTutorialExitVia.BUTTON))
            runCurrent()

            createDraft(viewModel)
            createDraft(viewModel)

            val begin = tutorialEvents().first() as AnalyticsEvent.TutorialBegin
            assertEquals(
                listOf(begin.flowId, null),
                analyticsHelper.logged.filterIsInstance<AnalyticsEvent.TimelineCreateStarted>().map { it.tutorialFlowId },
            )
        }

    @Test
    fun `튜토리얼을 거치지 않은 만들기 시작에는 회차 토큰이 없다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            sourceRepository.items.value = listOf(todayItem("a"))
            confirmDialog.answer = ConfirmAnswer.HOLD
            val viewModel = createViewModel()
            runCurrent()

            createDraft(viewModel)

            assertNull(analyticsHelper.logged.filterIsInstance<AnalyticsEvent.TimelineCreateStarted>().single().tutorialFlowId)
        }

    @Test
    fun `처음부터 따라 하기로 다시 시작하면 추천 시트 회차를 다시 보기로 연다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            tutorialRepository.restartAll()
            createViewModel()
            runCurrent()

            val begin = tutorialEvents().first() as AnalyticsEvent.TutorialBegin
            assertEquals(AnalyticsTutorialEntryPoint.SETTINGS_FULL, begin.entryPoint)
            // 처음 볼 때처럼 추천 날짜 장부터 짚는다.
            assertEquals(HomeCoachmarkStep.entries.size + 1, begin.stepCount)
        }

    @Test
    fun `튜토리얼 중 앱을 내리면 보던 장에서 멈춘 것으로 남기고 돌아와 이어 간다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            tutorialRepository.seen.value = false
            val picked = LocalDate.now(ZoneId.systemDefault()).minusDays(2)
            photoSource.captured = capturedPhotosOn(picked, count = 1)
            val viewModel = createViewModel()
            runCurrent()
            viewModel.sendIntent(HomeUiIntent.PickRecommendedDate(picked, AnalyticsTutorialPickMethod.CARD))
            runCurrent()

            viewModel.sendIntent(HomeUiIntent.PauseTutorial)
            runCurrent()

            val paused = tutorialEvents().last() as AnalyticsEvent.TutorialPaused
            assertEquals(AnalyticsTutorialStep.HOME_DATE, paused.step)
            assertEquals(HomeCoachmarkStep.DATE, viewModel.state.value.homeCoachmark)
        }

    @Test
    fun `튜토리얼 중이 아니면 앱을 내려도 남기지 않는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createViewModel()
            runCurrent()

            viewModel.sendIntent(HomeUiIntent.PauseTutorial)
            runCurrent()

            assertTrue(tutorialEvents().isEmpty())
        }

    private fun tutorialEvents(): List<AnalyticsEvent> =
        analyticsHelper.logged.filter {
            it is AnalyticsEvent.TutorialBegin ||
                it is AnalyticsEvent.TutorialStepViewed ||
                it is AnalyticsEvent.TutorialDateRecommendationAction ||
                it is AnalyticsEvent.TutorialComplete ||
                it is AnalyticsEvent.TutorialPaused ||
                it is AnalyticsEvent.TutorialSkip
        }

    private fun viewedSteps(): List<AnalyticsTutorialStep> =
        analyticsHelper.logged.filterIsInstance<AnalyticsEvent.TutorialStepViewed>().map { it.step }

    /** 추천한 날을 골라 코치마크를 사진 단계까지 넘긴다. 그 날 사진 한 장이 시트 후보로 있다. */
    private fun TestScope.startCoachmarkAtPhotoStep(): HomeViewModel {
        tutorialRepository.seen.value = false
        val picked = LocalDate.now(ZoneId.systemDefault()).minusDays(2)
        photoSource.captured = capturedPhotosOn(picked, count = 1)
        photoSource.candidates = photoSource.captured
        val viewModel = createViewModel()
        runCurrent()
        viewModel.sendIntent(HomeUiIntent.PickRecommendedDate(picked, AnalyticsTutorialPickMethod.CARD))
        runCurrent()
        viewModel.sendIntent(HomeUiIntent.NextCoachmark)
        runCurrent()
        assertEquals(HomeCoachmarkStep.PHOTO, viewModel.state.value.homeCoachmark)
        return viewModel
    }

    private fun capturedPhotosOn(
        date: LocalDate,
        count: Int,
    ): List<PhotoCandidate> {
        val zone = ZoneId.systemDefault()
        return List(count) { index ->
            val id = date.toEpochDay() * 100 + index
            PhotoCandidate(id = id, contentUri = "content://captured/$id", takenAt = date.atTime(12, index).atZone(zone).toInstant())
        }
    }

    private fun createViewModel(): HomeViewModel =
        HomeViewModel(
            observeSourceItemsUseCase = ObserveSourceItemsUseCase(sourceRepository),
            prepareTimelineDraftSelectionUseCase =
                PrepareTimelineDraftSelectionUseCase(
                    selectionPolicy = DraftSourceItemSelectionPolicy(),
                    privacyPolicy = NotificationPrivacyPolicy(),
                    selectionReporter = DraftSourceItemSelectionReporter.NONE,
                ),
            getDailyRecordsUseCase =
                GetDailyRecordsUseCase(
                    repository = recordRepository,
                    messageHelper = NoOpMessageHelper,
                ),
            getMonthlyDailyRecordsUseCase =
                GetMonthlyDailyRecordsUseCase(
                    repository = recordRepository,
                    messageHelper = NoOpMessageHelper,
                ),
            getDailyRecordUseCase =
                GetDailyRecordUseCase(
                    repository = recordRepository,
                    messageHelper = NoOpMessageHelper,
                ),
            getPhotosInWindowUseCase = GetPhotosInWindowUseCase(photoSource),
            prepareSelectedPhotosUseCase = PrepareSelectedPhotosUseCase(photoSource),
            draftConsentSessionStore = sessionStore,
            draftTaskCoordinator = draftTaskCoordinator,
            navigationHelper = navigationHelper,
            networkConnectionChecker = { isNetworkConnected },
            globalLoadingHelper = NoOpGlobalLoadingHelper,
            autoCollectionCoordinator = autoCollectionCoordinator,
            getSourceItemsInWindowUseCase = GetSourceItemsInWindowUseCase(sourceRepository),
            getCalendarEventsInWindow = GetCalendarEventsInWindowUseCase(calendarSource),
            observeCalendarChanges = ObserveCalendarChangesUseCase(calendarSource),
            createTimelineDraftUseCase = CreateTimelineDraftUseCase(draftRepository, NoOpMessageHelper),
            getTimelineCredit = GetTimelineCreditUseCase(creditRepository),
            checkTimelineCreatable = CheckTimelineCreatableUseCase(draftRepository),
            loadingSessionStore = loadingSessionStore,
            submissionStore = submissionStore,
            termsCoordinator = termsCoordinator,
            resolveStayAddress = ResolveStayAddressUseCase(addressResolver, NoOpStayAddressRepository),
            analyticsHelper = analyticsHelper,
            logPermissionEvent = LogPermissionEventUseCase(analyticsHelper),
            observeDefaultRecordRange = ObserveDefaultRecordRangeUseCase(defaultRangeRepository),
            setDefaultRecordRange = SetDefaultRecordRangeUseCase(defaultRangeRepository),
            observeTutorialSeen = ObserveTutorialSeenUseCase(tutorialRepository),
            getTutorialEntryPoint = GetTutorialEntryPointUseCase(tutorialRepository),
            markTutorialSeen = MarkTutorialSeenUseCase(tutorialRepository),
            recommendTutorialDates = RecommendTutorialDatesUseCase(photoSource, calendarSource),
            homeOverlayTurn = homeOverlayTurn,
            tutorialReplayRequests = tutorialReplayRequests,
            clock = clock,
            retentionConfig = SourceItemRetentionConfig(retentionDays),
            collectionLabAccessGate = { isCollectionLabAccessible },
        )

    private class FakeTutorialRepository(
        seen: Boolean,
    ) : TutorialRepository {
        val seen = MutableStateFlow(seen)

        override fun observeSeen(tutorial: Tutorial): Flow<Boolean> = this.seen

        var restarted = false

        override suspend fun markSeen(tutorial: Tutorial) {
            seen.value = true
            restarted = false
        }

        override suspend fun resetAll() {
            seen.value = false
            restarted = false
        }

        override suspend fun restartAll() {
            seen.value = false
            restarted = true
        }

        override suspend fun isRestarted(tutorial: Tutorial): Boolean = restarted
    }

    private class FakeDefaultRecordRangeRepository : DefaultRecordRangeRepository {
        val saved = MutableStateFlow(DefaultRecordRange.INITIAL)
        var saveCount = 0
        var saveFailure: Throwable? = null

        /** 채우면 완료될 때까지 첫 값을 내보내지 않는다. 저장소가 늦게 읽히는 경우를 만든다. */
        var readGate: CompletableDeferred<Unit>? = null

        override val range: Flow<DefaultRecordRange> =
            flow {
                readGate?.await()
                emitAll(saved)
            }

        override suspend fun setRange(range: DefaultRecordRange) {
            saveFailure?.let { throw it }
            saveCount++
            saved.value = range
        }
    }

    private class FakeDraftRepository : TimelineDraftRepository {
        var createCount = 0
        var createFailure: Throwable? = null
        var createdItems: List<SourceItem> = emptyList()

        /** 값을 넣으면 그때까지 `createDraft` 가 응답하지 않는다. 제출 대기 구간을 재현한다. */
        var createGate: CompletableDeferred<Unit>? = null

        /** 서버 생성 가능 확인. 기본은 만들 수 있다. */
        var creatable: (List<SourceItem>) -> Boolean = { true }
        val checkedItems = mutableListOf<List<SourceItem>>()

        override suspend fun isCreatable(
            items: List<SourceItem>,
            zone: ZoneId,
        ): Boolean {
            checkedItems += items
            return creatable(items)
        }

        override suspend fun uploadPhotos(clientPhotoUris: List<String>): List<String> =
            clientPhotoUris.mapIndexed { index, _ -> "uploaded-$index.jpg" }

        override suspend fun createDraft(
            recordDate: LocalDate,
            zone: ZoneId,
            window: RecordDateWindow,
            items: List<SourceItem>,
            uploadedPhotoFilenames: Map<String, String>,
        ): DraftTaskHandle {
            createCount++
            createdItems = items
            createGate?.await()
            createFailure?.let { throw it }
            return DraftTaskHandle("task-$createCount")
        }

        override suspend fun getDraftStatus(taskId: String): DraftTaskSnapshot = throw UnsupportedOperationException()
    }

    private class FakeCreditRepository : CreditRepository {
        var remaining = 60
        var cost = 1
        var failure: Throwable? = null

        /** 채우면 완료될 때까지 잔액을 주지 않는다. 확인창이 크레딧을 기다리는 사이를 만든다. */
        var gate: CompletableDeferred<Unit>? = null

        override suspend fun getRemainingCredits(): Int {
            gate?.await()
            failure?.let { throw it }
            return remaining
        }

        override suspend fun getCosts(): CreditCosts = CreditCosts(timelineCreation = cost)
    }

    /**
     * CTA 를 누르고, 확인 다이얼로그가 새로 뜨면 [confirmDialog] 의 답을 인텐트로 보낸다.
     * [ConfirmAnswer.HOLD] 면 다이얼로그를 띄운 채로 둔다.
     */
    private fun TestScope.createDraft(viewModel: HomeViewModel) {
        val before = viewModel.state.value.createConfirm
        viewModel.sendIntent(HomeUiIntent.CreateDraft)
        runCurrent()
        val confirm = viewModel.state.value.createConfirm ?: return
        // 이미 떠 있던 다이얼로그는 새로 뜬 것이 아니다.
        if (confirm === before) return
        confirmDialog.shown += confirm
        when (confirmDialog.answer) {
            ConfirmAnswer.CREATE -> viewModel.sendIntent(HomeUiIntent.ConfirmCreateDraft)
            ConfirmAnswer.CANCEL -> viewModel.sendIntent(HomeUiIntent.DismissCreateConfirm)
            ConfirmAnswer.HOLD -> return
        }
        runCurrent()
    }

    private enum class ConfirmAnswer { CREATE, CANCEL, HOLD }

    /** 로딩 화면에서 홈으로 돌아왔다. 로딩 화면이 사라지며 알리는 것과 같다. */
    private fun TestScope.leaveLoading() {
        submissionStore.setLoadingShown(false)
        runCurrent()
    }

    /** 뜬 확인 다이얼로그를 기록하고 무엇으로 답할지 정해 둔다. */
    private class ConfirmDialogRecorder {
        var answer: ConfirmAnswer = ConfirmAnswer.CREATE
        val shown = mutableListOf<DraftCreateConfirm>()
    }

    private class FakeHomeTermsCoordinator : TermsAgreementCoordinator {
        var isLocationAgreed = false

        override val loginGate: StateFlow<TermsGateState> = MutableStateFlow(TermsGateState.Satisfied)

        override fun refresh() = Unit

        override suspend fun requirementOf(stage: TermStage): Result<TermStageRequirement> =
            Result.success(
                TermStageRequirement(
                    stage = stage,
                    items =
                        stage.requiredTypes.map { type ->
                            TermRequirement(document(type), isAgreed = isLocationAgreed)
                        },
                ),
            )

        override suspend fun documentOf(type: TermType): TermDocument = document(type)

        override suspend fun agree(documents: List<TermDocument>): Result<Unit> = Result.success(Unit)

        private fun document(type: TermType) =
            TermDocument(
                termType = type,
                version = "1.0",
                title = type.name,
                contentUrl = "https://laimory.app/terms/${type.name}/1.0",
            )
    }

    private class FakeHomeAddressResolver : LocationAddressResolver {
        var answer: ResolvedAddress? = null
        var resolveCount = 0

        override suspend fun resolve(
            latitude: Double,
            longitude: Double,
        ): ResolvedAddress? {
            resolveCount++
            return answer
        }
    }

    private object NoOpStayAddressRepository : StayAddressRepository {
        override suspend fun updateAddress(
            rawId: String,
            address: ResolvedAddress,
        ): Boolean = true
    }

    private fun pastTimeline(
        dailyRecordId: Long,
        date: LocalDate = LocalDate.of(2026, 7, 27),
        emotion: TimelineEmotion? = TimelineEmotion.HAPPY,
        events: List<TimelineEvent> =
            listOf(
                TimelineEvent(
                    timelineEventId = 41L,
                    eventType = TimelineEventType.MEAL,
                    startAt = LocalDateTime.of(2026, 7, 27, 12, 0),
                    endAt = null,
                    title = "점심",
                    subtitle = "파스타",
                    memo = null,
                    question = null,
                    items =
                        listOf(
                            TimelineItem(
                                timelineItemId = 51L,
                                itemType = TimelineItemType.PHOTO,
                                rawId = "photo-raw-1",
                                startAt = null,
                                endAt = null,
                                photoUrl = "https://cdn/photo.jpg",
                            ),
                        ),
                ),
            ),
    ) = DailyTimeline(
        dailyRecordId = dailyRecordId,
        recordDate = date,
        emotion = emotion,
        events = events,
    )

    private fun photoItem(
        timelineItemId: Long,
        startAt: LocalDateTime?,
        photoUrl: String,
    ) = TimelineItem(
        timelineItemId = timelineItemId,
        itemType = TimelineItemType.PHOTO,
        rawId = "photo-raw-$timelineItemId",
        startAt = startAt,
        endAt = null,
        photoUrl = photoUrl,
    )

    @Test
    fun `위치 약관 동의가 없으면 주소를 해석하지 않는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            // Geocoder 는 좌표를 기기 밖으로 보낸다. 동의 없이 부르지 않는다.
            addressResolver.answer = ResolvedAddress(line = "대한민국 경기도 오산시 원동 123", city = "오산시", district = "원동")
            sourceRepository.items.value = listOf(todayStay("stay-1"))
            val viewModel = createViewModel()
            runCurrent()

            viewModel.sendIntent(HomeUiIntent.RefreshLocationConsent)
            runCurrent()

            assertFalse(viewModel.state.value.isLocationConsentGranted)
            assertEquals(0, addressResolver.resolveCount)
            assertNull(viewModel.state.value.summary.stayPlace?.label)
        }

    @Test
    fun `동의가 있으면 가장 오래 머문 곳의 층위를 채우고 같은 항목을 다시 묻지 않는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            termsCoordinator.isLocationAgreed = true
            addressResolver.answer = ResolvedAddress(line = "대한민국 경기도 오산시 원동 123", city = "오산시", district = "원동")
            sourceRepository.items.value = listOf(todayStay("stay-1"))
            val viewModel = createViewModel()
            runCurrent()

            viewModel.sendIntent(HomeUiIntent.RefreshLocationConsent)
            runCurrent()

            assertTrue(viewModel.state.value.isLocationConsentGranted)
            assertEquals("오산시 원동", viewModel.state.value.summary.stayPlace?.label)

            // 복귀마다 재판정하므로 같은 항목을 반복해서 물으면 Geocoder 를 계속 때린다.
            repeat(3) { viewModel.sendIntent(HomeUiIntent.RefreshLocationConsent) }
            runCurrent()

            assertEquals(1, addressResolver.resolveCount)
        }

    @Test
    fun `동의 판정이 수집보다 먼저 와도 주소를 채운다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            // 복귀 시점에는 아직 수집이 안 실려 머문 곳이 없다. 그때 한 번만 묻고 말면
            // 뒤늦게 실려 들어온 체류의 주소가 영영 안 채워진다.
            termsCoordinator.isLocationAgreed = true
            addressResolver.answer = ResolvedAddress(line = "대한민국 경기도 오산시 원동 123", city = "오산시", district = "원동")
            val viewModel = createViewModel()
            runCurrent()
            viewModel.sendIntent(HomeUiIntent.RefreshLocationConsent)
            runCurrent()
            assertEquals(0, addressResolver.resolveCount)

            sourceRepository.items.value = listOf(todayStay("stay-1"))
            runCurrent()

            assertEquals("오산시 원동", viewModel.state.value.summary.stayPlace?.label)
            assertEquals(1, addressResolver.resolveCount)
        }

    @Test
    fun `계정이 바뀌면 이전 계정의 위치 동의로 주소를 해석하지 않는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            // 이 ViewModel 은 Activity 범위라 계정 경계를 넘어 살아남는다. 판정값만 남으면
            // 새 계정이 동의하지 않았는데도 원천 갱신이 그 값을 보고 Geocoder 를 부른다.
            termsCoordinator.isLocationAgreed = true
            addressResolver.answer = ResolvedAddress(line = "대한민국 경기도 오산시 원동 123", city = "오산시", district = "원동")
            sourceRepository.items.value = listOf(todayStay("stay-1"))
            val viewModel = createViewModel()
            runCurrent()
            viewModel.sendIntent(HomeUiIntent.RefreshLocationConsent)
            runCurrent()
            assertEquals(1, addressResolver.resolveCount)

            // 로그아웃·재로그인. 새 계정은 아직 동의하지 않았다.
            termsCoordinator.isLocationAgreed = false
            sessionStore.clearAll()
            runCurrent()

            assertFalse(viewModel.state.value.isLocationConsentGranted)

            // 새 계정의 판정이 끝나기 전에 들어온 원천 갱신이 이전 판정을 쓰면 안 된다.
            sourceRepository.items.value = listOf(todayStay("stay-1"), todayStay("stay-2"))
            runCurrent()

            assertEquals(1, addressResolver.resolveCount)
        }

    @Test
    fun `권한 도트는 화면이 넘긴 값을 그대로 담는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createViewModel()
            runCurrent()

            viewModel.sendIntent(
                HomeUiIntent.RefreshSourcePermissions(
                    photo = DataSourceStatus.LIMITED,
                    calendar = DataSourceStatus.DENIED,
                    location = DataSourceStatus.GRANTED,
                    notification = DataSourceStatus.UNSUPPORTED,
                ),
            )
            runCurrent()

            val permissions = viewModel.state.value.permissions
            // 일부 허용·미지원을 `꺼짐` 으로 뭉치지 않는다.
            assertEquals(DataSourceStatus.LIMITED, permissions.photo)
            assertEquals(DataSourceStatus.DENIED, permissions.calendar)
            assertEquals(DataSourceStatus.GRANTED, permissions.location)
            assertEquals(DataSourceStatus.UNSUPPORTED, permissions.notification)
        }

    @Test
    fun `지난 기록은 전용 화면으로 보낸다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            // 목록·동기화는 홈이 더 갖지 않는다.
            val viewModel = createViewModel()
            runCurrent()

            viewModel.sendIntent(HomeUiIntent.OpenPastRecords)
            runCurrent()

            assertEquals(listOf<Page>(PastRecordsPage), navigationHelper.destinations)
        }

    @Test
    fun `원천 카드는 유형 상세로 가고 사진만 시트를 연다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            sourceRepository.items.value = listOf(todayItem("cal-1"))
            val viewModel = createViewModel()
            runCurrent()

            viewModel.sendIntent(HomeUiIntent.OpenSourceDetail(HomeSourceKind.CALENDAR))
            runCurrent()

            assertEquals(listOf<Page>(DraftConsentDetailPage("CALENDAR")), navigationHelper.destinations)
        }

    @Test
    fun `완성된 날도 원천 상세를 열고 상세는 읽기 전용으로 받는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val today = LocalDate.now(ZoneId.systemDefault())
            sourceRepository.items.value = listOf(todayItem("cal-1"))
            recordRepository.dailyRecordByDate =
                mapOf(today to pastTimeline(dailyRecordId = 1L, date = today).copy(status = DailyRecordStatus.SAVED))
            val viewModel = createViewModel()
            runCurrent()
            viewModel.sendIntent(HomeUiIntent.RefreshRecordState)
            runCurrent()
            assertEquals(DraftCreationStatus.SUCCESS, viewModel.state.value.timelineButtonStatus)

            viewModel.sendIntent(HomeUiIntent.OpenSourceDetail(HomeSourceKind.CALENDAR))
            runCurrent()

            assertEquals(listOf<Page>(DraftConsentDetailPage("CALENDAR")), navigationHelper.destinations)
            assertTrue(sessionStore.isSelectionReadOnly.value)
        }

    @Test
    fun `만들 수 있는 날은 상세가 선택을 바꿀 수 있다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            sourceRepository.items.value = listOf(todayItem("cal-1"))
            createViewModel()
            runCurrent()

            assertFalse(sessionStore.isSelectionReadOnly.value)
        }

    @Test
    fun `생성 중에도 원천 상세를 열고 상세는 읽기 전용으로 받는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            // 무엇을 보냈는지는 만드는 중에도 볼 수 있어야 한다. 바꾸는 것만 막는다.
            sourceRepository.items.value = listOf(todayItem("cal-1"))
            val viewModel = createViewModel()
            runCurrent()
            draftTaskCoordinator.emitProcessing(LocalDate.now(ZoneId.systemDefault()))
            runCurrent()

            viewModel.sendIntent(HomeUiIntent.OpenSourceDetail(HomeSourceKind.CALENDAR))
            runCurrent()

            assertEquals(listOf<Page>(DraftConsentDetailPage("CALENDAR")), navigationHelper.destinations)
            assertTrue(sessionStore.isSelectionReadOnly.value)
        }

    @Test
    fun `생성 중에도 사진 시트는 열리지만 선택을 바꾸지 않고 날짜도 그대로다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val today = LocalDate.now(ZoneId.systemDefault())
            photoSource.candidates = listOf(todayPhotoCandidate(1L))
            val viewModel = createViewModel()
            runCurrent()
            draftTaskCoordinator.emitProcessing(today)
            runCurrent()
            val date = viewModel.state.value.selectedDate

            viewModel.sendIntent(HomeUiIntent.OpenSourceDetail(HomeSourceKind.PHOTO))
            viewModel.sendIntent(HomeUiIntent.ResolvePhotoAccess(granted = true))
            runCurrent()
            assertTrue(viewModel.state.value.isPhotoSheetVisible)

            viewModel.sendIntent(HomeUiIntent.TogglePhoto(mediaStoreId = 1L))
            runCurrent()
            assertEquals(emptySet<Long>(), viewModel.state.value.pendingPhotoIds)

            viewModel.sendIntent(HomeUiIntent.ShowDatePicker)
            runCurrent()
            assertNull(viewModel.state.value.datePicker)
            assertEquals(date, viewModel.state.value.selectedDate)
        }

    @Test
    fun `완성된 날 사진 시트는 열리지만 선택을 바꾸지 않는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val today = LocalDate.now(ZoneId.systemDefault())
            photoSource.candidates = listOf(todayPhotoCandidate(1L))
            recordRepository.dailyRecordByDate =
                mapOf(today to pastTimeline(dailyRecordId = 1L, date = today).copy(status = DailyRecordStatus.SAVED))
            val viewModel = createViewModel()
            runCurrent()
            viewModel.sendIntent(HomeUiIntent.RefreshRecordState)
            runCurrent()

            viewModel.sendIntent(HomeUiIntent.ResolvePhotoAccess(granted = true))
            runCurrent()
            assertTrue(viewModel.state.value.isPhotoSheetVisible)

            viewModel.sendIntent(HomeUiIntent.TogglePhoto(mediaStoreId = 1L))
            runCurrent()
            assertEquals(emptySet<Long>(), viewModel.state.value.pendingPhotoIds)

            viewModel.sendIntent(HomeUiIntent.DismissPhotoSheet)
            runCurrent()
            assertFalse(viewModel.state.value.isPhotoSheetVisible)
            assertEquals(emptySet<Long>(), viewModel.state.value.selectedPhotoIds)
        }

    @Test
    fun `홈이 스냅샷을 상시로 유지해 CTA 전에도 상세가 볼 것이 있다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            // 종전에는 CTA 를 눌러야 스냅샷이 생겨 카드에서 상세를 열 수 없었다.
            sourceRepository.items.value = listOf(todayItem("cal-1"))
            val viewModel = createViewModel()
            runCurrent()

            assertNotNull(sessionStore.selection.value)
            assertNull(sessionStore.preparation.value)
            // 상시 스냅샷이 있어도 CTA 는 막히지 않는다.
            createDraft(viewModel)
            assertEquals(1, confirmDialog.shown.size)
        }

    @Test
    fun `제외한 항목은 홈 본문 전송 예정 수에서 빠진다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            sourceRepository.items.value = listOf(todayItem("cal-1"), todayItem("cal-2"))
            val viewModel = createViewModel()
            runCurrent()
            assertEquals(2, viewModel.state.value.summary.calendar.sending)

            sessionStore.toggleExcluded("cal-2")
            sourceRepository.items.value = listOf(todayItem("cal-1"), todayItem("cal-2"), todayItem("cal-3"))
            runCurrent()

            val calendar = viewModel.state.value.summary.calendar
            assertEquals(3, calendar.candidate)
            assertEquals(2, calendar.sending)
        }

    @Test
    fun `위치 전송을 끄면 홈 건수도 곧바로 줄어든다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            // 카드의 `M개 중 N개` 가 실제 제출과 다른 규칙으로 세면, 0건을 보내면서 카드는
            // `1개 중 1개` 라고 적는다. 상세는 스토어만 바꾸고 돌아오므로 그 변화도 받아야 한다.
            sourceRepository.items.value = listOf(todayStay("stay-1"), todayItem("calendar"))
            val viewModel = createViewModel()
            runCurrent()
            assertEquals(1, viewModel.state.value.summary.location.sending)

            sessionStore.setLocationSendEnabled(false)
            runCurrent()

            assertEquals(1, viewModel.state.value.summary.location.candidate)
            assertEquals(0, viewModel.state.value.summary.location.sending)
            // 다른 유형은 그대로다.
            assertEquals(1, viewModel.state.value.summary.calendar.sending)
        }

    // --- 만들기 즉시 로딩 이동 ---

    @Test
    fun `만들기를 누르면 서버 응답을 기다리지 않고 로딩 화면으로 가고 사진·건수를 먼저 넣는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            sourceRepository.items.value = listOf(todayItem("calendar"))
            val gate = CompletableDeferred<Unit>()
            draftRepository.createGate = gate
            val viewModel = createViewModel()
            runCurrent()

            createDraft(viewModel)

            assertEquals(listOf<Page>(DraftLoadingPage), navigationHelper.destinations)
            val session = loadingSessionStore.session.value
            assertNull(session?.taskId)
            assertEquals(1, session?.calendarCount)
            assertNotNull(session?.submittedAt)
            assertTrue(submissionStore.submission.value is DraftSubmission.Submitting)
            assertTrue(viewModel.state.value.isSubmitting)
            // 로딩에서 뒤로 나오면 제작중으로 보여 다시 들어갈 수 있다.
            assertEquals(DraftCreationStatus.PROCESSING, viewModel.state.value.timelineButtonStatus)

            gate.complete(Unit)
            runCurrent()

            assertEquals("task-1", loadingSessionStore.session.value?.taskId)
            assertEquals(DraftSubmission.Idle, submissionStore.submission.value)
            assertFalse(viewModel.state.value.isSubmitting)
            assertEquals(listOf<Page>(DraftLoadingPage), navigationHelper.destinations)
        }

    @Test
    fun `요청이 실패하면 실패를 남기고 돌아간 뒤의 처리는 홈이 보일 때 한다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            draftRepository.createFailure = ApiException.ServerException(rawCode = 500)
            sourceRepository.items.value = listOf(todayItem("calendar"))
            val viewModel = createViewModel()
            runCurrent()

            createDraft(viewModel)

            // 로딩 화면이 떠 있는 동안은 그 화면이 안내한다. 홈은 꺼내 갈 실패가 없다고 본다.
            assertTrue(submissionStore.submission.value is DraftSubmission.Failed)
            assertFalse(viewModel.state.value.hasPendingSubmitFailure)
            assertFalse(viewModel.state.value.isSubmitting)
            assertEquals(DraftCreationStatus.IDLE, viewModel.state.value.draftStatus)

            leaveLoading()
            assertTrue(viewModel.state.value.hasPendingSubmitFailure)
            viewModel.sendIntent(HomeUiIntent.ConsumeSubmitFailure)
            runCurrent()

            assertEquals(DraftCreationStatus.FAILED, viewModel.state.value.draftStatus)
            assertEquals("초안 생성 요청을 보내지 못했어요.", viewModel.state.value.draftMessage)
            assertEquals(DraftSubmission.Idle, submissionStore.submission.value)
            assertFalse(viewModel.state.value.hasPendingSubmitFailure)
            assertNull(loadingSessionStore.session.value)
        }

    @Test
    fun `무응답으로 끊기면 무응답으로 기록하고 돌아간 뒤 서버 기록 상태를 다시 읽는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            // 초안 생성 POST 에 멱등 키가 없어 서버는 받았을 수 있다. 홈 CTA 는 서버 판정이라 다시 읽어야 맞다.
            draftRepository.createFailure = SocketTimeoutException()
            sourceRepository.items.value = listOf(todayItem("calendar"))
            val viewModel = createViewModel()
            runCurrent()
            createDraft(viewModel)
            val failed = analyticsHelper.logged.filterIsInstance<AnalyticsEvent.TimelineCreateRequestFailed>().single()
            assertEquals(AnalyticsFailureCode.TIMEOUT, failed.failureCode)
            assertEquals(DraftSubmitFailureKind.TIMEOUT, (submissionStore.submission.value as DraftSubmission.Failed).kind)
            val before = recordRepository.dailyRecordCallCount

            leaveLoading()
            viewModel.sendIntent(HomeUiIntent.ConsumeSubmitFailure)
            runCurrent()

            assertTrue(recordRepository.dailyRecordCallCount > before)
        }

    @Test
    fun `약관 동의가 필요하면 돌아간 뒤 약관 화면으로 간다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            draftRepository.createFailure = ApiException.ClientException(rawCode = 403, errorCode = -3001, message = "약관")
            sourceRepository.items.value = listOf(todayItem("calendar"))
            val viewModel = createViewModel()
            runCurrent()
            createDraft(viewModel)
            assertEquals(listOf<Page>(DraftLoadingPage), navigationHelper.destinations)

            leaveLoading()
            viewModel.sendIntent(HomeUiIntent.ConsumeSubmitFailure)
            runCurrent()

            assertTrue(navigationHelper.destinations.last() is StageTermsPage)
        }

    @Test
    fun `로딩 화면이 떠 있는 동안에는 홈이 실패를 꺼내 가지 않는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            // 오프라인이면 실패가 로딩으로 넘어가는 전환 중에 온다. 그때는 홈도 그려져 있어 홈이 먼저 꺼내 가면
            // 로딩 화면은 안내할 실패를 잃고 연출에 멈춘다.
            draftRepository.createFailure = ApiException.NetworkException()
            sourceRepository.items.value = listOf(todayItem("calendar"))
            val viewModel = createViewModel()
            runCurrent()
            createDraft(viewModel)

            viewModel.sendIntent(HomeUiIntent.ConsumeSubmitFailure)
            runCurrent()

            val failed = submissionStore.submission.value as DraftSubmission.Failed
            assertEquals(DraftSubmitFailureKind.NETWORK, failed.kind)
            assertEquals(DraftCreationStatus.IDLE, viewModel.state.value.draftStatus)
        }

    @Test
    fun `보내는 중에 연결이 끊겨 실패하면 돌아온 홈에서 실패 카드 없이 스낵바로 알리고 서버 기록을 다시 읽는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            draftRepository.createFailure = ApiException.NetworkException()
            sourceRepository.items.value = listOf(todayItem("calendar"))
            val viewModel = createViewModel()
            val effects = mutableListOf<HomeUiSideEffect>()
            backgroundScope.launch { viewModel.sideEffect.collect { effects += it } }
            runCurrent()
            createDraft(viewModel)
            // 응답을 읽다 끊겨도 같은 예외다. 서버가 받아 만들고 있을 수 있어 CTA 를 서버 판정으로 되돌려야 한다.
            val before = recordRepository.dailyRecordCallCount

            leaveLoading()
            viewModel.sendIntent(HomeUiIntent.ConsumeSubmitFailure)
            runCurrent()

            assertTrue(recordRepository.dailyRecordCallCount > before)
            assertEquals(DraftCreationStatus.IDLE, viewModel.state.value.draftStatus)
            assertEquals(
                listOf<HomeUiSideEffect>(HomeUiSideEffect.ShowSnackbar("인터넷에 연결되어 있지 않아요. 연결을 확인하고 다시 시도해 주세요.")),
                effects,
            )
        }

    @Test
    fun `확인 다이얼로그가 떠 있는 동안 연결이 끊기면 만들기에서 로딩으로 가지 않고 홈에서 알린다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            sourceRepository.items.value = listOf(todayItem("calendar"))
            confirmDialog.answer = ConfirmAnswer.HOLD
            val viewModel = createViewModel()
            val effects = mutableListOf<HomeUiSideEffect>()
            backgroundScope.launch { viewModel.sideEffect.collect { effects += it } }
            runCurrent()
            createDraft(viewModel)
            assertNotNull(viewModel.state.value.createConfirm)

            isNetworkConnected = false
            viewModel.sendIntent(HomeUiIntent.ConfirmCreateDraft)
            runCurrent()

            assertNull(viewModel.state.value.createConfirm)
            assertTrue(navigationHelper.destinations.isEmpty())
            assertEquals(0, draftRepository.createCount)
            assertNull(sessionStore.preparation.value)
            assertEquals(DraftSubmission.Idle, submissionStore.submission.value)
            assertEquals(
                listOf<HomeUiSideEffect>(HomeUiSideEffect.ShowSnackbar("인터넷에 연결되어 있지 않아요. 연결을 확인하고 다시 시도해 주세요.")),
                effects,
            )
            val failed = analyticsHelper.logged.filterIsInstance<AnalyticsEvent.TimelineCreateRequestFailed>().single()
            assertEquals(AnalyticsFailureCode.NETWORK, failed.failureCode)
        }

    @Test
    fun `인터넷 연결이 없으면 확인 다이얼로그 없이 홈에서 바로 알린다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            isNetworkConnected = false
            sourceRepository.items.value = listOf(todayItem("calendar"))
            val viewModel = createViewModel()
            val effect = async { viewModel.sideEffect.first() }
            runCurrent()

            createDraft(viewModel)

            assertNull(viewModel.state.value.createConfirm)
            assertTrue(navigationHelper.destinations.isEmpty())
            assertEquals(0, draftRepository.createCount)
            assertEquals(
                HomeUiSideEffect.ShowSnackbar("인터넷에 연결되어 있지 않아요. 연결을 확인하고 다시 시도해 주세요."),
                effect.await(),
            )
        }

    @Test
    fun `계정이 바뀌면 보내던 요청을 끊고 그 뒤에 온 이전 계정의 결과를 남기지 않는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            // 이전 계정의 약관 실패가 새 계정 홈에 남으면 새 계정을 약관 화면으로 보낸다.
            draftRepository.createFailure = ApiException.ClientException(rawCode = 403, errorCode = -3001, message = "약관")
            val gate = CompletableDeferred<Unit>()
            draftRepository.createGate = gate
            sourceRepository.items.value = listOf(todayItem("calendar"))
            val viewModel = createViewModel()
            runCurrent()
            createDraft(viewModel)
            assertTrue(viewModel.state.value.isSubmitting)

            sessionStore.clearAll()
            runCurrent()
            gate.complete(Unit)
            runCurrent()

            assertEquals(DraftSubmission.Idle, submissionStore.submission.value)
            assertFalse(viewModel.state.value.isSubmitting)
            assertTrue(analyticsHelper.logged.filterIsInstance<AnalyticsEvent.TimelineCreateRequestFailed>().isEmpty())
        }

    @Test
    fun `남은 실패가 없으면 꺼내도 아무 일이 없다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createViewModel()
            runCurrent()

            viewModel.sendIntent(HomeUiIntent.ConsumeSubmitFailure)
            runCurrent()

            assertEquals(DraftCreationStatus.IDLE, viewModel.state.value.draftStatus)
            assertTrue(navigationHelper.destinations.isEmpty())
        }

    @Test
    fun `제출 응답을 기다리는 동안 날짜를 바꿀 수 없다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            // 요청은 이미 확정한 스냅샷으로 진행된다. 그동안 날짜를 바꾸면 성공했을 때 방금 고른
            // 날이 아니라 이전 날의 로딩으로 간다.
            val today = LocalDate.now(ZoneId.systemDefault())
            sourceRepository.items.value = listOf(todayItem("calendar"))
            confirmDialog.answer = ConfirmAnswer.CREATE
            val gate = CompletableDeferred<Unit>()
            draftRepository.createGate = gate
            val viewModel = createViewModel()
            runCurrent()

            createDraft(viewModel)
            assertTrue(viewModel.state.value.isSubmitting)

            viewModel.selectDate(today.minusDays(1))
            viewModel.sendIntent(HomeUiIntent.OpenPhotoSheet)
            runCurrent()

            assertEquals(today, viewModel.state.value.selectedDate)
            assertFalse(viewModel.state.value.isPhotoSheetVisible)

            gate.complete(Unit)
            runCurrent()

            assertFalse(viewModel.state.value.isSubmitting)
        }

    private fun todayStay(id: String): SourceItem {
        val zone = ZoneId.systemDefault()
        val start = LocalDate.now(zone).atTime(13, 0).atZone(zone).toInstant()
        return SourceItem(
            rawId = id,
            startAt = start,
            endAt = start.plusSeconds(3_600),
            timeZoneId = zone,
            payload = StayPayload(latitude = 37.5, longitude = 126.9),
            sourceName = SourceName.LOCATION_PROVIDER,
            sourceKey = id,
            collectedAt = start,
        )
    }

    private fun todayItem(id: String): SourceItem {
        val zone = ZoneId.systemDefault()
        val instant = LocalDate.now(zone).atTime(12, 0).atZone(zone).toInstant()
        return SourceItem(
            rawId = id,
            startAt = instant,
            endAt = null,
            timeZoneId = zone,
            payload = CalendarPayload("일정", null, null, false),
            sourceName = SourceName.CALENDAR_PROVIDER,
            sourceKey = id,
            collectedAt = instant,
        )
    }

    /** 오늘 09:00 일정. 테스트 시계(정오)보다 앞이라 지금까지만 읽는 조회에도 들어온다. */
    private fun todayCalendarEvent(
        id: String,
        hour: Int = 9,
    ): SourceItem {
        val zone = ZoneId.systemDefault()
        val start = LocalDate.now(zone).atTime(hour, 0).atZone(zone).toInstant()
        return SourceItem(
            rawId = id,
            startAt = start,
            endAt = start.plusSeconds(3_600),
            timeZoneId = zone,
            payload = CalendarPayload("회의", null, null, false),
            sourceName = SourceName.CALENDAR_PROVIDER,
            sourceKey = id,
            collectedAt = start,
        )
    }

    private fun calendarAllDayEvent(
        id: String,
        date: LocalDate,
    ): SourceItem {
        val zone = ZoneId.systemDefault()
        val start = date.atStartOfDay(zone).toInstant()
        return SourceItem(
            rawId = id,
            startAt = start,
            endAt = date.plusDays(1).atStartOfDay(zone).toInstant(),
            timeZoneId = zone,
            payload = CalendarPayload("휴가", null, null, true),
            sourceName = SourceName.CALENDAR_PROVIDER,
            sourceKey = id,
            collectedAt = start,
        )
    }

    private fun todayHealthItem(
        id: String,
        metric: HealthPayload.Metric,
    ): SourceItem {
        val zone = ZoneId.systemDefault()
        val instant = LocalDate.now(zone).atTime(12, 0).atZone(zone).toInstant()
        return SourceItem(
            rawId = id,
            startAt = instant,
            endAt = null,
            timeZoneId = zone,
            payload = HealthPayload(metric, 100.0, "count"),
            sourceName = SourceName.HEALTH_CONNECT,
            sourceKey = id,
            collectedAt = instant,
        )
    }

    private fun todayPhotoItem(id: Long): SourceItem {
        val zone = ZoneId.systemDefault()
        val instant = LocalDate.now(zone).atTime(12, 0).atZone(zone).toInstant()
        return SourceItem(
            rawId = "staged-photo-$id",
            startAt = instant,
            endAt = null,
            timeZoneId = zone,
            payload =
                PhotoPayload(
                    fileName = "photo-$id.jpg",
                    clientPhotoUri = "content://photo/$id",
                    latitude = null,
                    longitude = null,
                    description = null,
                ),
            sourceName = SourceName.MEDIA_STORE,
            sourceKey = id.toString(),
            collectedAt = instant,
        )
    }

    private fun todayPhotoCandidate(id: Long): PhotoCandidate {
        val zone = ZoneId.systemDefault()
        return PhotoCandidate(
            id = id,
            contentUri = "content://photo/$id",
            takenAt = LocalDate.now(zone).atTime(12, 0).atZone(zone).toInstant().plusSeconds(id),
        )
    }

    /** 자동 수집은 홈 테스트의 관심사가 아니라 곧장 통과시킨다. 호출 여부만 센다. */
    private class FakeAutoCollectionCoordinator : AutoCollectionCoordinator {
        var refreshCount = 0
            private set
        var result = AutoCollectionResult()

        override suspend fun refresh(timeoutMillis: Long?): AutoCollectionResult {
            refreshCount++
            return result
        }

        override fun discard() = Unit
    }

    private data object NoOpGlobalLoadingHelper : GlobalLoadingHelper {
        override val activeKeys: StateFlow<Set<String>> = MutableStateFlow(emptySet())

        override suspend fun <T> withLoading(
            key: String,
            block: suspend () -> T,
        ): T = block()
    }

    private class FakeSourceItemRepository : SourceItemRepository {
        val items = MutableStateFlow<List<SourceItem>>(emptyList())

        override suspend fun addAll(items: List<SourceItem>): Int = 0

        override suspend fun upsertAll(items: List<SourceItem>): Int = 0

        override fun observeAll(): Flow<List<SourceItem>> = items

        /** 실제 구현과 같은 겹침 규칙으로 걸러 준다 — 스냅샷 확정이 이 조회 결과를 쓴다. */
        override suspend fun getInWindow(
            start: Instant,
            end: Instant,
        ): List<SourceItem> =
            items.value.filter { item ->
                val itemEnd = item.endAt
                if (itemEnd == null) {
                    item.startAt >= start && item.startAt < end
                } else {
                    item.startAt < end && itemEnd > start
                }
            }

        override suspend fun getLatestCollectedAt(itemType: ItemType): Instant? = null

        override suspend fun deleteExpired(cutoff: Instant): Int = 0

        override suspend fun clear(itemType: ItemType) = Unit
    }

    private class FakeCalendarSource : CalendarSource {
        var events: List<SourceItem> = emptyList()
        var failure: Throwable? = null
        val requestedWindows = mutableListOf<RecordDateWindow>()
        val changes = MutableSharedFlow<Unit>()

        /** false 면 권한 없이 등록한 것처럼 관찰이 신호 없이 곧장 끝난다. */
        var isObservable = true

        override suspend fun eventsIn(window: RecordDateWindow): List<SourceItem> {
            requestedWindows += window
            failure?.let { throw it }
            return events.filter(window::contains)
        }

        override fun changes(): Flow<Unit> =
            flow {
                if (isObservable) emitAll(changes)
            }
    }

    private class FakePhotoSource : PhotoSource {
        var candidates: List<PhotoCandidate> = emptyList()
        var unavailableIds: Set<Long> = emptySet()
        val candidateGates = ArrayDeque<CompletableDeferred<List<PhotoCandidate>>>()
        val requestedWindows = mutableListOf<RecordDateWindow>()
        val collectedRequests = mutableListOf<List<Long>>()

        override suspend fun photosIn(window: RecordDateWindow): List<PhotoCandidate> {
            requestedWindows += window
            val response = candidateGates.pollFirst()?.await() ?: candidates
            return response.filter { it.takenAt >= window.start && it.takenAt < window.end }
        }

        /** 튜토리얼 추천이 읽는 직접 찍은 사진. 사진 카드가 읽는 [candidates] 와 따로 둔다. */
        var captured: List<PhotoCandidate> = emptyList()

        override suspend fun capturedPhotosIn(window: RecordDateWindow): List<PhotoCandidate> =
            captured.filter { it.takenAt >= window.start && it.takenAt < window.end }.sortedByDescending { it.takenAt }

        override suspend fun collect(ids: List<Long>): List<SourceItem> {
            collectedRequests += ids
            val zone = ZoneId.systemDefault()
            return ids
                .filterNot(unavailableIds::contains)
                .map { id ->
                    val candidate = candidates.first { it.id == id }
                    SourceItem(
                        rawId = "prepared-photo-$id",
                        startAt = candidate.takenAt,
                        endAt = null,
                        timeZoneId = zone,
                        payload = PhotoPayload("$id.jpg", candidate.contentUri, null, null, null),
                        sourceName = SourceName.MEDIA_STORE,
                        sourceKey = id.toString(),
                        collectedAt = candidate.takenAt,
                    )
                }
        }
    }

    private class FakeTimelineRecordRepository : TimelineRecordRepository {
        var dailyRecords: List<DailyTimeline> = emptyList()
        var dailyRecordsGate: CompletableDeferred<List<DailyTimeline>>? = null
        var dailyRecordsFailure: ApiException? = null
        var dailyRecordsCallCount = 0

        override suspend fun getDailyRecords(): List<DailyTimeline> {
            dailyRecordsCallCount++
            dailyRecordsFailure?.let { throw it }
            return dailyRecordsGate?.await() ?: dailyRecords
        }

        var dailyRecordByDate: Map<LocalDate, DailyTimeline> = emptyMap()
        var dailyRecordCallCount = 0

        /** 값을 넣으면 그때까지 단건 조회가 응답하지 않는다. 조회를 기다리는 구간을 재현한다. */
        var dailyRecordGate: CompletableDeferred<Unit>? = null

        override suspend fun getDailyRecord(recordDate: LocalDate): DailyTimeline {
            dailyRecordCallCount++
            dailyRecordGate?.await()
            return dailyRecordByDate[recordDate] ?: error("준비하지 않은 날짜: $recordDate")
        }

        override suspend fun createEvent(command: CreateTimelineEventCommand): TimelineEvent = error("사용하지 않음")

        override suspend fun updateEvent(command: UpdateTimelineEventCommand): TimelineEvent = error("사용하지 않음")

        override suspend fun updateEventPlace(
            timelineEventId: Long,
            place: String,
            latitude: Double?,
            longitude: Double?,
        ): TimelineEvent = error("사용하지 않음")

        override suspend fun updateEventMemo(
            timelineEventId: Long,
            memo: String?,
        ): TimelineEvent = error("사용하지 않음")

        override suspend fun deleteEvent(timelineEventId: Long) = error("사용하지 않음")

        override suspend fun deleteEventPhoto(
            timelineEventId: Long,
            timelineItemId: Long,
        ) = error("사용하지 않음")

        override suspend fun updateDailyRecordEmotion(
            recordDate: LocalDate,
            emotion: TimelineEmotion,
        ) = Unit

        override suspend fun saveDailyRecord(
            recordDate: LocalDate,
            emotion: TimelineEmotion,
        ) = error("사용하지 않음")

        var monthlyRecords: Map<YearMonth, List<MonthlyDailyRecord>> = emptyMap()
        var monthlyCallCount = 0

        override suspend fun getMonthlyDailyRecords(month: YearMonth): List<MonthlyDailyRecord> {
            monthlyCallCount++
            return monthlyRecords[month].orEmpty()
        }

        override suspend fun deleteDailyRecord(recordDate: LocalDate) = error("사용하지 않음")
    }

    private data object NoOpMessageHelper : MessageHelper {
        override fun send(message: UserMessage) = Unit
    }

    private class FakeDraftTaskCoordinator : DraftTaskCoordinator {
        private val mutableState = MutableStateFlow<DraftTaskTrackingState>(DraftTaskTrackingState.Idle)
        override val state: StateFlow<DraftTaskTrackingState> = mutableState
        override val pendingCompletion: StateFlow<DraftTaskCompletion?> = MutableStateFlow(null)

        override suspend fun consumeCompletion(taskId: String): Boolean = false

        var retryCount = 0
        var discardCount = 0

        override suspend fun start(
            taskId: String,
            recordDate: LocalDate,
        ) {
            mutableState.value =
                DraftTaskTrackingState.Processing(
                    ActiveDraftTask(taskId, recordDate, Instant.EPOCH),
                )
        }

        override suspend fun onForeground() = Unit

        override suspend fun onBackground() = Unit

        override fun refreshFromCompletionSignal(taskId: String) = Unit

        override fun retry() {
            retryCount++
        }

        override fun continueWaiting() = Unit

        override suspend fun discard() {
            discardCount++
            mutableState.value = DraftTaskTrackingState.Idle
        }

        fun emitSuccess(recordDate: LocalDate) {
            mutableState.value =
                DraftTaskTrackingState.Success(
                    task = ActiveDraftTask("task-1", recordDate, Instant.EPOCH),
                    eventCount = 1,
                )
        }

        fun emitProcessing(recordDate: LocalDate) {
            mutableState.value =
                DraftTaskTrackingState.Processing(
                    ActiveDraftTask("task-1", recordDate, Instant.EPOCH),
                )
        }

        fun emitUnavailable(recordDate: LocalDate) {
            mutableState.value =
                DraftTaskTrackingState.Unavailable(
                    ActiveDraftTask("task-1", recordDate, Instant.EPOCH),
                    DraftTaskUnavailableReason.TASK,
                )
        }

        fun emitRetryableError(recordDate: LocalDate) {
            mutableState.value =
                DraftTaskTrackingState.RetryableError(
                    ActiveDraftTask("task-1", recordDate, Instant.EPOCH),
                )
        }
    }

    /** 날짜 경계를 재현하기 위한 조작 가능한 시계. 주입되는 실제 Clock 처럼 UTC 기준이다. */
    private class MutableClock(
        now: LocalDateTime,
    ) : Clock() {
        private var current: Instant = now.atZone(ZoneId.systemDefault()).toInstant()

        fun set(now: LocalDateTime) {
            current = now.atZone(ZoneId.systemDefault()).toInstant()
        }

        override fun getZone(): ZoneId = ZoneId.of("UTC")

        override fun withZone(zone: ZoneId): Clock =
            object : Clock() {
                override fun getZone(): ZoneId = zone

                override fun withZone(other: ZoneId): Clock = this@MutableClock.withZone(other)

                override fun instant(): Instant = this@MutableClock.instant()
            }

        override fun instant(): Instant = current
    }

    private class RecordingNavigationHelper : NavigationHelper {
        val destinations = mutableListOf<Page>()

        override fun navigateTo(page: Page) {
            destinations += page
        }

        override fun replaceRoot(page: Page) = Unit

        override fun navigateToBack() = Unit
    }
}
