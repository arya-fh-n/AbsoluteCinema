package com.arfdevs.absolutecinema.base

import android.os.Bundle
import android.view.LayoutInflater
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsAnimationCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.viewbinding.ViewBinding

abstract class BaseActivity<VB : ViewBinding>(
    private val bindingInflater: (LayoutInflater) -> VB
) : AppCompatActivity() {

    private var _binding: VB? = null
    protected val binding: VB
        get() = checkNotNull(_binding) {
            "Binding is null."
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        _binding = bindingInflater.invoke(layoutInflater)
        setContentView(binding.root)
        enableEdgeToEdge()

        initView(savedInstanceState)
    }

    protected abstract fun initView(savedInstanceState: Bundle?)

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }

    protected fun applyInsets(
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

    protected fun applyInsetsWithKeyboardAnimation(
        applyTop: Boolean = true,
        applyHorizontal: Boolean = false,
    ) {
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.updatePadding(
                top = if (applyTop) systemBars.top else v.paddingTop,
                bottom = systemBars.bottom, // nav bar only, never ime — prevents flicker
                left = if (applyHorizontal) systemBars.left else v.paddingLeft,
                right = if (applyHorizontal) systemBars.right else v.paddingRight,
            )
            insets
        }

        binding.root.post {
            ViewCompat.setWindowInsetsAnimationCallback(
                binding.root,
                object : WindowInsetsAnimationCompat.Callback(DISPATCH_MODE_CONTINUE_ON_SUBTREE) {
                    override fun onProgress(
                        insets: WindowInsetsCompat,
                        runningAnimations: MutableList<WindowInsetsAnimationCompat>
                    ): WindowInsetsCompat {
                        val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
                        val ime = insets.getInsets(WindowInsetsCompat.Type.ime())
                        binding.root.updatePadding(
                            top = if (applyTop) systemBars.top else binding.root.paddingTop,
                            bottom = maxOf(systemBars.bottom, ime.bottom), // smooth animated value
                            left = if (applyHorizontal) systemBars.left else binding.root.paddingLeft,
                            right = if (applyHorizontal) systemBars.right else binding.root.paddingRight,
                        )
                        return insets
                    }
                }
            )
        }
    }

}
