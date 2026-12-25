package com.phstudio.freetv.ui

import android.os.Bundle
import com.phstudio.freetv.R

class CategoriesActivity : ListScreenActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setupSelection("categories", R.string.categories, R.drawable.category, R.string.search_category, CategoryLabels.items)
    }
}
