package com.phstudio.freetv.ui

import android.annotation.SuppressLint
import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.widget.SearchView
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.phstudio.freetv.R
import java.text.Normalizer
import java.util.Locale

/** Shared transient controls; each new activity starts unrestricted. */
open class ListScreenActivity : EdgeToEdgeActivity() {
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

    private fun normalized(text: String) = DIACRITICS.replace(
        Normalizer.normalize(text, Normalizer.Form.NFD), ""
    ).lowercase(Locale.ROOT)

    // These letters have no combining marks to strip with NFD.
    private fun selectionAlias(text: String) = normalized(text)
        .replace('ł', 'l').replace("œ", "oe").replace("ß", "ss")

    protected fun matchesSearch(value: String, query: String?) =
        query.isNullOrBlank() || normalized(value).contains(normalized(query))

    @SuppressLint("NotifyDataSetChanged")
    internal fun setupSelection(type: String, title: Int, icon: Int, hint: Int, items: List<SelectionItem>) {
        setContentView(R.layout.layout_country)
        findViewById<TextView>(R.id.tvPrimary).setText(title)
        findViewById<ImageView>(R.id.ivDrawable).setImageResource(icon)

        // English comes from the base values/ resources. This lookup never switches the
        // app locale or requires a language split.
        @SuppressLint("AppBundleLocaleChanges")
        val english = createConfigurationContext(Configuration().apply { setLocale(Locale.ENGLISH) })
        val aliases = items.associateWith {
            selectionAlias(getString(it.title)) to selectionAlias(english.getString(it.title))
        }
        val visible = ArrayList<SelectionItem>()
        val adapter = ItemAdapter(visible, type) { item ->
            val key = item.playlist.substringBefore(';')
            val code = item.playlist.substringAfter(';')
            startActivity(Intent(this, LinkActivity::class.java).apply {
                putExtra("type", type)
                if (type == "countries") {
                    putExtra("country", key)
                    putExtra("code", code)
                    putExtra("iptvOnly", AddedCountries.contains(key))
                } else {
                    putExtra("country", code)
                }
                putExtra("titleRes", item.title)
                putExtra("ivDrawable", item.icon)
            })
        }
        findViewById<RecyclerView>(R.id.rvCountry).apply {
            layoutManager = LinearLayoutManager(context)
            this.adapter = adapter
        }
        setupListControls(hint) { query ->
            val term = selectionAlias(query.orEmpty().trim())
            visible.clear()
            items.filterTo(visible) {
                val (localName, englishName) = aliases.getValue(it)
                term in localName || term in englishName
            }
            adapter.notifyDataSetChanged()
        }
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
        val next = CategoryLabels.knownIds.mapNotNull(byId::get) +
            distinct.filter { it.id !in CategoryLabels.knownIds }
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
        (listOf(ChannelCategory("", "")) + available).forEach { category ->
            val id = category.id
            group.addView(Chip(this).apply {
                text = CategoryLabels.resolve(context, category)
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
        val controller = WindowCompat.getInsetsController(window, search)
        if (panel == "search" && userAction) {
            search.requestFocus()
            controller.show(WindowInsetsCompat.Type.ime())
        } else if (panel != "search") {
            search.clearFocus()
            controller.hide(WindowInsetsCompat.Type.ime())
        }
        updateActions()
    }

    private fun updateActions() {
        listOf(Triple(R.id.searchAction, "search", query.isNotBlank()), Triple(R.id.filterAction, "filters", selectedCategories.isNotEmpty())).forEach { (id, name, active) ->
            findViewById<ImageButton>(id).apply {
                isSelected = active
                val state = getString(if (active) R.string.list_active else R.string.list_inactive)
                val visibility = getString(if (panel == name) R.string.list_expanded else R.string.list_collapsed)
                ViewCompat.setStateDescription(this, "$state, $visibility")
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
