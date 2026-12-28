package com.soma369.laimory.core.data.analytics

import com.soma369.laimory.core.domain.model.analytics.AnalyticsBillingState
import com.soma369.laimory.core.domain.model.analytics.AnalyticsCompletionOutcome
import com.soma369.laimory.core.domain.model.analytics.AnalyticsCreateResult
import com.soma369.laimory.core.domain.model.analytics.AnalyticsCreateStopReason
import com.soma369.laimory.core.domain.model.analytics.AnalyticsCreditEntryPoint
import com.soma369.laimory.core.domain.model.analytics.AnalyticsEditorExitResult
import com.soma369.laimory.core.domain.model.analytics.AnalyticsEditorMode
import com.soma369.laimory.core.domain.model.analytics.AnalyticsEntryPoint
import com.soma369.laimory.core.domain.model.analytics.AnalyticsEvent
import com.soma369.laimory.core.domain.model.analytics.AnalyticsEventField
import com.soma369.laimory.core.domain.model.analytics.AnalyticsFailureCode
import com.soma369.laimory.core.domain.model.analytics.AnalyticsItemCounts
import com.soma369.laimory.core.domain.model.analytics.AnalyticsLaunchState
import com.soma369.laimory.core.domain.model.analytics.AnalyticsOnboardingAction
import com.soma369.laimory.core.domain.model.analytics.AnalyticsOnboardingEligibility
import com.soma369.laimory.core.domain.model.analytics.AnalyticsOnboardingEntryMode
import com.soma369.laimory.core.domain.model.analytics.AnalyticsOnboardingStep
import com.soma369.laimory.core.domain.model.analytics.AnalyticsOnboardingVersion
import com.soma369.laimory.core.domain.model.analytics.AnalyticsPermissionState
import com.soma369.laimory.core.domain.model.analytics.AnalyticsPermissionType
import com.soma369.laimory.core.domain.model.analytics.AnalyticsPromptContext
import com.soma369.laimory.core.domain.model.analytics.AnalyticsPushDelivery
import com.soma369.laimory.core.domain.model.analytics.AnalyticsPushType
import com.soma369.laimory.core.domain.model.analytics.AnalyticsReadyTrigger
import com.soma369.laimory.core.domain.model.analytics.AnalyticsRecordAgeBucket
import com.soma369.laimory.core.domain.model.analytics.AnalyticsRecordDayRelation
import com.soma369.laimory.core.domain.model.analytics.AnalyticsReminderCopy
import com.soma369.laimory.core.domain.model.analytics.AnalyticsReminderKind
import com.soma369.laimory.core.domain.model.analytics.AnalyticsSourceGroup
import com.soma369.laimory.core.domain.model.analytics.AnalyticsTimelineEventSummary
import com.soma369.laimory.core.domain.model.analytics.AnalyticsTimelineEventTarget
import com.soma369.laimory.core.domain.model.analytics.AnalyticsTimelineState
import com.soma369.laimory.core.domain.model.analytics.AnalyticsTutorial
import com.soma369.laimory.core.domain.model.analytics.AnalyticsTutorialDatePick
import com.soma369.laimory.core.domain.model.analytics.AnalyticsTutorialEntryMode
import com.soma369.laimory.core.domain.model.analytics.AnalyticsTutorialEntryPoint
import com.soma369.laimory.core.domain.model.analytics.AnalyticsTutorialExitVia
import com.soma369.laimory.core.domain.model.analytics.AnalyticsTutorialPhotoAccess
import com.soma369.laimory.core.domain.model.analytics.AnalyticsTutorialPickMethod
import com.soma369.laimory.core.domain.model.analytics.AnalyticsTutorialRecommendationAction
import com.soma369.laimory.core.domain.model.analytics.AnalyticsTutorialStep
import com.soma369.laimory.core.domain.model.analytics.AnalyticsUpdatePromptAction
import com.soma369.laimory.core.domain.model.analytics.AnalyticsUpdatePromptType
import com.soma369.laimory.core.domain.model.analytics.AnalyticsUpdateScope
import com.soma369.laimory.core.domain.model.analytics.InstallAttribution
import com.soma369.laimory.core.domain.model.analytics.InstallCampaign
import com.soma369.laimory.core.domain.model.analytics.InstallReferrerStatus
import com.soma369.laimory.core.domain.model.auth.SocialLoginProvider
import com.soma369.laimory.core.domain.model.collection.ItemType
import com.soma369.laimory.core.domain.model.timeline.TimelineEventType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * 전송 이름과 값을 고정한다.
 *
 * 대시보드 정의가 이 문자열에 묶여 있어, 코드에서 상수 이름을 바꾸거나 새 값을 더할 때 전송 값이
 * 조용히 따라 바뀌면 지난 데이터와 끊긴다. 값을 바꾸려면 이 테스트를 함께 고쳐야 하고, 그때
 * 지난 데이터와의 단절을 의식하게 된다.
 *
 * enum 값 테스트는 먼저 `entries` 와 기대 맵의 키를 대조한다 — 값을 추가하고 매퍼만 채우면 여기서 걸린다.
 */
class AnalyticsEventMapperTest {
    private val today = AnalyticsRecordDayRelation.TODAY
    private val date = LocalDate.parse("2026-09-21")
    private val startAt = LocalDateTime.parse("2026-09-21T08:30:00")
    private val target =
        AnalyticsTimelineEventTarget(
            timelineEventId = 42L,
            eventType = TimelineEventType.MEAL,
            photoCount = 3,
            recordState = AnalyticsTimelineState.SAVED,
            recordDate = date,
        )

    /** 칸마다 값을 달리 둬 서로 바뀌어 실려도 드러나게 한다. */
    private val eventSummary =
        AnalyticsTimelineEventSummary(
            aiEventCount = 8,
            aiMemoEventCount = 3,
            aiEditedEventCount = 2,
            aiDeletedEventCount = 1,
            manualEventCount = 4,
            manualMemoEventCount = 5,
        )

