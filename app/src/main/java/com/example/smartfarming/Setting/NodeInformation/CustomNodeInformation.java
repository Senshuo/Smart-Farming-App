package com.example.smartfarming.Setting.NodeInformation;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.smartfarming.API.RestAPI;
import com.example.smartfarming.Model.s.Node;
import com.example.smartfarming.Model.s.User;
import com.example.smartfarming.R;
import com.example.smartfarming.Setting.UserManagement.CustomUserManagement;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.ValueEventListener;

import java.util.List;

public class CustomNodeInformation extends ArrayAdapter<Node> {
    private Context context;
    private List<Node> nodeList;
    private LayoutInflater inflater;
    int resource;
    private RestAPI apiService;
    ValueEventListener valueEventListener;
    DatabaseReference myRef;
    public CustomNodeInformation(Context context, int resource, List<Node> objects){
        super(context, resource, objects);
        this.context = context;
        this.resource = resource;
        this.nodeList = objects;
        this.inflater = LayoutInflater.from(context);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        ViewHolder holder;
        if(convertView == null){
            holder = new ViewHolder();
            convertView = inflater.inflate(R.layout.custom_listview_node_information, null);
            holder.textViewNameNode = (TextView) convertView.findViewById(R.id.textViewNameNode);
            holder.textViewIdNode = (TextView) convertView.findViewById(R.id.textViewIdNode);
            holder.textViewStatusNode = (TextView) convertView.findViewById(R.id.textViewStatusNode);
            holder.textViewStatusTemp = (TextView) convertView.findViewById(R.id.textViewStatusTemp);
            holder.textViewStatusHum = (TextView) convertView.findViewById(R.id.textViewStatusHum);
            holder.textViewStatusSoil = (TextView) convertView.findViewById(R.id.textViewStatusSoil);
            holder.textViewStatusLight = (TextView) convertView.findViewById(R.id.textViewStatusLight);
            convertView.setTag(holder);
        }
        else{
            holder = (ViewHolder) convertView.getTag();
        }
        Node node = nodeList.get(position);
        holder.textViewNameNode.setText(String.valueOf(node.getNodeName()));
        holder.textViewIdNode.setText("Id: " + String.valueOf(node.getId()));
        holder.textViewStatusNode.setText(String.valueOf(node.getStatusNode()));
        if(holder.textViewStatusNode.getText().toString().equals("1")){
            holder.textViewStatusNode.setCompoundDrawablesWithIntrinsicBounds(R.drawable.status_active, 0, 0, 0);
            holder.textViewStatusNode.setText("Active");
        }
        if(holder.textViewStatusNode.getText().toString().equals("0")){
            holder.textViewStatusNode.setCompoundDrawablesWithIntrinsicBounds(R.drawable.status_deactive, 0, 0, 0);
            holder.textViewStatusNode.setText("Deactive");
        }
        holder.textViewStatusTemp.setText(String.valueOf(node.getStatusTemp()));
        if(holder.textViewStatusTemp.getText().toString().equals("1")){
            holder.textViewStatusTemp.setCompoundDrawablesWithIntrinsicBounds(R.drawable.status_active, 0, 0, 0);
            holder.textViewStatusTemp.setText("Temperature sensor");
        }
        if(holder.textViewStatusTemp.getText().toString().equals("0")){
            holder.textViewStatusTemp.setCompoundDrawablesWithIntrinsicBounds(R.drawable.status_deactive, 0, 0, 0);
            holder.textViewStatusTemp.setText("Temperature sensor");
        }
        holder.textViewStatusHum.setText(String.valueOf(node.getStatusHum()));
        if(holder.textViewStatusHum.getText().toString().equals("1")){
            holder.textViewStatusHum.setCompoundDrawablesWithIntrinsicBounds(R.drawable.status_active, 0, 0, 0);
            holder.textViewStatusHum.setText("Humidity sensor");
        }
        if(holder.textViewStatusHum.getText().toString().equals("0")){
            holder.textViewStatusHum.setCompoundDrawablesWithIntrinsicBounds(R.drawable.status_deactive, 0, 0, 0);
            holder.textViewStatusHum.setText("Humidity sensor");
        }
        holder.textViewStatusSoil.setText(String.valueOf(node.getStatusSoil()));
        if(holder.textViewStatusSoil.getText().toString().equals("1")){
            holder.textViewStatusSoil.setCompoundDrawablesWithIntrinsicBounds(R.drawable.status_active, 0, 0, 0);
            holder.textViewStatusSoil.setText("Soil moisture sensor");
        }
        if(holder.textViewStatusSoil.getText().toString().equals("0")){
            holder.textViewStatusSoil.setCompoundDrawablesWithIntrinsicBounds(R.drawable.status_deactive, 0, 0, 0);
            holder.textViewStatusSoil.setText("Soil moisture sensor");
        }
        holder.textViewStatusLight.setText(String.valueOf(node.getStatusLight()));
        if(holder.textViewStatusLight.getText().toString().equals("1")){
            holder.textViewStatusLight.setCompoundDrawablesWithIntrinsicBounds(R.drawable.status_active, 0, 0, 0);
            holder.textViewStatusLight.setText("Light sensor");
        }
        if(holder.textViewStatusLight.getText().toString().equals("0")){
            holder.textViewStatusLight.setCompoundDrawablesWithIntrinsicBounds(R.drawable.status_deactive, 0, 0, 0);
            holder.textViewStatusLight.setText("Light sensor");
        }
        return convertView;
    }
    public class ViewHolder{
        TextView textViewNameNode, textViewIdNode, textViewStatusNode, textViewStatusTemp, textViewStatusHum, textViewStatusSoil, textViewStatusLight;
    }
}
