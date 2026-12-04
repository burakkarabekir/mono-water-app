package com.bksd.mono.water.domain

import kotlinx.coroutines.flow.Flow

fun interface TodaySource {
    fun today(): Flow<String>
}
