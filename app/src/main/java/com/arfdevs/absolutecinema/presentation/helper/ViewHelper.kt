package com.arfdevs.absolutecinema.presentation.helper

import android.view.View

fun View.gone() {
    this.visibility = View.GONE
}

fun View.visible() {
    this.visibility = View.VISIBLE
}

fun View.invisible() {
    this.visibility = View.INVISIBLE
}

fun View.visibleIf(state: Boolean) {
    if (state) {
        this.visibility = View.VISIBLE
    } else {
        this.visibility = View.GONE
    }
}

fun View.goneIf(state: Boolean) {
    if (state) {
        this.visibility = View.GONE
    } else {
        this.visibility = View.VISIBLE
    }
}