    @Test
    fun `이벤트마다 이름과 속성 이름을 고정한다`() {
        val expected =
            listOf(
                Expectation(
                    AnalyticsEvent.PermissionRequestStarted(AnalyticsPermissionType.PHOTO, AnalyticsPromptContext.HOME),
                    "permission_request_start",
                    setOf("permission_type", "prompt_context"),
                ),
                Expectation(
                    permissionResult(),
                    "permission_result",
                    setOf("permission_type", "permission_state", "prompt_context"),
                ),
                Expectation(
                    AnalyticsEvent.DataCollectionReady(AnalyticsReadyTrigger.STORED_ITEM),
                    "data_collection_ready",
                    setOf("ready_trigger"),
                ),
                Expectation(
                    AnalyticsEvent.TimelineCreateStarted(today, date),
                    "timeline_create_started",
                    setOf("record_day_relation"),
                    setOf("record_date"),
                ),
                Expectation(
                    AnalyticsEvent.TimelineCreateStarted(today, date, tutorialFlowId = TUTORIAL_FLOW_ID),
                    "timeline_create_started",
                    setOf("record_day_relation", "tutorial_flow_id"),
                    setOf("record_date"),
                ),
                Expectation(
                    AnalyticsEvent.TimelineCreateStopped(AnalyticsCreateStopReason.NO_DATA, today, date),
                    "timeline_create_stopped",
                    setOf("reason", "record_day_relation"),
                    setOf("record_date"),
                ),
                Expectation(
                    AnalyticsEvent.TimelineEventReviewStarted(today, date, initialItemCount = 5),
                    "timeline_event_review_started",
                    setOf("record_day_relation"),
                    setOf("initial_event_item_count", "record_date"),
                ),
                Expectation(
                    reviewCompleted(),
                    "timeline_event_review_completed",
                    setOf("record_day_relation"),
                    setOf("initial_event_item_count", "final_event_item_count", "net_removed_item_count", "record_date") +
                        listOf("photo", "calendar", "location", "health", "notification").flatMap { group ->
                            listOf("initial_${group}_item_count", "final_${group}_item_count")
                        },
                ),
                Expectation(
                    AnalyticsEvent.TimelineCreateRequested(today, date, itemCount = 4),
                    "timeline_create_requested",
                    setOf("record_day_relation"),
                    setOf("event_item_count", "record_date"),
                ),
                Expectation(
                    AnalyticsEvent.TimelineCreateRequestFailed(today, date, AnalyticsFailureCode.NETWORK),
                    "timeline_create_request_failed",
                    setOf("record_day_relation", "failure_code"),
                    setOf("record_date"),
                ),
                Expectation(
                    AnalyticsEvent.TimelineCreateResult(AnalyticsCreateResult.FAILURE, AnalyticsFailureCode.SERVER),
                    "timeline_create_result",
                    setOf("result", "failure_code"),
                ),
                Expectation(
                    AnalyticsEvent.TimelineCreateResult(AnalyticsCreateResult.SUCCESS, recordDate = date, eventCount = 6),
                    "timeline_create_result",
                    setOf("result"),
                    setOf("record_date", "event_cnt"),
                ),
                Expectation(
                    AnalyticsEvent.TimelineOpened(AnalyticsTimelineState.DRAFT, today, date),
                    "timeline_opened",
                    setOf("timeline_state", "record_day_relation"),
                    setOf("record_date"),
                ),
                Expectation(
                    AnalyticsEvent.TimelinePastRecordOpened(AnalyticsRecordAgeBucket.D7_29, AnalyticsEntryPoint.CALENDAR, date),
                    "timeline_past_record_opened",
                    setOf("record_age_bucket", "entry_point"),
                    setOf("record_date"),
                ),
                Expectation(
                    AnalyticsEvent.TimelineCompletionStarted(today, date),
                    "timeline_completion_started",
                    setOf("record_day_relation"),
                    setOf("record_date"),
                ),
                Expectation(
                    AnalyticsEvent.TimelineCompleted(today, date, AnalyticsCompletionOutcome.TRANSITIONED, eventSummary),
                    "timeline_completed",
                    setOf("record_day_relation", "completion_outcome"),
                    setOf(
                        "record_date",
                        "ai_event_count",
                        "ai_memo_event_count",
                        "ai_edited_event_count",
                        "ai_deleted_event_count",
                        "manual_event_count",
                        "manual_memo_event_count",
                    ),
                ),
                Expectation(
                    AnalyticsEvent.TimelineCompletionFailed(today, date, AnalyticsFailureCode.UNKNOWN),
                    "timeline_completion_fail",
                    setOf("record_day_relation", "failure_code"),
                    setOf("record_date"),
                ),
                Expectation(
                    AnalyticsEvent.TimelineMemoSaved(target, memoLength = 12),
                    "timeline_memo_saved",
                    setOf("event_type", "record_state"),
                    setOf("event_id", "photo_cnt", "record_date", "memo_length"),
                ),
                Expectation(
                    AnalyticsEvent.TimelineEventUpdated(target, startAt, setOf(AnalyticsEventField.TITLE)),
                    "timeline_event_updated",
                    setOf("event_type", "record_state", "update_scope"),
                    setOf("event_id", "photo_cnt", "record_date", "event_start_at", "changed_field_count"),
                ),
                Expectation(
                    AnalyticsEvent.TimelineEventDeleted(target),
                    "timeline_event_deleted",
                    setOf("event_type", "record_state"),
                    setOf("event_id", "photo_cnt", "record_date"),
                ),
                Expectation(
                    AnalyticsEvent.SignUp(SocialLoginProvider.GOOGLE),
                    "sign_up",
                    setOf("method"),
                ),
                Expectation(
                    stepViewed(),
                    "onboarding_step_viewed",
                    setOf("flow_id", "onboarding_version", "step_id", "entry_mode", "eligibility"),
                    setOf("step_index"),
                ),
                Expectation(
                    stepAction(),
                    "onboarding_step_action",
                    setOf("flow_id", "onboarding_version", "step_id", "action"),
                ),
                Expectation(
                    AnalyticsEvent.TimelineEventCreated(TimelineEventType.MEAL, photoCount = 1, AnalyticsTimelineState.DRAFT, date),
                    "timeline_event_created",
                    setOf("event_type", "record_state"),
                    setOf("photo_cnt", "record_date"),
                ),
                Expectation(
                    AnalyticsEvent.InstallAttributionResolved(fullAttribution),
                    "install_attribution_resolved",
                    setOf(
                        "attribution_method",
                        "referrer_status",
                        "utm_source",
                        "utm_medium",
                        "utm_campaign",
                        "utm_content",
                        "utm_id",
                    ),
                ),
                Expectation(
                    AnalyticsEvent.UpdatePromptViewed(AnalyticsUpdatePromptType.FORCED, installedVersionCode = 8, targetVersionCode = 9),
                    "update_prompt_viewed",
                    setOf("prompt_type"),
                    setOf("installed_version_code", "target_version_code"),
                ),
                Expectation(
                    updatePromptAction(),
                    "update_prompt_action",
                    setOf("prompt_type", "action"),
                    setOf("installed_version_code", "target_version_code"),
                ),
                Expectation(
                    pushOpened(),
                    "push_opened",
                    setOf("push_type", "delivery", "launch_state"),
                ),
                Expectation(
                    pushOpened(AnalyticsPushType.DAILY_REMINDER, AnalyticsPushDelivery.LOCAL, reminder = generalReminder),
                    "push_opened",
                    setOf("push_type", "delivery", "launch_state", "reminder_kind", "reminder_title"),
                ),
                Expectation(
                    AnalyticsEvent.PushShown(AnalyticsPushType.DAILY_REMINDER, AnalyticsPushDelivery.LOCAL, generalReminder),
                    "push_shown",
                    setOf("push_type", "delivery", "reminder_kind", "reminder_title"),
                ),
                Expectation(
                    editorOpened(),
                    "timeline_event_editor_opened",
                    setOf("editor_mode", "event_type", "record_state"),
                    setOf("event_id", "record_date"),
                ),
                Expectation(
                    editorOpened(AnalyticsEditorMode.CREATE, target = null),
                    "timeline_event_editor_opened",
                    setOf("editor_mode", "record_state"),
                    setOf("record_date"),
                ),
                Expectation(
                    editorClosed(),
                    "timeline_event_editor_closed",
                    setOf("editor_mode", "exit_result"),
                    setOf("stay_ms", "event_id", "record_date"),
                ),
                Expectation(
                    editorClosed(AnalyticsEditorMode.CREATE, target = null),
                    "timeline_event_editor_closed",
                    setOf("editor_mode", "exit_result"),
                    setOf("stay_ms", "record_date"),
                ),
                Expectation(
                    AnalyticsEvent.CreditScreenOpened(AnalyticsCreditEntryPoint.SETTINGS, remainingCredits = 3),
                    "credit_screen_opened",
                    setOf("entry_point"),
                    setOf("remaining_credits"),
                ),
                Expectation(
                    AnalyticsEvent.CreditScreenOpened(AnalyticsCreditEntryPoint.DRAFT_LOADING_CHARGE, remainingCredits = null),
                    "credit_screen_opened",
                    setOf("entry_point"),
                ),
                Expectation(
                    AnalyticsEvent.CreditPackageClicked(packageAmount = 10, AnalyticsBillingState.COMING_SOON),
                    "credit_package_clicked",
                    setOf("billing_state"),
                    setOf("package_amount"),
                ),
                Expectation(
                    AnalyticsEvent.TutorialBegin(TUTORIAL_FLOW_ID, AnalyticsTutorial.HOME, AnalyticsTutorialEntryPoint.AUTO, 7),
                    "tutorial_begin",
                    setOf("tutorial_flow_id", "tutorial", "entry_mode", "entry_point"),
                    setOf("step_count"),
                ),
                Expectation(
                    tutorialStepViewed(),
                    "tutorial_step_viewed",
                    setOf("tutorial_flow_id", "tutorial", "entry_mode", "step"),
                    setOf("step_index"),
                ),
                Expectation(
                    recommendationAction(),
                    "tutorial_date_recommendation_action",
                    setOf("tutorial_flow_id", "tutorial", "entry_mode", "action", "photo_access", "pick_method"),
                    setOf("recommended_count", "cards_viewed", "picked_rank"),
                ),
                Expectation(
                    recommendationAction(AnalyticsTutorialRecommendationAction.SKIP, pick = null),
                    "tutorial_date_recommendation_action",
                    setOf("tutorial_flow_id", "tutorial", "entry_mode", "action", "photo_access"),
                    setOf("recommended_count", "cards_viewed"),
                ),
                Expectation(
                    AnalyticsEvent.TutorialComplete(
                        TUTORIAL_FLOW_ID,
                        AnalyticsTutorial.TIMELINE,
                        AnalyticsTutorialEntryMode.REPLAY,
                        12_000L,
                    ),
                    "tutorial_complete",
                    setOf("tutorial_flow_id", "tutorial", "entry_mode"),
                    setOf("duration_ms"),
                ),
                Expectation(
                    AnalyticsEvent.TutorialPaused(
                        TUTORIAL_FLOW_ID,
                        AnalyticsTutorialEntryMode.FIRST_RUN,
                        AnalyticsTutorialStep.HOME_PHOTO,
                        3_000L,
                    ),
                    "tutorial_paused",
                    setOf("tutorial_flow_id", "tutorial", "entry_mode", "step"),
                    setOf("step_index", "duration_ms"),
                ),
                Expectation(AnalyticsEvent.UsageGuideOpened, "usage_guide_opened", emptySet()),
                Expectation(AnalyticsEvent.UsageGuideDismissed, "usage_guide_dismissed", emptySet()),
                Expectation(
                    tutorialSkip(),
                    "tutorial_skip",
                    setOf("tutorial_flow_id", "tutorial", "entry_mode", "step", "via"),
                    setOf("step_index", "duration_ms"),
                ),
            )

        expected.forEach { expectation ->
            val payload = expectation.event.toPayload()
            assertEquals(expectation.name, payload.name)
            assertEquals(expectation.name, expectation.strings, payload.strings.keys)
            assertEquals(expectation.name, expectation.counts + "schema_version", payload.counts.keys)
            assertEquals(1L, payload.counts["schema_version"])
        }
    }

