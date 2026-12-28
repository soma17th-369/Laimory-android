package com.soma369.laimory.core.domain.model.analytics

import com.soma369.laimory.core.domain.model.auth.SocialLoginProvider
import com.soma369.laimory.core.domain.model.timeline.TimelineEventType
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * 제품 분석으로 보낼 수 있는 이벤트.
 *
 * sealed 라 임의 이름을 만들 수 없고, 속성은 이벤트마다 타입으로 고정한다 — 자유 문자열을 허용하면
 * 오타와 원문 유출이 컴파일을 통과한다. 전송 이름·속성 이름은 도메인이 알지 않고
 * data 레이어의 매퍼가 정한다.
 *
 * **보내지 않는 것**: 기록·메모·질문·감정 원문, 사진·좌표·주소, 일정·알림·건강 원문,
 * 사용자·record·task 내부 ID, 예외 메시지와 스택트레이스. 숫자 속성도 이 목록을 따른다 — 집계값만 싣는다.
 *
 * GA4 스펙이 싣기로 한 값은 보낸다: 기록 날짜(`record date`), 편집 이벤트의 사건 ID 와 사건 시작 시각.
 * 오늘과의 관계([AnalyticsRecordDayRelation])도 그대로 함께 싣는다 — 날짜·시각의 경계는 모두 서울 기준이다.
 * 메모는 원문 대신 글자 수만 싣는다.
 *
 * 기록 시점은 클릭이 아니라 **화면 표시 또는 서버 성공이 확정된 시점**이다.
 */
sealed interface AnalyticsEvent {
    /** 권한 요청 창을 열기 직전. */
    data class PermissionRequestStarted(
        val permission: AnalyticsPermissionType,
        val promptContext: AnalyticsPromptContext,
    ) : AnalyticsEvent

    /** 권한 요청 결과를 실제 권한 상태로 확인한 시점. */
    data class PermissionResult(
        val permission: AnalyticsPermissionType,
        val state: AnalyticsPermissionState,
        val promptContext: AnalyticsPromptContext,
    ) : AnalyticsEvent

    /** 설치 후 처음으로 생성할 재료가 생긴 시점. 설치당 1회. */
    data class DataCollectionReady(
        val trigger: AnalyticsReadyTrigger,
    ) : AnalyticsEvent

    /**
     * 생성 버튼을 눌러 준비를 시작했다. 범위 오류 같은 입력 가드는 통과한 뒤다.
     *
     * [tutorialFlowId] 는 이 시작이 홈 튜토리얼 회차 뒤 첫 만들기일 때 그 회차 토큰이다 — 튜토리얼에서 만들기까지 이어 셀 수 있다.
     * 튜토리얼을 거치지 않았거나 그 회차가 이미 만들기로 이어졌으면 null 이다.
     */
    data class TimelineCreateStarted(
        val recordDayRelation: AnalyticsRecordDayRelation,
        val recordDate: LocalDate,
        val tutorialFlowId: String? = null,
    ) : AnalyticsEvent

    /** 준비를 시작했지만 생성 요청까지 가지 않고 멈췄다. 이유마다 고칠 곳이 다르다. */
    data class TimelineCreateStopped(
        val reason: AnalyticsCreateStopReason,
        val recordDayRelation: AnalyticsRecordDayRelation,
        val recordDate: LocalDate,
    ) : AnalyticsEvent

    /** 보낼 데이터를 마지막으로 확인하는 창을 띄웠다. */
    data class TimelineEventReviewStarted(
        val recordDayRelation: AnalyticsRecordDayRelation,
        val recordDate: LocalDate,
        val initialItemCount: Int,
    ) : AnalyticsEvent

    /**
     * 확인 창에서 만들기를 골랐다.
     *
     * [initialCounts] 는 앱이 보내려고 모은 후보, [finalCounts] 는 사용자가 미리 빼 둔 항목을 걸러 실제로 보낸
     * 목록이다. 사진도 센다 — 사진은 이 단계에서 뺄 수 없어 뺀 수에는 영향이 없고, 자동 수집만의 제외율은
     * 사진 묶음을 빼고 계산하면 된다.
     */
    data class TimelineEventReviewCompleted(
        val recordDayRelation: AnalyticsRecordDayRelation,
        val recordDate: LocalDate,
        val initialCounts: AnalyticsItemCounts,
        val finalCounts: AnalyticsItemCounts,
    ) : AnalyticsEvent {
        /** 최종 상태로만 센다 — 뺐다가 다시 넣은 항목은 0 이다. */
        val netRemovedItemCount: Int get() = initialCounts.total - finalCounts.total
    }

