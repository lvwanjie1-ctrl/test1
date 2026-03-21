package com.lwj.mynewlab.arouterTest.provider

import android.content.Context
import android.util.Log
import com.alibaba.android.arouter.facade.annotation.Route

@Route(path = "/service/hello")
class HelloProviderImpl : HelloProvider {
    override fun sayHello(name: String): String {
        return "Hello, $name! This is from HelloProvider."
    }

    override fun init(context: Context?) {
        Log.d("ARouter", "HelloProviderImpl initialized")
    }
}