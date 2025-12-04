package com.mycompany.mang.dto;

import java.util.ArrayList;
import java.util.List;

public class CollectorPayload {
    private List<DeviceDTO> devices = new ArrayList<>();

    public List<DeviceDTO> getDevices() {
        return devices;
    }

    public void setDevices(List<DeviceDTO> devices) {
        this.devices = devices;
    }
}




