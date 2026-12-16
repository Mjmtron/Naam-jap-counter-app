package com.naamjap.counter.ui.main

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.WindowManager
import android.view.animation.AlphaAnimation
import android.view.animation.Animation
import android.view.animation.ScaleAnimation
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.naamjap.counter.R
import com.naamjap.counter.data.db.NaamDatabase
import com.naamjap.counter.data.repository.NaamRepository
import com.naamjap.counter.databinding.ActivityMainBinding
import com.naamjap.counter.notification.NaamAlarmScheduler
import com.naamjap.counter.notification.NaamNotificationManager
import com.naamjap.counter.ui.settings.SettingsActivity
import com.naamjap.counter.ui.trophies.TrophiesFragment
import com.naamjap.counter.ui.trophies.TrophyEngine
import com.naamjap.counter.utils.MilestoneUtils
import com.naamjap.counter.utils.PreferenceManager
import com.naamjap.counter.viewmodel.MainViewModel
import com.naamjap.counter.viewmodel.MainViewModelFactory

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var prefManager: PreferenceManager

    private val viewModel: MainViewModel by viewModels {
        val db = NaamDatabase.getInstance(this)
        MainViewModelFactory(NaamRepository(db.dailyNaamDao()), PreferenceManager(this))
    }

    private var isSleepMode = false
    private var previousBrightness = -1f

    // Android 13+ notification permission launcher
    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted && prefManager.areRemindersEnabled) {
            NaamAlarmScheduler.schedule(this)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = ""

        prefManager = PreferenceManager(this)

        initNotifications()
        setupObservers()
        setupClickListeners()
    }

    private fun initNotifications() {
        // Always create the channel (safe to call multiple times)
        NaamNotificationManager.createChannel(this)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // Android 13+ needs POST_NOTIFICATIONS permission
            when {
                ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                        == PackageManager.PERMISSION_GRANTED -> {
                    // Already granted — schedule if enabled
                    if (prefManager.areRemindersEnabled) {
                        NaamAlarmScheduler.schedule(this)
                    }
                }
                shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS) -> {
                    // Show rationale first, then request
                    MaterialAlertDialogBuilder(this)
                        .setTitle("Enable Naam Jap Reminders")
                        .setMessage("Allow NaamJap to send hourly reminders so you never miss your jap. Each reminder carries a unique spiritual message.")
                        .setPositiveButton("Allow") { _, _ ->
                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                        .setNegativeButton("Not now", null)
                        .show()
                }
                else -> {
                    // Request directly
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
        } else {
            // Android < 13 — no runtime permission needed
            if (prefManager.areRemindersEnabled) {
                NaamAlarmScheduler.schedule(this)
            }
        }
    }

    private fun setupObservers() {
        viewModel.totalNaam.observe(this) { total ->
            binding.tvTotalNaam.text = total.toString()
            updateMilestoneText(total)
            checkTrophyUnlocks(total)
        }

        viewModel.todaysNaam.observe(this) { count ->
            binding.tvTodaysNaam.text = count.toString()
            binding.tvMalaCount.text = (count / 108).toString()
            val progress = (count % 108).toInt()
            binding.progressBar.progress = progress
            binding.tvProgressText.text = "$progress / 108"
            binding.tvSleepCount.text = count.toString()
        }

        viewModel.streak.observe(this) { streak ->
            binding.tvStreakValue.text = "$streak 🔥"
            animateStreak()
        }

        viewModel.milestoneEvent.observe(this) { milestone ->
            if (milestone != null) {
                MaterialAlertDialogBuilder(this)
                    .setTitle("🎉 Milestone Reached!")
                    .setMessage("You have completed ${MilestoneUtils.milestoneLabel(milestone)} naam!\nKeep going!")
                    .setPositiveButton("Keep Going!", null)
                    .show()
                viewModel.consumeMilestoneEvent()
            }
        }

        viewModel.errorEvent.observe(this) { error ->
            if (error != null) {
                Toast.makeText(this, error, Toast.LENGTH_SHORT).show()
                viewModel.consumeErrorEvent()
            }
        }
    }

    private fun setupClickListeners() {
        binding.tvNaamLabel.text = prefManager.naamLabel

        binding.btnJap.setOnClickListener {
            viewModel.onTap()
        }

        binding.btnSleep.setOnClickListener {
            enterSleepMode()
        }

        binding.btnSleepTap.setOnClickListener {
            viewModel.onTap()
            flashSleepCount()
        }

        binding.btnExitSleep.setOnClickListener {
            exitSleepMode()
        }
    }

    private fun updateMilestoneText(total: Long) {
        val next = MilestoneUtils.nextMilestone(total)
        if (next != null) {
            val remaining = next - total
            binding.tvMilestoneText.text = "$remaining more for ${MilestoneUtils.milestoneLabel(next)} milestone"
        } else {
            binding.tvMilestoneText.text = "🕉️ All milestones reached!"
        }
    }

    private fun checkTrophyUnlocks(total: Long) {
        val prevTotal = prefManager.lastSeenTrophyTotal
        if (total > prevTotal) {
            val crossed = TrophyEngine.crossedTrophies(prevTotal, total)
            // Avoid flooding the UI with dozens of snackbars if a big manual
            // entry jumps across many trophies at once — show the highest one.
            crossed.maxByOrNull { it.progressTarget }?.let { trophy ->
                Snackbar.make(binding.root, "🏆 Trophy Unlocked: ${trophy.title}", Snackbar.LENGTH_LONG).show()
            }
        }
        prefManager.lastSeenTrophyTotal = total
    }

    private fun enterSleepMode() {
        isSleepMode = true
        binding.sleepOverlay.visibility = android.view.View.VISIBLE
        val lp = window.attributes
        previousBrightness = lp.screenBrightness
        lp.screenBrightness = 0.02f
        window.attributes = lp
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }

    private fun exitSleepMode() {
        isSleepMode = false
        binding.sleepOverlay.visibility = android.view.View.GONE
        val lp = window.attributes
        lp.screenBrightness = if (previousBrightness < 0)
            WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
        else
            previousBrightness
        window.attributes = lp
        window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }

    private fun flashSleepCount() {
        val anim = AlphaAnimation(0.4f, 1.0f).apply {
            duration = 300
            repeatCount = 0
            fillAfter = true
        }
        binding.tvSleepCount.startAnimation(anim)
    }

    private fun animateStreak() {
        val pulse = ScaleAnimation(
            1.0f, 1.3f, 1.0f, 1.3f,
            Animation.RELATIVE_TO_SELF, 0.5f,
            Animation.RELATIVE_TO_SELF, 0.5f
        ).apply {
            duration = 300
            repeatCount = 1
            repeatMode = Animation.REVERSE
        }
        binding.tvStreakValue.startAnimation(pulse)
    }

    override fun onResume() {
        super.onResume()
        binding.tvNaamLabel.text = prefManager.naamLabel
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_settings -> {
                startActivity(Intent(this, SettingsActivity::class.java))
                true
            }
            R.id.action_trophies -> {
                supportFragmentManager.beginTransaction()
                    .replace(R.id.fragment_container, TrophiesFragment())
                    .addToBackStack(null)
                    .commit()
                binding.fragmentContainer.visibility = android.view.View.VISIBLE
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    @Suppress("DEPRECATION")
    override fun onBackPressed() {
        when {
            isSleepMode -> exitSleepMode()
            binding.fragmentContainer.visibility == android.view.View.VISIBLE -> {
                if (supportFragmentManager.backStackEntryCount > 0) {
                    supportFragmentManager.popBackStack()
                }
                binding.fragmentContainer.visibility = android.view.View.GONE
            }
            else -> super.onBackPressed()
        }
    }

    private fun Long.toDisplayString(): String {
        return when {
            this >= 10_000_000 -> "${this / 10_000_000}Cr"
            this >= 100_000    -> "${this / 100_000}L"
            this >= 1_000      -> "${this / 1_000}K"
            else               -> this.toString()
        }
    }
}
