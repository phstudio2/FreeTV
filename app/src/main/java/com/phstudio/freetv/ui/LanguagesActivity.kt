package com.phstudio.freetv.ui

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.widget.AppCompatImageView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.phstudio.freetv.R

class LanguagesActivity : ListScreenActivity() {

    private val linkList = ArrayList<Triple<String, Int, String>>()
    private lateinit var customAdapter: ItemAdapter
    private val filteredLinkList = ArrayList<Triple<String, Int, String>>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.layout_country)

        val tvPrimary: TextView = findViewById(R.id.tvPrimary)
        tvPrimary.text = getString(R.string.languages)

        val ivDrawable: AppCompatImageView = findViewById(R.id.ivDrawable)
        ivDrawable.setImageResource(R.drawable.language)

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

        setupListControls(R.string.search_language, false) { filterList(it) }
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
                getString(R.string.afghan_persian),
                SelectionIcons.language("afghan_persian"),
                "afghan_persian;prs"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.afrikaans),
                SelectionIcons.language("afrikaans"),
                "afrikaans;afr"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.albanian),
                SelectionIcons.language("albanian"),
                "albanian;sqi"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.amharic),
                SelectionIcons.language("amharic"),
                "amharic;amh"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.arabic),
                SelectionIcons.language("arabic"),
                "arabic;ara"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.armenian),
                SelectionIcons.language("armenian"),
                "armenian;hye"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.assamese),
                SelectionIcons.language("assamese"),
                "assamese;asm"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.assyrian_neo_aramaic),
                SelectionIcons.language("assyrian_neo_aramaic"),
                "assyrian_neo_aramaic;aii"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.aymara),
                SelectionIcons.language("aymara"),
                "aymara;aym"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.azerbaijani),
                SelectionIcons.language("azerbaijani"),
                "azerbaijani;aze"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.bashkir),
                SelectionIcons.language("bashkir"),
                "bashkir;bak"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.basque),
                SelectionIcons.language("basque"),
                "basque;eus"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.belarusian),
                SelectionIcons.language("belarusian"),
                "belarusian;bel"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.bengali),
                SelectionIcons.language("bengali"),
                "bengali;ben"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.bhojpuri),
                SelectionIcons.language("bhojpuri"),
                "bhojpuri;bho"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.bosnian),
                SelectionIcons.language("bosnian"),
                "bosnian;bos"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.bulgarian),
                SelectionIcons.language("bulgarian"),
                "bulgarian;bul"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.burmese),
                SelectionIcons.language("burmese"),
                "burmese;mya"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.catalan),
                SelectionIcons.language("catalan"),
                "catalan;cat"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.central_kurdish),
                SelectionIcons.language("central_kurdish"),
                "central_kurdish;ckb"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.chhattisgarhi),
                SelectionIcons.language("chhattisgarhi"),
                "chhattisgarhi;hne"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.chinese),
                SelectionIcons.language("chinese"),
                "chinese;zho"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.croatian),
                SelectionIcons.language("croatian"),
                "croatian;hrv"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.czech),
                SelectionIcons.language("czech"),
                "czech;ces"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.danish),
                SelectionIcons.language("danish"),
                "danish;dan"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.dhanwar_nepal),
                SelectionIcons.language("dhanwar_nepal"),
                "dhanwar_nepal;dhw"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.dhivehi),
                SelectionIcons.language("dhivehi"),
                "dhivehi;div"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.dholuo),
                SelectionIcons.language("dholuo"),
                "dholuo;luo"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.dimili),
                SelectionIcons.language("dimili"),
                "dimili;zza"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.dutch),
                SelectionIcons.language("dutch"),
                "dutch;nld"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.english),
                SelectionIcons.language("english"),
                "english;eng"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.estonian),
                SelectionIcons.language("estonian"),
                "estonian;est"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.ewe),
                SelectionIcons.language("ewe"),
                "ewe;ewe"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.faroese),
                SelectionIcons.language("faroese"),
                "faroese;fao"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.fataleka),
                SelectionIcons.language("fataleka"),
                "fataleka;far"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.filipino),
                SelectionIcons.language("filipino"),
                "filipino;fil"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.finnish),
                SelectionIcons.language("finnish"),
                "finnish;fin"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.french),
                SelectionIcons.language("french"),
                "french;fra"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.galician),
                SelectionIcons.language("galician"),
                "galician;glg"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.galolen),
                SelectionIcons.language("galolen"),
                "galolen;gal"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.ganda),
                SelectionIcons.language("ganda"),
                "ganda;lug"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.georgian),
                SelectionIcons.language("georgian"),
                "georgian;kat"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.german),
                SelectionIcons.language("german"),
                "german;deu"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.gikuyu),
                SelectionIcons.language("gikuyu"),
                "gikuyu;gik"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.goan_konkani),
                SelectionIcons.language("goan_konkani"),
                "goan_konkani;kok"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.greek),
                SelectionIcons.language("greek"),
                "greek;gre"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.greenlandic),
                SelectionIcons.language("greenlandic"),
                "greenlandic;kal"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.gujarati),
                SelectionIcons.language("gujarati"),
                "gujarati;guj"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.haitian),
                SelectionIcons.language("haitian"),
                "haitian;hat"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.hausa),
                SelectionIcons.language("hausa"),
                "hausa;hau"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.hebrew),
                SelectionIcons.language("hebrew"),
                "hebrew;heb"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.hindi),
                SelectionIcons.language("hindi"),
                "hindi;hin"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.hungarian),
                SelectionIcons.language("hungarian"),
                "hungarian;hun"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.icelandic),
                SelectionIcons.language("icelandic"),
                "icelandic;isl"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.indonesian),
                SelectionIcons.language("indonesian"),
                "indonesian;ind"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.inuktitut),
                SelectionIcons.language("inuktitut"),
                "inuktitut;iku"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.iranian_persian),
                SelectionIcons.language("iranian_persian"),
                "iranian_persian;fas"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.irish),
                SelectionIcons.language("irish"),
                "irish;gle"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.isekiri),
                SelectionIcons.language("isekiri"),
                "isekiri;isek"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.italian),
                SelectionIcons.language("italian"),
                "italian;ita"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.japanese),
                SelectionIcons.language("japanese"),
                "japanese;jpn"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.javanese),
                SelectionIcons.language("javanese"),
                "javanese;jav"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.kannada),
                SelectionIcons.language("kannada"),
                "kannada;kan"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.kapampangan),
                SelectionIcons.language("kapampangan"),
                "kapampangan;kpm"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.kazakh),
                SelectionIcons.language("kazakh"),
                "kazakh;kaz"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.khmer),
                SelectionIcons.language("khmer"),
                "khmer;khm"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.kinyarwanda),
                SelectionIcons.language("kinyarwanda"),
                "kinyarwanda;kin"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.kirghiz),
                SelectionIcons.language("kirghiz"),
                "kirghiz;kir"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.konkani_macrolanguage),
                SelectionIcons.language("konkani_macrolanguage"),
                "konkani_macrolanguage;kon"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.korean),
                SelectionIcons.language("korean"),
                "korean;kor"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.kurdish),
                SelectionIcons.language("kurdish"),
                "kurdish;kur"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.lahnda),
                SelectionIcons.language("lahnda"),
                "lahnda;lhn"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.lao),
                SelectionIcons.language("lao"),
                "lao;lao"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.latin),
                SelectionIcons.language("latin"),
                "latin;lat"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.latvian),
                SelectionIcons.language("latvian"),
                "latvian;lav"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.letzeburgesch),
                SelectionIcons.language("letzeburgesch"),
                "letzeburgesch;lux"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.lingala),
                SelectionIcons.language("lingala"),
                "lingala;lin"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.lithuanian),
                SelectionIcons.language("lithuanian"),
                "lithuanian;lit"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.macedonian),
                SelectionIcons.language("macedonian"),
                "macedonian;mkd"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.malay),
                SelectionIcons.language("malay"),
                "malay;may"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.malayalam),
                SelectionIcons.language("malayalam"),
                "malayalam;mal"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.maltese),
                SelectionIcons.language("maltese"),
                "maltese;mla"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.mandarin_chinese),
                SelectionIcons.language("mandarin_chinese"),
                "mandarin_chinese;cmn"
            )
        )
        linkList.add(Triple(getString(R.string.marathi), SelectionIcons.language("marathi"), "marathi;mar"))
        linkList.add(
            Triple(
                getString(R.string.min_nan_chinese),
                SelectionIcons.language("min_nan_chinese"),
                "min_nan_chinese;nan"
            )
        )
        linkList.add(Triple(getString(R.string.mongolian), SelectionIcons.language("mongolian"), "mongolian;mon"))
        linkList.add(Triple(getString(R.string.montenegrin), SelectionIcons.language("montenegrin"), "montenegrin;cnr"))
        linkList.add(
            Triple(
                getString(R.string.mycenaean_greek),
                SelectionIcons.language("mycenaean_greek"),
                "mycenaean_greek;gmy"
            )
        )
        linkList.add(Triple(getString(R.string.nepali), SelectionIcons.language("nepali"), "nepali;nep"))
        linkList.add(
            Triple(
                getString(R.string.northern_kurdish),
                SelectionIcons.language("northern_kurdish"),
                "northern_kurdish;kmr"
            )
        )
        linkList.add(Triple(getString(R.string.norwegian), SelectionIcons.language("norwegian"), "norwegian;nor"))
        linkList.add(
            Triple(
                getString(R.string.norwegian_bokmaal),
                SelectionIcons.language("norwegian_bokmaal"),
                "norwegian_bokmaal;nob"
            )
        )
        linkList.add(
            Triple(
                getString(R.string.oriya_macrolanguage),
                SelectionIcons.language("oriya_macrolanguage"),
                "oriya_macrolanguage;ori"
            )
        )
        linkList.add(Triple(getString(R.string.panjabi), SelectionIcons.language("panjabi"), "panjabi;pan"))
        linkList.add(Triple(getString(R.string.papiamento), SelectionIcons.language("papiamento"), "papiamento;pap"))
        linkList.add(Triple(getString(R.string.parsi_dari), SelectionIcons.language("parsi_dari"), "parsi_dari;prd"))
        linkList.add(Triple(getString(R.string.pashto), SelectionIcons.language("pashto"), "pashto;pus"))
        linkList.add(Triple(getString(R.string.persian), SelectionIcons.language("persian"), "persian;fas"))
        linkList.add(Triple(getString(R.string.polish), SelectionIcons.language("polish"), "polish;pol"))
        linkList.add(Triple(getString(R.string.portuguese), SelectionIcons.language("portuguese"), "portuguese;por"))
        linkList.add(Triple(getString(R.string.quechua), SelectionIcons.language("quechua"), "quechua;que"))
        linkList.add(Triple(getString(R.string.romanian), SelectionIcons.language("romanian"), "romanian;ron"))
        linkList.add(Triple(getString(R.string.romany), SelectionIcons.language("romany"), "romany;rom"))
        linkList.add(Triple(getString(R.string.russian), SelectionIcons.language("russian"), "russian;rus"))
        linkList.add(Triple(getString(R.string.saint_lucian_creole_french), SelectionIcons.language("saint_lucian_creole_french"), "saint_lucian_creole_french;acf"))
        linkList.add(Triple(getString(R.string.samoan), SelectionIcons.language("samoan"), "samoan;smo"))
        linkList.add(Triple(getString(R.string.santali), SelectionIcons.language("santali"), "santali;sat"))
        linkList.add(Triple(getString(R.string.serbian), SelectionIcons.language("serbian"), "serbian;srp"))
        linkList.add(Triple(getString(R.string.serbo_croatian), SelectionIcons.language("serbo_croatian"), "serbo_croatian;hbs"))
        linkList.add(Triple(getString(R.string.sindhi), SelectionIcons.language("sindhi"), "sindhi;snd"))
        linkList.add(Triple(getString(R.string.sinhala), SelectionIcons.language("sinhala"), "sinhala;sin"))
        linkList.add(Triple(getString(R.string.slovak), SelectionIcons.language("slovak"), "slovak;slk"))
        linkList.add(Triple(getString(R.string.slovenian), SelectionIcons.language("slovenian"), "slovenian;slv"))
        linkList.add(Triple(getString(R.string.somali), SelectionIcons.language("somali"), "somali;som"))
        linkList.add(Triple(getString(R.string.southern_kurdish), SelectionIcons.language("southern_kurdish"), "southern_kurdish;sdh"))
        linkList.add(Triple(getString(R.string.spanish), SelectionIcons.language("spanish"), "spanish;spa"))
        linkList.add(Triple(getString(R.string.swahili), SelectionIcons.language("swahili"), "swahili;swa"))
        linkList.add(Triple(getString(R.string.swedish), SelectionIcons.language("swedish"), "swedish;swe"))
        linkList.add(Triple(getString(R.string.tagalog), SelectionIcons.language("tagalog"), "tagalog;tgl"))
        linkList.add(Triple(getString(R.string.tajik), SelectionIcons.language("tajik"), "tajik;tgk"))
        linkList.add(Triple(getString(R.string.tamil), SelectionIcons.language("tamil"), "tamil;tam"))
        linkList.add(Triple(getString(R.string.tatar), SelectionIcons.language("tatar"), "tatar;tat"))
        linkList.add(Triple(getString(R.string.telugu), SelectionIcons.language("telugu"), "telugu;tel"))
        linkList.add(Triple(getString(R.string.tetum), SelectionIcons.language("tetum"), "tetum;tet"))
        linkList.add(Triple(getString(R.string.thai), SelectionIcons.language("thai"), "thai;tha"))
        linkList.add(Triple(getString(R.string.tibetan), SelectionIcons.language("tibetan"), "tibetan;bod"))
        linkList.add(Triple(getString(R.string.tigrinya), SelectionIcons.language("tigrinya"), "tigrinya;tir"))
        linkList.add(Triple(getString(R.string.turkish), SelectionIcons.language("turkish"), "turkish;tur"))
        linkList.add(Triple(getString(R.string.turkmen), SelectionIcons.language("turkmen"), "turkmen;tuk"))
        linkList.add(Triple(getString(R.string.ukrainian), SelectionIcons.language("ukrainian"), "ukrainian;ukr"))
        linkList.add(Triple(getString(R.string.urdu), SelectionIcons.language("urdu"), "urdu;urd"))
        linkList.add(Triple(getString(R.string.uzbek), SelectionIcons.language("uzbek"), "uzbek;uzb"))
        linkList.add(Triple(getString(R.string.vietnamese), SelectionIcons.language("vietnamese"), "vietnamese;vie"))
        linkList.add(Triple(getString(R.string.welsh), SelectionIcons.language("welsh"), "welsh;cym"))
        linkList.add(Triple(getString(R.string.western_frisian), SelectionIcons.language("western_frisian"), "western_frisian;fry"))
        linkList.add(Triple(getString(R.string.wolof), SelectionIcons.language("wolof"), "wolof;wol"))
        linkList.add(Triple(getString(R.string.yucatec_maya), SelectionIcons.language("yucatec_maya"), "yucatec_maya;yua"))
        linkList.add(Triple(getString(R.string.yue_chinese), SelectionIcons.language("yue_chinese"), "yue_chinese;yue"))
        linkList.add(Triple(getString(R.string.undefined), SelectionIcons.language("undefined"), "undefined;undefined"))

        filteredLinkList.addAll(linkList)
        customAdapter.notifyDataSetChanged()
    }

    @SuppressLint("DiscouragedApi")
    private fun sendActivity(country: String, code: String) {
        val intent = Intent(this, LinkActivity::class.java)
        intent.putExtra("type", "languages")
        intent.putExtra("country", code)
        intent.putExtra(
            "tvPrimary",
            getString(resources.getIdentifier(country, "string", packageName))
        )
        intent.putExtra("ivDrawable", SelectionIcons.language(country))
        startActivity(intent)
    }
}
