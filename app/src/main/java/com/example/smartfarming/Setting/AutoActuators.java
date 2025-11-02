package com.example.smartfarming.Setting;

import static android.view.View.VISIBLE;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.example.smartfarming.R;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.slider.RangeSlider;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


public class AutoActuators extends Fragment {

    Spinner spinner_nodes;
    final ArrayList<String> node_items = new ArrayList<String>();
    DatabaseReference myRef;
    FirebaseDatabase database;
    ValueEventListener valueEventListener;

    MaterialSwitch swWatering, swLighting;
    RangeSlider sliderWatering, sliderLighting;
    Button buttonSaveWatering, buttonSaveLighting;
    TextView textViewDisplayTemp, textViewDisplayLight, textViewStatusWatering, textViewStatusLighting;
    ImageView imgWatering, imgLighting;

    CardView cv, cardLighting, cardWatering;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_auto_actuators, container, false);

        Toolbar toolbar = view.findViewById(R.id.toolbar);
        spinner_nodes = view.findViewById(R.id.spinnerNodes);
        buttonSaveWatering = view.findViewById(R.id.buttonSaveWatering);
        buttonSaveLighting = view.findViewById(R.id.buttonSaveLighting);
        swWatering = (MaterialSwitch) view.findViewById(R.id.swWatering);
        swLighting = (MaterialSwitch) view.findViewById(R.id.swLighting);
        textViewDisplayTemp = (TextView) view.findViewById(R.id.textViewDisplayTemp);
        textViewDisplayLight = (TextView) view.findViewById(R.id.textViewDisplayLight);
        textViewStatusWatering = (TextView) view.findViewById(R.id.textViewStatusWatering);
        textViewStatusLighting = (TextView) view.findViewById(R.id.textViewStatusLighting);
        imgWatering = (ImageView) view.findViewById(R.id.imgWatering);
        imgLighting = (ImageView) view.findViewById(R.id.imgLighting);
        sliderLighting = (RangeSlider) view.findViewById(R.id.sliderLighting);
        sliderWatering = (RangeSlider) view.findViewById(R.id.sliderWatering);
        cv = (CardView) view.findViewById(R.id.cardBottom);
        cardWatering = (CardView) view.findViewById(R.id.cardWatering);
        cardLighting = (CardView) view.findViewById(R.id.cardLighting);
        cardWatering.setVisibility(View.GONE);
        cardLighting.setVisibility(View.GONE);
        cv.setVisibility(View.GONE);
        database = FirebaseDatabase.getInstance();

        AppCompatActivity activity = (AppCompatActivity) getActivity();
        if (activity != null) {
            activity.setSupportActionBar(toolbar);
        }
        if(myRef != null && valueEventListener != null) {
            myRef.removeEventListener(valueEventListener);
        }

        final ArrayAdapter<String> adapter_node = new ArrayAdapter<String>(requireContext(), android.R.layout.simple_spinner_dropdown_item, node_items);
        node_items.add("SENSOR1"); node_items.add("SENSOR2"); node_items.add("SENSOR3"); node_items.add("SENSOR4");
        adapter_node.notifyDataSetChanged();
        spinner_nodes.setAdapter(adapter_node);
        spinner_nodes.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                SharedPreferences prefs = requireContext().getSharedPreferences("Save", Context.MODE_PRIVATE);
                String selectedNode = node_items.get(position);
                FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
                if(currentUser == null) {
                    Toast.makeText(getContext(), "Lỗi: Không tìm thấy dữ liệu của người dùng", Toast.LENGTH_SHORT).show();
                }

                String uidUser = currentUser.getUid();
                myRef = FirebaseDatabase.getInstance().getReference("authUsers").child(uidUser).child("isAdmin");
                valueEventListener = new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if(!snapshot.exists()) return;

                        Boolean isAdmin = snapshot.getValue(Boolean.class);
                        if(isAdmin != null && isAdmin){
                            cv.setVisibility(VISIBLE);
                            cardWatering.setVisibility(VISIBLE);
                            cardLighting.setVisibility(View.VISIBLE);
                            updateValueNode(selectedNode);
                            controlActuator(selectedNode);
                            restorePreferences(selectedNode);
                            buttonSaveWateringValues(selectedNode);
                            buttonSaveLightingValues(selectedNode);
                        }
                        else{
                            cv.setVisibility(View.GONE);
                            cardWatering.setVisibility(VISIBLE);
                            cardLighting.setVisibility(VISIBLE);
                            updateValueNode(selectedNode);
                            controlActuator(selectedNode);
                            restorePreferences(selectedNode);
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {

                    }
                };
                myRef.addValueEventListener(valueEventListener);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });
        return view;
    }

    private void updateValueNode(String nodeId){
        if(myRef != null && valueEventListener != null){
            myRef.removeEventListener(valueEventListener);
        }
        myRef = database.getReference("data").child(nodeId);

        valueEventListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                Map<String, Object> map = (Map<String, Object>) snapshot.getValue();
                if (map == null) return;

                Number tempNumber = (Number) map.get("tmp");
                Number luxNumber = (Number) map.get("lux");

                float tempValue = tempNumber.floatValue();
                float luxValue = luxNumber.floatValue();
                textViewDisplayTemp.setText("Nhiệt độ: " + String.valueOf(tempValue));
                textViewDisplayLight.setText("Ánh sáng: " + String.valueOf(luxValue));
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        };
        myRef.addValueEventListener(valueEventListener);
    }
    private void controlActuator(String nodeId){

        swWatering.setOnCheckedChangeListener((buttonView, isChecked) -> {
           myRef = database.getReference("value").child(nodeId).child("manualValues").child("waterStatus");
           if(isChecked){
               swWatering.setText("On");
               textViewStatusWatering.setText("Bơm đang bật");
               imgWatering.setImageResource(R.drawable.watering_on);
               myRef.setValue(1);
           }
           else{
               swWatering.setText("Off");
               textViewStatusWatering.setText("Bơm đang tắt");
               imgWatering.setImageResource(R.drawable.watering_off);
               myRef.setValue(0);
           }
            savePreferences(nodeId, textViewStatusWatering.getText().toString(), textViewStatusLighting.getText().toString());
        });

        swLighting.setOnCheckedChangeListener((buttonView, isChecked) -> {
            myRef = database.getReference("value").child(nodeId).child("manualValues").child("lightStatus");
            if(isChecked){
                swLighting.setText("On");
                textViewStatusLighting.setText("Đèn đang bật");
                imgLighting.setImageResource(R.drawable.light_on);
                myRef.setValue(1);
            }
            else{
                swLighting.setText("Off");
                textViewStatusLighting.setText("Đèn đang tắt");
                imgLighting.setImageResource(R.drawable.light_off);
                myRef.setValue(0);
            }
            savePreferences(nodeId, textViewStatusWatering.getText().toString(), textViewStatusLighting.getText().toString());
        });
    }

    private void buttonSaveWateringValues(String nodeId){
        buttonSaveWatering.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                List<Float> autoWateringValues = sliderWatering.getValues();
                float startValues = autoWateringValues.get(0);
                myRef = database.getReference("system").child(nodeId).child("autoValues").child("Watering system").child("From");
                myRef.setValue(startValues);
                float endValues = autoWateringValues.get(1);
                myRef = database.getReference("system").child(nodeId).child("autoValues").child("Watering system").child("To");
                myRef.setValue(endValues);
            }
        });
    }

    private void buttonSaveLightingValues(String nodeId){
        buttonSaveLighting.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                List<Float> autoLightingValues = sliderLighting.getValues();
                float startValues = autoLightingValues.get(0);
                myRef = database.getReference("value").child(nodeId).child("autoValues").child("Lighting system").child("From");
                myRef.setValue(startValues);
                float endValues = autoLightingValues.get(1);
                myRef = database.getReference("value").child(nodeId).child("autoValues").child("Lighting system").child("To");
                myRef.setValue(endValues);
            }
        });
    }

    private void savePreferences(String nodeId, String temp, String light) {
        SharedPreferences prefs = requireContext().getSharedPreferences("Save", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString("textStatusWatering_" + nodeId, temp);
        editor.putString("textStatusLighting_" + nodeId, light);
        editor.putBoolean("swWatering_" + nodeId, swWatering.isChecked());
        editor.putBoolean("swLighting_" + nodeId, swLighting.isChecked());
        editor.apply();
    }

    private void restorePreferences(String nodeId) {
        SharedPreferences prefs = requireContext().getSharedPreferences("Save", Context.MODE_PRIVATE);
        boolean swW = prefs.getBoolean("swWatering_" + nodeId, false);
        boolean swL = prefs.getBoolean("swLighting_" + nodeId, false);
        String statusW = prefs.getString("textStatusWatering_" + nodeId, "");
        String statusL = prefs.getString("textStatusLighting_" + nodeId, "");

        swWatering.setChecked(swW);
        swLighting.setChecked(swL);
        textViewStatusWatering.setText(statusW);
        textViewStatusLighting.setText(statusL);
    }
}