package com.linuxlab.backend.service;

import com.linuxlab.backend.dto.NetworkInfoResponse;
import org.springframework.stereotype.Service;

import java.net.InetAddress;
import java.net.NetworkInterface;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;

@Service
public class NetworkInfoService {

    public List<NetworkInfoResponse> getNetworkInterfaces() {

        List<NetworkInfoResponse> networks = new ArrayList<>();

        try {

            Enumeration<NetworkInterface> interfaces =
                    NetworkInterface.getNetworkInterfaces();

            while (interfaces.hasMoreElements()) {

                NetworkInterface networkInterface =
                        interfaces.nextElement();

                String interfaceName =
                        networkInterface.getName();

                String displayName =
                        networkInterface.getDisplayName();

                String status =
                        networkInterface.isUp()
                                ? "UP"
                                : "DOWN";

                List<String> ipAddresses = new ArrayList<>();

                Enumeration<InetAddress> addresses =
                        networkInterface.getInetAddresses();

                while (addresses.hasMoreElements()) {

                    InetAddress address =
                            addresses.nextElement();

                    String hostAddress =
                            address.getHostAddress();

                    if (hostAddress != null
                            && !hostAddress.isEmpty()) {

                        ipAddresses.add(hostAddress);
                    }
                }

                networks.add(
                        new NetworkInfoResponse(
                                interfaceName,
                                displayName,
                                status,
                                ipAddresses
                        )
                );
            }

        } catch (Exception e) {

            return List.of();
        }

        return networks;
    }
}