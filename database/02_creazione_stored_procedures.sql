-- *****************************************************
-- DB PhoToLearn: 02_creazione_stored_procedures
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
-- restituisce istanze di UtenteRegistrato tali da essere associati al FotografoAmatoriale in ConNotificheAttive,
-- in funzione di FotografoAmatoriale.email
DELIMITER //

CREATE PROCEDURE CercaProfessionistiConNotificheAttive(IN p_EmailAmatoriale VARCHAR(254))
BEGIN
    SELECT
        fp.Nome,
        fp.Cognome,
        fp.Email,
        fp.DataNascita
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


-- -----------------------------------------------------
-- stored procedure VerificaEsistenzaUsername
-- -----------------------------------------------------
-- restituisce TRUE se esiste istanza di Credenziali con Credenziali.Username == p_username, FALSE altrimenti
DELIMITER //

CREATE PROCEDURE VerificaEsistenzaUsername(
    IN p_Username VARCHAR(50),
    OUT p_Esistente BOOLEAN
)
BEGIN
    SET p_Esistente = EXISTS (
        SELECT 1
        FROM Credenziali
        WHERE NomeUtente = p_Username
    );

END //

DELIMITER ;


-- -----------------------------------------------------
-- stored procedure VerificaEsistenzaEmail
-- -----------------------------------------------------
-- restituisce TRUE se esiste istanza di FotografoAmatoriale||FotografoProfessionista con email == p_email, FALSE altrimenti
DELIMITER //

CREATE PROCEDURE VerificaEsistenzaEmail(
    IN p_Email VARCHAR(255),
    OUT p_Esistente BOOLEAN
)
BEGIN
    SET p_Esistente = EXISTS (
        SELECT 1
        FROM FotografoAmatoriale
        WHERE Email = p_Email

        UNION ALL

        SELECT 1
        FROM FotografoProfessionista
        WHERE Email = p_Email
    );

END //

DELIMITER ;


-- -----------------------------------------------------
-- stored procedure RegistraCredenziali
-- -----------------------------------------------------
-- inserisce nel database un'istanza Credenziali
DELIMITER //

CREATE PROCEDURE RegistraCredenziali(
    IN p_NomeUtente VARCHAR(20),
    IN p_Password VARCHAR(255),
    IN p_Ruolo VARCHAR(32)
)
BEGIN
    INSERT INTO Credenziali (
        NomeUtente,
        Password,
        Ruolo
    )
    VALUES (
        p_NomeUtente,
        p_Password,
        p_Ruolo
    );

END //

DELIMITER ;


-- -----------------------------------------------------
-- stored procedure RegistraFotografoAmatoriale
-- -----------------------------------------------------
-- inserisce nel database un'istanza di FotografoAmatoriale
DELIMITER //

CREATE PROCEDURE RegistraFotografoAmatoriale(
    IN p_Email VARCHAR(254),
    IN p_Nome VARCHAR(20),
    IN p_Cognome VARCHAR(20),
    IN p_DataNascita DATE,
    IN p_NomeUtente VARCHAR(20)
)
BEGIN
    INSERT INTO FotografoAmatoriale (
        Email,
        Nome,
        Cognome,
        DataNascita,
        NomeUtente
    )
    VALUES (
        p_Email,
        p_Nome,
        p_Cognome,
        p_DataNascita,
        p_NomeUtente
    );

END //

DELIMITER ;


-- -----------------------------------------------------
-- stored procedure RegistraFotografoProfessionista
-- -----------------------------------------------------
-- inserisce nel database un'istanza di FotografoProfessionista
DELIMITER //

CREATE PROCEDURE RegistraFotografoProfessionista(
    IN p_Email VARCHAR(254),
    IN p_Nome VARCHAR(20),
    IN p_Cognome VARCHAR(20),
    IN p_DataNascita DATE,
    IN p_DescrizioneProfilo VARCHAR(250),
    IN p_NomeUtente VARCHAR(20)
)
BEGIN
    INSERT INTO FotografoProfessionista (
        Email,
        Nome,
        Cognome,
        DataNascita,
        DescrizioneProfilo,
        NomeUtente
    )
    VALUES (
        p_Email,
        p_Nome,
        p_Cognome,
        p_DataNascita,
        p_DescrizioneProfilo,
        p_NomeUtente
    );

