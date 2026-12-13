package id.ac.ub.kampusku.network

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object SupabaseClient {

    private const val BASE_URL = "https://fojoybzivnrmccecsvfm.supabase.co/rest/v1/"
    private const val PUBLISHABLE_KEY = "sb_publishable_zRjQjU1YxzGQvgxFaLXb_w_xXTp5HwT"

    private val httpClient = OkHttpClient.Builder()
        .addInterceptor { chain ->
            val request = chain.request().newBuilder()
                .addHeader("apikey", PUBLISHABLE_KEY)
                .build()
            chain.proceed(request)
        }
        .build()

    val spotApi: SpotApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(httpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(SpotApiService::class.java)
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