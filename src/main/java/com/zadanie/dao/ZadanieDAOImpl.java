package com.zadanie.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.project.datasource.DataSource;
import com.zadanie.model.Zadanie;

public class ZadanieDAOImpl implements ZadanieDAO {
	@Override
	public Zadanie getZadanie(Integer zadanieId) {
		String query = "SELECT * FROM zadanie WHERE zadanie_id = ?";

		try (Connection conn = DataSource.getConnection();
				PreparedStatement prepStmt = conn.prepareStatement(query)) {
			prepStmt.setInt(1, zadanieId);
			try (ResultSet rs = prepStmt.executeQuery()) {
				if (rs.next()) {
					Zadanie zadanie = new Zadanie.Builder()
							.zadanie_id(rs.getInt("zadanie_id"))
							.nazwa(rs.getString("nazwa"))
							.opis(rs.getString("opis"))
							.kolejnosc(rs.getInt("kolejnosc"))
							.dataczas_utworzenia(rs.getObject(
									"dataczas_utworzenia", LocalDateTime.class))
							.projekt_id(rs.getInt("projekt_id")).build();

					return zadanie;
				}
			}
		} catch (SQLException e) {
			throw new RuntimeException(e);
		}
		return null;
	}

	@Override
	public void setZadanie(Zadanie zadanie) {
		boolean isInsert = zadanie.getZadanie_id() == null;
		String query = isInsert
				? "INSERT INTO zadanie(nazwa, opis, kolejnosc, dataczas_utworzenia, projekt_id) VALUES(?, ?, ?, ?, ?)"
				: "UPDATE zadanie SET nazwa = ?, opis = ?, kolejnosc = ?, dataczas_utworzenia = ?, projekt_id = ? WHERE zadanie_id = ?";
		try (Connection conn = DataSource.getConnection();
				PreparedStatement prepStmt = conn.prepareStatement(query,
						Statement.RETURN_GENERATED_KEYS)) {

			prepStmt.setString(1, zadanie.getNazwa());
			prepStmt.setString(2, zadanie.getOpis());
			prepStmt.setInt(3, zadanie.getKolejnosc());
			prepStmt.setObject(4, zadanie.getDataczas_utworzenia());
			prepStmt.setInt(5, zadanie.getProjekt_id());
			if (!isInsert)
				prepStmt.setInt(6, zadanie.getZadanie_id());

			int liczbaDodanychWierszy = prepStmt.executeUpdate();
			if (isInsert && liczbaDodanychWierszy > 0) {
				try (ResultSet keys = prepStmt.getGeneratedKeys()) {
					if (keys.next()) {
						zadanie.setZadanie_id(keys.getInt(1));
					}
				}
			}
		} catch (SQLException e) {
			throw new RuntimeException(e);
		}
	}

	public void deleteZadanie(Integer zadanieId) {
		String query = "DELETE FROM zadanie WHERE zadanie_id = ?";
		try (Connection conn = DataSource.getConnection();
				PreparedStatement prepStmt = conn.prepareStatement(query)) {
			prepStmt.setInt(1, zadanieId);
			prepStmt.executeUpdate();
		} catch (SQLException e) {
			throw new RuntimeException(e);
		}
	}

	@Override
	public List<Zadanie> getZadania(Integer offset, Integer limit) {
		List<Zadanie> zadania = new ArrayList<>();

		String query = "SELECT * FROM zadanie ORDER BY kolejnosc ASC"
				+ (offset != null ? " OFFSET ?" : "")
				+ (limit != null ? " LIMIT ?" : "");

		try (Connection conn = DataSource.getConnection();
				PreparedStatement prepStmt = conn.prepareStatement(query)) {

			int i = 1;
			if (offset != null) {
				prepStmt.setInt(i, offset);
				i++;
			}
			if (limit != null) {
				prepStmt.setInt(i, limit);
			}

			try (ResultSet rs = prepStmt.executeQuery()) {
				while (rs.next()) {
					Zadanie zadanie = new Zadanie.Builder()
							.zadanie_id(rs.getInt("zadanie_id"))
							.nazwa(rs.getString("nazwa"))
							.opis(rs.getString("opis"))
							.kolejnosc(rs.getInt("kolejnosc"))
							.dataczas_utworzenia(rs.getObject(
									"dataczas_utworzenia", LocalDateTime.class))
							.projekt_id(rs.getInt("projekt_id")).build();
					zadania.add(zadanie);
				}
			}
		} catch (SQLException e) {
			throw new RuntimeException(e);
		}
		return zadania;
	}

	@Override
	public List<Zadanie> getZadanieByProjektId(Integer projektId,
			Integer offset, Integer limit) {
		List<Zadanie> zadania = new ArrayList<>();

		String query = "SELECT * FROM zadanie WHERE projekt_id = ? ORDER BY kolejnosc ASC"
				+ (offset != null ? " OFFSET ?" : "")
				+ (limit != null ? " LIMIT ?" : "");

		try (Connection conn = DataSource.getConnection();
				PreparedStatement prepStmt = conn.prepareStatement(query)) {

			int i = 1;
			prepStmt.setInt(i++, projektId);
			if (offset != null) {
				prepStmt.setInt(i, offset);
				i++;
			}
			if (limit != null) {
				prepStmt.setInt(i, limit);
			}

			try (ResultSet rs = prepStmt.executeQuery()) {
				while (rs.next()) {
					Zadanie zadanie = new Zadanie.Builder()
							.zadanie_id(rs.getInt("zadanie_id"))
							.nazwa(rs.getString("nazwa"))
							.opis(rs.getString("opis"))
							.kolejnosc(rs.getInt("kolejnosc"))
							.dataczas_utworzenia(rs.getObject(
									"dataczas_utworzenia", LocalDateTime.class))
							.projekt_id(rs.getInt("projekt_id")).build();
					zadania.add(zadanie);
				}
			}
		} catch (SQLException e) {
			throw new RuntimeException(e);
		}
		return zadania;

	}

}
