package hu.szatomi.votes;

import javafx.application.Platform;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.util.StringConverter;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class VotesController {
    @FXML
    private TableView<Vote> votesTableView;
    @FXML
    private TableColumn<Vote, String> idColumn;
    @FXML
    private TableColumn<Vote, String> firstNameColumn;
    @FXML
    private TableColumn<Vote, String> lastNameColumn;
    @FXML
    private TableColumn<Vote, LocalDate> birthdayColumn;
    @FXML
    private TableColumn<Vote, String> addressColumn;
    @FXML
    private TableColumn<Vote, String> partyColumn;
    @FXML
    private TextField nameField;
    @FXML
    private ComboBox<String> partyComboBox;
    @FXML
    private DatePicker fromDatePicker;
    @FXML
    private DatePicker toDatePicker;
    @FXML
    private Label errorLabel;
    @FXML
    private Label displayedLabel;
    @FXML
    private Label tiszaLabel;
    @FXML
    private Label fideszLabel;
    @FXML
    private Label miHazankLabel;
    @FXML
    private Label averageAgeLabel;
    @FXML
    private Label youngestLabel;
    @FXML
    private Label oldestLabel;
    @FXML
    private Label townLabel;

    private final FilteredList<Vote> filtered =
            new FilteredList<>(FXCollections.observableArrayList(VotesData.votes), vote -> true);
    private final SortedList<Vote> sorted = new SortedList<>(filtered);

    @FXML
    private void initialize() {
        idColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getId()));
        firstNameColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getFirstName()));
        lastNameColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getLastName()));
        birthdayColumn.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().getBirthday()));
        addressColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getAddress()));
        partyColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getVotedParty()));

        sorted.comparatorProperty().bind(votesTableView.comparatorProperty());
        votesTableView.setItems(sorted);

        partyComboBox.getItems().setAll(VoteFilter.ALL_PARTIES, "TISZA", "FIDESZ", "Mi Hazánk");
        partyComboBox.setValue(VoteFilter.ALL_PARTIES);
        setDateFormat(fromDatePicker);
        setDateFormat(toDatePicker);

        updateSummary();
    }

    @FXML
    private void onApply() {
        LocalDate from;
        LocalDate to;

        try {
            from = readDate(fromDatePicker);
            to = readDate(toDatePicker);
        } catch (DateTimeParseException e) {
            errorLabel.setText("Validation error: write dates as YYYY-MM-DD.");
            return;
        }

        if (!VoteFilter.isValidRange(from, to)) {
            errorLabel.setText("Validation error: the \"To\" date must not be earlier than the \"From\" date.");
            return;
        }

        errorLabel.setText("");
        filtered.setPredicate(VoteFilter.create(nameField.getText(), partyComboBox.getValue(), from, to));
        updateSummary();
    }

    @FXML
    private void onReset() {
        nameField.clear();
        partyComboBox.setValue(VoteFilter.ALL_PARTIES);
        clearDate(fromDatePicker);
        clearDate(toDatePicker);
        errorLabel.setText("");
        filtered.setPredicate(vote -> true);
        updateSummary();
    }

    @FXML
    private void onClose() {
        Platform.exit();
    }

    @FXML
    private void onAbout() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, "Votes: filtering and summarizing voter records.");
        alert.setHeaderText("About");
        alert.showAndWait();
    }

    private void setDateFormat(DatePicker picker) {
        picker.setConverter(new StringConverter<>() {
            @Override
            public String toString(LocalDate date) {
                return date == null ? "" : date.toString();
            }

            @Override
            public LocalDate fromString(String text) {
                return text == null || text.isBlank() ? null : LocalDate.parse(text.strip());
            }
        });
    }

    private LocalDate readDate(DatePicker picker) {
        LocalDate date = picker.getConverter().fromString(picker.getEditor().getText());
        picker.setValue(date);
        return date;
    }

    private void clearDate(DatePicker picker) {
        picker.setValue(null);
        picker.getEditor().clear();
    }

    private void updateSummary() {
        VoteSummary summary = new VoteSummary(sorted, LocalDate.now());

        displayedLabel.setText("Displayed: " + summary.displayed());
        tiszaLabel.setText("TISZA: " + summary.party("TISZA"));
        fideszLabel.setText("FIDESZ: " + summary.party("FIDESZ"));
        miHazankLabel.setText("Mi Hazánk: " + summary.party("Mi Hazánk"));
        averageAgeLabel.setText("Average age: " + summary.averageAge());
        youngestLabel.setText("Youngest: " + summary.youngest());
        oldestLabel.setText("Oldest: " + summary.oldest());
        townLabel.setText("Most common town: " + summary.mostCommonTown());
    }
}
