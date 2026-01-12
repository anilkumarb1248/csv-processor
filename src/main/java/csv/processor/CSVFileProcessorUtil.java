package csv.processor;

import csv.processor.service.CSVFileContentIOService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class CSVFileProcessorUtil {
    private static final Logger LOGGER = LoggerFactory.getLogger(CSVFileProcessorUtil.class);
    private final CSVFileContentIOService csvFileContentIOService;

    @Autowired
    public CSVFileProcessorUtil(CSVFileContentIOService csvFileContentIOService){
        this.csvFileContentIOService = csvFileContentIOService;
    }

    public void readAndWriteCSVData(String folderPath, String csvFileName, String[] headers){

        try {
            // Get CSV get data
            String csvFileFullPath = folderPath + "\\" + csvFileName;
            List<Map<String, String>> csvFileData = csvFileContentIOService.readCSVFileContent(csvFileFullPath, headers);
            csvFileContentIOService.writeCSVFileContent(folderPath, "generatedCSVFile.csv", headers, csvFileData);
        } catch (Exception e){
            LOGGER.error("Exception occurred while processing CSV file, {}", csvFileName);
        }

    }
}
