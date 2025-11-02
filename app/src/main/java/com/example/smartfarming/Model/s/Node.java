package com.example.smartfarming.Model.s;

public class Node {
    public String nodeName;
    private long id;
    public long statusNode;
    public long statusTemp, statusHum, statusSoil, statusLight;

    public Node(){

    }
    public Node(String nodeName, long id, long statusNode, long statusTemp, long statusHum, long statusSoil, long statusLight) {
        this.nodeName = nodeName;
        this.id = id;
        this.statusNode = statusNode;
        this.statusTemp = statusTemp;
        this.statusHum = statusHum;
        this.statusSoil = statusSoil;
        this.statusLight = statusLight;
    }

    public String getNodeName() {
        return nodeName;
    }

    public void setNodeName(String nodeName) {
        this.nodeName = nodeName;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getStatusNode() {
        return statusNode;
    }

    public void setStatusNode(long statusNode) {
        this.statusNode = statusNode;
    }

    public long getStatusHum() {
        return statusHum;
    }

    public void setStatusHum(long statusHum) {
        this.statusHum = statusHum;
    }

    public long getStatusTemp() {
        return statusTemp;
    }

    public void setStatusTemp(long statusTemp) {
        this.statusTemp = statusTemp;
    }

    public long getStatusSoil() {
        return statusSoil;
    }

    public void setStatusSoil(long statusSoil) {
        this.statusSoil = statusSoil;
    }

    public long getStatusLight() {
        return statusLight;
    }

    public void setStatusLight(long statusLight) {
        this.statusLight = statusLight;
    }
}
