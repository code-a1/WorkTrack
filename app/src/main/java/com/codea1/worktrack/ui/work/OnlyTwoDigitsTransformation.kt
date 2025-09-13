package com.codea1.worktrack.ui.work

import android.text.TextUtils
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldBuffer

class OnlyTwoDigitsTransformation : InputTransformation {
    override fun TextFieldBuffer.transformInput() {
        val posPeriod = TextUtils.indexOf(asCharSequence(), '.')
        val posComma = TextUtils.indexOf(asCharSequence(), ',')

        if (posPeriod != TextUtils.lastIndexOf(asCharSequence(), '.'))
            revertAllChanges()

        if (posComma != TextUtils.lastIndexOf(asCharSequence(), ','))
            revertAllChanges()

        if (posComma != -1 && posPeriod != -1)
            revertAllChanges()

        val pos = if (posPeriod != -1) {
            posPeriod
        } else {
            posComma
        }
        if (pos != -1 && pos < (length - 3))
            revertAllChanges()
    }
}