package com.example.smartfarming;

import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import com.ekn.gruzer.gaugelibrary.Range;
import com.ekn.gruzer.gaugelibrary.FullGauge;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.Toolbar;


import com.ekn.gruzer.gaugelibrary.FullGauge;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ActivityNode extends BaseMenuActivity {
    Spinner spinner_nodes;
    FullGauge gaugeTemp, gaugeHum, gaugeMoist, gaugeLux;

    TextView textViewConclusion;
    DatabaseReference myRef;
    ValueEventListener valueEventListener;

    final ArrayList<String> node_items = new ArrayList<String>();
    @Override
    protected void onCreate( Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_node);
        Toolbar toolbar = findViewById(R.id.toolbar);
        spinner_nodes = (Spinner) findViewById(R.id.spinnerNodesStatus);
        gaugeTemp = findViewById(R.id.gaugeTemp);
        gaugeHum = findViewById(R.id.gaugeHum);
        gaugeMoist = findViewById(R.id.gaugeMoist);
        gaugeLux = findViewById(R.id.gaugeLux);
        textViewConclusion = findViewById(R.id.textviewConclusion);
        setColorGauge();
        gaugeTemp.setMinValue(-18.0);
        gaugeTemp.setMaxValue(80.0);
        gaugeHum.setMinValue(0.0);
        gaugeHum.setMaxValue(100);
        gaugeMoist.setMinValue(0.0);
        gaugeMoist.setMaxValue(100);
        gaugeLux.setMinValue(0);
        gaugeLux.setMaxValue(100);

        setSupportActionBar(toolbar);

        final ArrayAdapter<String> adapter_node = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_dropdown_item, node_items);
        node_items.add("SENSOR1"); node_items.add("SENSOR2"); node_items.add("SENSOR3"); node_items.add("SENSOR4");
        adapter_node.notifyDataSetChanged();
        spinner_nodes.setAdapter(adapter_node);

        spinner_nodes.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedNode = node_items.get(position);
                loadValueNode(selectedNode);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

    }
    private void loadValueNode(String nodeId){

        if(myRef != null && valueEventListener != null) {
            myRef.removeEventListener(valueEventListener);
        }
        FirebaseDatabase database = FirebaseDatabase.getInstance();
        myRef = database.getReference("data").child(nodeId);
        valueEventListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (!snapshot.exists()) return;

                Map<String, Object> map = (Map<String, Object>) snapshot.getValue();
                if (map == null) return;

                Number tempNumber = (Number) map.get("tmp");
                Number humNumber = (Number) map.get("hum");
                Number moistNumber = (Number) map.get("som");
                Number luxNumber = (Number) map.get("lux");

                if(tempNumber == null || humNumber == null || moistNumber == null || luxNumber == null) {
                    return;
                }
                float tempValue = tempNumber.floatValue();
                float humValue = humNumber.floatValue();
                float moisValue = moistNumber.floatValue();
                float luxValue = luxNumber.floatValue();

                gaugeTemp.setValue(tempValue);
                gaugeHum.setValue(humValue);
                gaugeMoist.setValue(moisValue);
                gaugeLux.setValue(luxValue);
                displayText(tempValue, humValue, moisValue, luxValue);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        };
        myRef.addValueEventListener(valueEventListener);
    }

    private void setColorGauge() {

        Range blueTemp = new Range(); blueTemp.setColor(Color.BLUE); blueTemp.setFrom(0.0); blueTemp.setTo(19.0);
        Range greenTemp = new Range(); greenTemp.setColor(Color.GREEN); greenTemp.setFrom(20.0); greenTemp.setTo(30.0);
        Range redTemp = new Range(); redTemp.setColor(Color.RED); redTemp.setFrom(35.0); redTemp.setTo(45.0);
        gaugeTemp.addRange(blueTemp); gaugeTemp.addRange(greenTemp); gaugeTemp.addRange(redTemp);

        Range redHum = new Range(); redHum.setColor(Color.RED); redHum.setFrom(0.0); redHum.setTo(40.0);
        Range blueHum = new Range(); blueHum.setColor(Color.BLUE); blueHum.setFrom(45.0); blueHum.setTo(75.0);
        Range grayHum = new Range(); grayHum.setColor(Color.GRAY); grayHum.setFrom(80.0); grayHum.setTo(100.0);
        gaugeHum.addRange(redHum); gaugeHum.addRange(blueHum); gaugeHum.addRange(grayHum);

        Range redMoist = new Range(); redHum.setColor(Color.RED); redHum.setFrom(0.0); redHum.setTo(50.0);
        Range greenMoist = new Range(); greenMoist.setColor(Color.GREEN); greenMoist.setFrom(65.0); greenMoist.setTo(85.0);
        Range blueMoist = new Range(); blueMoist.setColor(Color.BLUE); blueMoist.setFrom(90); blueMoist.setTo(100.0);
        gaugeMoist.addRange(redHum); gaugeMoist.addRange(blueHum); gaugeMoist.addRange(greenMoist);

        Range blackLux = new Range(); blackLux.setColor(Color.BLACK); blackLux.setFrom(0.0); blackLux.setTo(20.0);
        Range whiteLux = new Range(); whiteLux.setColor(Color.RED); whiteLux.setFrom(30.0); whiteLux.setTo(50.0);
        Range yellowLux = new Range(); yellowLux.setColor(Color.GREEN); yellowLux.setFrom(70.0); yellowLux.setTo(100.0);
        gaugeLux.addRange(blackLux); gaugeHum.addRange(whiteLux); gaugeHum.addRange(yellowLux);

    }

    private void displayText(float tempValue, float humValue, float moistValue, float luxValue) {

        List<String> conclusion = new ArrayList<>();
        if(tempValue == 0){
            conclusion.add("Không nhận được dữ liệu nhiệt độ!");
        }
        if(humValue == 0){
            conclusion.add("Không nhận được dữ liệu độ ẩm!");
        }
        if(moistValue == 0){
            conclusion.add("Không nhận được dữ liệu độ ẩm đất!");
        }
        if(luxValue == 0){
            conclusion.add("Không nhận được dữ liệu ánh sáng!");
        }
        if(tempValue > 30 && moistValue < 50) {
            conclusion.add("Thời tiết khô han và nóng ẩm, cần tưới nước ngay!");
        }
        if(moistValue > 90) {
            conclusion.add("Khu vực có nguy cơ bị ngập úng, cần chú ý!");
        }
        if(humValue > 80 && luxValue < 20.0 && tempValue < 20) {
            conclusion.add("Khu vực chuẩn bị có mưa to hoặc bão!");
        }
        if(tempValue > 35 && luxValue > 80) {
            conclusion.add("Trời nắng gắt, có thể xảy ra hỏa hoạn, cần che chắn và tưới nước trong khu vực!");
        }
        if(tempValue < 20 && tempValue > 10) {
            conclusion.add("Nhiệt độ trong khu vực đang se lạnh, cần chú ý!");
        }
        if(tempValue < 10 && humValue > 0) {
            conclusion.add("Nhiệt độ trong khu vực đang ở mức thấp, cây trồng có thể chết!");
        }
        if(tempValue > 35) {
            conclusion.add("Nhiệt độ đang tăng cao, cần chú ý cây trồng");
        }
        if(tempValue >= 20 && tempValue <= 30) {
            conclusion.add("Nhiệt độ thích hợp");
        }
        if(humValue < 41 && humValue > 0) {
            conclusion.add("Độ ẩm trong khu vực đang rất thấp, cây trồng có thể chết!");
        }
        if(humValue > 80) {
            conclusion.add("Độ ẩm trong khu vực đang quá cao, cần chú ý vi khuẩn và nấm mốc!");
        }
        if(humValue >= 45 && humValue <= 75) {
            conclusion.add("Độ ẩm trong không khí thích hợp");
        }
        if(moistValue < 50 && humValue > 0) {
            conclusion.add("Khu vực đang thiếu nước trầm trọng, cần tưới nước!");
        }
        if(moistValue > 90) {
            conclusion.add("Khu vực đang bị ngập úng, chú ý cây trồng!");
        }
        if(moistValue >= 65 && moistValue <= 85) {
            conclusion.add("Độ ẩm đất thích hợp");
        }
        if(luxValue < 26 && humValue > 0) {
            conclusion.add("Khu vực đang thiếu ánh sáng cho cây trồng!");
        }
        if(luxValue >= 30.0 && luxValue <= 50.0) {
            conclusion.add("Ánh sáng ổn định");
        }
        if((tempValue >= 20 && tempValue <= 30) && (humValue >= 45 && humValue <= 70) && (moistValue >= 65 && moistValue <= 85) && (luxValue >= 30 && luxValue <= 50)) {
            conclusion.add("Môi trường khu vực ổn định!");
        }

        String finalText = String.join("\n", conclusion);
        textViewConclusion.setText(finalText);
    }
}