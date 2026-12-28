package com.soma369.laimory.feature.home.screen

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.soma369.laimory.core.domain.model.analytics.AnalyticsTutorialExitVia
import com.soma369.laimory.core.ui.LocalSnackbarHostState
import com.soma369.laimory.core.ui.appicon.rememberAppIcon
import com.soma369.laimory.core.ui.component.LaimoryDropdownMenu
import com.soma369.laimory.core.ui.component.LaimoryDropdownMenuItem
import com.soma369.laimory.core.ui.component.coachmark.CoachmarkState
import com.soma369.laimory.core.ui.component.coachmark.LaimoryCoachmark
import com.soma369.laimory.core.ui.component.coachmark.coachmarkTarget
import com.soma369.laimory.core.ui.component.coachmark.rememberCoachmarkState
import com.soma369.laimory.core.ui.component.snackbar.LocalSnackbarAnchor
import com.soma369.laimory.core.ui.component.timepicker.LaimoryTimePickerSheet
import com.soma369.laimory.core.ui.component.timepicker.LaimoryTimePickerValue
import com.soma369.laimory.core.ui.component.timepicker.TimePickerDateOption
import com.soma369.laimory.core.ui.component.timepicker.TimePickerField
import com.soma369.laimory.core.ui.component.timepicker.TimePickerMinuteStep
import com.soma369.laimory.core.ui.permission.DataDisclosure
import com.soma369.laimory.core.ui.permission.DataDisclosureDialog
import com.soma369.laimory.core.ui.permission.DataPermission
import com.soma369.laimory.core.ui.permission.DataPermissionState
import com.soma369.laimory.core.ui.permission.DataSourceStatus
import com.soma369.laimory.core.ui.permission.LocationPermissionStep
import com.soma369.laimory.core.ui.permission.rememberDataPermissionState
import com.soma369.laimory.core.ui.theme.Spacing
import com.soma369.laimory.core.util.findActivity
import com.soma369.laimory.core.util.permission.PhotoPermission
import com.soma369.laimory.feature.home.component.DraftCreateConfirmDialog
import com.soma369.laimory.feature.home.component.HomeDatePickerDialog
import com.soma369.laimory.feature.home.component.HomeDateRecommendationOverlay
import com.soma369.laimory.feature.home.component.HomePhotoGrid
import com.soma369.laimory.feature.home.component.HomeRotatingContent
import com.soma369.laimory.feature.home.component.HomeSourceCard
import com.soma369.laimory.feature.home.component.HomeTimelineButton
import com.soma369.laimory.feature.home.component.PhotoSelectionSheet
import com.soma369.laimory.feature.home.component.RecordRangeInfo
import com.soma369.laimory.feature.home.component.cardBody
import com.soma369.laimory.feature.home.component.cardClick
import com.soma369.laimory.feature.home.component.cardHint
import com.soma369.laimory.feature.home.component.permissionAction
import com.soma369.laimory.feature.home.component.photoEmptyMessage
import com.soma369.laimory.feature.home.state.DraftCreationStatus
import com.soma369.laimory.feature.home.state.DraftEndDay
import com.soma369.laimory.feature.home.state.HomeCalendarItem
import com.soma369.laimory.feature.home.state.HomeCoachmarkStep
import com.soma369.laimory.feature.home.state.HomeDefaultDate
import com.soma369.laimory.feature.home.state.HomeNotificationApp
import com.soma369.laimory.feature.home.state.HomeSourceKind
import com.soma369.laimory.feature.home.state.HomeTimeField
import com.soma369.laimory.feature.home.state.HomeTimeSheetState
import com.soma369.laimory.feature.home.state.HomeUiIntent
import com.soma369.laimory.feature.home.state.HomeUiSideEffect
import com.soma369.laimory.feature.home.state.HomeUiState
import com.soma369.laimory.feature.home.state.isDateLocked
import com.soma369.laimory.feature.home.state.timelineButtonStatus
import com.soma369.laimory.feature.home.viewmodel.HomeViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import java.time.Duration
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import com.soma369.laimory.core.ui.R as UiR

