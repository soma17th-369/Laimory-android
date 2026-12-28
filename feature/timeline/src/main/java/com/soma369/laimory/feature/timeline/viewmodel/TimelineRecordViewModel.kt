package com.soma369.laimory.feature.timeline.viewmodel

import com.soma369.laimory.core.domain.coordinator.DraftTaskCoordinator
import com.soma369.laimory.core.domain.coordinator.TutorialReplayRequests
import com.soma369.laimory.core.domain.exception.ApiException
import com.soma369.laimory.core.domain.exception.HandledException
import com.soma369.laimory.core.domain.exception.TimelineEventUpdateException
import com.soma369.laimory.core.domain.exception.serverMessageOr
import com.soma369.laimory.core.domain.helper.AnalyticsHelper
import com.soma369.laimory.core.domain.helper.MessageHelper
import com.soma369.laimory.core.domain.helper.NavigationHelper
import com.soma369.laimory.core.domain.message.UserMessage
import com.soma369.laimory.core.domain.model.analytics.AnalyticsCompletionOutcome
import com.soma369.laimory.core.domain.model.analytics.AnalyticsDedupeKeys
import com.soma369.laimory.core.domain.model.analytics.AnalyticsEntryPoint
import com.soma369.laimory.core.domain.model.analytics.AnalyticsEvent
import com.soma369.laimory.core.domain.model.analytics.AnalyticsFailureCode
import com.soma369.laimory.core.domain.model.analytics.AnalyticsRecordAgeBucket
import com.soma369.laimory.core.domain.model.analytics.AnalyticsRecordDayRelation
import com.soma369.laimory.core.domain.model.analytics.AnalyticsTimelineEventSnapshot
import com.soma369.laimory.core.domain.model.analytics.AnalyticsTimelineEventSummary
import com.soma369.laimory.core.domain.model.analytics.AnalyticsTimelineEventTarget
import com.soma369.laimory.core.domain.model.analytics.AnalyticsTimelineState
import com.soma369.laimory.core.domain.model.analytics.AnalyticsTutorial
import com.soma369.laimory.core.domain.model.analytics.AnalyticsTutorialEntryPoint
import com.soma369.laimory.core.domain.model.analytics.AnalyticsTutorialExitVia
import com.soma369.laimory.core.domain.model.analytics.AnalyticsTutorialSession
import com.soma369.laimory.core.domain.model.analytics.AnalyticsTutorialStep
import com.soma369.laimory.core.domain.model.timeline.DailyRecordReadOutcome
import com.soma369.laimory.core.domain.model.timeline.DraftTaskTrackingState
import com.soma369.laimory.core.domain.model.timeline.PlaceCandidate
import com.soma369.laimory.core.domain.model.timeline.TimelineEmotion
import com.soma369.laimory.core.domain.model.tutorial.Tutorial
import com.soma369.laimory.core.domain.navigation.TimelineEventCreatePage
import com.soma369.laimory.core.domain.navigation.TimelineEventEditorPage
import com.soma369.laimory.core.domain.usecase.CompleteDailyRecordOutcome
import com.soma369.laimory.core.domain.usecase.CompleteDailyRecordUseCase
import com.soma369.laimory.core.domain.usecase.DeleteDailyRecordUseCase
import com.soma369.laimory.core.domain.usecase.DeleteTimelineEventUseCase
import com.soma369.laimory.core.domain.usecase.GetDailyRecordUseCase
import com.soma369.laimory.core.domain.usecase.ObserveTimelineRecordUseCase
import com.soma369.laimory.core.domain.usecase.SaveTimelineRecordUseCase
import com.soma369.laimory.core.domain.usecase.UpdateDailyRecordEmotionOutcome
import com.soma369.laimory.core.domain.usecase.UpdateDailyRecordEmotionUseCase
import com.soma369.laimory.core.domain.usecase.UpdateTimelineEventMemoUseCase
import com.soma369.laimory.core.domain.usecase.UpdateTimelineEventPlaceUseCase
import com.soma369.laimory.core.domain.usecase.analytics.RecordTimelineEditUseCase
import com.soma369.laimory.core.domain.usecase.analytics.TakeTimelineEditLogUseCase
import com.soma369.laimory.core.domain.usecase.tutorial.GetTutorialEntryPointUseCase
import com.soma369.laimory.core.domain.usecase.tutorial.MarkTutorialSeenUseCase
import com.soma369.laimory.core.domain.usecase.tutorial.ObserveTutorialSeenUseCase
import com.soma369.laimory.core.domain.usecase.user.ObserveUserProfileUseCase
import com.soma369.laimory.core.ui.base.BaseMviViewModel
import com.soma369.laimory.core.util.logging.LogDomain
import com.soma369.laimory.core.util.logging.Logger
import com.soma369.laimory.feature.timeline.model.TimelineRecordUiModel
import com.soma369.laimory.feature.timeline.model.initialMode
import com.soma369.laimory.feature.timeline.model.timelineEmotionDateLabel
import com.soma369.laimory.feature.timeline.model.toUiModel
import com.soma369.laimory.feature.timeline.state.PlaceSheetOption
import com.soma369.laimory.feature.timeline.state.TimelineCoachmarkStep
import com.soma369.laimory.feature.timeline.state.TimelineDeleteDialogState
import com.soma369.laimory.feature.timeline.state.TimelineEmotionSheetPurpose
import com.soma369.laimory.feature.timeline.state.TimelineEmotionSheetState
import com.soma369.laimory.feature.timeline.state.TimelineEventDeleteDialogState
import com.soma369.laimory.feature.timeline.state.TimelineMemoEditorState
import com.soma369.laimory.feature.timeline.state.TimelinePlaceSheetState
import com.soma369.laimory.feature.timeline.state.TimelineRecordDeleteTarget
import com.soma369.laimory.feature.timeline.state.TimelineRecordMode
import com.soma369.laimory.feature.timeline.state.TimelineRecordUiContent
import com.soma369.laimory.feature.timeline.state.TimelineRecordUiIntent
import com.soma369.laimory.feature.timeline.state.TimelineRecordUiSideEffect
import com.soma369.laimory.feature.timeline.state.TimelineRecordUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import java.time.Clock
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import javax.inject.Inject

