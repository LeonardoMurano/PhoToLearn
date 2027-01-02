-- *****************************************************
-- DB PhoToLearn: 01_creazione_tabelle
-- *****************************************************


DROP DATABASE IF EXISTS `PhoToLearn`;

CREATE DATABASE `PhoToLearn`;

USE `PhoToLearn`;

SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0;
SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0;
SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION';

-- -----------------------------------------------------
-- Schema PhoToLearn
-- -----------------------------------------------------

-- -----------------------------------------------------
-- Schema PhoToLearn
-- -----------------------------------------------------
CREATE SCHEMA IF NOT EXISTS `PhoToLearn` DEFAULT CHARACTER SET utf8 ;
USE `PhoToLearn` ;

-- -----------------------------------------------------
-- Table `PhoToLearn`.`Credenziali`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `PhoToLearn`.`Credenziali` (
  `NomeUtente` VARCHAR(20) NOT NULL,
  `Password` VARCHAR(255) NOT NULL,
  `Ruolo` ENUM('FOTOGRAFOAMATORIALE', 'FOTOGRAFOPROFESSIONISTA') NOT NULL,
  PRIMARY KEY (`NomeUtente`),
  
  CONSTRAINT chk_Credenziali_NomeUtente
    CHECK (CHAR_LENGTH(TRIM(NomeUtente)) > 0),
  CONSTRAINT chk_Credenziali_Password
    CHECK (CHAR_LENGTH(TRIM(Password)) > 0))
ENGINE = InnoDB;


-- -----------------------------------------------------
-- Table `PhoToLearn`.`FotografoAmatoriale`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `PhoToLearn`.`FotografoAmatoriale` (
  `Email` VARCHAR(254) NOT NULL,
  `Nome` VARCHAR(20) NOT NULL,
  `Cognome` VARCHAR(20) NOT NULL,
  `DataNascita` DATE NOT NULL,
  `NomeUtente` VARCHAR(20) NOT NULL,
  PRIMARY KEY (`Email`),
  INDEX `fk_FotografoAmatoriale_Credenziali1_idx` (`NomeUtente` ASC) VISIBLE,
  UNIQUE INDEX `NomeUtente_UNIQUE` (`NomeUtente` ASC) VISIBLE,
  CONSTRAINT `fk_FotografoAmatoriale_Credenziali1`
    FOREIGN KEY (`NomeUtente`)
    REFERENCES `PhoToLearn`.`Credenziali` (`NomeUtente`)
    ON DELETE NO ACTION
    ON UPDATE CASCADE,
    
  CONSTRAINT chk_FotAm_Email
    CHECK (CHAR_LENGTH(TRIM(Email)) > 0))
ENGINE = InnoDB;


-- -----------------------------------------------------
-- Table `PhoToLearn`.`FotografoProfessionista`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `PhoToLearn`.`FotografoProfessionista` (
  `Email` VARCHAR(254) NOT NULL,
  `Nome` VARCHAR(20) NOT NULL,
  `Cognome` VARCHAR(20) NOT NULL,
  `DataNascita` DATE NOT NULL,
  `DescrizioneProfilo` VARCHAR(250) NULL,
  `NomeUtente` VARCHAR(20) NOT NULL,
  PRIMARY KEY (`Email`),
  INDEX `fk_FotografoProfessionista_Credenziali1_idx` (`NomeUtente` ASC) VISIBLE,
  UNIQUE INDEX `NomeUtente_UNIQUE` (`NomeUtente` ASC) VISIBLE,
  CONSTRAINT `fk_FotografoProfessionista_Credenziali1`
    FOREIGN KEY (`NomeUtente`)
    REFERENCES `PhoToLearn`.`Credenziali` (`NomeUtente`)
    ON DELETE NO ACTION
    ON UPDATE CASCADE,
    
  CONSTRAINT chk_FotPro_Email
    CHECK (CHAR_LENGTH(TRIM(Email)) > 0))
ENGINE = InnoDB;


-- -----------------------------------------------------
-- Table `PhoToLearn`.`Tematica`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `PhoToLearn`.`Tematica` (
  `NomeTematica` VARCHAR(100) NOT NULL,
  PRIMARY KEY (`NomeTematica`),
  
  CONSTRAINT chk_Tematica_Nome
    CHECK (CHAR_LENGTH(TRIM(NomeTematica)) > 0))
ENGINE = InnoDB;


