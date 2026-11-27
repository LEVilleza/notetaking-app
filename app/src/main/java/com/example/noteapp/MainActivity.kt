package com.example.noteapp

import android.content.res.Configuration
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.appcompat.widget.Toolbar
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator

class MainActivity : AppCompatActivity() {

    private val preferences by lazy {
        getSharedPreferences("settings_preferences", MODE_PRIVATE)
    }

    override fun onCreate(savedInstanceState: Bundle?) {

        //Restore saved dark/light theme setting
        if (preferences.contains("dark_mode")) {
            val darkMode = preferences.getBoolean("dark_mode", false)

            AppCompatDelegate.setDefaultNightMode(
                if (darkMode) {
                    AppCompatDelegate.MODE_NIGHT_YES
                } else {
                    AppCompatDelegate.MODE_NIGHT_NO
                }
            )
        }

        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)

        val tabLayout = findViewById<TabLayout>(R.id.tab_layout)

        tabLayout.addTab(tabLayout.newTab().setText("Date Selection"))
        tabLayout.addTab(tabLayout.newTab().setText("Enter Note"))
        tabLayout.addTab(tabLayout.newTab().setText("Notes"))

        tabLayout.tabGravity = TabLayout.GRAVITY_FILL

        val viewPager = findViewById<ViewPager2>(R.id.pager)
        val adapter = PageAdapter(this, 3)

        viewPager.adapter = adapter

        TabLayoutMediator(tabLayout, viewPager) { tab, position ->
            tab.text = when (position) {
                0 -> "Date Selection"
                1 -> "Enter Note"
                2 -> "Notes"
                else -> ""
            }
        }.attach()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)

        val darkModeItem = menu.findItem(R.id.action_dark_mode)

        val isDarkMode =
            (resources.configuration.uiMode and
                    Configuration.UI_MODE_NIGHT_MASK) ==
                    Configuration.UI_MODE_NIGHT_YES

        darkModeItem.isChecked = isDarkMode

        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {

        //Handle dark mode menu item
        if (item.itemId == R.id.action_dark_mode) {

            val enableDarkMode = !item.isChecked

            //Save the user's preference
            preferences.edit()
                .putBoolean("dark_mode", enableDarkMode)
                .apply()

            //Change application appearance
            AppCompatDelegate.setDefaultNightMode(
                if (enableDarkMode) {
                    AppCompatDelegate.MODE_NIGHT_YES
                } else {
                    AppCompatDelegate.MODE_NIGHT_NO
                }
            )
            return true
        }
        return super.onOptionsItemSelected(item)
    }
}
