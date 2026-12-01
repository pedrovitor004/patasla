package com.example.patasla

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.patasla.data.local.database.AppDatabase
import com.example.patasla.data.remote.RetrofitClient
import com.example.patasla.data.repository.PetRepository
import com.example.patasla.ui.navigation.AppNavigation
import com.example.patasla.ui.theme.PatasLaTheme
import com.example.patasla.ui.viewmodel.PetViewModel
import com.example.patasla.ui.viewmodel.PetViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.BLACK),
            navigationBarStyle = SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.BLACK)
        )
        val factory = PetViewModelFactory(
            PetRepository(
                RetrofitClient.pets,
                AppDatabase.getInstance(applicationContext).favoritePets(),
                getSharedPreferences("pet_ownership", MODE_PRIVATE)
            )
        )
        setContent {
            PatasLaTheme {
                val petViewModel: PetViewModel = viewModel(factory = factory)
                AppNavigation(petViewModel)
            }
        }
    }
}
