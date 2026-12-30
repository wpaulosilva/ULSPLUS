package upca.example.healthsolutions.ulsplus

import android.app.Application
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.functions.FirebaseFunctions
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class ULSPlusApp : Application() {
    override fun onCreate() {
        super.onCreate()
        if (BuildConfig.FUNCOES_LOCAIS) {
            FirebaseFunctions.getInstance("europe-west1").useEmulator("127.0.0.1", 5001)
        }
        if (packageName.endsWith(".demo")) {
            FirebaseAuth.getInstance().useEmulator("127.0.0.1", 9099)
            FirebaseFirestore.getInstance().useEmulator("127.0.0.1", 8080)
        }
    }
}
