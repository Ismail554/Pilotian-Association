package com.innovationIT.fulgazipilotassociation;

import android.util.Log;
import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetroficClient {
    private static Retrofit retrofit = null;
    private static String BASE_URL = "https://pilotian2007.digiins.net/api/";
 //   private static String BASE_URL = "http://192.168.0.106:8001/api/";

    public static Retrofit getRetrofit(){
        if( retrofit == null){
            HttpLoggingInterceptor logging = new HttpLoggingInterceptor(message -> 
                Log.d("RetrofitLog", message)
            );
            logging.setLevel(HttpLoggingInterceptor.Level.BODY);

            OkHttpClient client = new OkHttpClient.Builder()
                    .addInterceptor(logging)
                    .build();

            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(client)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit;
    }
}
