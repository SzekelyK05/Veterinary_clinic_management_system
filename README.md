# Veterinary clinic management system built in java using Swing as frontend

## How to run
The data is saved in a PostgreSQL database called `Veterinary_clinic`, so it has to be set up once on every computer:

1. Install [PostgreSQL](https://www.postgresql.org/download/) (version 17 or newer) and Java.
2. Create the database and load the tables and sample data from `database/veterinary_clinic.sql`:
   ```
   createdb -U postgres Veterinary_clinic
   psql -U postgres -d Veterinary_clinic -f database/veterinary_clinic.sql
   ```
   (Or create the database in pgAdmin / DataGrip and run the script there.)
3. Copy `db.properties.example` to `Runnable_Veterinary_clinic_jar/db.properties` and write your PostgreSQL password in it.
4. Open the `Runnable_Veterinary_clinic_jar` folder and run the jar file from there: `java -jar Veterinary_clinic.jar`.

To run it from IntelliJ instead, also copy `db.properties.example` to `db.properties` in the project folder.

## App functions
Adding new data can be done by selecting the between the action option on the top left and typing in the values, then clicking Submit.
Here removing data, diagnosing appointments and showing owner's bill can be also made.
Existing data can be seen by clicking on the show options above the text box.

## Stored data
The application stores: owners, veterinarians, pets and appointments, that can be either diagnosed or not.

## Features
Custom exceptions that check if the introduced values are correct.
Postgresql integration

## Future improvements
Adding authentication upon opening.
