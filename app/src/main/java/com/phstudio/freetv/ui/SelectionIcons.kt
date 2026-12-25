package com.phstudio.freetv.ui

import com.phstudio.freetv.R


internal object SelectionIcons {
    fun region(id: String): Int = when (id) {
        "africa" -> R.drawable.ic_region_africa
        "americas" -> R.drawable.ic_region_americas
        "arab_world" -> R.drawable.ic_region_arab_world
        "asia" -> R.drawable.ic_region_asia
        "asia_pacific" -> R.drawable.ic_region_asia_pacific
        "asean" -> R.drawable.ic_region_asean
        "balkan" -> R.drawable.ic_region_balkan
        "benelux" -> R.drawable.ic_region_benelux
        "caribbean" -> R.drawable.ic_region_caribbean
        "central_america" -> R.drawable.ic_region_central_america
        "central_and_eastern_europe" -> R.drawable.ic_region_central_and_eastern_europe
        "central_asia" -> R.drawable.ic_region_central_asia
        "cis" -> R.drawable.ic_region_cis
        "europe" -> R.drawable.ic_region_europe
        "emea" -> R.drawable.ic_region_emea
        "european_union" -> R.drawable.ic_region_european_union
        "hispanic_america" -> R.drawable.ic_region_hispanic_america
        "latin_america" -> R.drawable.ic_region_latin_america
        "lac" -> R.drawable.ic_region_lac
        "maghreb" -> R.drawable.ic_region_maghreb
        "middle_east" -> R.drawable.ic_region_middle_east
        "mena" -> R.drawable.ic_region_mena
        "nordics" -> R.drawable.ic_region_nordics
        "north_america" -> R.drawable.ic_region_north_america
        "northern_america" -> R.drawable.ic_region_northern_america
        "northern_europe" -> R.drawable.ic_region_northern_europe
        "oceania" -> R.drawable.ic_region_oceania
        "south_america" -> R.drawable.ic_region_south_america
        "south_asia" -> R.drawable.ic_region_south_asia
        "southeast_asia" -> R.drawable.ic_region_southeast_asia
        "southern_europe" -> R.drawable.ic_region_southern_europe
        "sub_saharan_africa" -> R.drawable.ic_region_sub_saharan_africa
        "west_africa" -> R.drawable.ic_region_west_africa
        "western_europe" -> R.drawable.ic_region_western_europe
        "central_europe" -> R.drawable.ic_region_central_europe
        "east_africa" -> R.drawable.ic_region_east_africa
        "east_asia" -> R.drawable.ic_region_east_asia
        "gulf_cooperation_council" -> R.drawable.ic_region_gulf_cooperation_council
        "southern_africa" -> R.drawable.ic_region_southern_africa
        "united_nations" -> R.drawable.ic_region_united_nations
        "west_asia" -> R.drawable.ic_region_west_asia
        "worldwide" -> R.drawable.ic_region_worldwide
        else -> R.drawable.region
    }
}
