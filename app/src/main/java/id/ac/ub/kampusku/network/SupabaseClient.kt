package id.ac.ub.kampusku.network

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

    private fun retrofit(baseUrl: String): Retrofit = Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(httpClient)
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
    val catatanApi: CatatanApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(httpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(CatatanApiService::class.java)
    }
}