@Composable
fun HomeRoute(
    innerPadding: PaddingValues,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    // 판정은 설정·온보딩이 쓰는 공용 상태를 그대로 쓴다. 스스로 ON_RESUME 마다 다시 본다.
    val permissionState =
        rememberDataPermissionState(onAnalyticsEvent = { event -> viewModel.sendIntent(HomeUiIntent.PermissionEvent(event)) })
    // 그 "다시 봄"은 **다음 재구성**에 반영된다. 같은 ON_RESUME 안에서 읽으면 직전 재구성의
    // 값이라, 설정에서 허용하고 돌아와도 홈에는 이전 상태가 남는다. 값이 바뀔 때 싣는다.
    val sourcePermissions =
        HomeUiIntent.RefreshSourcePermissions(
            photo = permissionState.statusOf(DataPermission.PHOTO),
            calendar = permissionState.statusOf(DataPermission.CALENDAR),
            location = permissionState.locationDotStatus(),
            notification = permissionState.statusOf(DataPermission.NOTIFICATION_LISTENER),
        )
    LaunchedEffect(sourcePermissions) { viewModel.sendIntent(sourcePermissions) }
    // 튜토리얼 도중 앱을 내린 자리를 센다. 구성 변경으로 다시 만들어지는 것은 떠난 것이 아니다.
    val activity = context.findActivity()
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) {
        if (activity?.isChangingConfigurations != true) viewModel.sendIntent(HomeUiIntent.PauseTutorial)
    }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        // 다른 갱신보다 먼저 보낸다. 날짜가 바뀌었으면 뒤따르는 조회가 바뀐 날짜로 돌아야 한다.
        viewModel.sendIntent(HomeUiIntent.RefreshToday)
        viewModel.sendIntent(
            HomeUiIntent.RefreshPhotos(
                hasAccess = PhotoPermission.canRead(context),
                limited = PhotoPermission.isLimited(context),
            ),
        )
        // 약관 화면에 다녀와 동의하고 돌아오는 경로가 있어 복귀마다 다시 판정한다.
        viewModel.sendIntent(HomeUiIntent.RefreshLocationConsent)
        // 다른 화면에서 초안을 저장하거나 지우고 돌아올 수 있고, 앱을 다시 켜면 완료 표시가 없다.
        // 서버 기록을 다시 봐야 CTA 가 `타임라인 확인하기` 를 되찾는다.
        viewModel.sendIntent(HomeUiIntent.RefreshRecordState)
    }
    // 화면을 켜 둔 채 자정·06:00 을 넘기면 복귀가 없어 날짜가 그대로 남는다. 그 시각에 깨운다.
    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            while (true) {
                val now = ZonedDateTime.now()
                val next = HomeDefaultDate.nextChangeAfter(now.toLocalDateTime()).atZone(now.zone)
                delay(Duration.between(now, next).toMillis().coerceAtLeast(1L))
                viewModel.sendIntent(HomeUiIntent.RefreshToday)
            }
        }
    }
    // 위치·사진은 요청 직전에 수집 고지를 먼저 띄운다(Play 정책). 카드·보조 버튼 어느 쪽으로 들어와도
    // 여기를 지난다. 탭마다 띄운다 — 위치의 전경과 `항상 허용` 은 다른 탭에서 따로 나가는 런타임 요청이다.
    var pendingDisclosure by remember { mutableStateOf<DataDisclosure?>(null) }
    val state by viewModel.state.collectAsStateWithLifecycle()
    HomeContent(
        innerPadding = innerPadding,
        state = state,
        onIntent = viewModel::sendIntent,
        onRequestPermission = { permission ->
            val disclosure = permissionState.disclosureBeforeRequest(permission)
            if (disclosure != null) pendingDisclosure = disclosure else permissionState.act(permission)
        },
        snackbarFlow = viewModel.snackbar,
        sideEffectFlow = viewModel.sideEffect,
    )
    pendingDisclosure?.let { disclosure ->
        DataDisclosureDialog(
            disclosure = disclosure,
            onContinue = {
                pendingDisclosure = null
                permissionState.act(disclosure.permission)
            },
            onDismiss = { pendingDisclosure = null },
        )
    }
}

