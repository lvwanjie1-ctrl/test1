package com.lwj.mynewlab.testComponent.lifecycle

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * 1. 定义一个观察者：通过实现 DefaultLifecycleObserver 接口。
 * 这是目前官方推荐的监听生命周期的方式（取代了废弃的 @OnLifecycleEvent 注解）。
 */
class MyLocationListener : DefaultLifecycleObserver {
    private val TAG = "LifecycleDemo"

    override fun onStart(owner: LifecycleOwner) {
        Log.d(TAG, "onStart: 开始监听定位 (Active)")
    }

    override fun onStop(owner: LifecycleOwner) {
        Log.d(TAG, "onStop: 停止监听定位 (Inactive)")
    }

    override fun onResume(owner: LifecycleOwner) {
        Log.d(TAG, "onResume: 页面可见，可以恢复动画或请求")
    }

    override fun onDestroy(owner: LifecycleOwner) {
        Log.d(TAG, "onDestroy: 彻底销毁，释放资源")
    }
}

/**
 * 2. 在 Activity 中使用 Lifecycle
 */
class LifecycleDemoActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // --- 核心用法 A：添加观察者 ---
        val locationListener = MyLocationListener()
        // 直接将观察者与 Activity 生命周期绑定
        lifecycle.addObserver(locationListener)

        // --- 核心用法 B：使用 lifecycleScope (协程支持) ---
        // 这个协程会在 Activity 销毁时自动取消，防止内存泄漏
        lifecycleScope.launch {
            Log.d("LifecycleDemo", "协程启动...")
            delay(5000)
            Log.d("LifecycleDemo", "协程运行中 (如果 Activity 没销毁，你就能看到这行)")
        }

        // --- 核心用法 C：repeatOnLifecycle ---
        // 专门用于 UI 层的 Flow 收集，只在 STARTED 状态及以上运行
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                // 当页面退到后台，这里会自动挂起；回到前台，这里会自动重启
                Log.d("LifecycleDemo", "进入 STARTED 状态，开始执行 UI 相关任务")
            }
        }
    }

    /**
     * 核心用法 D：手动查询当前状态
     */
    private fun checkState() {
        if (lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) {
            // 当前处于可见或活跃状态
        }
    }
}
