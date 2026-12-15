package util;

import javax.swing.*;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class PDFExporter {

    public static void exportReport(String reportName) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Save Report");
        chooser.setSelectedFile(new File(reportName + ".pdf"));

        int option = chooser.showSaveDialog(null);
        if (option != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = chooser.getSelectedFile();

        try (FileWriter writer = new FileWriter(file)) {
            writer.write("MSI ROOFINGS ERP\n");
            writer.write("==============================\n\n");
            writer.write("Report : " + reportName + "\n");
            writer.write("Generated : " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy hh:mm a")) + "\n\n");
            writer.write("This is the initial report exporter.\n");
            writer.write("Future versions will generate professional PDF reports containing:\n\n");
            writer.write("• Dashboard Summary\n");
            writer.write("• Inventory Details\n");
            writer.write("• Production History\n");
            writer.write("• Dispatch History\n");
            writer.write("• Financial Summary\n");
            writer.write("• Customer Analytics\n\n");
            writer.write("Powered by NeuroForge AI\n");

            JOptionPane.showMessageDialog(null,
                    "Report exported successfully.\n\nLocation:\n" + file.getAbsolutePath(),
                    "Export Successful",
                    JOptionPane.INFORMATION_MESSAGE);

        } catch (IOException ex) {
            JOptionPane.showMessageDialog(null,
                    "Unable to export report.\n" + ex.getMessage(),
                    "Export Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
