package com.kotytoty.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.kotytoty.app.notifications.ReminderNotifications
import com.kotytoty.app.ui.KotyTotyRoot

class MainActivity : ComponentActivity() {

    private val viewModel: AppViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        ReminderNotifications.ensureChannel(this)
        // فحص تحديث صامت، مرة كل ٢٤ ساعة على الأكثر.
        viewModel.checkForUpdates(manual = false)
        setContent {
            KotyTotyRoot(viewModel)
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshDay()
    }
}
