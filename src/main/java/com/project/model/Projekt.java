package com.project.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Projekt {
	private Integer projekt_id;
	private String nazwa;
	private String opis;
	private LocalDateTime dataczas_utworzenia;
	private LocalDate data_oddania;

	// Constructors
	public Projekt() {
		super();
	}

	// Private constructor - only the builder can use it
	private Projekt(Builder builder) {
		this.projekt_id = builder.projekt_id;
		this.nazwa = builder.nazwa;
		this.opis = builder.opis;
		this.dataczas_utworzenia = builder.dataczas_utworzenia;
		this.data_oddania = builder.data_oddania;
	}

	// Builder class
	public static class Builder {
		private Integer projekt_id;
		private String nazwa;
		private String opis;
		private LocalDateTime dataczas_utworzenia;
		private LocalDate data_oddania;

		public Builder projekt_id(Integer projekt_id) {
			this.projekt_id = projekt_id;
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

		public Builder dataczas_utworzenia(LocalDateTime dataczas_utworzenia) {
			this.dataczas_utworzenia = dataczas_utworzenia;
			return this;
		}

		public Builder data_oddania(LocalDate data_oddania) {
			this.data_oddania = data_oddania;
			return this;
		}

		public Projekt build() {
			return new Projekt(this);
		}
	}

	// Getters and Mutators
	public Integer getProjekt_id() {
		return projekt_id;
	}

	public void setProjekt_id(int projekt_id) {
		this.projekt_id = projekt_id;
	}

	public String getNazwa() {
		return nazwa;
	}

	public void setNazwa(String nazwa) {
		this.nazwa = nazwa;
	}

	public LocalDateTime getDataczas_utworzenia() {
		return dataczas_utworzenia;
	}

	public void setDataczas_utworzenia(LocalDateTime dataczas_utworzenia) {
		this.dataczas_utworzenia = dataczas_utworzenia;
	}

	public LocalDate getData_oddania() {
		return data_oddania;
	}

	public void setData_oddania(LocalDate data_oddania) {
		this.data_oddania = data_oddania;
	}

	public String getOpis() {
		return opis;
	}

	public void setOpis(String opis) {
		this.opis = opis;
	}
}
