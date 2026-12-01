# CCINFOM-Oscars-Management-Database-Application

This project involves a database application that manages movies, nominees, nominations, and categories in the Oscars Academy Award, which contains highly relational data as one movie has many nominations, and one nominee appears across several movies, award categories, and annual year. Thus, using Excel is not recommended for data about movie awards like Oscars because of redundancy and lack of enforced rules. This project needs a relational database with linked tables where our records are stored. Hence, we are using MySQL as the DBMS of this project.

The group consists of the following:
1. Calingo, Kenji from the Bachelor of Science in Information Systems, ID 124 (Leader)
2. Armadilla, Nathan from the Bachelor of Science in Computer Science major in Software Technology, ID 124
3. Cruz, Carlos from the Bachelor of Science in Information Technology, ID 125
4. Rinon, David from the Bachelor of Science in Information Technology, ID 124

Project Structure
CCINFOM-Oscars-Management-Database-Application/
├── pom.xml                      Maven build (WAR, finalName "oscars")
├── .gitignore
├── README.md
├── database/                    SQL scripts and the Workbench model
│   ├── 01_schema.sql
│   ├── 02_sample_data.sql
│   └── OscarManagementDB.mwb
└── src/main/
    ├── java/com/ccinfom/oscars/
    │   ├── model/               Movie, Nominee, Nomination, Category and report row classes
    │   ├── data/                DBConnection and the DAOs (all SQL is here)
    │   ├── logic/               Services (validation and business rules)
    │   └── controller/          Servlets (JSON API under /api/...)
    ├── resources/
    │   ├── db.properties            your own copy, not committed
    │   └── db.properties.example    template that is committed
    └── webapp/
        ├── index.html
        ├── css/style.css
        ├── js/                  common.js, movies.js, nominees.js, nominations.js, categories.js, reports.js, vendor/
        ├── images/
        ├── movies/  nominees/  nominations/  categories/    list, form and view pages
        └── reports/             index and the four report pages
