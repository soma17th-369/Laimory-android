package com.soma369.laimory.feature.timeline.viewmodel

import com.soma369.laimory.core.domain.coordinator.DraftTaskCoordinator
import com.soma369.laimory.core.domain.coordinator.TutorialReplayRequests
import com.soma369.laimory.core.domain.coordinator.UserProfileCoordinator
import com.soma369.laimory.core.domain.exception.ApiException
import com.soma369.laimory.core.domain.helper.AnalyticsHelper
import com.soma369.laimory.core.domain.helper.MessageHelper
import com.soma369.laimory.core.domain.helper.NavigationHelper
import com.soma369.laimory.core.domain.message.UserMessage
import com.soma369.laimory.core.domain.model.analytics.AnalyticsCompletionOutcome
import com.soma369.laimory.core.domain.model.analytics.AnalyticsDedupeKey
import com.soma369.laimory.core.domain.model.analytics.AnalyticsDedupeKeys
import com.soma369.laimory.core.domain.model.analytics.AnalyticsEntryPoint
import com.soma369.laimory.core.domain.model.analytics.AnalyticsEvent
import com.soma369.laimory.core.domain.model.analytics.AnalyticsFailureCode
import com.soma369.laimory.core.domain.model.analytics.AnalyticsRecordAgeBucket
import com.soma369.laimory.core.domain.model.analytics.AnalyticsRecordDayRelation
import com.soma369.laimory.core.domain.model.analytics.AnalyticsTimelineEditLog
import com.soma369.laimory.core.domain.model.analytics.AnalyticsTimelineEventSummary
import com.soma369.laimory.core.domain.model.analytics.AnalyticsTimelineEventTarget
import com.soma369.laimory.core.domain.model.analytics.AnalyticsTimelineState
import com.soma369.laimory.core.domain.model.analytics.AnalyticsTutorial
import com.soma369.laimory.core.domain.model.analytics.AnalyticsTutorialEntryPoint
import com.soma369.laimory.core.domain.model.analytics.AnalyticsTutorialExitVia
import com.soma369.laimory.core.domain.model.analytics.AnalyticsTutorialStep
import com.soma369.laimory.core.domain.model.analytics.InstallAttribution
import com.soma369.laimory.core.domain.model.timeline.ActiveDraftTask
import com.soma369.laimory.core.domain.model.timeline.CreateTimelineEventCommand
import com.soma369.laimory.core.domain.model.timeline.DailyRecordStatus
import com.soma369.laimory.core.domain.model.timeline.DailyTimeline
import com.soma369.laimory.core.domain.model.timeline.DraftTaskCompletion
import com.soma369.laimory.core.domain.model.timeline.DraftTaskTrackingState
import com.soma369.laimory.core.domain.model.timeline.MonthlyDailyRecord
import com.soma369.laimory.core.domain.model.timeline.PlaceCandidate
import com.soma369.laimory.core.domain.model.timeline.TimelineEmotion
import com.soma369.laimory.core.domain.model.timeline.TimelineEvent
import com.soma369.laimory.core.domain.model.timeline.TimelineEventType
import com.soma369.laimory.core.domain.model.timeline.UpdateTimelineEventCommand
import com.soma369.laimory.core.domain.model.tutorial.Tutorial
import com.soma369.laimory.core.domain.model.user.UserProfile
import com.soma369.laimory.core.domain.navigation.Page
import com.soma369.laimory.core.domain.navigation.TimelineEventCreatePage
import com.soma369.laimory.core.domain.navigation.TimelineEventEditorPage
import com.soma369.laimory.core.domain.repository.AnalyticsTimelineEditLogRepository
import com.soma369.laimory.core.domain.repository.TimelineRecordRepository
import com.soma369.laimory.core.domain.repository.TimelineRecordSessionRepository
import com.soma369.laimory.core.domain.repository.TutorialRepository
import com.soma369.laimory.core.domain.usecase.CompleteDailyRecordUseCase
import com.soma369.laimory.core.domain.usecase.DeleteDailyRecordUseCase
import com.soma369.laimory.core.domain.usecase.DeleteTimelineEventUseCase
import com.soma369.laimory.core.domain.usecase.GetDailyRecordUseCase
import com.soma369.laimory.core.domain.usecase.ObserveTimelineRecordUseCase
import com.soma369.laimory.core.domain.usecase.SaveTimelineRecordUseCase
import com.soma369.laimory.core.domain.usecase.UpdateDailyRecordEmotionUseCase
import com.soma369.laimory.core.domain.usecase.UpdateTimelineEventMemoUseCase
import com.soma369.laimory.core.domain.usecase.UpdateTimelineEventPlaceUseCase
import com.soma369.laimory.core.domain.usecase.analytics.RecordTimelineEditUseCase
import com.soma369.laimory.core.domain.usecase.analytics.TakeTimelineEditLogUseCase
import com.soma369.laimory.core.domain.usecase.tutorial.GetTutorialEntryPointUseCase
import com.soma369.laimory.core.domain.usecase.tutorial.MarkTutorialSeenUseCase
import com.soma369.laimory.core.domain.usecase.tutorial.ObserveTutorialSeenUseCase
import com.soma369.laimory.core.domain.usecase.user.ObserveUserProfileUseCase
import com.soma369.laimory.feature.timeline.state.TimelineCoachmarkStep
import com.soma369.laimory.feature.timeline.state.TimelineDeleteDialogState
import com.soma369.laimory.feature.timeline.state.TimelineEventDeleteDialogState
import com.soma369.laimory.feature.timeline.state.TimelinePlaceSheetState
import com.soma369.laimory.feature.timeline.state.TimelineRecordMode
import com.soma369.laimory.feature.timeline.state.TimelineRecordUiContent
import com.soma369.laimory.feature.timeline.state.TimelineRecordUiIntent
import com.soma369.laimory.feature.timeline.state.TimelineRecordUiSideEffect
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.yield
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth
import java.time.ZoneOffset

