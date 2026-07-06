package com.fileexplorer.controller;

import com.fileexplorer.model.FileInfo;
import com.fileexplorer.service.FileService;
import com.fileexplorer.service.SearchService;
import com.fileexplorer.util.FileUtil;

import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.io.File;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.List;

public class FileExplorerController {

    @FXML
    private TreeView<File> treeView;

    @FXML
    private TableView<FileInfo> tableView;

    @FXML
    private TableColumn<FileInfo, String> nameColumn;

    @FXML
    private TableColumn<FileInfo, String> sizeColumn;

    @FXML
    private TableColumn<FileInfo, String> typeColumn;

    @FXML
    private TableColumn<FileInfo, LocalDateTime> dateColumn;

    @FXML
    private Label statusLabel;

    @FXML
    private TextField searchBox;

    private Path selectedPath;

    // CLIPBOARD
    private Path clipboardPath;
    private boolean cutMode = false;

    private final FileService service = new FileService();
    private final SearchService searchService = new SearchService();

    @FXML
    public void initialize() {

        nameColumn.setCellValueFactory(
                d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getName())
        );

        sizeColumn.setCellValueFactory(
                d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getSize())
        );

        typeColumn.setCellValueFactory(
                d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getType())
        );

        dateColumn.setCellValueFactory(
                d -> new javafx.beans.property.SimpleObjectProperty<>(d.getValue().getModified())
        );

        loadDrives();

        treeView.getSelectionModel()
                .selectedItemProperty()
                .addListener((obs, oldValue, newValue) -> {

                    if (newValue != null) {
                        loadFiles(newValue.getValue().toPath());
                    }
                });
    }

    // =========================
    // LOAD DRIVES
    // =========================
    private void loadDrives() {

        TreeItem<File> root = new TreeItem<>();

        for (File drive : File.listRoots()) {
            root.getChildren().add(createTreeItem(drive));
        }

        treeView.setRoot(root);
    }

    private TreeItem<File> createTreeItem(File file) {

        TreeItem<File> item = new TreeItem<>(file);

        if (file.isDirectory()) {

            item.getChildren().add(new TreeItem<>());

            item.expandedProperty().addListener((obs, oldValue, newValue) -> {
                if (newValue) {
                    loadChildFolders(item);
                }
            });
        }

        return item;
    }

    private void loadChildFolders(TreeItem<File> parent) {

        if (parent.getChildren().size() == 1
                && parent.getChildren().get(0).getValue() == null) {

            parent.getChildren().clear();

            File folder = parent.getValue();
            File[] files = folder.listFiles();

            if (files != null) {
                for (File file : files) {
                    if (file.isDirectory()) {
                        parent.getChildren().add(createTreeItem(file));
                    }
                }
            }
        }
    }

    // =========================
    // LOAD FILES
    // =========================
    private void loadFiles(Path path) {

        selectedPath = path;
        tableView.getItems().clear();

        try {
            Files.list(path).forEach(file -> {
                try {
                    tableView.getItems().add(
                            new FileInfo(
                                    file.getFileName().toString(),
                                    FileUtil.size(file),
                                    FileUtil.type(file),
                                    Files.getLastModifiedTime(file)
                                            .toInstant()
                                            .atZone(java.time.ZoneId.systemDefault())
                                            .toLocalDateTime()
                            )
                    );
                } catch (Exception e) {
                    e.printStackTrace();
                }
            });

            statusLabel.setText("Opened: " + path);

        } catch (Exception e) {
            statusLabel.setText(e.getMessage());
        }
    }

    // =========================
    // CREATE FILE
    // =========================
    @FXML
    public void createFile() {

        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Create File");
        dialog.setContentText("File Name:");

        dialog.showAndWait().ifPresent(name -> {
            try {
                service.createFile(selectedPath.resolve(name));
                loadFiles(selectedPath);
            } catch (Exception e) {
                statusLabel.setText(e.getMessage());
            }
        });
    }

    // =========================
    // CREATE FOLDER
    // =========================
    @FXML
    public void createFolder() {

        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Create Folder");
        dialog.setContentText("Folder Name:");

        dialog.showAndWait().ifPresent(name -> {
            try {
                service.createFolder(selectedPath.resolve(name));
                loadFiles(selectedPath);
            } catch (Exception e) {
                statusLabel.setText(e.getMessage());
            }
        });
    }

    // =========================
    // DELETE
    // =========================
    @FXML
    public void delete() {

        FileInfo info = tableView.getSelectionModel().getSelectedItem();

        if (info == null) {
            statusLabel.setText("Select file/folder");
            return;
        }

        Alert alert = new Alert(
                Alert.AlertType.CONFIRMATION,
                "Delete " + info.getName() + " ?",
                ButtonType.YES,
                ButtonType.NO
        );

        alert.showAndWait().ifPresent(button -> {
            if (button == ButtonType.YES) {
                try {
                    service.delete(selectedPath.resolve(info.getName()));
                    loadFiles(selectedPath);
                    statusLabel.setText("Deleted Successfully");
                } catch (Exception e) {
                    statusLabel.setText("Delete Failed: " + e.getMessage());
                    e.printStackTrace();
                }
            }
        });
    }

    // =========================
    // RENAME
    // =========================
    @FXML
    public void rename() {

        FileInfo info = tableView.getSelectionModel().getSelectedItem();

        if (info == null)
            return;

        TextInputDialog dialog = new TextInputDialog(info.getName());
        dialog.setTitle("Rename");

        dialog.showAndWait().ifPresent(newName -> {
            try {
                service.rename(
                        selectedPath.resolve(info.getName()),
                        selectedPath.resolve(newName)
                );
                loadFiles(selectedPath);
            } catch (Exception e) {
                statusLabel.setText(e.getMessage());
            }
        });
    }

    // =========================
    // COPY
    // =========================
    @FXML
    public void copy() {

        FileInfo info = tableView.getSelectionModel().getSelectedItem();

        if (info == null || selectedPath == null)
            return;

        clipboardPath = selectedPath.resolve(info.getName());
        cutMode = false;

        statusLabel.setText("Copied");
    }

    // =========================
    // CUT
    // =========================
    @FXML
    public void cut() {

        FileInfo info = tableView.getSelectionModel().getSelectedItem();

        if (info == null || selectedPath == null)
            return;

        clipboardPath = selectedPath.resolve(info.getName());
        cutMode = true;

        statusLabel.setText("Cut");
    }

    // =========================
    // PASTE (CUT + COPY)
    // =========================
    @FXML
    public void paste() {

        if (clipboardPath == null)
            return;

        TreeItem<File> item = treeView.getSelectionModel().getSelectedItem();

        if (item == null || item.getValue() == null)
            return;

        File file = item.getValue();

        if (!file.isDirectory())
            return;

        Path destination = file.toPath();
        Path target = destination.resolve(clipboardPath.getFileName());

        try {

            if (cutMode) {
                service.pasteCut(clipboardPath, target);
            } else {
                service.copyPaste(clipboardPath, target);
            }

            clipboardPath = null;
            cutMode = false;

            loadFiles(selectedPath);
            statusLabel.setText("Paste Completed");

        } catch (Exception e) {
            statusLabel.setText(e.getMessage());
            e.printStackTrace();
        }
    }

    // =========================
    // SEARCH
    // =========================
    @FXML
    public void searchFiles() {

        if (selectedPath == null) {
            statusLabel.setText("Select drive first");
            return;
        }

        String keyword = searchBox.getText().trim();

        if (keyword.isEmpty()) {
            loadFiles(selectedPath);
            return;
        }

        Task<List<Path>> task = new Task<>() {
            @Override
            protected List<Path> call() throws Exception {
                return searchService.search(selectedPath, keyword);
            }
        };

        task.setOnSucceeded(e -> {

            tableView.getItems().clear();

            for (Path path : task.getValue()) {
                try {
                    tableView.getItems().add(
                            new FileInfo(
                                    path.getFileName() == null
                                            ? path.toString()
                                            : path.getFileName().toString(),
                                    FileUtil.size(path),
                                    FileUtil.type(path),
                                    Files.getLastModifiedTime(path)
                                            .toInstant()
                                            .atZone(java.time.ZoneId.systemDefault())
                                            .toLocalDateTime()
                            )
                    );
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }

            statusLabel.setText("Found: " + task.getValue().size() + " files");
        });

        task.setOnFailed(e -> {
            statusLabel.setText("Search Error: " + task.getException().getMessage());
        });

        new Thread(task).start();
    }

    // =========================
    // GO BACK
    // =========================
    @FXML
    public void goBack() {

        if (selectedPath == null) {
            statusLabel.setText("No folder selected");
            return;
        }

        Path parent = selectedPath.getParent();

        if (parent == null) {
            statusLabel.setText("Already at drive");
            return;
        }

        loadFiles(parent);
        statusLabel.setText("Back: " + parent);
    }
}