    @Test
    fun `성공한 생성 결과에는 실패 코드 대신 기록 날짜와 사건 수를 싣는다`() {
        val payload =
            AnalyticsEvent.TimelineCreateResult(AnalyticsCreateResult.SUCCESS, recordDate = date, eventCount = 6).toPayload()

        assertEquals("success", payload.strings["result"])
        assertFalse(payload.strings.containsKey("failure_code"))
        assertEquals(6L, payload.counts["event_cnt"])
    }

    @Test
    fun `기록 날짜는 서울 기준 그날 00시의 UTC epoch ms 로 싣는다`() {
        // 2026-09-21 00:00 (UTC+9) = 2026-09-20T15:00:00Z
        val payload = AnalyticsEvent.TimelineCreateStarted(today, date).toPayload()

        assertEquals(1_789_916_400_000L, payload.counts["record_date"])
    }

    @Test
    fun `만들기 확정에 합계·뺀 수·묶음별 건수를 싣는다`() {
        val payload = reviewCompleted().toPayload()

        assertEquals(7L, payload.counts["initial_event_item_count"])
        assertEquals(5L, payload.counts["final_event_item_count"])
        assertEquals(2L, payload.counts["net_removed_item_count"])
        // 머문 곳과 이동은 위치 하나로 센다.
        assertEquals(3L, payload.counts["initial_location_item_count"])
        assertEquals(2L, payload.counts["final_calendar_item_count"])
        // 없는 묶음도 0 으로 싣는다.
        assertEquals(0L, payload.counts["initial_health_item_count"])
    }

    @Test
    fun `완료에 이벤트 요약 건수를 칸마다 싣는다`() {
        val counts = AnalyticsEvent.TimelineCompleted(today, date, AnalyticsCompletionOutcome.TRANSITIONED, eventSummary).toPayload().counts

        assertEquals(8L, counts["ai_event_count"])
        assertEquals(3L, counts["ai_memo_event_count"])
        assertEquals(2L, counts["ai_edited_event_count"])
        assertEquals(1L, counts["ai_deleted_event_count"])
        assertEquals(4L, counts["manual_event_count"])
        assertEquals(5L, counts["manual_memo_event_count"])
    }

    @Test
    fun `묶음 전송값을 고정한다`() {
        val expected =
            mapOf(
                AnalyticsSourceGroup.PHOTO to "photo",
                AnalyticsSourceGroup.CALENDAR to "calendar",
                AnalyticsSourceGroup.LOCATION to "location",
                AnalyticsSourceGroup.HEALTH to "health",
                AnalyticsSourceGroup.NOTIFICATION to "notification",
            )

        assertEquals(AnalyticsSourceGroup.entries.toSet(), expected.keys)
        val counts = reviewCompleted().toPayload().counts
        expected.values.forEach { wireValue ->
            assertTrue(counts.containsKey("initial_${wireValue}_item_count"))
            assertTrue(counts.containsKey("final_${wireValue}_item_count"))
        }
    }

