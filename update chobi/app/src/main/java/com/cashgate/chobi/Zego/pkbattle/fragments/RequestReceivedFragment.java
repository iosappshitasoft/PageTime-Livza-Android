package com.cashgate.chobi.Zego.pkbattle.fragments;

import android.content.Context;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.cashgate.chobi.R;
import com.cashgate.chobi.Zego.pkbattle.Adapter.RoomRequestAdapter;
import com.cashgate.chobi.utils.Constants;
import com.cashgate.chobi.utils.api.ApiClient;
import com.cashgate.chobi.utils.api.ApiInterface;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class RequestReceivedFragment extends Fragment {

    ApiInterface apiInterface;
    private Context context;
    TextView txtview;
    RoomRequestAdapter roomRequestAdapter;
    List<Map<String,String>> roomRequestList= new ArrayList<>();
    List<Map<String, String>> filteredRoomRequestList;  // Filtered data
    RecyclerView roomRequestRV;
    LinearLayoutManager linearLayoutManager;
    EditText searchEditText;

    public RequestReceivedFragment(){
    }

    public RequestReceivedFragment(List<Map<String, String>> roomRequestListt) {
        roomRequestList = roomRequestListt;
        filteredRoomRequestList = new ArrayList<>(roomRequestList); // Initialize filteredRoomRequestList
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment, container, false);
        apiInterface = ApiClient.INSTANCE.getClient(requireActivity()).create(ApiInterface.class);
        txtview = view.findViewById(R.id.txtview);
        roomRequestRV = view.findViewById(R.id.roomRequestRV);
        searchEditText = view.findViewById(R.id.searchEditText);
        txtview.setText("Tranav");

        Log.e("test : roomRequestList",roomRequestList.size()+"test");

        roomRequestAdapter = new RoomRequestAdapter(getContext(), roomRequestList, (RoomRequestAdapter.RoomRequestClick) getContext(),"");
        linearLayoutManager = new LinearLayoutManager(getContext());
        roomRequestRV.setLayoutManager(linearLayoutManager);
        roomRequestRV.setAdapter(roomRequestAdapter);
        roomRequestAdapter.notifyDataSetChanged();


        searchEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filter(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {
                filter(s.toString());
            }
        });
        return view;
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        context = context;
    }

    public void filter(String query) {
        Log.e("test : query",query+"test");
        filteredRoomRequestList.clear();
        for (Map<String, String> item : roomRequestList) {
            String userName = item.get(Constants.TAG_USER_NAME);
            Log.e("test query 2:" , userName +"test");
            if (userName != null && userName.toLowerCase().contains(query.toLowerCase())) {
                filteredRoomRequestList.add(item);
            }
        }
        roomRequestAdapter.notifyDataSetChanged();
    }


}
