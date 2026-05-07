package com.project.controller;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.project.dao.ProjektDAO;
import com.project.model.Projekt;
import com.zadanie.controller.ZadanieController;
import com.zadanie.dao.ZadanieDAO;
import com.zadanie.dao.ZadanieDAOImpl;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar.ButtonData;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;
import javafx.util.Callback;
import javafx.util.StringConverter;

public class ProjectController {
	private static final Logger logger = LoggerFactory
			.getLogger(ProjectController.class);
//Zmienne do obsługi stronicowania i wyszukiwania 
	private String search4;
	private Integer pageNo;
	private Integer pageSize;
	private Integer totalProjects = 0;

	private static final DateTimeFormatter dateFormatter = DateTimeFormatter
			.ofPattern("yyyy-MM-dd");
	private static final DateTimeFormatter dateTimeFormater = DateTimeFormatter
			.ofPattern("yyyy-MM-dd HH:mm:ss");

	private ExecutorService wykonawca;
	private ProjektDAO projektDAO;
	private ZadanieDAO zadanieDAO;

	public ProjectController(ProjektDAO projektDAO) {
		this.projektDAO = projektDAO;
		this.zadanieDAO = new ZadanieDAOImpl();
		wykonawca = Executors.newFixedThreadPool(1);// W naszej aplikacji
													// wystarczy jeden wątek do
													// pobierania
													// danych. Przekazanie
													// większej liczby takich
													// zadań do puli
	} // jednowątkowej powoduje ich kolejkowanie i sukcesywne
		// wykonywanie.

//Automatycznie wstrzykiwane komponenty GUI 
	@FXML
	private Label pageLabel;
	@FXML
	private ChoiceBox<Integer> cbPageSizes;
	@FXML
	private TableView<Projekt> tblProjekt;
	@FXML
	private TableColumn<Projekt, Integer> colId;
	@FXML
	private TableColumn<Projekt, String> colNazwa;
	@FXML
	private TableColumn<Projekt, String> colOpis;
	@FXML
	private TableColumn<Projekt, LocalDateTime> colDataCzasUtworzenia;
	@FXML
	private TableColumn<Projekt, LocalDate> colDataOddania;
	@FXML
	private TextField txtSzukaj;
	@FXML
	private Button btnDalej;
	@FXML
	private Button btnWstecz;
	@FXML
	private Button btnPierwsza;
	@FXML
	private Button btnOstatnia;

	private ObservableList<Projekt> projekty;

