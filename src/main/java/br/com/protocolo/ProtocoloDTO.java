package br.com.protocolo;

public class ProtocoloDTO {
	
	private String protocolo;
	
	private String data;

	public ProtocoloDTO() {
		super();
	}
	
	public ProtocoloDTO(String protocolo, String data) {
		super();
		this.protocolo = protocolo;
		this.data = data;
	}

	public String getProtocolo() {
		return protocolo;
	}

	public void setProtocolo(String protocolo) {
		this.protocolo = protocolo;
	}

	public String getData() {
		return data;
	}

	public void setData(String data) {
		this.data = data;
	}
	
}
