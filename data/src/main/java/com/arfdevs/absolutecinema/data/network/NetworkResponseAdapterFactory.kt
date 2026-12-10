package com.arfdevs.absolutecinema.data.network

import retrofit2.Call
import retrofit2.CallAdapter
import retrofit2.Retrofit
import java.lang.reflect.ParameterizedType
import java.lang.reflect.Type

class NetworkResponseAdapterFactory : CallAdapter.Factory() {

    override fun get(
        returnType: Type,
        annotations: Array<out Annotation>,
        retrofit: Retrofit
    ): CallAdapter<*, *>? {
        if (Call::class.java != getRawType(returnType)) {
            return null
        }

        check(returnType is ParameterizedType) {
            "return type must be parameterized as Call<NetworkResultWrapper<Foo>> or Call<NetworkResultWrapper<out Foo>>"
        }

        val responseType = getParameterUpperBound(0, returnType)
        if (getRawType(responseType) != NetworkResultWrapper::class.java) {
            return null
        }

        check(responseType is ParameterizedType) {
            "response must be parameterized as NetworkResultWrapper<Foo> or NetworkResultWrapper<out Foo>"
        }

        val successType = getParameterUpperBound(0, responseType)

        return NetworkResponseCallAdapter<Any>(successType)
    }
}
