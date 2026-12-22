package com.phstudio.freetv.ui

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.widget.AppCompatImageView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.phstudio.freetv.R

class CountriesActivity : ListScreenActivity() {

    private val linkList = ArrayList<Triple<String, Int, String>>()
    private lateinit var customAdapter: ItemAdapter
    private val filteredLinkList = ArrayList<Triple<String, Int, String>>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.layout_country)

        val tvPrimary: TextView = findViewById(R.id.tvPrimary)
        tvPrimary.text = getString(R.string.countries)

        val ivDrawable: AppCompatImageView = findViewById(R.id.ivDrawable)
        ivDrawable.setImageResource(R.drawable.countries)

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
            }, flagBackground = true)

        val layoutManager = LinearLayoutManager(applicationContext)
        recyclerView.layoutManager = layoutManager
        recyclerView.adapter = customAdapter
        prepareItems()

        setupListControls(R.string.search_country, false) { filterList(it) }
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
        linkList.add(Triple(getString(R.string.afghanistan), R.drawable.afghanistan, "afghanistan;af"))
        linkList.add(
            Triple(
                getString(R.string.albania),
                R.drawable.albania,
                "albania;al"
            )
        )
        linkList.add(Triple(getString(R.string.algeria), R.drawable.algeria, "algeria;dz"))
        linkList.add(
            Triple(
                getString(R.string.andorra),
                R.drawable.andorra,
                "andorra;ad"
            )
        )
        linkList.add(Triple(getString(R.string.angola), R.drawable.angola, "angola;ao"))
        linkList.add(Triple(getString(R.string.antigua_and_barbuda), R.drawable.antigua_and_barbuda, "antigua_and_barbuda;ag"))
        linkList.add(
            Triple(
                getString(R.string.argentina),
                R.drawable.argentina,
                "argentina;ar"
            )
        )
        linkList.add(Triple(getString(R.string.armenia), R.drawable.armenia, "armenia;am"))
        linkList.add(Triple(getString(R.string.aruba), R.drawable.aruba, "aruba;aw"))
        linkList.add(
            Triple(
                getString(R.string.australia),
                R.drawable.australia,
                "australia;au"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.austria),
                R.drawable.austria,
                "austria;at"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.azerbaijan),
                R.drawable.azerbaijan,
                "azerbaijan;az"
            )
        )
        linkList.add(Triple(getString(R.string.bahamas), R.drawable.bahamas, "bahamas;bs"))
        linkList.add(Triple(getString(R.string.bahrain), R.drawable.bahrain, "bahrain;bh"))
        linkList.add(Triple(getString(R.string.bangladesh), R.drawable.bangladesh, "bangladesh;bd"))
        linkList.add(Triple(getString(R.string.barbados), R.drawable.barbados, "barbados;bb"))
        linkList.add(
            Triple(
                getString(R.string.belarus),
                R.drawable.belarus,
                "belarus;by"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.belgium),
                R.drawable.belgium,
                "belgium;be"
            )
        )
        linkList.add(Triple(getString(R.string.belize), R.drawable.belize, "belize;bz"))
        linkList.add(Triple(getString(R.string.benin), R.drawable.benin, "benin;bj"))
        linkList.add(Triple(getString(R.string.bhutan), R.drawable.bhutan, "bhutan;bt"))
        linkList.add(Triple(getString(R.string.bolivia), R.drawable.bolivia, "bolivia;bo"))
        linkList.add(Triple(getString(R.string.bonaire), R.drawable.bonaire, "bonaire;bq"))
        linkList.add(
            Triple(
                getString(R.string.bosnia_and_herzegovina),
                R.drawable.bosnia_and_herzegovina,
                "bosnia_and_herzegovina;ba"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.brazil),
                R.drawable.brazil,
                "brazil;br"
            )
        )
        linkList.add(Triple(getString(R.string.british_virgin_islands), R.drawable.british_virgin_islands, "british_virgin_islands;vg"))
        linkList.add(Triple(getString(R.string.brunei), R.drawable.brunei, "brunei;bn"))
        linkList.add(
            Triple(
                getString(R.string.bulgaria),
                R.drawable.bulgaria,
                "bulgaria;bg"
            )
        )
        linkList.add(Triple(getString(R.string.burkina_faso), R.drawable.burkina_faso, "burkina_faso;bf"))
        linkList.add(Triple(getString(R.string.burundi), R.drawable.burundi, "burundi;bi"))
        linkList.add(Triple(getString(R.string.cambodia), R.drawable.cambodia, "cambodia;kh"))
        linkList.add(Triple(getString(R.string.cameroon), R.drawable.cameroon, "cameroon;cm"))
        linkList.add(
            Triple(
                getString(R.string.canada),
                R.drawable.canada,
                "canada;ca"
            )
        )
        linkList.add(Triple(getString(R.string.cape_verde), R.drawable.cape_verde, "cape_verde;cv"))
        linkList.add(
            Triple(
                getString(R.string.chad),
                R.drawable.chad,
                "chad;td"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.chile),
                R.drawable.chile,
                "chile;cl"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.china),
                R.drawable.china,
                "china;cn"
            )
        )
        linkList.add(Triple(getString(R.string.colombia), R.drawable.colombia, "colombia;co"))
        linkList.add(Triple(getString(R.string.congo), R.drawable.congo, "congo;cg"))
        linkList.add(
            Triple(
                getString(R.string.costa_rica),
                R.drawable.costa_rica,
                "costa_rica;cr"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.croatia),
                R.drawable.croatia,
                "croatia;hr"
            )
        )
        linkList.add(Triple(getString(R.string.cuba), R.drawable.cuba, "cuba;cu"))
        linkList.add(Triple(getString(R.string.curacao), R.drawable.curacao, "curacao;cw"))
        linkList.add(
            Triple(
                getString(R.string.cyprus),
                R.drawable.cyprus,
                "cyprus;cy"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.czech_republic),
                R.drawable.czech_republic,
                "czech_republic;cz"
            )
        )
        linkList.add(Triple(getString(R.string.democratic_republic_of_the_congo), R.drawable.democratic_republic_of_the_congo, "democratic_republic_of_the_congo;cd"))
        linkList.add(
            Triple(
                getString(R.string.denmark),
                R.drawable.denmark,
                "denmark;dk"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.dominican_republic),
                R.drawable.dominican_republic,
                "dominican_republic;do"
            )
        )
        linkList.add(Triple(getString(R.string.ecuador), R.drawable.ecuador, "ecuador;ec"))
        linkList.add(Triple(getString(R.string.egypt), R.drawable.egypt, "egypt;eg"))
        linkList.add(Triple(getString(R.string.el_salvador), R.drawable.el_salvador, "el_salvador;sv"))
        linkList.add(Triple(getString(R.string.equatorial_guinea), R.drawable.equatorial_guinea, "equatorial_guinea;gq"))
        linkList.add(Triple(getString(R.string.eritrea), R.drawable.eritrea, "eritrea;er"))
        linkList.add(
            Triple(
                getString(R.string.estonia),
                R.drawable.estonia,
                "estonia;ee"
            )
        )
        linkList.add(Triple(getString(R.string.ethiopia), R.drawable.ethiopia, "ethiopia;et"))
        linkList.add(
            Triple(
                getString(R.string.faroe_islands),
                R.drawable.faroe_islands,
                "faroe_islands;fo"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.finland),
                R.drawable.finland,
                "finland;fi"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.france),
                R.drawable.france,
                "france;fr"
            )
        )
        linkList.add(Triple(getString(R.string.french_guiana), R.drawable.french_guiana, "french_guiana;gf"))
        linkList.add(Triple(getString(R.string.french_polynesia), R.drawable.french_polynesia, "french_polynesia;pf"))
        linkList.add(Triple(getString(R.string.gambia), R.drawable.gambia, "gambia;gm"))
        linkList.add(
            Triple(
                getString(R.string.georgia),
                R.drawable.georgia,
                "georgia;ge"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.germany),
                R.drawable.germany,
                "germany;de"
            )
        )
        linkList.add(Triple(getString(R.string.ghana), R.drawable.ghana, "ghana;gh"))
        linkList.add(
            Triple(
                getString(R.string.greece),
                R.drawable.greece,
                "greece;gr"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.greenland),
                R.drawable.greenland,
                "greenland;gl"
            )
        )
        linkList.add(Triple(getString(R.string.guadeloupe), R.drawable.guadeloupe, "guadeloupe;gp"))
        linkList.add(Triple(getString(R.string.guam), R.drawable.guam, "guam;gu"))
        linkList.add(Triple(getString(R.string.guatemala), R.drawable.guatemala, "guatemala;gt"))
        linkList.add(Triple(getString(R.string.guernsey), R.drawable.guernsey, "guernsey;gg"))
        linkList.add(Triple(getString(R.string.guinea), R.drawable.guinea, "guinea;gn"))
        linkList.add(Triple(getString(R.string.guyana), R.drawable.guyana, "guyana;gy"))
        linkList.add(Triple(getString(R.string.haiti), R.drawable.haiti, "haiti;ht"))
        linkList.add(Triple(getString(R.string.honduras), R.drawable.honduras, "honduras;hn"))
        linkList.add(
            Triple(
                getString(R.string.hong_kong),
                R.drawable.hong_kong,
                "hong_kong;hk"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.hungary),
                R.drawable.hungary,
                "hungary;hu"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.iceland),
                R.drawable.iceland,
                "iceland;is"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.india),
                R.drawable.india,
                "india;in"
            )
        )
        linkList.add(Triple(getString(R.string.indonesia), R.drawable.indonesia, "indonesia;id"))
        linkList.add(
            Triple(
                getString(R.string.iran),
                R.drawable.iran,
                "iran;ir"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.iraq),
                R.drawable.iraq,
                "iraq;iq"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.ireland),
                R.drawable.ireland,
                "ireland;ie"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.israel),
                R.drawable.israel,
                "israel;il"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.italy),
                R.drawable.italy,
                "italy;it"
            )
        )
        linkList.add(Triple(getString(R.string.ivory_coast), R.drawable.ivory_coast, "ivory_coast;ci"))
        linkList.add(Triple(getString(R.string.jamaica), R.drawable.jamaica, "jamaica;jm"))
        linkList.add(
            Triple(
                getString(R.string.japan),
                R.drawable.japan,
                "japan;jp"
            )
        )
        linkList.add(Triple(getString(R.string.jordan), R.drawable.jordan, "jordan;jo"))
        linkList.add(Triple(getString(R.string.kazakhstan), R.drawable.kazakhstan, "kazakhstan;kz"))
        linkList.add(Triple(getString(R.string.kenya), R.drawable.kenya, "kenya;ke"))
        linkList.add(
            Triple(
                getString(R.string.kosovo),
                R.drawable.kosovo,
                "kosovo;xk"
            )
        )
        linkList.add(Triple(getString(R.string.kuwait), R.drawable.kuwait, "kuwait;kw"))
        linkList.add(Triple(getString(R.string.kyrgyzstan), R.drawable.kyrgyzstan, "kyrgyzstan;kg"))
        linkList.add(Triple(getString(R.string.laos), R.drawable.laos, "laos;la"))
        linkList.add(
            Triple(
                getString(R.string.latvia),
                R.drawable.latvia,
                "latvia;lv"
            )
        )
        linkList.add(Triple(getString(R.string.lebanon), R.drawable.lebanon, "lebanon;lb"))
        linkList.add(Triple(getString(R.string.libya), R.drawable.libya, "libya;ly"))
        linkList.add(Triple(getString(R.string.liechtenstein), R.drawable.liechtenstein, "liechtenstein;li"))
        linkList.add(
            Triple(
                getString(R.string.lithuania),
                R.drawable.lithuania,
                "lithuania;lt"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.luxembourg),
                R.drawable.luxembourg,
                "luxembourg;lu"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.macau),
                R.drawable.macau,
                "macau;mo"
            )
        )
        linkList.add(Triple(getString(R.string.malaysia), R.drawable.malaysia, "malaysia;my"))
        linkList.add(Triple(getString(R.string.maldives), R.drawable.maldives, "maldives;mv"))
        linkList.add(Triple(getString(R.string.mali), R.drawable.mali, "mali;ml"))
        linkList.add(
            Triple(
                getString(R.string.malta),
                R.drawable.malta,
                "malta;mt"
            )
        )
        linkList.add(Triple(getString(R.string.martinique), R.drawable.martinique, "martinique;mq"))
        linkList.add(Triple(getString(R.string.mauritania), R.drawable.mauritania, "mauritania;mr"))
        linkList.add(Triple(getString(R.string.mauritius), R.drawable.mauritius, "mauritius;mu"))
        linkList.add(
            Triple(
                getString(R.string.mexico),
                R.drawable.mexico,
                "mexico;mx"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.moldova),
                R.drawable.moldova,
                "moldova;md"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.monaco),
                R.drawable.monaco,
                "monaco;mc"
            )
        )
        linkList.add(Triple(getString(R.string.mongolia), R.drawable.mongolia, "mongolia;mn"))
        linkList.add(
            Triple(
                getString(R.string.montenegro),
                R.drawable.montenegro,
                "montenegro;me"
            )
        )
        linkList.add(Triple(getString(R.string.morocco), R.drawable.morocco, "morocco;ma"))
        linkList.add(Triple(getString(R.string.mozambique), R.drawable.mozambique, "mozambique;mz"))
        linkList.add(Triple(getString(R.string.myanmar), R.drawable.myanmar, "myanmar;mm"))
        linkList.add(Triple(getString(R.string.namibia), R.drawable.namibia, "namibia;na"))
        linkList.add(Triple(getString(R.string.nepal), R.drawable.nepal, "nepal;np"))
        linkList.add(
            Triple(
                getString(R.string.netherlands),
                R.drawable.netherlands,
                "netherlands;nl"
            )
        )
        linkList.add(Triple(getString(R.string.new_caledonia), R.drawable.new_caledonia, "new_caledonia;nc"))
        linkList.add(Triple(getString(R.string.new_zealand), R.drawable.new_zealand, "new_zealand;nz"))
        linkList.add(Triple(getString(R.string.nicaragua), R.drawable.nicaragua, "nicaragua;ni"))
        linkList.add(Triple(getString(R.string.niger), R.drawable.niger, "niger;ne"))
        linkList.add(Triple(getString(R.string.nigeria), R.drawable.nigeria, "nigeria;ng"))
        linkList.add(
            Triple(
                getString(R.string.north_korea),
                R.drawable.north_korea,
                "north_korea;kp"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.north_macedonia),
                R.drawable.north_macedonia,
                "north_macedonia;mk"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.norway),
                R.drawable.norway,
                "norway;no"
            )
        )
        linkList.add(Triple(getString(R.string.oman), R.drawable.oman, "oman;om"))
        linkList.add(Triple(getString(R.string.palestine), R.drawable.palestine, "palestine;ps"))
        linkList.add(Triple(getString(R.string.panama), R.drawable.panama, "panama;pa"))
        linkList.add(Triple(getString(R.string.papua_new_guinea), R.drawable.papua_new_guinea, "papua_new_guinea;pg"))
        linkList.add(
            Triple(
                getString(R.string.paraguay),
                R.drawable.paraguay,
                "paraguay;py"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.pakistan),
                R.drawable.pakistan,
                "pakistan;pk"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.peru),
                R.drawable.peru,
                "peru;pe"
            )
        )
        linkList.add(Triple(getString(R.string.philippines), R.drawable.philippines, "philippines;ph"))
        linkList.add(
            Triple(
                getString(R.string.poland),
                R.drawable.poland,
                "poland;pl"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.portugal),
                R.drawable.portugal,
                "portugal;pt"
            )
        )
        linkList.add(Triple(getString(R.string.puerto_rico), R.drawable.puerto_rico, "puerto_rico;pr"))
        linkList.add(
            Triple(
                getString(R.string.qatar),
                R.drawable.qatar,
                "qatar;qa"
            )
        )
        linkList.add(Triple(getString(R.string.reunion), R.drawable.reunion, "reunion;re"))
        linkList.add(
            Triple(
                getString(R.string.romania),
                R.drawable.romania,
                "romania;ro"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.russia),
                R.drawable.russia,
                "russia;ru"
            )
        )
        linkList.add(Triple(getString(R.string.rwanda), R.drawable.rwanda, "rwanda;rw"))
        linkList.add(Triple(getString(R.string.saint_kitts_and_nevis), R.drawable.saint_kitts_and_nevis, "saint_kitts_and_nevis;kn"))
        linkList.add(Triple(getString(R.string.saint_lucia), R.drawable.saint_lucia, "saint_lucia;lc"))
        linkList.add(Triple(getString(R.string.saint_vincent_and_the_grenadines), R.drawable.saint_vincent_and_the_grenadines, "saint_vincent_and_the_grenadines;vc"))
        linkList.add(Triple(getString(R.string.samoa), R.drawable.samoa, "samoa;ws"))
        linkList.add(
            Triple(
                getString(R.string.san_marino),
                R.drawable.san_marino,
                "san_marino;sm"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.saudi_arabia),
                R.drawable.saudi_arabia,
                "saudi_arabia;sa"
            )
        )
        linkList.add(Triple(getString(R.string.senegal), R.drawable.senegal, "senegal;sn"))
        linkList.add(
            Triple(
                getString(R.string.serbia),
                R.drawable.serbia,
                "serbia;rs"
            )
        )
        linkList.add(Triple(getString(R.string.sierra_leone), R.drawable.sierra_leone, "sierra_leone;sl"))
        linkList.add(Triple(getString(R.string.singapore), R.drawable.singapore, "singapore;sg"))
        linkList.add(Triple(getString(R.string.sint_maarten), R.drawable.sint_maarten, "sint_maarten;sx"))
        linkList.add(
            Triple(
                getString(R.string.slovakia),
                R.drawable.slovakia,
                "slovakia;sk"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.slovenia),
                R.drawable.slovenia,
                "slovenia;si"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.somalia),
                R.drawable.somalia,
                "somalia;so"
            )
        )
        linkList.add(Triple(getString(R.string.south_africa), R.drawable.south_africa, "south_africa;za"))
        linkList.add(Triple(getString(R.string.south_korea), R.drawable.south_korea, "south_korea;kr"))
        linkList.add(
            Triple(
                getString(R.string.spain),
                R.drawable.spain,
                "spain;es"
            )
        )
        linkList.add(Triple(getString(R.string.sri_lanka), R.drawable.sri_lanka, "sri_lanka;lk"))
        linkList.add(Triple(getString(R.string.sudan), R.drawable.sudan, "sudan;sd"))
        linkList.add(Triple(getString(R.string.suriname), R.drawable.suriname, "suriname;sr"))
        linkList.add(
            Triple(
                getString(R.string.sweden),
                R.drawable.sweden,
                "sweden;se"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.switzerland),
                R.drawable.switzerland,
                "switzerland;ch"
            )
        )
        linkList.add(Triple(getString(R.string.syria), R.drawable.syria, "syria;sy"))
        linkList.add(
            Triple(
                getString(R.string.taiwan),
                R.drawable.taiwan,
                "taiwan;tw"
            )
        )
        linkList.add(Triple(getString(R.string.tajikistan), R.drawable.tajikistan, "tajikistan;tj"))
        linkList.add(Triple(getString(R.string.tanzania), R.drawable.tanzania, "tanzania;tz"))
        linkList.add(Triple(getString(R.string.thailand), R.drawable.thailand, "thailand;th"))
        linkList.add(Triple(getString(R.string.togo), R.drawable.togo, "togo;tg"))
        linkList.add(
            Triple(
                getString(R.string.trinidad),
                R.drawable.trinidad,
                "trinidad;tt"
            )
        )
        linkList.add(Triple(getString(R.string.tunisia), R.drawable.tunisia, "tunisia;tn"))
        linkList.add(
            Triple(
                getString(R.string.turkey),
                R.drawable.turkey,
                "turkey;tr"
            )
        )
        linkList.add(Triple(getString(R.string.turkmenistan), R.drawable.turkmenistan, "turkmenistan;tm"))
        linkList.add(Triple(getString(R.string.uganda), R.drawable.uganda, "uganda;ug"))
        linkList.add(
            Triple(
                getString(R.string.uk),
                R.drawable.uk,
                "uk;uk"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.ukraine),
                R.drawable.ukraine,
                "ukraine;ua"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.united_arab_emirates),
                R.drawable.united_arab_emirates,
                "united_arab_emirates;ae"
            )
        )
        linkList.add(Triple(getString(R.string.uruguay), R.drawable.uruguay, "uruguay;uy"))
        linkList.add(
            Triple(
                getString(R.string.usa),
                R.drawable.usa,
                "usa;us"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.uzbekistan),
                R.drawable.uzbekistan,
                "uzbekistan;uz"
            )
        )
        linkList.add(Triple(getString(R.string.vatican_city), R.drawable.vatican_city, "vatican_city;va"))
        linkList.add(
            Triple(
                getString(R.string.venezuela),
                R.drawable.venezuela,
                "venezuela;ve"
            )
        )

        linkList.add(Triple(getString(R.string.vietnam), R.drawable.vietnam, "vietnam;vn"))
        linkList.add(Triple(getString(R.string.western_sahara), R.drawable.western_sahara, "western_sahara;eh"))
        linkList.add(Triple(getString(R.string.yemen), R.drawable.yemen, "yemen;ye"))
        linkList.add(Triple(getString(R.string.zimbabwe), R.drawable.zimbabwe, "zimbabwe;zw"))
        linkList.add(Triple(getString(R.string.international), R.drawable.ic_region_worldwide, "international;int"))
        linkList.add(Triple(getString(R.string.undefined), R.drawable.what, "undefined;undefined"))
        filteredLinkList.addAll(linkList)
        customAdapter.notifyDataSetChanged()
    }

    @SuppressLint("DiscouragedApi")
    private fun sendActivity(country: String, code: String) {
        val intent = Intent(this, LinkActivity::class.java)
        intent.putExtra("type", "countries")
        intent.putExtra("country", country)
        intent.putExtra("code", code)
        intent.putExtra("iptvOnly", AddedCountries.contains(country))
        intent.putExtra(
            "tvPrimary",
            getString(resources.getIdentifier(country, "string", packageName))
        )
        intent.putExtra("ivDrawable", resources.getIdentifier(country, "drawable", packageName))
        startActivity(intent)
    }
}
