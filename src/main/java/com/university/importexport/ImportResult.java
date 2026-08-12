package com.university.importexport;

import java.util.ArrayList;
import java.util.List;

/**
 * Contains the result of an import operation: counts and detailed errors.
 */
public class ImportResult {

    public int importedCount;
    public int failedCount;
    public List<ImportError> errors = new ArrayList<>();

    public ImportResult() {}

    public void addSuccess() { importedCount++; }
    public void addFailure(ImportError error) { failedCount++; errors.add(error); }

    public int getImportedCount() { return importedCount; }
    public int getFailedCount() { return failedCount; }
    public List<ImportError> getErrors() { return errors; }

    @Override
    public String toString() {
        return String.format("Imported: %d, Failed: %d", importedCount, failedCount);
    }
}