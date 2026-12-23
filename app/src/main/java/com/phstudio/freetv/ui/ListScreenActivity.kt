package com.phstudio.freetv.ui

import android.os.Bundle
import android.content.Context
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.phstudio.freetv.R
import java.text.Normalizer
import java.util.Locale

/** Shared transient controls; each new activity starts unrestricted. */
open class ListScreenActivity : AppCompatActivity() {
    companion object {
        private val DIACRITICS = Regex("\\p{M}+")
    }

    protected val selectedCategories = linkedSetOf<String>()
    private var panel = ""
    private var query = ""
    private var available = emptyList<ChannelCategory>()
    private lateinit var search: SearchView
    private lateinit var changed: (String?) -> Unit
    private var filters = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        panel = savedInstanceState?.getString("list.panel").orEmpty()
        query = savedInstanceState?.getString("list.query").orEmpty()
        selectedCategories.addAll(savedInstanceState?.getStringArrayList("list.categories").orEmpty())
    }

    protected fun matchesSearch(value: String, query: String?): Boolean {
        if (query.isNullOrBlank()) return true
        fun normalized(text: String) = DIACRITICS.replace(
            Normalizer.normalize(text, Normalizer.Form.NFD),
            "",
        ).lowercase(Locale.ROOT)
        return normalized(value).contains(normalized(query))
    }

    protected fun setupListControls(hint: Int, hasFilters: Boolean = false, onChange: (String?) -> Unit) {
        filters = hasFilters
        changed = onChange
        search = findViewById(R.id.svCountry)
        search.setIconifiedByDefault(false)
        search.queryHint = getString(hint)
        search.findViewById<EditText>(androidx.appcompat.R.id.search_src_text).apply {
            setTextColor(ContextCompat.getColor(context, R.color.primary_text))
            setHintTextColor(ContextCompat.getColor(context, R.color.primary_text))
        }
        search.setQuery(query, false)
        search.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(text: String?) = false
            override fun onQueryTextChange(text: String?): Boolean {
                query = text.orEmpty()
                updateActions()
                changed(query)
                return true
            }
        })
        findViewById<View>(R.id.searchAction).setOnClickListener { toggle("search") }
        findViewById<View>(R.id.filterAction).apply {
            visibility = if (filters) View.VISIBLE else View.GONE
            setOnClickListener { toggle("filters") }
        }
        findViewById<View>(R.id.resetFilters).setOnClickListener {
            selectedCategories.clear()
            query = ""
            search.setQuery("", false)
            rebuildChips()
            updateActions()
            changed(query)
        }
        renderPanel(false)
        rebuildChips()
        changed(query)
    }

    internal fun updateCategories(categories: List<ChannelCategory>) {
        val distinct = categories.distinctBy { it.id }
        val byId = distinct.associateBy { it.id }
        val next = ChannelRow.knownCategoryIds.mapNotNull(byId::get) +
            distinct.filter { it.id !in ChannelRow.knownCategoryIds }
        if (next != available) { available = next; rebuildChips() }
    }

    protected fun showEmptyResults(empty: Boolean) {
        val filtered = query.isNotBlank() || selectedCategories.isNotEmpty()
        if (empty && filtered) {
            showListMessage(R.drawable.ic_empty_channels, R.string.list_no_results, showReset = true)
        } else {
            hideListMessage()
        }
    }

    protected fun showListMessage(icon: Int, title: Int, message: Int = 0, showReset: Boolean = false) {
        findViewById<ImageView>(R.id.listEmptyIcon).setImageResource(icon)
        findViewById<TextView>(R.id.listEmptyTitle).setText(title)
        findViewById<TextView>(R.id.listEmptyMessage).apply {
            visibility = if (message == 0) View.GONE else View.VISIBLE
            if (message != 0) setText(message)
        }
        findViewById<View>(R.id.resetFilters).visibility = if (showReset) View.VISIBLE else View.GONE
        findViewById<View>(R.id.listEmpty).visibility = View.VISIBLE
    }

    protected fun hideListMessage() {
        findViewById<View>(R.id.listEmpty).visibility = View.GONE
    }

    private fun rebuildChips() {
        if (!filters) return
        val group = findViewById<ChipGroup>(R.id.categoryFilters)
        group.removeAllViews()
        findViewById<View>(R.id.noCategories).visibility = if (available.isEmpty()) View.VISIBLE else View.GONE
        (listOf(ChannelCategory("", "All")) + available).forEach { category ->
            val id = category.id
            group.addView(Chip(this).apply {
                text = category.name
                isCheckable = true
                ChannelCategoryStyle.applyToFilter(this, id)
                isChecked = if (id.isEmpty()) selectedCategories.isEmpty() else id in selectedCategories
                setOnClickListener {
                    if (id.isEmpty()) selectedCategories.clear()
                    else if (isChecked) selectedCategories.add(id) else selectedCategories.remove(id)
                    // Keep the focused chip attached during keyboard/D-pad interaction.
                    for (i in 0 until group.childCount) {
                        (group.getChildAt(i) as Chip).isChecked = if (i == 0) selectedCategories.isEmpty() else available[i - 1].id in selectedCategories
                    }
                    updateActions()
                    changed(query)
                }
            })
        }
    }

    private fun toggle(next: String) {
        panel = if (panel == next) "" else next
        renderPanel(true)
    }

    private fun renderPanel(userAction: Boolean) {
        search.visibility = if (panel == "search") View.VISIBLE else View.GONE
        findViewById<View>(R.id.filterPanel).visibility = if (filters && panel == "filters") View.VISIBLE else View.GONE
        val keyboard = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        if (panel == "search" && userAction) {
            search.requestFocus()
            search.post { keyboard.showSoftInput(search.findViewById<EditText>(androidx.appcompat.R.id.search_src_text), InputMethodManager.SHOW_IMPLICIT) }
        } else if (panel != "search") {
            search.clearFocus()
            keyboard.hideSoftInputFromWindow(search.windowToken, 0)
        }
        updateActions()
    }

    private fun updateActions() {
        listOf(Triple(R.id.searchAction, "search", query.isNotBlank()), Triple(R.id.filterAction, "filters", selectedCategories.isNotEmpty())).forEach { (id, name, active) ->
            findViewById<ImageButton>(id).apply {
                isSelected = active
                ViewCompat.setStateDescription(this, getString(if (active) R.string.list_active else R.string.list_inactive) + ", " + getString(if (panel == name) R.string.list_expanded else R.string.list_collapsed))
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putString("list.panel", panel)
        outState.putString("list.query", query)
        outState.putStringArrayList("list.categories", ArrayList(selectedCategories))
        super.onSaveInstanceState(outState)
    }
}
