package com.lwj.mynewlab.arouterTest

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.lwj.mynewlab.arouterTest.provider.HelloProvider
import com.lwj.mynewlab.ui.theme.MyNewLabTheme

@Route(path = "/test/activity")
class TestActivity : ComponentActivity() {

    @Autowired
    @JvmField
    var name: String? = null

    @Autowired
    @JvmField
    var age: Int = 0

    // 1. 使用 Provider 的方式：通过依赖注入
    @Autowired
    @JvmField
    var helloProvider: HelloProvider? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ARouter.getInstance().inject(this)

        setContent {
            MyNewLabTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "ARouter Test Activity",
                            style = MaterialTheme.typography.headlineMedium
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = "Received Name: $name")
                        Text(text = "Received Age: $age")

                        Spacer(modifier = Modifier.height(24.dp))

                        Button(onClick = { testProvider() }) {
                            Text(text = "Test Provider")
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(onClick = { testInterceptor() }) {
                            Text(text = "Test Interceptor (Jump again)")
                        }
                    }
                }
            }
        }
    }

    /**
     * 演示如何使用 Provider
     */
    private fun testProvider() {
        // 方式一：使用 @Autowired 注入的实例
        val result = helloProvider?.sayHello(name ?: "Unknown")
        
        // 方式二：通过 ARouter 发现服务（如果没用 @Autowired）
        // val service = ARouter.getInstance().navigation(HelloProvider::class.java)
        // val result = service?.sayHello(name ?: "Unknown")

        Toast.makeText(this, "Provider Result: $result", Toast.LENGTH_SHORT).show()
        Log.d("ARouter", "Provider called, result: $result")
    }

    /**
     * 演示拦截器的效果
     * 拦截器是在跳转过程中自动触发的，不需要手动调用。
     * 这里通过再次发起跳转来触发我们定义的 TestInterceptor。
     */
    private fun testInterceptor() {
        Log.d("ARouter", "Starting jump to trigger interceptor...")
        ARouter.getInstance().build("/test/activity")
            .withString("name", "Interpreted Jack")
            .withInt("age", 30)
            .navigation(this) // 传入 context 可以更好地配合拦截器（比如弹窗提示）
    }

    public fun jump() {
        ARouter.getInstance().build("/test/activity")
            .withString("name", "Jack")
            .withInt("age", 25)
            .navigation()

        startActivity(Intent(this, TestActivity::class.java))
    }
}