@Composable
private fun HomeContent(
    innerPadding: PaddingValues,
    state: HomeUiState,
    onIntent: (HomeUiIntent) -> Unit,
    onRequestPermission: (DataPermission) -> Unit,
    snackbarFlow: Flow<String>,
    sideEffectFlow: Flow<HomeUiSideEffect>,
) {
    val snackbarHostState = LocalSnackbarHostState.current
    val context = LocalContext.current
    val photoPermissionLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
            onIntent(
                HomeUiIntent.ResolvePhotoAccess(
                    granted = PhotoPermission.canRead(context),
                    limited = PhotoPermission.isLimited(context),
                ),
            )
        }

    // 사진 시트를 열며 처음 요청할 때도 카드와 같은 고지를 먼저 띄운다. 사진 창은 촬영 위치를 읽는다는
    // 말을 하지 않는다. 이미 읽을 수 있는데 사진을 더 고르는 재요청(`force`)은 새로 알릴 것이 없다.
    //
    // 이 경로는 한 번만 띄운다. 카드와 달리 사용자가 누른 것은 `만들기` 라, 사진을 일부러 거부한
    // 사용자에게 만들 때마다 같은 창이 끼어든다. 두 번째부터는 요청을 그대로 보낸다(막혔으면 시스템이
    // 삼키고 거부로 돌아온다).
    var showsPhotoDisclosure by remember { mutableStateOf(false) }
    var hasShownPhotoDisclosure by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        snackbarFlow.collect(snackbarHostState::showSnackbar)
    }
    // 요청 실패는 홈이 보일 때 처리한다. 이 화면은 로딩 화면이 떠 있는 동안 그려지지 않으므로, 여기서 부르면 곧
    // "돌아온 뒤" 다 — 로딩에서 `홈으로` 를 눌렀거나, 요청 중에 뒤로 나와 이미 홈에 있던 경우다.
    LaunchedEffect(state.hasPendingSubmitFailure) {
        if (state.hasPendingSubmitFailure) onIntent(HomeUiIntent.ConsumeSubmitFailure)
    }
    LaunchedEffect(Unit) {
        sideEffectFlow.collect { effect ->
            when (effect) {
                is HomeUiSideEffect.RequestPhotoAccess ->
                    when {
                        !effect.force && PhotoPermission.canRead(context) ->
                            onIntent(
                                HomeUiIntent.ResolvePhotoAccess(
                                    granted = true,
                                    limited = PhotoPermission.isLimited(context),
                                ),
                            )
                        !PhotoPermission.canRead(context) && !hasShownPhotoDisclosure -> showsPhotoDisclosure = true
                        else -> photoPermissionLauncher.launch(PhotoPermission.required())
                    }

                is HomeUiSideEffect.ShowSnackbar -> snackbarHostState.showSnackbar(effect.message)
            }
        }
    }
    if (showsPhotoDisclosure) {
        DataDisclosureDialog(
            disclosure = DataDisclosure.PHOTO,
            onContinue = {
                showsPhotoDisclosure = false
                hasShownPhotoDisclosure = true
                photoPermissionLauncher.launch(PhotoPermission.required())
            },
            // 닫으면 거부와 같게 끝낸다. 결과를 보내지 않으면 `만들기` 를 눌렀는데 아무 일도 없고,
            // 거부로 보내면 시트가 열려 사진 없이 이어 가거나 설정으로 나갈 길을 알린다.
            onDismiss = {
                showsPhotoDisclosure = false
                hasShownPhotoDisclosure = true
                onIntent(HomeUiIntent.ResolvePhotoAccess(granted = false, limited = false))
            },
        )
    }

    val coachmarkState = rememberCoachmarkState()
    HomeScreen(
        innerPadding = innerPadding,
        state = state,
        onIntent = onIntent,
        onRequestPermission = onRequestPermission,
        coachmarkState = coachmarkState,
    )

    // 시트 위 단계는 사진 시트가 그린다.
    state.homeCoachmark?.takeIf { !it.isInPhotoSheet }?.let { step ->
        LaimoryCoachmark(
            state = coachmarkState,
            targetKeys = step.targetKeys,
            message = step.messageFor(hasRecord = state.timelineButtonStatus == DraftCreationStatus.SUCCESS),
            position = step.ordinal + 1,
            total = HomeCoachmarkStep.entries.size,
            onNext = { onIntent(HomeUiIntent.NextCoachmark) },
            onBack = { onIntent(HomeUiIntent.SkipCoachmark) },
        )
    }

    if (state.isPhotoSheetVisible) {
        PhotoSelectionSheet(
            state = state,
            onIntent = onIntent,
            onOpenAppSettings = {
                // 앱 상세 설정. 한 번 거부한 뒤에는 시스템이 요청 대화상자를 다시 띄우지 않으므로
                // 여기 말고는 사진 접근을 되살릴 자리가 없다.
                runCatching {
                    context.startActivity(
                        Intent(
                            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                            Uri.fromParts("package", context.packageName, null),
                        ),
                    )
                }
            },
        )
    }

    state.dateRecommendation?.let { recommendation ->
        HomeDateRecommendationOverlay(
            recommendation = recommendation,
            onPickDate = { date, method -> onIntent(HomeUiIntent.PickRecommendedDate(date, method)) },
            onPickOtherDate = { onIntent(HomeUiIntent.PickOtherRecommendedDate) },
            // 홈 사진 카드와 같은 길이다 — 고지를 띄운 뒤 요청하고, 일부 허용이면 사진을 다시 고르게 한다. 돌아오면 복귀
            // 갱신이 추천을 다시 센다.
            onRequestPhotoAccess = {
                onIntent(HomeUiIntent.RequestRecommendationPhotoAccess)
                onRequestPermission(DataPermission.PHOTO)
            },
            onSkip = { onIntent(HomeUiIntent.SkipDateRecommendation(AnalyticsTutorialExitVia.BUTTON)) },
            onBack = { onIntent(HomeUiIntent.SkipDateRecommendation(AnalyticsTutorialExitVia.BACK)) },
            onCardViewed = { onIntent(HomeUiIntent.ViewRecommendedCard(it)) },
        )
    }

    state.datePicker?.let { session ->
        HomeDatePickerDialog(
            session = session,
            savedDates = state.savedRecordDates,
            draftDates = state.draftRecordDates,
            retentionDays = state.retentionDays,
            onPickDate = { onIntent(HomeUiIntent.PickDate(it)) },
            onRangeClick = { onIntent(HomeUiIntent.ShowTimePicker(HomeTimeField.START)) },
            onConfirm = { onIntent(HomeUiIntent.ConfirmDatePicker) },
            onDisplayedMonthChange = { onIntent(HomeUiIntent.LoadMonthlyRecords(it)) },
            onDismiss = { onIntent(HomeUiIntent.DismissDatePicker) },
        )
    }

    state.createConfirm?.let { confirm ->
        DraftCreateConfirmDialog(
            confirm = confirm,
            onConfirm = { onIntent(HomeUiIntent.ConfirmCreateDraft) },
            onDismiss = { onIntent(HomeUiIntent.DismissCreateConfirm) },
            onPickPhotos = { onIntent(HomeUiIntent.PickPhotosForCreate) },
            onCharge = { onIntent(HomeUiIntent.ChargeCredits) },
            onCreditClick = { onIntent(HomeUiIntent.OpenCredits) },
        )
    }

    // 날짜 피커 위에 겹쳐 뜬다. 뒤에 그려야 창이 위로 올라가, 뒤로가기·바깥 탭이 이 시트만 닫고 피커로 돌아간다.
    //
    // 기본값과 다른 범위를 고르면 그 자리에서 `항상 이 시간으로` / `이 날만` 을 묻는다(Figma 3119:1564). 되돌리기
    // 쉬운 `이 날만` 을 주 버튼에 둔다. 같으면 묻을 것이 없어 `확인` 하나다. 제약 안내는 제목 옆 ⓘ 가 맡고, 시트
    // 본문에는 확정할 수 없을 때만 이유로 적는다.
    state.timeSheet?.let { sheet ->
        val isOneDayRange = sheet.range != state.defaultRange
        LaimoryTimePickerSheet(
            fields = draftTimePickerFields(sheet),
            expandedFieldId = sheet.expandedField?.name,
            onExpandedFieldChange = { id ->
                onIntent(HomeUiIntent.ExpandTimeField(id?.let(HomeTimeField::valueOf)))
            },
            onValueChange = { id, value, _ ->
                onIntent(HomeUiIntent.ChangeSheetTime(HomeTimeField.valueOf(id), value.date, value.time))
            },
            onConfirm = { onIntent(HomeUiIntent.ConfirmTimeSheet) },
            onDismiss = { onIntent(HomeUiIntent.DismissTimePicker) },
            title = "기록 범위 설정",
            confirmLabel = if (isOneDayRange) "이 날만" else "확인",
            confirmEnabled = sheet.isConfirmEnabled,
            supportingText = DRAFT_WINDOW_GUIDE.takeUnless { sheet.isConfirmEnabled },
            titleAccessory = { RecordRangeInfo() },
            secondaryLabel = "항상 이 시간으로".takeIf { isOneDayRange },
            onSecondaryClick = { onIntent(HomeUiIntent.SaveSheetRangeAsDefault) },
        )
    }
}

