package upca.example.healthsolutions.ulsplus

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit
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
    // sem rede, desiste ao fim de 10 segundos (as notícias guardadas já estão no ecrã)
    fun okHttpClient() : OkHttpClient = OkHttpClient.Builder()
        .callTimeout(10, TimeUnit.SECONDS)
        .build()

}
