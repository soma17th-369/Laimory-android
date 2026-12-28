package com.soma369.laimory.core.util

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper

/** 이 컨텍스트가 감싼 Activity. Activity 위가 아니면(미리보기 · 서비스) null 이다. */
tailrec fun Context.findActivity(): Activity? =
    when (this) {
        is Activity -> this
        is ContextWrapper -> baseContext.findActivity()
        else -> null
    }