    /** 서버가 생성 요청을 접수해 작업을 돌려줬다. */
    data class TimelineCreateRequested(
        val recordDayRelation: AnalyticsRecordDayRelation,
        val recordDate: LocalDate,
        val itemCount: Int,
    ) : AnalyticsEvent

    /** 사진 업로드나 생성 요청 접수가 실패했다. */
    data class TimelineCreateRequestFailed(
        val recordDayRelation: AnalyticsRecordDayRelation,
        val recordDate: LocalDate,
        val failureCode: AnalyticsFailureCode,
    ) : AnalyticsEvent

    /**
     * 접수된 생성 작업이 끝났다. 작업당 1회.
     *
     * 성공일 때만 [recordDate] 와 [eventCount](만들어진 타임라인의 사건 수)가, 실패일 때만 [failureCode] 가 있다.
     */
    data class TimelineCreateResult(
        val result: AnalyticsCreateResult,
        val failureCode: AnalyticsFailureCode? = null,
        val recordDate: LocalDate? = null,
        val eventCount: Int? = null,
    ) : AnalyticsEvent

    /** 타임라인 조회가 성공해 화면에 보였다. */
    data class TimelineOpened(
        val timelineState: AnalyticsTimelineState,
        val recordDayRelation: AnalyticsRecordDayRelation,
        val recordDate: LocalDate,
    ) : AnalyticsEvent

    /** 완료한 지난 기록(오늘 이전 날짜)을 열었다. [TimelineOpened] 와 함께 나간다. */
    data class TimelinePastRecordOpened(
        val recordAgeBucket: AnalyticsRecordAgeBucket,
        val entryPoint: AnalyticsEntryPoint,
        val recordDate: LocalDate,
    ) : AnalyticsEvent

    /** 기록 완료 절차(감정 선택)를 시작했다. */
    data class TimelineCompletionStarted(
        val recordDayRelation: AnalyticsRecordDayRelation,
        val recordDate: LocalDate,
    ) : AnalyticsEvent

    /**
     * 서버에서 `DRAFT → SAVED` 가 확정됐다. record day 당 1회 — 여기까지 오면 Activation 이다.
     *
     * 완료 순간의 이벤트 요약(메모·수정·삭제·직접 추가 건수)을 함께 싣는다.
     */
    data class TimelineCompleted(
        val recordDayRelation: AnalyticsRecordDayRelation,
        val recordDate: LocalDate,
        val completionOutcome: AnalyticsCompletionOutcome,
        val eventSummary: AnalyticsTimelineEventSummary,
    ) : AnalyticsEvent

    /** 완료 저장이 실패해 사용자에게 알렸다. */
    data class TimelineCompletionFailed(
        val recordDayRelation: AnalyticsRecordDayRelation,
        val recordDate: LocalDate,
        val failureCode: AnalyticsFailureCode,
    ) : AnalyticsEvent

    /**
     * 사건 메모 저장이 서버에서 성공했다. 사건마다 모아 두었다가 기록을 완료하거나 화면을 나갈 때 한 번 보낸다.
     *
     * [memoLength] 는 마지막으로 저장한 메모의 글자 수다. 0 이면 메모를 지웠다.
     */
    data class TimelineMemoSaved(
        val target: AnalyticsTimelineEventTarget,
        val memoLength: Int,
    ) : AnalyticsEvent {
        companion object {
            /** 원문 대신 싣는 글자 수. 이모지처럼 두 칸을 쓰는 글자도 한 글자로 센다. */
            fun lengthOf(memo: String?): Int = memo?.let { it.codePointCount(0, it.length) } ?: 0
        }
    }

    /**
     * 사건 수정이 서버에서 성공했다. 바뀐 칸이 없으면 보내지 않는다.
     *
     * [eventStartAt] 은 수정한 뒤 사건의 시작 시각이다(서버와 같이 시간대 없는 벽시계 시각).
     */
    data class TimelineEventUpdated(
        val target: AnalyticsTimelineEventTarget,
        val eventStartAt: LocalDateTime,
        val changedFields: Set<AnalyticsEventField>,
    ) : AnalyticsEvent {
        init {
            require(changedFields.isNotEmpty()) { "바뀐 칸이 없는 수정은 보내지 않는다." }
        }

        val updateScope: AnalyticsUpdateScope get() = requireNotNull(AnalyticsUpdateScope.of(changedFields))

        val changedFieldCount: Int get() = changedFields.size
    }

    /** 사건 하나를 지웠다. 하루 기록 전체를 지운 것은 아니다. */
    data class TimelineEventDeleted(
        val target: AnalyticsTimelineEventTarget,
    ) : AnalyticsEvent