    @Test
    fun `권한 종류 전송값을 고정한다`() =
        assertWireValues(
            mapOf(
                AnalyticsPermissionType.PHOTO to "photo",
                AnalyticsPermissionType.CALENDAR to "calendar",
                AnalyticsPermissionType.LOCATION_FOREGROUND to "location_foreground",
                AnalyticsPermissionType.LOCATION_BACKGROUND to "location_background",
                AnalyticsPermissionType.HEALTH_CONNECT to "health_connect",
                AnalyticsPermissionType.PUSH_NOTIFICATION to "push_notification",
                AnalyticsPermissionType.NOTIFICATION_LISTENER to "notification_listener",
                AnalyticsPermissionType.ACTIVITY_RECOGNITION to "activity_recognition",
            ),
            AnalyticsPermissionType.entries,
            "permission_type",
        ) { permissionResult(permission = it) }

    @Test
    fun `권한 상태 전송값을 고정한다`() =
        assertWireValues(
            mapOf(
                AnalyticsPermissionState.GRANTED to "granted",
                AnalyticsPermissionState.PARTIAL to "partial",
                AnalyticsPermissionState.DENIED to "denied",
                AnalyticsPermissionState.SETTINGS_REQUIRED to "settings_required",
                AnalyticsPermissionState.UNAVAILABLE to "unavailable",
            ),
            AnalyticsPermissionState.entries,
            "permission_state",
        ) { permissionResult(state = it) }

    @Test
    fun `권한을 요청한 자리 전송값을 고정한다`() =
        assertWireValues(
            mapOf(
                AnalyticsPromptContext.APP_START to "app_start",
                AnalyticsPromptContext.HOME to "home",
                AnalyticsPromptContext.COLLECTION_LAB to "collection_lab",
                AnalyticsPromptContext.SETTINGS to "settings",
            ),
            AnalyticsPromptContext.entries,
            "prompt_context",
        ) { permissionResult(promptContext = it) }

    @Test
    fun `준비 계기 전송값을 고정한다`() =
        assertWireValues(
            mapOf(
                AnalyticsReadyTrigger.STORED_ITEM to "stored_item",
                AnalyticsReadyTrigger.PHOTO_PERMISSION to "photo_permission",
                AnalyticsReadyTrigger.CALENDAR_PERMISSION to "calendar_permission",
            ),
            AnalyticsReadyTrigger.entries,
            "ready_trigger",
        ) { AnalyticsEvent.DataCollectionReady(it) }

    @Test
    fun `오늘과의 관계 전송값을 고정한다`() =
        assertWireValues(
            mapOf(
                AnalyticsRecordDayRelation.TODAY to "today",
                AnalyticsRecordDayRelation.YESTERDAY to "yesterday",
                AnalyticsRecordDayRelation.OLDER to "older",
                AnalyticsRecordDayRelation.FUTURE to "future",
            ),
            AnalyticsRecordDayRelation.entries,
            "record_day_relation",
        ) { AnalyticsEvent.TimelineCreateStarted(it, date) }

    @Test
    fun `중단 이유 전송값을 고정한다`() =
        assertWireValues(
            mapOf(
                AnalyticsCreateStopReason.NO_DATA to "no_data",
                AnalyticsCreateStopReason.ALL_EXCLUDED to "all_excluded",
                AnalyticsCreateStopReason.INSUFFICIENT_DATA to "insufficient_data",
                AnalyticsCreateStopReason.CANCELLED to "cancelled",
            ),
            AnalyticsCreateStopReason.entries,
            "reason",
        ) { AnalyticsEvent.TimelineCreateStopped(it, today, date) }

    @Test
    fun `실패 코드 전송값을 고정한다`() =
        assertWireValues(
            mapOf(
                AnalyticsFailureCode.NETWORK to "network",
                AnalyticsFailureCode.TIMEOUT to "timeout",
                AnalyticsFailureCode.AUTH to "auth",
                AnalyticsFailureCode.INSUFFICIENT_EVENT to "insufficient_event",
                AnalyticsFailureCode.INVALID_INPUT to "invalid_input",
                AnalyticsFailureCode.SERVER to "server",
                AnalyticsFailureCode.RESULT_UNAVAILABLE to "result_unavailable",
                AnalyticsFailureCode.UNKNOWN to "unknown",
            ),
            AnalyticsFailureCode.entries,
            "failure_code",
        ) { AnalyticsEvent.TimelineCompletionFailed(today, date, it) }

    @Test
    fun `생성 결과 전송값을 고정한다`() =
        assertWireValues(
            mapOf(
                AnalyticsCreateResult.SUCCESS to "success",
                AnalyticsCreateResult.FAILURE to "failure",
            ),
            AnalyticsCreateResult.entries,
            "result",
        ) { AnalyticsEvent.TimelineCreateResult(it) }

    @Test
    fun `타임라인 상태 전송값을 고정한다`() =
        assertWireValues(
            mapOf(
                AnalyticsTimelineState.DRAFT to "draft",
                AnalyticsTimelineState.SAVED to "saved",
            ),
            AnalyticsTimelineState.entries,
            "timeline_state",
        ) { AnalyticsEvent.TimelineOpened(it, today, date) }

    @Test
    fun `설치 유입 확정에는 귀속 방식과 있는 캠페인 값만 싣는다`() {
        val parsed = AnalyticsEvent.InstallAttributionResolved(fullAttribution).toPayload()
        assertEquals("play_install_referrer", parsed.strings["attribution_method"])
        assertEquals("meta", parsed.strings["utm_source"])
        assertEquals("paid", parsed.strings["utm_medium"])
        assertEquals("sleep_hook_20260924", parsed.strings["utm_campaign"])
        assertEquals("video_a", parsed.strings["utm_content"])
        assertEquals("120212345", parsed.strings["utm_id"])

        val noCampaign =
            AnalyticsEvent.InstallAttributionResolved(InstallAttribution(InstallReferrerStatus.NO_CAMPAIGN)).toPayload()
        assertEquals(setOf("attribution_method", "referrer_status"), noCampaign.strings.keys)
    }

    @Test
    fun `설치 유입 상태 전송값을 고정한다`() =
        assertWireValues(
            mapOf(
                InstallReferrerStatus.PARSED to "parsed",
                InstallReferrerStatus.PROVIDER to "provider",
                InstallReferrerStatus.NO_CAMPAIGN to "no_campaign",
                InstallReferrerStatus.INVALID to "invalid",
                InstallReferrerStatus.UNAVAILABLE to "unavailable",
            ),
            InstallReferrerStatus.entries,
            "referrer_status",
        ) { status ->
            AnalyticsEvent.InstallAttributionResolved(
                InstallAttribution(status, campaign = InstallCampaign(source = "meta").takeIf { status.carriesCampaign }),
            )
        }

