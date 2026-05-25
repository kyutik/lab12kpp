package lab10;

import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class MainController {
    private final ServiceItemService service;
    private final ObservableList<ServiceItem> tableData;

    private TableView<ServiceItem> table;
    private TextField nameField;
    private TextArea descriptionArea;
    private TextField costField;
    private BorderPane view;

    public MainController() {
        service = new ServiceItemService();
        tableData = FXCollections.observableArrayList();

        initView();
        initListeners();
        refreshTable();
    }

    public Parent getView() {
        return view;
    }

    private void initView() {
        table = createTable();

        nameField = new TextField();
        nameField.setPromptText("Назва послуги");

        descriptionArea = new TextArea();
        descriptionArea.setPromptText("Опис послуги");
        descriptionArea.setPrefRowCount(4);
        descriptionArea.setWrapText(true);

        costField = new TextField();
        costField.setPromptText("Вартість");

        Button addButton = new Button("Додати");
        Button updateButton = new Button("Редагувати");
        Button deleteButton = new Button("Видалити");
        Button clearButton = new Button("Очистити");

        addButton.setMinWidth(120);
        updateButton.setMinWidth(120);
        deleteButton.setMinWidth(120);
        clearButton.setMinWidth(120);

        addButton.setOnAction(event -> addServiceItem());
        updateButton.setOnAction(event -> updateServiceItem());
        deleteButton.setOnAction(event -> deleteServiceItem());
        clearButton.setOnAction(event -> clearForm());

        GridPane buttonsBox = new GridPane();
        buttonsBox.setHgap(10);
        buttonsBox.setVgap(10);
        buttonsBox.add(addButton, 0, 0);
        buttonsBox.add(updateButton, 1, 0);
        buttonsBox.add(deleteButton, 0, 1);
        buttonsBox.add(clearButton, 1, 1);
        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.setPadding(new Insets(10));

        Label nameLabel = new Label("Назва:");
        nameLabel.setMinWidth(70);

        Label descriptionLabel = new Label("Опис:");
        descriptionLabel.setMinWidth(70);

        Label costLabel = new Label("Вартість:");
        costLabel.setMinWidth(70);

        form.add(nameLabel, 0, 0);
        form.add(nameField, 1, 0);

        form.add(descriptionLabel, 0, 1);
        form.add(descriptionArea, 1, 1);

        form.add(costLabel, 0, 2);
        form.add(costField, 1, 2);

        form.add(buttonsBox, 1, 3);

        VBox rightPanel = new VBox(10, new Label("Форма введення даних"), form);
        rightPanel.setPadding(new Insets(10));
        rightPanel.setPrefWidth(400);
        rightPanel.setMinWidth(380);

        Label title = new Label("Інформаційна система обліку послуг");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        title.setPadding(new Insets(10));

        view = new BorderPane();
        view.setTop(title);
        view.setCenter(table);
        view.setRight(rightPanel);

        BorderPane.setMargin(table, new Insets(10));
    }

    private TableView<ServiceItem> createTable() {
        TableView<ServiceItem> createdTable = new TableView<>();

        TableColumn<ServiceItem, Number> idColumn = new TableColumn<>("ID");
        idColumn.setCellValueFactory(cell ->
                new SimpleIntegerProperty(cell.getValue().getId())
        );
        idColumn.setPrefWidth(70);

        TableColumn<ServiceItem, String> nameColumn = new TableColumn<>("Назва");
        nameColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getName())
        );
        nameColumn.setPrefWidth(200);

        TableColumn<ServiceItem, String> descriptionColumn = new TableColumn<>("Опис");
        descriptionColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getDescription())
        );
        descriptionColumn.setPrefWidth(330);

        TableColumn<ServiceItem, Number> costColumn = new TableColumn<>("Вартість");
        costColumn.setCellValueFactory(cell ->
                new SimpleDoubleProperty(cell.getValue().getCost())
        );
        costColumn.setPrefWidth(130);

        createdTable.getColumns().addAll(idColumn, nameColumn, descriptionColumn, costColumn);
        createdTable.setItems(tableData);
        createdTable.setColumnResizePolicy(TableView.UNCONSTRAINED_RESIZE_POLICY);

        VBox.setVgrow(createdTable, Priority.ALWAYS);

        return createdTable;
    }

    private void initListeners() {
        table.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, selectedItem) -> {
                    if (selectedItem != null) {
                        fillForm(selectedItem);
                    }
                }
        );
    }

    private void addServiceItem() {
        try {
            String name = nameField.getText();
            String description = descriptionArea.getText();
            double cost = parseCost();

            service.addServiceItem(name, description, cost);

            refreshTable();
            clearForm();
        } catch (IllegalArgumentException exception) {
            showError(exception.getMessage());
        }
    }

    private void updateServiceItem() {
        ServiceItem selectedItem = table.getSelectionModel().getSelectedItem();

        if (selectedItem == null) {
            showError("Оберіть послугу для редагування.");
            return;
        }

        try {
            String name = nameField.getText();
            String description = descriptionArea.getText();
            double cost = parseCost();

            service.updateServiceItem(selectedItem.getId(), name, description, cost);

            refreshTable();
            clearForm();
        } catch (IllegalArgumentException exception) {
            showError(exception.getMessage());
        }
    }

    private void deleteServiceItem() {
        ServiceItem selectedItem = table.getSelectionModel().getSelectedItem();

        if (selectedItem == null) {
            showError("Оберіть послугу для видалення.");
            return;
        }

        service.deleteServiceItem(selectedItem.getId());

        refreshTable();
        clearForm();
    }

    private double parseCost() {
        try {
            return Double.parseDouble(costField.getText().trim().replace(",", "."));
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Вартість повинна бути числом.");
        }
    }

    private void refreshTable() {
        tableData.setAll(service.getAllServiceItems());
    }

    private void fillForm(ServiceItem item) {
        nameField.setText(item.getName());
        descriptionArea.setText(item.getDescription());
        costField.setText(String.valueOf(item.getCost()));
    }

    private void clearForm() {
        table.getSelectionModel().clearSelection();
        nameField.clear();
        descriptionArea.clear();
        costField.clear();
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Помилка");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}