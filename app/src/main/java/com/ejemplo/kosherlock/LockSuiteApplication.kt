package com.ejemplo.kosherlock

import android.app.Application
import android.content.Intent
import android.os.Build
import com.ejemplo.kosherlock.mdm.PolicyManager
import com.ejemplo.kosherlock.service.WatchdogForegroundService
import com.google.firebase.FirebaseApp

class KosherlockApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        
        // 1. Inicializar Firebase
        try {
            FirebaseApp.initializeApp(this)
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // Inicializar LocaleManager
        com.ejemplo.kosherlock.util.LocaleManager.init(this)

        // 2. Re-aplicar restricciones MDM locales
        PolicyManager(this).reapplyAllRestrictions()

        // 3. Iniciar el servicio Watchdog persistentemente
        val serviceIntent = Intent(this, WatchdogForegroundService::class.java)
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                startForegroundService(serviceIntent)
            } else {
                startService(serviceIntent)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // 3b. Garantizar que la VPN se inicie inmediatamente si la requiere la configuración
        com.ejemplo.kosherlock.receiver.BootReceiver.ensureVpnRunning(this)

        // 4. Marcar el dispositivo como "En línea" de forma casi instantánea al iniciar la app
        //    (solo escribe el timestamp lastSeen, sin esperar la sincronización completa)
        try {
            com.ejemplo.kosherlock.util.FirebaseDeviceSync.syncLastSeenOnly(this)
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // 5. Sincronizar información completa del dispositivo de forma proactiva
        try {
            com.ejemplo.kosherlock.util.FirebaseDeviceSync.syncDeviceInfo(this)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