    @Test
    fun `완료 방식 전송값을 고정한다`() =
        assertWireValues(
            mapOf(
                AnalyticsCompletionOutcome.TRANSITIONED to "transitioned",
                AnalyticsCompletionOutcome.RECOVERED to "recovered",
            ),
            AnalyticsCompletionOutcome.entries,
            "completion_outcome",
        ) { AnalyticsEvent.TimelineCompleted(today, date, it, eventSummary) }

    @Test
    fun `진입 경로 전송값을 고정한다`() =
        assertWireValues(
            mapOf(
                AnalyticsEntryPoint.PAST_RECORDS to "past_records",
                AnalyticsEntryPoint.CALENDAR to "calendar",
                AnalyticsEntryPoint.HOME to "home",
                AnalyticsEntryPoint.DRAFT_COMPLETE to "draft_complete",
                AnalyticsEntryPoint.DAILY_REMINDER to "daily_reminder",
                AnalyticsEntryPoint.UNKNOWN to "unknown",
            ),
            AnalyticsEntryPoint.entries,
            "entry_point",
        ) { AnalyticsEvent.TimelinePastRecordOpened(AnalyticsRecordAgeBucket.D1, it, date) }

    @Test
    fun `지난 기록 경과 구간 전송값을 고정한다`() =
        assertWireValues(
            mapOf(
                AnalyticsRecordAgeBucket.D1 to "d1",
                AnalyticsRecordAgeBucket.D2_6 to "d2_6",
                AnalyticsRecordAgeBucket.D7_29 to "d7_29",
                AnalyticsRecordAgeBucket.D30_PLUS to "d30_plus",
            ),
            AnalyticsRecordAgeBucket.entries,
            "record_age_bucket",
        ) { AnalyticsEvent.TimelinePastRecordOpened(it, AnalyticsEntryPoint.UNKNOWN, date) }

    @Test
    fun `편집 이벤트에 사건 값을 싣는다`() {
        val payload =
            AnalyticsEvent
                .TimelineEventUpdated(
                    target,
                    startAt,
                    setOf(AnalyticsEventField.TITLE, AnalyticsEventField.SUBTITLE, AnalyticsEventField.START_AT),
                ).toPayload()

        assertEquals(42L, payload.counts["event_id"])
        assertEquals(3L, payload.counts["photo_cnt"])
        assertEquals("meal", payload.strings["event_type"])
        assertEquals("saved", payload.strings["record_state"])
        assertEquals("combined", payload.strings["update_scope"])
        assertEquals(3L, payload.counts["changed_field_count"])
        // 2026-09-21 08:30 (UTC+9) = 2026-09-20T23:30:00Z
        assertEquals(1_789_947_000_000L, payload.counts["event_start_at"])
    }

    @Test
    fun `사건 종류 전송값을 고정한다`() =
        assertWireValues(
            mapOf(
                TimelineEventType.WAKE_UP to "wake_up",
                TimelineEventType.SLEEP to "sleep",
                TimelineEventType.MOVEMENT to "movement",
                TimelineEventType.CALENDAR_EVENT to "calendar_event",
                TimelineEventType.MEAL to "meal",
                TimelineEventType.PHOTO_MOMENT to "photo_moment",
                TimelineEventType.MEETING to "meeting",
                TimelineEventType.CLASS to "class",
                TimelineEventType.WORK to "work",
                TimelineEventType.EXERCISE to "exercise",
                TimelineEventType.SOCIAL to "social",
                TimelineEventType.REST to "rest",
                TimelineEventType.STAY to "stay",
                TimelineEventType.SHOPPING to "shopping",
                TimelineEventType.CULTURE to "culture",
                TimelineEventType.ERRAND to "errand",
                TimelineEventType.UNKNOWN to "unknown",
            ),
            TimelineEventType.entries,
            "event_type",
        ) { AnalyticsEvent.TimelineEventDeleted(target.copy(eventType = it)) }

    @Test
    fun `수정 범위 전송값을 고정한다`() =
        assertWireValues(
            mapOf(
                AnalyticsUpdateScope.CONTENT to "content",
                AnalyticsUpdateScope.TIME to "time",
                AnalyticsUpdateScope.PHOTO to "photo",
                AnalyticsUpdateScope.MEMO to "memo",
                AnalyticsUpdateScope.COMBINED to "combined",
            ),
            AnalyticsUpdateScope.entries,
            "update_scope",
        ) { scope ->
            val fields =
                when (scope) {
                    AnalyticsUpdateScope.CONTENT -> setOf(AnalyticsEventField.TITLE)
                    AnalyticsUpdateScope.TIME -> setOf(AnalyticsEventField.START_AT)
                    AnalyticsUpdateScope.PHOTO -> setOf(AnalyticsEventField.PHOTO)
                    AnalyticsUpdateScope.MEMO -> setOf(AnalyticsEventField.MEMO)
                    AnalyticsUpdateScope.COMBINED -> setOf(AnalyticsEventField.TITLE, AnalyticsEventField.MEMO)
                }
            AnalyticsEvent.TimelineEventUpdated(target, startAt, fields)
        }

    @Test
    fun `가입 방법 전송값을 고정한다`() =
        assertWireValues(
            mapOf(
                SocialLoginProvider.GOOGLE to "google",
                SocialLoginProvider.KAKAO to "kakao",
            ),
            SocialLoginProvider.entries,
            "method",
        ) { AnalyticsEvent.SignUp(it) }

    @Test
    fun `온보딩 판과 회차 토큰을 그대로 싣는다`() {
        val payload = stepViewed().toPayload()

        assertEquals("ob_7f9c2a", payload.strings["flow_id"])
        assertEquals("v1", payload.strings["onboarding_version"])
        assertEquals(1L, payload.counts["step_index"])
    }

    @Test
    fun `온보딩 장 전송값을 고정한다`() =
        assertWireValues(
            mapOf(
                AnalyticsOnboardingStep.INTRO to "intro",
                AnalyticsOnboardingStep.PHOTO to "photo",
                AnalyticsOnboardingStep.CALENDAR to "calendar",
                AnalyticsOnboardingStep.LOCATION to "location",
                AnalyticsOnboardingStep.NOTIFICATION to "notification",
                AnalyticsOnboardingStep.APP_NOTIFICATION to "app_notification",
                AnalyticsOnboardingStep.DONE to "done",
            ),
            AnalyticsOnboardingStep.entries,
            "step_id",
        ) { stepAction(step = it) }

    @Test
    fun `온보딩 표시 방식 전송값을 고정한다`() =
        assertWireValues(
            mapOf(
                AnalyticsOnboardingEntryMode.INITIAL to "initial",
                AnalyticsOnboardingEntryMode.RESUME to "resume",
                AnalyticsOnboardingEntryMode.NAVIGATION to "navigation",
            ),
            AnalyticsOnboardingEntryMode.entries,
            "entry_mode",
        ) { stepViewed(entryMode = it) }

