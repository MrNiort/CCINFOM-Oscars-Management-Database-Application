-- MySQL Workbench Forward Engineering

SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0;
SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0;
SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION';

-- -----------------------------------------------------
-- Schema oscars
-- -----------------------------------------------------

-- -----------------------------------------------------
-- Schema oscars
-- -----------------------------------------------------
CREATE SCHEMA IF NOT EXISTS `oscars` DEFAULT CHARACTER SET utf8 ;
USE `oscars` ;

-- -----------------------------------------------------
-- Table `oscars`.`movie`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `oscars`.`movie` (
  `movie_id` INT NOT NULL AUTO_INCREMENT,
  `movie_title` VARCHAR(100) NOT NULL,
  `director` VARCHAR(100) NOT NULL,
  `genre` VARCHAR(45) NOT NULL,
  `duration_in_minutes` INT NOT NULL,
  `age_rating` VARCHAR(5) NOT NULL,
  `release_date` DATE NOT NULL,
  PRIMARY KEY (`movie_id`))
ENGINE = InnoDB;


-- -----------------------------------------------------
-- Table `oscars`.`category`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `oscars`.`category` (
  `category_code` VARCHAR(5) NOT NULL,
  `category_name` VARCHAR(100) NOT NULL,
  `category_group` VARCHAR(45) NOT NULL,
  `award_type` ENUM('Film', 'Individual') NOT NULL,
  `year_introduced` INT NOT NULL,
  `status` ENUM('Active', 'Discontinued') NOT NULL,
  PRIMARY KEY (`category_code`))
ENGINE = InnoDB;


-- -----------------------------------------------------
-- Table `oscars`.`nomination`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `oscars`.`nomination` (
  `nomination_id` INT NOT NULL AUTO_INCREMENT,
  `ceremony_year` INT NOT NULL,
  `result` ENUM('Won', 'Nominated') NOT NULL,
  `movie_id` INT NOT NULL,
  `category_code` VARCHAR(5) NOT NULL,
  PRIMARY KEY (`nomination_id`),
  INDEX `fk_nomination_movie1_idx` (`movie_id` ASC) VISIBLE,
  INDEX `fk_nomination_category1_idx` (`category_code` ASC) VISIBLE,
  CONSTRAINT `fk_nomination_movie1`
    FOREIGN KEY (`movie_id`)
    REFERENCES `oscars`.`movie` (`movie_id`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION,
  CONSTRAINT `fk_nomination_category1`
    FOREIGN KEY (`category_code`)
    REFERENCES `oscars`.`category` (`category_code`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION)
ENGINE = InnoDB;


-- -----------------------------------------------------
-- Table `oscars`.`nominee`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `oscars`.`nominee` (
  `nominee_id` INT NOT NULL AUTO_INCREMENT,
  `last_name` VARCHAR(45) NOT NULL,
  `first_name` VARCHAR(45) NOT NULL,
  `gender` ENUM('Male', 'Female', 'Non-binary', 'Not specified') NOT NULL,
  `role` VARCHAR(45) NOT NULL,
  `movie_id` INT NOT NULL,
  `nomination_id` INT NOT NULL,
  PRIMARY KEY (`nominee_id`),
  INDEX `fk_nominee_movie_idx` (`movie_id` ASC) VISIBLE,
  INDEX `fk_nominee_nomination1_idx` (`nomination_id` ASC) VISIBLE,
  CONSTRAINT `fk_nominee_movie`
    FOREIGN KEY (`movie_id`)
    REFERENCES `oscars`.`movie` (`movie_id`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION,
  CONSTRAINT `fk_nominee_nomination1`
    FOREIGN KEY (`nomination_id`)
    REFERENCES `oscars`.`nomination` (`nomination_id`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION)
ENGINE = InnoDB;


SET SQL_MODE=@OLD_SQL_MODE;
SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS;
SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS;
