package com.codea1.worktrack.di

import android.content.Context
import android.text.format.DateFormat
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import jakarta.inject.Named
import java.time.format.DateTimeFormatter

@Module
@InstallIn(SingletonComponent::class)
object UtilsModule {
    @Provides
    fun provideDateFormatter(@ApplicationContext context: Context): DateTimeFormatter {
        val dateOrder = DateFormat.getDateFormatOrder(context)
        dateOrder.map {
            when (it) {
                'd' -> "dd"
                'M' -> "MM"
                'y' -> "yyyy"
                else -> it
            }
        }
        return DateTimeFormatter.ofPattern(dateOrder.joinToString("/"))
    }
}