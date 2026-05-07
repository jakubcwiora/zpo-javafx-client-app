package com.zadanie.model;

import java.time.LocalDateTime;

import com.project.model.Projekt;
import com.project.model.Projekt.Builder;

public class Zadanie {

	private Integer zadanie_id;
	private String nazwa;
	private String opis;
	private Integer kolejnosc;
	private LocalDateTime dataczas_utworzenia;
	private Integer projekt_id;

	public Zadanie() {
		super();
	}

	private Zadanie(Builder builder) {
		this.zadanie_id = builder.zadanie_id;
		this.nazwa = builder.nazwa;
		this.opis = builder.opis;
		this.kolejnosc = builder.kolejnosc;
		this.dataczas_utworzenia = builder.dataczas_utworzenia;
		this.projekt_id = builder.projekt_id;
	}

	public static class Builder {
		private Integer zadanie_id;
		private String nazwa;
		private String opis;
		private Integer kolejnosc;
		private LocalDateTime dataczas_utworzenia;
		private Integer projekt_id;

		public Builder zadanie_id(Integer zadanie_id) {
			this.zadanie_id = zadanie_id;
			return this;
		}

		public Builder nazwa(String nazwa) {
			this.nazwa = nazwa;
			return this;
		}

		public Builder opis(String opis) {
			this.opis = opis;
			return this;
		}

		public Builder kolejnosc(Integer kolejnosc) {
			this.kolejnosc = kolejnosc;
			return this;
		}

		public Builder dataczas_utworzenia(LocalDateTime dataczas_utworzenia) {
			this.dataczas_utworzenia = dataczas_utworzenia;
			return this;
		}

		public Builder projekt_id(Integer projekt_id) {
			this.projekt_id = projekt_id;
			return this;
		}

		public Zadanie build() {
			return new Zadanie(this);

		}
	}

	public Integer getZadanie_id() {
		return zadanie_id;
	}

	public void setZadanie_id(Integer zadanie_id) {
		this.zadanie_id = zadanie_id;
	}

	public String getNazwa() {
		return nazwa;
	}

	public void setNazwa(String nazwa) {
		this.nazwa = nazwa;
	}

	public String getOpis() {
		return opis;
	}

	public void setOpis(String opis) {
		this.opis = opis;
	}

	public Integer getKolejnosc() {
		return kolejnosc;
	}

	public void setKolejnosc(Integer kolejnosc) {
		this.kolejnosc = kolejnosc;
	}

	public LocalDateTime getDataczas_utworzenia() {
		return dataczas_utworzenia;
	}

	public void setDataczas_utworzenia(LocalDateTime dataczas_utworzenia) {
		this.dataczas_utworzenia = dataczas_utworzenia;
	}

	public Integer getProjekt_id() {
		return projekt_id;
	}

	public void setProjekt_id(Integer projekt_id) {
		this.projekt_id = projekt_id;
	}
}
