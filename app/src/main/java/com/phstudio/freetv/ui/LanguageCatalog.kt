package com.phstudio.freetv.ui

/** Published iptv-org language playlists in display order. */
internal object LanguageCatalog {
    val entries = """
        abkhazian;abk acoli;ach adhola;adh afrikaans;afr ahom;aho albanian;sqi
        algerian_sign_language;asp alur;alz amharic;amh arabic;ara armenian;hye assamese;asm
        assyrian_neo_aramaic;aii ayizo_gbe;ayb aymara;aym azerbaijani;aze bambara;bam bashkir;bak
        basque;eus belarusian;bel bengali;ben bhojpuri;bho bisa;bib bosnian;bos
        buamu;box bulgarian;bul burmese;mya catalan;cat cebuano;ceb central_atlas_tamazight;tzm
        chenoua;cnu chhattisgarhi;hne chiga;cgg chinese;zho croatian;hrv czech;ces
        danish;dan parsi_dari;prd dhivehi;div dholuo;luo dimili;zza dutch;nld
        dyula;dyu egyptian_arabic;arz english;eng estonian;est ewe;ewe fataleka;far
        filipino;fil finnish;fin fon;fon french;fra fulah;ful gaelic;gla
        galician;glg ganda;lug georgian;kat german;deu gikuyu;kik goan_konkani;gom
        gourmanchema;gux greek;ell guadeloupean_creole_french;gcf guarani;grn gujarati;guj haitian;hat
        hausa;hau hebrew;heb herero;her hindi;hin hiri_motu;hmo hmong;hmn
        huizhou_chinese;czh hungarian;hun icelandic;isl indonesian;ind inuktitut;iku irish;gle
        isekiri;its islander_creole_english;icr italian;ita japanese;jpn javanese;jav kabiye;kbp
        kabyle;kab kannada;kan kapampangan;pam kazakh;kaz khmer;khm khorasani_turkish;kmz
        kinyarwanda;kin kirghiz;kir kituba_congo;mkw konabere;bbo kongo;kon konkani_macrolanguage;kok
        konzo;koo korean;kor kumam;kdi kurdish;kur lahnda;lah lango_uganda;laj
        lao;lao latin;lat latvian;lav letzeburgesch;ltz lingala;lin lithuanian;lit
        lobi;lob luba_lulua;lua lushai;lus lyele;lee macedonian;mkd maithili;mai
        makasar;mak malay;msa malayalam;mal maltese;mlt mandarin_chinese;cmn mandinka;mnk
        maori;mri marathi;mar marka;rkm matya_samo;stj maya_samo;sym min_nan_chinese;nan
        mongolian;mon montenegrin;cnr moroccan_sign_language;xms mossi;mos nepali;nep northern_dagara;dgi
        norwegian;nor nyankole;nyn nyoro;nyo odia;ory oriya_macrolanguage;ori panjabi;pan
        papiamento;pap paraguayan_guarani;gug pashto;pus persian;fas polish;pol portuguese;por
        pulaar;fuc quechua;que romanian;ron romany;rom rundi;run russian;rus
        saint_lucian_creole_french;acf samoan;smo santali;sat serbian;srp sindhi;snd sinhala;sin
        slovak;slk slovenian;slv somali;som south_african_sign_language;sfs south_ndebele;nbl southern_samo;sbd
        spanish;spa sundanese;sun swahili;swa swati;ssw swedish;swe tachawit;shy
        tachelhit;shi tagalog;tgl tahitian;tah tajik;tgk tamashek;tmh tamasheq;taq
        tamil;tam tarifit;rif tatar;tat telugu;tel thai;tha tibetan;bod
        tigre;tig tigrinya;tir tok_pisin;tpi tooro;ttj tsonga;tso tumzabt;mzb
        turkish;tur turkmen;tuk uighur;uig ukrainian;ukr urdu;urd uzbek;uzb
        venda;ven vietnamese;vie vincentian_creole_english;svc welsh;cym western_frisian;fry wolof;wol
        xhosa;xho yakut;sah yoruba;yor yucatec_maya;yua yue_chinese;yue zarma;dje
        zulu;zul undefined;undefined
    """.trimIndent().split(Regex("\\s+"))
}