/**
 * 시작·종료 두 줄을 한 시트에서 다룬다.
 *
 * 시작은 기록 날짜에 고정이라 날짜 열을 두지 않는다. 종료만 당일·익일 두 선택지를 열어, 예전 종료일
 * 칩이 하던 일을 날짜 열이 대신한다.
 */
private fun draftTimePickerFields(sheet: HomeTimeSheetState): List<TimePickerField> =
    listOf(
        TimePickerField(
            id = HomeTimeField.START.name,
            label = "시작 시각",
            value = LaimoryTimePickerValue(date = sheet.recordDate, time = sheet.startTime),
            // 선택지가 하나뿐이라 날짜 롤러는 감춰지고 값에만 날짜가 붙는다 — 시작일 고정 정책을
            // 유지하면서 어느 날의 시각인지 함께 읽힌다.
            dates = listOf(TimePickerDateOption(sheet.recordDate, DraftEndDay.SAME_DAY.label)),
            minuteStep = TimePickerMinuteStep.FIVE,
        ),
        TimePickerField(
            id = HomeTimeField.END.name,
            label = "종료 시각",
            value = LaimoryTimePickerValue.of(sheet.endDateTime),
            dates =
                DraftEndDay.entries.map { endDay ->
                    TimePickerDateOption(
                        date = sheet.recordDate.plusDays(endDay.dayOffset.toLong()),
                        label = endDay.label,
                    )
                },
            minuteStep = TimePickerMinuteStep.FIVE,
            range = sheet.endRange,
        ),
    )

