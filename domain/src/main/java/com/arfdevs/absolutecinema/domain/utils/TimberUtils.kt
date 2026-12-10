package com.arfdevs.absolutecinema.domain.utils

import timber.log.Timber

const val TAG = "ARFDEV"

internal fun Any.timberDebug(
    message: String,
    tag: String = TAG,
) = Timber.tag("$tag:${this::class.java.simpleName}").d(message)

internal fun Any.timberError(
    message: String,
    tag: String = TAG,
) = Timber.tag("$tag:${this::class.java.simpleName}").e(message)

internal fun Any.timberError(
    message: String,
    exception: Exception,
    tag: String = TAG,
) = Timber.tag("$tag:${this::class.java.simpleName}").e(exception, message)

internal fun Any.timberError(
    message: String,
    throwable: Throwable,
    tag: String = TAG,
) = Timber.tag("$tag:${this::class.java.simpleName}").e(throwable, message)

internal fun Any.timberWtf(
    message: String,
    tag: String = TAG,
) = Timber.tag("$tag::${this::class.java.simpleName}").wtf(message)

internal fun Any.timberWarning(
    message: String,
    tag: String = TAG,
) = Timber.tag("$tag:${this::class.java.simpleName}").w(message)
