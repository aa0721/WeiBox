package com.example.weiboxx.ui.home

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.GridLayoutManager
import android.widget.ImageView
import com.example.weiboxx.R
import com.example.weiboxx.data.model.Post
import com.squareup.picasso.Picasso

class PostAdapter(
    private val onItemAction: (String, String) -> Unit
) : ListAdapter<Post, PostAdapter.PostViewHolder>(PostDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PostViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_post, parent, false)
        return PostViewHolder(view)
    }

    override fun onBindViewHolder(holder: PostViewHolder, position: Int) {
        holder.bind(getItem(position), onItemAction)
    }

    class PostViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvUsername: TextView = itemView.findViewById(R.id.tv_username)
        private val tvTime: TextView = itemView.findViewById(R.id.tv_time)
        private val tvSource: TextView = itemView.findViewById(R.id.tv_source)
        private val tvContent: TextView = itemView.findViewById(R.id.tv_content)
        private val tvLikeCount: TextView = itemView.findViewById(R.id.tv_like_count)
        private val tvCommentCount: TextView = itemView.findViewById(R.id.tv_comment_count)
        private val tvShareCount: TextView = itemView.findViewById(R.id.tv_share_count)
        private val llLike: View = itemView.findViewById(R.id.ll_like)
        private val llShare: View = itemView.findViewById(R.id.ll_share)
        private val rvImages: RecyclerView = itemView.findViewById(R.id.rv_images)

        fun bind(post: Post, onItemAction: (String, String) -> Unit) {
            tvUsername.text = post.username
            tvTime.text = post.timestamp
            tvSource.text = post.source
            tvContent.text = post.content
            tvLikeCount.text = "${post.likes / 1000.0}万"
            tvCommentCount.text = "${post.comments / 1000.0}万"
            tvShareCount.text = "${post.shares / 1000.0}万"

            llLike.setOnClickListener { onItemAction(post.id, "like") }
            llShare.setOnClickListener { onItemAction(post.id, "share") }

            // 图片九宫格
            if (post.imageUrls.isNotEmpty()) {
                rvImages.visibility = View.VISIBLE
                if (rvImages.layoutManager == null) {
                    rvImages.layoutManager = GridLayoutManager(itemView.context, 3)
                }
                val dm = itemView.resources.displayMetrics
                val paddingPx = (16 * dm.density).toInt() * 2 // item 左右 padding 16dp
                val cellSize = ((dm.widthPixels - paddingPx) / 3f).toInt()
                rvImages.adapter = ImageGridAdapter(post.imageUrls, cellSize)
            } else {
                rvImages.visibility = View.GONE
            }
        }
    }

    private class ImageGridAdapter(private val images: List<String>, private val cellSize: Int) : RecyclerView.Adapter<ImageGridAdapter.ImgVH>() {
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ImgVH {
            val iv = ImageView(parent.context)
            iv.layoutParams = ViewGroup.LayoutParams(cellSize, cellSize)
            iv.scaleType = ImageView.ScaleType.CENTER_CROP
            iv.adjustViewBounds = true
            return ImgVH(iv)
        }
        override fun getItemCount(): Int = images.size
        override fun onBindViewHolder(holder: ImgVH, position: Int) {
            val url = images[position]
            Picasso.get().load(url).placeholder(R.drawable.rounded_gray_bg).into(holder.iv)
        }
        class ImgVH(val iv: ImageView) : RecyclerView.ViewHolder(iv)
    }
}