/** 롤러가 이미 범위를 좁히지만, 왜 그 폭인지는 문구로 알려야 알 수 있다. */
private const val DRAFT_WINDOW_GUIDE = "기록 범위는 6시간 이상이어야 하고, 종료는 익일 06:00까지 고를 수 있어요."

@Composable
private fun HomeScreen(
    innerPadding: PaddingValues,
    state: HomeUiState,
    onIntent: (HomeUiIntent) -> Unit,
    onRequestPermission: (DataPermission) -> Unit,
    coachmarkState: CoachmarkState = rememberCoachmarkState(),
) {
    // CTA 는 **바닥에 고정**하고 카드들만 그 위 영역에 둔다. 사진 칸이 1:1 이라 격자 높이가 화면
    // 폭을 따라가므로, 좁고 긴 화면이나 큰 글꼴에서는 카드가 다 들어가지 않을 수 있다. 그때도
    // CTA 는 화면 밖으로 밀리지 않고 카드 영역만 스크롤된다. 다 들어가면 스크롤이 생기지 않는다.
    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
                .padding(start = Spacing.extraLarge, end = Spacing.extraLarge, bottom = HOME_BOTTOM_PADDING),
    ) {
        Column(
            modifier =
                Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    // 시안은 상태 표시줄 아래 6 을 띄운다.
                    .padding(top = HOME_TOP_PADDING, bottom = Spacing.large),
            verticalArrangement = Arrangement.spacedBy(Spacing.large),
        ) {
            HomeHeaderRow(
                dateModifier = Modifier.coachmarkTarget(coachmarkState, COACHMARK_DATE),
                selectedDate = state.selectedDate,
                isDateEnabled = !state.isDateLocked,
                onDateClick = { onIntent(HomeUiIntent.ShowDatePicker) },
                onPastRecordsClick = { onIntent(HomeUiIntent.OpenPastRecords) },
                // 개발 도구는 버튼을 두지 않고 날짜 줄 길게 누르기 뒤에 숨긴다. release 에는 진입점 자체가 없다
                // (ViewModel 도 호출 경계에서 한 번 더 막는다).
                onOpenCollectionLab =
                    if (state.isCollectionLabAccessible) {
                        { onIntent(HomeUiIntent.NavigateToCollection) }
                    } else {
                        null
                    },
                onOpenHealthDetail =
                    if (state.isCollectionLabAccessible) {
                        { onIntent(HomeUiIntent.OpenHealthDetail) }
                    } else {
                        null
                    },
            )

            HomeSourceCard(
                kind = HomeSourceKind.PHOTO,
                modifier = Modifier.coachmarkTarget(coachmarkState, COACHMARK_PHOTO),
                status = state.permissions.photo,
                body = state.cardBody(HomeSourceKind.PHOTO),
                onClick = state.cardClick(HomeSourceKind.PHOTO, onIntent, onRequestPermission),
                permissionAction = state.permissionAction(HomeSourceKind.PHOTO, onRequestPermission),
                hint = state.cardHint(HomeSourceKind.PHOTO),
            ) {
                HomePhotoGrid(cells = state.summary.photoCells, emptyMessage = state.photoEmptyMessage())
            }

            HomeSourceCard(
                kind = HomeSourceKind.CALENDAR,
                modifier = Modifier.coachmarkTarget(coachmarkState, COACHMARK_CALENDAR),
                status = state.permissions.calendar,
                body = state.cardBody(HomeSourceKind.CALENDAR),
                onClick = state.cardClick(HomeSourceKind.CALENDAR, onIntent, onRequestPermission),
                permissionAction = state.permissionAction(HomeSourceKind.CALENDAR, onRequestPermission),
            ) {
                HomeCalendarSlot(items = state.summary.calendarItems)
            }

            Row(
                // 두 반쪽 카드의 높이를 맞춘다. 큰 글꼴에서 한쪽만 늘면(빈 알림은 한 줄) 테두리가 어긋난다.
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min)
                        .coachmarkTarget(coachmarkState, COACHMARK_OTHER_SOURCES),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                HomeSourceCard(
                    kind = HomeSourceKind.LOCATION,
                    status = state.permissions.location,
                    body = state.cardBody(HomeSourceKind.LOCATION),
                    onClick = state.cardClick(HomeSourceKind.LOCATION, onIntent, onRequestPermission),
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    permissionAction = state.permissionAction(HomeSourceKind.LOCATION, onRequestPermission),
                ) {
                    HomeLabeledSlot(
                        label = "가장 오래 머문 곳",
                        value =
                            when {
                                !state.isLocationConsentGranted -> "동의 후 표시"
                                else -> state.summary.stayPlace?.label ?: "주소 미확인"
                            },
                    )
                }
                HomeSourceCard(
                    kind = HomeSourceKind.NOTIFICATION,
                    status = state.permissions.notification,
                    body = state.cardBody(HomeSourceKind.NOTIFICATION),
                    onClick = state.cardClick(HomeSourceKind.NOTIFICATION, onIntent, onRequestPermission),
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    permissionAction = state.permissionAction(HomeSourceKind.NOTIFICATION, onRequestPermission),
                ) {
                    HomeNotificationSlot(apps = state.summary.notificationApps)
                }
            }
        }

        // 스낵바는 바텀바 바로 위, 즉 이 버튼 자리에 뜬다. 버튼과 그 아래 여백만큼 올려 달라고 알린다.
        val snackbarAnchor = LocalSnackbarAnchor.current
        val density = LocalDensity.current
        DisposableEffect(snackbarAnchor) { onDispose { snackbarAnchor.bottomInset = 0.dp } }
        HomeTimelineButton(
            modifier =
                Modifier
                    .onSizeChanged { size ->
                        snackbarAnchor.bottomInset = with(density) { size.height.toDp() } + HOME_BOTTOM_PADDING
                    }.coachmarkTarget(coachmarkState, COACHMARK_CREATE),
            status = state.timelineButtonStatus,
            selectedDate = state.selectedDate,
            today = state.today,
            onClick = {
                onIntent(
                    when (state.timelineButtonStatus) {
                        DraftCreationStatus.SUCCESS -> HomeUiIntent.ViewDraft
                        // 생성 중에는 같은 작업의 로딩 화면으로 다시 들어간다.
                        DraftCreationStatus.PROCESSING,
                        DraftCreationStatus.LONG_RUNNING,
                        -> HomeUiIntent.OpenDraftLoading
                        // 사진은 이제 카드에서 고른다. CTA 는 곧장 확인 다이얼로그로 간다.
                        DraftCreationStatus.IDLE, DraftCreationStatus.FAILED -> HomeUiIntent.CreateDraft
                    },
                )
            },
        )
    }
}

