package com.zadanie.dao;

import java.time.LocalDate;
import java.util.List;

import com.zadanie.model.Zadanie;

public interface ZadanieDAO {
	Zadanie getZadanie(Integer zadanieId);

	void setZadanie(Zadanie zadanie);

	void deleteZadanie(Integer zadanieId);

	List<Zadanie> getZadania(Integer offset, Integer limit);
	
	List<Zadanie> getZadanieByProjektId(Integer projektId, Integer offset, Integer limit);
	
	
}
