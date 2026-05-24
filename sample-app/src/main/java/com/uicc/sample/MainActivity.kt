package com.uicc.sample

import android.graphics.Color
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.uicc.library.UICCListView
import com.uicc.library.model.UICCListItem

/**
 * Sample应用主Activity
 * 演示UICC List HMI控件的使用
 */
class MainActivity : AppCompatActivity() {

    private lateinit var uiccListView: UICCListView
    private lateinit var tvSelectedInfo: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        uiccListView = findViewById(R.id.uiccListView)
        tvSelectedInfo = findViewById(R.id.tvSelectedInfo)

        // 初始化示例数据
        val sampleData = createSampleData()

        // 设置列表数据
        uiccListView.setItems(sampleData)

        // 设置点击监听器
        uiccListView.setOnItemClickListener { item, position ->
            val message = "选中项 ${position + 1}: ${item.title}"
            tvSelectedInfo.text = message
            
            // 显示Toast提示
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * 创建示例数据
     */
    private fun createSampleData(): List<UICCListItem> {
        return listOf(
            UICCListItem(
                id = "1",
                title = "车辆信息",
                subtitle = "查看车辆详细信息",
                iconResId = android.R.drawable.ic_menu_info_details,
                showArrow = true
            ),
            UICCListItem(
                id = "2",
                title = "导航设置",
                subtitle = "配置导航偏好和路线",
                iconResId = android.R.drawable.ic_menu_compass,
                showArrow = true
            ),
            UICCListItem(
                id = "3",
                title = "多媒体",
                subtitle = "音乐、视频和收音机",
                iconResId = android.R.drawable.ic_menu_gallery,
                showArrow = true
            ),
            UICCListItem(
                id = "4",
                title = "电话",
                subtitle = "通讯录和通话记录",
                iconResId = android.R.drawable.ic_menu_call,
                showArrow = true
            ),
            UICCListItem(
                id = "5",
                title = "空调控制",
                subtitle = "温度和风量调节",
                iconResId = android.R.drawable.ic_menu_manage,
                showArrow = true
            ),
            UICCListItem(
                id = "6",
                title = "座椅设置",
                subtitle = "座椅位置和加热功能",
                iconResId = android.R.drawable.ic_menu_edit,
                showArrow = true
            ),
            UICCListItem(
                id = "7",
                title = "驾驶模式",
                subtitle = "运动、舒适、经济模式",
                iconResId = android.R.drawable.ic_menu_preferences,
                showArrow = true
            ),
            UICCListItem(
                id = "8",
                title = "系统设置",
                subtitle = "通用系统配置",
                iconResId = android.R.drawable.ic_menu_set_as,
                showArrow = true
            )
        )
    }
}
