package smartcare;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Saves and reads billing records from clinic_records.txt.
 */
public class RecordRepository {
    public static final String DEFAULT_FILE = "clinic_records.txt";
    private String fileName;

    public RecordRepository() {
        this(DEFAULT_FILE);
    }

    public RecordRepository(String fileName) {
        this.fileName = fileName;
    }

    public RecordRepository(Path filePath) {
        this(filePath.toString());
    }

    public void save(BillingRecord record) throws IOException {
        BufferedWriter writer = new BufferedWriter(new FileWriter(fileName, true));
        writer.write(record.toFileLine());
        writer.newLine();
        writer.close();
    }

    public List<BillingRecord> findByPatientId(String patientId) throws IOException {
        ArrayList<BillingRecord> matches = new ArrayList<BillingRecord>();
        File file = new File(fileName);

        if (!file.exists()) {
            return matches;
        }

        BufferedReader reader = new BufferedReader(new FileReader(file));
        String line = reader.readLine();

        while (line != null) {
            if (line.trim().length() > 0) {
                BillingRecord record = BillingRecord.fromFileLine(line);
                if (record.getPatient().getPatientId().equalsIgnoreCase(patientId.trim())) {
                    matches.add(record);
                }
            }
            line = reader.readLine();
        }

        reader.close();
        return matches;
    }

    public List<BillingRecord> loadAll() throws IOException {
        ArrayList<BillingRecord> records = new ArrayList<BillingRecord>();
        File file = new File(fileName);

        if (!file.exists()) {
            return records;
        }

        BufferedReader reader = new BufferedReader(new FileReader(file));
        String line = reader.readLine();

        while (line != null) {
            if (line.trim().length() > 0) {
                records.add(BillingRecord.fromFileLine(line));
            }
            line = reader.readLine();
        }

        reader.close();
        return records;
    }

    public String getFilePath() {
        return fileName;
    }
}
