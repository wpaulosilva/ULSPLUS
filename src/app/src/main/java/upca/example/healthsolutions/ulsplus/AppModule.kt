package upca.example.healthsolutions.ulsplus

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun firestore() : FirebaseFirestore{
        val db = FirebaseFirestore.getInstance()
        return db
    }

    @Provides
    @Singleton
    fun auth() : FirebaseAuth = FirebaseAuth.getInstance()

    // ROADMAP M2.5: pedidos HTTP (notícias da ULSBE)
    @Provides
    @Singleton
    fun okHttpClient() : OkHttpClient = OkHttpClient()

}
