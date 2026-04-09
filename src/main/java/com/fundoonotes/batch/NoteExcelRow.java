package com.fundoonotes.batch;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * NoteExcelRow - represents one row read from the Excel import file
 *
 * Study note from doc:
 * "ItemReader reads one item at a time from a source such as a file."
 * "Parse each row into a DTO such as NoteExcelRow."
 *
 * Excel columns expected:
 * | title | description | userEmail |
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class NoteExcelRow {
    private String title;
    private String description;
    private String userEmail;
    private int rowNumber;
}
