package com.soma369.laimory.core.domain.model.analytics

/**
 * 튜토리얼이 어디서 시작됐는지. [entryMode] 를 더 잘게 나눈 것이라 둘은 어긋날 수 없다.
 */
enum class AnalyticsTutorialEntryPoint(
    val entryMode: AnalyticsTutorialEntryMode,
) {
    /** 봤다는 기록이 없어 저절로 떴다. */
    AUTO(AnalyticsTutorialEntryMode.FIRST_RUN),

    /** 설정 `사용 방법 › 처음부터 따라 하기`. 홈 회차와 그 뒤 초안에서 이어지는 타임라인 회차가 모두 여기다. */
    SETTINGS_FULL(AnalyticsTutorialEntryMode.REPLAY),

    /** 설정 `사용 방법 › 홈 화면 둘러보기`. */
    SETTINGS_HOME(AnalyticsTutorialEntryMode.REPLAY),

    /** 설정 `사용 방법 › 타임라인 편집 둘러보기`. */
    SETTINGS_TIMELINE(AnalyticsTutorialEntryMode.REPLAY),
}