    @Test
    fun `온보딩 권한 상태 전송값을 고정한다`() =
        assertWireValues(
            mapOf(
                AnalyticsOnboardingEligibility.NEEDS_REQUEST to "needs_request",
                AnalyticsOnboardingEligibility.ALREADY_USABLE to "already_usable",
                AnalyticsOnboardingEligibility.SETTINGS_ONLY to "settings_only",
                AnalyticsOnboardingEligibility.NOT_SUPPORTED to "not_supported",
                AnalyticsOnboardingEligibility.NOT_APPLICABLE to "not_applicable",
                AnalyticsOnboardingEligibility.UNKNOWN to "unknown",
            ),
            AnalyticsOnboardingEligibility.entries,
            "eligibility",
        ) { stepViewed(eligibility = it) }

    @Test
    fun `온보딩 행동 전송값을 고정한다`() =
        assertWireValues(
            mapOf(
                AnalyticsOnboardingAction.SKIP to "skip",
                AnalyticsOnboardingAction.NEXT to "next",
                AnalyticsOnboardingAction.BACK to "back",
                AnalyticsOnboardingAction.FINISH to "finish",
            ),
            AnalyticsOnboardingAction.entries,
            "action",
        ) { stepAction(action = it) }

    @Test
    fun `업데이트 안내에 설치 버전과 대상 버전을 versionCode 로 싣는다`() {
        val payload = updatePromptAction().toPayload()

        assertEquals(8L, payload.counts["installed_version_code"])
        assertEquals(9L, payload.counts["target_version_code"])
    }

    @Test
    fun `업데이트 안내 종류 전송값을 고정한다`() =
        assertWireValues(
            mapOf(
                AnalyticsUpdatePromptType.FORCED to "forced",
                AnalyticsUpdatePromptType.RECOMMENDED to "recommended",
            ),
            AnalyticsUpdatePromptType.entries,
            "prompt_type",
        ) { updatePromptAction(promptType = it) }

    @Test
    fun `업데이트 안내 행동 전송값을 고정한다`() =
        assertWireValues(
            mapOf(
                AnalyticsUpdatePromptAction.UPDATE to "update",
                AnalyticsUpdatePromptAction.LATER to "later",
                AnalyticsUpdatePromptAction.DISMISS to "dismiss",
            ),
            AnalyticsUpdatePromptAction.entries,
            "action",
        ) { updatePromptAction(action = it) }

    @Test
    fun `로컬 리마인더 열람에는 문구 종류와 알림 제목을 그대로 싣는다`() {
        val payload =
            pushOpened(AnalyticsPushType.DAILY_REMINDER, AnalyticsPushDelivery.LOCAL, reminder = generalReminder).toPayload()

        assertEquals("general", payload.strings["reminder_kind"])
        assertEquals("오늘 하루 어때나요?", payload.strings["reminder_title"])
    }

    @Test
    fun `알림 종류 전송값을 고정한다`() =
        assertWireValues(
            mapOf(
                AnalyticsPushType.TIMELINE_COMPLETION_SUCCESS to "timeline_completion_success",
                AnalyticsPushType.TIMELINE_COMPLETION_FAILED to "timeline_completion_failed",
                AnalyticsPushType.DAILY_REMINDER to "daily_reminder",
                AnalyticsPushType.UNKNOWN to "unknown",
            ),
            AnalyticsPushType.entries,
            "push_type",
        ) { pushOpened(pushType = it) }

    @Test
    fun `알림을 띄운 주체 전송값을 고정한다`() =
        assertWireValues(
            mapOf(
                AnalyticsPushDelivery.FCM to "fcm",
                AnalyticsPushDelivery.LOCAL to "local",
            ),
            AnalyticsPushDelivery.entries,
            "delivery",
        ) { pushOpened(delivery = it) }

    @Test
    fun `앱이 열린 방식 전송값을 고정한다`() =
        assertWireValues(
            mapOf(
                AnalyticsLaunchState.COLD to "cold",
                AnalyticsLaunchState.WARM to "warm",
            ),
            AnalyticsLaunchState.entries,
            "launch_state",
        ) { pushOpened(launchState = it) }

    @Test
    fun `리마인더 문구 종류 전송값을 고정한다`() =
        assertWireValues(
            mapOf(
                AnalyticsReminderKind.GENERAL to "general",
                AnalyticsReminderKind.COMPLETED to "completed",
            ),
            AnalyticsReminderKind.entries,
            "reminder_kind",
        ) { AnalyticsEvent.PushShown(AnalyticsPushType.DAILY_REMINDER, AnalyticsPushDelivery.LOCAL, AnalyticsReminderCopy(it, "제목")) }

    @Test
    fun `편집 화면 이탈에 머문 시간과 사건 값을 싣는다`() {
        val payload = editorClosed().toPayload()

        assertEquals(4_200L, payload.counts["stay_ms"])
        assertEquals(42L, payload.counts["event_id"])
        assertEquals("saved", payload.strings["exit_result"])
    }

    @Test
    fun `편집 화면 방식 전송값을 고정한다`() =
        assertWireValues(
            mapOf(
                AnalyticsEditorMode.EDIT to "edit",
                AnalyticsEditorMode.CREATE to "create",
            ),
            AnalyticsEditorMode.entries,
            "editor_mode",
        ) { editorOpened(mode = it) }

    @Test
    fun `편집 화면 이탈 결과 전송값을 고정한다`() =
        assertWireValues(
            mapOf(
                AnalyticsEditorExitResult.SAVED to "saved",
                AnalyticsEditorExitResult.DELETED to "deleted",
                AnalyticsEditorExitResult.UNCHANGED to "unchanged",
                AnalyticsEditorExitResult.DISCARDED to "discarded",
            ),
            AnalyticsEditorExitResult.entries,
            "exit_result",
        ) { editorClosed(exitResult = it) }

    @Test
    fun `크레딧 화면 진입 경로 전송값을 고정한다`() =
        assertWireValues(
            mapOf(
                AnalyticsCreditEntryPoint.SETTINGS to "settings",
                AnalyticsCreditEntryPoint.CREATE_CONFIRM_CHARGE to "create_confirm_charge",
                AnalyticsCreditEntryPoint.CREATE_CONFIRM_BALANCE to "create_confirm_balance",
                AnalyticsCreditEntryPoint.DRAFT_LOADING_CHARGE to "draft_loading_charge",
            ),
            AnalyticsCreditEntryPoint.entries,
            "entry_point",
        ) { AnalyticsEvent.CreditScreenOpened(it, remainingCredits = 3) }

    @Test
    fun `충전 상품 클릭에 상품 크레딧 수를 싣는다`() {
        val payload = AnalyticsEvent.CreditPackageClicked(packageAmount = 10, AnalyticsBillingState.COMING_SOON).toPayload()

        assertEquals(10L, payload.counts["package_amount"])
    }

    @Test
    fun `결제 가능 상태 전송값을 고정한다`() =
        assertWireValues(
            mapOf(
                AnalyticsBillingState.COMING_SOON to "coming_soon",
                AnalyticsBillingState.AVAILABLE to "available",
            ),
            AnalyticsBillingState.entries,
            "billing_state",
        ) { AnalyticsEvent.CreditPackageClicked(packageAmount = 10, it) }

