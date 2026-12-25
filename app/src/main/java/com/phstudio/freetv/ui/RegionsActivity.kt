package com.phstudio.freetv.ui

import android.os.Bundle
import com.phstudio.freetv.R

class RegionsActivity : ListScreenActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setupSelection("regions", R.string.regions, R.drawable.region, R.string.search_region, items)
    }

    private val items = listOf(
        SelectionItem(R.string.africa, SelectionIcons.region("africa"), "africa;afr"),
        SelectionItem(R.string.americas, SelectionIcons.region("americas"), "americas;amer"),
        SelectionItem(R.string.arab_world, SelectionIcons.region("arab_world"), "arab_world;arab"),
        SelectionItem(R.string.asia, SelectionIcons.region("asia"), "asia;asia"),
        SelectionItem(R.string.asia_pacific, SelectionIcons.region("asia_pacific"), "asia_pacific;apac"),
        SelectionItem(R.string.asean, SelectionIcons.region("asean"), "asean;asean"),
        SelectionItem(R.string.balkan, SelectionIcons.region("balkan"), "balkan;balkan"),
        SelectionItem(R.string.benelux, SelectionIcons.region("benelux"), "benelux;benelux"),
        SelectionItem(R.string.caribbean, SelectionIcons.region("caribbean"), "caribbean;carib"),
        SelectionItem(R.string.central_america, SelectionIcons.region("central_america"), "central_america;cenamer"),
        SelectionItem(R.string.central_and_eastern_europe, SelectionIcons.region("central_and_eastern_europe"), "central_and_eastern_europe;cee"),
        SelectionItem(R.string.central_asia, SelectionIcons.region("central_asia"), "central_asia;cas"),
        SelectionItem(R.string.central_europe, SelectionIcons.region("central_europe"), "central_europe;ceu"),
        SelectionItem(R.string.cis, SelectionIcons.region("cis"), "cis;cis"),
        SelectionItem(R.string.east_africa, SelectionIcons.region("east_africa"), "east_africa;eaf"),
        SelectionItem(R.string.east_asia, SelectionIcons.region("east_asia"), "east_asia;eas"),
        SelectionItem(R.string.europe, SelectionIcons.region("europe"), "europe;eur"),
        SelectionItem(R.string.emea, SelectionIcons.region("emea"), "emea;emea"),
        SelectionItem(R.string.european_union, SelectionIcons.region("european_union"), "european_union;eu"),
        SelectionItem(R.string.gulf_cooperation_council, SelectionIcons.region("gulf_cooperation_council"), "gulf_cooperation_council;gcc"),
        SelectionItem(R.string.hispanic_america, SelectionIcons.region("hispanic_america"), "hispanic_america;hispam"),
        SelectionItem(R.string.latin_america, SelectionIcons.region("latin_america"), "latin_america;latam"),
        SelectionItem(R.string.lac, SelectionIcons.region("lac"), "lac;lac"),
        SelectionItem(R.string.maghreb, SelectionIcons.region("maghreb"), "maghreb;maghreb"),
        SelectionItem(R.string.middle_east, SelectionIcons.region("middle_east"), "middle_east;mideast"),
        SelectionItem(R.string.mena, SelectionIcons.region("mena"), "mena;mena"),
        SelectionItem(R.string.nordics, SelectionIcons.region("nordics"), "nordics;nord"),
        SelectionItem(R.string.north_america, SelectionIcons.region("north_america"), "north_america;noram"),
        SelectionItem(R.string.northern_america, SelectionIcons.region("northern_america"), "northern_america;nam"),
        SelectionItem(R.string.northern_europe, SelectionIcons.region("northern_europe"), "northern_europe;neu"),
        SelectionItem(R.string.oceania, SelectionIcons.region("oceania"), "oceania;oce"),
        SelectionItem(R.string.south_america, SelectionIcons.region("south_america"), "south_america;southam"),
        SelectionItem(R.string.south_asia, SelectionIcons.region("south_asia"), "south_asia;sas"),
        SelectionItem(R.string.southeast_asia, SelectionIcons.region("southeast_asia"), "southeast_asia;sea"),
        SelectionItem(R.string.southern_africa, SelectionIcons.region("southern_africa"), "southern_africa;saf"),
        SelectionItem(R.string.southern_europe, SelectionIcons.region("southern_europe"), "southern_europe;ser"),
        SelectionItem(R.string.sub_saharan_africa, SelectionIcons.region("sub_saharan_africa"), "sub_saharan_africa;ssa"),
        SelectionItem(R.string.united_nations, SelectionIcons.region("united_nations"), "united_nations;un"),
        SelectionItem(R.string.west_africa, SelectionIcons.region("west_africa"), "west_africa;waf"),
        SelectionItem(R.string.west_asia, SelectionIcons.region("west_asia"), "west_asia;was"),
        SelectionItem(R.string.western_europe, SelectionIcons.region("western_europe"), "western_europe;wer"),
        SelectionItem(R.string.worldwide, SelectionIcons.region("worldwide"), "worldwide;ww"),
    )
}
