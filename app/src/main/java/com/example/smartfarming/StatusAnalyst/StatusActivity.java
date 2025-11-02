package com.example.smartfarming.StatusAnalyst;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.Toolbar;

import com.example.smartfarming.BaseMenuActivity;
import com.example.smartfarming.R;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Map;

public class StatusActivity extends BaseMenuActivity {
    BarChart barChart;
    Spinner spinnerChart;
    final ArrayList<String> sensor_items = new ArrayList<>();

    DatabaseReference myRef;
    FirebaseDatabase database;
    ValueEventListener valueEventListener;

    final ArrayList<BarEntry> entriesDown = new ArrayList<>();
    final ArrayList<BarEntry> entriesUp = new ArrayList<>();
    BarDataSet dataSetA, dataSetB;
    BarData barData;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_status);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        barChart = findViewById(R.id.LineChartDisplay);
        spinnerChart = findViewById(R.id.spinnerChart);

        sensor_items.add("Nhiệt độ");sensor_items.add("Độ ẩm"); sensor_items.add("Độ ẩm đất"); sensor_items.add("Cường độ ánh sáng");
        ArrayAdapter<String> adapter_node = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, sensor_items);
        spinnerChart.setAdapter(adapter_node);

        database = FirebaseDatabase.getInstance();
        myRef = database.getReference("parameters").child("threshold");

        setupBarChart();

        dataSetA = new BarDataSet(entriesDown, "Ngưỡng dưới");
        dataSetA.setColor(Color.RED);
        dataSetA.setValueTextColor(Color.BLACK);
        dataSetA.setValueTextSize(12f);

        dataSetB = new BarDataSet(entriesUp, "Ngưỡng trên");
        dataSetB.setColor(Color.BLUE);
        dataSetB.setValueTextColor(Color.BLACK);
        dataSetB.setValueTextSize(12f);

        dataSetA.setDrawValues(true);
        dataSetB.setDrawValues(true);

        barData = new BarData(dataSetA, dataSetB);
        barData.setBarWidth(0.3f);
        barChart.setData(barData);
        barChart.invalidate();

        spinnerChart.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedSensor;
                switch(position){
                    case 0: selectedSensor = "tmp";
                        break;
                    case 1: selectedSensor = "hum";
                        break;
                    case 2: selectedSensor = "som";
                        break;
                    case 3: selectedSensor = "lux";
                        break;
                    default: selectedSensor = "tmp";
                }
                loadValueSensor(selectedSensor);
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        });
    }

    private void setupBarChart() {
        barChart.setDrawGridBackground(false);
        barChart.setDrawBorders(false);
        barChart.getDescription().setEnabled(false);
        barChart.setTouchEnabled(true);
        barChart.setPinchZoom(true);
        barChart.setScaleEnabled(true);
        barChart.getLegend().setEnabled(true);
        barChart.setExtraOffsets(10, 30, 10, 10);
        barChart.setAutoScaleMinMaxEnabled(false);
        barChart.animateY(800);
        barChart.setDrawValueAboveBar(true);

        XAxis xAxis = barChart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setDrawGridLines(false);
        xAxis.setDrawAxisLine(true);
        xAxis.setAxisLineColor(Color.BLACK);
        xAxis.setTextColor(Color.BLACK);
        xAxis.setGranularity(1f);
        xAxis.setCenterAxisLabels(false);

        YAxis yAxisLeft = barChart.getAxisLeft();
        yAxisLeft.setDrawGridLines(true);
        yAxisLeft.setGridColor(Color.LTGRAY);
        yAxisLeft.setDrawAxisLine(true);
        yAxisLeft.setAxisLineColor(Color.BLACK);
        yAxisLeft.setTextColor(Color.BLACK);
        yAxisLeft.setGranularity(5f);
        yAxisLeft.setAxisMinimum(0f);
        yAxisLeft.setSpaceTop(20f);

        barChart.getAxisRight().setEnabled(false);
        barChart.setBackgroundColor(Color.WHITE);
        barChart.setDrawGridBackground(false);
        barChart.getXAxis().setAxisMinimum(-0.5f);
    }
    private void loadValueSensor(String sensorId) {
        entriesDown.clear();
        entriesUp.clear();

        if (myRef != null && valueEventListener != null) {
            myRef.removeEventListener(valueEventListener);
        }

        valueEventListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (!snapshot.exists()) {
                    android.util.Log.d("StatusActivity", "Không tìm thấy dữ liệu: " + sensorId);
                    return;
                }

                Map<String, Object> map = (Map<String, Object>) snapshot.getValue();
                if (map == null) return;

                Number downValueNum = (Number) map.get("down");
                Number upValueNum = (Number) map.get("up");

                if (downValueNum == null || upValueNum == null) return;

                float downValue = downValueNum.floatValue();
                float upValue = upValueNum.floatValue();

                entriesDown.add(new BarEntry(0f, downValue));
                entriesUp.add(new BarEntry(1f, upValue));

                ArrayList<String> xLabels = new ArrayList<>();
                xLabels.add("Dưới");
                xLabels.add("Trên");
                barChart.getXAxis().setValueFormatter(new IndexAxisValueFormatter(xLabels));
                barChart.getXAxis().setLabelCount(2, false);

                dataSetA.notifyDataSetChanged();
                dataSetB.notifyDataSetChanged();
                barData.notifyDataChanged();
                barChart.notifyDataSetChanged();

                barData.setBarWidth(0.8f);
                barChart.getXAxis().setAxisMinimum(-0.5f);
                barChart.getXAxis().setAxisMaximum(1.5f);
                barChart.getXAxis().setCenterAxisLabels(false); 

                barChart.invalidate();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                android.util.Log.e("StatusActivity", "Firebase error: " + error.getMessage());
            }
        };

        myRef.child(sensorId).addValueEventListener(valueEventListener);
    }
//    private String getSensorLabel(String sensorId) {
//        switch (sensorId) {
//            case "tmp": return "Nhiệt độ (°C)";
//            case "hum": return "Độ ẩm (%)";
//            case "som": return "Độ ẩm đất (%)";
//            case "lux": return "Ánh sáng (lux)";
//            default: return "";
//        }
//    }
}
