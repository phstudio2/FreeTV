package com.phstudio.freetv.ui

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.widget.AppCompatImageView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.phstudio.freetv.R

class RegionsActivity : ListScreenActivity() {

    private val linkList = ArrayList<Triple<String, Int, String>>()
    private lateinit var customAdapter: ItemAdapter
    private val filteredLinkList = ArrayList<Triple<String, Int, String>>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.layout_country)

        val tvPrimary: TextView = findViewById(R.id.tvPrimary)
        tvPrimary.text = getString(R.string.regions)

        val ivDrawable: AppCompatImageView = findViewById(R.id.ivDrawable)
        ivDrawable.setImageResource(R.drawable.region)

        val recyclerView: RecyclerView = findViewById(R.id.rvCountry)
        customAdapter =
            ItemAdapter(filteredLinkList, object : ItemAdapter.OnItemClickListener {
                override fun onItemClick(position: Int) {
                    val (_, _, stringList2) = splitList(filteredLinkList)
                    val text = stringList2[position]
                    val parts = text.split(";")
                    sendActivity(parts[0], parts[1])
                }
            }, object : ItemAdapter.OnItemLongClickListener {
                override fun onItemLongClick(position: Int): Boolean {
                    val (_, _, stringList2) = splitList(filteredLinkList)
                    val text = stringList2[position]
                    val parts = text.split(";")
                    sendActivity(parts[0], parts[1])

                    return true
                }
            })

        val layoutManager = LinearLayoutManager(applicationContext)
        recyclerView.layoutManager = layoutManager
        recyclerView.adapter = customAdapter
        prepareItems()

        setupListControls(R.string.search_region, false) { filterList(it) }
    }

    @SuppressLint("NotifyDataSetChanged")
    private fun filterList(query: String?) {
        filteredLinkList.clear()
        if (query.isNullOrBlank()) {
            filteredLinkList.addAll(linkList)
        } else {
            filteredLinkList.addAll(linkList.filter {
                matchesSearch(it.first, query)
            })
        }
        customAdapter.notifyDataSetChanged()
    }

    private fun splitList(newsList: ArrayList<Triple<String, Int, String>>): Triple<ArrayList<String>, ArrayList<Int>, ArrayList<String>> {
        val stringList1 = ArrayList<String>()
        val intList = ArrayList<Int>()
        val stringList2 = ArrayList<String>()

        for (pair in newsList) {
            stringList1.add(pair.first)
            intList.add(pair.second)
            stringList2.add(pair.third)
        }
        return Triple(stringList1, intList, stringList2)
    }

    @SuppressLint("NotifyDataSetChanged")
    private fun prepareItems() {
        linkList.add(
            Triple(
                getString(R.string.africa),
                SelectionIcons.region("africa"),
                "africa;afr"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.americas),
                SelectionIcons.region("americas"),
                "americas;amer"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.arab_world),
                SelectionIcons.region("arab_world"),
                "arab_world;arab"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.asia),
                SelectionIcons.region("asia"),
                "asia;asia"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.asia_pacific),
                SelectionIcons.region("asia_pacific"),
                "asia_pacific;apac"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.asean),
                SelectionIcons.region("asean"),
                "asean;asean"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.balkan),
                SelectionIcons.region("balkan"),
                "balkan;balkan"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.benelux),
                SelectionIcons.region("benelux"),
                "benelux;benelux"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.caribbean),
                SelectionIcons.region("caribbean"),
                "caribbean;carib"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.central_america),
                SelectionIcons.region("central_america"),
                "central_america;cenamer"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.central_and_eastern_europe),
                SelectionIcons.region("central_and_eastern_europe"),
                "central_and_eastern_europe;cee"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.central_asia),
                SelectionIcons.region("central_asia"),
                "central_asia;cas"
            )
        )
        linkList.add(Triple(getString(R.string.central_europe), SelectionIcons.region("central_europe"), "central_europe;ceu"))
        linkList.add(
            Triple(
                getString(R.string.cis),
                SelectionIcons.region("cis"),
                "cis;cis"
            )
        )
        linkList.add(Triple(getString(R.string.east_africa), SelectionIcons.region("east_africa"), "east_africa;eaf"))
        linkList.add(Triple(getString(R.string.east_asia), SelectionIcons.region("east_asia"), "east_asia;eas"))
        linkList.add(
            Triple(
                getString(R.string.europe),
                SelectionIcons.region("europe"),
                "europe;eur"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.emea),
                SelectionIcons.region("emea"),
                "emea;emea"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.european_union),
                SelectionIcons.region("european_union"),
                "european_union;eu"
            )
        )
        linkList.add(Triple(getString(R.string.gulf_cooperation_council), SelectionIcons.region("gulf_cooperation_council"), "gulf_cooperation_council;gcc"))
        linkList.add(
            Triple(
                getString(R.string.hispanic_america),
                SelectionIcons.region("hispanic_america"),
                "hispanic_america;hispam"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.latin_america),
                SelectionIcons.region("latin_america"),
                "latin_america;latam"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.lac),
                SelectionIcons.region("lac"),
                "lac;lac"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.maghreb),
                SelectionIcons.region("maghreb"),
                "maghreb;maghreb"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.middle_east),
                SelectionIcons.region("middle_east"),
                "middle_east;mideast"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.mena),
                SelectionIcons.region("mena"),
                "mena;mena"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.nordics),
                SelectionIcons.region("nordics"),
                "nordics;nord"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.north_america),
                SelectionIcons.region("north_america"),
                "north_america;noram"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.northern_america),
                SelectionIcons.region("northern_america"),
                "northern_america;nam"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.northern_europe),
                SelectionIcons.region("northern_europe"),
                "northern_europe;neu"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.oceania),
                SelectionIcons.region("oceania"),
                "oceania;oce"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.south_america),
                SelectionIcons.region("south_america"),
                "south_america;southam"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.south_asia),
                SelectionIcons.region("south_asia"),
                "south_asia;sas"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.southeast_asia),
                SelectionIcons.region("southeast_asia"),
                "southeast_asia;sea"
            )
        )
        linkList.add(Triple(getString(R.string.southern_africa), SelectionIcons.region("southern_africa"), "southern_africa;saf"))
        linkList.add(
            Triple(
                getString(R.string.southern_europe),
                SelectionIcons.region("southern_europe"),
                "southern_europe;ser"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.sub_saharan_africa),
                SelectionIcons.region("sub_saharan_africa"),
                "sub_saharan_africa;ssa"
            )
        )
        linkList.add(Triple(getString(R.string.united_nations), SelectionIcons.region("united_nations"), "united_nations;un"))
        linkList.add(
            Triple(
                getString(R.string.west_africa),
                SelectionIcons.region("west_africa"),
                "west_africa;waf"
            )
        )
        linkList.add(Triple(getString(R.string.west_asia), SelectionIcons.region("west_asia"), "west_asia;was"))
        linkList.add(
            Triple(
                getString(R.string.western_europe),
                SelectionIcons.region("western_europe"),
                "western_europe;wer"
            )
        )

        linkList.add(Triple(getString(R.string.worldwide), SelectionIcons.region("worldwide"), "worldwide;ww"))
        filteredLinkList.addAll(linkList)
        customAdapter.notifyDataSetChanged()
    }

    @SuppressLint("DiscouragedApi")
    private fun sendActivity(country: String,code: String) {
        val intent = Intent(this, LinkActivity::class.java)
        intent.putExtra("type", "regions")
        intent.putExtra("country", code)
        intent.putExtra(
            "tvPrimary",
            getString(resources.getIdentifier(country, "string", packageName))
        )
        intent.putExtra("ivDrawable", SelectionIcons.region(country))
        startActivity(intent)
    }
}
