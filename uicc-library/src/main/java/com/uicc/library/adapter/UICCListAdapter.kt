package com.uicc.library.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.uicc.library.R
import com.uicc.library.model.UICCListItem

/**
 * UICC列表适配器
 */
class UICCListAdapter(
    private var items: List<UICCListItem>,
    private val onItemClick: ((UICCListItem, Int) -> Unit)? = null
) : RecyclerView.Adapter<UICCListAdapter.ViewHolder>() {

    private var selectedPosition = -1
    private lateinit var context: Context

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val cardView: CardView = view.findViewById(R.id.cardView)
        val ivIcon: ImageView = view.findViewById(R.id.ivIcon)
        val tvTitle: TextView = view.findViewById(R.id.tvTitle)
        val tvSubtitle: TextView = view.findViewById(R.id.tvSubtitle)
        val ivArrow: ImageView = view.findViewById(R.id.ivArrow)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        context = parent.context
        val view = LayoutInflater.from(context).inflate(R.layout.uicc_list_item, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]

        // 设置标题
        holder.tvTitle.text = item.title

        // 设置副标题
        if (item.subtitle.isNullOrEmpty()) {
            holder.tvSubtitle.visibility = View.GONE
        } else {
            holder.tvSubtitle.text = item.subtitle
            holder.tvSubtitle.visibility = View.VISIBLE
        }

        // 设置图标
        if (item.icon != null) {
            holder.ivIcon.setImageDrawable(item.icon)
            holder.ivIcon.visibility = View.VISIBLE
        } else if (item.iconResId != null && item.iconResId != 0) {
            holder.ivIcon.setImageResource(item.iconResId)
            holder.ivIcon.visibility = View.VISIBLE
        } else {
            holder.ivIcon.visibility = View.GONE
        }

        // 设置箭头
        holder.ivArrow.visibility = if (item.showArrow) View.VISIBLE else View.GONE

        // 设置选中状态
        if (position == selectedPosition) {
            holder.cardView.setCardBackgroundColor(
                ContextCompat.getColor(context, R.color.uicc_item_background_selected)
            )
        } else {
            holder.cardView.setCardBackgroundColor(
                ContextCompat.getColor(context, R.color.uicc_item_background)
            )
        }

        // 设置点击事件
        holder.itemView.setOnClickListener {
            val previousPosition = selectedPosition
            selectedPosition = holder.adapterPosition
            notifyItemChanged(previousPosition)
            notifyItemChanged(selectedPosition)
            onItemClick?.invoke(item, holder.adapterPosition)
        }
    }

    override fun getItemCount(): Int = items.size

    /**
     * 更新数据
     */
    fun updateItems(newItems: List<UICCListItem>) {
        items = newItems
        selectedPosition = -1
        notifyDataSetChanged()
    }

    /**
     * 获取选中的项
     */
    fun getSelectedItem(): UICCListItem? {
        return if (selectedPosition >= 0 && selectedPosition < items.size) {
            items[selectedPosition]
        } else null
    }

    /**
     * 清除选中状态
     */
    fun clearSelection() {
        val previousPosition = selectedPosition
        selectedPosition = -1
        if (previousPosition >= 0) {
            notifyItemChanged(previousPosition)
        }
    }
}
