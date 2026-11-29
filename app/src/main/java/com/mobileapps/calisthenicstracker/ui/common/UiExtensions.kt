package com.mobileapps.calisthenicstracker.ui.common

import android.content.Context
import com.mobileapps.calisthenicstracker.R

fun Context.targetLabel(target: Int, isTimed: Boolean): String =
    getString(if (isTimed) R.string.target_seconds else R.string.target_reps, target)
