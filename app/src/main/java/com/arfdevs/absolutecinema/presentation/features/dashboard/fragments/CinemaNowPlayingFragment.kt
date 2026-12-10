package com.arfdevs.absolutecinema.presentation.features.dashboard.fragments

import androidx.fragment.app.Fragment
import com.arfdevs.absolutecinema.base.BaseFragment
import com.arfdevs.absolutecinema.databinding.FragmentCinemaNowPlayingBinding

class CinemaNowPlayingFragment : BaseFragment<
    FragmentCinemaNowPlayingBinding>(
    FragmentCinemaNowPlayingBinding::inflate
    ) {

    override fun initView() {
        applyInsets(applyTop = false, applyBottom = false)
    }

}