package org.example.demo;

/**
 * @TimeStamp 2025-09-14 13:45
 * @ProjectDetails demo
 * @Author udarasan
 */

import com.opencsv.CSVReader;
import com.opencsv.CSVWriter;
import com.opencsv.exceptions.CsvValidationException;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class PriceCleanerController {

    private File selectedFile;

    @FXML
    protected void onUploadClick(ActionEvent event) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select CSV File");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Files", "*.csv"));

        Stage stage = new Stage();
        selectedFile = fileChooser.showOpenDialog(stage);

        if (selectedFile != null) {
            showAlert("File Selected", "You selected: " + selectedFile.getName());
        }
    }

    @FXML
    protected void onCleanClick(ActionEvent event) {
        if (selectedFile == null) {
            showAlert("Error", "Please select a CSV file first!");
            return;
        }

        File outputFile = new File(selectedFile.getParent(), "cleaned_" + selectedFile.getName());

        try (
                CSVReader reader = new CSVReader(new FileReader(selectedFile));
                CSVWriter writer = new CSVWriter(new FileWriter(outputFile))
        ) {
            String[] nextLine;
            boolean isHeader = true;

            while ((nextLine = reader.readNext()) != null) {
                if (isHeader) {
                    writer.writeNext(nextLine); // keep header
                    isHeader = false;
                } else {
                    int priceCol = 13; // N column (0-based index)
                    if (nextLine.length > priceCol) {
                        String price = nextLine[priceCol];
                        if (price != null && !price.equalsIgnoreCase("Negotiable")) {
                            price = price.replace("Rs.", "")
                                    .replace(",", "")
                                    .trim();
                        }
                        nextLine[priceCol] = price;
                    }
                    writer.writeNext(nextLine);
                }
            }

            showAlert("Success", "Cleaned file saved as: " + outputFile.getName());

        } catch (IOException e) {
            showAlert("Error", "Could not clean CSV: " + e.getMessage());
        } catch (CsvValidationException e) {
            throw new RuntimeException(e);
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