@HiltViewModel
class TimelineRecordViewModel
    @Inject
    constructor(
        private val observeTimelineRecordUseCase: ObserveTimelineRecordUseCase,
        private val getDailyRecordUseCase: GetDailyRecordUseCase,
        private val saveTimelineRecordUseCase: SaveTimelineRecordUseCase,
        private val completeDailyRecordUseCase: CompleteDailyRecordUseCase,
        private val updateDailyRecordEmotionUseCase: UpdateDailyRecordEmotionUseCase,
        private val updateTimelineEventMemoUseCase: UpdateTimelineEventMemoUseCase,
        private val updateTimelineEventPlaceUseCase: UpdateTimelineEventPlaceUseCase,
        private val deleteDailyRecordUseCase: DeleteDailyRecordUseCase,
        private val deleteTimelineEventUseCase: DeleteTimelineEventUseCase,
        private val draftTaskCoordinator: DraftTaskCoordinator,
        private val navigationHelper: NavigationHelper,
        private val messageHelper: MessageHelper,
        private val analyticsHelper: AnalyticsHelper,
        private val recordTimelineEditUseCase: RecordTimelineEditUseCase,
        private val takeTimelineEditLogUseCase: TakeTimelineEditLogUseCase,
        private val observeUserProfileUseCase: ObserveUserProfileUseCase,
        private val observeTutorialSeen: ObserveTutorialSeenUseCase,
        private val getTutorialEntryPoint: GetTutorialEntryPointUseCase,
        private val markTutorialSeen: MarkTutorialSeenUseCase,
        private val tutorialReplayRequests: TutorialReplayRequests,
        private val clock: Clock,
    ) : BaseMviViewModel<TimelineRecordUiState, TimelineRecordUiIntent, TimelineRecordUiSideEffect>(
            TimelineRecordUiState(),
        ) {
        private var requestedRecordDate: LocalDate? = null

        /** 이 화면을 연 자리. 분석에만 쓴다. */
        private var entryPoint = AnalyticsEntryPoint.UNKNOWN

        /**
         * 최초 진입 모드를 이미 적용한 **기록**(`dailyRecordId`).
         *
         * 세션은 메모 저장·Event 편집마다 다시 방출되는데, 그때마다 기록 상태로 모드를 되돌리면
         * 편집 중이던 화면이 읽기 모드로 튕긴다. 기록이 바뀔 때 한 번만 적용한다.
         *
         * 날짜가 아니라 기록으로 본다 — 같은 날짜라도 지우고 다시 만들면 다른 기록이다. 날짜로 보면
         * 완료한 기록을 지우고 새 초안을 만들었을 때 읽기 모드가 남아, 초안인데 질문·메모·편집이
         * 모두 가려진다(생성 결과는 조회를 거치지 않고 세션 방출로 들어온다).
         */
        private var modeAppliedFor: Long? = null
        private var loadJob: Job? = null
        private var saveJob: Job? = null
        private var eventDeleteJob: Job? = null

        /**
         * 이벤트별로 도는 메모 커밋.
         *
         * 같은 이벤트의 다음 요청은 앞엣것이 끝난 뒤에 나간다 — 엇갈려 도착하면 옛 값이 서버에
         * 남는다.
         */
        private val memoCommitJobs = mutableMapOf<Long, Job>()

        /**
         * 커밋마다 붙이는 일련번호와, 이벤트별 마지막 번호.
         *
         * 응답은 화면을 묶지 않고 뒤에서 돌아오므로, 도착했을 때 그 커밋이 아직 최신인지 가려야
         * 한다. 확인하지 않으면 앞선 응답이 뒤이어 쓴 글을 지우고, 옛 실패의 재시도가 새로 저장한
         * 글을 덮는다.
         */
        private var memoCommitSequence = 0L
        private val latestMemoCommits = mutableMapOf<Long, Long>()

        /**
         * 아직 사용자에게 되돌려 준 적 없는 실패.
         *
         * 하루 기록 확정을 막는 자리다 — 저장하지 못한 글을 둔 채 확정하면 화면이 종결되면서
         * 그 글도 재시도할 자리도 함께 사라진다.
         */
        private val failedMemoCommits = mutableSetOf<Long>()

        /**
         * 보내지 않은 메모 저장 이벤트. 사건마다 마지막으로 저장한 것 하나만 남는다.
         *
         * 저장할 때마다 보내지 않고 기록을 완료하거나 화면을 나갈 때 모아 보낸다([flushMemoSaved]). 앱이 그 전에
         * 죽으면 잃는다 — 분석용이라 감수한다.
         */
        private val stagedMemoSaves = mutableMapOf<Long, StagedMemoSave>()

        /**
         * 이벤트별로 도는 장소 변경과 그 일련번호. 메모 커밋([memoCommitJobs])과 같은 이유로 둔다 — 같은
         * 이벤트의 다음 요청은 앞엣것이 끝난 뒤에 나가고, 응답이 도착했을 때 아직 최신인지 가린다. 연달아
         * 바꾸면 앞선 요청의 실패가 뒤에 고른 장소를 되돌리지 않는다.
         */
        private val placeChangeJobs = mutableMapOf<Long, Job>()
        private var placeChangeSequence = 0L
        private val latestPlaceChanges = mutableMapOf<Long, Long>()

        /**
         * 실패한 장소 변경. 칩은 이미 서버 값으로 되돌렸지만, 기록 완료가 그 응답을 기다리던 중이면 사용자가 결과를
         * 보기 전에 화면이 닫힌다. 완료를 한 번 멈추는 데만 쓴다([awaitPlaceChanges]).
         */
        private val failedPlaceChanges = mutableSetOf<Long>()

        /** 모으기 시작하기 전의 메모. 모으는 사이에 원래대로 되돌렸으면 보내지 않는다. */
        private val memoBaselines = mutableMapOf<Long, String?>()

        /**
         * 화면이 떠 있는지. 이 ViewModel 은 화면보다 오래 살아([TimelineRecordUiIntent.Leave]) 화면이 내려간 뒤에도 기록을
         * 들고 있다. 그때 코치마크를 시작하면 다음에 들어온 순간 엉뚱한 자리에서 뜬다.
         */
        private val isScreenVisible = MutableStateFlow(false)

        /** 이번에 튜토리얼을 마쳤다. 봤다는 기록이 저장돼 돌아오기 전에 다시 시작하지 않게 막는다. */
        private val hasFinishedTutorial = MutableStateFlow(false)

        /** 타임라인 튜토리얼 회차의 분석 상태. 코치마크를 띄울 때 열고 완료 · 건너뛰기로 닫는다. 화면을 떠나 거두면 버린다. */
        private val tutorialAnalytics = AnalyticsTutorialSession(AnalyticsTutorial.TIMELINE, clock)

        init {
            observeTutorial()
            observeTutorialReplay()
            safeLaunch {
                observeTimelineRecordUseCase().collect { timeline ->
                    val requestedDate = requestedRecordDate ?: return@collect
                    updateState {
                        when {
                            timeline?.recordDate == requestedDate -> {
                                val record = timeline.toUiModel()
                                val isFirstApply = modeAppliedFor != record.dailyRecordId
                                modeAppliedFor = record.dailyRecordId
                                copy(
                                    content = TimelineRecordUiContent.Record(record),
                                    mode =
                                        if (isFirstApply) record.initialMode() else mode,
                                )
                            }

                            // 표시 중이던 기록이 세션에서 사라진 경우(삭제 등).
                            timeline == null && content is TimelineRecordUiContent.Record ->
                                copy(content = TimelineRecordUiContent.Unavailable)

                            // 다른 기록을 가리키는 이전 세션은 무시한다.
                            else -> this
                        }
                    }
                }
            }
        }

        override suspend fun handleIntent(intent: TimelineRecordUiIntent) {
            when (intent) {
                is TimelineRecordUiIntent.Initialize -> initialize(intent.recordDate, intent.entryPoint)
                TimelineRecordUiIntent.RetryLoad -> requestedRecordDate?.let(::loadRecord)
                TimelineRecordUiIntent.Leave -> leave()
                TimelineRecordUiIntent.NextCoachmark -> nextCoachmark()
                TimelineRecordUiIntent.SkipCoachmark -> skipTutorial()
                TimelineRecordUiIntent.PauseTutorial -> logTutorial(tutorialAnalytics.paused())
                TimelineRecordUiIntent.NavigateBack ->
                    navigateBack()
                TimelineRecordUiIntent.RequestSave -> openEmotionSheet()
                is TimelineRecordUiIntent.SelectEmotion -> selectEmotion(intent.emotion)
                TimelineRecordUiIntent.AddEvent -> addEvent()
                TimelineRecordUiIntent.EditEmotion -> openEmotionEditor()
                TimelineRecordUiIntent.ConfirmEmotion -> confirmEmotion()
                TimelineRecordUiIntent.DismissEmotionSheet -> dismissEmotionSheet()
                TimelineRecordUiIntent.EnterEditMode -> switchMode(TimelineRecordMode.EDIT)
                TimelineRecordUiIntent.ExitEditMode -> switchMode(TimelineRecordMode.READ)
                TimelineRecordUiIntent.RequestDelete -> requestDelete()
                TimelineRecordUiIntent.ConfirmDelete -> deleteRecord()
                TimelineRecordUiIntent.DismissDelete -> dismissDelete()
                TimelineRecordUiIntent.FinishDelete -> finishDelete()
                is TimelineRecordUiIntent.RequestEventDelete -> requestEventDelete(intent.timelineEventId)
                TimelineRecordUiIntent.ConfirmEventDelete -> deleteEvent()
                TimelineRecordUiIntent.DismissEventDelete -> dismissEventDelete()
                is TimelineRecordUiIntent.SelectEvent -> editEvent(intent.timelineEventId)
                is TimelineRecordUiIntent.EditMemo -> editMemo(intent.timelineEventId)
                is TimelineRecordUiIntent.ChangeMemo -> changeMemo(intent.timelineEventId, intent.value)
                is TimelineRecordUiIntent.CommitMemoEdit -> commitMemo(intent.timelineEventId)
                is TimelineRecordUiIntent.RetryMemoCommit ->
                    retryMemoCommit(intent.timelineEventId, intent.commitId, intent.memo)
                is TimelineRecordUiIntent.OpenPlaceSheet -> openPlaceSheet(intent.timelineEventId)
                TimelineRecordUiIntent.DismissPlaceSheet -> updateState { copy(placeSheet = null) }
                is TimelineRecordUiIntent.SelectPlaceOption ->
                    updatePlaceSheet { if (intent.index in options.indices) copy(selectedIndex = intent.index) else this }
                TimelineRecordUiIntent.OpenDirectPlaceInput ->
                    updatePlaceSheet { copy(step = TimelinePlaceSheetState.Step.DIRECT_INPUT) }
                TimelineRecordUiIntent.CloseDirectPlaceInput ->
                    updatePlaceSheet { copy(step = TimelinePlaceSheetState.Step.LIST) }
                is TimelineRecordUiIntent.ChangeDirectPlaceInput ->
                    updatePlaceSheet {
                        copy(directInput = intent.value.take(UpdateTimelineEventPlaceUseCase.MAX_PLACE_LENGTH))
                    }
                TimelineRecordUiIntent.ConfirmPlace -> confirmPlace()
            }
        }

        private fun navigateBack() {
            val current = state.value
            if (current.isDeleting || current.isSavingRecord) return
            // 메모를 쓰던 중이면 갈무리만 하고 화면에 남는다 — 뒤로 한 번은 포커스를 놓는 동작이다.
            if (current.memoEditor != null) {
                commitOpenMemo()
                return
            }
            navigationHelper.navigateToBack()
        }

        /**
         * 타임라인 튜토리얼을 띄울 때를 기다린다. 보지 않았으면 초안에 처음 도착했을 때 코치마크를 시작한다.
         *
         * 내용 있는 초안을 편집 화면으로 보고 있고 다른 창이 없을 때만 짚는다 — 저장한 기록 · 빈 초안에는 짚을 자리가 없다.
         * debug 초기화로 보지 않은 상태가 되면 다음에 초안을 열 때 다시 띄운다.
         */
        private fun observeTutorial() =
            safeLaunch {
                observeTutorialSeen(Tutorial.TIMELINE).collectLatest { seen ->
                    if (seen) return@collectLatest
                    hasFinishedTutorial.value = false
                    while (true) {
                        // 설정에서 고른 다시 보기가 기다리면 양보한다 — 먼저 시작하면 스스로 뜬 회차로 잘못 남는다.
                        combine(
                            state,
                            isScreenVisible,
                            hasFinishedTutorial,
                            tutorialReplayRequests.pending,
                        ) { current, isVisible, hasFinished, replay ->
                            isVisible &&
                                !hasFinished &&
                                replay != Tutorial.TIMELINE &&
                                current.isRequestedRecord() &&
                                current.canStartCoachmark
                        }.first { it }
                        startCoachmark(getTutorialEntryPoint(Tutorial.TIMELINE), TimelineCoachmarkStep.entries)
                        // 화면을 떠나 거뒀으면 다음에 열 때 다시 짚는다. 마치면 위 막음이 다시 시작하지 않게 한다.
                        state.first { it.coachmark == null }
                    }
                }
            }

        /**
         * 설정 `사용 방법 › 타임라인 편집 둘러보기`. 설정이 연 기록을 편집 모드로 바꿔 짚는다. 봤다는 기록은 건드리지 않는다.
         *
         * 저장한 기록에는 `저장하기` 버튼이 없어 그 단계를 뺀다.
         */
        private fun observeTutorialReplay() =
            safeLaunch {
                tutorialReplayRequests.pending.filter { it == Tutorial.TIMELINE }.collectLatest {
                    combine(state, isScreenVisible) { current, isVisible ->
                        isVisible && current.isRequestedRecord() && current.canReplayCoachmark
                    }.first { it }
                    if (tutorialReplayRequests.pending.value != Tutorial.TIMELINE) return@collectLatest
                    val isSaved = state.value.record()?.isSaved == true
                    switchMode(TimelineRecordMode.EDIT)
                    val steps =
                        if (isSaved) TimelineCoachmarkStep.entries - TimelineCoachmarkStep.SAVE else TimelineCoachmarkStep.entries
                    startCoachmark(AnalyticsTutorialEntryPoint.SETTINGS_TIMELINE, steps)
                    // 시작한 뒤에 비운다. 먼저 비우면 요청에 양보하던 첫 짚기가 그 틈에 시작할 수 있다.
                    tutorialReplayRequests.consume(Tutorial.TIMELINE)
                }
            }

        /**
         * 새 회차로 코치마크를 [steps] 첫 단계부터 짚는다.
         *
         * 이미 짚고 있으면 그대로 둔다. 둘 다 시작하면 앞 회차가 완료 · 건너뛰기 없이 덮여 끊긴 회차로 잘못 남는다. 첫 짚기는
         * 다시 보기 요청에 양보하지만, 조건이 맞은 뒤 진입 경로를 읽는 사이 다른 회차가 먼저 시작했을 수 있다.
         */
        private fun startCoachmark(
            entryPoint: AnalyticsTutorialEntryPoint,
            steps: List<TimelineCoachmarkStep>,
        ) {
            if (state.value.coachmark != null) return
            logTutorial(tutorialAnalytics.begin(entryPoint, stepCount = steps.size))
            updateState { copy(coachmark = steps.first(), coachmarkSteps = steps) }
            logTutorial(tutorialAnalytics.stepViewed(steps.first().analyticsStep))
        }

        /** 튜토리얼 이벤트를 보낸다. 회차가 없어 만들지 않았으면(null) 아무것도 하지 않는다. */
        private fun logTutorial(event: AnalyticsEvent?) {
            event ?: return
            safeLaunch { analyticsHelper.log(event) }
        }

        private fun nextCoachmark() {
            val current = state.value
            val step = current.coachmark ?: return
            val next = current.coachmarkSteps.getOrNull(current.coachmarkSteps.indexOf(step) + 1)
            if (next == null) {
                logTutorial(tutorialAnalytics.complete())
                finishTutorial()
            } else {
                updateState { copy(coachmark = next) }
                logTutorial(tutorialAnalytics.stepViewed(next.analyticsStep))
            }
        }

        /** 코치마크에서 뒤로가기. 지금 단계에서 건너뛴 것으로 남기고 마친다. */
        private fun skipTutorial() {
            val step = state.value.coachmark ?: return
            logTutorial(tutorialAnalytics.skip(step.analyticsStep, AnalyticsTutorialExitVia.BACK))
            finishTutorial()
        }

        /** 끝까지 봤든 중간에 건너뛰었든 다시 띄우지 않는다. */
        private fun finishTutorial() {
            if (state.value.coachmark == null) return
            hasFinishedTutorial.value = true
            updateState { copy(coachmark = null) }
            safeLaunch { markTutorialSeen(Tutorial.TIMELINE) }
        }

        /**
         * 화면이 내려갔다. 짚던 코치마크는 거둔다 — 본 것으로 남기지 않아 다음에 초안을 열면 처음부터 다시 짚는다.
         */
        private suspend fun leave() {
            isScreenVisible.value = false
            // 기록을 못 불러와 받아 가지 못한 다시 보기 요청이 다음에 연 다른 기록에서 뜨지 않게 버린다.
            tutorialReplayRequests.consume(Tutorial.TIMELINE)
            updateState { copy(coachmark = null) }
            // 짚던 회차는 끊긴 것이다. 다음에 다시 짚으면 새 회차다.
            tutorialAnalytics.abandon()
            flushMemoSaved()
        }

        /**
         * 화면이 떴다. **이전 기록을 걷어 낸 뒤에** 화면이 보인다고 알린다 — 먼저 알리면 튜토리얼이 아직 남아 있는 이전
         * 기록(다른 날짜의 초안)을 짚고, 새 기록이 저장한 기록으로 들어와도 그 코치마크가 남는다.
         */
        private fun initialize(
            recordDate: LocalDate?,
            entryPoint: AnalyticsEntryPoint,
        ) {
            this.entryPoint = entryPoint
            if (recordDate == null) {
                loadJob?.cancel()
                requestedRecordDate = null
                updateState { copy(content = TimelineRecordUiContent.Unavailable, memoEditor = null, coachmark = null) }
                tutorialAnalytics.abandon()
                isScreenVisible.value = true
                return
            }
            // Record가 표시 중일 때만 재조회를 생략한다 — 저장 종결(Unavailable) 뒤 재진입이나
            // 실패 상태는 다시 조회해 재사용된 ViewModel의 잔여 상태를 서버 기준으로 되돌린다.
            val isAlreadyPresented =
                requestedRecordDate == recordDate &&
                    state.value.content is TimelineRecordUiContent.Record
            if (isAlreadyPresented) {
                isScreenVisible.value = true
                return
            }
            // 같은 날짜의 재조회는 그대로 둔다 — 날아가는 중인 커밋이 이 기록의 것이다.
            if (requestedRecordDate != recordDate) {
                // 다른 기록으로 넘어가기 전에 앞 기록의 것을 꺼낸다. 보내는 것은 뒤에서 해도 된다.
                val memoSaves = takeMemoSavedEvents()
                if (memoSaves.isNotEmpty()) safeLaunch { memoSaves.forEach { analyticsHelper.log(it) } }
                resetMemoCommitState()
                // 장소도 메모와 같다 — 날아가는 요청은 끝까지 보내되, 결과를 받을 화면은 새 기록의 것이다.
                latestPlaceChanges.clear()
                // 조회는 뒤에서 돌아 그사이 이전 기록이 화면 상태로 남는다. 여기서 바로 걷어 낸다.
                updateState {
                    copy(
                        content = TimelineRecordUiContent.Loading,
                        memoEditor = null,
                        coachmark = null,
                        placeSheet = null,
                        pendingPlaces = emptyMap(),
                    )
                }
                tutorialAnalytics.abandon()
            }
            requestedRecordDate = recordDate
            isScreenVisible.value = true
            loadRecord(recordDate)
        }

        private fun loadRecord(recordDate: LocalDate) {
            // latest-wins: 새 기록 요청이 진행 중인 조회를 대체한다.
            loadJob?.cancel()
            // 새로 조회하면 초기 모드도 다시 정한다.
            modeAppliedFor = null
            loadJob =
                safeLaunch(
                    onError = { error ->
                        if (error !is CancellationException && requestedRecordDate == recordDate) {
                            updateState { copy(content = TimelineRecordUiContent.LoadFailed) }
                            handleFailure(error)
                        }
                    },
                ) {
                    updateState { copy(content = TimelineRecordUiContent.Loading, memoEditor = null) }
                    getDailyRecordUseCase(recordDate)
                        .onSuccess { outcome ->
                            if (requestedRecordDate != recordDate) return@onSuccess
                            when (outcome) {
                                is DailyRecordReadOutcome.Record -> {
                                    // 세션에 같은 값이 선저장돼 있으면 StateFlow가 재방출하지
                                    // 않으므로 화면 상태를 직접 전환한 뒤 세션에도 저장한다.
                                    saveTimelineRecordUseCase(outcome.value)
                                    // 초기 모드는 세션 방출이 아니라 조회 결과로 정한다 —
                                    // 세션에 남아 있던 이전 값이 모드를 결정하면 안 된다.
                                    val record = outcome.value.toUiModel()
                                    modeAppliedFor = record.dailyRecordId
                                    updateState {
                                        copy(
                                            content = TimelineRecordUiContent.Record(record),
                                            mode = record.initialMode(),
                                        )
                                    }
                                    logOpened(record)
                                }
                                DailyRecordReadOutcome.Unavailable ->
                                    updateState { copy(content = TimelineRecordUiContent.Unavailable) }
                            }
                        }.onFailure { error ->
                            if (requestedRecordDate != recordDate) return@onFailure
                            updateState { copy(content = TimelineRecordUiContent.LoadFailed) }
                            handleFailure(error)
                        }
                }
        }

        /**
         * 화면 모드를 바꾼다.
         *
         * 서버 요청도 `DRAFT ↔ SAVED` 전이도 일으키지 않는다. 진행 중인 작업이 있으면 바꾸지 않는다 —
         * 화면에서는 `X` 가 비활성이라 눌리지 않지만, Intent 경로에서도 한 번 더 막는다.
         */
        private fun switchMode(mode: TimelineRecordMode) {
            commitOpenMemo()
            val current = state.value
            val record = current.record() ?: return
            if (current.mode == mode || !current.isModeSwitchable) return
            // DRAFT 는 편집이 기본이라 읽기 모드로 나가지 않는다 — 화면에도 닫기 버튼이 없다.
            if (mode == TimelineRecordMode.READ && !record.isSaved) return
            updateState { copy(mode = mode) }
        }

        /** 저장 CTA는 감정 선택 시트를 여는 데까지만 관여한다 — 실제 저장은 시트의 `확인`이 일으킨다. */
        private fun openEmotionSheet() {
            commitOpenMemo()
            val current = state.value
            val record = current.unsavedRecord() ?: return
            if (current.emotionSheet != null ||
                current.isSavingRecord ||
                saveJob?.isActive == true ||
                current.deleteDialogState != TimelineDeleteDialogState.Hidden ||
                current.eventDeleteDialogState != TimelineEventDeleteDialogState.Hidden
            ) {
                return
            }
            val today = LocalDate.now(clock.withZone(ZoneId.systemDefault()))
            updateState {
                copy(
                    emotionSheet =
                        TimelineEmotionSheetState(
                            recordDate = record.recordDate,
                            dateLabel = timelineEmotionDateLabel(record.recordDate, today),
                        ),
                )
            }
            safeLaunch {
                analyticsHelper.log(
                    AnalyticsEvent.TimelineCompletionStarted(dayRelationOf(record.recordDate), record.recordDate),
                )
            }
        }

        /**
         * 빈 편집기를 열어 새 이벤트를 만든다. 진행 중인 작업이 없을 때만 연다.
         *
         * 편집 모드의 FAB 가 기본 진입점이다. 읽기 모드에서는 이벤트가 0건일 때만 받는다 — 빈 기록에는
         * FAB 도 읽을 것도 없어 빈 화면의 `이벤트 추가하기` 가 유일한 길이다. 이때는 편집 모드로 바꾼 뒤
         * 열어, 만들고 돌아오면 이어서 고칠 수 있게 한다.
         */
        private fun addEvent() {
            commitOpenMemo()
            val current = state.value
            val record = (current.content as? TimelineRecordUiContent.Record)?.value ?: return
            if (!current.isModeSwitchable) return
            if (!current.mode.isEditing) {
                if (record.events.isNotEmpty()) return
                updateState { copy(mode = TimelineRecordMode.EDIT) }
            }
            navigationHelper.navigateTo(TimelineEventCreatePage(record.recordDate))
        }

        /** 카드의 연필 — 이벤트 편집 화면으로 간다. */
        private fun editEvent(timelineEventId: Long) {
            commitOpenMemo()
            val current = state.value
            if (!current.mode.isEditing || !current.isModeSwitchable) return
            navigationHelper.navigateTo(TimelineEventEditorPage(timelineEventId))
        }

        /**
         * 저장된 기록의 감정을 바꾸기 위해 시트를 연다.
         *
         * 저장 전(DRAFT)에는 열리지 않는다 — 최초 감정은 작성 완료가 정하고, 서버도 DRAFT 에는
         * `409/-1020` 을 낸다. 읽기 모드에서도 열지 않는다: 감정은 보여 주기만 한다.
         */
        private fun openEmotionEditor() {
            commitOpenMemo()
            val current = state.value
            val record = (current.content as? TimelineRecordUiContent.Record)?.value ?: return
            if (!record.isSaved || !current.mode.isEditing) return
            if (current.emotionSheet != null || !current.isModeSwitchable) return
            val today = LocalDate.now(clock.withZone(ZoneId.systemDefault()))
            updateState {
                copy(
                    emotionSheet =
                        TimelineEmotionSheetState(
                            recordDate = record.recordDate,
                            dateLabel = timelineEmotionDateLabel(record.recordDate, today),
                            // 지금 감정을 미리 골라 둔다. 바꾸러 온 사람에게 기본값을 다시 고르게 하면
                            // 무엇이 현재 값인지 시트가 알려 주지 않는 셈이다.
                            selected = record.emotion ?: TimelineEmotion.DEFAULT_SELECTION,
                            purpose = TimelineEmotionSheetPurpose.EDIT_EMOTION,
                        ),
                )
            }
        }

        /** 시트가 열린 목적에 따라 서버 경로가 갈린다. */
        private fun confirmEmotion() {
            when (state.value.emotionSheet?.purpose) {
                TimelineEmotionSheetPurpose.SAVE_RECORD -> saveRecord()
                TimelineEmotionSheetPurpose.EDIT_EMOTION -> updateEmotion()
                null -> Unit
            }
        }

        /**
         * 저장된 기록의 감정만 교체한다.
         *
         * 저장과 달리 화면을 떠나지 않는다 — 감정만 바뀌고 기록은 그 자리에 남는다. 성공하면
         * 다시 조회하지 않고 화면의 값만 갈아 끼운다. 서버가 멱등이라 같은 값을 눌러도 성공이다.
         */
        private fun updateEmotion() {
            val current = state.value
            val sheet = current.emotionSheet ?: return
            if (current.isSavingRecord) return
            updateState { copy(isSavingRecord = true) }
            saveJob =
                safeLaunch(onError = {
                    finishEmotionUpdate()
                    handleFailure(it)
                }) {
                    val outcome =
                        updateDailyRecordEmotionUseCase(sheet.recordDate, sheet.selected)
                            .getOrElse {
                                finishEmotionUpdate()
                                return@safeLaunch
                            }
                    when (outcome) {
                        UpdateDailyRecordEmotionOutcome.Updated -> applyEmotion(sheet.selected)
                        // 화면이 DRAFT 진입을 막으므로 여기 오면 화면과 서버가 어긋난 것이다.
                        is UpdateDailyRecordEmotionOutcome.NotSaved ->
                            showSnackbar(outcome.serverMessage ?: "먼저 하루 기록을 저장해 주세요.")

                        is UpdateDailyRecordEmotionOutcome.RecordUnavailable ->
                            showSnackbar(outcome.serverMessage ?: "이 기록을 찾을 수 없어요.")
                    }
                    finishEmotionUpdate()
                }
        }

        private fun showSnackbar(message: String) = sendEffect(TimelineRecordUiSideEffect.ShowSnackbar(message))

        private fun applyEmotion(emotion: TimelineEmotion) {
            updateState {
                val record = (content as? TimelineRecordUiContent.Record)?.value ?: return@updateState this
                copy(content = TimelineRecordUiContent.Record(record.copy(emotion = emotion)))
            }
        }

        private fun finishEmotionUpdate() {
            updateState { copy(isSavingRecord = false, emotionSheet = null) }
        }

        private fun selectEmotion(emotion: TimelineEmotion) {
            val current = state.value
            if (current.emotionSheet == null || current.isSavingRecord) return
            updateState { copy(emotionSheet = emotionSheet?.copy(selected = emotion)) }
        }

        private fun dismissEmotionSheet() {
            // 저장 요청이 떠 있는 동안 시트를 닫으면 완료 시점의 뒤늦은 pop·안내가 갈 곳을 잃는다.
            if (state.value.isSavingRecord) return
            updateState { copy(emotionSheet = null) }
        }

        /**
         * 시트에서 고른 감정으로 작성 완료를 요청한다.
         *
         * 네트워크 대기가 직렬 Intent 루프를 점유하면 저장 중 들어온 Intent가 가드 대신 큐에 쌓여
         * 실패 직후 재실행되므로, 요청은 별도 Job에서 수행하고 루프는 즉시 반환한다.
         */
        private fun saveRecord() {
            val current = state.value
            val record = current.unsavedRecord() ?: return
            val sheet = current.emotionSheet ?: return
            if (current.isSavingRecord ||
                saveJob?.isActive == true ||
                current.deleteDialogState != TimelineDeleteDialogState.Hidden ||
                current.eventDeleteDialogState != TimelineEventDeleteDialogState.Hidden
            ) {
                return
            }

            Logger.i(LogDomain.USER_ACTION, "하루 기록 작성 완료 요청")
            updateState { copy(isSavingRecord = true) }
            // 이 완료 시도부터의 장소 실패만 센다. 메모를 기다리는 동안 난 실패도 여기에 쌓여야 하므로 대기보다 먼저
            // 비운다 — 장소 대기에 들어가서 비우면 그사이 실패가 지워져 그대로 확정된다.
            failedPlaceChanges.clear()
            saveJob =
                safeLaunch(onError = ::handleSaveFailure) {
                    // 메모가 아직 날아가는 중일 수 있다. 기록이 먼저 확정되면 화면이 종결돼
                    // 뒤늦게 도착한 메모가 어디에 붙을지 알 수 없다.
                    if (!awaitMemoCommits()) {
                        abortSaveForFailedMemo()
                        return@safeLaunch
                    }
                    // 장소도 같다. 바꾼 직후 완료하면 PUT 이 끝나기 전에 화면이 닫혀, 실패해도 되돌림 · 안내를 볼
                    // 자리가 없다.
                    if (!awaitPlaceChanges()) {
                        abortSaveForFailedPlace()
                        return@safeLaunch
                    }
                    // 완료 요약용 이벤트는 요청 전에 갈무리한다. 확정되면 UseCase 가 세션을 비우고, 화면이
                    // 그 즉시 기록을 내려 결과를 받을 때는 목록이 이미 없다. 메모는 위에서 다 저장된 뒤다.
                    val completedEvents = state.value.completionSnapshot()
                    completeDailyRecordUseCase(record.recordDate, sheet.selected)
                        .onSuccess { outcome -> handleSaveOutcome(outcome, record.recordDate, completedEvents) }
                        .onFailure(::handleSaveFailure)
                }
        }

        private suspend fun handleSaveOutcome(
            outcome: CompleteDailyRecordOutcome,
            recordDate: LocalDate,
            completedEvents: List<AnalyticsTimelineEventSnapshot>,
        ) {
            // 확정·소실 모두 화면 상태를 먼저 종결한다 — 중복 요청을 차단하고, 엔트리 밖 수명으로
            // 재사용될 수 있는 ViewModel에 저장 중 상태가 남지 않게 한다.
            updateState { copy(content = TimelineRecordUiContent.Unavailable, emotionSheet = null, isSavingRecord = false) }
            // 로컬 추적 정리 실패(DataStore I/O 등)는 이미 끝난 서버 저장을 되돌리지 않으므로
            // 결과 반영을 막지 않는다. 추적이 남아도 재진입 시 SAVED 기록을 읽기 전용으로 연다.
            runCatching { discardDraftTracking(recordDate) }
            flushMemoSaved()
            logCompletion(outcome, recordDate, completedEvents)
            when (outcome) {
                CompleteDailyRecordOutcome.Completed,
                CompleteDailyRecordOutcome.AlreadySaved,
                -> {
                    // 화면 side effect는 pop과 함께 수집이 끊길 수 있어 Root 수명 채널로 안내한다.
                    messageHelper.send(UserMessage.DailyRecordSaved)
                    navigationHelper.navigateToBack()
                }
                is CompleteDailyRecordOutcome.RecordUnavailable ->
                    sendEffect(
                        TimelineRecordUiSideEffect.ShowSnackbar(outcome.serverMessage ?: "이미 삭제됐거나 접근할 수 없는 기록이에요."),
                    )
            }
        }

        /**
         * 저장하지 못한 메모를 둔 채로는 기록을 확정하지 않는다.
         *
         * 확정하면 화면이 `Unavailable` 로 종결되는데, 그 글은 서버에 없고 재시도할 자리(스낵바)도
         * 화면과 함께 사라진다. 사용자는 무엇을 잃었는지도 모른 채 끝난다.
         *
         * 시트를 닫는 이유는 메모가 시트 뒤에 있기 때문이다 — 고치러 갈 곳을 가린 채로 두면
         * 안내만 하고 길은 막는 꼴이다.
         */
        private fun abortSaveForFailedMemo() {
            updateState { copy(isSavingRecord = false, emotionSheet = null) }
            showSnackbar("저장하지 못한 메모가 있어요. 메모를 다시 저장한 뒤 완료해 주세요.")
        }

        /**
         * 장소 변경이 실패했으면 이번 완료를 멈춘다. 칩은 이미 원래 장소로 돌아갔으니, 시트를 닫아 그 모습을 보게
         * 한다. 메모와 달리 잃은 글이 없어 다음 완료는 막지 않는다 — 다시 누르면 지금 장소로 확정된다.
         */
        private fun abortSaveForFailedPlace() {
            updateState { copy(isSavingRecord = false, emotionSheet = null) }
            showSnackbar("장소를 바꾸지 못했어요. 장소를 확인한 뒤 다시 완료해 주세요.")
        }

        private fun handleSaveFailure(error: Throwable) {
            state.value.unsavedRecord()?.let { record ->
                safeLaunch {
                    analyticsHelper.log(
                        AnalyticsEvent.TimelineCompletionFailed(
                            recordDayRelation = dayRelationOf(record.recordDate),
                            recordDate = record.recordDate,
                            failureCode = AnalyticsFailureCode.from(error),
                        ),
                    )
                }
            }
            updateState { copy(isSavingRecord = false) }
            if (error is HandledException) return
            val message =
                if (error is ApiException.NetworkException) {
                    "네트워크 상태를 확인한 뒤 다시 저장해주세요."
                } else {
                    error.serverMessageOr("저장하지 못했어요. 잠시 후 다시 시도해주세요.")
                }
            sendEffect(TimelineRecordUiSideEffect.ShowSnackbar(message))
        }

        /**
         * 완료 확정을 기록한다. 여기까지 오면 Activation 이다.
         *
         * 같은 날짜는 한 번만 보낸다 — 응답이 유실돼 다시 저장하면 `이미 저장됨` 으로 돌아오는데, 그것까지
         * 새 완료로 세면 기록한 날 수가 부풀어난다. 기록이 사라진 경우는 완료가 아니다.
         *
         * 편집 흔적은 결과와 상관없이 꺼내 비운다 — 확정됐든 사라졌든 그 날짜의 작성 중 흔적은 끝났다.
         */
        private suspend fun logCompletion(
            outcome: CompleteDailyRecordOutcome,
            recordDate: LocalDate,
            completedEvents: List<AnalyticsTimelineEventSnapshot>,
        ) {
            val editLog = takeTimelineEditLogUseCase(recordDate)
            val completionOutcome =
                when (outcome) {
                    CompleteDailyRecordOutcome.Completed -> AnalyticsCompletionOutcome.TRANSITIONED
                    CompleteDailyRecordOutcome.AlreadySaved -> AnalyticsCompletionOutcome.RECOVERED
                    is CompleteDailyRecordOutcome.RecordUnavailable -> return
                }
            analyticsHelper.logOnce(
                // 홈을 거쳐 들어오므로 대개 회원 정보는 이미 받아 있다. 없으면 설치 단위로 가른다.
                AnalyticsDedupeKeys.timelineCompleted(recordDate, observeUserProfileUseCase().first()?.userId),
                AnalyticsEvent.TimelineCompleted(
                    recordDayRelation = dayRelationOf(recordDate),
                    recordDate = recordDate,
                    completionOutcome = completionOutcome,
                    eventSummary = AnalyticsTimelineEventSummary.of(completedEvents, editLog),
                ),
            )
        }

        /** 열람을 기록한다. 완료한 지난 기록이면 지난 기록 열람도 함께 남긴다. */
        private suspend fun logOpened(record: TimelineRecordUiModel) {
            analyticsHelper.log(
                AnalyticsEvent.TimelineOpened(
                    timelineState = record.analyticsState(),
                    recordDayRelation = dayRelationOf(record.recordDate),
                    recordDate = record.recordDate,
                ),
            )
            if (!record.isSaved) return
            val ageBucket = AnalyticsRecordAgeBucket.of(record.recordDate, clock) ?: return
            analyticsHelper.log(
                AnalyticsEvent.TimelinePastRecordOpened(
                    recordAgeBucket = ageBucket,
                    entryPoint = entryPoint,
                    recordDate = record.recordDate,
                ),
            )
        }

        /** 저장에 성공한 메모를 모은다. 기록 상태는 저장한 시점 것으로 남긴다. */
        private fun stageMemoSaved(
            timelineEventId: Long,
            memo: String?,
        ) {
            val target = eventTargetOf(timelineEventId) ?: return
            stagedMemoSaves[timelineEventId] =
                StagedMemoSave(
                    event = AnalyticsEvent.TimelineMemoSaved(target, AnalyticsEvent.TimelineMemoSaved.lengthOf(memo)),
                    memo = memo,
                )
        }

        /** 모은 메모 저장을 사건마다 한 건씩 보낸다. */
        private suspend fun flushMemoSaved() {
            takeMemoSavedEvents().forEach { analyticsHelper.log(it) }
        }

        /** 모은 메모 저장을 꺼내고 비운다. 원래 메모로 되돌린 사건은 바뀐 것이 없어 뺀다. */
        private fun takeMemoSavedEvents(): List<AnalyticsEvent.TimelineMemoSaved> {
            val staged = stagedMemoSaves.toMap()
            val baselines = memoBaselines.toMap()
            stagedMemoSaves.clear()
            memoBaselines.clear()
            return staged.mapNotNull { (timelineEventId, save) ->
                save.event.takeUnless { save.memo.orEmpty().trim() == baselines[timelineEventId].orEmpty().trim() }
            }
        }

        private fun eventTargetOf(timelineEventId: Long): AnalyticsTimelineEventTarget? =
            observeTimelineRecordUseCase().value?.let { AnalyticsTimelineEventTarget.of(it, timelineEventId) }

        private fun dayRelationOf(recordDate: LocalDate) = AnalyticsRecordDayRelation.of(recordDate, clock)

        private fun TimelineRecordUiModel.analyticsState() = if (isSaved) AnalyticsTimelineState.SAVED else AnalyticsTimelineState.DRAFT

        private suspend fun discardDraftTracking(recordDate: LocalDate) {
            val activeTask =
                (draftTaskCoordinator.state.value as? DraftTaskTrackingState.WithTask)?.task
            if (activeTask?.recordDate == recordDate) {
                draftTaskCoordinator.discard()
            }
        }

        private fun requestDelete() {
            commitOpenMemo()
            // 하루 기록 삭제는 내용 편집과 별개인 기록 단위 관리 동작이라 SAVED 기록과 읽기 모드에서도 연다.
            val record = (state.value.content as? TimelineRecordUiContent.Record)?.value ?: return
            if (state.value.deleteDialogState != TimelineDeleteDialogState.Hidden ||
                state.value.isSavingRecord ||
                state.value.eventDeleteDialogState != TimelineEventDeleteDialogState.Hidden
            ) {
                return
            }
            updateState {
                copy(
                    deleteTarget =
                        TimelineRecordDeleteTarget(
                            recordDate = record.recordDate,
                        ),
                    deleteDialogState = TimelineDeleteDialogState.Confirmation,
                )
            }
        }

        private suspend fun deleteRecord() {
            val current = state.value
            val target = current.deleteTarget ?: return
            if (current.deleteDialogState == TimelineDeleteDialogState.Deleting ||
                current.deleteDialogState == TimelineDeleteDialogState.Success
            ) {
                return
            }

            Logger.i(LogDomain.USER_ACTION, "하루 기록 삭제 요청")
            updateState { copy(deleteDialogState = TimelineDeleteDialogState.Deleting) }
            deleteDailyRecordUseCase(target.recordDate)
                .onSuccess {
                    // 지운 기록의 편집 흔적은 쓸 데가 없다. 같은 날짜로 새로 만들면 섞인다.
                    takeTimelineEditLogUseCase(target.recordDate)
                    // 완료 판정도 지운다 — 그 날짜는 기록이 없는 날로 돌아갔으므로 다시 완료하면 새 완료다.
                    // 뿌리 키로 지워 회원 정보를 아직 못 받았어도 그 날짜 판정이 남지 않게 한다.
                    analyticsHelper.forgetOnce(AnalyticsDedupeKeys.timelineCompletedRoot(target.recordDate))
                    val activeTask =
                        (draftTaskCoordinator.state.value as? DraftTaskTrackingState.WithTask)?.task
                    if (activeTask?.recordDate == target.recordDate) {
                        draftTaskCoordinator.discard()
                    }
                    updateState { copy(deleteDialogState = TimelineDeleteDialogState.Success) }
                }.onFailure(::handleDeleteFailure)
        }

        private fun dismissDelete() {
            if (state.value.isDeleting) return
            clearDeleteDialog()
        }

        private fun clearDeleteDialog() {
            updateState {
                copy(
                    deleteTarget = null,
                    deleteDialogState = TimelineDeleteDialogState.Hidden,
                )
            }
        }

        private fun finishDelete() {
            if (state.value.deleteDialogState != TimelineDeleteDialogState.Success) return
            updateState {
                copy(
                    deleteTarget = null,
                    deleteDialogState = TimelineDeleteDialogState.Hidden,
                )
            }
            navigationHelper.navigateToBack()
        }

        private fun handleDeleteFailure(error: Throwable) {
            when (val action = error.toTimelineDeleteFailureAction()) {
                TimelineDeleteFailureAction.TargetUnavailable -> {
                    updateState {
                        copy(
                            content = TimelineRecordUiContent.Unavailable,
                            deleteTarget = null,
                            deleteDialogState = TimelineDeleteDialogState.Hidden,
                        )
                    }
                    sendEffect(TimelineRecordUiSideEffect.ShowSnackbar("이미 삭제됐거나 접근할 수 없는 기록이에요."))
                }
                TimelineDeleteFailureAction.AlreadyHandled -> clearDeleteDialog()
                is TimelineDeleteFailureAction.Retryable ->
                    showRetryableDeleteError(action.message)
            }
        }

        private fun showRetryableDeleteError(message: String) {
            updateState {
                copy(deleteDialogState = TimelineDeleteDialogState.RetryableError(message))
            }
        }

        /**
         * 카드의 휴지통 — 지울 이벤트를 정하고 확인 창을 연다.
         *
         * 읽기 모드에서는 버튼이 없지만 Intent 경로도 막는다. 화면 밖에서 들어온 요청이 읽는
         * 화면의 내용을 지우면 안 된다.
         */
        private fun requestEventDelete(timelineEventId: Long) {
            commitOpenMemo()
            val current = state.value
            if (!current.mode.isEditing || !current.isModeSwitchable) return
            val exists =
                current
                    .record()
                    ?.events
                    ?.any { it.timelineEventId == timelineEventId } == true
            if (!exists) return
            updateState {
                copy(eventDeleteDialogState = TimelineEventDeleteDialogState.Confirmation(timelineEventId))
            }
        }

        /**
         * 확인·재시도 모두 이 경로다.
         *
         * 대상은 다이얼로그 상태가 들고 있는 값을 쓴다 — 목록은 그사이에도 갱신되므로 화면에서
         * 다시 찾으면 다른 이벤트를 지울 수 있다.
         *
         * 요청은 별도 Job 에서 돈다. 직렬 Intent 루프에서 응답을 기다리면 그동안 들어온 Intent 가
         * 가드를 거치지 못한 채 큐에 쌓였다가, 삭제가 끝나 상태가 풀린 뒤에 실행된다 — 삭제 중
         * 눌린 이벤트 추가가 삭제 직후에 열린다.
         */
        private fun deleteEvent() {
            val target = state.value.eventDeleteDialogState as? TimelineEventDeleteDialogState.Active ?: return
            if (target is TimelineEventDeleteDialogState.Deleting || eventDeleteJob?.isActive == true) return

            Logger.i(LogDomain.USER_ACTION, "이벤트 삭제 요청")
            // 지우고 나면 목록에서 빠져 AI 가 만든 것인지 알 수 없다. 작성 중인 기록일 때만 흔적을 남긴다.
            val unsavedRecord = state.value.unsavedRecord()
            val deletingQuestion =
                unsavedRecord?.events?.firstOrNull { it.timelineEventId == target.timelineEventId }?.question
            val deletingTarget = eventTargetOf(target.timelineEventId)
            updateState {
                copy(eventDeleteDialogState = TimelineEventDeleteDialogState.Deleting(target.timelineEventId))
            }
            eventDeleteJob =
                safeLaunch(onError = { error -> handleEventDeleteFailure(target.timelineEventId, error) }) {
                    deleteTimelineEventUseCase(target.timelineEventId)
                        .onSuccess {
                            unsavedRecord?.let { record ->
                                recordTimelineEditUseCase.deleted(record.recordDate, target.timelineEventId, deletingQuestion)
                            }
                            deletingTarget?.let { analyticsHelper.log(AnalyticsEvent.TimelineEventDeleted(it)) }
                            // 목록 갱신은 UseCase 가 세션에서 Event 를 빼는 것으로 이미 일어난다.
                            updateState { copy(eventDeleteDialogState = TimelineEventDeleteDialogState.Hidden) }
                        }.onFailure { error -> handleEventDeleteFailure(target.timelineEventId, error) }
                }
        }

        private fun dismissEventDelete() {
            if (state.value.eventDeleteDialogState is TimelineEventDeleteDialogState.Deleting) return
            updateState { copy(eventDeleteDialogState = TimelineEventDeleteDialogState.Hidden) }
        }

        private fun handleEventDeleteFailure(
            timelineEventId: Long,
            error: Throwable,
        ) {
            when (val action = error.toTimelineDeleteFailureAction()) {
                // 지우려던 이벤트가 이미 없는 경우다. 하루 기록은 멀쩡하므로 화면 전체를 닫지 않고
                // 목록만 서버 기준으로 되돌린다.
                TimelineDeleteFailureAction.TargetUnavailable -> {
                    updateState { copy(eventDeleteDialogState = TimelineEventDeleteDialogState.Hidden) }
                    sendEffect(TimelineRecordUiSideEffect.ShowSnackbar("이미 삭제됐거나 접근할 수 없는 이벤트예요."))
                    requestedRecordDate?.let(::loadRecord)
                }
                TimelineDeleteFailureAction.AlreadyHandled ->
                    updateState { copy(eventDeleteDialogState = TimelineEventDeleteDialogState.Hidden) }
                is TimelineDeleteFailureAction.Retryable ->
                    updateState {
                        copy(
                            eventDeleteDialogState =
                                TimelineEventDeleteDialogState.RetryableError(
                                    timelineEventId = timelineEventId,
                                    message = action.message,
                                ),
                        )
                    }
            }
        }

        private fun editMemo(timelineEventId: Long) {
            val current = state.value
            // 읽기 모드에서는 메모 영역이 눌리지 않지만 Intent 경로도 막는다.
            if (!current.mode.isEditing || !current.isModeSwitchable) return
            if (current.memoEditor?.timelineEventId == timelineEventId) return
            // 다른 메모를 누른 것이 곧 쓰던 메모에서 포커스가 빠진 것이다.
            commitOpenMemo()
            // 갈무리한 값을 얹은 뒤에 읽는다 — 방금 커밋한 메모를 다시 열면 그 글이 나와야 한다.
            val event =
                state.value
                    .displayedRecord
                    ?.events
                    ?.firstOrNull { it.timelineEventId == timelineEventId }
                    ?: return
            updateState {
                copy(
                    memoEditor =
                        TimelineMemoEditorState(
                            timelineEventId = timelineEventId,
                            originalMemo = event.memo.orEmpty(),
                            draftMemo = event.memo.orEmpty(),
                        ),
                )
            }
        }

        /**
         * 쓰는 중인 글을 편집기에 옮긴다.
         *
         * [timelineEventId] 가 지금 열린 편집기와 다르면 버린다. 편집이 다른 메모로 옮겨 간 뒤 앞선
         * 입력칸이 보낸 값인데, 조합 표시만 뗀 같은 글이라 그 메모의 커밋에 이미 실려 있다.
         */
        private fun changeMemo(
            timelineEventId: Long,
            value: String,
        ) {
            updateState {
                val editor = memoEditor?.takeIf { it.timelineEventId == timelineEventId } ?: return@updateState this
                copy(memoEditor = editor.copy(draftMemo = value))
            }
        }

        /**
         * 열려 있는 메모를 갈무리한다.
         *
         * 화면의 다른 동작이 자기 일을 하기 전에 부른다 — 무엇을 누르든 그 순간 메모에서 포커스는
         * 빠진다. 이 덕분에 메모를 쓰는 동안에도 화면이 굳지 않는다.
         */
        private fun commitOpenMemo() {
            state.value.memoEditor?.let { commitMemo(it.timelineEventId) }
        }

        /**
         * 포커스가 빠졌다 — 편집기를 닫고, 바뀐 게 있으면 뒤에서 저장한다.
         *
         * [timelineEventId] 가 지금 열린 편집기와 다르면 무시한다. 다른 메모로 편집이 옮겨 간 뒤에
         * 앞선 입력칸의 포커스 해제가 뒤늦게 도착할 수 있는데, 확인하지 않으면 방금 연 편집기를
         * 대신 닫는다.
         */
        private fun commitMemo(timelineEventId: Long) {
            val editor = state.value.memoEditor?.takeIf { it.timelineEventId == timelineEventId } ?: return
            updateState { copy(memoEditor = null) }
            if (!editor.hasChanges) return
            sendMemo(timelineEventId, editor.draftMemo.takeUnless(String::isBlank))
        }

        /**
         * 메모를 서버로 보낸다. 응답을 기다리며 화면을 묶지 않는다.
         *
         * 보낸 값을 [TimelineRecordUiState.pendingMemos] 에 얹는 것이 낙관 반영이자 되돌릴 자리다 —
         * 카드는 곧바로 쓴 글을 보여 주고, 응답을 기다리는 동안 세션이 다시 방출돼도 옛 값으로
         * 돌아가지 않는다.
         */
        private fun sendMemo(
            timelineEventId: Long,
            memo: String?,
        ) {
            val commitId = ++memoCommitSequence
            latestMemoCommits[timelineEventId] = commitId
            // 새로 쓴 글이 앞선 실패를 대신한다. 옛 실패로 기록 확정을 계속 막지 않는다.
            failedMemoCommits -= timelineEventId
            val previous = memoCommitJobs[timelineEventId]
            if (timelineEventId !in memoBaselines) {
                memoBaselines[timelineEventId] =
                    observeTimelineRecordUseCase().value?.events?.firstOrNull { it.timelineEventId == timelineEventId }?.memo
            }
            updateState { copy(pendingMemos = pendingMemos + (timelineEventId to memo)) }
            memoCommitJobs[timelineEventId] =
                safeLaunch(onError = { error -> handleMemoCommitFailure(timelineEventId, commitId, memo, error) }) {
                    previous?.join()
                    updateTimelineEventMemoUseCase(
                        timelineEventId = timelineEventId,
                        memo = memo,
                    ).onSuccess {
                        stageMemoSaved(timelineEventId, memo)
                        // 성공하면 UseCase 가 세션에 같은 값을 넣어 두므로 덧씌울 것이 없다.
                        clearPendingMemo(timelineEventId, commitId)
                    }.onFailure { error -> handleMemoCommitFailure(timelineEventId, commitId, memo, error) }
                }
        }

        /**
         * 스낵바의 `다시 시도`.
         *
         * 그 사이 같은 메모를 다시 써서 커밋했다면 이 재시도는 이미 지난 값이다 — 보내면 새로
         * 저장한 글을 옛 글로 덮는다.
         */
        private fun retryMemoCommit(
            timelineEventId: Long,
            commitId: Long,
            memo: String?,
        ) {
            if (latestMemoCommits[timelineEventId] != commitId) return
            sendMemo(timelineEventId, memo)
        }

        /**
         * 낙관 반영을 걷는다. **더 나중 커밋이 이미 다른 값을 얹어 뒀으면 그 값이 주인이다.**
         *
         * 확인하지 않으면 먼저 보낸 요청의 응답이 뒤이어 쓴 글까지 지운다 — 카드가 옛 값으로
         * 돌아가고, 다시 연 편집기도 그 옛 값을 읽는다.
         */
        private fun clearPendingMemo(
            timelineEventId: Long,
            commitId: Long,
        ) {
            if (latestMemoCommits[timelineEventId] != commitId) return
            updateState { copy(pendingMemos = pendingMemos - timelineEventId) }
        }

        /**
         * 날아가는 중인 메모가 하루 기록 확정보다 늦게 서버에 닿지 않도록 기다린다.
         *
         * 기다린 것 중 **되돌려 준 실패가 하나라도 있으면 `false`** 다. 확정을 멈추라는 뜻이다.
         */
        private suspend fun awaitMemoCommits(): Boolean {
            // 기다리는 것도 막는 것도 **지금 기록에 남아 있는 이벤트**로 한정한다. 다른 날짜의
            // 메모가 아직 날아가는 중이라고 이 기록의 확정을 늦출 이유는 없고, 지운 이벤트는 다시
            // 편집할 수 없어 "메모를 다시 저장해 달라" 는 안내를 따를 방법이 없다 — 그 실패가
            // 남아 있으면 저장이 영영 막힌다.
            val currentEvents =
                state.value
                    .record()
                    ?.events
                    .orEmpty()
                    .mapTo(mutableSetOf()) { it.timelineEventId }
            memoCommitJobs.filterKeys(currentEvents::contains).values.forEach { it.join() }
            failedMemoCommits.retainAll(currentEvents)
            return failedMemoCommits.isEmpty()
        }

        /**
         * 날아가는 중인 장소 변경이 기록 확정보다 늦게 끝나지 않도록 기다린다.
         *
         * 이 완료 시도를 시작한 뒤(메모 대기 포함) 실패한 것이 있으면 `false` 다. 대장은 [saveRecord] 가 시작할 때
         * 비운다. 그 전에 실패한 것은 화면이 떠 있을 때 이미 되돌리고 알렸으니 완료를 막지 않는다.
         */
        private suspend fun awaitPlaceChanges(): Boolean {
            val currentEvents =
                state.value
                    .record()
                    ?.events
                    .orEmpty()
                    .mapTo(mutableSetOf()) { it.timelineEventId }
            placeChangeJobs.filterKeys(currentEvents::contains).values.forEach { it.join() }
            return failedPlaceChanges.none(currentEvents::contains)
        }

        /**
         * 기록을 바꿀 때 메모 커밋 대장을 비운다.
         *
         * 번호도 실패도 이벤트 단위인데 이벤트는 기록에 속한다. 다른 날짜로 넘어가면 남은 값은
         * 무관할 뿐 아니라 해가 된다 — 옛 실패가 새 기록의 확정을 막고, 옛 재시도가 살아 있다.
         *
         * 날아가는 중인 요청은 멈추지도, 그 고리를 끊지도 않는다. 사용자가 그 기록에 실제로 쓴
         * 글이라 끝까지 보내는 것이 맞고, 결과를 받을 화면만 사라질 뿐이다.
         */
        private fun resetMemoCommitState() {
            // `memoCommitJobs` 는 **남긴다.** 같은 이벤트의 다음 저장이 앞선 요청을 기다리게 하는
            // 고리라, 화면이 어느 기록을 보고 있는지와 무관하다. 여기서 끊으면 A→B→A 로 돌아와
            // 같은 메모를 다시 저장했을 때 두 요청이 나란히 달리고, 늦게 끝난 옛 응답의
            // `replaceEvent` 가 세션의 새 글을 덮는다. 번호 검사는 pending 만 지키지 세션 쓰기는
            // 막지 못한다. (키가 이벤트 id 라 무한히 늘지 않는다.)
            latestMemoCommits.clear()
            failedMemoCommits.clear()
            updateState { copy(pendingMemos = emptyMap()) }
        }

        /**
         * 커밋 실패 — 낙관 반영을 되돌리고 알린다.
         *
         * 되돌리지 않으면 화면과 서버가 갈린 채로 남아, 다음 조회에서 사용자가 쓴 글이 소리 없이
         * 사라진다. 그때는 무엇을 잃었는지 알 방법이 없다.
         *
         * 편집기를 다시 열지는 않는다. 포커스는 이미 다른 곳에 가 있고, 되찾아 오면 지금 쓰던 글을
         * 방해한다. 대신 스낵바가 같은 값을 다시 보낼 길을 준다.
         */
        private fun handleMemoCommitFailure(
            timelineEventId: Long,
            commitId: Long,
            memo: String?,
            error: Throwable,
        ) {
            // 뒤이은 커밋이 이 값을 이미 대신했다. 결과는 그 커밋이 자기 몫으로 알린다 —
            // 여기서 알리면 사용자가 이미 고쳐 쓴 글을 옛 글로 되돌릴 길을 열어 주는 셈이다.
            if (latestMemoCommits[timelineEventId] != commitId) return
            clearPendingMemo(timelineEventId, commitId)
            if (error is CancellationException) return
            when ((error as? TimelineEventUpdateException)?.reason) {
                // 되돌릴 대상이 이미 없다. 목록을 서버 기준으로 맞추고, 막을 것도 없앤다.
                TimelineEventUpdateException.Reason.EVENT_UNAVAILABLE -> {
                    latestMemoCommits -= timelineEventId
                    failedMemoCommits -= timelineEventId
                    showSnackbar(error.serverMessageOr("이미 삭제됐거나 접근할 수 없는 이벤트예요."))
                    requestedRecordDate?.let(::loadRecord)
                }
                // 같은 값을 다시 보내도 같은 답이 온다. 재시도를 권하지 않는다 — 고쳐 써야 풀린다.
                TimelineEventUpdateException.Reason.INVALID_REQUEST -> {
                    failedMemoCommits += timelineEventId
                    showSnackbar(error.serverMessageOr("메모 내용을 다시 확인해 주세요."))
                }
                // 메모 수정이 내는 사유는 위 둘뿐이다(`UpdateTimelineEventMemoUseCase`).
                // 나머지는 네트워크·서버 실패와 같은 자리에 둔다 — 다시 보내면 될 수 있는 것들이다.
                else -> {
                    // 공통 정책이 이미 안내한 실패(`HandledException`, 5xx·401 등)도 여기서 센다.
                    // **안내했다는 것과 저장됐다는 것은 다르다** — 글은 서버에 없으므로 확정을 막아야
                    // 하고, 되찾을 길도 줘야 한다. 공통 안내는 요청이 왜 실패했는지를 말하고 이
                    // 스낵바는 방금 쓴 글을 어떻게 되살리는지를 말한다. 주어가 달라 겹치지 않는다.
                    failedMemoCommits += timelineEventId
                    sendEffect(
                        TimelineRecordUiSideEffect.MemoCommitFailed(
                            timelineEventId = timelineEventId,
                            commitId = commitId,
                            memo = memo,
                            message = "메모를 저장하지 못했어요.",
                        ),
                    )
                }
            }
        }

        /**
         * 부제 속 장소 칩을 눌렀다 — 고르기 시트를 연다.
         *
         * 편집 모드에서 장소를 고를 수 있는 이벤트만 연다. 읽기 모드에서는 칩이 그려지지 않지만 Intent
         * 경로도 막는다. 지금 보이는 값(응답을 기다리는 장소 포함)에서 시작한다 — 방금 고른 장소를 다시
         * 열었는데 옛 장소가 체크돼 있으면 안 된다.
         */
        private fun openPlaceSheet(timelineEventId: Long) {
            val current = state.value
            if (!current.mode.isEditing || !current.isModeSwitchable || current.placeSheet != null) return
            commitOpenMemo()
            val event =
                state.value
                    .displayedRecord
                    ?.events
                    ?.firstOrNull { it.timelineEventId == timelineEventId }
                    ?: return
            val place = event.place ?: return
            val candidates = event.placeCandidates
            // 이름이 같은 후보가 여럿이면 이벤트 좌표까지 같은 줄이 지금 장소다.
            val currentCandidateIndex =
                candidates
                    .indexOfFirst { it.name == place && it.latitude == event.latitude && it.longitude == event.longitude }
                    .takeIf { it >= 0 }
                    ?: candidates.indexOfFirst { it.name == place }
            val candidateOptions = candidates.map { PlaceSheetOption(it.name, it) }
            val options =
                if (currentCandidateIndex >= 0) candidateOptions else listOf(PlaceSheetOption(place, null)) + candidateOptions
            updateState {
                copy(
                    placeSheet =
                        TimelinePlaceSheetState(
                            timelineEventId = timelineEventId,
                            eventType = event.eventType,
                            eventLabel = placeSheetEventLabel(event.startAt, event.endAt, event.title),
                            currentPlace = place,
                            options = options,
                            currentIndex = currentCandidateIndex.coerceAtLeast(0),
                        ),
                )
            }
        }

        private fun updatePlaceSheet(transform: TimelinePlaceSheetState.() -> TimelinePlaceSheetState) {
            updateState { placeSheet?.let { copy(placeSheet = it.transform()) } ?: this }
        }

        /**
         * 시트의 확인. 지금 장소와 같으면 요청 없이 닫는다.
         *
         * 바꿨다고 따로 알리지 않는다 — 칩이 바로 바뀌어 눈에 보이고, 후보는 바꾼 뒤에도 남아 칩을 다시
         * 눌러 원래 장소를 고르는 것이 곧 되돌리기다. 알리는 것은 실패뿐이다.
         */
        private fun confirmPlace() {
            val sheet = state.value.placeSheet ?: return
            val place = sheet.chosenPlace ?: return
            updateState { copy(placeSheet = null) }
            if (sheet.isUnchanged) return
            sendPlace(sheet.timelineEventId, place, sheet.chosenCandidate)
        }

        /**
         * 장소를 서버로 보낸다. 칩은 곧바로 새 장소를 보여 주고([TimelineRecordUiState.pendingPlaces]),
         * 응답을 기다리며 화면을 묶지 않는다.
         *
         * 후보를 골랐으면 그 후보의 좌표를 함께 보내 이벤트 좌표도 바꾼다. 직접 입력은 좌표 없이 보낸다.
         */
        private fun sendPlace(
            timelineEventId: Long,
            place: String,
            candidate: PlaceCandidate?,
        ) {
            val changeId = ++placeChangeSequence
            latestPlaceChanges[timelineEventId] = changeId
            val previous = placeChangeJobs[timelineEventId]
            updateState { copy(pendingPlaces = pendingPlaces + (timelineEventId to place)) }
            placeChangeJobs[timelineEventId] =
                safeLaunch(onError = { error -> handlePlaceChangeFailure(timelineEventId, changeId, error) }) {
                    previous?.join()
                    updateTimelineEventPlaceUseCase(timelineEventId, place, candidate?.latitude, candidate?.longitude)
                        // 성공하면 UseCase 가 세션에 같은 값을 넣어 두므로 덧씌울 것이 없다.
                        .onSuccess { clearPendingPlace(timelineEventId, changeId) }
                        .onFailure { error -> handlePlaceChangeFailure(timelineEventId, changeId, error) }
                }
        }

        private fun clearPendingPlace(
            timelineEventId: Long,
            changeId: Long,
        ) {
            if (latestPlaceChanges[timelineEventId] != changeId) return
            updateState { copy(pendingPlaces = pendingPlaces - timelineEventId) }
        }

        /** 장소 변경 실패 — 칩을 서버 값으로 되돌리고 알린다. 뒤이은 변경이 이미 대신했으면 그 몫이다. */
        private fun handlePlaceChangeFailure(
            timelineEventId: Long,
            changeId: Long,
            error: Throwable,
        ) {
            if (latestPlaceChanges[timelineEventId] != changeId) return
            clearPendingPlace(timelineEventId, changeId)
            if (error is CancellationException) return
            // 공통 정책이 안내한 실패(HandledException)도 넣는다. 안내했어도 장소는 바뀌지 않았다.
            failedPlaceChanges += timelineEventId
            when ((error as? TimelineEventUpdateException)?.reason) {
                TimelineEventUpdateException.Reason.EVENT_UNAVAILABLE -> {
                    latestPlaceChanges -= timelineEventId
                    showSnackbar(error.serverMessageOr("이미 삭제됐거나 접근할 수 없는 이벤트예요."))
                    requestedRecordDate?.let(::loadRecord)
                }
                TimelineEventUpdateException.Reason.INVALID_REQUEST ->
                    showSnackbar(error.serverMessageOr("장소 이름을 다시 확인해 주세요."))
                // 공통 정책이 이미 안내한 실패(5xx·401 등)는 다시 알리지 않는다. 칩은 되돌렸다.
                else -> if (error !is HandledException) showSnackbar("장소를 바꾸지 못했어요.")
            }
        }

        private fun TimelineRecordUiState.record() = (content as? TimelineRecordUiContent.Record)?.value

        /** 보이는 기록이 이 화면이 연 날짜의 것인지. 다른 날짜로 넘어가는 중에 남은 이전 기록을 짚지 않게 한다. */
        private fun TimelineRecordUiState.isRequestedRecord(): Boolean = record()?.recordDate == requestedRecordDate

        private fun TimelineRecordUiState.completionSnapshot(): List<AnalyticsTimelineEventSnapshot> =
            record()
                ?.events
                .orEmpty()
                .map { event -> AnalyticsTimelineEventSnapshot(event.timelineEventId, event.question, event.memo) }

        /** 저장 CTA 는 아직 저장하지 않은 기록에만 있다. SAVED 는 저장 API 를 다시 부르지 않는다. */
        private fun TimelineRecordUiState.unsavedRecord() = record()?.takeIf { !it.isSaved }
    }

