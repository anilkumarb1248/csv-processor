package csv.processor;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class CsvProcessorApplication implements ApplicationRunner {

	@Autowired
	CSVFileProcessorUtil csvFileProcessorUtil;

	public static void main(String[] args) {
		SpringApplication.run(CsvProcessorApplication.class, args);
	}

	@Override
	public void run(ApplicationArguments args) throws Exception {
		String folderPath = "A:\\Workspace\\csv-processor\\csv-processor\\src\\main\\resources\\data";
		String fileName = "users.csv";
		// Providing dynamic headers (including one that doesn't exist to test safety)
		String[] headers = {"uuid", "firstName", "lastName", "email", "phoneNumber", "eid"};
		csvFileProcessorUtil.readAndWriteCSVData(folderPath, fileName, headers);

	}
}
