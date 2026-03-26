package com.lwj.mynewlab.testComponent.livedata

import androidx.annotation.MainThread
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.Observer

/**
 * 支持多个观察者的非粘性 LiveData
 */
class SingleLiveEvent<T> : MutableLiveData<T>() {

    // 当前数据的版本号
    private var mVersion = 0

    @MainThread
    override fun observe(owner: LifecycleOwner, observer: Observer<in T>) {
        // 关键点 1：注册时记录当前版本号，标记该观察者是从哪个版本开始观察的
        val startVersion = mVersion
        
        // 关键点 2：使用包装类，确保逻辑正确且支持销毁
        super.observe(owner, object : Observer<T> {
            override fun onChanged(value: T) {
                // 关键点 3：只有当数据版本号大于注册时的版本号，才回调
                if (mVersion > startVersion) {
                    observer.onChanged(value)
                }
            }
        })
    }

    @MainThread
    override fun setValue(value: T?) {
        // 每次设置新值，版本号自增
        mVersion++
        super.setValue(value)
    }

    // 注意：无需重写 postValue，因为 MutableLiveData.postValue 内部最终会调用 setValue
}
