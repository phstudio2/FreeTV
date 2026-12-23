package com.phstudio.freetv.ui

import android.annotation.SuppressLint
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
                        prepareItemsNews()
                        getPublic("https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_zz_news_en.m3u8")
                        getPublic("https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_zz_news_ar.m3u8")
                        getPublic("https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_zz_news_es.m3u8")
                    }
                    "music" -> {
                        prepareItemsMusic()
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

    @SuppressLint("NotifyDataSetChanged")
    private fun prepareItemsNews() {
        val manualEntries = ArrayList<ChannelEntry>()
        manualEntries.add(
            ChannelEntry(
                "Al Jazeera English",
                "https://upload.wikimedia.org/wikipedia/en/thumb/8/8f/Al_Jazeera_Media_Network_Logo.svg/1280px-Al_Jazeera_Media_Network_Logo.svg.png",
                "https://live-hls-web-aje.getaj.net/AJE/index.m3u8"
            )
        )
        manualEntries.add(
            ChannelEntry(
                "Al Jazeera Arabic",
                "https://upload.wikimedia.org/wikipedia/en/thumb/8/8f/Al_Jazeera_Media_Network_Logo.svg/1280px-Al_Jazeera_Media_Network_Logo.svg.png",
                "https://live-hls-web-aja.getaj.net/AJA/02.m3u8"
            )
        )
        manualEntries.add(
            ChannelEntry(
                "DW English",
                "https://upload.wikimedia.org/wikipedia/commons/thumb/7/75/Deutsche_Welle_symbol_2012.svg/1280px-Deutsche_Welle_symbol_2012.svg.png",
                "https://dwamdstream102.akamaized.net/hls/live/2015525/dwstream102/index.m3u8"
            )
        )
        manualEntries.add(
            ChannelEntry(
                "DW German",
                "https://upload.wikimedia.org/wikipedia/commons/thumb/7/75/Deutsche_Welle_symbol_2012.svg/1280px-Deutsche_Welle_symbol_2012.svg.png",
                "https://dwamdstream106.akamaized.net/hls/live/2017965/dwstream106/index.m3u8"
            )
        )
        manualEntries.add(
            ChannelEntry(
                "DW German+",
                "https://upload.wikimedia.org/wikipedia/commons/thumb/7/75/Deutsche_Welle_symbol_2012.svg/1280px-Deutsche_Welle_symbol_2012.svg.png",
                "https://dwamdstream105.akamaized.net/hls/live/2015531/dwstream105/index.m3u8"
            )
        )
        manualEntries.add(
            ChannelEntry(
                "DW Spanish",
                "https://upload.wikimedia.org/wikipedia/commons/thumb/7/75/Deutsche_Welle_symbol_2012.svg/1280px-Deutsche_Welle_symbol_2012.svg.png",
                "https://dwamdstream104.akamaized.net/hls/live/2015530/dwstream104/index.m3u8"
            )
        )
        manualEntries.add(
            ChannelEntry(
                "DW Arabic",
                "https://upload.wikimedia.org/wikipedia/commons/thumb/7/75/Deutsche_Welle_symbol_2012.svg/1280px-Deutsche_Welle_symbol_2012.svg.png",
                "https://dwamdstream103.akamaized.net/hls/live/2015526/dwstream103/index.m3u8"
            )
        )
        manualEntries.add(
            ChannelEntry(
                "France 24 English",
                "https://upload.wikimedia.org/wikipedia/en/thumb/6/65/FRANCE_24_logo.svg/1024px-FRANCE_24_logo.svg.png",
                "https://www.youtube.com/c/FRANCE24English/live"
            )
        )
        manualEntries.add(
            ChannelEntry(
                "France 24 French",
                "https://upload.wikimedia.org/wikipedia/en/thumb/6/65/FRANCE_24_logo.svg/1024px-FRANCE_24_logo.svg.png",
                "https://www.youtube.com/c/FRANCE24/live"
            )
        )
        manualEntries.add(
            ChannelEntry(
                "France 24 Spanish",
                "https://upload.wikimedia.org/wikipedia/en/thumb/6/65/FRANCE_24_logo.svg/1024px-FRANCE_24_logo.svg.png",
                "https://www.youtube.com/watch?v=Y-IlMeCCtIg"
            )
        )
        manualEntries.add(
            ChannelEntry(
                "France 24 Arabic",
                "https://upload.wikimedia.org/wikipedia/en/thumb/6/65/FRANCE_24_logo.svg/1024px-FRANCE_24_logo.svg.png",
                "https://www.youtube.com/c/FRANCE24Arabic/live"
            )
        )
        manualEntries.add(
            ChannelEntry(
                "Euronews English",
                "https://upload.wikimedia.org/wikipedia/commons/thumb/9/9c/Euronews_2022.svg/1280px-Euronews_2022.svg.png",
                "https://www.youtube.com/watch?v=pykpO5kQJ98"
            )
        )
        manualEntries.add(
            ChannelEntry(
                "Euronews French",
                "https://upload.wikimedia.org/wikipedia/commons/thumb/9/9c/Euronews_2022.svg/1280px-Euronews_2022.svg.png",
                "https://www.youtube.com/watch?v=NiRIbKwAejk"
            )
        )
        manualEntries.add(
            ChannelEntry(
                "Euronews Spanish",
                "https://upload.wikimedia.org/wikipedia/commons/thumb/9/9c/Euronews_2022.svg/1280px-Euronews_2022.svg.png",
                "https://www.youtube.com/watch?v=O9mOtdZ-nSk"
            )
        )
        manualEntries.add(
            ChannelEntry(
                "Euronews Italian",
                "https://upload.wikimedia.org/wikipedia/commons/thumb/9/9c/Euronews_2022.svg/1280px-Euronews_2022.svg.png",
                "https://www.youtube.com/watch?v=pUcmpyynASM"
            )
        )
        manualEntries.add(
            ChannelEntry(
                "Euronews Russian",
                "https://upload.wikimedia.org/wikipedia/commons/thumb/9/9c/Euronews_2022.svg/1280px-Euronews_2022.svg.png",
                "https://www.youtube.com/watch?v=lwYzwdBiaho"
            )
        )
        manualEntries.add(
            ChannelEntry(
                "Euronews German",
                "https://upload.wikimedia.org/wikipedia/commons/thumb/9/9c/Euronews_2022.svg/1280px-Euronews_2022.svg.png",
                "https://www.youtube.com/watch?v=CQ3KsEbsYHs"
            )
        )
        manualEntries.add(
            ChannelEntry(
                "Euronews Portuguese",
                "https://upload.wikimedia.org/wikipedia/commons/thumb/9/9c/Euronews_2022.svg/1280px-Euronews_2022.svg.png",
                "https://www.youtube.com/watch?v=fLtn2L7OdeI"
            )
        )
        manualEntries.add(
            ChannelEntry(
                "Euronews Greek",
                "https://upload.wikimedia.org/wikipedia/commons/thumb/9/9c/Euronews_2022.svg/1280px-Euronews_2022.svg.png",
                "https://www.youtube.com/watch?v=uWIhV9gQClg"
            )
        )
        manualEntries.add(
            ChannelEntry(
                "Euronews Hungarian",
                "https://upload.wikimedia.org/wikipedia/commons/thumb/9/9c/Euronews_2022.svg/1280px-Euronews_2022.svg.png",
                "https://www.youtube.com/watch?v=jAn7L2Kt32U"
            )
        )
        manualEntries.add(
            ChannelEntry(
                "Africanews African",
                "https://upload.wikimedia.org/wikipedia/commons/d/d3/Africanews._alternative_logo_2016.png",
                "https://www.youtube.com/watch?v=NQjabLGdP5g"
            )
        )
        manualEntries.add(
            ChannelEntry(
                "Africanews French",
                "https://upload.wikimedia.org/wikipedia/commons/d/d3/Africanews._alternative_logo_2016.png",
                "https://www.youtube.com/watch?v=b6R9-7KZ8YM"
            )
        )
        manualEntries.add(
            ChannelEntry(
                "Sky News English",
                "https://upload.wikimedia.org/wikipedia/en/thumb/5/57/Sky_News_logo.svg/1024px-Sky_News_logo.svg.png",
                "https://www.youtube.com/watch?v=w9uJg68CV4g"
            )
        )

        appendEntries(CatalogStore.get(this).synchronize("internal:news", manualEntries))
        filterList(currentQuery)
    }

    @SuppressLint("NotifyDataSetChanged")
    private fun prepareItemsMusic() {
        val manualEntries = ArrayList<ChannelEntry>()
        manualEntries.add(
            ChannelEntry(
                "Afrobeats",
                "",
                "https://stream.ecable.tv/afrobeats/index.m3u8"
            )
        )
        manualEntries.add(
            ChannelEntry(
                "Artist Aloud",
                "",
                "https://live.hungama.com/linear/artist-aloud/playlist.m3u8" //nejde
            )
        )
        manualEntries.add(
            ChannelEntry(
                "88 Stereo",
                "",
                "http://k3.usastreams.com/CableLatino/88stereo/playlist.m3u8"
            )
        )
        manualEntries.add(
            ChannelEntry(
                "1HD Music Television",
                "",
                "http://103.199.161.254/Content/7smusic/Live/Channel(7smusic)/index.m3u8"
            )
        )
        manualEntries.add(
            ChannelEntry(
                "30A Music",
                "",
                "https://30a-tv.com/music.m3u8"
            )
        )
        manualEntries.add(
            ChannelEntry(
                "9XM",
                "",
                "https://d2q8p4pe5spbak.cloudfront.net/bpk-tv/9XM/9XM.isml/index.m3u8"
            )
        )
        manualEntries.add(
            ChannelEntry(
                "101 Tele Antequera",
                "",
                "https://limited38.todostreaming.es/live/101tv-AntequeraHD.m3u8"
            )
        )
        manualEntries.add(
            ChannelEntry(
                "A2i Music",
                "",
                "https://stream.sen-gt.com/A2iMusic/myStream/playlist.m3u8"
            )
        )
        manualEntries.add(
            ChannelEntry(
                "A Son de Salsa",
                "",
                "https://cloud01.mipaneltv.xyz/asondesalsa/asondesalsa/playlist.m3u8"
            )
        )
        manualEntries.add(
            ChannelEntry(
                "Activa TV",
                "",
                "https://streamtv.mediasector.es/hls/activatv/.m3u8"
            )
        )
        manualEntries.add(
            ChannelEntry(
                "Arabica TV",
                "",
                "http://istream.binarywaves.com:8081/hls/arabica/playlist.m3u8"
            )
        )
        manualEntries.add(
            ChannelEntry(
                "Baeble Music",
                "",
                "https://dai2.xumo.com/amagi_hls_data_xumo1212A-redboxbaeble/CDN/playlist.m3u8"
            )
        )
        manualEntries.add(
            ChannelEntry(
                "Baraza TV",
                "",
                "https://eco.streams.ovh/BarazaTV/BarazarazaTV/BarazaTV/playlist.m3u8"
            )
        )
        manualEntries.add(
            ChannelEntry(
                "Barbud Music",
                "",
                "https://raw.githubusercontent.com/taodicakhia/IPTV_Exception/master/channels/af/tolomusic.m3u8" //nejde
            )
        )
        manualEntries.add(
            ChannelEntry(
                "Beats Radio",
                "",
                "https://59537faa0729a.streamlock.net/beatsradio/beatsradio/playlist.m3u8"
            )
        )
        manualEntries.add(
            ChannelEntry(
                "Best Cable Más Cumbia",
                "",
                "https://tv.inka.net.pe/mascumbiatvonline/mascumbiatvonline/index.m3u8"
            )
        )
        manualEntries.add(
            ChannelEntry(
                "Best Cable Music",
                "",
                "https://tv.inka.net.pe/bestcablemusic/bestcablemusic/index.m3u8"
            )
        )
        manualEntries.add(
            ChannelEntry(
                "Bibel TV Musik",
                "",
                "http://bibeltv03.iptv-playoutcenter.de/bibeltv03/bibeltv03.stream_1/playlist.m3u8"
            )
        )
        manualEntries.add(
            ChannelEntry(
                "Carolina TV",
                "",
                "https://unlimited1-us.dps.live/carolinatv/carolinatv.smil/playlist.m3u8"
            )
        )
        manualEntries.add(
            ChannelEntry(
                "Dhamaal",
                "",
                "https://live.hungama.com/linear/dhamaal/playlist.m3u8"
            )
        )
        manualEntries.add(
            ChannelEntry(
                "Galáctica TV (Peru)",
                "",
                "https://pacific.direcnode.com:3715/hybrid/play.m3u8"
            )
        )
        manualEntries.add(
            ChannelEntry(
                "High Vision",
                "",
                "https://streamer1.connectto.com/HIGHVISION_WEB_1205/tracks-v1a1/mono.m3u8"
            )
        )
        manualEntries.add(
            ChannelEntry(
                "Huila TV",
                "",
                "https://plataformavideo.com:19360/8020/8020.m3u8"
            )
        )
        manualEntries.add(
            ChannelEntry(
                "Kadak Hits",
                "",
                "https://live.hungama.com/linear/kadak-hits/playlist.m3u8"
            )
        )
        manualEntries.add(
            ChannelEntry(
                "Kronehit",
                "",
                "https://bitcdn-kronehit.bitmovin.com/v2/hls/playlist.m3u8"
            )
        )
        manualEntries.add(
            ChannelEntry(
                "MBC FM",
                "",
                "ttps://mbcfm-riyadh-prod-dub.shahid.net/out/v1/69c8a03f507e422f99cf5c07291c9e3a/index.m3u8"
            )
        )
        manualEntries.add(
            ChannelEntry(
                "MCM Top",
                "",
                "http://ott-cdn.ucom.am/s49/index.m3u8"
            )
        )
        manualEntries.add(
            ChannelEntry(
                "MCN6 Music Channel",
                "",
                "https://5b464b69d264e.streamlock.net/Channels_live/ngrp:MelodyChannel_all/playlist.m3u8"
            )
        )
        manualEntries.add(
            ChannelEntry(
                "Mnet",
                "",
                "https://allanf181.github.io/adaptive-streams/streams/kr/Mnet.m3u8"
            )
        )
        manualEntries.add(
            ChannelEntry(
                "Óčko",
                "https://upload.wikimedia.org/wikipedia/commons/2/20/%C3%93%C4%8Dko_logo_2012.png",
                "https://ocko-live.ssl.cdn.cra.cz/channels/ocko/playlist.m3u8"
            )
        )
        manualEntries.add(
            ChannelEntry(
                "Óčko Expres",
                "https://upload.wikimedia.org/wikipedia/commons/2/2b/%C3%93%C4%8Dko_Expres_logo.png",
                "https://ocko-live.ssl.cdn.cra.cz/channels/ocko_expres/playlist.m3u8"
            )
        )
        manualEntries.add(
            ChannelEntry(
                "Óčko Gold",
                "https://upload.wikimedia.org/wikipedia/commons/b/b5/%C3%93%C4%8Dko_Star_logo.png",
                "https://ocko-live.ssl.cdn.cra.cz/channels/ocko_gold/playlist.m3u8"
            )
        )
        manualEntries.add(
            ChannelEntry(
                "Panorama FM",
                "",
                "https://shls-panoramafm-prod-dub.shahid.net/out/v1/66262e420d824475aaae794dc2d69f14/index.m3u8"
            )
        )
        manualEntries.add(
            ChannelEntry(
                "Pluto TV VEVO 2K",
                "",
                "https://service-stitcher.clusters.pluto.tv/v1/stitch/embed/hls/channel/5fd7bca3e0a4ee0007a38e8c/master.m3u8?advertisingId=channel&appName=rokuchannel&appVersion=1.0&bmodel=bm1&channel_id=channel&content=channel&content_rating=ROKU_ADS_CONTENT_RATING&content_type=livefeed&coppa=false&deviceDNT=1&deviceId=channel&deviceMake=rokuChannel&deviceModel=web&deviceType=rokuChannel&deviceVersion=1.0&embedPartner=rokuChannel&genre=ROKU_ADS_CONTENT_GENRE&is_lat=1&platform=web&rdid=channel&studio_id=viacom&tags=ROKU_CONTENT_TAGS"
            )
        )
        manualEntries.add(
            ChannelEntry(
                "Pluto TV VEVO 70's",
                "",
                "https://service-stitcher.clusters.pluto.tv/v1/stitch/embed/hls/channel/5f32f26bcd8aea00071240e5/master.m3u8?advertisingId=channel&appName=rokuchannel&appVersion=1.0&bmodel=bm1&channel_id=channel&content=channel&content_rating=ROKU_ADS_CONTENT_RATING&content_type=livefeed&coppa=false&deviceDNT=1&deviceId=channel&deviceMake=rokuChannel&deviceModel=web&deviceType=rokuChannel&deviceVersion=1.0&embedPartner=rokuChannel&genre=ROKU_ADS_CONTENT_GENRE&is_lat=1&platform=web&rdid=channel&studio_id=viacom&tags=ROKU_CONTENT_TAGS"
            )
        )
        manualEntries.add(
            ChannelEntry(
                "Pluto TV VEVO 90's",
                "",
                "https://service-stitcher.clusters.pluto.tv/v1/stitch/embed/hls/channel/5fd7bb1f86d94a000796e2c2/master.m3u8?advertisingId=channel&appName=rokuchannel&appVersion=1.0&bmodel=bm1&channel_id=channel&content=channel&content_rating=ROKU_ADS_CONTENT_RATING&content_type=livefeed&coppa=false&deviceDNT=1&deviceId=channel&deviceMake=rokuChannel&deviceModel=web&deviceType=rokuChannel&deviceVersion=1.0&embedPartner=rokuChannel&genre=ROKU_ADS_CONTENT_GENRE&is_lat=1&platform=web&rdid=channel&studio_id=viacom&tags=ROKU_CONTENT_TAGS"
            )
        )
        manualEntries.add(
            ChannelEntry(
                "Pluto TV VEVO Country",
                "",
                "https://service-stitcher.clusters.pluto.tv/v1/stitch/embed/hls/channel/5da0d75e84830900098a1ea0/master.m3u8?advertisingId=channel&appName=rokuchannel&appVersion=1.0&bmodel=bm1&channel_id=channel&content=channel&content_rating=ROKU_ADS_CONTENT_RATING&content_type=livefeed&coppa=false&deviceDNT=1&deviceId=channel&deviceMake=rokuChannel&deviceModel=web&deviceType=rokuChannel&deviceVersion=1.0&embedPartner=rokuChannel&genre=ROKU_ADS_CONTENT_GENRE&is_lat=1&platform=web&rdid=channel&studio_id=viacom&tags=ROKU_CONTENT_TAGS"
            )
        )
        manualEntries.add(
            ChannelEntry(
                "Pluto TV VEVO R&B",
                "",
                "https://service-stitcher.clusters.pluto.tv/v1/stitch/embed/hls/channel/5da0d83f66c9700009b96d0e/master.m3u8?advertisingId=channel&appName=rokuchannel&appVersion=1.0&bmodel=bm1&channel_id=channel&content=channel&content_rating=ROKU_ADS_CONTENT_RATING&content_type=livefeed&coppa=false&deviceDNT=1&deviceId=channel&deviceMake=rokuChannel&deviceModel=web&deviceType=rokuChannel&deviceVersion=1.0&embedPartner=rokuChannel&genre=ROKU_ADS_CONTENT_GENRE&is_lat=1&platform=web&rdid=channel&studio_id=viacom&tags=ROKU_CONTENT_TAGS"
            )
        )
        manualEntries.add(
            ChannelEntry(
                "Pluto TV VEVO Reggeaton & Trap",
                "",
                "https://service-stitcher.clusters.pluto.tv/v1/stitch/embed/hls/channel/5f32f397795b750007706448/master.m3u8?advertisingId=channel&appName=rokuchannel&appVersion=1.0&bmodel=bm1&channel_id=channel&content=channel&content_rating=ROKU_ADS_CONTENT_RATING&content_type=livefeed&coppa=false&deviceDNT=1&deviceId=channel&deviceMake=rokuChannel&deviceModel=web&deviceType=rokuChannel&deviceVersion=1.0&embedPartner=rokuChannel&genre=ROKU_ADS_CONTENT_GENRE&is_lat=1&platform=web&rdid=channel&studio_id=viacom&tags=ROKU_CONTENT_TAGS"
            )
        )
        manualEntries.add(
            ChannelEntry(
                "PMC",
                "",
                "https://hls.pmchd.live/hls/stream.m3u8"
            )
        )
        manualEntries.add(
            ChannelEntry(
                "Rotana Khalijia",
                "",
                "https://shls-rotanakhalijia-prod-dub.shahid.net/out/v1/a639fd49db684f1b8c063d398101a888/index.m3u8"
            )
        )
        manualEntries.add(
            ChannelEntry(
                "Rotana Music",
                "",
                "https://rotanastudios-rotanamusic-1-eu.xiaomi.wurl.tv/playlist.m3u8"
            )
        )
        manualEntries.add(
            ChannelEntry(
                "RTV Vida",
                "",
                "https://vidartv2.todostreaming.es/live/radiovida-emisiontvhd.m3u8"
            )
        )
        manualEntries.add(
            ChannelEntry(
                "The Country Network 4K",
                "",
                "https://endpnt.com/hls/tcn4k/playlist.m3u8"
            )
        )
        manualEntries.add(
            ChannelEntry(
                "The Retro Channel",
                "",
                "https://5fd5567570c0e.streamlock.net/theretrochannel/stream/playlist.m3u8"
            )
        )
        manualEntries.add(
            ChannelEntry(
                "Trace Urban (Australia)",
                "",
                "https://lightning-traceurban-samsungau.amagi.tv/playlist.m3u8"
            )
        )
        manualEntries.add(
            ChannelEntry(
                "Vevo 80s",
                "",
                "https://dai2.xumo.com/amagi_hls_data_xumo1212A-redboxvevo80s/CDN/playlist.m3u8"
            )
        )
        manualEntries.add(
            ChannelEntry(
                "Vevo Hip Hop",
                "",
                "https://5dcc6a54d90e8c5dc4345c16-s-4.ssai.zype.com/5dcc6a54d90e8c5dc4345c16-s-4/manifest.m3u8"
            )
        )
        manualEntries.add(
            ChannelEntry(
                "Vevo Latino",
                "",
                "https://5dcc6a9f1621dc5dd511ca14-s-5.ssai.zype.com/5dcc6a9f1621dc5dd511ca14-s-5/manifest.m3u8"
            )
        )
        manualEntries.add(
            ChannelEntry(
                "Vevo Pop Europe",
                "",
                "https://5f3491c50b093e00015a3c4c-samsung.eu.ssai.zype.com/5f3491c50b093e00015a3c4c_samsung_eu/manifest.m3u8"
            )
        )
        manualEntries.add(
            ChannelEntry(
                "Wanasah",
                "",
                "https://shls-wanasah-prod-dub.shahid.net/out/v1/c84ef3128e564b74a6a796e8b6287de6/index.m3u8"
            )
        )
        manualEntries.add(
            ChannelEntry(
                "Матур ТВ",
                "",
                "https://public.streaming.matur-tv.ru/hls/h264_aac/stream.m3u8"
            )
        )
        manualEntries.add(
            ChannelEntry(
                "ТНТ Music",
                "",
                "http://83.222.205.65:8080/tntmusic/index.m3u8"
            )
        )

        appendEntries(CatalogStore.get(this).synchronize("internal:music", manualEntries))
        filterList(currentQuery)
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
