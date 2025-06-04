package com.ismail.fulgazipilotassociation;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetroficClient {
    private static Retrofit retrofit = null;
    private static String BASE_URL = "http://192.168.0.112:8000/api/";

    public static Retrofit getRetrofit(){
        if( retrofit == null){

//            optional for debugging    if needed . althrough i have no idea how to use it
            HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
            logging.setLevel(HttpLoggingInterceptor.Level.BODY); // Logs request and response bodies

            OkHttpClient client = new OkHttpClient.Builder()
                    .addInterceptor(logging) // Add the interceptor to your OkHttpClient
                    .build();

            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit;
    }
}
