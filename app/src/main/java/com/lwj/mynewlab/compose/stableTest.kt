package com.lwj.mynewlab.compose

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*

/**
 * Compose 稳定性 (Stability) 演示
 * 
 * Compose 编译器会将类标记为 Stable (稳定) 或 Unstable (不稳定)。
 * 1. Stable: 如果参数没变，Composable 可以跳过 (Skip) 重组。
 * 2. Unstable: 只要父组件重组，该 Composable 每次都会强制重组。
 */

// --- 1. 不稳定的类 ---
// 包含 var 属性的普通类通常被视为 Unstable，因为其状态改变无法被 Compose 追踪。
class UnstableUser(var name: String)

// --- 2. 稳定的类 (@Immutable) ---
// 表示对象创建后所有属性都不会改变。
// 编译器通常能自动推断只包含 val 属性的 data class 为稳定，但手动标记可以强制保证。
@Immutable
data class ImmutableUser(val name: String)

// --- 3. 稳定的类 (@Stable) ---
// 表示对象是可变的，但这种改变是“可靠”的（即改变时会通知 Compose，例如使用 MutableState）。
@Stable
class StableUser(initialName: String) {
    var name by mutableStateOf(initialName)
    var name1 = mutableStateOf(initialName);
}

@Composable
fun StabilityDemo() {
    var count by remember { mutableStateOf(0) }
    count.let {  }
    
    // 使用 remember 确保实例在重组间保持一致
    val unstableUser = remember { UnstableUser("Jack") }
    val immutableUser = remember { ImmutableUser("Rose") }

    Column {
        Button(onClick = { count++ }) {
            Text("点击增加计数 (触发父组件重组): $count")
        }

        // 情况 A: 传入不稳定对象
        // 即使 unstableUser 实例没变，只要 StabilityDemo 重组，UnstableComponent 往往也会重组。
        UnstableComponent(unstableUser)

        // 情况 B: 传入稳定对象
        // 只要 immutableUser 没变，当 StabilityDemo 重组时，StableComponent 会被跳过 (Skipped)。
        StableComponent(immutableUser)
    }
}

@Composable
fun UnstableComponent(user: UnstableUser) {
    // 这个组件由于参数不稳定，不具备 "Skippable" 特性
    Text("Unstable User: ${user.name}")
}

@Composable
fun StableComponent(user: ImmutableUser) {
    // 这个组件是 "Skippable" 的，性能更好
    Text("Stable User: ${user.name}")
}

/**
 * 总结：什么时候需要手动标记？
 * 
 * 1. 接口 (Interfaces): 编译器无法知道实现类是否稳定，通常需要标记。
 * 2. 包含集合 (Collections): List, Set, Map 默认被视为不稳定的（因为它们可能是可变的实现）。
 *    如果你的数据类里有 List，建议标记 @Immutable 或使用 kotlinx.collections.immutable。
 * 3. 跨模块的模型: 编译器可能无法推断其他模块类的稳定性。
 */