END //

DELIMITER ;


-- -----------------------------------------------------
-- stored procedure AggiornaPasswordCredenziali
-- -----------------------------------------------------
-- aggiorna l'istanza di Credenziali tale che NomeUtente = p_NomeUtente
DELIMITER //

CREATE PROCEDURE AggiornaPasswordCredenziali(
    IN p_NomeUtente VARCHAR(20),
    IN p_Password VARCHAR(255)
)
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM Credenziali
        WHERE NomeUtente = p_NomeUtente
    ) THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Credenziali non trovate';
    END IF;

    UPDATE Credenziali
    SET Password = p_Password
    WHERE NomeUtente = p_NomeUtente;

END //

DELIMITER ;


-- -----------------------------------------------------
-- stored procedure AggiornaFotografoAmatoriale
-- -----------------------------------------------------
-- aggiorna l'istanza di FotografoAmatoriale tale che Email = p_Email
DELIMITER //

CREATE PROCEDURE AggiornaFotografoAmatoriale(
    IN p_Email VARCHAR(254),
    IN p_Nome VARCHAR(20),
    IN p_Cognome VARCHAR(20),
    IN p_DataNascita DATE
)
BEGIN

    IF NOT EXISTS (
        SELECT 1
        FROM FotografoAmatoriale
        WHERE Email = p_Email
    ) THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Fotografo amatoriale non trovato';
    END IF;

    UPDATE FotografoAmatoriale
    SET
      Nome = p_Nome,
      Cognome = p_Cognome,
      DataNascita = p_DataNascita
    WHERE Email = p_Email;

END //

DELIMITER ;


-- -----------------------------------------------------
-- stored procedure AggiornaFotografoProfessionista
-- -----------------------------------------------------
-- aggiorna l'istanza di FotografoProfessionista tale che Email = p_Email
DELIMITER //

CREATE PROCEDURE AggiornaFotografoProfessionista(
    IN p_Email VARCHAR(254),
    IN p_Nome VARCHAR(20),
    IN p_Cognome VARCHAR(20),
    IN p_DataNascita DATE,
    IN p_DescrizioneProfilo VARCHAR(250)
)
BEGIN

    IF NOT EXISTS (
        SELECT 1
        FROM FotografoProfessionista
        WHERE Email = p_Email
    ) THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Fotografo professionista non trovato';
    END IF;

    UPDATE FotografoProfessionista
    SET
      Nome = p_Nome,
      Cognome = p_Cognome,
      DataNascita = p_DataNascita,
      DescrizioneProfilo = p_DescrizioneProfilo
    WHERE Email = p_Email;

END //

DELIMITER ;


-- -----------------------------------------------------
-- stored procedure EliminaTematicheFotografoProfessionista
-- -----------------------------------------------------
-- elimina le istanze di Tratta tali che FotografoProfessionista = p_Email
DELIMITER //

CREATE PROCEDURE EliminaTematicheFotografoProfessionista(
    IN p_Email VARCHAR(254)
)
BEGIN

    DELETE FROM Tratta
    WHERE FotografoProfessionista = p_Email;

END //

DELIMITER ;


-- -----------------------------------------------------
-- stored procedure InserisciTematicaFotografoProfessionista
-- -----------------------------------------------------
-- inserisce nel database un'istanza di Tratta
DELIMITER //

CREATE PROCEDURE InserisciTematicaFotografoProfessionista(
    IN p_Email VARCHAR(254),
    IN p_Tematica VARCHAR(100)
)
BEGIN

    INSERT INTO Tratta (
        Tematica,
        FotografoProfessionista
    )
    VALUES (
           p_Tematica,
           p_Email
       );

END //

DELIMITER ;