/** 코치마크가 짚는 홈의 자리. [HomeCoachmarkStep] 이 이 이름으로 자리를 고른다. */
private const val COACHMARK_DATE = "date"
private const val COACHMARK_PHOTO = "photo"
private const val COACHMARK_CALENDAR = "calendar"
private const val COACHMARK_OTHER_SOURCES = "other_sources"
private const val COACHMARK_CREATE = "create"

private val HomeCoachmarkStep.targetKeys: List<String>
    get() =
        when (this) {
            HomeCoachmarkStep.DATE -> listOf(COACHMARK_DATE)
            HomeCoachmarkStep.PHOTO -> listOf(COACHMARK_PHOTO)
            HomeCoachmarkStep.PHOTO_SHEET_LIST, HomeCoachmarkStep.PHOTO_SHEET_DONE -> emptyList()
            // 일정 카드와 위치·알림 줄을 한 구멍으로 짚는다.
            HomeCoachmarkStep.SOURCES -> listOf(COACHMARK_CALENDAR, COACHMARK_OTHER_SOURCES)
            HomeCoachmarkStep.CREATE -> listOf(COACHMARK_CREATE)
        }

/** 상태 표시줄 아래 첫 줄까지(시안 6). */
private val HOME_TOP_PADDING = 6.dp

/**
 * CTA 와 바텀바 사이. 붙어 있으면 시그니처 버튼이 바텀바의 일부처럼 보인다.
 *
 * 최소 기준으로 카드 사이 간격과 같은 값을 둔다. 이 여백만큼 카드 영역이 줄어든다.
 *
 * 시안의 CTA 아래(35)는 위에서부터 쌓고 **남은 자리**라 옮기지 않는다 — 여기서는 CTA 를 바닥에
 * 고정하므로 남는 높이는 카드 영역이 받는다.
 */
private val HOME_BOTTOM_PADDING = Spacing.large

/**
 * 날짜 + `지난 기록` 한 줄(Figma 2525:12694).
 *
 * 날짜와 캐럿이 **한 탭 대상**이다 — 누르면 날짜 피커가 뜨고, 기록 범위도 그 안에서 고른다.
 *
 * 개발 도구 진입점이 하나라도 있으면(debug) 날짜를 **길게 눌러** 개발 메뉴를 연다 — 수집 데이터와
 * 건강 상세. 버튼으로 두면 개발 빌드에서만 홈이 한 줄 늘어 release 와 다른 화면을 보게 된다.
 * 생성 중이라 날짜를 못 바꿀 때도 길게 누르기는 열어 둔다 — 수집 상태를 가장 보고 싶은 때가 그때다.
 */