/** 모아 둔 메모 저장 이벤트와 그때 저장한 메모. 원래 메모와 견주는 데만 쓴다. */
private data class StagedMemoSave(
    val event: AnalyticsEvent.TimelineMemoSaved,
    val memo: String?,
)

private val PlaceSheetTimeFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")

/** 장소 고르기 시트 위 맥락 줄. 카드의 시각 줄과 같은 모양에 제목을 붙인다. */
private fun placeSheetEventLabel(
    startAt: LocalDateTime,
    endAt: LocalDateTime?,
    title: String,
): String {
    val time = startAt.format(PlaceSheetTimeFormatter) + (endAt?.let { " ~ " + it.format(PlaceSheetTimeFormatter) } ?: "")
    return if (title.isBlank()) time else "$time · $title"
}

/** 코치마크 단계의 분석 장. 화면 단계와 따로 두어 전송값을 고정한다. */
private val TimelineCoachmarkStep.analyticsStep: AnalyticsTutorialStep
    get() =
        when (this) {
            TimelineCoachmarkStep.EVENT -> AnalyticsTutorialStep.TIMELINE_EVENT
            TimelineCoachmarkStep.MEMO -> AnalyticsTutorialStep.TIMELINE_MEMO
            TimelineCoachmarkStep.ADD_EVENT -> AnalyticsTutorialStep.TIMELINE_ADD_EVENT
            TimelineCoachmarkStep.SAVE -> AnalyticsTutorialStep.TIMELINE_SAVE
        }
