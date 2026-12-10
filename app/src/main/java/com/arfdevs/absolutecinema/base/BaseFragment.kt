package com.arfdevs.absolutecinema.base

import android.R.attr.left
import android.R.attr.right
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsAnimationCompat
import androidx.core.view.WindowInsetsAnimationCompat.Callback.DISPATCH_MODE_CONTINUE_ON_SUBTREE
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.fragment.app.Fragment
import androidx.viewbinding.ViewBinding

abstract class BaseFragment<VB : ViewBinding>(
    private val bindingInflater: (inflater: LayoutInflater, container: ViewGroup?, attachToParent: Boolean) -> VB
) : Fragment() {
    private var _binding: VB? = null

    protected val binding: VB
        get() = checkNotNull(_binding) {
            "Binding is null."
        }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = bindingInflater.invoke(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        applyInsets(applyBottom = false)
        initView()
    }

    fun applyInsets(
        applyTop: Boolean = true,
        applyBottom: Boolean = true,
        applyHorizontal: Boolean = false,
    ) {
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.updatePadding(
                top = if (applyTop) systemBars.top else v.paddingTop,
                bottom = if (applyBottom) systemBars.bottom else v.paddingBottom,
                left = if (applyHorizontal) systemBars.left else v.paddingLeft,
                right = if (applyHorizontal) systemBars.right else v.paddingRight,
            )
            insets
        }
    }

    fun applyInsetsWithKeyboardAnimation(
        applyTop: Boolean = false,
        applyBottom: Boolean = true,
        applyHorizontal: Boolean = false
    ) {
        var baseBottomPadding = 0
        var viewBottomOffset = 0 // actual gap between fragment bottom and window bottom

        // Updates whenever the view is laid out (accounts for BottomNav, headers, etc.)
        binding.root.addOnLayoutChangeListener { v, _, _, _, _, _, _, _, _ ->
            val location = IntArray(2)
            v.getLocationInWindow(location)
            viewBottomOffset = v.rootView.height - (location[1] + v.height)
        }

        // Keyboard overlap relative to THIS fragment's actual bottom edge
        fun imeOffset(insets: WindowInsetsCompat): Int {
            val ime = insets.getInsets(WindowInsetsCompat.Type.ime())
            return maxOf(0, ime.bottom - viewBottomOffset)
        }

        ViewCompat.setWindowInsetsAnimationCallback(
            binding.root,
            object : WindowInsetsAnimationCompat.Callback(DISPATCH_MODE_CONTINUE_ON_SUBTREE) {
                override fun onProgress(
                    insets: WindowInsetsCompat,
                    runningAnimations: MutableList<WindowInsetsAnimationCompat>
                ): WindowInsetsCompat {
                    binding.root.updatePadding(
                        bottom = maxOf(baseBottomPadding, imeOffset(insets))
                    )
                    return insets
                }
            }
        )

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            baseBottomPadding = if (applyBottom) systemBars.bottom else 0

            v.updatePadding(
                top = if (applyTop) systemBars.top else v.paddingTop,
                bottom = maxOf(baseBottomPadding, imeOffset(insets)),
                left = if (applyHorizontal) systemBars.left else v.paddingLeft,
                right = if (applyHorizontal) systemBars.right else v.paddingRight,
            )
            insets
        }
    }

    protected fun applyStatusBarInset(view: View = binding.root) {
        ViewCompat.setOnApplyWindowInsetsListener(view) { v, insets ->
            v.updatePadding(top = insets.getInsets(WindowInsetsCompat.Type.systemBars()).top)
            insets // pass through
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    abstract fun initView()

}