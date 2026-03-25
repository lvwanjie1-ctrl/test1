package com.lwj.mynewlab.arouterTest.interceptor

import android.content.Context
import android.os.Trace
import android.util.Log
import android.view.LayoutInflater
import androidx.compose.ui.layout.Layout
import androidx.core.view.LayoutInflaterCompat
import com.alibaba.android.arouter.facade.Postcard
import com.alibaba.android.arouter.facade.annotation.Interceptor
import com.alibaba.android.arouter.facade.callback.InterceptorCallback
import com.alibaba.android.arouter.facade.template.IInterceptor

@Interceptor(priority = 8, name = "测试拦截器")
class TestInterceptor : IInterceptor {
    override fun process(postcard: Postcard, callback: InterceptorCallback) {
        // 1. 添加埋点开始
        Trace.beginSection("ARouter_TestInterceptor_Process")
        
        try {
            Log.d("ARouter", "Intercepting navigation to: ${postcard.path}")
            
            if (postcard.path == "/test/activity") {
                Log.d("ARouter", "TestInterceptor: Accessing sensitive path, processing with delay...")
                
                // 2. 模拟耗时操作 500ms
                Thread.sleep(500)
                
                // 你可以在这里做权限检查、参数修改等。
            }
            
            callback.onContinue(postcard)
        } finally {
            // 3. 必须在 finally 中结束埋点，确保即使发生异常也能闭合标签
            Trace.endSection()
        }

    }

    override fun init(context: Context?) {
        Log.d("ARouter", "TestInterceptor initialized")
    }
}
