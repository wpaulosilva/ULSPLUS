package upca.example.healthsolutions.ulsplus

import android.app.Application
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class ULSPlusApp : Application() {
    override fun onCreate() {
        super.onCreate()
        if (packageName.endsWith(".demo")) {
            FirebaseAuth.getInstance().useEmulator("127.0.0.1", 9099)
            FirebaseFirestore.getInstance().useEmulator("127.0.0.1", 8080)
        }
    }
}
