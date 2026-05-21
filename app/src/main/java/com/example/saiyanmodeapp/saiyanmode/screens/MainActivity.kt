package com.example.saiyanmodeapp.saiyanmode.screens

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.Surface
import androidx.navigation.compose.rememberNavController
import com.example.saiyanmodeapp.saiyanmode.navigation.NavGraph
import com.example.saiyanmodeapp.saiyanmode.ui.theme.SaiyanModeTheme

private const val TAG = "SaiyanMode"

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SaiyanModeTheme {
                Surface {
                    val navController = rememberNavController()
                    NavGraph(navController = navController)
                }
            }
        }
        Log.v(TAG, "onCreate")
    }

    override fun onStart()   { super.onStart();   Log.v(TAG, "onStart") }
    override fun onResume()  { super.onResume();  Log.v(TAG, "onResume") }
    override fun onPause()   { super.onPause();   Log.v(TAG, "onPause") }
    override fun onStop()    { super.onStop();    Log.v(TAG, "onStop") }
    override fun onDestroy() { super.onDestroy(); Log.v(TAG, "onDestroy") }
}
