package com.phstudio.freetv.ui

import android.content.res.Resources
import androidx.core.os.ConfigurationCompat
import java.util.Locale

internal val Resources.displayLocale: Locale
    get() = ConfigurationCompat.getLocales(configuration)[0] ?: Locale.getDefault()
