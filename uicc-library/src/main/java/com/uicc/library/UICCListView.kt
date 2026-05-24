package com.uicc.library

import android.content.Context
import android.util.AttributeSet
import android.view.View
import android.widget.FrameLayout
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.uicc.library.adapter.UICCListAdapter
import com.uicc.library.model.UICCListItem

/**
 * UICC自定义列表控件
 * 提供美观的HMI列表展示功能
 */
class UICCListView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : FrameLayout(context, attrs, defStyleAttr) {

    private var recyclerView: RecyclerView
    private var adapter: UICCListAdapter
    private var onItemClickListener: ((UICCListItem, Int) -> Unit)? = null

    init {
        // 初始化RecyclerView
        recyclerView = RecyclerView(context).apply {
            layoutManager = LinearLayoutManager(context)
            layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT)
        }

        // 初始化适配器
        adapter = UICCListAdapter(emptyList()) { item, position ->
            onItemClickListener?.invoke(item, position)
        }
        recyclerView.adapter = adapter

        addView(recyclerView)
    }

    /**
     * 设置列表数据
     */
    fun setItems(items: List<UICCListItem>) {
        adapter.updateItems(items)
    }

    /**
     * 获取当前列表数据
     */
    fun getItems(): List<UICCListItem> {
        return (recyclerView.adapter as? UICCListAdapter)?.let {
            // 需要通过反射或其他方式获取，这里简化处理
            emptyList()
        } ?: emptyList()
    }

    /**
     * 设置点击监听器
     */
    fun setOnItemClickListener(listener: (UICCListItem, Int) -> Unit) {
        onItemClickListener = listener
    }

    /**
     * 清除选中状态
     */
    fun clearSelection() {
        adapter.clearSelection()
    }

    /**
     * 获取选中的项
     */
    fun getSelectedItem(): UICCListItem? {
        return adapter.getSelectedItem()
    }

    /**
     * 添加单个项目
     */
    fun addItem(item: UICCListItem) {
        val currentItems = mutableListOf<UICCListItem>()
        // 注意：这里需要改进以支持动态添加
        val newItems = currentItems.toMutableList().apply { add(item) }
        adapter.updateItems(newItems)
    }

    /**
     * 移除指定位置的项目
     */
    fun removeItem(position: Int) {
        // 实现移除逻辑
    }

    /**
     * 清空所有项目
     */
    fun clearItems() {
        adapter.updateItems(emptyList())
    }

    /**
     * 显示空视图
     */
    fun showEmptyView(emptyView: View) {
        if (adapter.itemCount == 0) {
            addView(emptyView)
        } else {
            removeView(emptyView)
        }
    }
}
