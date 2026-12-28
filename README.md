Task 3 – Persist Records in Database

Project Description

This Java application stores warehouse movement records from a CSV file into an SQLite database using JDBC, prepared statements and transactions.

Technologies Used

- Java
- SQLite
- JDBC
- Maven
- VS Code

Input File

practice-data.csv contains 24 synthetic warehouse movement records.

Fields:

- movement_id
- sku
- direction
- quantity
- warehouse

Workflow

1. Read the CSV input file.
2. Connect to the SQLite database.
3. Create the required tables.
4. Validate movement records.
5. Insert records using prepared statements.
6. Commit successful transactions.
7. Roll back transactions when invalid data is found.
8. Display the total number of stored records.

Database

Database file: warehouse.db

Tables:

- movements
- stock

Execution Steps

Run the following commands in the project terminal:

mvn compile
mvn exec:java

Validation Results

Test| Expected Result| Observed Result
Normal insertion| One record inserted| PASS
Duplicate insertion| No duplicate inserted| PASS
Invalid data rollback| Transaction rolled back| PASS

Actual Output

- Total records: 24
- Duplicate records inserted: 0
- All three validation tests passed.
- BUILD SUCCESS

Assumptions

- Input data is synthetic.
- Movement IDs are unique.
- Quantity must be positive.
- Direction must be in or out.

Limitations

- The application uses a local SQLite database.
- CSV parsing supports simple comma-separated fields.
- Stock balance calculations are outside the scope of Task 3.
- Validation tests use a separate in-memory database.

Evidence

Task3_Validation_Evidence.png
