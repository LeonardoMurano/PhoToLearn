-- *****************************************************
-- DB PhoToLearn: 03_creazione_utenti
-- *****************************************************


DROP USER IF EXISTS PHOTOLEARN;
CREATE USER 'PHOTOLEARN' IDENTIFIED BY 'PHOTOLEARN';
GRANT EXECUTE ON procedure `PhoToLearn`.`CercaCredenziali` TO 'PHOTOLEARN';
GRANT EXECUTE ON procedure `PhoToLearn`.`CercaFotografoAmatoriale` TO 'PHOTOLEARN';
GRANT EXECUTE ON procedure `PhoToLearn`.`CercaProfessionistiConNotificheAttive` TO 'PHOTOLEARN';
GRANT EXECUTE ON procedure `PhoToLearn`.`CercaFotografoProfessionista` TO 'PHOTOLEARN';
GRANT EXECUTE ON procedure `PhoToLearn`.`VerificaEsistenzaUsername` TO 'PHOTOLEARN';
GRANT EXECUTE ON procedure `PhoToLearn`.`VerificaEsistenzaEmail` TO 'PHOTOLEARN';