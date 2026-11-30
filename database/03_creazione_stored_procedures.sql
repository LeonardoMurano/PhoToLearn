-- *****************************************************
-- DB PhoToLearn: 03_creazione_stored_procedures
-- *****************************************************


-- -----------------------------------------------------
-- stored procedure CercaCredenziali
-- -----------------------------------------------------
-- restituisce Credenziali, in funzione di Credenziali.username
DELIMITER //

CREATE PROCEDURE CercaCredenziali(IN p_NomeUtente VARCHAR(20))
BEGIN
    SELECT NomeUtente, Password, Ruolo
    FROM Credenziali
    WHERE NomeUtente = p_NomeUtente;
END //

DELIMITER ;


-- -----------------------------------------------------
-- stored procedure CercaFotografoAmatoriale
-- -----------------------------------------------------
-- restituisce attributi propri di FotografoAmatoriale, in funzione di Credenziali.username
DELIMITER //

CREATE PROCEDURE CercaFotografoAmatoriale(IN p_NomeUtente VARCHAR(20))
BEGIN
    SELECT
        fa.Nome,
        fa.Cognome,
        fa.Email,
        fa.DataNascita
    FROM Credenziali c
      INNER JOIN FotografoAmatoriale fa
        ON c.NomeUtente = fa.NomeUtente
    WHERE c.NomeUtente = p_NomeUtente;
END //

DELIMITER ;


-- -----------------------------------------------------
-- stored procedure CercaProfessionistiConNotificheAttive
-- -----------------------------------------------------
-- restituisce Nome, Cognome, Email di UtenteRegistrato tali da essere associati al FotografoAmatoriale in ConNotificheAttive,
-- in funzione di FotografoAmatoriale.email
DELIMITER //

CREATE PROCEDURE CercaProfessionistiConNotificheAttive(IN p_EmailAmatoriale VARCHAR(254))
BEGIN
    SELECT
        fp.Nome,
        fp.Cognome,
        fp.Email
    FROM ConNotificheAttive cna
      INNER JOIN FotografoProfessionista fp
        ON cna.FotografoProfessionista = fp.Email
    WHERE cna.FotografoAmatoriale = p_EmailAmatoriale;
END //

DELIMITER ;


-- -----------------------------------------------------
-- stored procedure CercaFotografoProfessionista
-- -----------------------------------------------------
-- restituisce attributi propri di FotografoProfessionista, in funzione di Credenziali.username
DELIMITER //

CREATE PROCEDURE CercaFotografoProfessionista(IN p_NomeUtente VARCHAR(20))
BEGIN
    SELECT
        fp.Nome,
        fp.Cognome,
        fp.Email,
        fp.DataNascita,
        fp.DescrizioneProfilo,
        tr.Tematica AS NomeTematica
    FROM FotografoProfessionista fp
      LEFT JOIN Tratta tr
        ON fp.Email = tr.FotografoProfessionista
    WHERE fp.NomeUtente = p_NomeUtente;
END //

DELIMITER ;