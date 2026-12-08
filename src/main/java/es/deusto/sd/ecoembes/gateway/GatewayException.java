package es.deusto.sd.ecoembes.gateway;

public class GatewayException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	private int status;

	public GatewayException(int status, String message) {
		super(message);
		this.status = status;
	}

	public int getStatus() {
		return status;
	}
}
