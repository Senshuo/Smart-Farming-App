package com.example.smartfarming.Setting.NodeInformation;

import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.Fragment;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.ListView;
import com.example.smartfarming.Model.s.Node;
import com.example.smartfarming.R;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
import java.util.List;

public class NodeInformation extends Fragment {

    DatabaseReference myRef;
    ValueEventListener valueEventListener;
    CustomNodeInformation adapter;
    List<Node> nodeList = new ArrayList<>();
    List<String> usernameList = new ArrayList<>();
    ListView lvNodeInformation;
    AutoCompleteTextView autoCompleteSearch;
    ArrayAdapter<String> searchName;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_node_information, container, false);
        lvNodeInformation = view.findViewById(R.id.listViewNodeInformation);
        Toolbar toolbar = view.findViewById(R.id.toolbar);
        autoCompleteSearch = view.findViewById(R.id.autoCompleteSearch);

        AppCompatActivity activity = (AppCompatActivity) getActivity();
        if (activity != null) {
            activity.setSupportActionBar(toolbar);
        }

        if (myRef != null && valueEventListener != null) {
            myRef.removeEventListener(valueEventListener);
        }

        myRef = FirebaseDatabase.getInstance().getReference("system").child("nodes").child("nodes");
        valueEventListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                nodeList.clear();
                usernameList.clear();

                for (DataSnapshot nodeSnapshot : snapshot.getChildren()) {
                    String nodeName = nodeSnapshot.getKey();
                    Long id = nodeSnapshot.child("id").getValue(Long.class);
                    Long statusNode = nodeSnapshot.child("stnode").getValue(Long.class);

                    DataSnapshot stsensorSnapshot = nodeSnapshot.child("stsensor");
                    Long statusTemp = stsensorSnapshot.child("tmp").getValue(Long.class);
                    Long statusHum = stsensorSnapshot.child("hum").getValue(Long.class);
                    Long statusSoil = stsensorSnapshot.child("som").getValue(Long.class);
                    Long statusLight = stsensorSnapshot.child("lux").getValue(Long.class);

                    if (nodeName != null && id != null) {
                        Node node = new Node(nodeName, id, statusNode, statusTemp, statusHum, statusSoil, statusLight);
                        nodeList.add(node);
                        usernameList.add(nodeName);
                    }
                }
                
                if (adapter == null) {
                    adapter = new CustomNodeInformation(requireContext(), R.layout.custom_listview_node_information, nodeList);
                    lvNodeInformation.setAdapter(adapter);
                } else {
                    adapter.notifyDataSetChanged();
                }

                if (searchName == null) {
                    searchName = new ArrayAdapter<>(requireContext(), android.R.layout.simple_dropdown_item_1line, usernameList);
                    autoCompleteSearch.setAdapter(searchName);
                } else {
                    searchName.notifyDataSetChanged();
                }

                autoCompleteSearch.setOnItemClickListener((parent, v, position, id) -> {
                    String selectedName = (String) parent.getItemAtPosition(position);
                    List<Node> filteredList = new ArrayList<>();
                    for (Node node : nodeList) {
                        if (node.getNodeName().equalsIgnoreCase(selectedName)) {
                            filteredList.add(node);
                        }
                    }
                    adapter = new CustomNodeInformation(requireContext(), R.layout.custom_listview_node_information, filteredList);
                    lvNodeInformation.setAdapter(adapter);
                });

                autoCompleteSearch.addTextChangedListener(new TextWatcher() {
                    @Override
                    public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                    @Override
                    public void onTextChanged(CharSequence s, int start, int before, int count) {
                        String searchText = s.toString().trim().toLowerCase();
                        List<Node> filteredList = new ArrayList<>();

                        if (searchText.isEmpty()) {
                            filteredList.addAll(nodeList);
                        } else {
                            for (Node node : nodeList) {
                                if (node.getNodeName().toLowerCase().contains(searchText)) {
                                    filteredList.add(node);
                                }
                            }
                        }

                        adapter = new CustomNodeInformation(requireContext(), R.layout.custom_listview_node_information, filteredList);
                        lvNodeInformation.setAdapter(adapter);
                    }

                    @Override
                    public void afterTextChanged(Editable s) {}
                });
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        };
        myRef.addValueEventListener(valueEventListener);

        return view;
    }
}
