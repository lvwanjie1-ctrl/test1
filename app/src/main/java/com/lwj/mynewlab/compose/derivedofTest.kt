package com.lwj.mynewlab.compose

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * derivedStateOf 的核心作用：
 * 1. 性能优化：当一个状态的变化频率很高，但你只关心某些特定条件下的变化时，
 *    它可以减少重组（Recomposition）次数。
 * 2. 派生状态：基于一个或多个状态计算出一个新的状态。
 */
@Composable
fun DerivedStateOfDemo() {
    val listState = rememberLazyListState()
    
    // --- 场景 1：滚动监听优化 ---
    // listState.firstVisibleItemIndex 的变化频率非常高。
    // 如果直接使用它来决定按钮是否显示，每次滚动都会触发重组。
    // 使用 derivedStateOf，只有当 "index > 0" 这个【结果】发生变化时，才会触发重组。
    val showButton by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        if (showButton) {
            Button(onClick = { /* Scroll to top */ }) {
                Text("回到顶部")
            }
        }

        LazyColumn(state = listState, modifier = Modifier.weight(1f)) {
            items((1..100).toList()) { index ->
                Text(
                    text = "Item $index",
                    modifier = Modifier.padding(16.dp)
                )
            }
        }
    }
}

@Composable
fun FilterDemo() {
    var searchText by remember { mutableStateOf("") }
    val names = remember { listOf("Jack", "Rose", "Tom", "Jerry") }

    // --- 场景 2：计算密集型操作 ---
    // 只有当 searchText 或 names 变化时，filteredNames 才会重新计算。
    // 这避免了在每次重组时都执行 filter 逻辑。
    val filteredNames by remember {
        derivedStateOf {
            names.filter { it.contains(searchText, ignoreCase = true) }
        }
    }

    Column {
        // TextField(value = searchText, onValueChange = { searchText = it })
        Text("搜索结果：${filteredNames.joinToString()}")
    }
}

/**
 * 总结：什么时候用 derivedStateOf？
 * 
 * 当你的状态 A 是基于状态 B 计算出来的，且：
 * 1. 状态 B 变化非常频繁（如滚动、输入）。
 * 2. 但计算结果 A 变化并不频繁。
 */