@Composable
private fun HomeHeaderRow(
    dateModifier: Modifier,
    selectedDate: LocalDate,
    isDateEnabled: Boolean,
    onDateClick: () -> Unit,
    onPastRecordsClick: () -> Unit,
    onOpenCollectionLab: (() -> Unit)?,
    onOpenHealthDetail: (() -> Unit)?,
) {
    var isDebugMenuExpanded by remember { mutableStateOf(false) }
    val hasDebugMenu = onOpenCollectionLab != null || onOpenHealthDetail != null
    Row(
        // 시안의 헤더 틀은 위아래 8 을 둔다. 줄 높이는 지난 기록 아이콘(32)이 정한다.
        modifier = Modifier.fillMaxWidth().padding(vertical = Spacing.small),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // 메뉴는 날짜에 붙여 띄운다. Popup 은 감싼 상자를 기준으로 자리를 잡는다.
        Box {
            Row(
                modifier =
                    dateModifier
                        .clip(RoundedCornerShape(Spacing.small))
                        .combinedClickable(
                            // 막힌 날짜 줄도 개발 메뉴를 위해 눌린다. 짧게 누르기는 그때 아무 일도 하지 않는다.
                            enabled = isDateEnabled || hasDebugMenu,
                            onClickLabel = if (isDateEnabled) "날짜와 시간 범위 바꾸기" else null,
                            onClick = { if (isDateEnabled) onDateClick() },
                            onLongClickLabel = if (hasDebugMenu) "개발 메뉴 열기" else null,
                            onLongClick = if (hasDebugMenu) ({ isDebugMenuExpanded = true }) else null,
                        ),
                horizontalArrangement = Arrangement.spacedBy(Spacing.extraSmall),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = HOME_DATE_FORMAT.format(selectedDate),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Icon(
                    painter = painterResource(UiR.drawable.ico_default_caret_down),
                    contentDescription = null,
                    modifier = Modifier.size(24.dp),
                    // 날짜를 바꿀 수 없을 때는 캐럿만 흐린다. 날짜 글자까지 흐리면 오늘이 어느 날인지 읽기 어렵다.
                    tint =
                        MaterialTheme.colorScheme.onSurfaceVariant.let {
                            if (isDateEnabled) it else it.copy(alpha = DISABLED_CARET_ALPHA)
                        },
                )
            }
            LaimoryDropdownMenu(
                expanded = isDebugMenuExpanded,
                onDismissRequest = { isDebugMenuExpanded = false },
            ) {
                onOpenCollectionLab?.let { open ->
                    LaimoryDropdownMenuItem(
                        label = "수집 데이터 자세히 보기",
                        onClick = {
                            isDebugMenuExpanded = false
                            open()
                        },
                    )
                }
                onOpenHealthDetail?.let { open ->
                    LaimoryDropdownMenuItem(
                        label = "건강 상세",
                        onClick = {
                            isDebugMenuExpanded = false
                            open()
                        },
                    )
                }
            }
        }
        Icon(
            painter = painterResource(UiR.drawable.ico_home_past_records),
            // 아이콘만 서 있어 뜻을 그림으로만 전한다 — 스크린 리더가 읽을 이름을 붙인다.
            contentDescription = "지난 기록",
            modifier =
                Modifier
                    .clip(CircleShape)
                    .clickable(onClick = onPastRecordsClick)
                    .size(32.dp),
            tint = MaterialTheme.colorScheme.onSurface,
        )
    }
}

/** 날짜를 바꿀 수 없을 때의 캐럿. 다른 비활성 요소와 같은 비율이다. */
private const val DISABLED_CARET_ALPHA = 0.38f

