package com.cashgate.chobi.Zego.liveaudioroom.Adapter

import android.content.Context
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import android.text.SpannableString
import android.text.TextUtils
import android.util.Log
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.cashgate.chobi.CommonFun
import com.cashgate.chobi.R
import com.cashgate.chobi.addon.livestream.external.utils.Constants
import com.cashgate.chobi.addon.livestream.external.utils.StreamConstants
import com.cashgate.chobi.chobi.App
import com.cashgate.chobi.databinding.MlsItemCommentMultihostBinding
import com.cashgate.chobi.databinding.MlsItemLiveGiftMultiguestBinding
import com.cashgate.chobi.databinding.MlsItemUserJoinBinding
import com.cashgate.chobi.databinding.MlsLayoutCohostMessageRequestBinding
import com.cashgate.chobi.helper.LocaleManager
import com.cashgate.chobi.utils.AdminData
import com.cashgate.chobi.utils.AppUtils
import com.cashgate.chobi.utils.Util
import com.makeramen.roundedimageview.RoundedImageView
import com.opensource.svgaplayer.SVGADrawable
import com.opensource.svgaplayer.SVGAImageView
import com.opensource.svgaplayer.SVGAParser
import com.opensource.svgaplayer.SVGAVideoEntity
import java.net.MalformedURLException
import java.net.URL
import kotlin.math.abs

