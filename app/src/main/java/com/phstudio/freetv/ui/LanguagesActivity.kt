package com.phstudio.freetv.ui

import android.os.Bundle
import com.phstudio.freetv.R

class LanguagesActivity : ListScreenActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setupSelection(
            "languages", R.string.languages, R.drawable.language, R.string.search_language, LanguageCatalog.entries
        )
    }
}
