package com.lwj.mynewlab.arouterTest.provider

import android.content.Context
import com.alibaba.android.arouter.facade.template.IProvider

interface HelloProvider : IProvider {
    fun sayHello(name: String): String
}