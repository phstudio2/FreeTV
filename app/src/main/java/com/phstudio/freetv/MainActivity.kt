package com.phstudio.freetv

import android.content.Intent
import android.os.Bundle
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.widget.AppCompatImageView
import androidx.constraintlayout.widget.ConstraintLayout
import com.phstudio.freetv.R.id
import com.phstudio.freetv.R.layout
import com.phstudio.freetv.custom.CustomActivity
import com.phstudio.freetv.favorite.Database
import com.phstudio.freetv.favorite.FavoriteActivity
import com.phstudio.freetv.ui.AboutActivity
import com.phstudio.freetv.ui.CategoriesActivity
import com.phstudio.freetv.ui.CountriesActivity
import com.phstudio.freetv.ui.EdgeToEdgeActivity
import com.phstudio.freetv.ui.LanguagesActivity
import com.phstudio.freetv.ui.RegionsActivity
import com.phstudio.freetv.ui.displayLocale
import com.phstudio.freetv.ui.runStorageAction


class MainActivity : EdgeToEdgeActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(layout.activity_main)

        val clCountries = findViewById<ConstraintLayout>(id.clCountries)
        val clCategories = findViewById<ConstraintLayout>(id.clCategories)
        val clRegions = findViewById<ConstraintLayout>(id.clRegions)
        val clLanguages = findViewById<ConstraintLayout>(id.clLanguages)
        val clCustom = findViewById<ConstraintLayout>(id.clCustom)
        val ivAbout = findViewById<AppCompatImageView>(id.ivAbout)
        val llCountries = findViewById<LinearLayout>(id.llCountries)
        val llStreams = findViewById<LinearLayout>(id.llStreams)
        val llFavorites = findViewById<LinearLayout>(id.llFavorites)

        llCountries.setOnClickListener {
            startActivity(Intent(this, CountriesActivity::class.java))
        }

        llStreams.setOnClickListener {
            startActivity(Intent(this, CustomActivity::class.java))
        }

        llFavorites.setOnClickListener {
            startActivity(Intent(this, FavoriteActivity::class.java))
        }

        ivAbout.setOnClickListener {
            startActivity(Intent(this, AboutActivity::class.java))
        }

        clCountries.setOnClickListener {
            startActivity(Intent(this, CountriesActivity::class.java))
        }

        clCategories.setOnClickListener {
            startActivity(Intent(this, CategoriesActivity::class.java))
        }

        clRegions.setOnClickListener {
            startActivity(Intent(this, RegionsActivity::class.java))
        }
        clLanguages.setOnClickListener {
            startActivity(Intent(this, LanguagesActivity::class.java))
        }

        clCustom.setOnClickListener {
            startActivity(Intent(this, CustomActivity::class.java))
        }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                val dialogBuilder = android.app.AlertDialog.Builder(this@MainActivity)
                dialogBuilder.setIcon(R.mipmap.ic_launcher_round)
                dialogBuilder.setMessage(getString(R.string.closeApp))
                    .setCancelable(false)
                    .setPositiveButton(getString(R.string.yes)) { _, _ ->
                        finishAffinity()
                    }
                    .setNegativeButton(getString(R.string.no)) { dialog, _ ->
                        dialog.cancel()
                    }
                val alert = dialogBuilder.create()
                alert.setTitle(getString(R.string.exitApp))
                alert.show()
            }
        })
    }

    override fun onResume() {
        super.onResume()
        val tvFavoriteSum = findViewById<TextView>(id.tvFavoriteSum)
        runStorageAction({ Database(applicationContext, null).use { it.getSum() } }) { count ->
            tvFavoriteSum.text = String.format(resources.displayLocale, "%d", count)
        }
    }
}