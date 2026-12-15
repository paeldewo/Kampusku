package id.ac.ub.kampusku.network

import com.google.gson.GsonBuilder
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object SupabaseClient {

    private const val SUPABASE_URL = "https://fojoybzivnrmccecsvfm.supabase.co/"
    private const val PUBLISHABLE_KEY = "sb_publishable_zRjQjU1YxzGQvgxFaLXb_w_xXTp5HwT"

    private val httpClient = OkHttpClient.Builder()
        .addInterceptor { chain ->
            val request = chain.request().newBuilder()
                .addHeader("apikey", PUBLISHABLE_KEY)
                .build()
            chain.proceed(request)
        }
        .build()

    private fun retrofit(baseUrl: String, client: OkHttpClient = httpClient): Retrofit = Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    // Tabel (Spot Belajar)
    val spotApi: SpotApiService by lazy {
        retrofit("${SUPABASE_URL}rest/v1/").create(SpotApiService::class.java)
    }

    // Autentikasi (Login & Sign Up)
    val authApi: AuthApiService by lazy {
        retrofit(SUPABASE_URL).create(AuthApiService::class.java)
    }
    // Tabel (Catatan Belajar)
    val catatanApi: CatatanApiService by lazy {
        retrofit("${SUPABASE_URL}rest/v1/").create(CatatanApiService::class.java)
    }

    // Tabel (Daftar Tugas). Tabel ini dilindungi RLS: hanya pengguna yang sudah login
    // yang boleh mengakses, jadi setiap request membawa token login (Authorization).
    fun createTaskApi(tokenProvider: () -> String?): TaskApiService {
        val client = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val builder = chain.request().newBuilder()
                    .addHeader("apikey", PUBLISHABLE_KEY)
                val token = tokenProvider()
                if (!token.isNullOrBlank()) {
                    builder.addHeader("Authorization", "Bearer $token")
                }
                chain.proceed(builder.build())
            }
            .build()
        // serializeNulls: supaya kolom yang dikosongkan saat edit benar-benar dikirim sebagai null
        val gson = GsonBuilder().serializeNulls().create()
        return Retrofit.Builder()
            .baseUrl("${SUPABASE_URL}rest/v1/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
            .create(TaskApiService::class.java)
    }
}
