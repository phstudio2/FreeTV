package com.phstudio.freetv.ui

import android.content.Intent
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.widget.AppCompatImageView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.phstudio.freetv.R
import com.phstudio.freetv.favorite.Database
import com.phstudio.freetv.player.HTMLActivity
import com.phstudio.freetv.player.PlayerActivity
import com.phstudio.freetv.player.PlaybackMetadata
import java.net.URL
import java.util.concurrent.Executors
import java.net.HttpURLConnection
import com.phstudio.freetv.playlist.ChannelEntry
import com.phstudio.freetv.data.CatalogStore
import com.phstudio.freetv.playlist.M3uParser

class LinkActivity : ListScreenActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.layout_country)

        val type = intent.getStringExtra("type")

        val country = intent.getStringExtra("country")

        val tvPrimary: TextView = findViewById(R.id.tvPrimary)
        tvPrimary.text = intent.getStringExtra("tvPrimary")

        val ivDrawable: AppCompatImageView = findViewById(R.id.ivDrawable)
        val image = intent.getIntExtra("ivDrawable", 0)
        if (image != 0) {
            ivDrawable.setImageDrawable(SelectionHeaderIcon.create(this, type, image))
        } else {
            ivDrawable.setImageResource(0)
        }


        val recyclerView: RecyclerView = findViewById(R.id.rvCountry)
        customAdapter =
            ItemAdapter2(
                this@LinkActivity,
                filteredLinkList,
                object : ItemAdapter2.OnItemClickListener {
                    override fun onItemClick(position: Int) {
                        val entry = filteredLinkList[position].entry
                        val name = entry.name
                        val url = entry.streamUrl
                        if (url.contains("https://www.youtube.com")) {
                            val intent = Intent(this@LinkActivity, HTMLActivity::class.java)
                            intent.putExtra("Url", url)
                            startActivity(intent)
                        } else {
                            val intent = Intent(this@LinkActivity, PlayerActivity::class.java)
                            PlaybackMetadata.put(intent, entry.provider, entry.requestHeaders, entry.mimeType)
                            intent.putExtra("Name", name)
                            intent.putExtra("Url", url)
                            startActivity(intent)
                        }

                    }
                }, object : ItemAdapter2.OnItemLongClickListener {
                    override fun onItemLongClick(position: Int): Boolean {
                        val entry = filteredLinkList[position].entry
                        favorite(entry)

                        return true
                    }
                })

        val layoutManager = LinearLayoutManager(applicationContext)
        recyclerView.layoutManager = layoutManager
        recyclerView.adapter = customAdapter
        // Rows arrive from several playlists; do not fade existing rows on updates.
        recyclerView.itemAnimator = null

        setupListControls(R.string.search_channel, true) { filterList(it) }

        when (type) {
            "countries" -> {
                val code = intent.getStringExtra("code")
                getPublic("https://iptv-org.github.io/iptv/countries/$code.m3u")
                if (!intent.getBooleanExtra("iptvOnly", false)) {
                    val freeTvCountry = if (country == "south_korea") "korea" else country
                    getPublic("https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_$freeTvCountry.m3u8")
                }
                if (country == "germany") {
                    getPublic("https://raw.githubusercontent.com/jnk22/kodinerds-iptv/master/iptv/kodi/kodi_tv.m3u")
                }
            }
            "categories" -> {
                getPublic("https://iptv-org.github.io/iptv/categories/$country.m3u")
                when (country) {
                    "news" -> {
                        getPublic("https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_zz_news_en.m3u8")
                        getPublic("https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_zz_news_ar.m3u8")
                        getPublic("https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_zz_news_es.m3u8")
                    }
                    "music" -> {
                        getPublic("https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_zz_music_en.m3u8")
                    }
                    "documentary" -> {
                        getPublic("https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_zz_documentaries_ar.m3u8")
                        getPublic("https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_zz_documentaries_en.m3u8")
                    }
                    "entertainment" -> getPublic("https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_zz_vod_it.m3u8")
                    "movies" -> getPublic("https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_zz_movies.m3u8")
                }
            }
            "regions" -> getPublic("https://iptv-org.github.io/iptv/regions/$country.m3u")
            "languages" -> getPublic("https://iptv-org.github.io/iptv/languages/$country.m3u")
        }
        sourcesScheduled = true
        filterList(currentQuery)
    }

    private val filteredLinkList = ArrayList<ChannelRow>()

    private fun filterList(query: String?) {
        currentQuery = query
        val old = filteredLinkList.toList()
        val next = linkList.filter { row ->
            matchesSearch(row.entry.name, query) &&
                (selectedCategories.isEmpty() || row.categoryIds.any { it in selectedCategories })
        }
        val changes = DiffUtil.calculateDiff(object : DiffUtil.Callback() {
            override fun getOldListSize() = old.size
            override fun getNewListSize() = next.size
            // Entries are immutable and retained by linkList. Reference identity preserves
            // duplicate occurrences as well as existing rows when another source is appended.
            override fun areItemsTheSame(oldPosition: Int, newPosition: Int) = old[oldPosition] === next[newPosition]
            override fun areContentsTheSame(oldPosition: Int, newPosition: Int) = old[oldPosition] == next[newPosition]
        }, false)
        filteredLinkList.clear()
        filteredLinkList.addAll(next)
        changes.dispatchUpdatesTo(customAdapter)
        updateListState(next.isEmpty())
    }

    private val loader = Executors.newSingleThreadExecutor()
    private var currentQuery: String? = null
    private var pendingRequests = 0
    private var sourcesScheduled = false
    @Volatile private var destroyed = false

    private fun getPublic(streamURL: String) {
        pendingRequests++
        loader.execute {
            var connection: HttpURLConnection? = null
            var entries: List<ChannelEntry>? = null
            try {
                connection = URL(streamURL).openConnection() as HttpURLConnection
                connection.connectTimeout = 15000
                connection.readTimeout = 15000
                val parsed = connection.inputStream.bufferedReader(Charsets.UTF_8).use {
                    M3uParser.parse(it.readText())
                }
                entries = CatalogStore.get(applicationContext).synchronize(streamURL, parsed)
            } catch (_: Exception) {
                android.util.Log.w("Playlist", "Playlist download failed")
            } finally {
                connection?.disconnect()
                runOnUiThread {
                    if (!destroyed) {
                        entries?.let(::appendEntries)
                        pendingRequests--
                        filterList(currentQuery)
                    }
                }
            }
        }
    }

    private fun updateListState(filteredEmpty: Boolean) {
        val hasFilters = !currentQuery.isNullOrBlank() || selectedCategories.isNotEmpty()
        val offline = sourcesScheduled && !isOnline()
        val noChannels = sourcesScheduled && pendingRequests == 0 && linkList.isEmpty()
        val loading = sourcesScheduled && pendingRequests > 0 && linkList.isEmpty() && !offline
        findViewById<View>(R.id.rvCountry).visibility = if (offline || noChannels || loading) View.INVISIBLE else View.VISIBLE
        findViewById<View>(R.id.listLoading).visibility = if (loading) View.VISIBLE else View.GONE
        when {
            loading -> hideListMessage()
            offline -> showListMessage(
                R.drawable.ic_empty_offline,
                R.string.list_no_internet,
                R.string.list_no_internet_message
            )
            noChannels -> showListMessage(
                R.drawable.ic_empty_channels,
                R.string.list_no_channels,
                R.string.list_no_channels_message
            )
            filteredEmpty && hasFilters -> showEmptyResults(true)
            else -> hideListMessage()
        }
    }

    private fun isOnline(): Boolean {
        val manager = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) {
            @Suppress("DEPRECATION")
            return manager.activeNetworkInfo?.isConnected == true
        }
        val network = manager.activeNetwork ?: return false
        val capabilities = manager.getNetworkCapabilities(network) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }

    override fun onDestroy() {
        destroyed = true
        loader.shutdownNow()
        super.onDestroy()
    }

    private val linkList = ArrayList<ChannelRow>()

    private fun appendEntries(entries: List<ChannelEntry>) {
        val fallback = intent.getStringExtra("country").takeIf { intent.getStringExtra("type") == "categories" }
        linkList.addAll(entries.map { ChannelRow.from(it, fallback) })
        linkList.sortBy { row ->
            when (row.entry.provider) {
                "iptv-org" -> 0
                "free-tv" -> 1
                else -> 2
            }
        }
        updateCategories(linkList.flatMap { it.categoryTags })
    }

    private lateinit var customAdapter: ItemAdapter2
    private fun favorite(entry: ChannelEntry) {
        val db = Database(this, null)
        db.writeToDb(entry.name, entry.previousLogoUrl.ifBlank { entry.logoUrl }, entry.streamUrl,
            entry.requestHeaders, entry.mimeType, entry.provider, entry.playlist, entry.catalogIdentity, entry.logoUrl)
        db.close()
        Toast.makeText(this, getString(R.string.addedToFav), Toast.LENGTH_SHORT).show()
    }
}