@OptIn(ExperimentalCoroutinesApi::class)
class TimelineRecordViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeTimelineRecordSessionRepository()
    private val recordRepository = RecordingTimelineRecordRepository()
    private val draftTaskCoordinator = FakeDraftTaskCoordinator()
    private val navigationHelper = RecordingNavigationHelper()
    private val messageHelper = RecordingUserMessageHelper()

    /** 기본은 이미 본 상태다. 코치마크가 다른 시험의 흐름에 끼어들지 않게 한다. */
    private val tutorialRepository = FakeTutorialRepository(seen = true)
    private val tutorialReplayRequests = TutorialReplayRequests()

    @Test
    fun `단건 조회 성공은 기록을 세션에 저장하고 nullable 필드까지 화면에 전달한다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createLoadedViewModel()

            assertEquals(listOf(RECORD_DATE), recordRepository.requestedRecordDates)
            assertEquals(DAILY_RECORD_ID, repository.timeline.value?.dailyRecordId)
            val content = viewModel.state.value.content as TimelineRecordUiContent.Record
            assertEquals(LocalDate.of(2026, 5, 8), content.value.recordDate)
            assertEquals(null, content.value.events.single().endAt)
            assertEquals(null, content.value.events.single().subtitle)
            assertEquals(null, content.value.events.single().memo)
        }

    @Test
    fun `이전 세션이 다른 기록을 가리켜도 선택한 기록을 조회해 표시한다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            repository.save(
                timeline(events = emptyList()).copy(
                    dailyRecordId = 99L,
                    recordDate = OTHER_RECORD_DATE,
                ),
            )
            val viewModel = createLoadedViewModel()

            val content = viewModel.state.value.content as TimelineRecordUiContent.Record
            assertEquals(DAILY_RECORD_ID, content.value.dailyRecordId)
            assertEquals(DAILY_RECORD_ID, repository.timeline.value?.dailyRecordId)
        }

    @Test
    fun `세션에 같은 기록이 선저장돼 있어도 조회 성공을 화면에 반영한다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val record = timeline(events = listOf(event()))
            repository.save(record)

            val viewModel = createLoadedViewModel(record = record)

            val content = viewModel.state.value.content as TimelineRecordUiContent.Record
            assertEquals(DAILY_RECORD_ID, content.value.dailyRecordId)
        }

    @Test
    fun `조회 중 다른 기록을 요청하면 새 기록이 우선하고 이전 응답은 무시한다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val gate = CompletableDeferred<DailyTimeline>()
            recordRepository.dailyRecordGate = gate
            recordRepository.dailyRecordResult =
                Result.success(
                    timeline(events = emptyList()).copy(
                        dailyRecordId = 32L,
                        recordDate = OTHER_RECORD_DATE,
                    ),
                )
            val viewModel = createViewModel()

            viewModel.sendIntent(TimelineRecordUiIntent.Initialize(RECORD_DATE))
            runCurrent()
            viewModel.sendIntent(TimelineRecordUiIntent.Initialize(OTHER_RECORD_DATE))
            advanceUntilIdle()

            assertEquals(listOf(RECORD_DATE, OTHER_RECORD_DATE), recordRepository.requestedRecordDates)
            val content = viewModel.state.value.content as TimelineRecordUiContent.Record
            assertEquals(32L, content.value.dailyRecordId)

            gate.complete(timeline(events = listOf(event())))
            advanceUntilIdle()

            val finalContent = viewModel.state.value.content as TimelineRecordUiContent.Record
            assertEquals(32L, finalContent.value.dailyRecordId)
        }

    @Test
    fun `Event가 없는 DailyTimeline은 접근 불가와 구분해 유지한다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createLoadedViewModel(record = timeline(events = emptyList()))

            val content = viewModel.state.value.content as TimelineRecordUiContent.Record
            assertTrue(content.value.events.isEmpty())
        }

    @Test
    fun `-404 단건 조회는 접근 불가 상태로 안내한다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            recordRepository.dailyRecordResult =
                Result.failure(ApiException.ClientException(errorCode = -404, rawCode = 404))
            val viewModel = createViewModel()

            viewModel.sendIntent(TimelineRecordUiIntent.Initialize(RECORD_DATE))
            advanceUntilIdle()

            assertEquals(TimelineRecordUiContent.Unavailable, viewModel.state.value.content)
        }

    @Test
    fun `단건 조회 실패는 다시 시도 상태로 전환하고 재시도로 복구한다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            recordRepository.dailyRecordResult = Result.failure(ApiException.NetworkException())
            val viewModel = createViewModel()

            viewModel.sendIntent(TimelineRecordUiIntent.Initialize(RECORD_DATE))
            advanceUntilIdle()

            assertEquals(TimelineRecordUiContent.LoadFailed, viewModel.state.value.content)

            recordRepository.dailyRecordResult = Result.success(timeline(events = listOf(event())))
            viewModel.sendIntent(TimelineRecordUiIntent.RetryLoad)
            advanceUntilIdle()

            assertTrue(viewModel.state.value.content is TimelineRecordUiContent.Record)
        }

    @Test
    fun `같은 기록 재진입은 재조회 없이 표시를 유지한다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createLoadedViewModel()

            viewModel.sendIntent(TimelineRecordUiIntent.Initialize(RECORD_DATE))
            advanceUntilIdle()

            assertEquals(listOf(RECORD_DATE), recordRepository.requestedRecordDates)
            assertTrue(viewModel.state.value.content is TimelineRecordUiContent.Record)
        }

    @Test
    fun `날짜 인자가 없거나 잘못되면 서버를 호출하지 않고 접근 불가 상태로 전환한다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createViewModel()

            viewModel.sendIntent(TimelineRecordUiIntent.Initialize(null))
            advanceUntilIdle()

            assertEquals(TimelineRecordUiContent.Unavailable, viewModel.state.value.content)
            assertTrue(recordRepository.requestedRecordDates.isEmpty())
        }

    @Test
    fun `표시 중이던 기록이 세션에서 사라지면 접근 불가 상태로 돌아간다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createLoadedViewModel()

            repository.clear()
            runCurrent()

            assertEquals(TimelineRecordUiContent.Unavailable, viewModel.state.value.content)
        }

    @Test
    fun `편집하지 않을 때 뒤로가기는 공통 내비게이션 뒤로가기를 호출한다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createViewModel()
            runCurrent()

            viewModel.sendIntent(TimelineRecordUiIntent.NavigateBack)
            runCurrent()

            assertEquals(1, navigationHelper.backCount)
        }

    @Test
    fun `메모 편집 중 뒤로가기는 화면을 유지하고 쓰던 메모를 갈무리한다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            // 뒤로 한 번은 포커스를 놓는 동작이다. 예전에는 쓰던 글을 버렸다.
            val viewModel = createLoadedViewModel()
            viewModel.sendIntent(TimelineRecordUiIntent.EditMemo(timelineEventId = 1L))
            viewModel.sendIntent(TimelineRecordUiIntent.ChangeMemo(timelineEventId = 1L, value = "뒤로 누르기 전에 쓴 메모"))
            runCurrent()

            viewModel.sendIntent(TimelineRecordUiIntent.NavigateBack)
            advanceUntilIdle()

            assertNull(viewModel.state.value.memoEditor)
            assertEquals(0, navigationHelper.backCount)
            assertEquals(listOf(1L to "뒤로 누르기 전에 쓴 메모"), recordRepository.updatedMemos)
        }

    @Test
    fun `메모 커밋이 도는 중에도 뒤로가기가 막히지 않는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            // 커밋은 화면을 묶지 않는다 — 응답을 기다리는 동안에도 화면을 떠날 수 있다.
            val gate = CompletableDeferred<Unit>()
            recordRepository.memoUpdateGate = gate
            val viewModel = createLoadedViewModel()
            viewModel.sendIntent(TimelineRecordUiIntent.EditMemo(timelineEventId = 1L))
            viewModel.sendIntent(TimelineRecordUiIntent.ChangeMemo(timelineEventId = 1L, value = "날아가는 중인 메모"))
            viewModel.sendIntent(TimelineRecordUiIntent.CommitMemoEdit(timelineEventId = 1L))
            runCurrent()

            viewModel.sendIntent(TimelineRecordUiIntent.NavigateBack)
            runCurrent()

            assertEquals(1, navigationHelper.backCount)

            gate.complete(Unit)
            advanceUntilIdle()
        }

    @Test
    fun `Event 선택 Intent는 DRAFT 기록에서 선택한 Event 편집 화면으로 이동한다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createLoadedViewModel()

            viewModel.sendIntent(TimelineRecordUiIntent.SelectEvent(timelineEventId = 17L))
            runCurrent()

            assertEquals(listOf(TimelineEventEditorPage(timelineEventId = 17L)), navigationHelper.pages)
        }

    @Test
    fun `바뀐 것이 없으면 포커스가 빠져도 요청을 보내지 않는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel =
                createLoadedViewModel(
                    record = timeline(events = listOf(event(memo = "기존 메모"))),
                )

            viewModel.sendIntent(TimelineRecordUiIntent.EditMemo(timelineEventId = 1L))
            runCurrent()
            assertEquals("기존 메모", viewModel.state.value.memoEditor?.originalMemo)

            viewModel.sendIntent(TimelineRecordUiIntent.CommitMemoEdit(timelineEventId = 1L))
            advanceUntilIdle()

            assertNull(viewModel.state.value.memoEditor)
            assertTrue(recordRepository.updatedMemos.isEmpty())
        }

    @Test
    fun `다른 이벤트의 포커스 해제는 지금 열린 편집기를 닫지 않는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            // 편집이 옮겨 간 뒤에 앞선 입력칸의 포커스 해제가 뒤늦게 도착할 수 있다.
            val viewModel =
                createLoadedViewModel(
                    record = timeline(events = listOf(event(timelineEventId = 1L), event(timelineEventId = 2L))),
                )

            viewModel.sendIntent(TimelineRecordUiIntent.EditMemo(timelineEventId = 2L))
            viewModel.sendIntent(TimelineRecordUiIntent.CommitMemoEdit(timelineEventId = 1L))
            advanceUntilIdle()

            assertEquals(2L, viewModel.state.value.memoEditor?.timelineEventId)
        }

    @Test
    fun `포커스가 빠지면 전용 PUT 결과를 세션과 카드에 반영한다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createLoadedViewModel()

            viewModel.sendIntent(TimelineRecordUiIntent.EditMemo(timelineEventId = 1L))
            viewModel.sendIntent(TimelineRecordUiIntent.ChangeMemo(timelineEventId = 1L, value = "오늘의 메모"))
            viewModel.sendIntent(TimelineRecordUiIntent.CommitMemoEdit(timelineEventId = 1L))
            advanceUntilIdle()

            assertEquals(listOf(1L to "오늘의 메모"), recordRepository.updatedMemos)
            assertEquals("오늘의 메모", repository.timeline.value?.events?.single()?.memo)
            val content = viewModel.state.value.content as TimelineRecordUiContent.Record
            assertEquals("오늘의 메모", content.value.events.single().memo)
            assertNull(viewModel.state.value.memoEditor)
            // 성공하면 세션이 같은 값을 들고 오므로 덧씌울 것이 남지 않는다.
            assertTrue(viewModel.state.value.pendingMemos.isEmpty())
        }

    @Test
    fun `공백뿐인 메모는 null 제거 요청을 보낸다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel =
                createLoadedViewModel(
                    record = timeline(events = listOf(event(memo = "지울 메모"))),
                )

            viewModel.sendIntent(TimelineRecordUiIntent.EditMemo(timelineEventId = 1L))
            viewModel.sendIntent(TimelineRecordUiIntent.ChangeMemo(timelineEventId = 1L, value = "   "))
            viewModel.sendIntent(TimelineRecordUiIntent.CommitMemoEdit(timelineEventId = 1L))
            advanceUntilIdle()

            assertEquals(listOf(1L to null), recordRepository.updatedMemos)
            assertNull(repository.timeline.value?.events?.single()?.memo)
        }

    @Test
    fun `메모 최대 길이까지는 그대로 보낸다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            // 상한을 넘긴 값은 입력칸이 잘라 내므로 여기까지 오지 않는다.
            val maxLengthMemo = "가".repeat(500)
            val viewModel = createLoadedViewModel()

            viewModel.sendIntent(TimelineRecordUiIntent.EditMemo(timelineEventId = 1L))
            viewModel.sendIntent(TimelineRecordUiIntent.ChangeMemo(timelineEventId = 1L, value = maxLengthMemo))
            viewModel.sendIntent(TimelineRecordUiIntent.CommitMemoEdit(timelineEventId = 1L))
            advanceUntilIdle()

            assertEquals(listOf(1L to maxLengthMemo), recordRepository.updatedMemos)
            assertNull(viewModel.state.value.memoEditor)
        }

    @Test
    fun `커밋이 도는 동안에도 카드는 방금 쓴 메모를 보여 준다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val gate = CompletableDeferred<Unit>()
            recordRepository.memoUpdateGate = gate
            val viewModel =
                createLoadedViewModel(
                    record = timeline(events = listOf(event(memo = "옛 메모"))),
                )

            viewModel.sendIntent(TimelineRecordUiIntent.EditMemo(timelineEventId = 1L))
            viewModel.sendIntent(TimelineRecordUiIntent.ChangeMemo(timelineEventId = 1L, value = "방금 쓴 메모"))
            viewModel.sendIntent(TimelineRecordUiIntent.CommitMemoEdit(timelineEventId = 1L))
            runCurrent()

            assertEquals("방금 쓴 메모", viewModel.state.value.displayedRecord?.events?.single()?.memo)
            // 다시 열어도 방금 쓴 글이 나온다 — 서버 응답을 기다리는 값이 기준이다.
            viewModel.sendIntent(TimelineRecordUiIntent.EditMemo(timelineEventId = 1L))
            runCurrent()
            assertEquals("방금 쓴 메모", viewModel.state.value.memoEditor?.draftMemo)

            gate.complete(Unit)
            advanceUntilIdle()
        }

    @Test
    fun `커밋 실패는 낙관 반영을 되돌리고 재시도할 길을 준다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            recordRepository.failure = ApiException.NetworkException()
            val viewModel =
                createLoadedViewModel(
                    record = timeline(events = listOf(event(memo = "원래 메모"))),
                )

            viewModel.sendIntent(TimelineRecordUiIntent.EditMemo(timelineEventId = 1L))
            viewModel.sendIntent(TimelineRecordUiIntent.ChangeMemo(timelineEventId = 1L, value = "연결되면 다시 보낼 메모"))
            viewModel.sendIntent(TimelineRecordUiIntent.CommitMemoEdit(timelineEventId = 1L))
            advanceUntilIdle()

            // 되돌리지 않으면 다음 조회에서 쓴 글이 소리 없이 사라진다.
            assertEquals("원래 메모", viewModel.state.value.displayedRecord?.events?.single()?.memo)
            assertTrue(viewModel.state.value.pendingMemos.isEmpty())
            val failure = viewModel.sideEffect.first() as TimelineRecordUiSideEffect.MemoCommitFailed
            assertEquals(1L, failure.timelineEventId)
            assertEquals("연결되면 다시 보낼 메모", failure.memo)
            assertEquals("메모를 저장하지 못했어요.", failure.message)
        }

    @Test
    fun `재시도는 실패한 값을 그대로 다시 보낸다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            recordRepository.memoFailureQueue += ApiException.NetworkException()
            recordRepository.memoFailureQueue += null
            val viewModel = createLoadedViewModel()

            viewModel.sendIntent(TimelineRecordUiIntent.EditMemo(timelineEventId = 1L))
            viewModel.sendIntent(TimelineRecordUiIntent.ChangeMemo(timelineEventId = 1L, value = "다시 보내는 메모"))
            viewModel.sendIntent(TimelineRecordUiIntent.CommitMemoEdit(timelineEventId = 1L))
            advanceUntilIdle()
            val failure = viewModel.sideEffect.first() as TimelineRecordUiSideEffect.MemoCommitFailed

            viewModel.sendIntent(
                TimelineRecordUiIntent.RetryMemoCommit(
                    timelineEventId = failure.timelineEventId,
                    commitId = failure.commitId,
                    memo = failure.memo,
                ),
            )
            advanceUntilIdle()

            assertEquals(listOf(1L to "다시 보내는 메모", 1L to "다시 보내는 메모"), recordRepository.updatedMemos)
            assertEquals("다시 보내는 메모", repository.timeline.value?.events?.single()?.memo)
        }

    @Test
    fun `앞선 응답이 뒤이어 쓴 메모를 지우지 않는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val firstGate = CompletableDeferred<Unit>()
            val secondGate = CompletableDeferred<Unit>()
            recordRepository.memoUpdateGateQueue += firstGate
            recordRepository.memoUpdateGateQueue += secondGate
            val viewModel =
                createLoadedViewModel(
                    record = timeline(events = listOf(event(memo = "옛 메모"))),
                )

            viewModel.sendIntent(TimelineRecordUiIntent.EditMemo(timelineEventId = 1L))
            viewModel.sendIntent(TimelineRecordUiIntent.ChangeMemo(timelineEventId = 1L, value = "first"))
            viewModel.sendIntent(TimelineRecordUiIntent.CommitMemoEdit(timelineEventId = 1L))
            runCurrent()
            viewModel.sendIntent(TimelineRecordUiIntent.EditMemo(timelineEventId = 1L))
            viewModel.sendIntent(TimelineRecordUiIntent.ChangeMemo(timelineEventId = 1L, value = "latest"))
            viewModel.sendIntent(TimelineRecordUiIntent.CommitMemoEdit(timelineEventId = 1L))
            runCurrent()
            assertEquals("latest", viewModel.state.value.displayedRecord?.events?.single()?.memo)

            // 앞선 요청의 응답이 먼저 돌아온다. 이벤트 id 만 보고 걷어내면 최신 값까지 사라진다.
            firstGate.complete(Unit)
            runCurrent()

            assertEquals("latest", viewModel.state.value.displayedRecord?.events?.single()?.memo)
            viewModel.sendIntent(TimelineRecordUiIntent.EditMemo(timelineEventId = 1L))
            runCurrent()
            assertEquals("latest", viewModel.state.value.memoEditor?.draftMemo)

            secondGate.complete(Unit)
            advanceUntilIdle()
            assertEquals("latest", repository.timeline.value?.events?.single()?.memo)
        }

    @Test
    fun `오래된 재시도는 새로 저장한 메모를 덮지 않는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            // 실패 스낵바가 떠 있는 동안 같은 메모를 다시 써서 저장할 수 있다.
            recordRepository.memoFailureQueue += ApiException.NetworkException()
            recordRepository.memoFailureQueue += null
            val viewModel = createLoadedViewModel()

            viewModel.sendIntent(TimelineRecordUiIntent.EditMemo(timelineEventId = 1L))
            viewModel.sendIntent(TimelineRecordUiIntent.ChangeMemo(timelineEventId = 1L, value = "지난 실패 메모"))
            viewModel.sendIntent(TimelineRecordUiIntent.CommitMemoEdit(timelineEventId = 1L))
            advanceUntilIdle()
            val stale = viewModel.sideEffect.first() as TimelineRecordUiSideEffect.MemoCommitFailed

            viewModel.sendIntent(TimelineRecordUiIntent.EditMemo(timelineEventId = 1L))
            viewModel.sendIntent(TimelineRecordUiIntent.ChangeMemo(timelineEventId = 1L, value = "새로 쓴 메모"))
            viewModel.sendIntent(TimelineRecordUiIntent.CommitMemoEdit(timelineEventId = 1L))
            advanceUntilIdle()
            assertEquals("새로 쓴 메모", repository.timeline.value?.events?.single()?.memo)

            viewModel.sendIntent(
                TimelineRecordUiIntent.RetryMemoCommit(
                    timelineEventId = stale.timelineEventId,
                    commitId = stale.commitId,
                    memo = stale.memo,
                ),
            )
            advanceUntilIdle()

            assertEquals("새로 쓴 메모", repository.timeline.value?.events?.single()?.memo)
            assertEquals(listOf(1L to "지난 실패 메모", 1L to "새로 쓴 메모"), recordRepository.updatedMemos)
        }

    @Test
    fun `저장하지 못한 메모가 있으면 하루 기록을 확정하지 않는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            // 확정하면 화면이 종결되는데, 그 글은 서버에 없고 재시도할 자리도 함께 사라진다.
            recordRepository.failure = ApiException.NetworkException()
            val viewModel = createLoadedViewModel()

            viewModel.sendIntent(TimelineRecordUiIntent.EditMemo(timelineEventId = 1L))
            viewModel.sendIntent(TimelineRecordUiIntent.ChangeMemo(timelineEventId = 1L, value = "저장 못 한 메모"))
            runCurrent()
            viewModel.sendIntent(TimelineRecordUiIntent.RequestSave)
            runCurrent()
            viewModel.sendIntent(TimelineRecordUiIntent.ConfirmEmotion)
            advanceUntilIdle()

            assertTrue(recordRepository.savedRecordDates.isEmpty())
            assertEquals(false, viewModel.state.value.isSavingRecord)
            assertNull(viewModel.state.value.emotionSheet)
            // 화면이 살아 있어야 실패한 글을 다시 저장할 수 있다.
            assertTrue(viewModel.state.value.content is TimelineRecordUiContent.Record)
        }

    @Test
    fun `다른 메모를 누르면 쓰던 메모가 저장되고 편집이 넘어간다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel =
                createLoadedViewModel(
                    record = timeline(events = listOf(event(timelineEventId = 1L), event(timelineEventId = 2L))),
                )

            viewModel.sendIntent(TimelineRecordUiIntent.EditMemo(timelineEventId = 1L))
            viewModel.sendIntent(TimelineRecordUiIntent.ChangeMemo(timelineEventId = 1L, value = "첫 이벤트 메모"))
            viewModel.sendIntent(TimelineRecordUiIntent.EditMemo(timelineEventId = 2L))
            advanceUntilIdle()

            assertEquals(listOf(1L to "첫 이벤트 메모"), recordRepository.updatedMemos)
            assertEquals(2L, viewModel.state.value.memoEditor?.timelineEventId)
        }

    @Test
    fun `다른 메모로 옮긴 뒤 앞선 입력칸이 늦게 보낸 값은 새로 연 메모를 덮지 않는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            // 앞선 입력칸은 컴포지션에서 빠지며 입력 세션을 닫을 때, 조합 표시만 뗀 마지막 값을 한 번 더
            // 보낸다(한글 입력). 예전에는 이 값이 방금 연 B 편집기에 들어가 B 원문을 덮고 저장됐다.
            val viewModel =
                createLoadedViewModel(
                    record =
                        timeline(
                            events =
                                listOf(
                                    event(timelineEventId = 1L),
                                    event(timelineEventId = 2L, memo = "B 에 원래 있던 메모"),
                                ),
                        ),
                )

            viewModel.sendIntent(TimelineRecordUiIntent.EditMemo(timelineEventId = 1L))
            // 조합 중인 글자도 입력할 때마다 값으로 온다 — 마지막 `심` 은 아직 조합 중이다.
            viewModel.sendIntent(TimelineRecordUiIntent.ChangeMemo(timelineEventId = 1L, value = "오늘 점시"))
            viewModel.sendIntent(TimelineRecordUiIntent.ChangeMemo(timelineEventId = 1L, value = "오늘 점심"))
            viewModel.sendIntent(TimelineRecordUiIntent.EditMemo(timelineEventId = 2L))
            viewModel.sendIntent(TimelineRecordUiIntent.ChangeMemo(timelineEventId = 1L, value = "오늘 점심"))
            runCurrent()

            assertEquals(2L, viewModel.state.value.memoEditor?.timelineEventId)
            assertEquals("B 에 원래 있던 메모", viewModel.state.value.memoEditor?.draftMemo)

            viewModel.sendIntent(TimelineRecordUiIntent.CommitMemoEdit(timelineEventId = 2L))
            advanceUntilIdle()

            // A 는 마지막 조합 글자까지 저장되고, B 로는 요청이 나가지 않는다.
            assertEquals(listOf(1L to "오늘 점심"), recordRepository.updatedMemos)
            assertNull(viewModel.state.value.memoEditor)
            assertEquals(
                "B 에 원래 있던 메모",
                viewModel.state.value.displayedRecord
                    ?.events
                    ?.single { it.timelineEventId == 2L }
                    ?.memo,
            )
        }

    @Test
    fun `메모를 쓰는 중에도 화면이 굳지 않는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            // 예전에는 메모 하나를 누르면 상단 X·FAB·이벤트 편집·저장이 모두 잠겼다.
            val viewModel =
                createLoadedViewModel(
                    record = timeline(events = listOf(event(memo = "메모")), status = DailyRecordStatus.SAVED),
                )
            viewModel.sendIntent(TimelineRecordUiIntent.EnterEditMode)
            viewModel.sendIntent(TimelineRecordUiIntent.EditMemo(timelineEventId = 1L))
            viewModel.sendIntent(TimelineRecordUiIntent.ChangeMemo(timelineEventId = 1L, value = "쓰는 중"))
            runCurrent()

            assertTrue(viewModel.state.value.isModeSwitchable)

            // 이벤트 편집으로 넘어가면서 쓰던 메모가 갈무리된다.
            viewModel.sendIntent(TimelineRecordUiIntent.SelectEvent(timelineEventId = 1L))
            advanceUntilIdle()

            assertNull(viewModel.state.value.memoEditor)
            assertEquals(listOf(1L to "쓰는 중"), recordRepository.updatedMemos)
            assertEquals(listOf(TimelineEventEditorPage(timelineEventId = 1L)), navigationHelper.pages)
        }

    @Test
    fun `저장 CTA는 메모가 서버에 닿은 뒤에 기록을 확정한다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            // 기록이 먼저 확정되면 화면이 종결돼, 뒤늦게 도착한 메모가 어디에 붙을지 알 수 없다.
            val gate = CompletableDeferred<Unit>()
            recordRepository.memoUpdateGate = gate
            val viewModel = createLoadedViewModel()
            viewModel.sendIntent(TimelineRecordUiIntent.EditMemo(timelineEventId = 1L))
            viewModel.sendIntent(TimelineRecordUiIntent.ChangeMemo(timelineEventId = 1L, value = "기록보다 먼저 닿아야 할 메모"))
            runCurrent()

            viewModel.sendIntent(TimelineRecordUiIntent.RequestSave)
            runCurrent()
            assertNull(viewModel.state.value.memoEditor)

            viewModel.sendIntent(TimelineRecordUiIntent.ConfirmEmotion)
            runCurrent()
            assertTrue(recordRepository.savedRecordDates.isEmpty())

            gate.complete(Unit)
            advanceUntilIdle()

            assertEquals(listOf(1L to "기록보다 먼저 닿아야 할 메모"), recordRepository.updatedMemos)
            assertEquals(listOf(RECORD_DATE), recordRepository.savedRecordDates)
        }

    @Test
    fun `메모가 503 으로 실패해도 기록을 확정하지 않는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            // 5xx 는 BaseUseCase 가 공통 안내 후 HandledException 으로 감싼다.
            // 안내했다는 것과 저장됐다는 것은 다르다 — 글은 여전히 서버에 없다.
            recordRepository.failure = ApiException.fromCode(503)
            val viewModel = createLoadedViewModel()

            viewModel.sendIntent(TimelineRecordUiIntent.EditMemo(timelineEventId = 1L))
            viewModel.sendIntent(TimelineRecordUiIntent.ChangeMemo(timelineEventId = 1L, value = "503 으로 못 간 메모"))
            runCurrent()
            viewModel.sendIntent(TimelineRecordUiIntent.RequestSave)
            runCurrent()
            viewModel.sendIntent(TimelineRecordUiIntent.ConfirmEmotion)
            advanceUntilIdle()

            assertTrue(recordRepository.savedRecordDates.isEmpty())
            assertTrue(viewModel.state.value.content is TimelineRecordUiContent.Record)
            // 되찾을 길도 남아야 한다.
            val failure = viewModel.sideEffect.first() as TimelineRecordUiSideEffect.MemoCommitFailed
            assertEquals("503 으로 못 간 메모", failure.memo)
        }

    @Test
    fun `실패한 이벤트를 지우면 하루 기록을 다시 저장할 수 있다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            // 지운 이벤트는 다시 편집할 수 없어 "메모를 다시 저장해 달라" 는 안내를 따를 방법이
            // 없다. 그 실패가 남아 있으면 저장이 영영 막힌다.
            recordRepository.memoFailureQueue += ApiException.NetworkException()
            val viewModel =
                createLoadedViewModel(
                    record = timeline(events = listOf(event(timelineEventId = 1L), event(timelineEventId = 2L))),
                )

            viewModel.sendIntent(TimelineRecordUiIntent.EditMemo(timelineEventId = 1L))
            viewModel.sendIntent(TimelineRecordUiIntent.ChangeMemo(timelineEventId = 1L, value = "저장 못 한 메모"))
            viewModel.sendIntent(TimelineRecordUiIntent.CommitMemoEdit(timelineEventId = 1L))
            advanceUntilIdle()

            viewModel.sendIntent(TimelineRecordUiIntent.RequestEventDelete(timelineEventId = 1L))
            viewModel.sendIntent(TimelineRecordUiIntent.ConfirmEventDelete)
            advanceUntilIdle()

            viewModel.sendIntent(TimelineRecordUiIntent.RequestSave)
            viewModel.sendIntent(TimelineRecordUiIntent.ConfirmEmotion)
            advanceUntilIdle()

            assertEquals(listOf(RECORD_DATE), recordRepository.savedRecordDates)
        }

    @Test
    fun `다른 날짜 기록에는 이전 실패가 따라오지 않는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            recordRepository.memoFailureQueue += ApiException.NetworkException()
            val viewModel = createLoadedViewModel()

            viewModel.sendIntent(TimelineRecordUiIntent.EditMemo(timelineEventId = 1L))
            viewModel.sendIntent(TimelineRecordUiIntent.ChangeMemo(timelineEventId = 1L, value = "저장 못 한 메모"))
            viewModel.sendIntent(TimelineRecordUiIntent.CommitMemoEdit(timelineEventId = 1L))
            advanceUntilIdle()

            val otherDate = RECORD_DATE.plusDays(1)
            recordRepository.dailyRecordResult =
                Result.success(
                    DailyTimeline(
                        dailyRecordId = 2L,
                        recordDate = otherDate,
                        emotion = null,
                        events = listOf(event(timelineEventId = 9L)),
                        status = DailyRecordStatus.DRAFT,
                    ),
                )
            viewModel.sendIntent(TimelineRecordUiIntent.Initialize(otherDate))
            advanceUntilIdle()

            viewModel.sendIntent(TimelineRecordUiIntent.RequestSave)
            viewModel.sendIntent(TimelineRecordUiIntent.ConfirmEmotion)
            advanceUntilIdle()

            assertEquals(listOf(otherDate), recordRepository.savedRecordDates)
        }

    @Test
    fun `기록을 바꾸면 이전 기록의 재시도가 살아 있지 않다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            // 실패 스낵바는 화면을 옮겨도 잠시 남는다. 그 `다시 시도` 가 이제 보고 있지도 않은
            // 기록의 이벤트에 글을 쓰면 안 된다.
            recordRepository.memoFailureQueue += ApiException.NetworkException()
            val viewModel = createLoadedViewModel()

            viewModel.sendIntent(TimelineRecordUiIntent.EditMemo(timelineEventId = 1L))
            viewModel.sendIntent(TimelineRecordUiIntent.ChangeMemo(timelineEventId = 1L, value = "저장 못 한 메모"))
            viewModel.sendIntent(TimelineRecordUiIntent.CommitMemoEdit(timelineEventId = 1L))
            advanceUntilIdle()
            val stale = viewModel.sideEffect.first() as TimelineRecordUiSideEffect.MemoCommitFailed

            val otherDate = RECORD_DATE.plusDays(1)
            recordRepository.dailyRecordResult =
                Result.success(
                    DailyTimeline(
                        dailyRecordId = 2L,
                        recordDate = otherDate,
                        emotion = null,
                        events = listOf(event(timelineEventId = 9L)),
                        status = DailyRecordStatus.DRAFT,
                    ),
                )
            viewModel.sendIntent(TimelineRecordUiIntent.Initialize(otherDate))
            advanceUntilIdle()

            viewModel.sendIntent(
                TimelineRecordUiIntent.RetryMemoCommit(
                    timelineEventId = stale.timelineEventId,
                    commitId = stale.commitId,
                    memo = stale.memo,
                ),
            )
            advanceUntilIdle()

            assertEquals(listOf(1L to "저장 못 한 메모"), recordRepository.updatedMemos)
        }

    @Test
    fun `기록을 오갔다 돌아와도 같은 이벤트의 저장 순서가 지켜진다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            // 화면이 어느 기록을 보고 있든 같은 이벤트의 요청은 줄을 서야 한다. 고리를 끊으면
            // 두 요청이 나란히 달리고, 늦게 끝난 옛 응답의 replaceEvent 가 새 글을 덮는다.
            val firstGate = CompletableDeferred<Unit>()
            recordRepository.memoUpdateGateQueue += firstGate
            val recordA = timeline(events = listOf(event(memo = "옛 메모")))
            val viewModel = createLoadedViewModel(record = recordA)

            viewModel.sendIntent(TimelineRecordUiIntent.EditMemo(timelineEventId = 1L))
            viewModel.sendIntent(TimelineRecordUiIntent.ChangeMemo(timelineEventId = 1L, value = "old pending answer"))
            viewModel.sendIntent(TimelineRecordUiIntent.CommitMemoEdit(timelineEventId = 1L))
            runCurrent()

            // A → 다른 날짜 B
            val otherDate = RECORD_DATE.plusDays(1)
            recordRepository.dailyRecordResult =
                Result.success(
                    DailyTimeline(
                        dailyRecordId = 2L,
                        recordDate = otherDate,
                        emotion = null,
                        events = listOf(event(timelineEventId = 9L)),
                        status = DailyRecordStatus.DRAFT,
                    ),
                )
            viewModel.sendIntent(TimelineRecordUiIntent.Initialize(otherDate))
            runCurrent()

            // B → 다시 A, 같은 이벤트에 새 메모
            recordRepository.dailyRecordResult = Result.success(recordA)
            viewModel.sendIntent(TimelineRecordUiIntent.Initialize(RECORD_DATE))
            runCurrent()
            viewModel.sendIntent(TimelineRecordUiIntent.EditMemo(timelineEventId = 1L))
            viewModel.sendIntent(TimelineRecordUiIntent.ChangeMemo(timelineEventId = 1L, value = "latest answer"))
            viewModel.sendIntent(TimelineRecordUiIntent.CommitMemoEdit(timelineEventId = 1L))
            runCurrent()

            // 이제 첫 응답을 돌려준다. 줄을 섰다면 두 번째 요청은 아직 나가지도 않았다.
            firstGate.complete(Unit)
            advanceUntilIdle()

            assertEquals(
                listOf(1L to "old pending answer", 1L to "latest answer"),
                recordRepository.updatedMemos,
            )
            assertEquals("latest answer", repository.timeline.value?.events?.single()?.memo)
        }

    @Test
    fun `서버가 SAVED 충돌을 보내도 전용 안내 없이 일반 오류로 처리한다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            recordRepository.failure =
                ApiException.ConflictException(
                    errorCode = -1003,
                    rawCode = 409,
                )
            val viewModel =
                createLoadedViewModel(
                    record = timeline(events = listOf(event(memo = "원래 메모"))),
                )

            viewModel.sendIntent(TimelineRecordUiIntent.EditMemo(timelineEventId = 1L))
            viewModel.sendIntent(TimelineRecordUiIntent.ChangeMemo(timelineEventId = 1L, value = "수정할 메모"))
            viewModel.sendIntent(TimelineRecordUiIntent.CommitMemoEdit(timelineEventId = 1L))
            advanceUntilIdle()

            // 서버가 SAVED 에서도 메모 수정을 허용하므로 -1003 전용 분기를 두지 않는다.
            assertEquals("원래 메모", viewModel.state.value.displayedRecord?.events?.single()?.memo)
        }

    @Test
    fun `저장 CTA는 저장 대신 감정 시트를 열고 무덤덤을 기본으로 고른다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createLoadedViewModel()

            viewModel.sendIntent(TimelineRecordUiIntent.RequestSave)
            advanceUntilIdle()

            val sheet = viewModel.state.value.emotionSheet
            assertEquals(RECORD_DATE, sheet?.recordDate)
            assertEquals(TimelineEmotion.NEUTRAL, sheet?.selected)
            // 시트를 여는 것만으로는 아무 요청도 나가지 않는다.
            assertTrue(recordRepository.savedRecordDates.isEmpty())
            assertEquals(false, viewModel.state.value.isSavingRecord)
        }

    @Test
    fun `감정을 다시 고르면 선택이 교체되고 그 감정이 저장 요청에 실린다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createLoadedViewModel()

            viewModel.sendIntent(TimelineRecordUiIntent.RequestSave)
            viewModel.sendIntent(TimelineRecordUiIntent.SelectEmotion(TimelineEmotion.UNHAPPY))
            viewModel.sendIntent(TimelineRecordUiIntent.SelectEmotion(TimelineEmotion.VERY_HAPPY))
            runCurrent()

            assertEquals(TimelineEmotion.VERY_HAPPY, viewModel.state.value.emotionSheet?.selected)

            viewModel.sendIntent(TimelineRecordUiIntent.ConfirmEmotion)
            advanceUntilIdle()

            assertEquals(listOf(TimelineEmotion.VERY_HAPPY), recordRepository.savedEmotions)
        }

    @Test
    fun `시트를 닫으면 저장하지 않고 초안과 화면을 그대로 둔다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createLoadedViewModel()

            viewModel.sendIntent(TimelineRecordUiIntent.RequestSave)
            viewModel.sendIntent(TimelineRecordUiIntent.SelectEmotion(TimelineEmotion.HAPPY))
            viewModel.sendIntent(TimelineRecordUiIntent.DismissEmotionSheet)
            advanceUntilIdle()

            assertEquals(null, viewModel.state.value.emotionSheet)
            assertTrue(recordRepository.savedRecordDates.isEmpty())
            assertTrue(viewModel.state.value.content is TimelineRecordUiContent.Record)
            assertEquals(0, navigationHelper.backCount)

            // 다시 열면 기본 선택으로 돌아온다.
            viewModel.sendIntent(TimelineRecordUiIntent.RequestSave)
            runCurrent()

            assertEquals(TimelineEmotion.NEUTRAL, viewModel.state.value.emotionSheet?.selected)
        }

    @Test
    fun `저장 중에는 시트를 닫거나 감정을 바꿀 수 없다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val gate = CompletableDeferred<Unit>()
            recordRepository.saveGate = gate
            val viewModel = createLoadedViewModel()

            viewModel.sendIntent(TimelineRecordUiIntent.RequestSave)
            viewModel.sendIntent(TimelineRecordUiIntent.SelectEmotion(TimelineEmotion.VERY_UNHAPPY))
            viewModel.sendIntent(TimelineRecordUiIntent.ConfirmEmotion)
            runCurrent()

            viewModel.sendIntent(TimelineRecordUiIntent.SelectEmotion(TimelineEmotion.VERY_HAPPY))
            viewModel.sendIntent(TimelineRecordUiIntent.DismissEmotionSheet)
            runCurrent()

            // 요청이 떠 있는 동안 시트가 사라지거나 선택이 바뀌면 안내와 종결이 갈 곳을 잃는다.
            assertEquals(TimelineEmotion.VERY_UNHAPPY, viewModel.state.value.emotionSheet?.selected)
            assertEquals(true, viewModel.state.value.isSavingRecord)

            gate.complete(Unit)
            advanceUntilIdle()

            assertEquals(listOf(TimelineEmotion.VERY_UNHAPPY), recordRepository.savedEmotions)
        }

    @Test
    fun `실패한 뒤에는 시트와 선택 감정을 유지해 같은 감정으로 다시 저장한다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            recordRepository.saveFailure = ApiException.NetworkException()
            val viewModel = createLoadedViewModel()

            viewModel.sendIntent(TimelineRecordUiIntent.RequestSave)
            viewModel.sendIntent(TimelineRecordUiIntent.SelectEmotion(TimelineEmotion.UNHAPPY))
            viewModel.sendIntent(TimelineRecordUiIntent.ConfirmEmotion)
            advanceUntilIdle()

            assertEquals(TimelineEmotion.UNHAPPY, viewModel.state.value.emotionSheet?.selected)
            assertEquals(false, viewModel.state.value.isSavingRecord)

            recordRepository.saveFailure = null
            viewModel.sendIntent(TimelineRecordUiIntent.ConfirmEmotion)
            advanceUntilIdle()

            assertEquals(
                listOf(TimelineEmotion.UNHAPPY, TimelineEmotion.UNHAPPY),
                recordRepository.savedEmotions,
            )
        }

    @Test
    fun `시트 안내 문구의 날짜는 오늘 어제 그 밖을 구분한다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createLoadedViewModel()
            viewModel.sendIntent(TimelineRecordUiIntent.RequestSave)
            runCurrent()
            assertEquals("오늘", viewModel.state.value.emotionSheet?.dateLabel)

            // 자정을 넘겨 저장하면 같은 초안이 "어제"가 된다.
            clock = Clock.fixed(Instant.parse("2026-05-09T12:00:00Z"), ZoneOffset.UTC)
            val nextDayViewModel = createLoadedViewModel()
            nextDayViewModel.sendIntent(TimelineRecordUiIntent.RequestSave)
            runCurrent()
            assertEquals("어제", nextDayViewModel.state.value.emotionSheet?.dateLabel)

            clock = Clock.fixed(Instant.parse("2026-05-20T12:00:00Z"), ZoneOffset.UTC)
            val pastViewModel = createLoadedViewModel()
            pastViewModel.sendIntent(TimelineRecordUiIntent.RequestSave)
            runCurrent()
            assertEquals("05.08", pastViewModel.state.value.emotionSheet?.dateLabel)
        }

    @Test
    fun `시트의 확인은 선택한 감정으로 작성 완료를 요청하고 홈으로 복귀한다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createLoadedViewModel()
            val effects = mutableListOf<TimelineRecordUiSideEffect>()
            backgroundScope.launch { viewModel.sideEffect.collect(effects::add) }

            viewModel.sendIntent(TimelineRecordUiIntent.RequestSave)
            viewModel.sendIntent(TimelineRecordUiIntent.ConfirmEmotion)
            advanceUntilIdle()

            assertEquals(listOf(RECORD_DATE), recordRepository.savedRecordDates)
            // 아무것도 고치지 않고 확인만 누르면 기본 선택(무덤덤)이 그대로 실린다.
            assertEquals(listOf(TimelineEmotion.NEUTRAL), recordRepository.savedEmotions)
            assertEquals(null, viewModel.state.value.emotionSheet)
            assertEquals(1, draftTaskCoordinator.discardCount)
            // 성공 시 화면 상태를 즉시 종결해 중복 요청을 동기 차단하고 잔여 저장 중 상태를 남기지 않는다.
            assertEquals(false, viewModel.state.value.isSavingRecord)
            assertEquals(TimelineRecordUiContent.Unavailable, viewModel.state.value.content)
            assertEquals(1, navigationHelper.backCount)
            // 완료 안내는 화면 pop과 함께 수집이 끊기지 않도록 Root 수명 채널로 보낸다.
            assertEquals(listOf(UserMessage.DailyRecordSaved), messageHelper.sent)
            assertTrue(effects.isEmpty())
        }

    @Test
    fun `저장 완료 후 같은 ViewModel로 재진입하면 서버 기준으로 다시 조회한다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createLoadedViewModel()
            viewModel.sendIntent(TimelineRecordUiIntent.RequestSave)
            viewModel.sendIntent(TimelineRecordUiIntent.ConfirmEmotion)
            advanceUntilIdle()
            assertEquals(TimelineRecordUiContent.Unavailable, viewModel.state.value.content)

            // NavDisplay가 엔트리 스코프 ViewModel을 제공하지 않아 재진입 시 같은 인스턴스가 재사용된다.
            recordRepository.dailyRecordResult =
                Result.success(timeline(events = listOf(event()), status = DailyRecordStatus.SAVED))
            viewModel.sendIntent(TimelineRecordUiIntent.Initialize(RECORD_DATE))
            advanceUntilIdle()

            assertEquals(false, viewModel.state.value.isSavingRecord)
            val content = viewModel.state.value.content as TimelineRecordUiContent.Record
            assertEquals(true, content.value.isSaved)
        }

    @Test
    fun `SAVED 기록은 감정 시트를 열지도 저장하지도 않는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel =
                createLoadedViewModel(
                    record = timeline(events = listOf(event()), status = DailyRecordStatus.SAVED),
                )

            viewModel.sendIntent(TimelineRecordUiIntent.RequestSave)
            viewModel.sendIntent(TimelineRecordUiIntent.ConfirmEmotion)
            advanceUntilIdle()

            assertEquals(null, viewModel.state.value.emotionSheet)
            assertTrue(recordRepository.savedRecordDates.isEmpty())
            assertEquals(0, navigationHelper.backCount)
        }

    @Test
    fun `상태를 알 수 없는 기록은 작성 중으로 간주해 저장을 허용한다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel =
                createLoadedViewModel(record = timeline(events = listOf(event()), status = null))

            viewModel.sendIntent(TimelineRecordUiIntent.RequestSave)
            viewModel.sendIntent(TimelineRecordUiIntent.ConfirmEmotion)
            advanceUntilIdle()

            assertEquals(listOf(RECORD_DATE), recordRepository.savedRecordDates)
            assertEquals(1, navigationHelper.backCount)
        }

    @Test
    fun `다른 날짜의 초안 추적은 저장 완료 시 정리하지 않는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            draftTaskCoordinator.setActiveTask(RECORD_DATE.plusDays(1))
            val viewModel = createLoadedViewModel()

            viewModel.sendIntent(TimelineRecordUiIntent.RequestSave)
            viewModel.sendIntent(TimelineRecordUiIntent.ConfirmEmotion)
            advanceUntilIdle()

            assertEquals(0, draftTaskCoordinator.discardCount)
            assertEquals(1, navigationHelper.backCount)
        }

    @Test
    fun `이미 저장된 기록 응답은 작성 완료로 수렴한다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            recordRepository.saveFailure =
                ApiException.ConflictException(errorCode = -1003, rawCode = 409)
            val viewModel = createLoadedViewModel()

            viewModel.sendIntent(TimelineRecordUiIntent.RequestSave)
            viewModel.sendIntent(TimelineRecordUiIntent.ConfirmEmotion)
            advanceUntilIdle()

            assertEquals(1, draftTaskCoordinator.discardCount)
            assertEquals(1, navigationHelper.backCount)
            assertEquals(listOf(UserMessage.DailyRecordSaved), messageHelper.sent)
        }

    @Test
    fun `기록이 사라진 404는 안내 후 화면을 유지한 채 추적만 정리한다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            recordRepository.saveFailure =
                ApiException.ClientException(errorCode = -404, rawCode = 404)
            val viewModel = createLoadedViewModel()

            viewModel.sendIntent(TimelineRecordUiIntent.RequestSave)
            viewModel.sendIntent(TimelineRecordUiIntent.ConfirmEmotion)
            advanceUntilIdle()

            assertEquals(1, draftTaskCoordinator.discardCount)
            assertEquals(0, navigationHelper.backCount)
            assertEquals(false, viewModel.state.value.isSavingRecord)
            // 세션 정리로 표시 중이던 기록은 Unavailable로 전환된다.
            assertEquals(TimelineRecordUiContent.Unavailable, viewModel.state.value.content)
            assertEquals(
                TimelineRecordUiSideEffect.ShowSnackbar("이미 삭제됐거나 접근할 수 없는 기록이에요."),
                viewModel.sideEffect.first(),
            )
        }

    @Test
    fun `네트워크 실패는 초안을 유지한 채 안내하고 다시 저장할 수 있다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            recordRepository.saveFailure = ApiException.NetworkException()
            val viewModel = createLoadedViewModel()

            viewModel.sendIntent(TimelineRecordUiIntent.RequestSave)
            viewModel.sendIntent(TimelineRecordUiIntent.ConfirmEmotion)
            advanceUntilIdle()

            assertEquals(false, viewModel.state.value.isSavingRecord)
            assertTrue(viewModel.state.value.content is TimelineRecordUiContent.Record)
            assertEquals(0, navigationHelper.backCount)
            assertEquals(
                TimelineRecordUiSideEffect.ShowSnackbar("네트워크 상태를 확인한 뒤 다시 저장해주세요."),
                viewModel.sideEffect.first(),
            )

            recordRepository.saveFailure = null
            viewModel.sendIntent(TimelineRecordUiIntent.RequestSave)
            viewModel.sendIntent(TimelineRecordUiIntent.ConfirmEmotion)
            advanceUntilIdle()

            assertEquals(listOf(RECORD_DATE, RECORD_DATE), recordRepository.savedRecordDates)
            assertEquals(1, navigationHelper.backCount)
        }

    @Test
    fun `저장 중 중복 요청을 막는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val gate = CompletableDeferred<Unit>()
            recordRepository.saveGate = gate
            val viewModel = createLoadedViewModel()

            viewModel.sendIntent(TimelineRecordUiIntent.RequestSave)
            viewModel.sendIntent(TimelineRecordUiIntent.ConfirmEmotion)
            runCurrent()
            viewModel.sendIntent(TimelineRecordUiIntent.RequestSave)
            viewModel.sendIntent(TimelineRecordUiIntent.ConfirmEmotion)
            runCurrent()

            assertEquals(true, viewModel.state.value.isSavingRecord)
            assertEquals(listOf(RECORD_DATE), recordRepository.savedRecordDates)

            gate.complete(Unit)
            advanceUntilIdle()

            assertEquals(listOf(RECORD_DATE), recordRepository.savedRecordDates)
            assertEquals(1, navigationHelper.backCount)
        }

    @Test
    fun `저장 실패 뒤 큐에 쌓인 요청이 자동으로 재실행되지 않는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val gate = CompletableDeferred<Unit>()
            recordRepository.saveGate = gate
            recordRepository.saveFailure = ApiException.NetworkException()
            val viewModel = createLoadedViewModel()

            viewModel.sendIntent(TimelineRecordUiIntent.RequestSave)
            viewModel.sendIntent(TimelineRecordUiIntent.ConfirmEmotion)
            runCurrent()
            // 저장 I/O가 Intent 루프를 점유하지 않으므로 중복 요청은 큐가 아니라 가드에서 걸러진다.
            viewModel.sendIntent(TimelineRecordUiIntent.RequestSave)
            viewModel.sendIntent(TimelineRecordUiIntent.ConfirmEmotion)
            viewModel.sendIntent(TimelineRecordUiIntent.RequestSave)
            viewModel.sendIntent(TimelineRecordUiIntent.ConfirmEmotion)
            runCurrent()

            gate.complete(Unit)
            advanceUntilIdle()

            assertEquals(listOf(RECORD_DATE), recordRepository.savedRecordDates)
            assertEquals(false, viewModel.state.value.isSavingRecord)
            assertEquals(0, navigationHelper.backCount)
        }

    @Test
    fun `저장 중 뒤로가기 요청은 실패 이후에도 화면을 닫지 않는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val gate = CompletableDeferred<Unit>()
            recordRepository.saveGate = gate
            recordRepository.saveFailure = ApiException.NetworkException()
            val viewModel = createLoadedViewModel()

            viewModel.sendIntent(TimelineRecordUiIntent.RequestSave)
            viewModel.sendIntent(TimelineRecordUiIntent.ConfirmEmotion)
            runCurrent()
            viewModel.sendIntent(TimelineRecordUiIntent.NavigateBack)
            runCurrent()

            gate.complete(Unit)
            advanceUntilIdle()

            assertEquals(0, navigationHelper.backCount)
        }

    @Test
    fun `초안 추적 정리에 실패해도 저장 결과를 반영하고 이후 Intent를 계속 처리한다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            draftTaskCoordinator.discardFailure = IllegalStateException("DataStore 정리 실패")
            val viewModel = createLoadedViewModel()

            viewModel.sendIntent(TimelineRecordUiIntent.RequestSave)
            viewModel.sendIntent(TimelineRecordUiIntent.ConfirmEmotion)
            advanceUntilIdle()

            assertEquals(listOf(RECORD_DATE), recordRepository.savedRecordDates)
            assertEquals(false, viewModel.state.value.isSavingRecord)
            assertEquals(TimelineRecordUiContent.Unavailable, viewModel.state.value.content)
            assertEquals(listOf(UserMessage.DailyRecordSaved), messageHelper.sent)
            assertEquals(1, navigationHelper.backCount)

            // Intent 소비 루프가 살아 있어 후속 Intent가 계속 처리된다.
            viewModel.sendIntent(TimelineRecordUiIntent.RetryLoad)
            advanceUntilIdle()

            assertTrue(viewModel.state.value.content is TimelineRecordUiContent.Record)
        }

    // --- 읽기·편집 모드 (#275) ---

    @Test
    fun `초기 모드는 DRAFT는 편집 SAVED는 읽기다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val draft = createLoadedViewModel(record = timeline(events = listOf(event())))
            assertEquals(TimelineRecordMode.EDIT, draft.state.value.mode)

            val saved =
                createLoadedViewModel(
                    record = timeline(events = listOf(event()), status = DailyRecordStatus.SAVED),
                )
            assertEquals(TimelineRecordMode.READ, saved.state.value.mode)
        }

    @Test
    fun `SAVED 기록도 편집 모드로 들어가고 X로 닫는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel =
                createLoadedViewModel(
                    record = timeline(events = listOf(event()), status = DailyRecordStatus.SAVED),
                )

            viewModel.sendIntent(TimelineRecordUiIntent.EnterEditMode)
            runCurrent()
            assertEquals(TimelineRecordMode.EDIT, viewModel.state.value.mode)

            viewModel.sendIntent(TimelineRecordUiIntent.ExitEditMode)
            runCurrent()
            assertEquals(TimelineRecordMode.READ, viewModel.state.value.mode)
        }

    @Test
    fun `이벤트가 0건인 읽기 모드에서 이벤트 추가는 편집 모드로 바꾸고 만들기 화면을 연다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel =
                createLoadedViewModel(
                    record = timeline(events = emptyList(), status = DailyRecordStatus.SAVED),
                )
            assertEquals(TimelineRecordMode.READ, viewModel.state.value.mode)

            viewModel.sendIntent(TimelineRecordUiIntent.AddEvent)
            runCurrent()

            assertEquals(TimelineRecordMode.EDIT, viewModel.state.value.mode)
            assertEquals(listOf<Page>(TimelineEventCreatePage(RECORD_DATE)), navigationHelper.pages)
        }

    @Test
    fun `이벤트가 있는 읽기 모드에서는 이벤트 추가를 받지 않는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel =
                createLoadedViewModel(
                    record = timeline(events = listOf(event()), status = DailyRecordStatus.SAVED),
                )

            viewModel.sendIntent(TimelineRecordUiIntent.AddEvent)
            runCurrent()

            assertEquals(TimelineRecordMode.READ, viewModel.state.value.mode)
            assertTrue(navigationHelper.pages.isEmpty())
        }

    @Test
    fun `모드 전환은 기록 상태를 바꾸지 않는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel =
                createLoadedViewModel(
                    record = timeline(events = listOf(event()), status = DailyRecordStatus.SAVED),
                )

            viewModel.sendIntent(TimelineRecordUiIntent.EnterEditMode)
            runCurrent()

            val content = viewModel.state.value.content as TimelineRecordUiContent.Record
            assertEquals(true, content.value.isSaved)
            assertTrue(recordRepository.savedRecordDates.isEmpty())
        }

    @Test
    fun `편집 모드에서는 이벤트 편집과 메모가 열린다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel =
                createLoadedViewModel(
                    record = timeline(events = listOf(event(memo = "메모")), status = DailyRecordStatus.SAVED),
                )
            viewModel.sendIntent(TimelineRecordUiIntent.EnterEditMode)
            runCurrent()

            viewModel.sendIntent(TimelineRecordUiIntent.SelectEvent(timelineEventId = 1L))
            viewModel.sendIntent(TimelineRecordUiIntent.EditMemo(timelineEventId = 1L))
            runCurrent()

            assertTrue(navigationHelper.pages.isNotEmpty())
            assertEquals(1L, viewModel.state.value.memoEditor?.timelineEventId)
        }

    @Test
    fun `DRAFT 는 읽기 모드로 나가지 않는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createLoadedViewModel(record = timeline(events = listOf(event())))

            viewModel.sendIntent(TimelineRecordUiIntent.ExitEditMode)
            runCurrent()

            // 편집이 기본이라 나갈 곳이 없다. 화면에도 닫기 버튼을 띄우지 않는다.
            assertEquals(TimelineRecordMode.EDIT, viewModel.state.value.mode)
        }

    @Test
    fun `메모 편집 중에는 모드를 닫지 않는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createLoadedViewModel(record = timeline(events = listOf(event(memo = "메모"))))
            viewModel.sendIntent(TimelineRecordUiIntent.EditMemo(timelineEventId = 1L))
            runCurrent()

            viewModel.sendIntent(TimelineRecordUiIntent.ExitEditMode)
            runCurrent()

            // 결과를 받을 화면이 사라지지 않게 진행 중 작업을 먼저 끝내게 한다.
            assertEquals(TimelineRecordMode.EDIT, viewModel.state.value.mode)
        }

    @Test
    fun `지우고 같은 날짜로 다시 만든 기록은 편집 모드로 연다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            // 생성 결과는 조회를 거치지 않고 세션 방출로 들어온다. 날짜로만 보면 앞 기록에서 정한
            // 읽기 모드가 남아, 새 초안인데 질문·메모·편집이 모두 가려진다.
            val viewModel = createLoadedViewModel(record = timeline(status = DailyRecordStatus.SAVED))
            assertEquals(TimelineRecordMode.READ, viewModel.state.value.mode)

            repository.save(timeline(status = DailyRecordStatus.DRAFT).copy(dailyRecordId = DAILY_RECORD_ID + 1))
            advanceUntilIdle()

            assertEquals(TimelineRecordMode.EDIT, viewModel.state.value.mode)
        }

    @Test
    fun `세션이 갱신돼도 편집 모드를 유지한다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel =
                createLoadedViewModel(
                    record = timeline(events = listOf(event(memo = "메모")), status = DailyRecordStatus.SAVED),
                )
            viewModel.sendIntent(TimelineRecordUiIntent.EnterEditMode)
            runCurrent()

            viewModel.sendIntent(TimelineRecordUiIntent.EditMemo(timelineEventId = 1L))
            viewModel.sendIntent(TimelineRecordUiIntent.ChangeMemo(timelineEventId = 1L, value = "고친 메모"))
            viewModel.sendIntent(TimelineRecordUiIntent.CommitMemoEdit(timelineEventId = 1L))
            advanceUntilIdle()

            // 메모 저장마다 세션이 다시 방출되는데 그때마다 기록 상태로 모드를 되돌리면 안 된다.
            assertEquals(TimelineRecordMode.EDIT, viewModel.state.value.mode)
        }

    @Test
    fun `읽기 모드는 이벤트 편집과 메모를 막지만 기록 삭제는 연다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel =
                createLoadedViewModel(
                    record = timeline(events = listOf(event(memo = "메모")), status = DailyRecordStatus.SAVED),
                )

            viewModel.sendIntent(TimelineRecordUiIntent.SelectEvent(timelineEventId = 1L))
            viewModel.sendIntent(TimelineRecordUiIntent.EditMemo(timelineEventId = 1L))
            viewModel.sendIntent(TimelineRecordUiIntent.RequestDelete)
            runCurrent()

            assertTrue(navigationHelper.pages.isEmpty())
            assertEquals(null, viewModel.state.value.memoEditor)
            // 하루 기록 삭제는 내용 편집과 별개인 기록 단위 관리 동작이라 읽기 모드에서도 열린다.
            assertEquals(TimelineDeleteDialogState.Confirmation, viewModel.state.value.deleteDialogState)
        }

    @Test
    fun `저장 중에는 이벤트 선택과 메모 편집을 막는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val gate = CompletableDeferred<Unit>()
            recordRepository.saveGate = gate
            val viewModel = createLoadedViewModel()

            viewModel.sendIntent(TimelineRecordUiIntent.RequestSave)
            viewModel.sendIntent(TimelineRecordUiIntent.ConfirmEmotion)
            runCurrent()
            viewModel.sendIntent(TimelineRecordUiIntent.SelectEvent(timelineEventId = 1L))
            viewModel.sendIntent(TimelineRecordUiIntent.EditMemo(timelineEventId = 1L))
            runCurrent()

            assertTrue(navigationHelper.pages.isEmpty())
            assertEquals(null, viewModel.state.value.memoEditor)

            gate.complete(Unit)
            advanceUntilIdle()
        }

    @Test
    fun `삭제 요청 Intent는 하루 삭제 확인 상태를 연다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createLoadedViewModel()

            viewModel.sendIntent(TimelineRecordUiIntent.RequestDelete)
            runCurrent()

            assertEquals(TimelineDeleteDialogState.Confirmation, viewModel.state.value.deleteDialogState)
            assertEquals(RECORD_DATE, viewModel.state.value.deleteTarget?.recordDate)
        }

    @Test
    fun `하루 삭제 성공은 기록과 홈 draft 상태를 초기화하고 완료 확인 뒤 이동한다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createLoadedViewModel()

            viewModel.sendIntent(TimelineRecordUiIntent.RequestDelete)
            viewModel.sendIntent(TimelineRecordUiIntent.ConfirmDelete)
            viewModel.sendIntent(TimelineRecordUiIntent.ConfirmDelete)
            advanceUntilIdle()

            assertEquals(listOf(RECORD_DATE), recordRepository.deletedRecordDates)
            assertEquals(null, repository.timeline.value)
            assertEquals(1, draftTaskCoordinator.discardCount)
            assertEquals(DraftTaskTrackingState.Idle, draftTaskCoordinator.state.value)
            assertEquals(TimelineDeleteDialogState.Success, viewModel.state.value.deleteDialogState)
            assertEquals(0, navigationHelper.backCount)

            viewModel.sendIntent(TimelineRecordUiIntent.FinishDelete)
            runCurrent()

            assertEquals(1, navigationHelper.backCount)
        }

    @Test
    fun `사진 삭제 실패는 하루 기록과 홈 draft 상태를 유지하고 재시도할 수 있다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createLoadedViewModel()
            recordRepository.failure = ApiException.ServerException(errorCode = -1017, rawCode = 502)

            viewModel.sendIntent(TimelineRecordUiIntent.RequestDelete)
            viewModel.sendIntent(TimelineRecordUiIntent.ConfirmDelete)
            advanceUntilIdle()

            assertTrue(viewModel.state.value.deleteDialogState is TimelineDeleteDialogState.RetryableError)
            assertTrue(repository.timeline.value != null)
            assertEquals(0, draftTaskCoordinator.discardCount)

            recordRepository.failure = null
            viewModel.sendIntent(TimelineRecordUiIntent.ConfirmDelete)
            advanceUntilIdle()

            assertEquals(TimelineDeleteDialogState.Success, viewModel.state.value.deleteDialogState)
            assertEquals(1, draftTaskCoordinator.discardCount)
        }

    @Test
    fun `삭제한 기록과 활성 draft 날짜가 다르면 draft 작업을 유지한다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            draftTaskCoordinator.setActiveTask(LocalDate.of(2026, 5, 7))
            val viewModel = createLoadedViewModel()

            viewModel.sendIntent(TimelineRecordUiIntent.RequestDelete)
            viewModel.sendIntent(TimelineRecordUiIntent.ConfirmDelete)
            advanceUntilIdle()

            assertEquals(TimelineDeleteDialogState.Success, viewModel.state.value.deleteDialogState)
            assertEquals(0, draftTaskCoordinator.discardCount)
            val activeTask = (draftTaskCoordinator.state.value as DraftTaskTrackingState.WithTask).task
            assertEquals(LocalDate.of(2026, 5, 7), activeTask.recordDate)
        }

    @Test
    fun `이미 없는 하루 기록은 사용할 수 없는 상태로 전환하고 안내한다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createLoadedViewModel()
            recordRepository.failure =
                ApiException.ClientException(
                    errorCode = -404,
                    rawCode = 404,
                )

            viewModel.sendIntent(TimelineRecordUiIntent.RequestDelete)
            viewModel.sendIntent(TimelineRecordUiIntent.ConfirmDelete)
            advanceUntilIdle()

            assertEquals(TimelineRecordUiContent.Unavailable, viewModel.state.value.content)
            assertEquals(TimelineDeleteDialogState.Hidden, viewModel.state.value.deleteDialogState)
            assertEquals(
                TimelineRecordUiSideEffect.ShowSnackbar("이미 삭제됐거나 접근할 수 없는 기록이에요."),
                viewModel.sideEffect.first(),
            )
        }

    @Test
    fun `하루 기록 삭제에 SAVED 충돌이 와도 전용 안내 없이 재시도 오류로 남는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createLoadedViewModel()
            recordRepository.failure =
                ApiException.ConflictException(
                    errorCode = -1003,
                    rawCode = 409,
                )

            viewModel.sendIntent(TimelineRecordUiIntent.RequestDelete)
            viewModel.sendIntent(TimelineRecordUiIntent.ConfirmDelete)
            advanceUntilIdle()

            // 서버가 SAVED 에서도 하루 기록 삭제를 허용하므로 -1003 전용 분기를 두지 않는다.
            assertTrue(viewModel.state.value.deleteDialogState is TimelineDeleteDialogState.RetryableError)
            assertTrue(viewModel.state.value.content is TimelineRecordUiContent.Record)
        }

    @Test
    fun `공통 정책으로 처리된 실패는 추가 오류 다이얼로그 없이 닫는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createLoadedViewModel()
            recordRepository.failure = ApiException.ServerException(rawCode = 500)

            viewModel.sendIntent(TimelineRecordUiIntent.RequestDelete)
            viewModel.sendIntent(TimelineRecordUiIntent.ConfirmDelete)
            advanceUntilIdle()

            assertEquals(TimelineDeleteDialogState.Hidden, viewModel.state.value.deleteDialogState)
            assertEquals(null, viewModel.state.value.deleteTarget)
            assertTrue(repository.timeline.value != null)
            assertEquals(0, draftTaskCoordinator.discardCount)
        }

    /** 기록 날짜([RECORD_DATE])가 "오늘"이 되도록 고정한다 — 안내 문구 검증에 기준 시각이 필요하다. */
    private var clock: Clock = Clock.fixed(Instant.parse("2026-05-08T12:00:00Z"), ZoneOffset.UTC)

    @Test
    fun `편집 모드에서 이벤트를 지우면 목록에서 빠진다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel =
                createLoadedViewModel(
                    timeline(events = listOf(event(), event(timelineEventId = 2L))),
                )

            viewModel.sendIntent(TimelineRecordUiIntent.RequestEventDelete(2L))
            advanceUntilIdle()
            assertEquals(
                TimelineEventDeleteDialogState.Confirmation(2L),
                viewModel.state.value.eventDeleteDialogState,
            )

            viewModel.sendIntent(TimelineRecordUiIntent.ConfirmEventDelete)
            advanceUntilIdle()

            assertEquals(listOf(2L), recordRepository.deletedEventIds)
            assertEquals(TimelineEventDeleteDialogState.Hidden, viewModel.state.value.eventDeleteDialogState)
            val record = (viewModel.state.value.content as TimelineRecordUiContent.Record).value
            assertEquals(listOf(1L), record.events.map { it.timelineEventId })
        }

    @Test
    fun `마지막 이벤트를 지우면 기록은 남고 타임라인만 빈다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createLoadedViewModel()

            viewModel.sendIntent(TimelineRecordUiIntent.RequestEventDelete(1L))
            viewModel.sendIntent(TimelineRecordUiIntent.ConfirmEventDelete)
            advanceUntilIdle()

            val record = (viewModel.state.value.content as TimelineRecordUiContent.Record).value
            assertTrue(record.events.isEmpty())
        }

    @Test
    fun `읽기 모드에서는 이벤트 삭제 요청을 받지 않는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createLoadedViewModel(timeline(status = DailyRecordStatus.SAVED))
            assertEquals(TimelineRecordMode.READ, viewModel.state.value.mode)

            viewModel.sendIntent(TimelineRecordUiIntent.RequestEventDelete(1L))
            advanceUntilIdle()

            assertEquals(TimelineEventDeleteDialogState.Hidden, viewModel.state.value.eventDeleteDialogState)
            assertTrue(recordRepository.deletedEventIds.isEmpty())
        }

    @Test
    fun `삭제 확인 창이 떠 있는 동안에는 메모 편집과 모드 전환을 막는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createLoadedViewModel(timeline(status = DailyRecordStatus.SAVED))
            viewModel.sendIntent(TimelineRecordUiIntent.EnterEditMode)
            advanceUntilIdle()

            viewModel.sendIntent(TimelineRecordUiIntent.RequestEventDelete(1L))
            advanceUntilIdle()

            viewModel.sendIntent(TimelineRecordUiIntent.EditMemo(1L))
            viewModel.sendIntent(TimelineRecordUiIntent.ExitEditMode)
            advanceUntilIdle()

            assertNull(viewModel.state.value.memoEditor)
            assertEquals(TimelineRecordMode.EDIT, viewModel.state.value.mode)
        }

    @Test
    fun `이벤트 삭제에 실패하면 같은 이벤트로 다시 시도한다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel =
                createLoadedViewModel(
                    timeline(events = listOf(event(), event(timelineEventId = 2L))),
                )
            recordRepository.deleteEventFailure = ApiException.NetworkException()

            viewModel.sendIntent(TimelineRecordUiIntent.RequestEventDelete(2L))
            viewModel.sendIntent(TimelineRecordUiIntent.ConfirmEventDelete)
            advanceUntilIdle()

            val failed = viewModel.state.value.eventDeleteDialogState
            assertTrue(failed is TimelineEventDeleteDialogState.RetryableError)
            assertEquals(2L, (failed as TimelineEventDeleteDialogState.Active).timelineEventId)

            recordRepository.deleteEventFailure = null
            viewModel.sendIntent(TimelineRecordUiIntent.ConfirmEventDelete)
            advanceUntilIdle()

            assertEquals(listOf(2L, 2L), recordRepository.deletedEventIds)
            assertEquals(TimelineEventDeleteDialogState.Hidden, viewModel.state.value.eventDeleteDialogState)
        }

    @Test
    fun `지우려던 이벤트가 이미 없으면 기록을 다시 조회한다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createLoadedViewModel()
            recordRepository.deleteEventFailure = ApiException.ClientException(errorCode = -404, rawCode = 404)

            viewModel.sendIntent(TimelineRecordUiIntent.RequestEventDelete(1L))
            viewModel.sendIntent(TimelineRecordUiIntent.ConfirmEventDelete)
            advanceUntilIdle()

            assertEquals(TimelineEventDeleteDialogState.Hidden, viewModel.state.value.eventDeleteDialogState)
            // 하루 기록 자체는 살아 있다 — 화면을 닫지 않고 목록만 서버 기준으로 되돌린다.
            assertTrue(viewModel.state.value.content is TimelineRecordUiContent.Record)
            assertEquals(listOf(RECORD_DATE, RECORD_DATE), recordRepository.requestedRecordDates)
        }

    @Test
    fun `삭제 응답을 기다리는 동안 들어온 Intent 는 삭제가 끝난 뒤에도 실행되지 않는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel =
                createLoadedViewModel(
                    timeline(events = listOf(event(), event(timelineEventId = 2L))),
                )
            val gate = CompletableDeferred<Unit>()
            recordRepository.deleteEventGate = gate

            viewModel.sendIntent(TimelineRecordUiIntent.RequestEventDelete(2L))
            viewModel.sendIntent(TimelineRecordUiIntent.ConfirmEventDelete)
            runCurrent()
            assertTrue(viewModel.state.value.eventDeleteDialogState is TimelineEventDeleteDialogState.Deleting)

            // 삭제가 도는 동안 들어온 요청들. 직렬 루프를 점유하면 이것들이 큐에 쌓였다가
            // 삭제가 끝나 상태가 풀린 뒤 실행된다.
            viewModel.sendIntent(TimelineRecordUiIntent.AddEvent)
            viewModel.sendIntent(TimelineRecordUiIntent.SelectEvent(1L))
            viewModel.sendIntent(TimelineRecordUiIntent.EditMemo(1L))
            runCurrent()

            gate.complete(Unit)
            advanceUntilIdle()

            assertEquals(TimelineEventDeleteDialogState.Hidden, viewModel.state.value.eventDeleteDialogState)
            assertTrue(navigationHelper.pages.isEmpty())
            assertNull(viewModel.state.value.memoEditor)
        }

    @Test
    fun `삭제 확인 창이 떠 있으면 감정 시트도 저장도 시작하지 않는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createLoadedViewModel()

            viewModel.sendIntent(TimelineRecordUiIntent.RequestEventDelete(1L))
            advanceUntilIdle()

            viewModel.sendIntent(TimelineRecordUiIntent.RequestSave)
            viewModel.sendIntent(TimelineRecordUiIntent.ConfirmEmotion)
            advanceUntilIdle()

            assertNull(viewModel.state.value.emotionSheet)
            assertTrue(recordRepository.savedRecordDates.isEmpty())
            assertEquals(
                TimelineEventDeleteDialogState.Confirmation(1L),
                viewModel.state.value.eventDeleteDialogState,
            )
        }

    private fun createViewModel() =
        TimelineRecordViewModel(
            observeTimelineRecordUseCase = ObserveTimelineRecordUseCase(repository),
            getDailyRecordUseCase =
                GetDailyRecordUseCase(
                    repository = recordRepository,
                    messageHelper = NoOpMessageHelper,
                ),
            saveTimelineRecordUseCase = SaveTimelineRecordUseCase(repository),
            updateTimelineEventMemoUseCase =
                UpdateTimelineEventMemoUseCase(
                    repository = recordRepository,
                    sessionRepository = repository,
                    messageHelper = NoOpMessageHelper,
                ),
            updateTimelineEventPlaceUseCase =
                UpdateTimelineEventPlaceUseCase(
                    repository = recordRepository,
                    sessionRepository = repository,
                    messageHelper = NoOpMessageHelper,
                ),
            completeDailyRecordUseCase =
                CompleteDailyRecordUseCase(
                    repository = recordRepository,
                    sessionRepository = repository,
                    reminderRepository = FakeDailyReminderRepository(),
                    messageHelper = NoOpMessageHelper,
                ),
            updateDailyRecordEmotionUseCase =
                UpdateDailyRecordEmotionUseCase(
                    repository = recordRepository,
                    sessionRepository = repository,
                    messageHelper = NoOpMessageHelper,
                ),
            deleteDailyRecordUseCase =
                DeleteDailyRecordUseCase(
                    repository = recordRepository,
                    sessionRepository = repository,
                    messageHelper = NoOpMessageHelper,
                ),
            deleteTimelineEventUseCase =
                DeleteTimelineEventUseCase(
                    repository = recordRepository,
                    sessionRepository = repository,
                    messageHelper = NoOpMessageHelper,
                ),
            draftTaskCoordinator = draftTaskCoordinator,
            navigationHelper = navigationHelper,
            messageHelper = messageHelper,
            analyticsHelper = analyticsHelper,
            recordTimelineEditUseCase = RecordTimelineEditUseCase(editLogRepository),
            takeTimelineEditLogUseCase = TakeTimelineEditLogUseCase(editLogRepository),
            observeUserProfileUseCase = ObserveUserProfileUseCase(userProfileCoordinator),
            observeTutorialSeen = ObserveTutorialSeenUseCase(tutorialRepository),
            getTutorialEntryPoint = GetTutorialEntryPointUseCase(tutorialRepository),
            markTutorialSeen = MarkTutorialSeenUseCase(tutorialRepository),
            tutorialReplayRequests = tutorialReplayRequests,
            clock = clock,
        )

    private val analyticsHelper = RecordingAnalyticsHelper()
    private val editLogRepository = InMemoryEditLogRepository()
    private val userProfileCoordinator = FakeUserProfileCoordinator()

    @Test
    fun `초안을 열면 초안 상태로 열람을 기록한다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            createLoadedViewModel()

            assertEquals(
                listOf(
                    AnalyticsEvent.TimelineOpened(
                        AnalyticsTimelineState.DRAFT,
                        AnalyticsRecordDayRelation.of(RECORD_DATE, clock),
                        RECORD_DATE,
                    ),
                ),
                analyticsHelper.logged,
            )
        }

    @Test
    fun `완료한 지난 기록을 열면 연 자리와 경과 구간으로 지난 기록 열람도 남긴다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            clock = Clock.fixed(Instant.parse("2026-05-15T12:00:00Z"), ZoneOffset.UTC)
            recordRepository.dailyRecordResult = Result.success(timeline(status = DailyRecordStatus.SAVED))
            val viewModel = createViewModel()

            viewModel.sendIntent(TimelineRecordUiIntent.Initialize(RECORD_DATE, AnalyticsEntryPoint.CALENDAR))
            advanceUntilIdle()

            assertEquals(
                listOf(
                    AnalyticsEvent.TimelineOpened(
                        AnalyticsTimelineState.SAVED,
                        AnalyticsRecordDayRelation.OLDER,
                        RECORD_DATE,
                    ),
                    AnalyticsEvent.TimelinePastRecordOpened(AnalyticsRecordAgeBucket.D7_29, AnalyticsEntryPoint.CALENDAR, RECORD_DATE),
                ),
                analyticsHelper.logged,
            )
        }

    @Test
    fun `지난 날짜라도 작성 중인 기록은 지난 기록 열람으로 남기지 않는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            clock = Clock.fixed(Instant.parse("2026-05-15T12:00:00Z"), ZoneOffset.UTC)
            createLoadedViewModel(timeline(status = DailyRecordStatus.DRAFT))

            assertTrue(analyticsHelper.logged.none { it is AnalyticsEvent.TimelinePastRecordOpened })
        }

    @Test
    fun `오늘 완료한 기록은 지난 기록 열람으로 남기지 않는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            createLoadedViewModel(timeline(status = DailyRecordStatus.SAVED))

            assertTrue(analyticsHelper.logged.none { it is AnalyticsEvent.TimelinePastRecordOpened })
        }

    @Test
    fun `완료 절차를 시작하고 확정되면 그 날짜로 한 번만 완료를 기록한다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createLoadedViewModel()
            val relation = AnalyticsRecordDayRelation.of(RECORD_DATE, clock)

            viewModel.sendIntent(TimelineRecordUiIntent.RequestSave)
            runCurrent()
            viewModel.sendIntent(TimelineRecordUiIntent.ConfirmEmotion)
            advanceUntilIdle()

            assertTrue(AnalyticsEvent.TimelineCompletionStarted(relation, RECORD_DATE) in analyticsHelper.logged)
            assertEquals(
                listOf(
                    AnalyticsDedupeKeys.timelineCompleted(RECORD_DATE, userId = null) to
                        AnalyticsEvent.TimelineCompleted(
                            recordDayRelation = relation,
                            recordDate = RECORD_DATE,
                            completionOutcome = AnalyticsCompletionOutcome.TRANSITIONED,
                            // 기본 이벤트는 질문이 없어 직접 추가한 것으로 센다.
                            eventSummary = summary(manualEventCount = 1),
                        ),
                ),
                analyticsHelper.loggedOnce,
            )
        }

    @Test
    fun `완료에 AI·직접 추가 이벤트별 메모와 완료 전 수정·삭제 건수를 싣는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel =
                createLoadedViewModel(
                    record =
                        timeline(
                            events =
                                listOf(
                                    event(timelineEventId = 1L, question = "누구와 있었나요?", memo = "친구랑"),
                                    event(timelineEventId = 2L, question = "무엇을 했나요?"),
                                    event(timelineEventId = 3L, question = "어디였나요?"),
                                    event(timelineEventId = 4L, memo = "직접 쓴 일정"),
                                ),
                        ),
                )
            viewModel.sendIntent(TimelineRecordUiIntent.RequestEventDelete(timelineEventId = 3L))
            viewModel.sendIntent(TimelineRecordUiIntent.ConfirmEventDelete)
            advanceUntilIdle()
            editLogRepository.markEdited(RECORD_DATE, 2L)
            // 실기기에서는 확정되면 세션이 비고 화면이 그 즉시 기록을 내린 뒤에 결과를 받는다.
            // 그 순서에서도 목록을 잃지 않아야 한다(결과를 받을 때 목록을 읽으면 전부 0 이 나갔다).
            recordRepository.beforeSaveReturns = {
                repository.clear()
                yield()
            }

            viewModel.sendIntent(TimelineRecordUiIntent.RequestSave)
            runCurrent()
            viewModel.sendIntent(TimelineRecordUiIntent.ConfirmEmotion)
            advanceUntilIdle()

            val completed = analyticsHelper.loggedOnce.single().second as AnalyticsEvent.TimelineCompleted
            assertEquals(
                summary(
                    aiEventCount = 2,
                    aiMemoEventCount = 1,
                    aiEditedEventCount = 1,
                    aiDeletedEventCount = 1,
                    manualEventCount = 1,
                    manualMemoEventCount = 1,
                ),
                completed.eventSummary,
            )
            assertEquals(AnalyticsTimelineEditLog.EMPTY, editLogRepository.take(RECORD_DATE))
        }

    @Test
    fun `직접 추가한 이벤트를 지운 것은 AI 삭제로 세지 않는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel =
                createLoadedViewModel(
                    record = timeline(events = listOf(event(timelineEventId = 1L), event(timelineEventId = 2L))),
                )

            viewModel.sendIntent(TimelineRecordUiIntent.RequestEventDelete(timelineEventId = 1L))
            viewModel.sendIntent(TimelineRecordUiIntent.ConfirmEventDelete)
            advanceUntilIdle()

            assertEquals(AnalyticsTimelineEditLog.EMPTY, editLogRepository.take(RECORD_DATE))
        }

    @Test
    fun `기록을 지우면 그 날짜 완료 판정을 잊어 다시 완료할 수 있게 한다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            // 지운 날짜는 기록이 없는 날로 돌아간다. 판정만 남으면 다시 완료해도 영영 기록되지 않는다.
            val viewModel = createLoadedViewModel()

            viewModel.sendIntent(TimelineRecordUiIntent.RequestDelete)
            viewModel.sendIntent(TimelineRecordUiIntent.ConfirmDelete)
            advanceUntilIdle()

            // 뿌리 키로 지운다 — 지우는 시점에 회원 정보를 아직 못 받았을 수 있다.
            assertEquals(listOf(AnalyticsDedupeKeys.timelineCompletedRoot(RECORD_DATE)), analyticsHelper.forgotten)
        }

    @Test
    fun `회원 식별자를 알면 완료 판정을 회원 단위로 가른다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            // 설치 단위로 두면 한 기기에서 계정을 바꿨을 때 두 번째 계정의 같은 날짜 완료가 막힌다.
            userProfileCoordinator.profile.value = UserProfile.of("김소마", userId = 42L)
            val viewModel = createLoadedViewModel()

            viewModel.sendIntent(TimelineRecordUiIntent.RequestSave)
            runCurrent()
            viewModel.sendIntent(TimelineRecordUiIntent.ConfirmEmotion)
            advanceUntilIdle()

            assertEquals(AnalyticsDedupeKeys.timelineCompleted(RECORD_DATE, userId = 42L), analyticsHelper.loggedOnce.single().first)
        }

    @Test
    fun `완료 저장이 실패하면 실패 코드와 함께 기록한다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            recordRepository.saveFailure = ApiException.NetworkException()
            val viewModel = createLoadedViewModel()

            viewModel.sendIntent(TimelineRecordUiIntent.RequestSave)
            runCurrent()
            viewModel.sendIntent(TimelineRecordUiIntent.ConfirmEmotion)
            advanceUntilIdle()

            val failed = analyticsHelper.logged.filterIsInstance<AnalyticsEvent.TimelineCompletionFailed>().single()
            assertEquals(AnalyticsFailureCode.NETWORK, failed.failureCode)
            assertTrue(analyticsHelper.loggedOnce.isEmpty())
        }

    @Test
    fun `저장된 기록의 편집 모드에서 감정을 바꾼다`() =
        runTest {
            val viewModel = createLoadedViewModel(timeline(status = DailyRecordStatus.SAVED, emotion = TimelineEmotion.NEUTRAL))
            viewModel.sendIntent(TimelineRecordUiIntent.EnterEditMode)
            advanceUntilIdle()

            viewModel.sendIntent(TimelineRecordUiIntent.EditEmotion)
            advanceUntilIdle()
            viewModel.sendIntent(TimelineRecordUiIntent.SelectEmotion(TimelineEmotion.HAPPY))
            viewModel.sendIntent(TimelineRecordUiIntent.ConfirmEmotion)
            advanceUntilIdle()

            assertEquals(listOf(RECORD_DATE to TimelineEmotion.HAPPY), recordRepository.updatedEmotions)
            val record = (viewModel.state.value.content as TimelineRecordUiContent.Record).value
            assertEquals(TimelineEmotion.HAPPY, record.emotion)
            assertNull(viewModel.state.value.emotionSheet)
        }

    @Test
    fun `감정을 바꾼 뒤 메모를 저장해도 감정이 되돌아가지 않는다`() =
        runTest {
            // 화면이 세션을 구독하므로, 세션에 감정을 남기지 않으면 메모 저장이 세션을 재방출하는
            // 순간 옛 감정으로 덮인다.
            val viewModel =
                createLoadedViewModel(timeline(status = DailyRecordStatus.SAVED, emotion = TimelineEmotion.NEUTRAL))
            viewModel.sendIntent(TimelineRecordUiIntent.EnterEditMode)
            advanceUntilIdle()
            viewModel.sendIntent(TimelineRecordUiIntent.EditEmotion)
            advanceUntilIdle()
            viewModel.sendIntent(TimelineRecordUiIntent.SelectEmotion(TimelineEmotion.HAPPY))
            viewModel.sendIntent(TimelineRecordUiIntent.ConfirmEmotion)
            advanceUntilIdle()

            viewModel.sendIntent(TimelineRecordUiIntent.EditMemo(timelineEventId = 1L))
            advanceUntilIdle()
            viewModel.sendIntent(TimelineRecordUiIntent.ChangeMemo(timelineEventId = 1L, value = "메모"))
            viewModel.sendIntent(TimelineRecordUiIntent.CommitMemoEdit(timelineEventId = 1L))
            advanceUntilIdle()

            val record = (viewModel.state.value.content as TimelineRecordUiContent.Record).value
            assertEquals(TimelineEmotion.HAPPY, record.emotion)
        }

    @Test
    fun `수정 시트는 지금 감정을 미리 골라 둔다`() =
        runTest {
            // 바꾸러 온 사람에게 기본값을 다시 고르게 하면 무엇이 현재 값인지 시트가 알려 주지 않는다.
            val viewModel = createLoadedViewModel(timeline(status = DailyRecordStatus.SAVED, emotion = TimelineEmotion.UNHAPPY))
            viewModel.sendIntent(TimelineRecordUiIntent.EnterEditMode)
            advanceUntilIdle()

            viewModel.sendIntent(TimelineRecordUiIntent.EditEmotion)
            advanceUntilIdle()

            assertEquals(TimelineEmotion.UNHAPPY, viewModel.state.value.emotionSheet?.selected)
        }

    @Test
    fun `읽기 모드에서는 감정 수정 시트가 열리지 않는다`() =
        runTest {
            // 감정은 읽기 모드에서 보여 주기만 한다.
            val viewModel = createLoadedViewModel(timeline(status = DailyRecordStatus.SAVED, emotion = TimelineEmotion.HAPPY))

            viewModel.sendIntent(TimelineRecordUiIntent.EditEmotion)
            advanceUntilIdle()

            assertNull(viewModel.state.value.emotionSheet)
        }

    @Test
    fun `저장 전 기록은 감정 수정 시트를 열지 않는다`() =
        runTest {
            // 최초 감정은 작성 완료가 정한다. 서버도 DRAFT 에는 409 를 낸다.
            val viewModel = createLoadedViewModel(timeline(status = DailyRecordStatus.DRAFT))

            viewModel.sendIntent(TimelineRecordUiIntent.EditEmotion)
            advanceUntilIdle()

            assertNull(viewModel.state.value.emotionSheet)
            assertEquals(emptyList<Pair<LocalDate, TimelineEmotion>>(), recordRepository.updatedEmotions)
        }

    @Test
    fun `메모 저장은 바로 보내지 않고 화면을 나갈 때 사건마다 마지막 것 한 건만 보낸다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createLoadedViewModel()

            commitMemo(viewModel, "첫 메모")
            commitMemo(viewModel, "고친 메모입니다")
            assertTrue(analyticsHelper.logged.none { it is AnalyticsEvent.TimelineMemoSaved })

            viewModel.sendIntent(TimelineRecordUiIntent.Leave)
            advanceUntilIdle()

            val saved = analyticsHelper.logged.filterIsInstance<AnalyticsEvent.TimelineMemoSaved>().single()
            assertEquals(
                AnalyticsTimelineEventTarget(
                    timelineEventId = 1L,
                    eventType = TimelineEventType.WORK,
                    photoCount = 0,
                    recordState = AnalyticsTimelineState.DRAFT,
                    recordDate = RECORD_DATE,
                ),
                saved.target,
            )
            assertEquals(8, saved.memoLength)
        }

    @Test
    fun `모으는 사이 원래 메모로 되돌렸으면 메모 저장을 보내지 않는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createLoadedViewModel(timeline(events = listOf(event(memo = "원래 메모"))))

            commitMemo(viewModel, "잠깐 바꾼 메모")
            commitMemo(viewModel, "원래 메모")
            viewModel.sendIntent(TimelineRecordUiIntent.Leave)
            advanceUntilIdle()

            assertTrue(analyticsHelper.logged.none { it is AnalyticsEvent.TimelineMemoSaved })
        }

    @Test
    fun `기록을 완료하면 모아 둔 메모 저장을 작성 중 상태로 보낸다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createLoadedViewModel()
            commitMemo(viewModel, "메모")

            viewModel.sendIntent(TimelineRecordUiIntent.RequestSave)
            runCurrent()
            viewModel.sendIntent(TimelineRecordUiIntent.ConfirmEmotion)
            advanceUntilIdle()

            val saved = analyticsHelper.logged.filterIsInstance<AnalyticsEvent.TimelineMemoSaved>().single()
            assertEquals(AnalyticsTimelineState.DRAFT, saved.target.recordState)
            assertEquals(2, saved.memoLength)
        }

    @Test
    fun `메모를 지우면 글자 수 0 으로 보낸다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createLoadedViewModel(timeline(events = listOf(event(memo = "지울 메모"))))

            commitMemo(viewModel, "")
            viewModel.sendIntent(TimelineRecordUiIntent.Leave)
            advanceUntilIdle()

            assertEquals(0, analyticsHelper.logged.filterIsInstance<AnalyticsEvent.TimelineMemoSaved>().single().memoLength)
        }

    @Test
    fun `타임라인에서 사건을 지우면 삭제를 보낸다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createLoadedViewModel(timeline(events = listOf(event(timelineEventId = 1L), event(timelineEventId = 2L))))

            viewModel.sendIntent(TimelineRecordUiIntent.RequestEventDelete(timelineEventId = 2L))
            viewModel.sendIntent(TimelineRecordUiIntent.ConfirmEventDelete)
            advanceUntilIdle()

            val deleted = analyticsHelper.logged.filterIsInstance<AnalyticsEvent.TimelineEventDeleted>().single()
            assertEquals(2L, deleted.target.timelineEventId)
            assertEquals(TimelineEventType.WORK, deleted.target.eventType)
        }

    private fun TestScope.commitMemo(
        viewModel: TimelineRecordViewModel,
        memo: String,
    ) {
        viewModel.sendIntent(TimelineRecordUiIntent.EditMemo(timelineEventId = 1L))
        viewModel.sendIntent(TimelineRecordUiIntent.ChangeMemo(timelineEventId = 1L, value = memo))
        viewModel.sendIntent(TimelineRecordUiIntent.CommitMemoEdit(timelineEventId = 1L))
        advanceUntilIdle()
    }

    @Test
    fun `보지 않았으면 내용 있는 초안에 처음 도착할 때 코치마크를 시작한다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            tutorialRepository.seen.value = false

            val viewModel = createLoadedViewModel()

            assertEquals(TimelineCoachmarkStep.entries.first(), viewModel.state.value.coachmark)
        }

    @Test
    fun `이미 봤으면 코치마크를 띄우지 않는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createLoadedViewModel()

            assertNull(viewModel.state.value.coachmark)
        }

    @Test
    fun `저장한 기록과 빈 초안에는 코치마크를 띄우지 않는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            tutorialRepository.seen.value = false

            val saved = createLoadedViewModel(record = timeline(status = DailyRecordStatus.SAVED))
            assertNull(saved.state.value.coachmark)

            val empty = createLoadedViewModel(record = timeline(events = emptyList()))
            assertNull(empty.state.value.coachmark)
        }

    @Test
    fun `코치마크를 끝까지 넘기면 다시 띄우지 않는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            tutorialRepository.seen.value = false
            val viewModel = createLoadedViewModel()

            val visited = mutableListOf<TimelineCoachmarkStep>()
            repeat(TimelineCoachmarkStep.entries.size) {
                viewModel.state.value.coachmark?.let(visited::add)
                viewModel.sendIntent(TimelineRecordUiIntent.NextCoachmark)
                advanceUntilIdle()
            }

            assertEquals(TimelineCoachmarkStep.entries, visited)
            assertNull(viewModel.state.value.coachmark)
            assertTrue(tutorialRepository.seen.value)
        }

    @Test
    fun `코치마크를 건너뛰면 다시 띄우지 않는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            tutorialRepository.seen.value = false
            val viewModel = createLoadedViewModel()

            viewModel.sendIntent(TimelineRecordUiIntent.SkipCoachmark)
            advanceUntilIdle()

            assertNull(viewModel.state.value.coachmark)
            assertTrue(tutorialRepository.seen.value)
        }

    @Test
    fun `화면을 떠나면 코치마크를 거두고 다음에 열 때 다시 짚는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            tutorialRepository.seen.value = false
            val viewModel = createLoadedViewModel()

            viewModel.sendIntent(TimelineRecordUiIntent.Leave)
            advanceUntilIdle()
            assertNull(viewModel.state.value.coachmark)
            assertEquals(false, tutorialRepository.seen.value)

            viewModel.sendIntent(TimelineRecordUiIntent.Initialize(RECORD_DATE))
            advanceUntilIdle()

            assertEquals(TimelineCoachmarkStep.entries.first(), viewModel.state.value.coachmark)
        }

    @Test
    fun `튜토리얼을 마치지 않은 초안을 떠나 다른 날짜의 저장한 기록을 열면 이전 초안을 짚지 않는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            tutorialRepository.seen.value = false
            val viewModel = createLoadedViewModel()
            assertEquals(TimelineCoachmarkStep.entries.first(), viewModel.state.value.coachmark)
            viewModel.sendIntent(TimelineRecordUiIntent.Leave)
            advanceUntilIdle()

            // 새 기록 조회를 붙잡아 이전 초안이 남아 있을 틈을 만든다.
            val gate = CompletableDeferred<DailyTimeline>()
            recordRepository.dailyRecordGate = gate
            viewModel.sendIntent(TimelineRecordUiIntent.Initialize(OTHER_RECORD_DATE))
            advanceUntilIdle()
            assertNull(viewModel.state.value.coachmark)

            gate.complete(timeline(status = DailyRecordStatus.SAVED).copy(dailyRecordId = 99L, recordDate = OTHER_RECORD_DATE))
            advanceUntilIdle()

            assertEquals(TimelineRecordMode.READ, viewModel.state.value.mode)
            assertNull(viewModel.state.value.coachmark)
        }

    @Test
    fun `코치마크를 끝까지 넘기면 처음 보는 회차의 모든 단계와 완료를 남긴다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            tutorialRepository.seen.value = false
            val viewModel = createLoadedViewModel()

            repeat(TimelineCoachmarkStep.entries.size) {
                viewModel.sendIntent(TimelineRecordUiIntent.NextCoachmark)
                advanceUntilIdle()
            }

            val events = tutorialEvents()
            val begin = events.first() as AnalyticsEvent.TutorialBegin
            assertEquals(AnalyticsTutorial.TIMELINE, begin.tutorial)
            assertEquals(AnalyticsTutorialEntryPoint.AUTO, begin.entryPoint)
            assertEquals(4, begin.stepCount)
            assertEquals(AnalyticsTutorialStep.entries.filter { it.tutorial == AnalyticsTutorial.TIMELINE }, viewedSteps())
            val complete = events.last() as AnalyticsEvent.TutorialComplete
            assertEquals(begin.flowId, complete.flowId)
        }

    @Test
    fun `코치마크를 뒤로가기로 닫으면 그 단계에서 건너뛴 것으로 남긴다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            tutorialRepository.seen.value = false
            val viewModel = createLoadedViewModel()
            viewModel.sendIntent(TimelineRecordUiIntent.NextCoachmark)
            advanceUntilIdle()

            viewModel.sendIntent(TimelineRecordUiIntent.SkipCoachmark)
            advanceUntilIdle()

            val skip = tutorialEvents().last() as AnalyticsEvent.TutorialSkip
            assertEquals(AnalyticsTutorialStep.TIMELINE_MEMO, skip.step)
            assertEquals(AnalyticsTutorialExitVia.BACK, skip.via)
            assertTrue(tutorialEvents().none { it is AnalyticsEvent.TutorialComplete })
        }

    @Test
    fun `화면을 떠나 거둔 회차는 끝을 남기지 않고 다시 짚을 때 새 회차를 연다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            tutorialRepository.seen.value = false
            val viewModel = createLoadedViewModel()

            viewModel.sendIntent(TimelineRecordUiIntent.Leave)
            advanceUntilIdle()
            viewModel.sendIntent(TimelineRecordUiIntent.Initialize(RECORD_DATE))
            advanceUntilIdle()

            val begins = tutorialEvents().filterIsInstance<AnalyticsEvent.TutorialBegin>()
            assertEquals(2, begins.size)
            assertTrue(begins[0].flowId != begins[1].flowId)
            assertTrue(tutorialEvents().none { it is AnalyticsEvent.TutorialComplete || it is AnalyticsEvent.TutorialSkip })
            assertEquals(listOf(AnalyticsTutorialStep.TIMELINE_EVENT, AnalyticsTutorialStep.TIMELINE_EVENT), viewedSteps())
        }

    @Test
    fun `저장한 기록을 다시 보면 다시 보기 회차로 저장하기를 뺀 단계 수를 남긴다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            tutorialReplayRequests.request(Tutorial.TIMELINE)

            createLoadedViewModel(record = timeline(status = DailyRecordStatus.SAVED))

            val begin = tutorialEvents().first() as AnalyticsEvent.TutorialBegin
            assertEquals(AnalyticsTutorialEntryPoint.SETTINGS_TIMELINE, begin.entryPoint)
            assertEquals(3, begin.stepCount)
        }

    @Test
    fun `보지 않은 계정이 초안에서 다시 보기를 골라도 회차는 하나만 연다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            tutorialRepository.seen.value = false
            tutorialReplayRequests.request(Tutorial.TIMELINE)
            val viewModel = createLoadedViewModel()

            repeat(TimelineCoachmarkStep.entries.size) {
                viewModel.sendIntent(TimelineRecordUiIntent.NextCoachmark)
                advanceUntilIdle()
            }

            val begins = tutorialEvents().filterIsInstance<AnalyticsEvent.TutorialBegin>()
            assertEquals(1, begins.size)
            assertEquals(AnalyticsTutorialEntryPoint.SETTINGS_TIMELINE, begins.single().entryPoint)
            assertNull(tutorialReplayRequests.pending.value)
            val complete = tutorialEvents().last() as AnalyticsEvent.TutorialComplete
            assertEquals(begins.single().flowId, complete.flowId)
            assertNull(viewModel.state.value.coachmark)
        }

    @Test
    fun `처음부터 따라 하기 표시가 남아 있어도 초안에서 고른 다시 보기는 타임라인 편집 둘러보기로 남긴다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            tutorialRepository.restartAll()
            tutorialReplayRequests.request(Tutorial.TIMELINE)

            createLoadedViewModel()

            val begin = tutorialEvents().filterIsInstance<AnalyticsEvent.TutorialBegin>().single()
            assertEquals(AnalyticsTutorialEntryPoint.SETTINGS_TIMELINE, begin.entryPoint)
        }

    @Test
    fun `처음부터 따라 하기로 다시 시작한 뒤 초안에서 뜬 코치마크는 다시 보기 회차다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            tutorialRepository.restartAll()

            createLoadedViewModel()

            val begin = tutorialEvents().first() as AnalyticsEvent.TutorialBegin
            assertEquals(AnalyticsTutorialEntryPoint.SETTINGS_FULL, begin.entryPoint)
            assertEquals(TimelineCoachmarkStep.entries.size, begin.stepCount)
        }

    @Test
    fun `튜토리얼 중 앱을 내리면 보던 장에서 멈춘 것으로 남기고 코치마크는 그대로 둔다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            tutorialRepository.seen.value = false
            val viewModel = createLoadedViewModel()

            viewModel.sendIntent(TimelineRecordUiIntent.PauseTutorial)
            advanceUntilIdle()

            val paused = tutorialEvents().last() as AnalyticsEvent.TutorialPaused
            assertEquals(AnalyticsTutorialStep.TIMELINE_EVENT, paused.step)
            assertEquals(TimelineCoachmarkStep.entries.first(), viewModel.state.value.coachmark)
        }

    private fun tutorialEvents(): List<AnalyticsEvent> =
        analyticsHelper.logged.filter {
            it is AnalyticsEvent.TutorialBegin ||
                it is AnalyticsEvent.TutorialStepViewed ||
                it is AnalyticsEvent.TutorialComplete ||
                it is AnalyticsEvent.TutorialPaused ||
                it is AnalyticsEvent.TutorialSkip
        }

    private fun viewedSteps(): List<AnalyticsTutorialStep> =
        analyticsHelper.logged.filterIsInstance<AnalyticsEvent.TutorialStepViewed>().map { it.step }

    @Test
    fun `저장한 기록을 다시 보면 편집 모드로 바꿔 저장하기를 뺀 단계를 짚는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            tutorialReplayRequests.request(Tutorial.TIMELINE)

            val viewModel = createLoadedViewModel(record = timeline(status = DailyRecordStatus.SAVED))

            val state = viewModel.state.value
            assertEquals(TimelineRecordMode.EDIT, state.mode)
            assertEquals(TimelineCoachmarkStep.entries.first(), state.coachmark)
            assertEquals(TimelineCoachmarkStep.entries - TimelineCoachmarkStep.SAVE, state.coachmarkSteps)
            assertNull(tutorialReplayRequests.pending.value)
        }

    @Test
    fun `초안을 다시 보면 모든 단계를 짚고 마쳐도 봤다는 기록은 그대로다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            tutorialReplayRequests.request(Tutorial.TIMELINE)
            val viewModel = createLoadedViewModel()
            assertEquals(TimelineCoachmarkStep.entries, viewModel.state.value.coachmarkSteps)

            val visited = mutableListOf<TimelineCoachmarkStep>()
            repeat(TimelineCoachmarkStep.entries.size) {
                viewModel.state.value.coachmark?.let(visited::add)
                viewModel.sendIntent(TimelineRecordUiIntent.NextCoachmark)
                advanceUntilIdle()
            }

            assertEquals(TimelineCoachmarkStep.entries, visited)
            assertNull(viewModel.state.value.coachmark)
            assertTrue(tutorialRepository.seen.value)
        }

    @Test
    fun `저장한 기록을 다시 볼 때 마지막 단계에서 넘기면 마친다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            tutorialReplayRequests.request(Tutorial.TIMELINE)
            val viewModel = createLoadedViewModel(record = timeline(status = DailyRecordStatus.SAVED))

            repeat(TimelineCoachmarkStep.entries.size - 1) {
                viewModel.sendIntent(TimelineRecordUiIntent.NextCoachmark)
                advanceUntilIdle()
            }

            assertNull(viewModel.state.value.coachmark)
        }

    @Test
    fun `떠날 때 받아 가지 못한 다시 보기 요청은 버린다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createLoadedViewModel(record = timeline(events = emptyList()))
            tutorialReplayRequests.request(Tutorial.TIMELINE)
            advanceUntilIdle()
            assertNull(viewModel.state.value.coachmark)

            viewModel.sendIntent(TimelineRecordUiIntent.Leave)
            advanceUntilIdle()

            assertNull(tutorialReplayRequests.pending.value)
        }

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

    private fun TestScope.createLoadedViewModel(record: DailyTimeline = timeline(events = listOf(event()))): TimelineRecordViewModel {
        recordRepository.dailyRecordResult = Result.success(record)
        val viewModel = createViewModel()
        viewModel.sendIntent(TimelineRecordUiIntent.Initialize(record.recordDate))
        advanceUntilIdle()
        return viewModel
    }

    private fun timeline(
        events: List<TimelineEvent> = listOf(event()),
        status: DailyRecordStatus? = DailyRecordStatus.DRAFT,
        emotion: TimelineEmotion? = null,
    ) = DailyTimeline(
        dailyRecordId = DAILY_RECORD_ID,
        recordDate = RECORD_DATE,
        emotion = emotion,
        events = events,
        status = status,
    )

    private fun placeEvent(place: String = "성수동 카페") =
        event().copy(
            subtitle = "{place}에서 파스타",
            place = place,
            placeCandidates = PLACE_CANDIDATE_MODELS,
        )

    private fun event(
        memo: String? = null,
        timelineEventId: Long = 1L,
        question: String? = null,
    ) = TimelineEvent(
        timelineEventId = timelineEventId,
        eventType = TimelineEventType.WORK,
        startAt = LocalDateTime.of(2026, 5, 8, 9, 0),
        endAt = null,
        title = "업무",
        subtitle = null,
        memo = memo,
        question = question,
        items = emptyList(),
    )

    @Test
    fun `장소 칩을 누르면 지금 장소가 골라진 채로 후보 시트를 연다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createLoadedViewModel(record = timeline(events = listOf(placeEvent())))

            viewModel.sendIntent(TimelineRecordUiIntent.OpenPlaceSheet(timelineEventId = 1L))
            advanceUntilIdle()

            val sheet = viewModel.state.value.placeSheet
            assertEquals(PLACE_CANDIDATES, sheet?.options?.map { it.name })
            assertEquals(0, sheet?.selectedIndex)
            assertEquals("09:00 · 업무", sheet?.eventLabel)
        }

    @Test
    fun `후보에 없는 지금 장소는 목록 맨 위에 둔다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createLoadedViewModel(record = timeline(events = listOf(placeEvent(place = "직접 쓴 장소"))))

            viewModel.sendIntent(TimelineRecordUiIntent.OpenPlaceSheet(timelineEventId = 1L))
            advanceUntilIdle()

            val sheet = viewModel.state.value.placeSheet
            assertEquals(listOf("직접 쓴 장소") + PLACE_CANDIDATES, sheet?.options?.map { it.name })
            assertEquals(0, sheet?.selectedIndex)
            assertNull(sheet?.options?.first()?.candidate)
        }

    @Test
    fun `읽기 모드나 후보가 없는 이벤트는 장소 시트를 열지 않는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val saved =
                createLoadedViewModel(
                    record = timeline(events = listOf(placeEvent()), status = DailyRecordStatus.SAVED, emotion = TimelineEmotion.HAPPY),
                )
            saved.sendIntent(TimelineRecordUiIntent.OpenPlaceSheet(timelineEventId = 1L))
            advanceUntilIdle()
            assertNull(saved.state.value.placeSheet)

            val noCandidates =
                createLoadedViewModel(record = timeline(events = listOf(placeEvent().copy(placeCandidates = emptyList()))))
            noCandidates.sendIntent(TimelineRecordUiIntent.OpenPlaceSheet(timelineEventId = 1L))
            advanceUntilIdle()
            assertNull(noCandidates.state.value.placeSheet)
        }

    @Test
    fun `후보를 고르면 장소만 바꾸고 바꾼 장소를 칩과 부제에 보여 준다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createLoadedViewModel(record = timeline(events = listOf(placeEvent())))

            viewModel.sendIntent(TimelineRecordUiIntent.OpenPlaceSheet(timelineEventId = 1L))
            viewModel.sendIntent(TimelineRecordUiIntent.SelectPlaceOption(index = 1))
            viewModel.sendIntent(TimelineRecordUiIntent.ConfirmPlace)
            advanceUntilIdle()

            assertEquals(listOf(1L to "△△공원"), recordRepository.updatedPlaces)
            assertEquals(listOf<Pair<Double?, Double?>>(37.5444 to 127.0374), recordRepository.updatedPlaceCoordinates)
            assertNull(viewModel.state.value.placeSheet)
            assertTrue(viewModel.state.value.pendingPlaces.isEmpty())
            val event = viewModel.state.value.displayedRecord?.events?.single()
            assertEquals("△△공원", event?.place)
            assertEquals("△△공원에서 파스타", event?.subtitle)
        }

    @Test
    fun `지금 장소를 그대로 확인하면 요청하지 않는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createLoadedViewModel(record = timeline(events = listOf(placeEvent())))

            viewModel.sendIntent(TimelineRecordUiIntent.OpenPlaceSheet(timelineEventId = 1L))
            viewModel.sendIntent(TimelineRecordUiIntent.ConfirmPlace)
            advanceUntilIdle()

            assertTrue(recordRepository.updatedPlaces.isEmpty())
            assertNull(viewModel.state.value.placeSheet)
        }

    @Test
    fun `직접 입력은 앞뒤 공백을 빼고 보내고 공백뿐이면 확인되지 않는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createLoadedViewModel(record = timeline(events = listOf(placeEvent())))

            viewModel.sendIntent(TimelineRecordUiIntent.OpenPlaceSheet(timelineEventId = 1L))
            viewModel.sendIntent(TimelineRecordUiIntent.OpenDirectPlaceInput)
            viewModel.sendIntent(TimelineRecordUiIntent.ChangeDirectPlaceInput("   "))
            viewModel.sendIntent(TimelineRecordUiIntent.ConfirmPlace)
            advanceUntilIdle()
            assertTrue(recordRepository.updatedPlaces.isEmpty())
            assertEquals(TimelinePlaceSheetState.Step.DIRECT_INPUT, viewModel.state.value.placeSheet?.step)

            viewModel.sendIntent(TimelineRecordUiIntent.ChangeDirectPlaceInput("  성수 골목 국밥집 "))
            viewModel.sendIntent(TimelineRecordUiIntent.ConfirmPlace)
            advanceUntilIdle()

            assertEquals(listOf(1L to "성수 골목 국밥집"), recordRepository.updatedPlaces)
            // 직접 입력은 좌표 없이 보낸다. 서버는 지금 좌표를 그대로 둔다.
            assertEquals(listOf<Pair<Double?, Double?>>(null to null), recordRepository.updatedPlaceCoordinates)
        }

    @Test
    fun `이름이 같은 후보는 고른 줄의 좌표를 보낸다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val twins = listOf(PlaceCandidate("스타벅스", 37.5, 127.0), PlaceCandidate("스타벅스", 37.6, 127.1))
            val event =
                placeEvent(place = "스타벅스").copy(placeCandidates = twins, latitude = 37.5, longitude = 127.0)
            val viewModel = createLoadedViewModel(record = timeline(events = listOf(event)))

            viewModel.sendIntent(TimelineRecordUiIntent.OpenPlaceSheet(timelineEventId = 1L))
            advanceUntilIdle()
            assertEquals(0, viewModel.state.value.placeSheet?.currentIndex)

            viewModel.sendIntent(TimelineRecordUiIntent.SelectPlaceOption(index = 1))
            viewModel.sendIntent(TimelineRecordUiIntent.ConfirmPlace)
            advanceUntilIdle()

            // 이름이 지금 장소와 같아도 다른 후보라 보낸다.
            assertEquals(listOf(1L to "스타벅스"), recordRepository.updatedPlaces)
            assertEquals(listOf<Pair<Double?, Double?>>(37.6 to 127.1), recordRepository.updatedPlaceCoordinates)
        }

    @Test
    fun `이름이 같은 후보 중 이벤트 좌표와 같은 줄을 지금 장소로 본다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val twins = listOf(PlaceCandidate("스타벅스", 37.5, 127.0), PlaceCandidate("스타벅스", 37.6, 127.1))
            val event =
                placeEvent(place = "스타벅스").copy(placeCandidates = twins, latitude = 37.6, longitude = 127.1)
            val viewModel = createLoadedViewModel(record = timeline(events = listOf(event)))

            viewModel.sendIntent(TimelineRecordUiIntent.OpenPlaceSheet(timelineEventId = 1L))
            advanceUntilIdle()
            assertEquals(1, viewModel.state.value.placeSheet?.selectedIndex)

            // 지금 줄을 그대로 확인하면 요청하지 않는다.
            viewModel.sendIntent(TimelineRecordUiIntent.ConfirmPlace)
            advanceUntilIdle()
            assertTrue(recordRepository.updatedPlaces.isEmpty())
        }

    @Test
    fun `좌표가 없는 후보를 고르면 좌표 없이 보낸다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createLoadedViewModel(record = timeline(events = listOf(placeEvent())))

            viewModel.sendIntent(TimelineRecordUiIntent.OpenPlaceSheet(timelineEventId = 1L))
            viewModel.sendIntent(TimelineRecordUiIntent.SelectPlaceOption(index = 2))
            viewModel.sendIntent(TimelineRecordUiIntent.ConfirmPlace)
            advanceUntilIdle()

            assertEquals(listOf(1L to "어니언 성수"), recordRepository.updatedPlaces)
            assertEquals(listOf<Pair<Double?, Double?>>(null to null), recordRepository.updatedPlaceCoordinates)
        }

    @Test
    fun `기록 완료는 진행 중인 장소 변경이 끝난 뒤에 확정한다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val gate = CompletableDeferred<Unit>()
            recordRepository.placeUpdateGate = gate
            val viewModel = createLoadedViewModel(record = timeline(events = listOf(placeEvent())))
            viewModel.sendIntent(TimelineRecordUiIntent.OpenPlaceSheet(timelineEventId = 1L))
            viewModel.sendIntent(TimelineRecordUiIntent.SelectPlaceOption(index = 1))
            viewModel.sendIntent(TimelineRecordUiIntent.ConfirmPlace)
            runCurrent()

            viewModel.sendIntent(TimelineRecordUiIntent.RequestSave)
            viewModel.sendIntent(TimelineRecordUiIntent.ConfirmEmotion)
            runCurrent()
            assertTrue(recordRepository.savedRecordDates.isEmpty())
            assertEquals(0, navigationHelper.backCount)

            gate.complete(Unit)
            advanceUntilIdle()

            assertEquals(listOf(RECORD_DATE), recordRepository.savedRecordDates)
        }

    @Test
    fun `기다리던 장소 변경이 실패하면 기록을 확정하지 않고 되돌린 장소를 보게 한다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val gate = CompletableDeferred<Unit>()
            recordRepository.placeUpdateGate = gate
            recordRepository.placeFailure = ApiException.NetworkException()
            val viewModel = createLoadedViewModel(record = timeline(events = listOf(placeEvent())))
            viewModel.sendIntent(TimelineRecordUiIntent.OpenPlaceSheet(timelineEventId = 1L))
            viewModel.sendIntent(TimelineRecordUiIntent.SelectPlaceOption(index = 1))
            viewModel.sendIntent(TimelineRecordUiIntent.ConfirmPlace)
            runCurrent()
            viewModel.sendIntent(TimelineRecordUiIntent.RequestSave)
            viewModel.sendIntent(TimelineRecordUiIntent.ConfirmEmotion)
            runCurrent()

            gate.complete(Unit)
            advanceUntilIdle()

            assertTrue(recordRepository.savedRecordDates.isEmpty())
            assertEquals(0, navigationHelper.backCount)
            assertFalse(viewModel.state.value.isSavingRecord)
            assertNull(viewModel.state.value.emotionSheet)
            assertEquals("성수동 카페", viewModel.state.value.displayedRecord?.events?.single()?.place)
            assertEquals(
                listOf(
                    TimelineRecordUiSideEffect.ShowSnackbar("장소를 바꾸지 못했어요."),
                    TimelineRecordUiSideEffect.ShowSnackbar("장소를 바꾸지 못했어요. 장소를 확인한 뒤 다시 완료해 주세요."),
                ),
                viewModel.sideEffect.take(2).toList(),
            )

            // 결과를 본 뒤 다시 완료하면 지금 장소로 확정된다.
            recordRepository.placeUpdateGate = null
            viewModel.sendIntent(TimelineRecordUiIntent.RequestSave)
            viewModel.sendIntent(TimelineRecordUiIntent.ConfirmEmotion)
            advanceUntilIdle()
            assertEquals(listOf(RECORD_DATE), recordRepository.savedRecordDates)
        }

    @Test
    fun `메모를 기다리는 동안 장소 변경이 실패해도 기록을 확정하지 않는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            // 완료는 메모를 먼저 기다리고 장소를 기다린다. 메모를 기다리는 사이 난 장소 실패가 지워지면 안 된다.
            val memoGate = CompletableDeferred<Unit>()
            val placeGate = CompletableDeferred<Unit>()
            recordRepository.memoUpdateGate = memoGate
            recordRepository.placeUpdateGate = placeGate
            recordRepository.placeFailure = ApiException.NetworkException()
            val viewModel =
                createLoadedViewModel(record = timeline(events = listOf(placeEvent(), event(timelineEventId = 2L))))
            viewModel.sendIntent(TimelineRecordUiIntent.EditMemo(timelineEventId = 2L))
            viewModel.sendIntent(TimelineRecordUiIntent.ChangeMemo(timelineEventId = 2L, value = "늦게 닿는 메모"))
            viewModel.sendIntent(TimelineRecordUiIntent.OpenPlaceSheet(timelineEventId = 1L))
            viewModel.sendIntent(TimelineRecordUiIntent.SelectPlaceOption(index = 1))
            viewModel.sendIntent(TimelineRecordUiIntent.ConfirmPlace)
            runCurrent()
            viewModel.sendIntent(TimelineRecordUiIntent.RequestSave)
            viewModel.sendIntent(TimelineRecordUiIntent.ConfirmEmotion)
            runCurrent()

            // 장소가 먼저 실패하고, 그 뒤 메모가 성공한다.
            placeGate.complete(Unit)
            runCurrent()
            memoGate.complete(Unit)
            advanceUntilIdle()

            assertEquals(listOf(2L to "늦게 닿는 메모"), recordRepository.updatedMemos)
            assertTrue(recordRepository.savedRecordDates.isEmpty())
            assertEquals(0, navigationHelper.backCount)
            assertFalse(viewModel.state.value.isSavingRecord)
        }

    @Test
    fun `완료를 누르기 전에 이미 알린 장소 실패는 완료를 막지 않는다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            recordRepository.placeFailure = ApiException.NetworkException()
            val viewModel = createLoadedViewModel(record = timeline(events = listOf(placeEvent())))
            viewModel.sendIntent(TimelineRecordUiIntent.OpenPlaceSheet(timelineEventId = 1L))
            viewModel.sendIntent(TimelineRecordUiIntent.SelectPlaceOption(index = 1))
            viewModel.sendIntent(TimelineRecordUiIntent.ConfirmPlace)
            advanceUntilIdle()

            viewModel.sendIntent(TimelineRecordUiIntent.RequestSave)
            viewModel.sendIntent(TimelineRecordUiIntent.ConfirmEmotion)
            advanceUntilIdle()

            assertEquals(listOf(RECORD_DATE), recordRepository.savedRecordDates)
        }

    @Test
    fun `장소 변경이 실패하면 칩을 되돌리고 알린다`() =
        runTest(mainDispatcherRule.testDispatcher) {
            recordRepository.placeFailure = ApiException.NetworkException()
            val viewModel = createLoadedViewModel(record = timeline(events = listOf(placeEvent())))

            viewModel.sendIntent(TimelineRecordUiIntent.OpenPlaceSheet(timelineEventId = 1L))
            viewModel.sendIntent(TimelineRecordUiIntent.SelectPlaceOption(index = 1))
            viewModel.sendIntent(TimelineRecordUiIntent.ConfirmPlace)
            advanceUntilIdle()

            assertEquals("성수동 카페", viewModel.state.value.displayedRecord?.events?.single()?.place)
            assertTrue(viewModel.state.value.pendingPlaces.isEmpty())
            assertEquals(
                TimelineRecordUiSideEffect.ShowSnackbar("장소를 바꾸지 못했어요."),
                viewModel.sideEffect.first(),
            )
        }

    private class FakeTimelineRecordSessionRepository : TimelineRecordSessionRepository {
        private val mutableTimeline = MutableStateFlow<DailyTimeline?>(null)
        override val timeline: StateFlow<DailyTimeline?> = mutableTimeline

        override fun save(timeline: DailyTimeline) {
            mutableTimeline.value = timeline
        }

        override fun replaceEvent(event: TimelineEvent) {
            mutableTimeline.value =
                mutableTimeline.value?.copy(
                    events =
                        mutableTimeline.value
                            ?.events
                            .orEmpty()
                            .map { current ->
                                if (current.timelineEventId == event.timelineEventId) event else current
                            },
                )
        }

        override fun removeEvent(timelineEventId: Long) {
            mutableTimeline.update { current ->
                current?.copy(events = current.events.filterNot { it.timelineEventId == timelineEventId })
            }
        }

        override fun removeEventItem(
            timelineEventId: Long,
            timelineItemId: Long,
        ) = Unit

        override fun clear() {
            mutableTimeline.value = null
        }
    }

    private class RecordingTimelineRecordRepository : TimelineRecordRepository {
        val requestedRecordDates = mutableListOf<LocalDate>()
        val deletedRecordDates = mutableListOf<LocalDate>()
        val deletedEventIds = mutableListOf<Long>()
        var deleteEventFailure: ApiException? = null
        var deleteEventGate: CompletableDeferred<Unit>? = null
        val savedRecordDates = mutableListOf<LocalDate>()

        /** 저장 응답 직전에 끼워 넣을 일. 확정 즉시 세션이 비는 실제 순서를 흉내 낼 때 쓴다. */
        var beforeSaveReturns: (suspend () -> Unit)? = null
        val savedEmotions = mutableListOf<TimelineEmotion>()
        val updatedEmotions = mutableListOf<Pair<LocalDate, TimelineEmotion>>()
        var updateEmotionFailure: Throwable? = null
        var saveGate: CompletableDeferred<Unit>? = null
        var saveFailure: ApiException? = null
        val updatedMemos = mutableListOf<Pair<Long, String?>>()
        val updatedPlaces = mutableListOf<Pair<Long, String>>()
        val updatedPlaceCoordinates = mutableListOf<Pair<Double?, Double?>>()
        var placeFailure: ApiException? = null
        var placeUpdateGate: CompletableDeferred<Unit>? = null
        var dailyRecordResult: Result<DailyTimeline>? = null
        var dailyRecordGate: CompletableDeferred<DailyTimeline>? = null
        var memoUpdateGate: CompletableDeferred<Unit>? = null

        /** 요청 순서대로 하나씩 소비하는 게이트. 같은 이벤트에 두 번 보낼 때 응답 시점을 갈라 본다. */
        val memoUpdateGateQueue = ArrayDeque<CompletableDeferred<Unit>>()

        /** 요청 순서대로 하나씩 소비하는 실패. 비어 있으면 [failure] 를 쓴다. */
        val memoFailureQueue = ArrayDeque<ApiException?>()
        var failure: ApiException? = null

        override suspend fun getDailyRecords(): List<DailyTimeline> = error("사용하지 않음")

        override suspend fun getDailyRecord(recordDate: LocalDate): DailyTimeline {
            requestedRecordDates += recordDate
            dailyRecordGate?.let { gate ->
                dailyRecordGate = null
                return gate.await()
            }
            val result = dailyRecordResult ?: error("사용하지 않음")
            return result.getOrThrow()
        }

        override suspend fun createEvent(command: CreateTimelineEventCommand): TimelineEvent = error("사용하지 않음")

        override suspend fun updateEvent(command: UpdateTimelineEventCommand): TimelineEvent = error("사용하지 않음")

        override suspend fun updateEventPlace(
            timelineEventId: Long,
            place: String,
            latitude: Double?,
            longitude: Double?,
        ): TimelineEvent {
            updatedPlaces += timelineEventId to place
            updatedPlaceCoordinates += latitude to longitude
            placeUpdateGate?.await()
            placeFailure?.let { throw it }
            return TimelineEvent(
                timelineEventId = timelineEventId,
                eventType = TimelineEventType.WORK,
                startAt = LocalDateTime.of(2026, 5, 8, 9, 0),
                endAt = null,
                title = "업무",
                subtitle = "{place}에서 파스타",
                memo = null,
                question = null,
                items = emptyList(),
                place = place,
                placeCandidates = PLACE_CANDIDATE_MODELS,
            )
        }

        override suspend fun updateEventMemo(
            timelineEventId: Long,
            memo: String?,
        ): TimelineEvent {
            updatedMemos += timelineEventId to memo
            // 실패는 응답을 기다리기 전에 뽑는다 — 두 요청이 엇갈려 끝나도 보낸 순서를 따른다.
            val queuedFailure = if (memoFailureQueue.isNotEmpty()) memoFailureQueue.removeFirst() else failure
            memoUpdateGateQueue.removeFirstOrNull()?.await()
            memoUpdateGate?.let { gate ->
                memoUpdateGate = null
                gate.await()
            }
            queuedFailure?.let { throw it }
            return TimelineEvent(
                timelineEventId = timelineEventId,
                eventType = TimelineEventType.WORK,
                startAt = LocalDateTime.of(2026, 5, 8, 9, 0),
                endAt = null,
                title = "업무",
                subtitle = null,
                memo = memo,
                question = null,
                items = emptyList(),
            )
        }

        override suspend fun deleteEvent(timelineEventId: Long) {
            deletedEventIds += timelineEventId
            deleteEventGate?.let { gate ->
                deleteEventGate = null
                gate.await()
            }
            deleteEventFailure?.let { throw it }
        }

        override suspend fun deleteEventPhoto(
            timelineEventId: Long,
            timelineItemId: Long,
        ) = error("사용하지 않음")

        override suspend fun saveDailyRecord(
            recordDate: LocalDate,
            emotion: TimelineEmotion,
        ) {
            savedRecordDates += recordDate
            savedEmotions += emotion
            beforeSaveReturns?.invoke()
            saveGate?.let { gate ->
                saveGate = null
                gate.await()
            }
            saveFailure?.let { throw it }
        }

        override suspend fun updateDailyRecordEmotion(
            recordDate: LocalDate,
            emotion: TimelineEmotion,
        ) {
            updatedEmotions += recordDate to emotion
            updateEmotionFailure?.let { throw it }
        }

        override suspend fun getMonthlyDailyRecords(month: YearMonth): List<MonthlyDailyRecord> = error("사용하지 않음")

        override suspend fun deleteDailyRecord(recordDate: LocalDate) {
            failure?.let { throw it }
            deletedRecordDates += recordDate
        }
    }

    private class RecordingUserMessageHelper : MessageHelper {
        val sent = mutableListOf<UserMessage>()

        override fun send(message: UserMessage) {
            sent += message
        }
    }

    private class FakeDraftTaskCoordinator : DraftTaskCoordinator {
        private val mutableState =
            MutableStateFlow<DraftTaskTrackingState>(
                successState(LocalDate.of(2026, 5, 8)),
            )
        override val state: StateFlow<DraftTaskTrackingState> = mutableState
        override val pendingCompletion: StateFlow<DraftTaskCompletion?> = MutableStateFlow(null)

        override suspend fun consumeCompletion(taskId: String): Boolean = false

        var discardCount = 0
        var discardFailure: Throwable? = null

        fun setActiveTask(recordDate: LocalDate) {
            mutableState.value = successState(recordDate)
        }

        override suspend fun start(
            taskId: String,
            recordDate: LocalDate,
        ) = Unit

        override suspend fun onForeground() = Unit

        override suspend fun onBackground() = Unit

        override fun refreshFromCompletionSignal(taskId: String) = Unit

        override fun retry() = Unit

        override fun continueWaiting() = Unit

        override suspend fun discard() {
            discardCount++
            discardFailure?.let { throw it }
            mutableState.value = DraftTaskTrackingState.Idle
        }

        private companion object {
            fun successState(recordDate: LocalDate) =
                DraftTaskTrackingState.Success(
                    task =
                        ActiveDraftTask(
                            taskId = "task-1",
                            recordDate = recordDate,
                            requestedAt = Instant.EPOCH,
                        ),
                    eventCount = 1,
                )
        }
    }

    private data object NoOpMessageHelper : MessageHelper {
        override fun send(message: UserMessage) = Unit
    }

    private class RecordingNavigationHelper : NavigationHelper {
        var backCount = 0
        val pages = mutableListOf<Page>()

        override fun navigateTo(page: Page) {
            pages += page
        }

        override fun replaceRoot(page: Page) = Unit

        override fun navigateToBack() {
            backCount++
        }
    }

    private companion object {
        val PLACE_CANDIDATES = listOf("성수동 카페", "△△공원", "어니언 성수")

        /** 마지막 후보는 좌표가 없다. */
        val PLACE_CANDIDATE_MODELS =
            listOf(
                PlaceCandidate("성수동 카페", 37.5446, 127.0557),
                PlaceCandidate("△△공원", 37.5444, 127.0374),
                PlaceCandidate("어니언 성수"),
            )
        const val DAILY_RECORD_ID = 31L
        val RECORD_DATE: LocalDate = LocalDate.of(2026, 5, 8)
        val OTHER_RECORD_DATE: LocalDate = LocalDate.of(2026, 5, 9)
    }

    private fun summary(
        aiEventCount: Int = 0,
        aiMemoEventCount: Int = 0,
        aiEditedEventCount: Int = 0,
        aiDeletedEventCount: Int = 0,
        manualEventCount: Int = 0,
        manualMemoEventCount: Int = 0,
    ) = AnalyticsTimelineEventSummary(
        aiEventCount = aiEventCount,
        aiMemoEventCount = aiMemoEventCount,
        aiEditedEventCount = aiEditedEventCount,
        aiDeletedEventCount = aiDeletedEventCount,
        manualEventCount = manualEventCount,
        manualMemoEventCount = manualMemoEventCount,
    )

    private class FakeUserProfileCoordinator : UserProfileCoordinator {
        override val profile = MutableStateFlow<UserProfile?>(null)

        override fun refresh() = Unit
    }

    private class InMemoryEditLogRepository : AnalyticsTimelineEditLogRepository {
        private val edited = mutableMapOf<LocalDate, MutableSet<Long>>()
        private val deletedAi = mutableMapOf<LocalDate, MutableSet<Long>>()

        override suspend fun markEdited(
            recordDate: LocalDate,
            timelineEventId: Long,
        ) {
            edited.getOrPut(recordDate) { mutableSetOf() } += timelineEventId
        }

        override suspend fun markDeletedAi(
            recordDate: LocalDate,
            timelineEventId: Long,
        ) {
            deletedAi.getOrPut(recordDate) { mutableSetOf() } += timelineEventId
        }

        override suspend fun take(recordDate: LocalDate): AnalyticsTimelineEditLog =
            AnalyticsTimelineEditLog(
                editedEventIds = edited.remove(recordDate).orEmpty(),
                deletedAiEventIds = deletedAi.remove(recordDate).orEmpty(),
            )

        override suspend fun clear() {
            edited.clear()
            deletedAi.clear()
        }
    }

    private class RecordingAnalyticsHelper : AnalyticsHelper {
        val logged = mutableListOf<AnalyticsEvent>()
        val loggedOnce = mutableListOf<Pair<AnalyticsDedupeKey, AnalyticsEvent>>()
        val forgotten = mutableListOf<AnalyticsDedupeKey>()

        override suspend fun log(event: AnalyticsEvent) {
            logged += event
        }

        override suspend fun logOnce(
            key: AnalyticsDedupeKey,
            event: AnalyticsEvent,
        ) {
            loggedOnce += key to event
        }

        override suspend fun forgetOnce(key: AnalyticsDedupeKey) {
            forgotten += key
        }

        override fun setUserId(userId: Long?) = Unit

        override fun setInstallAttribution(attribution: InstallAttribution) = Unit
    }
}
