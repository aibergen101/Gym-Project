package view;

import java.util.Comparator;
import java.util.Locale;

import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import model.DataObserver;
import model.DataStore;
import model.InvalidMembershipException;
import model.Membership;
import model.UnlimitedMembership;
import model.VisitPackMembership;

/**
 * GUI of module 1: form, table and buttons for memberships.
 *
 * @author TODO_NAME_SURNAME
 */
public class MembershipTab extends Tab implements DataObserver {

    private static final String UNLIMITED = "Unlimited";
    private static final String VISIT_PACK = "Visit pack";

    private final DataStore store = DataStore.getInstance();
    private final ComboBox<String> typeBox = new ComboBox<>();
    private final TextField nameField = new TextField();
    private final TextField ageField = new TextField();
    private final Label amountLabel = new Label("Months:");
    private final TextField amountField = new TextField();
    private final TableView<Membership> table = new TableView<>();
    private final Label totalLabel = new Label();

    public MembershipTab() {
        setText("Memberships");
        setClosable(false);
        createTable();

        Button addButton = new Button("Add");
        addButton.setOnAction(event -> onAdd());
        Button deleteButton = new Button("Delete");
        deleteButton.setOnAction(event -> onDelete());
        HBox buttons = new HBox(10, addButton, deleteButton);

        VBox content = new VBox(10, createForm(), buttons, table, totalLabel);
        content.setPadding(new Insets(10));
        setContent(content);
    }

    private GridPane createForm() {
        typeBox.getItems().addAll(UNLIMITED, VISIT_PACK);
        typeBox.setValue(UNLIMITED);
        // the last field means months or visits, it depends on the selected type
        typeBox.setOnAction(event -> amountLabel.setText(isUnlimited() ? "Months:" : "Visits:"));

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(8);
        form.addRow(0, new Label("Type:"), typeBox);
        form.addRow(1, new Label("Member name:"), nameField);
        form.addRow(2, new Label("Age:"), ageField);
        form.addRow(3, amountLabel, amountField);
        return form;
    }

    private void createTable() {
        TableColumn<Membership, String> typeColumn = new TableColumn<>("Type");
        typeColumn.setCellValueFactory(row -> new SimpleStringProperty(row.getValue().getType()));

        TableColumn<Membership, String> nameColumn = new TableColumn<>("Member name");
        nameColumn.setCellValueFactory(row -> new SimpleStringProperty(row.getValue().getMemberName()));
        nameColumn.setPrefWidth(200);

        TableColumn<Membership, Integer> ageColumn = new TableColumn<>("Age");
        ageColumn.setCellValueFactory(row -> new SimpleObjectProperty<>(row.getValue().getAge()));

        TableColumn<Membership, String> detailsColumn = new TableColumn<>("Details");
        detailsColumn.setCellValueFactory(row -> new SimpleStringProperty(row.getValue().getDetails()));
        detailsColumn.setPrefWidth(180);

        TableColumn<Membership, String> priceColumn = new TableColumn<>("Price");
        priceColumn.setCellValueFactory(row -> new SimpleStringProperty(
                String.format(Locale.US, "%.2f", row.getValue().calculatePrice())));
        // the cells contain text, so tell the table to sort them as numbers
        priceColumn.setComparator(Comparator.comparingDouble(text -> Double.parseDouble(text)));

        table.getColumns().add(typeColumn);
        table.getColumns().add(nameColumn);
        table.getColumns().add(ageColumn);
        table.getColumns().add(detailsColumn);
        table.getColumns().add(priceColumn);
    }

    private boolean isUnlimited() {
        return typeBox.getValue().equals(UNLIMITED);
    }

    private void onAdd() {
        try {
            String name = nameField.getText();
            int age = Integer.parseInt(ageField.getText().trim());
            int amount = Integer.parseInt(amountField.getText().trim());

            Membership membership;
            if (isUnlimited()) {
                membership = new UnlimitedMembership(name, age, amount);
            } else {
                membership = new VisitPackMembership(name, age, amount);
            }
            store.addMembership(membership);

            nameField.clear();
            ageField.clear();
            amountField.clear();
        } catch (NumberFormatException e) {
            showError("Age and months/visits must be whole numbers.");
        } catch (InvalidMembershipException e) {
            showError(e.getMessage());
        }
    }

    private void onDelete() {
        Membership selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Select a membership in the table first.");
            return;
        }
        store.removeMembership(selected);
    }

    /** Called by the DataStore (Observer). */
    @Override
    public void dataChanged() {
        table.getItems().setAll(store.getMemberships());
        updateTotal();
    }

    /** Polymorphism: each object uses its own calculatePrice(). */
    private void updateTotal() {
        double total = 0;
        for (Membership membership : store.getMemberships()) {
            total += membership.calculatePrice();
        }
        totalLabel.setText(String.format(Locale.US, "Total membership price: %.2f", total));
    }

    private void showError(String message) {
        new Alert(AlertType.ERROR, message).showAndWait();
    }
}
