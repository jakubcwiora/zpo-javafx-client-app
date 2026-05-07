package com.zadanie.controller;

import java.util.ArrayList;
import java.util.List;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Optional;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.zadanie.dao.ZadanieDAO;
import com.zadanie.model.Zadanie;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar.ButtonData;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.util.Callback;
import javafx.util.StringConverter;

public class ZadanieController {
	private static final Logger logger = LoggerFactory
			.getLogger(ZadanieController.class);

	private static final DateTimeFormatter dateFormatter = DateTimeFormatter
			.ofPattern("yyyy-MM-dd");
	private static final DateTimeFormatter dateTimeFormater = DateTimeFormatter
			.ofPattern("yyyy-MM-dd HH:mm:ss");

	private ExecutorService wykonawca;

	private ZadanieDAO zadanieDAO;
	private Integer targetProjectId;

	@FXML
	private TableView<Zadanie> tblZadanie;
	@FXML
	private TableColumn<Zadanie, Integer> colId;
	@FXML
	private TableColumn<Zadanie, String> colNazwa;
	@FXML
	private TableColumn<Zadanie, String> colOpis;
	@FXML
	private TableColumn<Zadanie, LocalDateTime> colDataCzasUtworzenia;
	@FXML
	private TableColumn<Zadanie, Void> colEdit;

	@FXML
	private Button btnDodaj;

	@FXML
	private void onActionBtnDodaj(ActionEvent event) {
		// Create a new Zadanie with the projekt_id already set
		Zadanie noweZadanie = new Zadanie();
		noweZadanie.setProjekt_id(targetProjectId);
		//TODO MAKE SURE THAT KOLEJNOŚĆ UNIQUENESS IS NOT VIOLATED
		//- run updates on db when overriting
		//- display the first available kolejnosc

		// Call the existing edit method which will handle adding new tasks
		edytujZadanie(noweZadanie);
	}

	@FXML
	private Label lblProjektId;

	private ObservableList<Zadanie> zadania;

	public ZadanieController(ZadanieDAO zadanieDAO, Integer projektId) {
		this.zadanieDAO = zadanieDAO;
		this.targetProjectId = projektId;
		this.wykonawca = Executors.newFixedThreadPool(1);
	}