    /** 편집 화면에서 새 사건을 직접 추가했다. */
    data class TimelineEventCreated(
        val eventType: TimelineEventType,
        val photoCount: Int,
        val recordState: AnalyticsTimelineState,
        val recordDate: LocalDate,
    ) : AnalyticsEvent

    /**
     * 가입했다. 로그인 직후 서버가 온보딩을 마치지 않은 계정이라고 답했으면 새 계정으로 **추정**한다 —
     * 서버가 신규 여부를 따로 주지 않는다. 온보딩을 끝내지 않은 채 재설치한 기존 계정도 여기 섞인다.
     */
    data class SignUp(
        val method: SocialLoginProvider,
    ) : AnalyticsEvent

    /**
     * 온보딩의 장이 보였다. 회차([flowId])마다 장별로 한 번.
     *
     * [flowId] 는 온보딩 회차를 잇는 무작위 토큰이다 — 사람도 기기도 가리키지 않는다.
     */
    data class OnboardingStepViewed(
        val flowId: String,
        val version: AnalyticsOnboardingVersion,
        val step: AnalyticsOnboardingStep,
        val stepIndex: Int,
        val entryMode: AnalyticsOnboardingEntryMode,
        val eligibility: AnalyticsOnboardingEligibility,
    ) : AnalyticsEvent

    /** 온보딩의 장에서 행동을 골랐다. 회차마다 장별로 처음 고른 것 하나만. */
    data class OnboardingStepAction(
        val flowId: String,
        val version: AnalyticsOnboardingVersion,
        val step: AnalyticsOnboardingStep,
        val action: AnalyticsOnboardingAction,
    ) : AnalyticsEvent

    /**
     * 설치 유입 조회 결과가 확정됐다. 설치당 1회.
     *
     * 사용자 속성과 별개로 설치 시점의 원값·상태를 대조하는 기준이다. 캠페인 값은 결과가 캠페인을 실을 때만 있다.
     */
    data class InstallAttributionResolved(
        val attribution: InstallAttribution,
    ) : AnalyticsEvent

    /**
     * 업데이트 안내가 보였다. 강제는 프로세스당 1회, 권장은 다이얼로그가 보일 때마다.
     *
     * [targetVersionCode] 는 강제면 하한선, 권장이면 권장 버전이다.
     */
    data class UpdatePromptViewed(
        val promptType: AnalyticsUpdatePromptType,
        val installedVersionCode: Int,
        val targetVersionCode: Int,
    ) : AnalyticsEvent

    /** 업데이트 안내에서 행동을 골랐다. 누를 때마다. */
    data class UpdatePromptAction(
        val promptType: AnalyticsUpdatePromptType,
        val action: AnalyticsUpdatePromptAction,
        val installedVersionCode: Int,
        val targetVersionCode: Int,
    ) : AnalyticsEvent

    /**
     * 알림을 눌러 앱이 열렸다. 누른 한 번에 1회, 로그인 여부와 상관없이.
     *
     * [reminder] 는 로컬 리마인더일 때만 있다.
     */
    data class PushOpened(
        val pushType: AnalyticsPushType,
        val delivery: AnalyticsPushDelivery,
        val launchState: AnalyticsLaunchState,
        val reminder: AnalyticsReminderCopy? = null,
    ) : AnalyticsEvent

    /** 앱이 로컬 알림을 실제로 띄웠다. 서버 FCM 알림은 시스템이 띄워 앱이 알 수 없어 보내지 않는다. */
    data class PushShown(
        val pushType: AnalyticsPushType,
        val delivery: AnalyticsPushDelivery,
        val reminder: AnalyticsReminderCopy,
    ) : AnalyticsEvent

    /**
     * 사건 편집 화면이 내용을 불러와 보였다. 화면에 들어올 때마다 1회.
     *
     * [target] 은 고치러 연 사건이다. 새 사건이면 없다.
     */
    data class TimelineEventEditorOpened(
        val mode: AnalyticsEditorMode,
        val target: AnalyticsTimelineEventTarget?,
        val recordState: AnalyticsTimelineState,
        val recordDate: LocalDate,
    ) : AnalyticsEvent

    /**
     * 사건 편집 화면을 떠났다. 화면에 들어올 때마다 1회 — 나가는 방법이 확정된 시점이다.
     *
     * [stayMs] 는 화면이 보인 뒤 떠날 때까지 걸린 시간이다.
     */
    data class TimelineEventEditorClosed(
        val mode: AnalyticsEditorMode,
        val exitResult: AnalyticsEditorExitResult,
        val stayMs: Long,
        val target: AnalyticsTimelineEventTarget?,
        val recordDate: LocalDate,
    ) : AnalyticsEvent

