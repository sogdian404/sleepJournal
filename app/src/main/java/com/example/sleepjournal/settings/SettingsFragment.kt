package com.example.sleepjournal.settings

import android.Manifest
import android.app.TimePickerDialog
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import androidx.fragment.app.Fragment
import com.example.sleepjournal.databinding.FragmentSettingsBinding
import com.example.sleepjournal.notifications.BedtimeAlarmScheduler
import com.example.sleepjournal.notifications.SleepNotificationHelper

class SettingsFragment : Fragment() {
    private val prefs by lazy {
        requireContext().getSharedPreferences(
            "app_settings",
            Context.MODE_PRIVATE
        )
    }
   private val notificationPermissionLauncher = registerForActivityResult( ActivityResultContracts.RequestPermission())
   {
       isGranted ->
       context?.let { ctx ->
           if (!isGranted){
           _binding?.notificationsOn?.isChecked = false

           prefs.edit {
               putBoolean("bedtime_reminder_enabled", false)
           }

           Toast.makeText(ctx,
               "Разрешение на уведомлнение не предоставлено",
               Toast.LENGTH_LONG).show()
       }
       }



   }
    private var bedtimeMinutes: Int = 0
    private  var targetSleepMinutes : Int = 0
    private  var _binding: FragmentSettingsBinding?=null
    private  val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater,container,false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupDateTimePickers()
        updateDateTimeBtns()
        binding.saveBtn.setOnClickListener {
            val reminderEnabled = binding.notificationsOn.isChecked

            prefs.edit {
                putInt("bedtime_minutes", bedtimeMinutes)
                putInt("target_sleep_minutes", targetSleepMinutes)
                putBoolean("bedtime_reminder_enabled", reminderEnabled)
            }

            if (reminderEnabled) {
                BedtimeAlarmScheduler.schedule(
                    requireContext(),
                    bedtimeMinutes
                )
            } else {
                BedtimeAlarmScheduler.cancel(requireContext())
            }
        }
    }
    private fun setupDateTimePickers()
    {
        //начально значиение для засыпания и пробуждения
        bedtimeMinutes = prefs.getInt("bedtime_minutes",1380)
        targetSleepMinutes = prefs.getInt("target_sleep_minutes",480)
        binding.notificationsOn.isChecked = prefs.getBoolean("bedtime_reminder_enabled",false)

        binding.notificationsOn.setOnCheckedChangeListener {_,isChecked->
            if (!isChecked) return@setOnCheckedChangeListener

            if (Build.VERSION.SDK_INT>= Build.VERSION_CODES.TIRAMISU) {
                val permissionGranted = ContextCompat.checkSelfPermission(
                    requireContext(),
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
                if (!permissionGranted) {
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }


        }
        binding.bedtimeMinutesBtn.setOnClickListener {
            showTimePicker(bedtimeMinutes){
                bedtimeMinutes = it
                updateDateTimeBtns()
            }
        }
        binding.targetSleepMinutesBtn.setOnClickListener {
            showTimePicker(targetSleepMinutes)
            {
                targetSleepMinutes = it
                updateDateTimeBtns()
            }
        }

    }

    private fun showTimePicker(
        initialMinutes: Int,
        onSelected: (Int) -> Unit
    ) {
        TimePickerDialog(
            requireContext(),
            { _, hour, minute ->
                val time = hour * 60 + minute
                onSelected(time)
            },
            initialMinutes / 60,
            initialMinutes % 60,
            true
        ).show()
    }
    private  fun updateDateTimeBtns(){
        binding.bedtimeMinutesBtn.text = minutesToHhMm(bedtimeMinutes)
        binding.targetSleepMinutesBtn.text = minutesToHhMm(targetSleepMinutes)

    }
    fun minutesToHhMm(totalMinutes: Int): String {
        val hours = totalMinutes / 60
        val mins = totalMinutes % 60
        return String.format("%02d:%02d", hours, mins)
    }
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}