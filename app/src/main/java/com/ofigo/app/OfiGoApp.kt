package com.ofigo.app

import android.app.Application
import com.ofigo.app.data.AppState
import com.ofigo.app.ui.kit.Fonts

/** Punto de arranque: carga el estado guardado y la tipografía antes de abrir cualquier pantalla. */
class OfiGoApp : Application() {
    override fun onCreate() {
        super.onCreate()
        AppState.init(this)
        Fonts.load(this)
    }
}
