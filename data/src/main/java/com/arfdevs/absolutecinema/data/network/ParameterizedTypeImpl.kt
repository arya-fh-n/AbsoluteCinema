package com.arfdevs.absolutecinema.data.network

import java.lang.reflect.ParameterizedType
import java.lang.reflect.Type

class ParameterizedTypeImpl(
    private val rawType: Class<*>,
    private vararg val typeArguments: Type
) : ParameterizedType {
    override fun getActualTypeArguments(): Array<out Type> = typeArguments
    override fun getRawType(): Type = rawType
    override fun getOwnerType(): Type? = null
}
