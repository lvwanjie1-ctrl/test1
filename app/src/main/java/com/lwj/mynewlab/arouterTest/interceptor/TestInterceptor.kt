package com.lwj.mynewlab.arouterTest.interceptor

import android.content.Context
import android.util.Log
import com.alibaba.android.arouter.facade.Postcard
import com.alibaba.android.arouter.facade.annotation.Interceptor
import com.alibaba.android.arouter.facade.callback.InterceptorCallback
import com.alibaba.android.arouter.facade.template.IInterceptor

@Interceptor(priority = 8, name = "测试拦截器")
class TestInterceptor : IInterceptor {
    override fun process(postcard: Postcard, callback: InterceptorCallback) {
        Log.d("ARouter", "Intercepting navigation to: ${postcard.path}")
        
        if (postcard.path == "/test/activity") {
            Log.d("ARouter", "TestInterceptor: Accessing sensitive path, processing...")
            // 你可以在这里做权限检查、参数修改等。
            // 如果不调用 callback.onContinue(postcard)，跳转会被拦截。
        }
        
        callback.onContinue(postcard)
    }

    override fun init(context: Context?) {
        Log.d("ARouter", "TestInterceptor initialized")
    }
}