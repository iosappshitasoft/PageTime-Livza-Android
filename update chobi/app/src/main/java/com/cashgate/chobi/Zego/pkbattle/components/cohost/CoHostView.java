package com.cashgate.chobi.Zego.pkbattle.components.cohost;

import android.content.Context;
import android.util.AttributeSet;
import android.util.Log;
import android.view.MotionEvent;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.cashgate.chobi.Zego.pkbattle.Adapter.VideoViewAdapter;
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.basic.ZEGOSDKUser;
import com.cashgate.chobi.Zego.pkbattle.activity.onCoHostClicked;
import com.cashgate.chobi.addon.livestream.external.model.StreamDetails;

import java.util.List;


public class CoHostView extends RecyclerView {

    private static final String TAG = "CoHostView";
    private VideoViewAdapter coHostAdapter;
    onCoHostClicked onCoHostClick;

    public CoHostView(@NonNull Context context) {
        super(context);
        initView(context);
    }

    public CoHostView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        initView(context);
    }

    public CoHostView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        initView(context);
    }

    private void initView(Context context) {
      //  onCoHostClick = (onCoHostClicked) context;
      //  coHostAdapter = new VideoViewAdapter(context, onCoHostClick);
        coHostAdapter = new VideoViewAdapter(context, null); // temporarily pass null, assign listener later
        setLayoutManager(new LinearLayoutManager(getContext()));
        setAdapter(coHostAdapter);
        setNestedScrollingEnabled(false);
    }
    public void addUser(List<ZEGOSDKUser> coHostUserList, List<StreamDetails.StreamCohost> gemList) {
        Log.d(TAG, "addUser() called with: coHostUserList = [" + coHostUserList + "]");
        coHostAdapter.removeUser(coHostUserList);
        coHostAdapter.addUser(coHostUserList,gemList);
    }

    public void addUser(ZEGOSDKUser user, List<StreamDetails.StreamCohost> gemDetails) {
        Log.d(TAG, "addUser() called with: user = [" + user + "]");
        coHostAdapter.removeUser(user);
        coHostAdapter.addUser(user,gemDetails);
    }

    public void removeUser(List<ZEGOSDKUser> coHostUserList) {
        coHostAdapter.removeUser(coHostUserList);
    }

    public void removeUser(ZEGOSDKUser user) {
        coHostAdapter.removeUser(user);
    }

    public void updateGemList(List<StreamDetails.StreamCohost> gemDetails) {
        Log.d(TAG, "updateGemList() called"+ gemDetails.toString());
        coHostAdapter.updateGems(gemDetails);
    }

    public void updateGem(String UserId, int gemValue, int postion, StreamDetails.StreamCohost streamCohost){
        Log.d(TAG, "updateGem() called "+UserId+":::"+gemValue+"::::"+postion);
        coHostAdapter.updateGemValue(UserId,gemValue,postion,streamCohost);
//        updateList();
        coHostAdapter.notifyItemChanged(postion);
    }

    public void updateList() {
        Log.d(TAG, "updateList() called");
        coHostAdapter.notifyDataSetChanged();
    }

    public void updateCamera(String userId,boolean open){
        Log.e(TAG, "updateCamera: ::::::"+userId+"::::: "+open );
        coHostAdapter.cameraUpdate(userId,open);
    }

    @Override
    public boolean onInterceptTouchEvent(MotionEvent e) {
//        if (e.getAction() == MotionEvent.ACTION_DOWN && onCoHostClick != null) {
        float x = e.getX();
        float y = e.getY();

        // Notify the listener about the touch event
//            onCoHostClick.onUserTapped(x, y); //useded for heart lottie
//        }

        return false;
    }

    @Override
    public boolean canScrollHorizontally(int direction) {
        return false;
    }

    @Override
    public boolean canScrollVertically(int direction) {
        return false;
    }

    @Override
    public boolean isNestedScrollingEnabled() {
        return false;
    }

    public void setOnCoHostClickListener(onCoHostClicked listener) {
        this.onCoHostClick = listener;
        if (coHostAdapter != null) {
            coHostAdapter.setOnCoHostClickListener(listener);
        }
    }
}
