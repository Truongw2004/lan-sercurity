package com.mycompany.mang.servlet;

import com.google.gson.Gson;
import com.mycompany.mang.dao.DeviceDAO;
import com.mycompany.mang.dao.EventDAO;
import com.mycompany.mang.dao.WhitelistDAO;
import com.mycompany.mang.dto.CollectorPayload;
import com.mycompany.mang.dto.DeviceDTO;
import com.mycompany.mang.model.Device;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/api/collector")
public class CollectorServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        try {
            Gson gson = new Gson();
            CollectorPayload payload = gson.fromJson(request.getReader(), CollectorPayload.class);

            DeviceDAO deviceDAO = new DeviceDAO();
            WhitelistDAO whitelistDAO = new WhitelistDAO();
            EventDAO eventDAO = new EventDAO();

            Timestamp now = new Timestamp(System.currentTimeMillis());
            
            // Thu thập danh sách MAC addresses từ lần quét hiện tại
            List<String> scannedMacAddresses = new ArrayList<>();
            for (DeviceDTO dto : payload.getDevices()) {
                scannedMacAddresses.add(dto.getMac());
            }

            // Cập nhật thiết bị được quét trong lần này
            for (DeviceDTO dto : payload.getDevices()) {
                boolean isWhitelisted = whitelistDAO.isWhitelisted(dto.getMac());
                boolean deviceExists = deviceDAO.getDeviceByMac(dto.getMac()) != null;

                Device device = new Device();
                device.setIpAddress(dto.getIp());
                device.setMacAddress(dto.getMac());
                device.setHostname(dto.getHostname() != null ? dto.getHostname() : "");
                device.setVendor(dto.getVendor() != null ? dto.getVendor() : "");
                device.setWhitelisted(isWhitelisted);
                device.setOnline(true);
                device.setFirstSeen(now);
                device.setLastSeen(now);

                deviceDAO.saveOrUpdateDevice(device);

                if (!isWhitelisted && !deviceExists) {
                    eventDAO.createEvent("UNAUTHORIZED_DEVICE",
                            "Thiết bị không được phép: " + dto.getIp() + " (" + dto.getMac() + ")",
                            dto.getMac(), dto.getIp());
                }
            }
            
            // Xóa tất cả thiết bị không được quét lại trong lần quét hiện tại
            // Chỉ giữ lại thiết bị có trong danh sách scannedMacAddresses
            deviceDAO.deleteDevicesNotInList(scannedMacAddresses);

            PrintWriter out = response.getWriter();
            out.print("{\"success\": true}");
            out.flush();
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            PrintWriter out = response.getWriter();
            out.print("{\"success\": false, \"message\": \"" + e.getMessage() + "\"}");
            out.flush();
        }
    }
}