	@FXML
	public void initialize() { // Metoda automatycznie wywoływana przez JavaFX
								// zaraz po wstrzyknięciu
		lblProjektId.setText("Zadania dla projektu: " + targetProjectId);

		colId.setCellValueFactory(
				new PropertyValueFactory<Zadanie, Integer>("zadanie_id"));
		colNazwa.setCellValueFactory(
				new PropertyValueFactory<Zadanie, String>("nazwa"));
		colOpis.setCellValueFactory(
				new PropertyValueFactory<Zadanie, String>("opis"));
		colDataCzasUtworzenia.setCellValueFactory(
				new PropertyValueFactory<Zadanie, LocalDateTime>(
						"dataczas_utworzenia"));

		colDataCzasUtworzenia.setCellFactory(
				column -> new TableCell<Zadanie, LocalDateTime>() {
					@Override
					protected void updateItem(LocalDateTime item,
							boolean empty) {
						super.updateItem(item, empty);
						if (item == null || empty) {
							setText(null);
						} else {
							setText(dateTimeFormater.format(item));
						}
					}
				});
		colEdit.setCellFactory(column -> new TableCell<Zadanie, Void>() {
			private final GridPane pane;
			{ // Blok inicjalizujący w anonimowej klasie wewnętrznej
				Button btnEdit = new Button("Edycja");
				Button btnRemove = new Button("Usuń");

				btnEdit.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
				btnRemove.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
				btnEdit.setOnAction(event -> {
					edytujZadanie(getCurrentZadanie());
				});
				btnRemove.setOnAction(event -> {
					// TODO wywoływać metodę usunProjekt(getCurrentProjekt());
					// po jej utworzeniu

					usunZadanie(getCurrentZadanie());
				});

				pane = new GridPane();
				pane.setAlignment(Pos.CENTER);
				pane.setHgap(10);
				pane.setVgap(10);
				pane.setPadding(new Insets(5, 5, 5, 5));
				pane.add(btnEdit, 0, 1);
				pane.add(btnRemove, 0, 2);
			}

			@Override
			protected void updateItem(Void item, boolean empty) {
				super.updateItem(item, empty);
				if (empty) {
					setGraphic(null);
				} else {
					setGraphic(pane);
				}
			}

			private Zadanie getCurrentZadanie() {
				int index = this.getTableRow().getIndex();
				return this.getTableView().getItems().get(index);
			}

			private void usunZadanie(Zadanie currentZadanie) {
				Alert confirmDialog = new Alert(AlertType.CONFIRMATION);
				confirmDialog.setTitle("Usunięcie zadania");
				confirmDialog
						.setHeaderText("Czy napewno chcesz usunąć zadanie?");
				confirmDialog
						.setContentText("Zadanie: " + currentZadanie.getNazwa()
								+ "\nTa operacja jest nieodwracalna");

				Optional<ButtonType> result = confirmDialog.showAndWait();

				if (result.isPresent() && result.get() == ButtonType.OK) {
					wykonawca.execute(() -> {
						try {
							zadanieDAO.deleteZadanie(
									currentZadanie.getZadanie_id());

							Platform.runLater(() -> {
								tblZadanie.getItems().remove(currentZadanie);

								Alert successDialog = new Alert(
										AlertType.INFORMATION);
								successDialog.setTitle("Sukces");
								successDialog.setHeaderText("Zadanie usunięte");
								successDialog.setContentText(
										"Zadanie:" + currentZadanie.getNazwa()
												+ " zostało usunięte");
								successDialog.showAndWait();
							});
						} catch (RuntimeException e) {
							String errMsg = "Błąd podczas usuwania projektu!";
							logger.error(errMsg, e);
							String errDetails = e.getCause() != null
									? e.getMessage() + "\n"
											+ e.getCause().getMessage()
									: e.getMessage();
							Platform.runLater(() -> {
								showError(errMsg, errDetails);
							});
						}
					});
				}
			}

		});

		zadania = FXCollections.observableArrayList();

		tblZadanie.setItems(zadania);

		tblZadanie.setColumnResizePolicy(
				TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

		wykonawca.execute(() -> loadZadania(targetProjectId));
	}

	private void loadZadania(Integer projektId) {
		try {
			final List<Zadanie> zadanieList = new ArrayList<>();
			zadanieList.addAll(
					zadanieDAO.getZadanieByProjektId(projektId, null, null));

			Platform.runLater(() -> {
				zadania.clear();
				zadania.addAll(zadanieList);
			});
		} catch (RuntimeException e) {
			String errMsg = "Błąd podczas pobierania listy projektów.";
			logger.error(errMsg, e);
			String errDetails = e.getCause() != null
					? e.getMessage() + "\n" + e.getCause().getMessage()
					: e.getMessage();
			Platform.runLater(() -> showError(errMsg, errDetails));
		}
	}

	private void edytujZadanie(Zadanie zadanie) {
		Dialog<Zadanie> dialog = new Dialog<>();
		dialog.setTitle("Edycja");
		if (zadanie.getZadanie_id() != null) {
			dialog.setHeaderText("Edycja danych zadania");
		} else {
			dialog.setHeaderText("Dodawanie zadania");
		}
		dialog.setResizable(true);

		// Create labels
		Label lblId = getRightLabel("Id: ");
		Label lblNazwa = getRightLabel("Nazwa: ");
		Label lblOpis = getRightLabel("Opis: ");
		Label lblKolejnosc = getRightLabel("Kolejność: ");
		Label lblDataCzasUtworzenia = getRightLabel("Data utworzenia: ");

		// Create read-only fields
		Label txtId = new Label();
		if (zadanie.getZadanie_id() != null)
			txtId.setText(zadanie.getZadanie_id().toString());

		Label txtDataUtworzenia = new Label();
		if (zadanie.getDataczas_utworzenia() != null)
			txtDataUtworzenia.setText(
					dateTimeFormater.format(zadanie.getDataczas_utworzenia()));

		// Create editable fields
		TextField txtNazwa = new TextField();
		if (zadanie.getNazwa() != null)
			txtNazwa.setText(zadanie.getNazwa());

		TextArea txtOpis = new TextArea();
		txtOpis.setPrefRowCount(4);
		txtOpis.setPrefColumnCount(30);
		txtOpis.setWrapText(true);
		if (zadanie.getOpis() != null)
			txtOpis.setText(zadanie.getOpis());

		TextField txtKolejnosc = new TextField();
		if (zadanie.getKolejnosc() != null)
			txtKolejnosc.setText(zadanie.getKolejnosc().toString());

		// Create grid layout
		GridPane grid = new GridPane();
		grid.setHgap(10);
		grid.setVgap(10);
		grid.setPadding(new Insets(5, 5, 5, 5));
		grid.add(lblId, 0, 0);
		grid.add(txtId, 1, 0);
		grid.add(lblDataCzasUtworzenia, 0, 1);
		grid.add(txtDataUtworzenia, 1, 1);
		grid.add(lblNazwa, 0, 2);
		grid.add(txtNazwa, 1, 2);
		grid.add(lblOpis, 0, 3);
		grid.add(txtOpis, 1, 3);
		grid.add(lblKolejnosc, 0, 4);
		grid.add(txtKolejnosc, 1, 4);
		dialog.getDialogPane().setContent(grid);

		// Add buttons
		ButtonType buttonTypeOk = new ButtonType("Zapisz", ButtonData.OK_DONE);
		ButtonType buttonTypeCancel = new ButtonType("Anuluj",
				ButtonData.CANCEL_CLOSE);
		dialog.getDialogPane().getButtonTypes().add(buttonTypeOk);
		dialog.getDialogPane().getButtonTypes().add(buttonTypeCancel);

		// Set result converter
		dialog.setResultConverter(new Callback<ButtonType, Zadanie>() {
			@Override
			public Zadanie call(ButtonType buttonType) {
				if (buttonType == buttonTypeOk) {
					zadanie.setNazwa(txtNazwa.getText().trim());
					zadanie.setOpis(txtOpis.getText().trim());

					// Parse kolejnosc
					try {
						if (!txtKolejnosc.getText().trim().isEmpty()) {
							zadanie.setKolejnosc(Integer
									.parseInt(txtKolejnosc.getText().trim()));
						}
					} catch (NumberFormatException e) {
						logger.warn("Invalid kolejnosc value");
					}

					// Ensure projekt_id is set
					zadanie.setProjekt_id(targetProjectId);

					return zadanie;
				}
				return null;
			}
		});

		// Show dialog and handle result
		Optional<Zadanie> result = dialog.showAndWait();
		if (result.isPresent()) {
			wykonawca.execute(() -> {
				try {
					zadanieDAO.setZadanie(result.get());
					Platform.runLater(() -> {
						if (tblZadanie.getItems().contains(result.get())) {
							tblZadanie.refresh();
						} else {
							tblZadanie.getItems().add(0, result.get());
						}
						Alert successDialog = new Alert(AlertType.INFORMATION);
						successDialog.setTitle("Sukces");
						successDialog.setHeaderText("Zadanie zapisane");
						successDialog.setContentText(
								"Zadanie: " + result.get().getNazwa()
										+ " zostało zapisane");
						successDialog.showAndWait();
					});
				} catch (RuntimeException e) {
					String errMsg = "Błąd podczas zapisywania zadania!";
					logger.error(errMsg, e);
					String errDetails = e.getCause() != null
							? e.getMessage() + "\n" + e.getCause().getMessage()
							: e.getMessage();
					Platform.runLater(() -> {
						showError(errMsg, errDetails);
					});
				}
			});
		}
	}

	private Label getRightLabel(String text) {
		Label lbl = new Label(text);
		lbl.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
		lbl.setAlignment(Pos.CENTER_RIGHT);
		return lbl;
	}

	private void showError(String header, String content) {
		Alert alert = new Alert(AlertType.ERROR);
		alert.setTitle("Błąd");
		alert.setHeaderText(header);
		alert.setContentText(content);
		alert.showAndWait();
	}

	public void shutdown() {
		// Wystarczyłoby tylko samo wywołanie metody wykonawca.shutdownNow(),
		// ale można również, tak jak poniżej,
		// zaimplementować wersję z oczekiwaniem na zakończenie wszystkich zadań
		// wykonywanych w puli wątków.
		if (wykonawca != null) {
			wykonawca.shutdown();
			try {
				if (!wykonawca.awaitTermination(5, TimeUnit.SECONDS))
					wykonawca.shutdownNow();
			} catch (InterruptedException e) {
				wykonawca.shutdownNow();
			}
		}
	}

}
