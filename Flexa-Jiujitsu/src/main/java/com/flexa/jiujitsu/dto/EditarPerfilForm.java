package com.flexa.jiujitsu.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class EditarPerfilForm {

    @NotBlank @Size(min = 2, max = 50)
    private String primeiroNome;

    @NotBlank @Size(min = 2, max = 80)
    private String ultimoNome;

    @Size(max = 20)
    private String telefone;

    @Size(max = 100)
    private String contatoEmergencia;

	public EditarPerfilForm(String primeiroNome2, String ultimoNome2, String phone, String emergencyContact) {
		// TODO Auto-generated constructor stub
	}

	public String getPrimeiroNome() {
		return primeiroNome;
	}

	public void setPrimeiroNome(String primeiroNome) {
		this.primeiroNome = primeiroNome;
	}

	public String getUltimoNome() {
		return ultimoNome;
	}

	public void setUltimoNome(String ultimoNome) {
		this.ultimoNome = ultimoNome;
	}

	public String getTelefone() {
		return telefone;
	}

	public void setTelefone(String telefone) {
		this.telefone = telefone;
	}

	public String getContatoEmergencia() {
		return contatoEmergencia;
	}

	public void setContatoEmergencia(String contatoEmergencia) {
		this.contatoEmergencia = contatoEmergencia;
	}

  
}