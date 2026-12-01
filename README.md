# CCINFOM-Oscars-Management-Database-Application

This project involves a database application that manages movies, nominees, nominations, and categories in the Oscars Academy Award, which contains highly relational data as one movie has many nominations, and one nominee appears across several movies, award categories, and annual year. Thus, using Excel is not recommended for data about movie awards like Oscars because of redundancy and lack of enforced rules. This project needs a relational database with linked tables where our records are stored. Hence, we are using MySQL as the DBMS of this project.

The group consists of the following:
1. Calingo, Kenji from the Bachelor of Science in Information Systems, ID 124 (Leader)
2. Armadilla, Nathan from the Bachelor of Science in Computer Science major in Software Technology, ID 124
3. Cruz, Carlos from the Bachelor of Science in Information Technology, ID 125
4. Rinon, David from the Bachelor of Science in Information Technology, ID 124

This database application is a Java web application built with Apache Maven that is packaged as a WAR file named oscars.war. It follows a project structure to manage Oscars awards data. 

pom.xml handles Maven dependencies and build configuration. 
database/01_schema.sql is a script for creating the oscars schema and tables.
database/02_sample_data.sql is a script for popularint initial sample records.
database/OscarManagementDB.mwb is a MySQL Workbench Entity-Relationship (ER) model.

### Backend Layer
Under src/main/java/com/ccinfom/oscars, there are four packages:
- model/ contains the entity classes and report rows. And each entity class represents each table in the DB schema.
- data/ manages DBConnection and DAO files
- logic/ implements the service layer responsible for data validation and business rules
- controller/ contains Java servlets

Database credentials are configured using the src/main/resources/db.properties.example template file.

### Frontend Layer
src/main/webapp is the frontend layer.
This contains index.html, style.css, images (the oscars logo), and js files.
movies/, nominees/, nominations/, and categories/ each contain form.html, view.html, and list.html.
reports/ directory contains an index.html and four specialized report html pages.