/** 일정 카드 내용. 3초마다 한 건씩 넘긴다. 순번은 적지 않는다 — 몇 건인지는 본문 `N / M` 이 말한다(Figma 홈 시안). */
@Composable
private fun HomeCalendarSlot(items: List<HomeCalendarItem>) {
    if (items.isEmpty()) {
        HomeEmptySlot(message = "일정이 없어요", minHeight = CALENDAR_SLOT_HEIGHT)
        return
    }
    HomeRotatingContent(items = items, modifier = Modifier.fillMaxWidth()) { slot ->
        val item = slot.value
        Row(
            // 시안 높이는 최소값이다. 큰 글꼴에서는 시간·제목 두 줄이 다 들어가도록 늘어난다.
            modifier = Modifier.fillMaxWidth().heightIn(min = CALENDAR_SLOT_HEIGHT),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // 시간과 제목 사이 4. 붙이면 두 줄이 한 덩어리로 읽혀 어느 쪽이 제목인지 흐려진다.
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(Spacing.extraSmall),
            ) {
                Text(
                    text = item.timeText(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/** 알림 카드 내용. 앱 아이콘 + `토스 4` 를 3초마다 넘긴다. */
@Composable
private fun HomeNotificationSlot(apps: List<HomeNotificationApp>) {
    if (apps.isEmpty()) {
        HomeEmptySlot(message = "알림이 없어요", minHeight = HALF_CARD_SLOT_HEIGHT)
        return
    }
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .heightIn(min = HALF_CARD_SLOT_HEIGHT)
                .padding(vertical = Spacing.extraSmall),
        // 라벨 아래 값을 둔다(시안 간격 8 — 위아래 4 + 18 + 8 + 24 로 슬롯 58 을 꼭 채운다).
        verticalArrangement = Arrangement.spacedBy(Spacing.small),
    ) {
        Text(
            text = "앱 별 알림 건수",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        HomeRotatingContent(items = apps) { slot ->
            val app = slot.value
            Row(
                horizontalArrangement = Arrangement.spacedBy(Spacing.extraSmall),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val icon = rememberAppIcon(packageName = app.packageName, size = NOTIFICATION_APP_ICON_SIZE)
                if (icon == null) {
                    // 삭제된 앱은 아이콘을 읽을 수 없다. 자리를 비우면 글자가 흔들린다.
                    Box(modifier = Modifier.size(NOTIFICATION_APP_ICON_SIZE))
                } else {
                    Image(bitmap = icon, contentDescription = null, modifier = Modifier.size(NOTIFICATION_APP_ICON_SIZE))
                }
                Text(
                    text = "${app.appName} ${app.count}",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/**
 * 모인 것이 없을 때의 내용 슬롯.
 *
 * 라벨을 두지 않는다 — 분류 행이 이미 `일정`·`알림` 이라 말하고 있고, `오늘의 일정` 처럼 날짜를
 * 붙이면 홈에서 다른 날을 고른 순간 틀린 말이 된다.
 */
@Composable
private fun HomeEmptySlot(
    message: String,
    minHeight: Dp,
) {
    Box(
        modifier = Modifier.fillMaxWidth().heightIn(min = minHeight),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** 위 라벨 + 아래 값 두 줄. 위치 카드가 쓴다. */
@Composable
private fun HomeLabeledSlot(
    label: String,
    value: String,
) {
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .heightIn(min = HALF_CARD_SLOT_HEIGHT)
                .padding(vertical = Spacing.extraSmall),
        // 라벨 아래 값을 둔다(시안 간격 8 — 위아래 4 + 18 + 8 + 24 로 슬롯 58 을 꼭 채운다).
        verticalArrangement = Arrangement.spacedBy(Spacing.small),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

private fun HomeCalendarItem.timeText(): String =
    if (allDay) {
        "종일"
    } else {
        val start = SLOT_TIME_FORMAT.format(startAt.atZone(ZoneId.systemDefault()))
        val end = endAt?.let { SLOT_TIME_FORMAT.format(it.atZone(ZoneId.systemDefault())) }
        if (end == null) start else "$start ~ $end"
    }

/**
 * 일정 카드 내용의 **최소** 높이. 시간 18 + 간격 4 + 제목 24.
 *
 * 고정값으로 두지 않는다. 큰 글꼴(1.3배)에서는 두 줄이 더 커져, 고정하면 제목이 잘린다.
 */
private val CALENDAR_SLOT_HEIGHT = 46.dp

/** 위치·알림 반쪽 카드 내용의 **최소** 높이. 카드 전체는 144 다. 큰 글꼴에서는 내용만큼 늘어난다. */
private val HALF_CARD_SLOT_HEIGHT = 58.dp

/** 알림 슬롯의 앱 아이콘. 줄 높이(24)보다 작게 둬 글자와 같은 무게로 읽힌다(시안 20). */
private val NOTIFICATION_APP_ICON_SIZE = 20.dp

private val HOME_DATE_FORMAT: DateTimeFormatter = DateTimeFormatter.ofPattern("M월 d일 EEEE", Locale.KOREA)
private val SLOT_TIME_FORMAT: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm", Locale.KOREA)

/**
 * 위치 도트가 보는 상태.
 *
 * 공용 판정([DataPermissionState.statusOf])은 활동 인식까지 있어야 `GRANTED` 라 그대로 쓰면
 * **항상 허용을 다 해 준 사용자에게도 노란 도트**가 뜬다. 활동 인식은 이동수단 추론에만 쓰이고
 * 없으면 평균 속도로 보완하므로 수집 자체는 멀쩡하다 — 도트는 `항상 허용` 까지만 본다.
 */
private fun DataPermissionState.locationDotStatus(): DataSourceStatus =
    when (locationStep) {
        LocationPermissionStep.FOREGROUND -> DataSourceStatus.DENIED
        LocationPermissionStep.BACKGROUND -> DataSourceStatus.LIMITED
        LocationPermissionStep.ACTIVITY, LocationPermissionStep.GRANTED -> DataSourceStatus.GRANTED
    }
