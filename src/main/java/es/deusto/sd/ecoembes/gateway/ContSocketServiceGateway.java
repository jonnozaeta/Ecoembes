package es.deusto.sd.ecoembes.gateway;

import es.deusto.sd.ecoembes.dto.ContainerStatusDTO;
import es.deusto.sd.ecoembes.dto.SensorUpdateDTO;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ContSocketServiceGateway implements ContainerServiceGateway {

    private static final int CONNECT_TIMEOUT_MS = 3000;
    private static final int READ_TIMEOUT_MS = 5000;

    private final String host;
    private final int port;

    public ContSocketServiceGateway(String host, int port) {
        this.host = host;
        this.port = port;
    }

    @Override
    public ContainerStatusDTO sendSensorUpdate(SensorUpdateDTO dto) {
        LocalDateTime timestamp = dto.getTimestamp() != null ? dto.getTimestamp() : LocalDateTime.now();
        String request = "SENSOR_UPDATE;" + dto.getContainerId() + ";" + dto.getCurrentLevel() + ";" + timestamp;
        String[] parts = split(sendRequest(request));
        ensureOk(parts);
        if (parts.length < 4) {
            throw new GatewayException(502, "Respuesta inválida de ContSocket");
        }
        return parseStatus(parts[1], parts[2], parts[3]);
    }

    @Override
    public List<ContainerStatusDTO> getUsageHistory(String containerId, LocalDate startDate, LocalDate endDate) {
        String request = "GET_USAGE;" + containerId + ";"
                + (startDate != null ? startDate : "") + ";"
                + (endDate != null ? endDate : "");
        String[] parts = split(sendRequest(request));
        if (isError(parts)) {
            if (parts.length >= 3 && "404".equals(parts[1])) {
                return List.of();
            }
            ensureOk(parts);
        }
        if (parts.length < 2) {
            throw new GatewayException(502, "Respuesta inválida de ContSocket");
        }
        List<ContainerStatusDTO> result = new ArrayList<>();
        for (int i = 2; i < parts.length; i++) {
            if (parts[i].isBlank()) {
                continue;
            }
            String[] reading = parts[i].split(",");
            if (reading.length != 2) {
                throw new GatewayException(502, "Lectura inválida de ContSocket");
            }
            result.add(parseStatus(containerId, reading[1], reading[0]));
        }
        return result;
    }

    @Override
    public Optional<ContainerStatusDTO> getLastLevel(String containerId) {
        String[] parts = split(sendRequest("GET_LAST_LEVEL;" + containerId));
        if (isError(parts)) {
            if (parts.length >= 2 && "404".equals(parts[1])) {
                return Optional.empty();
            }
            ensureOk(parts);
        }
        if (parts.length < 4) {
            throw new GatewayException(502, "Respuesta inválida de ContSocket");
        }
        return Optional.of(parseStatus(parts[1], parts[2], parts[3]));
    }

    private String sendRequest(String request) {
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(host, port), CONNECT_TIMEOUT_MS);
            socket.setSoTimeout(READ_TIMEOUT_MS);
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true, StandardCharsets.UTF_8);
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            out.println(request);
            String response = in.readLine();
            if (response == null) {
                throw new GatewayException(502, "ContSocket cerró la conexión sin responder");
            }
            return response;
        } catch (IOException e) {
            throw new GatewayException(502, "ContSocket no disponible", e);
        }
    }

    private String[] split(String response) {
        String[] parts = response.split(";", -1);
        for (int i = 0; i < parts.length; i++) {
            parts[i] = parts[i].trim();
        }
        return parts;
    }

    private boolean isError(String[] parts) {
        return parts.length > 0 && "ERROR".equals(parts[0]);
    }

    private void ensureOk(String[] parts) {
        if (isError(parts)) {
            int status = 502;
            if (parts.length >= 2) {
                try {
                    status = Integer.parseInt(parts[1]);
                } catch (NumberFormatException ignored) {
                    status = 502;
                }
            }
            String message = parts.length >= 3 ? parts[2] : "Error en ContSocket";
            throw new GatewayException(status, message);
        }
        if (parts.length == 0 || !"OK".equals(parts[0])) {
            throw new GatewayException(502, "Respuesta inválida de ContSocket");
        }
    }

    private ContainerStatusDTO parseStatus(String containerId, String level, String timestamp) {
        try {
            return new ContainerStatusDTO(containerId, Double.parseDouble(level), LocalDateTime.parse(timestamp));
        } catch (NumberFormatException | DateTimeParseException e) {
            throw new GatewayException(502, "Respuesta inválida de ContSocket", e);
        }
    }
}
