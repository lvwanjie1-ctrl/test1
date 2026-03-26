package com.lwj.mynewlab.testComponent.livedata

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.Observer

/**
 * 演示如何使用 Event 包装类处理“一次性事件”（如导航、弹窗）
 */
class EventDemoViewModel : ViewModel() {

    // 1. 定义一个包装了 Event 的 MutableLiveData
    private val _navigateToDetails = MutableLiveData<Event<String>>()
    val navigateToDetails: LiveData<Event<String>> = _navigateToDetails

    fun userClickedItem(itemId: String) {
        // 2. 触发事件：将数据包装在 Event 中
        _navigateToDetails.value = Event(itemId)
    }
}

/**
 * 示例：在 Activity/Fragment 中的使用方法
 */
/*
viewModel.navigateToDetails.observe(this, Observer { event ->
    // 3. 使用 getContentIfNotHandled() 获取内容
    // 如果已经处理过（比如旋屏后重新观察），则返回 null
    event.getContentIfNotHandled()?.let { itemId ->
        // 执行跳转或显示 Toast
        println("Navigating to $itemId")
    }
})
*/

/**
 * 【进阶技巧】自定义一个 EventObserver，让代码更简洁
 */
class EventObserver<T>(private val onEventUnhandledContent: (T) -> Unit) : Observer<Event<T>> {
    override fun onChanged(event: Event<T>) {
        event.getContentIfNotHandled()?.let {
            onEventUnhandledContent(it)
        }
    }
}

/**
 * 使用 EventObserver 后的效果：
 * viewModel.navigateToDetails.observe(this, EventObserver { itemId ->
 *     // 直接处理业务逻辑，不需要再手动判断 getContentIfNotHandled
 *     openDetails(itemId)
 * })
 */
