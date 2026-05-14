package com.flexa.jiujitsu.dto;

import com.flexa.jiujitsu.enums.Faixa;
import jakarta.validation.constraints.*;
import java.time.LocalDate;

public class CadastroForm {

    @NotBlank @Size(min = 2, max = 50)
    private String primeiroNome;

    @NotBlank @Size(min = 2, max = 80)
    private String ultimoNome;

    @NotBlank @Email
    private String email;

    @NotBlank @Size(min = 6, message = "Senha deve ter no mínimo 6 caracteres")
    private String senha;

    @NotNull
    private LocalDate dataNascimento;

    @NotNull
    private Faixa faixa;

    private String telefone;
    private String contatoEmergencia;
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
	public String getEmail() {
		return email;
	}
	public void setEmail(String email) {
		this.email = email;
	}
	public String getSenha() {
		return senha;
	}
	public void setSenha(String senha) {
		this.senha = senha;
	}
	public LocalDate getDataNascimento() {
		return dataNascimento;
	}
	public void setDataNascimento(LocalDate dataNascimento) {
		this.dataNascimento = dataNascimento;
	}
	public Faixa getFaixa() {
		return faixa;
	}
	public void setFaixa(Faixa faixa) {
		this.faixa = faixa;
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