class CommentsAdapter(
    var context: Context,
    var commentList: ArrayList<HashMap<String?, String?>>,
    hostId: String?,
    private val onCommentClickListener: OnCommentClickListener? = null
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    interface OnCommentClickListener {
        fun onUserClicked(userId: String)
    }
    val VIEW_TYPE_JOIN: Int = 0
    val VIEW_TYPE_TEXT: Int = 1
    val VIEW_TYPE_GIFT: Int = 2
    val VIEW_TYPE_COHOST_ACCEPT: Int = 3
    val VIEW_TYPE_COHOST_REJECT: Int = 4
    val VIEW_TYPE_COHOST_SUCCESSFULLY_ACCEPT: Int = 5
    val VIEW_TYPE_WELCOME: Int = 6
    var TAG: String = "CommentsAdapter"
    var hostId: String? = null

    init {
        this.hostId = hostId
    }

    /** 1f = normal; PiP uses a smaller value (e.g. 0.72) to shrink comment text and images. */
    var pipUiScale: Float = 1f
        private set

    fun setPipUiScale(scale: Float) {
        val c = scale.coerceIn(0.45f, 1f)
        if (abs(pipUiScale - c) < 0.001f) return
        pipUiScale = c
        notifyDataSetChanged()
    }

    private fun density(): Float = context.resources.displayMetrics.density

    private fun scaledDpToPx(dp: Float): Int = (dp * density() * pipUiScale).toInt().coerceAtLeast(1)

    private fun setViewDpSize(v: View, wDp: Float, hDp: Float) {
        val lp = v.layoutParams ?: return
        lp.width = scaledDpToPx(wDp)
        lp.height = scaledDpToPx(hDp)
        v.layoutParams = lp
    }

    /** Extra shrink for @username vs message body in PiP only (tune 0.65f–0.85f). */
    private val pipUsernameExtraScale: Float = 0.98f

    private fun pipBodyTextPx(baseTextPx: Float, s: Float): Float =
        if (s >= 0.999f) baseTextPx else baseTextPx * s

    private fun pipUserNameTextPx(baseTextPx: Float, s: Float): Float =
        if (s >= 0.999f) baseTextPx else baseTextPx * s * pipUsernameExtraScale

    /** Join row [txtJoined] (@name) — smaller again in PiP only (tune ~0.65f–0.85f). */
    private val pipJoinTxtJoinedExtraScale: Float = 0.72f

    private fun pipJoinJoinedTextPx(baseTextPx: Float, s: Float): Float =
        if (s >= 0.999f) baseTextPx else pipUserNameTextPx(baseTextPx, s) * pipJoinTxtJoinedExtraScale

    private fun applyPipOnMyViewHolder(holder: MyViewHolder) {
        val s = pipUiScale
        val baseTextPx = context.resources.getDimension(R.dimen.text_small)
        val tenDpPx = 10f * density()

        (holder.itemLay.layoutParams as? ViewGroup.MarginLayoutParams)?.let { mlp ->
            mlp.setMargins(
                scaledDpToPx(12f),
                scaledDpToPx(2f),
                scaledDpToPx(12f),
                scaledDpToPx(2f)
            )
            holder.itemLay.layoutParams = mlp
        }

        val img = holder.img_commenter
        val frame = img.parent as? ViewGroup ?: return
        setViewDpSize(frame, 42f, 42f)
        (frame.parent as? View)?.let { outer -> setViewDpSize(outer, 42f, 42f) }
        setViewDpSize(img, 24f, 24f)
        setViewDpSize(holder.img_lay, 42f, 42f)
        setViewDpSize(holder.levelIV, 15f, 15f)

        holder.txtUserName.setTextSize(TypedValue.COMPLEX_UNIT_PX, pipUserNameTextPx(baseTextPx, s))
        holder.txtMessage.setTextSize(TypedValue.COMPLEX_UNIT_PX, pipBodyTextPx(baseTextPx, s))
        holder.textviewhost.setTextSize(TypedValue.COMPLEX_UNIT_PX, tenDpPx * s)
        holder.textlevel.setTextSize(TypedValue.COMPLEX_UNIT_PX, tenDpPx * s)
    }

    private fun applyPipOnWelcomeViewHolder(holder: WelcomeViewHolder) {
        val s = pipUiScale
        val baseTextPx = context.resources.getDimension(R.dimen.text_small)
        val tenDpPx = 10f * density()

        (holder.itemLay.layoutParams as? ViewGroup.MarginLayoutParams)?.let { mlp ->
            mlp.setMargins(
                scaledDpToPx(12f),
                scaledDpToPx(2f),
                scaledDpToPx(12f),
                scaledDpToPx(2f)
            )
            holder.itemLay.layoutParams = mlp
        }

        val img = holder.img_commenter
        val frame = img.parent as? ViewGroup ?: return
        setViewDpSize(frame, 42f, 42f)
        (frame.parent as? View)?.let { outer -> setViewDpSize(outer, 42f, 42f) }
        setViewDpSize(img, 24f, 24f)
        setViewDpSize(holder.img_lay, 42f, 42f)
        holder.levelIV?.let { setViewDpSize(it, 15f, 15f) }

        holder.txtUserName.setTextSize(TypedValue.COMPLEX_UNIT_PX, pipUserNameTextPx(baseTextPx, s))
        holder.txtMessage.setTextSize(TypedValue.COMPLEX_UNIT_PX, pipBodyTextPx(baseTextPx, s))
        holder.textviewhost.setTextSize(TypedValue.COMPLEX_UNIT_PX, tenDpPx * s)
        holder.textlevel?.setTextSize(TypedValue.COMPLEX_UNIT_PX, tenDpPx * s)
    }

    private fun applyPipOnGiftViewHolder(holder: GiftViewHolder) {
        val s = pipUiScale
        val baseTextPx = context.resources.getDimension(R.dimen.text_small)
        val tenDpPx = 10f * density()

        (holder.giftLay.layoutParams as? ViewGroup.MarginLayoutParams)?.let { mlp ->
            mlp.setMargins(
                scaledDpToPx(12f),
                scaledDpToPx(6f),
                scaledDpToPx(12f),
                scaledDpToPx(6f)
            )
            holder.giftLay.layoutParams = mlp
        }

        val img = holder.img_commenter
        val frame = img.parent as? ViewGroup ?: return
        setViewDpSize(frame, 42f, 42f)
        (frame.parent as? View)?.let { outer -> setViewDpSize(outer, 42f, 42f) }
        setViewDpSize(img, 24f, 24f)
        setViewDpSize(holder.img_lay, 42f, 42f)
        setViewDpSize(holder.giftImage, 24f, 24f)
        setViewDpSize(holder.levelIV, 15f, 15f)

        holder.txtUserName.setTextSize(TypedValue.COMPLEX_UNIT_PX, pipUserNameTextPx(baseTextPx, s))
        holder.txtGiftName.setTextSize(TypedValue.COMPLEX_UNIT_PX, pipBodyTextPx(baseTextPx, s))
        holder.textlevel.setTextSize(TypedValue.COMPLEX_UNIT_PX, tenDpPx * s)
    }

    private fun applyPipOnJoiningViewHolder(holder: JoiningViewHolder) {
        val s = pipUiScale
        val baseTextPx = context.resources.getDimension(R.dimen.text_small)
        val tenDpPx = 10f * density()

        (holder.itemLay.layoutParams as? ViewGroup.MarginLayoutParams)?.let { mlp ->
            mlp.setMargins(scaledDpToPx(12f), 0, scaledDpToPx(12f), 0)
            holder.itemLay.layoutParams = mlp
        }
        holder.itemLay.setPadding(0, 0, 0, scaledDpToPx(10f))

        holder.itemView.findViewById<View>(R.id.joinedHandContainer)?.let { hand ->
            if (s >= 0.999f) {
                setViewDpSize(hand, 42f, 24f)
                if (hand is ViewGroup && hand.childCount > 0) {
                    setViewDpSize(hand.getChildAt(0), 24f, 24f)
                }
            } else {
                setViewDpSize(hand, 26f, 18f)
                if (hand is ViewGroup && hand.childCount > 0) {
                    setViewDpSize(hand.getChildAt(0), 14f, 14f)
                }
            }
        }

        // Let "Joined" take remaining width after @name (match_parent beside long name hides the label in PiP).
        // Weight is ignored unless this row is match_parent wide (XML uses wrap_content).
        (holder.txtJoined.parent as? LinearLayout)?.let { nameRow ->
            nameRow.layoutParams = nameRow.layoutParams.also { lp ->
                lp.width = if (s < 0.999f) ViewGroup.LayoutParams.MATCH_PARENT else ViewGroup.LayoutParams.WRAP_CONTENT
            }
        }
        (holder.txt_joined_text.layoutParams as? LinearLayout.LayoutParams)?.let { jLp ->
            if (s < 0.999f) {
                jLp.width = 0
                jLp.weight = 1f
                jLp.marginStart = (3f * density() * s).toInt().coerceAtLeast(2)
            } else {
                jLp.width = ViewGroup.LayoutParams.MATCH_PARENT
                jLp.weight = 0f
                jLp.marginStart = (8f * density()).toInt()
            }
            holder.txt_joined_text.layoutParams = jLp
        }
        (holder.txtJoined.layoutParams as? LinearLayout.LayoutParams)?.let { nLp ->
            nLp.width = ViewGroup.LayoutParams.WRAP_CONTENT
            nLp.weight = 0f
            holder.txtJoined.layoutParams = nLp
        }

        holder.txtJoined.setTextSize(TypedValue.COMPLEX_UNIT_PX, pipJoinJoinedTextPx(baseTextPx, s))
        holder.txt_joined_text.setTextSize(TypedValue.COMPLEX_UNIT_PX, pipUserNameTextPx(baseTextPx, s))
        holder.txtJoined.maxLines = 1
        holder.txt_joined_text.maxLines = 1
        holder.txtJoined.ellipsize = TextUtils.TruncateAt.END
        holder.txt_joined_text.ellipsize = TextUtils.TruncateAt.END

        holder.textlevel.setTextSize(TypedValue.COMPLEX_UNIT_PX, tenDpPx * s)
        setViewDpSize(holder.levelIV, 15f, 15f)
    }

    override fun getItemCount(): Int {
        return commentList.size
    }

    override fun getItemViewType(position: Int): Int {
        if (commentList.get(position) != null) {
            val type = "" + commentList.get(position).get(Constants.TAG_TYPE)
            when (type) {
                Constants.TAG_TEXT -> return VIEW_TYPE_TEXT
                StreamConstants.TAG_STREAM_JOINED -> return VIEW_TYPE_JOIN
                Constants.TAG_GIFT -> return VIEW_TYPE_GIFT
                Constants.TAG_HAND_RAISE -> return VIEW_TYPE_COHOST_ACCEPT
                Constants.TAG_HAND_RAISE_REJECT -> return VIEW_TYPE_COHOST_REJECT
                Constants.TAG_HAND_RAISE_ACCEPT -> return VIEW_TYPE_COHOST_SUCCESSFULLY_ACCEPT
                "welcome" -> return VIEW_TYPE_WELCOME
            }
        }
        return VIEW_TYPE_TEXT
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)

        return when (viewType) {
            VIEW_TYPE_JOIN -> {
                val itemView = inflater.inflate(R.layout.mls_item_user_join, parent, false)
                JoiningViewHolder(itemView, MlsItemUserJoinBinding.bind(itemView))
            }
            VIEW_TYPE_TEXT -> {
                val view = inflater.inflate(R.layout.mls_item_comment_multihost, parent, false)
                MyViewHolder(view, MlsItemCommentMultihostBinding.bind(view))
            }
            VIEW_TYPE_GIFT -> {
                val view = inflater.inflate(R.layout.mls_item_live_gift_multiguest, parent, false)
                GiftViewHolder(view, MlsItemLiveGiftMultiguestBinding.bind(view))
            }
            VIEW_TYPE_COHOST_ACCEPT -> {
                val view = inflater.inflate(R.layout.mls_layout_cohost_message_request, parent, false)
                CohostRequestViewHolder(view, MlsLayoutCohostMessageRequestBinding.bind(view))
            }
            VIEW_TYPE_COHOST_REJECT -> {
                val view = inflater.inflate(R.layout.mls_layout_cohost_message_request, parent, false)
                CohostRequestRejectViewHolder(view, MlsLayoutCohostMessageRequestBinding.bind(view))
            }
            VIEW_TYPE_COHOST_SUCCESSFULLY_ACCEPT -> {
                val view = inflater.inflate(R.layout.mls_layout_cohost_message_request, parent, false)
                CohostRequestAcceptSuccViewHolder(view, MlsLayoutCohostMessageRequestBinding.bind(view))
            }
            VIEW_TYPE_WELCOME -> {
                val view = inflater.inflate(R.layout.mls_item_comment_multihost, parent, false)
                WelcomeViewHolder(view, MlsItemCommentMultihostBinding.bind(view))
            }
            else -> throw IllegalArgumentException("Unknown viewType: $viewType")
        }
    }


    override fun onBindViewHolder(viewHolder: RecyclerView.ViewHolder, position: Int) {
        if (viewHolder is MyViewHolder) {
            val holder = viewHolder
            val map = commentList.get(position)
            holder.setIsRecyclable(false)
            applyPipOnMyViewHolder(holder)

            if (map.get(Constants.TAG_USER_ID) == hostId) {
                holder.textviewhost.setVisibility(View.VISIBLE)
            } else {
                holder.textviewhost.setVisibility(View.GONE)
            }

            if (map.get("user_level") != null && map.containsKey("user_level") && map.get("user_level") !== "") {
                holder.levelLay.setVisibility(View.VISIBLE)
                holder.textlevel.setText("Lv." + map.get("user_level"))
                val number = map.get("user_level")!!.toInt()
                val ficty_plus = map.get("text_color")
                Log.d(TAG, "onBindViewHolder_ficty_plus: " + ficty_plus)

                if(map.get("crown_url")?.isEmpty() == true) {
                    if (number >= 60) {
                        /* Paint paint = holder.txtMessage.getPaint();
                        float width = paint.measureText(holder.txtMessage.getText().toString());
                        Shader textShader = new LinearGradient(0f, 0f, width, holder.txtMessage.getTextSize(),
                                new int[]{
                                        Color.parseColor("#D29F2C"),
                                        Color.parseColor("#EBD355"),

                                }, null, Shader.TileMode.REPEAT);
                        holder.txtMessage.getPaint().setShader(textShader);
                        holder.txtUserName.getPaint().setShader(textShader);*/
                        val textColor = map.get("text_color") // "0" to "5" or empty
                        Log.e(TAG, "textcolor : " + textColor)
                        val paint: Paint = holder.txtMessage.getPaint()
                        val width = paint.measureText(holder.txtMessage.getText().toString())
                        val colors = CommonFun.getTextColorGradient(textColor)

                        val textShader: Shader = LinearGradient(
                            0f, 0f, width, holder.txtMessage.getTextSize(),
                            colors, null, Shader.TileMode.REPEAT
                        )

                        holder.txtMessage.getPaint().setShader(textShader)
                        holder.txtMessage.invalidate()

                        holder.txtUserName.getPaint().setShader(textShader)
                        holder.txtUserName.invalidate()

                        val margin =
                            context.getResources().getDimension(R.dimen.overlap_img).toInt()
                        holder.img_lay.setVisibility(View.VISIBLE)
                        holder.img_lay.setBackground(
                            context.getResources().getDrawable(R.drawable.level_60)
                        )
                        //                        holder.img_commenter.setPadding(margin, margin, margin, margin);
                    } else if (number >= 40) {
                        val textColorL40 = map.get("text_color")
                        val paint: Paint = holder.txtMessage.getPaint()
                        val width = paint.measureText(holder.txtMessage.getText().toString())
                        val colorsL40 = CommonFun.getTextColorGradient(textColorL40)
                        val textShader: Shader = LinearGradient(
                            0f, 0f, width, holder.txtMessage.getTextSize(),
                            colorsL40, null, Shader.TileMode.REPEAT
                        )
                        holder.txtMessage.getPaint().setShader(textShader)
                        holder.txtUserName.getPaint().setShader(textShader)

                        val margin =
                            context.getResources().getDimension(R.dimen.overlap_img).toInt()
                        holder.img_lay.setVisibility(View.VISIBLE)
                        holder.img_lay.setBackground(
                            context.getResources().getDrawable(R.drawable.level_40)
                        )
                        //                        holder.img_commenter.setPadding(margin, margin, margin, margin);
                    }
                }

                if (map.get("user_level").equals("-1", ignoreCase = true)) {
                    holder.levelLay.setVisibility(View.GONE)
                } else {
                    holder.levelLay.setVisibility(View.VISIBLE)
                    Glide.with(context)
                        .load(
                            Util.calculateTier(
                                context,
                                map.get("user_level")!!.toInt(),
                                map.get("last_gifted_date"),
                                false
                            )
                        )
                        .into(holder.levelIV)
                }
            } else {
                holder.levelLay.setVisibility(View.GONE)
            }

            val textColorMain = map.get("text_color")
            if (!textColorMain.isNullOrEmpty()) {
                val paint: Paint = holder.txtMessage.getPaint()
                val width = paint.measureText(holder.txtMessage.getText().toString())
                val colors = CommonFun.getTextColorGradient(textColorMain)
                val textShader: Shader = LinearGradient(
                    0f, 0f, width, holder.txtMessage.getTextSize(),
                    colors, null, Shader.TileMode.REPEAT
                )
                holder.txtMessage.getPaint().setShader(textShader)
                holder.txtUserName.getPaint().setShader(textShader)
            }

            holder.txtMessage.setText(map.get(Constants.TAG_MESSAGE))
            holder.txtUserName.setText("@" + map.get(Constants.TAG_USER_NAME))
            holder.itemLay.setVisibility(View.VISIBLE)

            if (map.containsKey("verified_user") && map.get("verified_user")
                    .equals("1", ignoreCase = true)
            ) {
                holder.txtUserName.setCompoundDrawablesWithIntrinsicBounds(
                    0,
                    0,
                    R.drawable.ic_verified,
                    0
                )
            } else {
                holder.txtUserName.setCompoundDrawablesWithIntrinsicBounds(0, 0, 0, 0)
            }

            holder.txtUserName.setOnClickListener(object : View.OnClickListener {
                override fun onClick(view: View) {
                    App.preventMultipleClick(view)
                    onCommentClickListener?.onUserClicked(
                        map.get(Constants.TAG_USER_ID) ?: ""
                    )
                }
            })

            holder.img_commenter.setOnClickListener(object : View.OnClickListener {
                override fun onClick(view: View) {
                    App.preventMultipleClick(view)
                    onCommentClickListener?.onUserClicked(
                        map.get(Constants.TAG_USER_ID) ?: ""
                    )
                }
            })
            Glide.with(context)
                .load(map.get(Constants.TAG_USER_IMAGE))
                .placeholder(R.mipmap.ic_launcher)
                .error(R.mipmap.ic_launcher)
                .into(holder.img_commenter)

            playGiftAnimation(map.get("crown_url"),holder.sVGAImageView,holder.itemView.context)
        }
        else if (viewHolder is JoiningViewHolder) {
            val joinViewHolder = viewHolder
            val map = commentList.get(position)
            joinViewHolder.setIsRecyclable(false)
            applyPipOnJoiningViewHolder(joinViewHolder)
            if (LocaleManager.isRTL()) {
                joinViewHolder.txt_joined_text.setText("انضم")
            } else {
                joinViewHolder.txt_joined_text.setText("Joined")
            }
            if (map.get("user_level") != null && map.get("user_level") !== "") {
                val number = map.get("user_level")!!.toInt()
                if (number >= 60) {
                    val textColor = map.get("text_color") // "0" to "5" or empty
                    Log.e(TAG, "textcolor : " + textColor)

                    val paint: Paint = joinViewHolder.txt_joined_text.getPaint()
                    val width =
                        paint.measureText(joinViewHolder.txt_joined_text.getText().toString())

                    val colors = CommonFun.getTextColorGradient(textColor)

                    val textShader: Shader = LinearGradient(
                        0f, 0f, width, joinViewHolder.txt_joined_text.getTextSize(),
                        colors, null, Shader.TileMode.REPEAT
                    )
                    joinViewHolder.txt_joined_text.getPaint().setShader(textShader)
                    joinViewHolder.txt_joined_text.invalidate()

                    joinViewHolder.txtJoined.getPaint().setShader(textShader)
                    joinViewHolder.txtJoined.invalidate()
                } else if (number >= 40) {
                    val textColorJoin = map.get("text_color")
                    val paint: Paint = joinViewHolder.txt_joined_text.getPaint()
                    val width =
                        paint.measureText(joinViewHolder.txt_joined_text.getText().toString())
                    val colorsJoin = CommonFun.getTextColorGradient(textColorJoin)
                    val textShader: Shader = LinearGradient(
                        0f, 0f, width, joinViewHolder.txt_joined_text.getTextSize(),
                        colorsJoin, null, Shader.TileMode.REPEAT
                    )
                    joinViewHolder.txt_joined_text.getPaint().setShader(textShader)
                    joinViewHolder.txtJoined.getPaint().setShader(textShader)

                    /*  int margin = (int) getResources().getDimension(R.dimen.overlap_img);
                        //   joinViewHolder.img_lay.setVisibility(VISIBLE);
                        joinViewHolder.img_lay.setBackground(getResources().getDrawable(R.drawable.level_40));
                        joinViewHolder.img_viewer.setPadding(margin, margin, margin, margin);*/
                }
            }

            val textColorJoin = map.get("text_color")
            if (!textColorJoin.isNullOrEmpty()) {
                val paint: Paint = joinViewHolder.txt_joined_text.getPaint()
                val width =
                    paint.measureText(joinViewHolder.txt_joined_text.getText().toString())
                val colors = CommonFun.getTextColorGradient(textColorJoin)
                val textShader: Shader = LinearGradient(
                    0f, 0f, width, joinViewHolder.txt_joined_text.getTextSize(),
                    colors, null, Shader.TileMode.REPEAT
                )
                joinViewHolder.txt_joined_text.getPaint().setShader(textShader)
                joinViewHolder.txtJoined.getPaint().setShader(textShader)
            }

            if (map.get("user_level") != null && map.containsKey("user_level") && map.get("user_level") !== "") {
                joinViewHolder.levelLay.setVisibility(View.VISIBLE)
                joinViewHolder.textlevel.setText("Lv." + map.get("user_level"))

                if (map.get("user_level").equals("-1", ignoreCase = true)) {
                    joinViewHolder.levelLay.setVisibility(View.GONE)
                } else {
                    joinViewHolder.levelLay.setVisibility(View.VISIBLE)
                    Glide.with(context)
                        .load(
                            Util.calculateTier(
                                context,
                                map.get("user_level")!!.toInt(),
                                map.get("last_gifted_date"),
                                false
                            )
                        )
                        .into(joinViewHolder.levelIV)
                }
            } else {
                joinViewHolder.levelLay.setVisibility(View.GONE)
            }

            joinViewHolder.txtJoined.setText("@" + map.get(Constants.TAG_USER_NAME))
            joinViewHolder.itemLay.setVisibility(View.VISIBLE)

            if (map.containsKey("verified_user") && map.get("verified_user") == "1") {
                joinViewHolder.txtJoined.setCompoundDrawablesWithIntrinsicBounds(
                    0,
                    0,
                    R.drawable.ic_verified,
                    0
                )
            } else {
                joinViewHolder.txtJoined.setCompoundDrawablesWithIntrinsicBounds(0, 0, 0, 0)
            }

            joinViewHolder.txtJoined.setOnClickListener(object : View.OnClickListener {
                override fun onClick(view: View) {
                    App.preventMultipleClick(view)
                    onCommentClickListener?.onUserClicked(
                        map.get(Constants.TAG_USER_ID) ?: ""
                    )
                }
            })
        }
        else if (viewHolder is GiftViewHolder) {
            val holder = viewHolder
            val map = commentList.get(position)
            val ficty_plus = map.get("text_color")
            Log.d(TAG, "onBindViewHolder_ficty_plus: " + ficty_plus)
            holder.setIsRecyclable(false)
            Glide.with(context)
                .load(AdminData.mediaURL + map.get(Constants.TAG_GIFT_ICON))
                .error(R.drawable.gift)
                .placeholder(R.drawable.gift)
                .into(holder.giftImage)

            if (com.cashgate.chobi.addon.livestream.external.helper.LocaleManager.isRTL()) {
                holder.giftImage.setTranslationX(AppUtils.dpToPx(context, 5).toFloat())
            } else {
                holder.giftImage.setTranslationX(AppUtils.dpToPx(context, -5).toFloat())
            }


            Glide.with(context)
                .load(map.get(Constants.TAG_USER_IMAGE))
                .placeholder(R.mipmap.ic_launcher)
                .error(R.mipmap.ic_launcher)
                .into(holder.img_commenter)
            val userName = "@" + map.get(Constants.TAG_USER_NAME) + " "
            val giftTitle = "\"" + map.get(Constants.TAG_GIFT_TITLE) + "\""
            var content = ""
            val count: String = map.get("gift_count")!!
            val word2 = SpannableString(map.get("selected_user_name"))
            if (LocaleManager.isRTL()) {
                if (count == "1") {
                    content = " أرسل أ " + giftTitle + " هدية ل " + map.get("selected_user_name")
                } else {
                    content =
                        " أرسل أ " + count + " x " + giftTitle + " هدية ل " + map.get("selected_user_name")
                }
            } else {
                content =
                    "" + context.getString(R.string.text_sent) + " " + count + " x " + giftTitle + " " + context.getString(
                        R.string.text_gift_to
                    ) + " " + map.get("selected_user_name")
            }
            var textShader: Shader? = null
            val number = map.get("user_level")!!.toInt()
            Log.e(TAG, "TESTGIFT : " + number + "hi")

            Log.e(TAG, "onBindViewHolder: "+ map.get("crown_url"))
            playGiftAnimation(map.get("crown_url"),holder.sVGAImageView,holder.itemView.context)

            if(map.get("crown_url")?.isEmpty() == true) {
                if (number >= 60) {
                    /*Log.e(TAG, "TESTGIFT : " + number + "hi 60");
                    Paint paint = holder.txtUserName.getPaint();
                    float width = paint.measureText(holder.txtUserName.getText().toString());
                    textShader = new LinearGradient(0f, 0f, width, holder.txtUserName.getTextSize(),
                            new int[]{
                                    Color.parseColor("#D29F2C"),
                                    Color.parseColor("#EBD355"),

                            }, null, Shader.TileMode.REPEAT);
                    holder.txtUserName.getPaint().setShader(textShader);
                    holder.txtGiftName.getPaint().setShader(textShader);*/

                    val textColor = map.get("text_color") // "0" to "5" or empty

                    val paint: Paint = holder.txtUserName.getPaint()
                    val width = paint.measureText(holder.txtUserName.getText().toString())

                    val colors = CommonFun.getTextColorGradient(textColor)

                    textShader = LinearGradient(
                        0f, 0f, width, holder.txtUserName.getTextSize(),
                        colors, null, Shader.TileMode.REPEAT
                    )

                    holder.txtGiftName.getPaint().setShader(textShader)
                    holder.txtGiftName.invalidate()

                    holder.txtUserName.getPaint().setShader(textShader)
                    holder.txtUserName.invalidate()


                    val margin = context.getResources().getDimension(R.dimen.overlap_img).toInt()
                    //   holder.img_lay.setVisibility(VISIBLE);
                    holder.img_lay.setBackground(
                        context.getResources().getDrawable(R.drawable.level_60)
                    )
                    holder.img_commenter.setPadding(margin, margin, margin, margin)
                } else if (number >= 40) {
                    Log.e(TAG, "TESTGIFT : " + number + "hi 40")
                    val textColorL40 = map.get("text_color")
                    val paint: Paint = holder.txtUserName.getPaint()
                    val width = paint.measureText(holder.txtUserName.getText().toString())
                    val colorsL40 = CommonFun.getTextColorGradient(textColorL40)
                    textShader = LinearGradient(
                        0f, 0f, width, holder.txtUserName.getTextSize(),
                        colorsL40, null, Shader.TileMode.REPEAT
                    )
                    holder.txtUserName.getPaint().setShader(textShader)
                    holder.txtGiftName.getPaint().setShader(textShader)

                    val margin = context.getResources().getDimension(R.dimen.overlap_img).toInt()
                    //   holder.img_lay.setVisibility(VISIBLE);
                    holder.img_lay.setBackground(
                        context.getResources().getDrawable(R.drawable.level_40)
                    )
                    holder.img_commenter.setPadding(margin, margin, margin, margin)
                }
            }

            val textColorGift = map.get("text_color")
            if (!textColorGift.isNullOrEmpty()) {
                val paint: Paint = holder.txtUserName.getPaint()
                val width = paint.measureText(holder.txtUserName.getText().toString())
                val colors = CommonFun.getTextColorGradient(textColorGift)
                textShader = LinearGradient(
                    0f, 0f, width, holder.txtUserName.getTextSize(),
                    colors, null, Shader.TileMode.REPEAT
                )
                holder.txtGiftName.getPaint().setShader(textShader)
                holder.txtUserName.getPaint().setShader(textShader)
            }

            holder.txtUserName.setText(userName)
            holder.txtGiftName.setText(content)
            holder.giftLay.setVisibility(View.VISIBLE)
            if (map.get("user_level") != null && map.containsKey("user_level") && map.get("user_level") !== "") {
                holder.levelLay.setVisibility(View.VISIBLE)
                holder.textlevel.setText("Lv." + map.get("user_level"))

                if (map.get("user_level").equals("-1", ignoreCase = true)) {
                    holder.levelLay.setVisibility(View.GONE)
                } else {
                    holder.levelLay.setVisibility(View.VISIBLE)
                    Glide.with(context)
                        .load(
                            Util.calculateTier(
                                context,
                                map.get("user_level")!!.toInt(),
                                map.get("last_gifted_date"),
                                false
                            )
                        )
                        .into(holder.levelIV)
                }
            } else {
                holder.levelLay.setVisibility(View.GONE)
            }
            if (map.containsKey("verified_user") && map.get("verified_user") == "1") {
                holder.txtUserName.setCompoundDrawablesWithIntrinsicBounds(
                    0,
                    0,
                    R.drawable.ic_verified,
                    0
                )
            } else {
                holder.txtUserName.setCompoundDrawablesWithIntrinsicBounds(0, 0, 0, 0)
            }
            holder.img_commenter.setOnClickListener(object : View.OnClickListener {
                override fun onClick(v: View) {
                    App.preventMultipleClick(v)
                    onCommentClickListener?.onUserClicked(
                        map.get(Constants.TAG_USER_ID) ?: ""
                    )
                }
            })

            holder.txtUserName.setOnClickListener(object : View.OnClickListener {
                override fun onClick(v: View) {
                    App.preventMultipleClick(v)
                    onCommentClickListener?.onUserClicked(
                        map.get(Constants.TAG_USER_ID) ?: ""
                    )
                }
            })

            holder.txtGiftName.setOnClickListener(object : View.OnClickListener {
                override fun onClick(v: View) {
                    App.preventMultipleClick(v)
                    onCommentClickListener?.onUserClicked(
                        map.get(Constants.TAG_GIFT_TO) ?: ""
                    )
                }
            })
            applyPipOnGiftViewHolder(holder)
        }
        else if (viewHolder is CohostRequestViewHolder) {
            //if user_type - host (host send a request)

            val cohostViewHolder = viewHolder
            val map = commentList.get(position)

            if (LocaleManager.isRTL()) {
                cohostViewHolder.txt_content.setText(
                    " أرسل طلبًا لتكون في " + (if (map.get("user_type")
                            .equals("host", ignoreCase = true)
                    ) "publisherName" else map.get(
                        Constants.TAG_USER_NAME
                    )) + " فيديو مباشر "
                )
                cohostViewHolder.txt_request_to_join.setText("طلب الانضمام")
            } else {
                cohostViewHolder.txt_content.setText( /*" " + getString(R.string.text_send_request) +*/
                    if (map.get("user_type")
                            .equals("host", ignoreCase = true)
                    ) "publisherName" else map.get(
                        Constants.TAG_USER_NAME
                    ) + " " + context.getString(R.string.text_live_video)
                )
            }
            cohostViewHolder.itemLay.setVisibility(View.VISIBLE)
            if (map.get("user_type").equals("host", ignoreCase = true)) {
                cohostViewHolder.txtUserName.setText("publisherName" + "")
            } else {
                cohostViewHolder.txtUserName.setText(map.get(Constants.TAG_USER_NAME))
            }


            cohostViewHolder.txt_content.setOnClickListener(object : View.OnClickListener {
                override fun onClick(view: View) {
                    App.preventMultipleClick(view)
                    onCommentClickListener?.onUserClicked(
                        map.get(Constants.TAG_USER_ID) ?: ""
                    )
                }
            })

            Glide.with(context)
                .load(map.get(Constants.TAG_USER_IMAGE))
                .placeholder(R.mipmap.ic_launcher)
                .error(R.mipmap.ic_launcher)
                .into(cohostViewHolder.likedImage)

            var textShader: Shader? = null
            val number = map.get("user_level")!!.toInt()
            if (number >= 60) {
                val textColor60 = map.get("text_color")
                val colors60 = CommonFun.getTextColorGradient(textColor60)
                val paint: Paint = cohostViewHolder.txtUserName.getPaint()
                val width = paint.measureText(cohostViewHolder.txtUserName.getText().toString())
                textShader = LinearGradient(
                    0f, 0f, width, cohostViewHolder.txtUserName.getTextSize(),
                    colors60, null, Shader.TileMode.REPEAT
                )
                cohostViewHolder.txtUserName.getPaint().setShader(textShader)

                val margin = context.getResources().getDimension(R.dimen.overlap_img).toInt()
                //   holder.img_lay.setVisibility(VISIBLE);
                cohostViewHolder.imgLay.setBackground(
                    context.getResources().getDrawable(R.drawable.level_60)
                )
                cohostViewHolder.likedImage.setPadding(margin, margin, margin, margin)
            } else if (number >= 40) {
                val textColor40 = map.get("text_color")
                val colors40 = CommonFun.getTextColorGradient(textColor40)
                val paint: Paint = cohostViewHolder.txtUserName.getPaint()
                val width = paint.measureText(cohostViewHolder.txtUserName.getText().toString())
                textShader = LinearGradient(
                    0f, 0f, width, cohostViewHolder.txtUserName.getTextSize(),
                    colors40, null, Shader.TileMode.REPEAT
                )
                cohostViewHolder.txtUserName.getPaint().setShader(textShader)

                val margin = context.getResources().getDimension(R.dimen.overlap_img).toInt()
                //   holder.img_lay.setVisibility(VISIBLE);
                cohostViewHolder.imgLay.setBackground(
                    context.getResources().getDrawable(R.drawable.level_40)
                )
                cohostViewHolder.likedImage.setPadding(margin, margin, margin, margin)
            }
        }
        else if (viewHolder is CohostRequestRejectViewHolder) {
            val cohostViewHolder = viewHolder
            val map = commentList.get(position)
            cohostViewHolder.txt_request_to_join.setVisibility(View.GONE)
            cohostViewHolder.img_lay.setVisibility(View.GONE)
            if (LocaleManager.isRTL()) {
                cohostViewHolder.txt_content.setText( /*map.get(Constants.TAG_USER_NAME)*/map.get("user_name") + " رفض طلبك ")
            } else {
                cohostViewHolder.txt_content.setText( /*map.get(Constants.TAG_USER_NAME) */map.get("user_name") + " " + context.getString(
                    R.string.text_rejected_your_request
                )
                )
            }
            cohostViewHolder.txtUserName.setText(map.get(Constants.TAG_USER_NAME))
            cohostViewHolder.itemLay.setVisibility(View.VISIBLE)

            cohostViewHolder.txt_content.setOnClickListener(object : View.OnClickListener {
                override fun onClick(view: View) {
                    App.preventMultipleClick(view)
                    // getProfile(hostId, "profile");
                }
            })

            Glide.with(context)
                .load(map.get(Constants.TAG_USER_IMAGE))
                .placeholder(R.mipmap.ic_launcher)
                .error(R.mipmap.ic_launcher)
                .into(cohostViewHolder.likedImage)

            var textShader: Shader? = null
            val number = map.get("user_level")!!.toInt()
            if (number >= 60) {
                val textColor60 = map.get("text_color")
                val colors60 = CommonFun.getTextColorGradient(textColor60)
                val paint: Paint = cohostViewHolder.txtUserName.getPaint()
                val width = paint.measureText(cohostViewHolder.txtUserName.getText().toString())
                textShader = LinearGradient(
                    0f, 0f, width, cohostViewHolder.txtUserName.getTextSize(),
                    colors60, null, Shader.TileMode.REPEAT
                )
                cohostViewHolder.txtUserName.getPaint().setShader(textShader)

                val margin = context.getResources().getDimension(R.dimen.overlap_img).toInt()
                //   holder.img_lay.setVisibility(VISIBLE);
                cohostViewHolder.img_lay.setBackground(
                    context.getResources().getDrawable(R.drawable.level_60)
                )
                cohostViewHolder.likedImage.setPadding(margin, margin, margin, margin)
            } else if (number >= 40) {
                val textColor40 = map.get("text_color")
                val colors40 = CommonFun.getTextColorGradient(textColor40)
                val paint: Paint = cohostViewHolder.txtUserName.getPaint()
                val width = paint.measureText(cohostViewHolder.txtUserName.getText().toString())
                textShader = LinearGradient(
                    0f, 0f, width, cohostViewHolder.txtUserName.getTextSize(),
                    colors40, null, Shader.TileMode.REPEAT
                )
                cohostViewHolder.txtUserName.getPaint().setShader(textShader)

                val margin = context.getResources().getDimension(R.dimen.overlap_img).toInt()
                //   holder.img_lay.setVisibility(VISIBLE);
                cohostViewHolder.img_lay.setBackground(
                    context.getResources().getDrawable(R.drawable.level_40)
                )
                cohostViewHolder.likedImage.setPadding(margin, margin, margin, margin)
            }
        }
        else if (viewHolder is CohostRequestAcceptSuccViewHolder) {
            val cohostViewHolder = viewHolder
            val map = commentList.get(position)
            cohostViewHolder.txt_request_to_join.setVisibility(View.GONE)
            cohostViewHolder.txtUserName.setText(map.get(Constants.TAG_USER_NAME))
            cohostViewHolder.img_lay.setVisibility(View.GONE)
            cohostViewHolder.itemLay.setVisibility(View.VISIBLE)
            if (com.cashgate.chobi.addon.livestream.external.helper.LocaleManager.isRTL()) {
                cohostViewHolder.txt_content.setText( /*map.get(Constants.TAG_USER_NAME)*/ /*publisherName*/
                    map.get("user_name") + " قبل طلبك "
                )
            } else {
                cohostViewHolder.txt_content.setText( /*map.get(Constants.TAG_USER_NAME)*/ /*publisherName*/
                    map.get("user_name") + " " + context.getString(
                        R.string.text_accepted_your_request
                    )
                )
            }
            cohostViewHolder.txt_content.setOnClickListener(object : View.OnClickListener {
                override fun onClick(view: View) {
                    App.preventMultipleClick(view)

                    // getProfile(hostId, "profile");
                }
            })
            Glide.with(context)
                .load(map.get(Constants.TAG_USER_IMAGE))
                .placeholder(R.mipmap.ic_launcher)
                .error(R.mipmap.ic_launcher)
                .into(cohostViewHolder.likedImage)

            var textShader: Shader? = null
            val number = map.get("user_level")!!.toInt()
            if (number >= 60) {
                val textColor60 = map.get("text_color")
                val colors60 = CommonFun.getTextColorGradient(textColor60)
                val paint: Paint = cohostViewHolder.txtUserName.getPaint()
                val width = paint.measureText(cohostViewHolder.txtUserName.getText().toString())
                textShader = LinearGradient(
                    0f, 0f, width, cohostViewHolder.txtUserName.getTextSize(),
                    colors60, null, Shader.TileMode.REPEAT
                )
                cohostViewHolder.txtUserName.getPaint().setShader(textShader)

                val margin = context.getResources().getDimension(R.dimen.overlap_img).toInt()
                //   holder.img_lay.setVisibility(VISIBLE);
                cohostViewHolder.img_lay.setBackground(
                    context.getResources().getDrawable(R.drawable.level_60)
                )
                cohostViewHolder.likedImage.setPadding(margin, margin, margin, margin)
            } else if (number >= 40) {
                val textColor40 = map.get("text_color")
                val colors40 = CommonFun.getTextColorGradient(textColor40)
                val paint: Paint = cohostViewHolder.txtUserName.getPaint()
                val width = paint.measureText(cohostViewHolder.txtUserName.getText().toString())
                textShader = LinearGradient(
                    0f, 0f, width, cohostViewHolder.txtUserName.getTextSize(),
                    colors40, null, Shader.TileMode.REPEAT
                )
                cohostViewHolder.txtUserName.getPaint().setShader(textShader)

                val margin = context.getResources().getDimension(R.dimen.overlap_img).toInt()
                //   holder.img_lay.setVisibility(VISIBLE);
                cohostViewHolder.img_lay.setBackground(
                    context.getResources().getDrawable(R.drawable.level_40)
                )
                cohostViewHolder.likedImage.setPadding(margin, margin, margin, margin)
            }
        }
        else if (viewHolder is WelcomeViewHolder) {
            val holder = viewHolder
            val map = commentList.get(position)

            holder.textviewhost.setVisibility(View.GONE)
            holder.levelLay.setVisibility(View.GONE)
            holder.txtMessage.setText(map.get(Constants.TAG_MESSAGE) + "\n")
            holder.txtUserName.setText("@" + map.get(Constants.TAG_USER_NAME))
            holder.itemLay.setVisibility(View.VISIBLE)
            holder.txtUserName.setCompoundDrawablesWithIntrinsicBounds(0, 0, 0, 0)
            Glide.with(context)
                .load(R.mipmap.ic_launcher)
                .placeholder(R.mipmap.ic_launcher)
                .error(R.mipmap.ic_launcher)
                .into(holder.img_commenter)
            applyPipOnWelcomeViewHolder(holder)
        }
    }

    inner class JoiningViewHolder(view: View, bind: MlsItemUserJoinBinding) :
        RecyclerView.ViewHolder(view) {
        var txtJoined: TextView
        var itemLay: LinearLayout
        var levelLay: LinearLayout
        var levelIV: ImageView
        var txt_joined_text: TextView
        var textlevel: TextView


        //            RoundedImageView img_viewer;
        //            RelativeLayout img_lay;
        init {
            txtJoined = view.findViewById<TextView>(R.id.txtJoined)
            itemLay = view.findViewById<LinearLayout>(R.id.itemLay)
            txt_joined_text = view.findViewById<TextView>(R.id.txt_joined_text)
            //                img_viewer = view.findViewById(R.id.img_viewer);
            levelLay = view.findViewById<LinearLayout>(R.id.levelLay)
            textlevel = view.findViewById<TextView>(R.id.textLevel)
            levelIV = view.findViewById<ImageView>(R.id.levelIV)

            //                img_lay = view.findViewById(R.id.img_lay);
        }
    }

    inner class MyViewHolder(view: View, bind: MlsItemCommentMultihostBinding) :
        RecyclerView.ViewHolder(view) {
        var txtUserName: TextView

        var txtMessage: TextView

        var textviewhost: TextView

        var itemLay: RelativeLayout

        var img_commenter: RoundedImageView

        var textlevel: TextView

        var levelIV: ImageView

        var levelLay: LinearLayout

        var sVGAImageView : SVGAImageView


        var img_lay: RelativeLayout

        init {
            txtUserName = bind.txtUserName
            txtMessage = bind.txtMessage
            textviewhost = bind.textviewhost
            textlevel = bind.textLevel
            levelIV = bind.levelIV
            levelLay = bind.levelLay
            img_lay = bind.imgLay
            img_commenter = bind.imgCommenter
            itemLay = bind.itemLay
            sVGAImageView = bind.svgaCommenter
        }
    }

    inner class WelcomeViewHolder(view: View, bind: MlsItemCommentMultihostBinding) :
        RecyclerView.ViewHolder(view) {
        var txtUserName: TextView
        var txtMessage: TextView
        var textviewhost: TextView
        var itemLay: RelativeLayout
        var img_commenter: RoundedImageView
        var img_lay: RelativeLayout
        var textlevel: TextView?
        var levelIV: ImageView?
        var levelLay: LinearLayout

        init {
            txtUserName = bind.txtUserName
            txtMessage = bind.txtMessage
            textviewhost = bind.textviewhost
            img_commenter = bind.imgCommenter
            textlevel = bind.textLevel
            levelIV = bind.levelIV
            levelLay = bind.levelLay
            itemLay = bind.itemLay
            img_lay = bind.imgLay
        }
    }

    inner class GiftViewHolder(view: View, bind: MlsItemLiveGiftMultiguestBinding) :
        RecyclerView.ViewHolder(view) {
        var txtGiftName: TextView

        var txtUserName: TextView

        var giftImage: ImageView

        var giftLay: LinearLayout

        var img_commenter: RoundedImageView

        var textlevel: TextView

        var levelIV: ImageView

        var levelLay: LinearLayout


        var img_lay: RelativeLayout

        var sVGAImageView : SVGAImageView



        init {
            txtUserName = bind.txtUserName
            txtGiftName = bind.txtGiftName
            giftImage = bind.giftImage
            giftLay = bind.giftLay
            img_commenter = bind.imgCommenter
            textlevel = bind.textLevel
            levelIV = bind.levelIV
            levelLay = bind.levelLay
            img_lay = bind.imgLay
            sVGAImageView = bind.svgaCommenter
        }
    }

    inner class CohostRequestViewHolder(view: View, bind: MlsLayoutCohostMessageRequestBinding) :
        RecyclerView.ViewHolder(view) {
        var txt_content: TextView

        var txt_request_to_join: TextView

        var itemLay: LinearLayout

        var likedImage: RoundedImageView

        var txtUserName: TextView

        var imgLay: RelativeLayout

        init {
            txtUserName = bind.txtUserName
            txt_content = bind.txtContent
            txt_request_to_join = bind.txtRequestToJoin
            itemLay = bind.itemLay
            likedImage = bind.likedImage
            imgLay = bind.imgLay
        }
    }

    inner class CohostRequestRejectViewHolder(
        view: View,
        bind: MlsLayoutCohostMessageRequestBinding
    ) : RecyclerView.ViewHolder(view) {
        var txt_content: TextView

        var txt_request_to_join: TextView


        var img_lay: RelativeLayout


        var itemLay: LinearLayout

        var likedImage: RoundedImageView

        var txtUserName: TextView


        init {
            txtUserName = bind.txtUserName
            txt_content = bind.txtContent
            img_lay = bind.imgLay
            txt_request_to_join = bind.txtRequestToJoin
            itemLay = bind.itemLay
            likedImage = bind.likedImage
        }
    }

    private fun playGiftAnimation(
        isCrownUrl: String?,
        svgaImageView: SVGAImageView,
        context: Context
    ) {
        if (isCrownUrl.isNullOrEmpty()) {
            svgaImageView.visibility = View.GONE
            return
        }
        Log.e(TAG, "playGiftAnimation: "+isCrownUrl)
        svgaImageView.visibility = View.VISIBLE

        val parser = SVGAParser(context)

        try {
            parser.decodeFromURL(
                URL(isCrownUrl),
                object : SVGAParser.ParseCompletion {

                    override fun onComplete(videoItem: SVGAVideoEntity) {
                        val drawable = SVGADrawable(videoItem)
                        svgaImageView.setImageDrawable(drawable)
                        svgaImageView.startAnimation()
                    }

                    override fun onError() {
                        svgaImageView.visibility = View.INVISIBLE
                    }
                },
                null // ✅ required PlayCallback
            )
        } catch (e: MalformedURLException) {
            e.printStackTrace()
            svgaImageView.visibility = View.INVISIBLE
        }
    }

    inner class CohostRequestAcceptSuccViewHolder(
        view: View,
        bind: MlsLayoutCohostMessageRequestBinding
    ) : RecyclerView.ViewHolder(view) {
        var txt_content: TextView

        var txt_request_to_join: TextView

        var itemLay: LinearLayout


        var img_lay: RelativeLayout


        var likedImage: RoundedImageView

        var txtUserName: TextView

        init {
            txtUserName = bind.txtUserName
            txt_content = bind.txtContent
            img_lay = bind.imgLay
            txt_request_to_join = bind.txtRequestToJoin
            itemLay = bind.itemLay
            likedImage = bind.likedImage
        }
    }
}
