package es.deusto.sd.ecoembes.gateway;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import es.deusto.sd.ecoembes.dto.ContainerStatusDTO;
import es.deusto.sd.ecoembes.dto.SensorUpdateDTO;

@Component
public class ContSocketServiceGateway implements ContainerServiceGateway {

	private static String DELIMITER = ";";

	@Value("${gateway.container.contsocket.host}")
	private String serverIP;

	@Value("${gateway.container.contsocket.port}")
	private int serverPort;

	@Override
	public ContainerStatusDTO sendSensorUpdate(SensorUpdateDTO dto) {
		String message = "SENSOR_UPDATE" + DELIMITER + dto.getContainerId() + DELIMITER + dto.getCurrentLevel()
				+ DELIMITER + dto.getTimestamp();

		String[] parts = sendMessage(message);

		return new ContainerStatusDTO(parts[1], Double.parseDouble(parts[2]), LocalDateTime.parse(parts[3]));
	}

	@Override
	public List<ContainerStatusDTO> getUsageHistory(String containerId, LocalDate startDate, LocalDate endDate) {
		String start = "";
		String end = "";

		if (startDate != null) {
			start = startDate.toString();
		}

		if (endDate != null) {
			end = endDate.toString();
		}

		String message = "GET_USAGE" + DELIMITER + containerId + DELIMITER + start + DELIMITER + end;

		List<ContainerStatusDTO> history = new ArrayList<>();

		try {
			String[] parts = sendMessage(message);
			int count = Integer.parseInt(parts[1]);

			for (int i = 0; i < count; i++) {
				String[] reading = parts[2 + i].split(",");
				history.add(new ContainerStatusDTO(containerId, Double.parseDouble(reading[1]), LocalDateTime.parse(reading[0])));
			}
		} catch (GatewayException e) {
			if (e.getStatus() != 404) {
				throw e;
			}
		}

		return history;
	}

	@Override
	public ContainerStatusDTO getLastLevel(String containerId) {
		String message = "GET_LAST_LEVEL" + DELIMITER + containerId;

		try {
			String[] parts = sendMessage(message);

			return new ContainerStatusDTO(parts[1], Double.parseDouble(parts[2]), LocalDateTime.parse(parts[3]));
		} catch (GatewayException e) {
			if (e.getStatus() == 404) {
				return null;
			}

			throw e;
		}
	}

	private String[] sendMessage(String message) {
		String response = null;

		try (Socket socket = new Socket(serverIP, serverPort);
				DataInputStream in = new DataInputStream(socket.getInputStream());
				DataOutputStream out = new DataOutputStream(socket.getOutputStream())) {

			out.writeUTF(message);
			response = in.readUTF();
		} catch (IOException e) {
			throw new GatewayException(502, "ContSocket is not available");
		}

		String[] parts = response.split(DELIMITER, -1);

		if (parts[0].equals("ERROR")) {
			throw new GatewayException(Integer.parseInt(parts[1]), parts[2]);
		}

		return parts;
	}
}
