package com.codea1.worktrack

import android.content.Context
import java.time.Month

class AppCommonsUtils {
    companion object {
        fun getMonthName(context: Context, month: Month): String {
            return when (month) {
                Month.JANUARY -> context.getString(R.string.january)
                Month.FEBRUARY -> context.getString(R.string.february)
                Month.MARCH -> context.getString(R.string.march)
                Month.APRIL -> context.getString(R.string.april)
                Month.MAY -> context.getString(R.string.may)
                Month.JUNE -> context.getString(R.string.june)
                Month.JULY -> context.getString(R.string.july)
                Month.AUGUST -> context.getString(R.string.august)
                Month.SEPTEMBER -> context.getString(R.string.september)
                Month.OCTOBER -> context.getString(R.string.october)
                Month.NOVEMBER -> context.getString(R.string.november)
                Month.DECEMBER -> context.getString(R.string.december)
            }
        }
    }

}