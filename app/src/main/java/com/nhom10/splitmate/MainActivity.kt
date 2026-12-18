package com.nhom10.splitmate

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.nhom10.splitmate.ui.navigation.SplitMateNavGraph
import com.nhom10.splitmate.ui.theme.SplitMateTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SplitMateTheme {
                SplitMateNavGraph()
            }
        }
    }
}
