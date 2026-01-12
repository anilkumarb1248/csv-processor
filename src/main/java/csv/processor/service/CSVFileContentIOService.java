package csv.processor.service;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVPrinter;
import org.apache.commons.csv.CSVRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class CSVFileContentIOService {

    private static final Logger LOGGER = LoggerFactory.getLogger(CSVFileContentIOService.class);

    /**
     * Reads CSV content based on dynamic headers.
     * If a header is not found in the file, an empty string is returned as value.
     */
    public List<Map<String, String>> readCSVFileContent(String fileAbsolutePath, String[] headers) {
        LOGGER.info("Attempting to read CSV file from path: {}", fileAbsolutePath);
        List<Map<String, String>> result = new ArrayList<>();
        try {
            File file = new File(fileAbsolutePath);
            if (file.exists()) {
                try (Reader reader = new FileReader(fileAbsolutePath); CSVParser csvParser = new CSVParser(reader, CSVFormat.DEFAULT.builder().setHeader().setSkipHeaderRecord(true).setIgnoreHeaderCase(true).setTrim(true).build())) {
                    for (CSVRecord csvRecord : csvParser) {
                        Map<String, String> valueMap = new HashMap<>();
                        for (String header : headers) {
                            // Check if the header exists in the record map to avoid IllegalArgumentException
                            String value = csvRecord.isMapped(header) ? csvRecord.get(header).trim() : "";
                            value = value != null ? value.trim() : "";
                            valueMap.put(header, value);
                        }
                        result.add(valueMap);
                    }
                    LOGGER.info("Successfully read {} records from CSV.", result.size());

                } catch (IOException e) {
                    LOGGER.error("Error occurred while reading the CSV file: {}", e.getMessage());
                }
            } else {
                LOGGER.warn("File not found at path: {}", fileAbsolutePath);
            }
        } catch (Exception e) {
            LOGGER.error("Exception occurred while reading the csv file content, file path: {}, error: {}", fileAbsolutePath, e.getMessage());
        }
        return result;
    }

    /**
     * Writes content to a CSV file.
     */
    public void writeCSVFileContent(String folderPath, String fileName, String[] headers, List<Map<String, String>> data) {
        String fullPath = folderPath + File.separator + fileName;
        LOGGER.info("Attempting to write CSV file to: {}", fullPath);

        try (BufferedWriter writer = Files.newBufferedWriter(Paths.get(fullPath));
             CSVPrinter csvPrinter = new CSVPrinter(writer, CSVFormat.DEFAULT.builder().setHeader(headers).build())) {

            for (Map<String, String> record : data) {
                // Create a list of values specifically in the order of the headers
                List<String> rowValues = new ArrayList<>();
                for (String header : headers) {
                    // If the map doesn't have the key, put an empty string
                    rowValues.add(record.getOrDefault(header, ""));
                }
                csvPrinter.printRecord(rowValues);
            }
            csvPrinter.flush();
            LOGGER.info("CSV file '{}' written successfully.", fileName);

        } catch (IOException e) {
            LOGGER.error("Error occurred while writing to CSV file: {}", e.getMessage());
        }
    }
}