    @Test
    fun `튜토리얼 이벤트는 회차 토큰과 종류와 진입 방식을 그대로 싣는다`() {
        val payload =
            AnalyticsEvent.TutorialBegin(TUTORIAL_FLOW_ID, AnalyticsTutorial.HOME, AnalyticsTutorialEntryPoint.AUTO, 7).toPayload()

        assertEquals(TUTORIAL_FLOW_ID, payload.strings["tutorial_flow_id"])
        assertEquals("home", payload.strings["tutorial"])
        assertEquals(7L, payload.counts["step_count"])
    }

    @Test
    fun `장의 튜토리얼과 고정 위치를 장에서 꺼내 싣는다`() {
        val payload = tutorialStepViewed(AnalyticsTutorialStep.TIMELINE_ADD_EVENT).toPayload()

        assertEquals("timeline", payload.strings["tutorial"])
        assertEquals(2L, payload.counts["step_index"])
    }

    @Test
    fun `장의 위치는 튜토리얼마다 0부터 센다`() {
        assertEquals(
            listOf(0, 1, 2, 3, 4, 5, 6),
            AnalyticsTutorialStep.entries.filter { it.tutorial == AnalyticsTutorial.HOME }.map { it.index },
        )
        assertEquals(
            listOf(0, 1, 2, 3),
            AnalyticsTutorialStep.entries.filter { it.tutorial == AnalyticsTutorial.TIMELINE }.map { it.index },
        )
    }

    @Test
    fun `추천 날짜 장 행동은 늘 홈이고 고른 순위와 카드 수를 싣는다`() {
        val payload = recommendationAction().toPayload()

        assertEquals("home", payload.strings["tutorial"])
        assertEquals(2L, payload.counts["picked_rank"])
        assertEquals(3L, payload.counts["recommended_count"])
        assertEquals(2L, payload.counts["cards_viewed"])
    }

    @Test(expected = IllegalArgumentException::class)
    fun `추천한 날을 고른 행동에 고른 내용이 없으면 만들 수 없다`() {
        recommendationAction(AnalyticsTutorialRecommendationAction.PICK_RECOMMENDED, pick = null)
    }

    @Test
    fun `건너뛰기에 장과 경로와 걸린 시간을 싣는다`() {
        val payload = tutorialSkip().toPayload()

        assertEquals("photo_sheet_list", payload.strings["step"])
        assertEquals("back", payload.strings["via"])
        assertEquals(3L, payload.counts["step_index"])
        assertEquals(4_500L, payload.counts["duration_ms"])
    }

    @Test
    fun `튜토리얼 종류 전송값을 고정한다`() =
        assertWireValues(
            mapOf(AnalyticsTutorial.HOME to "home", AnalyticsTutorial.TIMELINE to "timeline"),
            AnalyticsTutorial.entries,
            "tutorial",
        ) { AnalyticsEvent.TutorialBegin(TUTORIAL_FLOW_ID, it, AnalyticsTutorialEntryPoint.AUTO, 4) }

    @Test
    fun `튜토리얼 장 전송값을 고정한다`() =
        assertWireValues(
            mapOf(
                AnalyticsTutorialStep.HOME_DATE_RECOMMENDATION to "date_recommendation",
                AnalyticsTutorialStep.HOME_DATE to "date",
                AnalyticsTutorialStep.HOME_PHOTO to "photo",
                AnalyticsTutorialStep.HOME_PHOTO_SHEET_LIST to "photo_sheet_list",
                AnalyticsTutorialStep.HOME_PHOTO_SHEET_DONE to "photo_sheet_done",
                AnalyticsTutorialStep.HOME_SOURCES to "sources",
                AnalyticsTutorialStep.HOME_CREATE to "create",
                AnalyticsTutorialStep.TIMELINE_EVENT to "event",
                AnalyticsTutorialStep.TIMELINE_MEMO to "memo",
                AnalyticsTutorialStep.TIMELINE_ADD_EVENT to "add_event",
                AnalyticsTutorialStep.TIMELINE_SAVE to "save",
            ),
            AnalyticsTutorialStep.entries,
            "step",
        ) { tutorialStepViewed(it) }

    @Test
    fun `튜토리얼 진입 방식 전송값을 고정한다`() =
        assertWireValues(
            mapOf(AnalyticsTutorialEntryMode.FIRST_RUN to "first_run", AnalyticsTutorialEntryMode.REPLAY to "replay"),
            AnalyticsTutorialEntryMode.entries,
            "entry_mode",
        ) { AnalyticsEvent.TutorialComplete(TUTORIAL_FLOW_ID, AnalyticsTutorial.HOME, it, 1_000L) }

    @Test
    fun `튜토리얼 진입 경로 전송값을 고정한다`() =
        assertWireValues(
            mapOf(
                AnalyticsTutorialEntryPoint.AUTO to "auto",
                AnalyticsTutorialEntryPoint.SETTINGS_FULL to "settings_full",
                AnalyticsTutorialEntryPoint.SETTINGS_HOME to "settings_home",
                AnalyticsTutorialEntryPoint.SETTINGS_TIMELINE to "settings_timeline",
            ),
            AnalyticsTutorialEntryPoint.entries,
            "entry_point",
        ) { AnalyticsEvent.TutorialBegin(TUTORIAL_FLOW_ID, AnalyticsTutorial.HOME, it, 7) }

    @Test
    fun `자동으로 뜬 것만 처음 보는 회차고 설정에서 띄운 것은 모두 다시 보기다`() {
        val modes = AnalyticsTutorialEntryPoint.entries.associateWith { it.entryMode }

        assertEquals(
            listOf(AnalyticsTutorialEntryPoint.AUTO),
            modes.filterValues { it == AnalyticsTutorialEntryMode.FIRST_RUN }.keys.toList(),
        )
    }

    @Test
    fun `추천 날짜 장 행동 전송값을 고정한다`() =
        assertWireValues(
            mapOf(
                AnalyticsTutorialRecommendationAction.PICK_RECOMMENDED to "pick_recommended",
                AnalyticsTutorialRecommendationAction.PICK_OTHER_DATE to "pick_other_date",
                AnalyticsTutorialRecommendationAction.REQUEST_PHOTO_ACCESS to "request_photo_access",
                AnalyticsTutorialRecommendationAction.SKIP to "skip",
            ),
            AnalyticsTutorialRecommendationAction.entries,
            "action",
        ) { action ->
            recommendationAction(action, pick = datePick.takeIf { action == AnalyticsTutorialRecommendationAction.PICK_RECOMMENDED })
        }

    @Test
    fun `추천한 날을 고른 방법 전송값을 고정한다`() =
        assertWireValues(
            mapOf(AnalyticsTutorialPickMethod.CARD to "card", AnalyticsTutorialPickMethod.BUTTON to "button"),
            AnalyticsTutorialPickMethod.entries,
            "pick_method",
        ) { recommendationAction(pick = AnalyticsTutorialDatePick(rank = 1, method = it)) }

