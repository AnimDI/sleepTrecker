package com.example.sleeptracker

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.sleeptracker.databinding.ActivityMainBinding
import com.example.sleeptracker.ui.JournalFragment
import com.example.sleeptracker.ui.StatisticsFragment
import com.example.sleeptracker.ui.GoalSettingsFragment

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (savedInstanceState == null) {
            loadFragment(JournalFragment())
        }

        binding.bottomNavigation.setOnItemSelectedListener { item ->
            val fragment: Fragment = when (item.itemId) {
                R.id.navigation_journal -> JournalFragment()
                R.id.navigation_stats -> StatisticsFragment()
                R.id.navigation_goals -> GoalSettingsFragment()
                else -> JournalFragment()
            }
            loadFragment(fragment)
            true
        }
    }

    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
    }
}
