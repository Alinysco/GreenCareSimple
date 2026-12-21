package com.greencare

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.greencare.ui.navigation.GreenCareNavHost
import com.greencare.ui.theme.GreenCareTheme

/**
 * MainActivity hérite de AppCompatActivity pour supporter directement
 * AndroidFragment<PlantGalleryFragment> via FragmentManager et XML ViewBinding.
 */
class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GreenCareTheme {
                GreenCareNavHost()
            }
        }
    }
}
