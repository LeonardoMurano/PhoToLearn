-- *****************************************************
-- DB PhoToLearn: 03_creazione_utenti
-- *****************************************************


DROP USER IF EXISTS PHOTOLEARN;
CREATE USER 'PHOTOLEARN' IDENTIFIED BY 'PHOTOLEARN';
GRANT EXECUTE ON PhoToLearn.* TO 'PHOTOLEARN';