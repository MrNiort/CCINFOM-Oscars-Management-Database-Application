CREATE DATABASE  IF NOT EXISTS `oscars` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;
USE `oscars`;
-- MySQL dump 10.13  Distrib 8.0.46, for Win64 (x86_64)
--
-- Host: localhost    Database: oscars
-- ------------------------------------------------------
-- Server version	8.0.46

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `category`
--

DROP TABLE IF EXISTS `category`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `category` (
  `category_code` varchar(5) NOT NULL,
  `category_name` varchar(100) NOT NULL,
  `category_group` varchar(45) NOT NULL,
  `award_type` enum('Film','Individual') NOT NULL,
  `year_introduced` int NOT NULL,
  `status` enum('Active','Discontinued') NOT NULL,
  PRIMARY KEY (`category_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `category`
--

LOCK TABLES `category` WRITE;
/*!40000 ALTER TABLE `category` DISABLE KEYS */;
INSERT INTO `category` VALUES ('BACT','Best Actor','Acting','Individual',1929,'Active'),('BACTR','Best Actress','Acting','Individual',1929,'Active'),('BADSP','Best Adapted Screenplay','Writing','Individual',1929,'Active'),('BANFT','Best Animated Feature Film','Feature Films','Film',2002,'Active'),('BANSH','Best Animated Short Film','Short Films','Film',1932,'Active'),('BCAST','Best Casting','Craft','Individual',2026,'Active'),('BCINE','Best Cinematography','Craft','Individual',1929,'Active'),('BCOST','Best Costume Design','Craft','Individual',1949,'Active'),('BDIR','Best Director','Picture and Directing','Individual',1929,'Active'),('BDOCF','Best Documentary Feature Film','Feature Films','Film',1944,'Active'),('BDOSH','Best Documentary Short Film','Short Films','Film',1942,'Active'),('BEDIT','Best Film Editing','Craft','Individual',1935,'Active'),('BINTL','Best International Feature Film','Feature Films','Film',1948,'Active'),('BLASH','Best Live Action Short Film','Short Films','Film',1932,'Active'),('BMAKE','Best Makeup and Hairstyling','Craft','Individual',1982,'Active'),('BORSP','Best Original Screenplay','Writing','Individual',1941,'Active'),('BPIC','Best Picture','Picture and Directing','Film',1929,'Active'),('BPROD','Best Production Design','Craft','Individual',1929,'Active'),('BSACR','Best Supporting Actress','Acting','Individual',1937,'Active'),('BSACT','Best Supporting Actor','Acting','Individual',1937,'Active'),('BSCOR','Best Original Score','Individual','Individual',1935,'Active'),('BSND','Best Sound','Craft','Individual',1930,'Active'),('BSONG','Best Original Song','Music','Individual',1935,'Active'),('BVFX','Best Visual Effects','Craft','Individual',1940,'Active');
/*!40000 ALTER TABLE `category` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `movie`
--

DROP TABLE IF EXISTS `movie`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `movie` (
  `movie_id` int NOT NULL AUTO_INCREMENT,
  `movie_title` varchar(100) NOT NULL,
  `director` varchar(100) NOT NULL,
  `genre` varchar(45) NOT NULL,
  `duration_in_minutes` int NOT NULL,
  `age_rating` varchar(5) NOT NULL,
  `release_date` date NOT NULL,
  PRIMARY KEY (`movie_id`)
) ENGINE=InnoDB AUTO_INCREMENT=42 DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `movie`
--

LOCK TABLES `movie` WRITE;
/*!40000 ALTER TABLE `movie` DISABLE KEYS */;
INSERT INTO `movie` VALUES (1,'Avengers: Doomsday','Joe Russo','Action',150,'R13','2026-12-18'),(2,'Spider-Man: Brand New Day','Destin Daniel Cretton','Action',145,'PG','2026-07-31'),(3,'Avengers: Secret Wars','Joe Russo','Action',150,'R13','2027-12-17'),(4,'Oppenheimer','Christopher Nolan','Thriller',180,'R16','2023-07-11'),(5,'One Battle After Another','Paul Thomas Anderson','Action',162,'R16','2025-09-24'),(6,'Bugonia','Yorgos Lanthimos','Comedy',118,'R16','2025-10-24'),(7,'F1','Joseph Kosinski','Action',155,'PG','2025-06-25'),(8,'Frankenstein','Guillermo del Toro','Horror',150,'R16','2025-10-17'),(9,'Hamnet','Chloé Zhao','Drama',125,'PG','2025-11-26'),(10,'Marty Supreme','Josh Safdie','Drama',150,'R16','2025-12-25'),(11,'The Secret Agent','Kleber Mendonça Filho','Thriller',161,'R16','2025-11-06'),(12,'Sentimental Value','Joachim Trier','Drama',133,'R16','2025-11-07'),(13,'Sinners','Ryan Coogler','Horror',137,'R16','2025-04-18'),(14,'Train Dreams','Clint Bentley','Drama',102,'R13','2025-11-07'),(15,'Blue Moon','Richard Linklater','Drama',100,'R16','2025-10-24'),(16,'CCINFOM','Oliver Malabanan','Horror Action',67,'R18','2026-12-04'),(17,'The Godfather','Francis Ford Coppola','Crime',175,'R16','1972-03-24'),(18,'The Godfather Part II','Francis Ford Coppola','Crime',200,'R16','1974-12-20'),(19,'Pirates of the Caribbean: The Curse of the Black Pearl','Gore Verbinski','Action',143,'R13','2003-09-10'),(20,'Anora','Sean Baker','Comedy-drama',139,'R18','2024-10-18'),(21,'The Brutalist','Brady Corbet','Drama',215,'R16','2024-12-20'),(22,'A Complete Unknown','James Mangold','Drama',141,'R18','2024-12-25'),(23,'Conclave','Edward Berger','Thriller',120,'PG','2024-10-25'),(24,'Dune: Part Two','Denis Villeneuve','Space Opera',166,'PG','2024-02-28'),(25,'Emilia Perez','Jacques Audiard','Musical Crime',132,'R18','2024-08-21'),(26,'I\'m Still Here','Walter Salles','Drama',137,'R13','2024-09-12'),(27,'Nickel Boys','RaMell Ross','Drama',140,'R13','2024-08-30'),(28,'The Substance','Coralie Fargeat','Horror',141,'R18','2024-09-20'),(29,'Wicked','Jon M. Chu','Musical fantasy',160,'PG','2024-09-20'),(30,'Sing Sing','Greg Kwedar','Drama',105,'R13','2023-09-10'),(31,'The Apprentice','Ali Abbasi','Drama',122,'R16','2024-10-11'),(32,'A Real Pain','Jesse Eisenberg','Comedy-drama',90,'R16','2025-01-29'),(33,'September 5','Tim Fehlbaum','Drama',94,'R16','2024-12-13'),(34,'The Six Triple Eight','Tyler Perry','Drama',127,'R13','2024-12-06'),(35,'The Wild Robot','Chris Sanders','Animated Sci-Fi',102,'PG','2024-10-09'),(36,'The Girl with the Needle','Magnus von Horn','Horror',123,'R18','2025-01-24'),(37,'The Seed of the Sacred Fig','Mohammad Rasoulof','Drama',167,'R13','2024-05-24'),(38,'Flow','Gints Zilbalodis','Animated adventure',85,'PG','2024-08-29'),(39,'If I Had Legs I\'d Kick You','Mary Bronstein','Comedy-drama',113,'R16','2025-10-10'),(40,'Song Sung Blue','Craig Brewer','Musical',133,'R13','2025-12-25'),(41,'Sentimental Value','Joachim Trier','Drama',133,'R13','2025-09-12');
/*!40000 ALTER TABLE `movie` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `nomination`
--

DROP TABLE IF EXISTS `nomination`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `nomination` (
  `nomination_id` int NOT NULL AUTO_INCREMENT,
  `ceremony_year` int NOT NULL,
  `result` enum('Won','Nominated') NOT NULL,
  `movie_id` int NOT NULL,
  `category_code` varchar(5) NOT NULL,
  PRIMARY KEY (`nomination_id`),
  KEY `fk_nomination_movie1_idx` (`movie_id`),
  KEY `fk_nomination_category1_idx` (`category_code`),
  CONSTRAINT `fk_nomination_category1` FOREIGN KEY (`category_code`) REFERENCES `category` (`category_code`),
  CONSTRAINT `fk_nomination_movie1` FOREIGN KEY (`movie_id`) REFERENCES `movie` (`movie_id`)
) ENGINE=InnoDB AUTO_INCREMENT=32 DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `nomination`
--

LOCK TABLES `nomination` WRITE;
/*!40000 ALTER TABLE `nomination` DISABLE KEYS */;
INSERT INTO `nomination` VALUES (1,2027,'Nominated',1,'BPIC'),(2,2027,'Nominated',1,'BACT'),(3,2024,'Won',4,'BACT'),(4,2026,'Nominated',13,'BACT'),(5,2026,'Nominated',10,'BACT'),(6,2026,'Nominated',5,'BACT'),(7,2026,'Nominated',15,'BACT'),(8,2026,'Nominated',11,'BACT'),(9,2026,'Won',16,'BACTR'),(10,2026,'Nominated',16,'BACT'),(11,2026,'Won',16,'BSACT'),(12,2026,'Nominated',16,'BSACR'),(13,1973,'Nominated',17,'BSACT'),(14,1973,'Won',17,'BACT'),(15,1975,'Won',18,'BPIC'),(16,1975,'Won',18,'BDIR'),(17,1975,'Won',18,'BSACT'),(18,1975,'Won',18,'BADSP'),(19,1975,'Won',18,'BPROD'),(20,1975,'Won',18,'BSCOR'),(21,1975,'Nominated',18,'BACT'),(22,2026,'Nominated',9,'BACTR'),(23,2026,'Nominated',39,'BACTR'),(24,2026,'Nominated',6,'BACTR'),(25,2026,'Nominated',12,'BACTR'),(26,2026,'Nominated',40,'BACTR'),(27,2026,'Won',13,'BCINE'),(28,2026,'Nominated',8,'BCINE'),(29,2026,'Nominated',10,'BCINE'),(30,2026,'Nominated',5,'BCINE'),(31,2026,'Nominated',14,'BCINE');
/*!40000 ALTER TABLE `nomination` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `nominee`
--

DROP TABLE IF EXISTS `nominee`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `nominee` (
  `nominee_id` int NOT NULL AUTO_INCREMENT,
  `last_name` varchar(45) NOT NULL,
  `first_name` varchar(45) NOT NULL,
  `gender` enum('Male','Female','Non-binary','Not specified') NOT NULL,
  `role` varchar(45) NOT NULL,
  `movie_id` int NOT NULL,
  `nomination_id` int NOT NULL,
  PRIMARY KEY (`nominee_id`),
  KEY `fk_nominee_movie_idx` (`movie_id`),
  KEY `fk_nominee_nomination1_idx` (`nomination_id`),
  CONSTRAINT `fk_nominee_movie` FOREIGN KEY (`movie_id`) REFERENCES `movie` (`movie_id`),
  CONSTRAINT `fk_nominee_nomination1` FOREIGN KEY (`nomination_id`) REFERENCES `nomination` (`nomination_id`)
) ENGINE=InnoDB AUTO_INCREMENT=27 DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `nominee`
--

LOCK TABLES `nominee` WRITE;
/*!40000 ALTER TABLE `nominee` DISABLE KEYS */;
INSERT INTO `nominee` VALUES (1,'Downey Jr.','Robert','Male','Actor',1,2),(2,'Murphy','Cillian','Male','Actor',4,3),(3,'Jordan','Michael B.','Male','Actor',13,4),(4,'Chalamet','Timothee','Male','Actor',10,5),(5,'DiCaprio','Leonardo','Male','Actor',5,6),(6,'Moura','Wagner','Male','Actor',11,8),(7,'Hawke','Ethan','Male','Actor',15,7),(8,'Bertumen','Estefanie','Female','Actress',16,9),(9,'Malabanan','Oliver','Male','Actor',16,10),(10,'Payawal','Bryan','Male','Actor',16,11),(11,'Ching','Michelle Renee','Female','Actress',16,12),(12,'Pacino','Al','Male','Actor',17,13),(13,'Brando','Marlon','Male','Actor',17,14),(14,'Coppola','Francis Ford','Male','Director',18,16),(15,'De Niro','Robert','Male','Actor',18,17),(16,'Pacino','Al','Male','Actor',18,21),(17,'Buckley','Jessie','Female','Actress',9,22),(18,'Byrne','Rose','Female','Actress',39,23),(19,'Hudson','Kate','Female','Actress',40,26),(20,'Reinsve','Renate','Female','Actress',12,25),(21,'Stone','Emma','Female','Actress',6,24),(22,'Arkapaw','Autumn Durald','Female','Cinematographer',13,27),(23,'Laustsen','Dan','Male','Cinematographer',8,28),(24,'Khondji','Darius','Male','Cinematographer',10,29),(25,'Bauman','Michael','Male','Cinematographer',5,30),(26,'Veloso','Adolpho','Male','Cinematographer',14,31);
/*!40000 ALTER TABLE `nominee` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-12-01 23:29:24
