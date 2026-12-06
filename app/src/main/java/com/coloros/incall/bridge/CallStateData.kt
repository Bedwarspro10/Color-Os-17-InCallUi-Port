package com.coloros.incall.bridge

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class CallStateData(
    val callerName: String,
    val phoneNumber: String,
    val state: Int,
    val connectTimeMillis: Long,
    val isMuted: Boolean,
    val audioRoute: Int,
    val supportedRoutes: Int,
    val canHold: Boolean
) : Parcelable
