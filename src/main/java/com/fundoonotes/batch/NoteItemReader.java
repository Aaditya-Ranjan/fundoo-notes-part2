package com.fundoonotes.batch;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemReader;
import org.springframework.batch.item.NonTransientResourceException;
import org.springframework.batch.item.ParseException;
import org.springframework.batch.item.UnexpectedInputException;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * NoteItemReader - reads rows from Excel file one at a time using Apache POI
 *
 * Study note from doc:
 * "ItemReader: Reads one item at a time from a source such as a file."
 * "Spring Batch does not replace Controller-Service-Repository.
 *  It is another execution style for long-running or bulk data work."
 *
 * Flow:
 * Excel file → NoteItemReader (one row at a time)
 * → NoteItemProcessor (validate + transform)
 * → NoteItemWriter (save to DB in chunks)
 *
 * Returns null when all rows consumed → signals Spring Batch to stop step.
 */
public class NoteItemReader implements ItemReader<NoteExcelRow> {

    private static final Logger log = LoggerFactory.getLogger(NoteItemReader.class);

    private final List<NoteExcelRow> rows;
    private int currentIndex = 0;

    /**
     * Load Excel file and parse all rows into NoteExcelRow list.
     * Called once before batch job starts processing.
     */
    public NoteItemReader(InputStream excelInputStream) {
        this.rows = new ArrayList<>();
        try (Workbook workbook = new XSSFWorkbook(excelInputStream)) {
            Sheet sheet = workbook.getSheetAt(0);
            Iterator<Row> rowIterator = sheet.iterator();

            int rowNum = 0;
            while (rowIterator.hasNext()) {
                Row row = rowIterator.next();
                if (rowNum == 0) {
                    rowNum++;
                    continue; // skip header row
                }

                String title       = getCellValue(row, 0);
                String description = getCellValue(row, 1);
                String userEmail   = getCellValue(row, 2);

                rows.add(new NoteExcelRow(title, description, userEmail, rowNum));
                rowNum++;
            }
            log.info("Excel reader loaded {} data rows for batch processing", rows.size());

        } catch (Exception e) {
            log.error("Failed to read Excel file: {}", e.getMessage());
        }
    }

    /**
     * Returns one NoteExcelRow per call.
     * Returns null when all rows consumed — signals Spring Batch to end the step.
     */
    @Override
    public NoteExcelRow read() throws Exception,
            UnexpectedInputException, ParseException, NonTransientResourceException {
        if (currentIndex < rows.size()) {
            NoteExcelRow row = rows.get(currentIndex);
            log.debug("Reading row {}: title={}", row.getRowNumber(), row.getTitle());
            currentIndex++;
            return row;
        }
        log.info("All {} rows read — returning null to end step", rows.size());
        return null; // null signals end of data to Spring Batch
    }

    private String getCellValue(Row row, int colIndex) {
        Cell cell = row.getCell(colIndex);
        return (cell != null) ? cell.toString().trim() : "";
    }
}