    /** 크레딧 화면으로 보냈다. [remainingCredits] 는 그때 기억해 둔 잔액이고, 아직 모르면 없다. */
    data class CreditScreenOpened(
        val entryPoint: AnalyticsCreditEntryPoint,
        val remainingCredits: Int?,
    ) : AnalyticsEvent

    /** 충전 상품 줄을 눌렀다. 누를 때마다. [packageAmount] 는 그 상품의 크레딧 수다. */
    data class CreditPackageClicked(
        val packageAmount: Int,
        val billingState: AnalyticsBillingState,
    ) : AnalyticsEvent

    /**
     * 튜토리얼 첫 장이 보였다. 회차([flowId])당 1회.
     *
     * [flowId] 는 회차를 잇는 무작위 토큰이다 — 사람도 기기도 가리키지 않는다. 앱을 꺼서 끊긴 회차는 따로 보내지 않는다.
     * 이 이벤트가 있고 [TutorialComplete] · [TutorialSkip] 이 없는 회차로 센다. [stepCount] 는 이 회차가 짚을 장의 수다.
     */
    data class TutorialBegin(
        val flowId: String,
        val tutorial: AnalyticsTutorial,
        val entryPoint: AnalyticsTutorialEntryPoint,
        val stepCount: Int,
    ) : AnalyticsEvent {
        val entryMode: AnalyticsTutorialEntryMode
            get() = entryPoint.entryMode
    }

    /** 튜토리얼의 장이 보였다. 회차마다 장별로 한 번. */
    data class TutorialStepViewed(
        val flowId: String,
        val entryMode: AnalyticsTutorialEntryMode,
        val step: AnalyticsTutorialStep,
    ) : AnalyticsEvent

    /**
     * 홈 추천 날짜 장에서 행동을 골랐다. 고를 때마다.
     *
     * [pick] 은 추천한 날을 골랐을 때만 있다. [cardsViewed] 는 그때까지 앞에 와 본 카드 수다(넘겨 본 정도).
     */
    data class TutorialDateRecommendationAction(
        val flowId: String,
        val entryMode: AnalyticsTutorialEntryMode,
        val action: AnalyticsTutorialRecommendationAction,
        val recommendedCount: Int,
        val photoAccess: AnalyticsTutorialPhotoAccess,
        val pick: AnalyticsTutorialDatePick?,
        val cardsViewed: Int,
    ) : AnalyticsEvent {
        init {
            require((action == AnalyticsTutorialRecommendationAction.PICK_RECOMMENDED) == (pick != null)) {
                "추천한 날을 고른 행동에만 고른 내용이 있다"
            }
        }
    }

    /** 마지막 장에서 `완료` 를 눌렀다. [durationMs] 는 첫 장이 보인 뒤 끝날 때까지다. */
    data class TutorialComplete(
        val flowId: String,
        val tutorial: AnalyticsTutorial,
        val entryMode: AnalyticsTutorialEntryMode,
        val durationMs: Long,
    ) : AnalyticsEvent

    /**
     * 튜토리얼 도중 화면이 보이지 않게 됐다(앱을 내림 · 화면 끔 · 설정 앱으로 나감). [step] 은 마지막으로 보인 장이다.
     * 회차마다 장별로 한 번.
     *
     * 이탈이 아니다 — 돌아와 이어 할 수 있다. 같은 회차에 [TutorialComplete] · [TutorialSkip] 이 없는 것만 도중 이탈로 센다.
     */
    data class TutorialPaused(
        val flowId: String,
        val entryMode: AnalyticsTutorialEntryMode,
        val step: AnalyticsTutorialStep,
        val durationMs: Long,
    ) : AnalyticsEvent

    /** 설정 `사용 방법` 시트를 열었다. */
    data object UsageGuideOpened : AnalyticsEvent

    /** 설정 `사용 방법` 시트를 메뉴를 고르지 않고 닫았다. 고른 것은 [TutorialBegin] 의 진입 경로로 센다. */
    data object UsageGuideDismissed : AnalyticsEvent

    /** [step] 에서 건너뛰어 튜토리얼을 끝냈다. */
    data class TutorialSkip(
        val flowId: String,
        val entryMode: AnalyticsTutorialEntryMode,
        val step: AnalyticsTutorialStep,
        val via: AnalyticsTutorialExitVia,
        val durationMs: Long,
    ) : AnalyticsEvent
}