-- -----------------------------------------------------
-- Table `PhoToLearn`.`Tratta`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `PhoToLearn`.`Tratta` (
  `Tematica` VARCHAR(100) NOT NULL,
  `FotografoProfessionista` VARCHAR(254) NOT NULL,
  PRIMARY KEY (`Tematica`, `FotografoProfessionista`),
  INDEX `fk_Tratta_Tematica1_idx` (`Tematica` ASC) VISIBLE,
  INDEX `fk_Tratta_FotografoProfessionista1_idx` (`FotografoProfessionista` ASC) VISIBLE,
  CONSTRAINT `fk_Tratta_Tematica1`
    FOREIGN KEY (`Tematica`)
    REFERENCES `PhoToLearn`.`Tematica` (`NomeTematica`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION,
  CONSTRAINT `fk_Tratta_FotografoProfessionista1`
    FOREIGN KEY (`FotografoProfessionista`)
    REFERENCES `PhoToLearn`.`FotografoProfessionista` (`Email`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION)
ENGINE = InnoDB;


-- -----------------------------------------------------
-- Table `PhoToLearn`.`Fotografia`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `PhoToLearn`.`Fotografia` (
  `IdFotografia` INT UNSIGNED NOT NULL AUTO_INCREMENT,
  `NomeFile` VARCHAR(255) NOT NULL,
  `FileFotografia` MEDIUMBLOB NOT NULL,
  `Data` DATE NULL,
  `Orario` TIME NULL,
  `Luogo` VARCHAR(100) NULL,
  `ModelloFotocamera` VARCHAR(100) NULL,
  `Diaframma` DECIMAL(4,1) NULL,
  `TempoPosa` VARCHAR(30) NULL,
  `Iso` INT UNSIGNED NULL,
  `Orientamento` TINYINT UNSIGNED NULL,
  `DescrizioneFoto` VARCHAR(250) NULL,
  `FotografoProfessionista` VARCHAR(254) NOT NULL,
  PRIMARY KEY (`IdFotografia`),
  INDEX `fk_Fotografia_FotografoProfessionista1_idx` (`FotografoProfessionista` ASC) VISIBLE,
  CONSTRAINT `fk_Fotografia_FotografoProfessionista1`
    FOREIGN KEY (`FotografoProfessionista`)
    REFERENCES `PhoToLearn`.`FotografoProfessionista` (`Email`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION,

  CONSTRAINT chk_Fotografia_Diaframma
    CHECK (Diaframma IS NULL OR Diaframma > 0),
  CONSTRAINT chk_Fotografia_Iso
    CHECK (Iso IS NULL OR Iso > 0),
  CONSTRAINT chk_Fotografia_File
    CHECK (OCTET_LENGTH(FileFotografia) > 0),
  CONSTRAINT chk_Fotografia_Orientamento
    CHECK (Orientamento IS NULL OR Orientamento BETWEEN 1 AND 8))
ENGINE = InnoDB;


-- -----------------------------------------------------
-- Table `PhoToLearn`.`ConNotificheAttive`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `PhoToLearn`.`ConNotificheAttive` (
  `FotografoAmatoriale` VARCHAR(254) NOT NULL,
  `FotografoProfessionista` VARCHAR(254) NOT NULL,
  PRIMARY KEY (`FotografoAmatoriale`, `FotografoProfessionista`),
  INDEX `fk_ConNotificheAttive_FotografoProfessionista1_idx` (`FotografoProfessionista` ASC) VISIBLE,
  CONSTRAINT `fk_ConNotificheAttive_FotografoAmatoriale1`
    FOREIGN KEY (`FotografoAmatoriale`)
    REFERENCES `PhoToLearn`.`FotografoAmatoriale` (`Email`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION,
  CONSTRAINT `fk_ConNotificheAttive_FotografoProfessionista1`
    FOREIGN KEY (`FotografoProfessionista`)
    REFERENCES `PhoToLearn`.`FotografoProfessionista` (`Email`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION)
ENGINE = InnoDB;


-- -----------------------------------------------------
-- Table `PhoToLearn`.`Conversazione`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `PhoToLearn`.`Conversazione` (
    `FotografoAmatoriale` VARCHAR(254) NOT NULL,
    `FotografoProfessionista` VARCHAR(254) NOT NULL,
    `DataCreazione` DATETIME NOT NULL,
    PRIMARY KEY (`FotografoAmatoriale`, `FotografoProfessionista`),
    INDEX `fk_Conversazione_FotografoProfessionista1_idx` (`FotografoProfessionista` ASC) VISIBLE,
    CONSTRAINT `fk_Conversazione_FotografoAmatoriale1`
    FOREIGN KEY (`FotografoAmatoriale`)
    REFERENCES `PhoToLearn`.`FotografoAmatoriale` (`Email`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION,
    CONSTRAINT `fk_Conversazione_FotografoProfessionista1`
    FOREIGN KEY (`FotografoProfessionista`)
    REFERENCES `PhoToLearn`.`FotografoProfessionista` (`Email`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION)
ENGINE = InnoDB;


-- -----------------------------------------------------
-- Table `PhoToLearn`.`Messaggio`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `PhoToLearn`.`Messaggio` (
    `FotografoAmatoriale` VARCHAR(254) NOT NULL,
    `FotografoProfessionista` VARCHAR(254) NOT NULL,
    `NumeroMessaggio` INT UNSIGNED NOT NULL,
    `RuoloMittente` ENUM('FOTOGRAFOAMATORIALE', 'FOTOGRAFOPROFESSIONISTA') NOT NULL,
    `Contenuto` VARCHAR(250) NOT NULL,
    `DataInvio` DATETIME NOT NULL,
    PRIMARY KEY (
                    `FotografoAmatoriale`,
                    `FotografoProfessionista`,
                    `NumeroMessaggio`
                ),
    CONSTRAINT `fk_Messaggio_Conversazione1`
    FOREIGN KEY (`FotografoAmatoriale`, `FotografoProfessionista`)
    REFERENCES `PhoToLearn`.`Conversazione` (`FotografoAmatoriale`, `FotografoProfessionista`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION,
    CONSTRAINT chk_Messaggio_Contenuto
    CHECK (CHAR_LENGTH(TRIM(Contenuto)) > 0),
    CONSTRAINT chk_Messaggio_Numero
    CHECK (NumeroMessaggio > 0))
ENGINE = InnoDB;



SET SQL_MODE=@OLD_SQL_MODE;
SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS;
SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS;
