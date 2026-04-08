package com.nomorebets.app

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Hilt application class.
 * Must be registered in AndroidManifest.xml as android:name=".NoMoreBetsApp"
 */
@HiltAndroidApp
class NoMoreBetsApp : Application()