    @Test
    fun `추천 사진 접근 전송값을 고정한다`() =
        assertWireValues(
            mapOf(
                AnalyticsTutorialPhotoAccess.FULL to "full",
                AnalyticsTutorialPhotoAccess.LIMITED to "limited",
                AnalyticsTutorialPhotoAccess.NONE to "none",
            ),
            AnalyticsTutorialPhotoAccess.entries,
            "photo_access",
        ) { recommendationAction(photoAccess = it) }

    @Test
    fun `건너뛴 경로 전송값을 고정한다`() =
        assertWireValues(
            mapOf(AnalyticsTutorialExitVia.BUTTON to "button", AnalyticsTutorialExitVia.BACK to "back"),
            AnalyticsTutorialExitVia.entries,
            "via",
        ) { tutorialSkip(via = it) }

    private val datePick = AnalyticsTutorialDatePick(rank = 2, method = AnalyticsTutorialPickMethod.CARD)

    private fun tutorialStepViewed(step: AnalyticsTutorialStep = AnalyticsTutorialStep.HOME_DATE) =
        AnalyticsEvent.TutorialStepViewed(TUTORIAL_FLOW_ID, AnalyticsTutorialEntryMode.FIRST_RUN, step)

    private fun recommendationAction(
        action: AnalyticsTutorialRecommendationAction = AnalyticsTutorialRecommendationAction.PICK_RECOMMENDED,
        photoAccess: AnalyticsTutorialPhotoAccess = AnalyticsTutorialPhotoAccess.FULL,
        pick: AnalyticsTutorialDatePick? = datePick,
    ) = AnalyticsEvent.TutorialDateRecommendationAction(
        flowId = TUTORIAL_FLOW_ID,
        entryMode = AnalyticsTutorialEntryMode.FIRST_RUN,
        action = action,
        recommendedCount = 3,
        photoAccess = photoAccess,
        pick = pick,
        cardsViewed = 2,
    )

    private fun tutorialSkip(via: AnalyticsTutorialExitVia = AnalyticsTutorialExitVia.BACK) =
        AnalyticsEvent.TutorialSkip(
            flowId = TUTORIAL_FLOW_ID,
            entryMode = AnalyticsTutorialEntryMode.FIRST_RUN,
            step = AnalyticsTutorialStep.HOME_PHOTO_SHEET_LIST,
            via = via,
            durationMs = 4_500L,
        )

    private val generalReminder = AnalyticsReminderCopy(AnalyticsReminderKind.GENERAL, "오늘 하루 어때나요?")

    private fun updatePromptAction(
        promptType: AnalyticsUpdatePromptType = AnalyticsUpdatePromptType.RECOMMENDED,
        action: AnalyticsUpdatePromptAction = AnalyticsUpdatePromptAction.LATER,
    ) = AnalyticsEvent.UpdatePromptAction(promptType, action, installedVersionCode = 8, targetVersionCode = 9)

    private fun pushOpened(
        pushType: AnalyticsPushType = AnalyticsPushType.TIMELINE_COMPLETION_SUCCESS,
        delivery: AnalyticsPushDelivery = AnalyticsPushDelivery.FCM,
        launchState: AnalyticsLaunchState = AnalyticsLaunchState.COLD,
        reminder: AnalyticsReminderCopy? = null,
    ) = AnalyticsEvent.PushOpened(pushType, delivery, launchState, reminder)

    private fun editorOpened(
        mode: AnalyticsEditorMode = AnalyticsEditorMode.EDIT,
        target: AnalyticsTimelineEventTarget? = this.target,
    ) = AnalyticsEvent.TimelineEventEditorOpened(mode, target, AnalyticsTimelineState.SAVED, date)

    private fun editorClosed(
        mode: AnalyticsEditorMode = AnalyticsEditorMode.EDIT,
        exitResult: AnalyticsEditorExitResult = AnalyticsEditorExitResult.SAVED,
        target: AnalyticsTimelineEventTarget? = this.target,
    ) = AnalyticsEvent.TimelineEventEditorClosed(mode, exitResult, stayMs = 4_200L, target, date)

    private fun stepViewed(
        entryMode: AnalyticsOnboardingEntryMode = AnalyticsOnboardingEntryMode.INITIAL,
        eligibility: AnalyticsOnboardingEligibility = AnalyticsOnboardingEligibility.NEEDS_REQUEST,
    ) = AnalyticsEvent.OnboardingStepViewed(
        flowId = "ob_7f9c2a",
        version = AnalyticsOnboardingVersion.V1,
        step = AnalyticsOnboardingStep.PHOTO,
        stepIndex = 1,
        entryMode = entryMode,
        eligibility = eligibility,
    )

    private fun stepAction(
        step: AnalyticsOnboardingStep = AnalyticsOnboardingStep.PHOTO,
        action: AnalyticsOnboardingAction = AnalyticsOnboardingAction.NEXT,
    ) = AnalyticsEvent.OnboardingStepAction(
        flowId = "ob_7f9c2a",
        version = AnalyticsOnboardingVersion.V1,
        step = step,
        action = action,
    )

    private fun <T> assertWireValues(
        expected: Map<T, String>,
        entries: List<T>,
        param: String,
        eventOf: (T) -> AnalyticsEvent,
    ) {
        assertEquals(entries.toSet(), expected.keys)
        expected.forEach { (value, wireValue) ->
            assertEquals(wireValue, eventOf(value).toPayload().strings[param])
        }
    }

    /** 최초 7(사진 1 · 일정 3 · 위치 3) → 최종 5(사진 1 · 일정 2 · 위치 2). */
    private fun reviewCompleted() =
        AnalyticsEvent.TimelineEventReviewCompleted(
            recordDayRelation = today,
            recordDate = date,
            initialCounts =
                AnalyticsItemCounts.of(
                    listOf(ItemType.PHOTO) + List(3) { ItemType.CALENDAR } + listOf(ItemType.STAY, ItemType.STAY, ItemType.MOVEMENT),
                ),
            finalCounts =
                AnalyticsItemCounts.of(
                    listOf(ItemType.PHOTO) + List(2) { ItemType.CALENDAR } + listOf(ItemType.STAY, ItemType.MOVEMENT),
                ),
        )

    private fun permissionResult(
        permission: AnalyticsPermissionType = AnalyticsPermissionType.PHOTO,
        state: AnalyticsPermissionState = AnalyticsPermissionState.GRANTED,
        promptContext: AnalyticsPromptContext = AnalyticsPromptContext.HOME,
    ) = AnalyticsEvent.PermissionResult(permission = permission, state = state, promptContext = promptContext)

    private val fullAttribution =
        InstallAttribution(
            status = InstallReferrerStatus.PARSED,
            campaign =
                InstallCampaign(
                    source = "meta",
                    medium = "paid",
                    campaign = "sleep_hook_20260924",
                    content = "video_a",
                    campaignId = "120212345",
                ),
        )

    private data class Expectation(
        val event: AnalyticsEvent,
        val name: String,
        val strings: Set<String>,
        val counts: Set<String> = emptySet(),
    )

    private companion object {
        const val TUTORIAL_FLOW_ID = "tu_3b8e1d"
    }
}
