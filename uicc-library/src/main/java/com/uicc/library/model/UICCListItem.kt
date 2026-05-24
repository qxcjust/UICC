package com.uicc.library.model

import android.graphics.drawable.Drawable

/**
 * UICC列表项数据模型
 */
data class UICCListItem(
    val id: String = "",
    val title: String = "",
    val subtitle: String? = null,
    val icon: Drawable? = null,
    val iconResId: Int? = null,
    val showArrow: Boolean = false,
    val tag: Any? = null
)
