 package com.project.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

import com.project.datasource.DataSource;
import com.project.model.Projekt;

public class ProjektDAOImpl implements ProjektDAO {
	@Override
	public Projekt getProjekt(Integer projektId) {
		String query = "SELECT * FROM projekt WHERE projekt_id = ?";
		Projekt projekt = new Projekt();
		try (Connection conn = DataSource.getConnection();
				PreparedStatement prepStmt = conn.prepareStatement(query)) {
			prepStmt.setInt(1, projektId);
			try (ResultSet rs = prepStmt.executeQuery()) {
				if (rs.next()) {
					projekt.setProjekt_id(rs.getInt("projekt_id"));
					projekt.setNazwa(rs.getString("nazwa"));
					projekt.setOpis(rs.getString("opis"));
					projekt.setData_oddania(
							rs.getObject("data_oddania", LocalDate.class));
					projekt.setDataczas_utworzenia(rs.getObject(
							"dataczas_utworzenia", LocalDateTime.class));

				}
			}
		} catch (SQLException e) {
			throw new RuntimeException(e);
		}
		return projekt;
	}

	@Override
	public List<Projekt> getProjekty(Integer offset, Integer limit) {
		List<Projekt> projekty = new ArrayList<>();

		String query = "SELECT * FROM projekt ORDER BY dataczas_utworzenia DESC"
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
					Projekt projekt = new Projekt();
					projekt.setProjekt_id(rs.getInt("projekt_id"));
					projekt.setNazwa(rs.getString("nazwa"));
					projekt.setOpis(rs.getString("opis"));
					projekt.setData_oddania(
							rs.getObject("data_oddania", LocalDate.class));
					projekt.setDataczas_utworzenia(rs.getObject(
							"dataczas_utworzenia", LocalDateTime.class));
					projekty.add(projekt);
				}
			}
		} catch (SQLException e) {
			throw new RuntimeException(e);
		}
		return projekty;
	}

	@Override
	public List<Projekt> getProjektyWhereNazwaLike(String nazwa, Integer offset,
			Integer limit) {
		List<Projekt> projekty = new ArrayList<>();

		String query = "SELECT * FROM projekt WHERE nazwa LIKE ?"
				+ " ORDER BY dataczas_utworzenia DESC"
				+ (offset != null ? " OFFSET ?" : "")
				+ (limit != null ? " LIMIT ?" : "");

		try (Connection conn = DataSource.getConnection();
				PreparedStatement prepStmt = conn.prepareStatement(query)) {

			prepStmt.setString(1, "%" + nazwa + "%");
			int i = 2;
			if (offset != null) {
				prepStmt.setInt(i, offset);
				i++;
			}
			if (limit != null) {
				prepStmt.setInt(i, limit);
			}

			try (ResultSet rs = prepStmt.executeQuery()) {
				while (rs.next()) {
					Projekt projekt = new Projekt();
					projekt.setProjekt_id(rs.getInt("projekt_id"));
					projekt.setNazwa(rs.getString("nazwa"));
					projekt.setOpis(rs.getString("opis"));
					projekt.setData_oddania(
							rs.getObject("data_oddania", LocalDate.class));
					projekt.setDataczas_utworzenia(rs.getObject(
							"dataczas_utworzenia", LocalDateTime.class));
					projekty.add(projekt);
				}
			}
		} catch (SQLException e) {
			throw new RuntimeException(e);
		}
		return projekty;
	}

	public List<Projekt> getProjektyWhereDataOddaniaIs(LocalDate dataOddania,
			Integer offset, Integer limit) {
		List<Projekt> projekty = new ArrayList<>();

		String query = "SELECT * FROM projekt WHERE data_oddania = ?"
				+ " ORDER BY dataczas_utworzenia DESC"
				+ (offset != null ? " OFFSET ?" : "")
				+ (limit != null ? " LIMIT ?" : "");

		try (Connection conn = DataSource.getConnection();
				PreparedStatement prepStmt = conn.prepareStatement(query)) {

			prepStmt.setObject(1, dataOddania);
			int i = 2;
			if (offset != null) {
				prepStmt.setInt(i, offset);
				i++;
			}
			if (limit != null) {
				prepStmt.setInt(i, limit);
			}

			try (ResultSet rs = prepStmt.executeQuery()) {
				while (rs.next()) {
					Projekt projekt = new Projekt();
					projekt.setProjekt_id(rs.getInt("projekt_id"));
					projekt.setNazwa(rs.getString("nazwa"));
					projekt.setOpis(rs.getString("opis"));
					projekt.setData_oddania(
							rs.getObject("data_oddania", LocalDate.class));
					projekt.setDataczas_utworzenia(rs.getObject(
							"dataczas_utworzenia", LocalDateTime.class));
					projekty.add(projekt);
				}
			}
		} catch (SQLException e) {
			throw new RuntimeException(e);
		}
		return projekty;
	}

	@Override
	public void setProjekt(Projekt projekt) {
		boolean isInsert = projekt.getProjekt_id() == null;
		String query = isInsert
				? "INSERT INTO projekt(nazwa, opis, dataczas_utworzenia, data_oddania) VALUES(?, ?, ?, ?)"
				: " UPDATE projekt SET nazwa = ?, opis = ?, dataczas_utworzenia = ?, data_oddania = ? "
						+ "WHERE projekt_id = ?";
		try (Connection conn = DataSource.getConnection();
				PreparedStatement prepStmt = conn.prepareStatement(query,
						Statement.RETURN_GENERATED_KEYS)) {

			prepStmt.setString(1, projekt.getNazwa());
			prepStmt.setString(2, projekt.getOpis());
			prepStmt.setObject(3, projekt.getDataczas_utworzenia());
			prepStmt.setObject(4, projekt.getData_oddania());
			if (isInsert == false)
				prepStmt.setInt(5, projekt.getProjekt_id());

			int liczbaDodanychWierszy = prepStmt.executeUpdate();
			if (isInsert && liczbaDodanychWierszy > 0) {
				ResultSet keys = prepStmt.getGeneratedKeys();
				if (keys.next()) {
					projekt.setProjekt_id(keys.getInt(1));
				}
				keys.close();
			}
		} catch (SQLException e) {
			throw new RuntimeException(e);
		}
	}

	@Override
	public void deleteProjekt(Integer projektId) {
		String query = "DELETE FROM projekt WHERE projekt_id = ?";
		try (Connection conn = DataSource.getConnection();
				PreparedStatement prepStmt = conn.prepareStatement(query)) {
			prepStmt.setInt(1, projektId);
			prepStmt.executeUpdate();
		} catch (SQLException e) {
			throw new RuntimeException(e);
		}
	}

	@Override
	public int getRowsNumber() {
		String query = "SELECT COUNT(projekt_id) FROM projekt";
		try (Connection conn = DataSource.getConnection();
				Statement stmt = conn.createStatement();
				ResultSet rs = stmt.executeQuery(query)) {
			if (rs.next()) {
				return rs.getInt(1);
			}
		} catch (SQLException e) {
			throw new RuntimeException(e);
		}
		return 0;
	}

	@Override
	public int getRowsNumberWhereNazwaLike(String nazwa) {
		String query = "SELECT COUNT(projekt_id) FROM projekt WHERE nazwa LIKE ?";
		try (Connection conn = DataSource.getConnection();
				PreparedStatement prepStmt = conn.prepareStatement(query)) {
			prepStmt.setString(1, "%" + nazwa + "%");
			try (ResultSet rs = prepStmt.executeQuery()) {
				if (rs.next()) {
					return rs.getInt(1);
				}
			}
		} catch (SQLException e) {
			throw new RuntimeException(e);
		}
		return 0;
	}

	@Override
	public int getRowsNumberWhereDataOddaniaIs(LocalDate dataOddania) {
		String query = "SELECT COUNT(projekt_id) FROM projekt WHERE data_oddania = ?";
		try (Connection conn = DataSource.getConnection();
				PreparedStatement prepStmt = conn.prepareStatement(query)) {
			prepStmt.setObject(1, dataOddania);
			try (ResultSet rs = prepStmt.executeQuery()) {
				if (rs.next()) {
					return rs.getInt(1);
				}
			}
		} catch (SQLException e) {
			throw new RuntimeException(e);
		}
		return 0;
	}

}