	@FXML
	public void initialize() { // Metoda automatycznie wywoływana przez JavaFX
								// zaraz po wstrzyknięciu
		search4 = ""; // wszystkich komponentów. Uwaga! Wszelkie modyfikacje
						// komponentów
		pageNo = 0; // (np. cbPageSizes) trzeba realizować wewnątrz tej metody.
					// Nigdy
		pageSize = 10; // nie używaj do tego celu konstruktora.

		cbPageSizes.getItems().addAll(5, 10, 20, 50, 100);
		cbPageSizes.setValue(pageSize);

		cbPageSizes.setOnAction(event -> {
			pageSize = cbPageSizes.getValue();
			pageNo = 0; // Reset to first page
			wykonawca.execute(() -> loadPage(search4, pageNo, pageSize));
		});

		colId.setCellValueFactory(
				new PropertyValueFactory<Projekt, Integer>("projekt_id"));
		colNazwa.setCellValueFactory(
				new PropertyValueFactory<Projekt, String>("nazwa"));
		colOpis.setCellValueFactory(
				new PropertyValueFactory<Projekt, String>("opis"));
		colDataCzasUtworzenia.setCellValueFactory(
				new PropertyValueFactory<Projekt, LocalDateTime>(
						"dataczas_utworzenia"));
		colDataOddania.setCellValueFactory(
				new PropertyValueFactory<Projekt, LocalDate>("data_oddania"));

		colDataOddania
				.setCellFactory(column -> new TableCell<Projekt, LocalDate>() {
					@Override
					protected void updateItem(LocalDate item, boolean empty) {
						super.updateItem(item, empty);
						if (item == null || empty) {
							setText(null);
						} else {
							setText(dateFormatter.format(item));
						}
					}
				});

		colDataCzasUtworzenia.setCellFactory(
				column -> new TableCell<Projekt, LocalDateTime>() {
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

		TableColumn<Projekt, Void> colEdit = new TableColumn<>("Edycja");
		colEdit.setCellFactory(column -> new TableCell<Projekt, Void>() {
			private final GridPane pane;
			{ // Blok inicjalizujący w anonimowej klasie wewnętrznej
				Button btnEdit = new Button("Edycja");
				Button btnRemove = new Button("Usuń");
				Button btnTask = new Button("Zadania");
				btnEdit.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
				btnRemove.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
				btnTask.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
				btnEdit.setOnAction(event -> {
					edytujProjekt(getCurrentProjekt());
				});
				btnRemove.setOnAction(event -> {
					// TODO wywoływać metodę usunProjekt(getCurrentProjekt());
					// po jej utworzeniu

					usunProjekt(getCurrentProjekt());
				});
				btnTask.setOnAction(event -> {
					// TODO wywoływać metodę
					// openZadanieFrame(getCurrentProjekt()); po jej utworzeniu

					Projekt currentProject = getCurrentProjekt();
					openZadanieFrame(currentProject.getProjekt_id());
				});
				pane = new GridPane();
				pane.setAlignment(Pos.CENTER);
				pane.setHgap(10);
				pane.setVgap(10);
				pane.setPadding(new Insets(5, 5, 5, 5));
				pane.add(btnTask, 0, 0);
				pane.add(btnEdit, 0, 1);
				pane.add(btnRemove, 0, 2);
			}

			private Projekt getCurrentProjekt() {
				int index = this.getTableRow().getIndex();
				return this.getTableView().getItems().get(index);
			}

			private void usunProjekt(Projekt currentProjekt) {
				// TODO Auto-generated method stub

				// Step 1. Create and display the dialog
				Alert confirmDialog = new Alert(AlertType.CONFIRMATION);
				confirmDialog.setTitle("Usunięcie projektu");
				confirmDialog
						.setHeaderText("Czy napewno chcesz usunąć projekt?");
				confirmDialog
						.setContentText("Projekt:" + currentProjekt.getNazwa()
								+ "\nTa operacja jest nieodwracalna");

				Optional<ButtonType> result = confirmDialog.showAndWait();

				// Step 2 Check user input
				if (result.isPresent() && result.get() == ButtonType.OK) {
					wykonawca.execute(() -> {
						try {
							// Delete from the database
							projektDAO.deleteProjekt(
									currentProjekt.getProjekt_id());

							Platform.runLater(() -> {
								tblProjekt.getItems().remove(currentProjekt);

								Alert successDialog = new Alert(
										AlertType.INFORMATION);
								successDialog.setTitle("Sukces");
								successDialog.setHeaderText("Projekt usunięty");
								successDialog.setContentText(
										"Projekt:" + currentProjekt.getNazwa()
												+ " został usunięty");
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

			@Override
			protected void updateItem(Void item, boolean empty) {
				super.updateItem(item, empty);
				setGraphic(empty ? null : pane);
			}

			private void openZadanieFrame(Integer projektId) {
				try {
					FXMLLoader loader = new FXMLLoader(
							getClass().getResource("/fxml/ZadanieFrame.fxml"));

					// Create controller and pass the projekt_id
					ZadanieController zadanieController = new ZadanieController(
							zadanieDAO, projektId);
					loader.setController(zadanieController);

					Parent root = loader.load();
					Stage stage = new Stage();
					stage.setTitle("Zadania");
					stage.setScene(new Scene(root));
					stage.show();
				} catch (IOException e) {
					logger.error("Error loading ZadanieFrame", e);
					showError("Błąd", "Nie można otworzyć okna zadań");
				}
			}
		});

		// Dodanie kolumny do tabeli
		tblProjekt.getColumns().add(colEdit);

		// Ustawienie względnej szerokości poszczególnych kolumn (chodzi o
		// proporcje)
		colId.setMaxWidth(5000);
		colNazwa.setMaxWidth(10000);
		colOpis.setMaxWidth(10000);
		colDataCzasUtworzenia.setMaxWidth(9000);
		colDataOddania.setMaxWidth(7000);
		colEdit.setMaxWidth(7000);
		colEdit.setPrefWidth(120);

		projekty = FXCollections.observableArrayList();

		// Powiązanie tabeli z listą typu ObservableList przechowującą projekty

		tblProjekt.setItems(projekty);

		tblProjekt.setColumnResizePolicy(
				TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

		wykonawca.execute(() -> loadPage(search4, pageNo, pageSize));
	}

	private void loadPage(String search4, Integer pageNo, Integer pageSize) {
		/*
		 * TODO Tutaj można sprawdzać za pomocą wyrażeń regularnych, czy search4
		 * jest nazwą, datą czy też identyfikatorem i wtedy wywoływać
		 * odpowiednią metodę z projektDAO tj. getProjektyWhereNazwaLike,
		 * getProjektyWhereDataOddaniaIs lub getProjekt, np.: if
		 * (search4.matches("[0-9]+")) { //IDENTYFIKATOR }else if
		 * (search4.matches(
		 * "^[0-9]{4}-(0[1-9]|1[0-2])-(0[1-9]|[12][0-9]|3[01])$")) { //DATA
		 * }else { //NAZWA }
		 */
		try {
			final List<Projekt> projektList = new ArrayList<>();
			if (search4 != null && !search4.isEmpty()) {
				if (search4.matches("[0-9]+")) {
					// Searching by ID
					try {
						Integer projektId = Integer.parseInt(search4);
						Projekt projekt = projektDAO.getProjekt(projektId);
						if (projekt != null) {
							projektList.add(projekt);
							totalProjects = 1;
						}
					} catch (NumberFormatException e) {
						logger.warn("Invalid project ID: " + search4);
					}
				} else if (search4.matches(
						"^[0-9]{4}-(0[1-9]|1[0-2])-(0[1-9]|[12][0-9]|3[01])$")) {
					// Searching by Date
					try {
						LocalDate dataOddania = LocalDate.parse(search4,
								dateFormatter);
						projektList.addAll(projektDAO
								.getProjektyWhereDataOddaniaIs(dataOddania,
										pageNo * pageSize, pageSize));
						totalProjects = projektDAO
								.getRowsNumberWhereDataOddaniaIs(dataOddania);
					} catch (DateTimeParseException e) {
						logger.warn("Invalid date format: " + search4);
					}

				} else {
					// Searching by name
					projektList.addAll(projektDAO.getProjektyWhereNazwaLike(
							search4, pageNo * pageSize, pageSize));
					totalProjects = projektDAO
							.getRowsNumberWhereNazwaLike(search4);
				}
			} else {
				// When search is empty show all
				projektList.addAll(
						projektDAO.getProjekty(pageNo * pageSize, pageSize));
				totalProjects = projektDAO.getRowsNumber();
			}
			Platform.runLater(() -> {
				projekty.clear();
				projekty.addAll(projektList);
				int totalPages = (totalProjects + pageSize - 1) / pageSize;
				pageLabel.setText(
						"Strona nr. " + (pageNo + 1) + " z " + totalPages);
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

	/** Metoda pomocnicza do prezentowania użytkownikowi informacji o błędach */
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

	// Grupa metod do obsługi przycisków
	@FXML
	private void onActionBtnSzukaj(ActionEvent event) {
		pageNo = 0;

		search4 = txtSzukaj.getText().trim();

		wykonawca.execute(() -> loadPage(search4, pageNo, pageSize));
	}

	@FXML
	private void onActionBtnDalej(ActionEvent event) {
		pageNo++;

		wykonawca.execute(() -> loadPage(search4, pageNo, pageSize));
	}

	@FXML
	private void onActionBtnWstecz(ActionEvent event) {
		if (pageNo > 0) {
			pageNo--;
		}
		wykonawca.execute(() -> loadPage(search4, pageNo, pageSize));
	}

	@FXML
	private void onActionBtnPierwsza(ActionEvent event) {
		pageNo = 0;

		wykonawca.execute(() -> loadPage(search4, pageNo, pageSize));
	}

	@FXML
	private void onActionBtnOstatnia(ActionEvent event) {
		// Calculate last page: (totalProjects - 1) / pageSize
		// e.g., with 300 projects and pageSize 10: (300-1)/10 = 29 (0-indexed)
		if (totalProjects > 0) {
			pageNo = (totalProjects - 1) / pageSize;
		}

		wykonawca.execute(() -> loadPage(search4, pageNo, pageSize));
	}

	@FXML
	private void onActionBtnDodaj(ActionEvent event) {
		edytujProjekt(new Projekt());
	}

	/**
	 * Helper method for onActionButtonDodaj
	 * 
	 * @param projekt
	 */
	private void edytujProjekt(Projekt projekt) {
		Dialog<Projekt> dialog = new Dialog<>();
		dialog.setTitle("Edycja");
		if (projekt.getProjekt_id() != null) {
			dialog.setHeaderText("Edycja danych projektu");
		} else {
			dialog.setHeaderText("Dodawanie projektu");
		}
		dialog.setResizable(true);
		Label lblId = getRightLabel("Id: ");
		Label lblNazwa = getRightLabel("Nazwa: ");
		Label lblOpis = getRightLabel("Opis: ");
		Label lblDataCzasUtworzenia = getRightLabel("Data utworzenia: ");
		Label lblDataOddania = getRightLabel("Data oddania: ");
		Label txtId = new Label();
		if (projekt.getProjekt_id() != null)
			txtId.setText(projekt.getProjekt_id().toString());
		TextField txtNazwa = new TextField();
		if (projekt.getNazwa() != null)
			txtNazwa.setText(projekt.getNazwa());
		TextArea txtOpis = new TextArea();
		txtOpis.setPrefRowCount(6);
		txtOpis.setPrefColumnCount(40);
		txtOpis.setWrapText(true);
		if (projekt.getOpis() != null)
			txtOpis.setText(projekt.getOpis());
		Label txtDataUtworzenia = new Label();
		if (projekt.getDataczas_utworzenia() != null)
			txtDataUtworzenia.setText(
					dateTimeFormater.format(projekt.getDataczas_utworzenia()));

		DatePicker dtDataOddania = new DatePicker();
		dtDataOddania.setPromptText("RRRR-MM-DD");
		dtDataOddania.setConverter(new StringConverter<LocalDate>() {
			@Override
			public String toString(LocalDate date) {
				return date != null ? dateFormatter.format(date) : null;
			}

			@Override
			public LocalDate fromString(String text) {
				return text == null || text.trim().isEmpty() ? null
						: LocalDate.parse(text, dateFormatter);
			}
		});
		dtDataOddania.getEditor().focusedProperty()
				.addListener((obsValue, oldFocus, newFocus) -> {
					if (!newFocus) {
						try {
							dtDataOddania.setValue(dtDataOddania.getConverter()
									.fromString(dtDataOddania.getEditor()
											.getText()));
						} catch (DateTimeParseException e) {
							dtDataOddania.getEditor().setText(
									dtDataOddania.getConverter().toString(
											dtDataOddania.getValue()));
						}
					}
				});

		if (projekt.getData_oddania() != null) {
			dtDataOddania.setValue(projekt.getData_oddania());
		}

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
		grid.add(lblDataOddania, 0, 4);
		grid.add(dtDataOddania, 1, 4);
		dialog.getDialogPane().setContent(grid);

		ButtonType buttonTypeOk = new ButtonType("Zapisz", ButtonData.OK_DONE);
		ButtonType buttonTypeCancel = new ButtonType("Anuluj",
				ButtonData.CANCEL_CLOSE);
		dialog.getDialogPane().getButtonTypes().add(buttonTypeOk);
		dialog.getDialogPane().getButtonTypes().add(buttonTypeCancel);
		dialog.setResultConverter(new Callback<ButtonType, Projekt>() {
			@Override
			public Projekt call(ButtonType butonType) {
				if (butonType == buttonTypeOk) {
					projekt.setNazwa(txtNazwa.getText().trim());
					projekt.setOpis(txtOpis.getText().trim());
					projekt.setData_oddania(dtDataOddania.getValue());
					return projekt;
				}
				return null;
			}
		});

		Optional<Projekt> result = dialog.showAndWait();
		if (result.isPresent()) {
			wykonawca.execute(() -> {
				try {
					projektDAO.setProjekt(projekt);
					Platform.runLater(() -> {
						if (tblProjekt.getItems().contains(projekt)) {
							tblProjekt.refresh();
						} else {
							tblProjekt.getItems().add(0, projekt);
						}
					});
				} catch (RuntimeException e) {
					String errMsg = "Błąd podczas zapisywania danych projektu!";
					logger.error(errMsg, e);
					String errDetails = e.getCause() != null
							? e.getMessage() + "\n" + e.getCause().getMessage()
							: e.getMessage();
					Platform.runLater(() -> showError(errMsg, errDetails));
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
}