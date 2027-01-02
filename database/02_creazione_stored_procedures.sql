-- *****************************************************
-- DB PhoToLearn: 02_creazione_stored_procedures
-- *****************************************************


-- -----------------------------------------------------
-- stored procedure CercaCredenziali
-- -----------------------------------------------------
-- restituisce Credenziali, in funzione di Credenziali.username
DROP PROCEDURE IF EXISTS CercaCredenziali;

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
DROP PROCEDURE IF EXISTS CercaFotografoAmatoriale;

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
-- Restituisce gli username dei fotografi professionisti associati al fotografo amatoriale in ConNotificheAttive,
-- in funzione dell'email del fotografo amatoriale.
DROP PROCEDURE IF EXISTS CercaProfessionistiConNotificheAttive;

DELIMITER //

CREATE PROCEDURE CercaProfessionistiConNotificheAttive(
    IN p_EmailAmatoriale VARCHAR(254)
)
BEGIN
    SELECT
        fp.NomeUtente AS username
    FROM ConNotificheAttive cna
         INNER JOIN FotografoProfessionista fp
                    ON cna.FotografoProfessionista = fp.Email
    WHERE cna.FotografoAmatoriale = p_EmailAmatoriale
    ORDER BY fp.Email ASC;

END //

DELIMITER ;


-- -----------------------------------------------------
-- stored procedure CercaFotografoProfessionista
-- -----------------------------------------------------
-- restituisce istanze di FotografoProfessionista tali che fp.NomeUtente = p_NomeUtente
DROP PROCEDURE IF EXISTS CercaFotografoProfessionista;

DELIMITER //

CREATE PROCEDURE CercaFotografoProfessionista(
    IN p_NomeUtente VARCHAR(20)
)
BEGIN
    SELECT
        fp.Nome,
        fp.Cognome,
        fp.Email,
        fp.DataNascita,
        fp.DescrizioneProfilo,
        GROUP_CONCAT(
            DISTINCT tr.Tematica
                ORDER BY tr.Tematica
                SEPARATOR '|'
            ) AS Tematiche
    FROM FotografoProfessionista fp
         LEFT JOIN Tratta tr
                   ON fp.Email = tr.FotografoProfessionista
    WHERE fp.NomeUtente = p_NomeUtente
    GROUP BY
        fp.Email,
        fp.Nome,
        fp.Cognome,
        fp.DataNascita,
        fp.DescrizioneProfilo;

END //

DELIMITER ;


-- -----------------------------------------------------
-- stored procedure VerificaEsistenzaUsername
-- -----------------------------------------------------
-- restituisce TRUE se esiste istanza di Credenziali con Credenziali.Username == p_username, FALSE altrimenti
DROP PROCEDURE IF EXISTS VerificaEsistenzaUsername;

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
DROP PROCEDURE IF EXISTS VerificaEsistenzaEmail;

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
DROP PROCEDURE IF EXISTS RegistraCredenziali;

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
DROP PROCEDURE IF EXISTS RegistraFotografoAmatoriale;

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
DROP PROCEDURE IF EXISTS RegistraFotografoProfessionista;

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
DROP PROCEDURE IF EXISTS AggiornaPasswordCredenziali;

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
DROP PROCEDURE IF EXISTS AggiornaFotografoAmatoriale;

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
DROP PROCEDURE IF EXISTS AggiornaFotografoProfessionista;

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
DROP PROCEDURE IF EXISTS EliminaTematicheFotografoProfessionista;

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
DROP PROCEDURE IF EXISTS InserisciTematicaFotografoProfessionista;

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


-- -----------------------------------------------------
-- stored procedure RegistraFotografia
-- -----------------------------------------------------
-- inserisce nel database un'istanza di Fotografia, dati Exif esclusi, e restituisce p_IdFotografia
DROP PROCEDURE IF EXISTS RegistraFotografia;

DELIMITER $$

CREATE PROCEDURE RegistraFotografia(
    IN p_NomeFile VARCHAR(255),
    IN p_FileFotografia MEDIUMBLOB,
    IN p_Luogo VARCHAR(100),
    IN p_DescrizioneFoto VARCHAR(250),
    IN p_FotografoProfessionista VARCHAR(254),
    OUT p_IdFotografia BIGINT
)
BEGIN

    INSERT INTO Fotografia (
        NomeFile,
        FileFotografia,
        Luogo,
        DescrizioneFoto,
        FotografoProfessionista
    )
    VALUES (
        p_NomeFile,
        p_FileFotografia,
        p_Luogo,
        p_DescrizioneFoto,
        p_FotografoProfessionista
    );

    SET p_IdFotografia = LAST_INSERT_ID();

END$$

DELIMITER ;


-- -----------------------------------------------------
-- stored procedure AggiornaDatiExifFotografia
-- -----------------------------------------------------
-- aggiorna i dati EXIF dell'istanza di Fotografia tale che IdFotografia = p_IdFotografia
DROP PROCEDURE IF EXISTS AggiornaDatiExifFotografia;

DELIMITER //

CREATE PROCEDURE AggiornaDatiExifFotografia(
    IN p_Data DATE,
    IN p_Orario TIME,
    IN p_ModelloFotocamera VARCHAR(100),
    IN p_Diaframma DECIMAL(4,1),
    IN p_TempoPosa VARCHAR(30),
    IN p_Iso INT UNSIGNED,
    IN p_Orientamento TINYINT UNSIGNED,
    IN p_IdFotografia BIGINT
)
BEGIN

    UPDATE Fotografia
    SET
        Data = p_Data,
        Orario = p_Orario,
        ModelloFotocamera = p_ModelloFotocamera,
        Diaframma = p_Diaframma,
        TempoPosa = p_TempoPosa,
        Iso = p_Iso,
        Orientamento = p_Orientamento
    WHERE IdFotografia = p_IdFotografia;

END //

DELIMITER ;


-- -----------------------------------------------------
-- stored procedure CercaFotografieFotografo
-- -----------------------------------------------------
-- recupera dati di al più p_Limite tali che FotografoProfessionista = p_FotografoProfessionista
DROP PROCEDURE IF EXISTS CercaFotografieFotografo;

DELIMITER //

CREATE PROCEDURE CercaFotografieFotografo(
    IN p_FotografoProfessionista VARCHAR(254),
    IN p_Limite INT
)
BEGIN
    SELECT
        IdFotografia,
        NomeFile,
        FileFotografia,
        Luogo,
        DescrizioneFoto
    FROM Fotografia
    WHERE FotografoProfessionista = p_FotografoProfessionista
    ORDER BY IdFotografia ASC
        LIMIT p_Limite;

END //

DELIMITER ;


-- -----------------------------------------------------
-- stored procedure CercaDatiExifFotografia
-- -----------------------------------------------------
-- recupera dati EXIF della Fotografia tale che IdFotografia = p_IdFotografia
DROP PROCEDURE IF EXISTS CercaDatiExifFotografia;

DELIMITER //

CREATE PROCEDURE CercaDatiExifFotografia(
    IN p_IdFotografia BIGINT
)
BEGIN
    SELECT
        Data,
        Orario,
        ModelloFotocamera,
        Diaframma,
        TempoPosa,
        Iso,
        Orientamento
    FROM Fotografia
    WHERE IdFotografia = p_IdFotografia;

END //

DELIMITER ;


-- -----------------------------------------------------
-- stored procedure AggiornaFotografia
-- -----------------------------------------------------
-- aggiorna i dati dell'istanza di Fotografia tale che IdFotografia = p_IdFotografia
DROP PROCEDURE IF EXISTS AggiornaFotografia;

DELIMITER $$

CREATE PROCEDURE AggiornaFotografia(
    IN pIdFotografia INT UNSIGNED,
    IN pLuogo VARCHAR(100),
    IN pDescrizione VARCHAR(250)
)
BEGIN

    UPDATE Fotografia
    SET
        Luogo = pLuogo,
        DescrizioneFoto = pDescrizione
    WHERE IdFotografia = pIdFotografia;

END $$

DELIMITER ;


-- -----------------------------------------------------
-- stored procedure EliminaFotografia
-- -----------------------------------------------------
-- elimina l'istanza di Fotografia tale che IdFotografia = p_IdFotografia
DROP PROCEDURE IF EXISTS EliminaFotografia;

DELIMITER //

CREATE PROCEDURE EliminaFotografia(
    IN p_IdFotografia BIGINT
)
BEGIN

    DELETE FROM Fotografia
    WHERE IdFotografia = p_IdFotografia;

    IF ROW_COUNT() = 0 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Fotografia non trovata.';
    END IF;

END //

DELIMITER ;


-- -----------------------------------------------------
-- Stored procedure CercaFotografiProfessionistiPaginati
-- -----------------------------------------------------
-- Restituisce una pagina di FotografoProfessionista in funzione di p_Limite, p_Offset.
-- Le fotografie non vengono recuperate.
DROP PROCEDURE IF EXISTS CercaFotografiProfessionistiPaginati;

DELIMITER //

CREATE PROCEDURE CercaFotografiProfessionistiPaginati(
    IN p_Limite INT,
    IN p_Offset BIGINT
)
BEGIN
SELECT fp.NomeUtente AS username
FROM (
         SELECT Email
         FROM FotografoProfessionista
         ORDER BY Email ASC
             LIMIT p_Limite OFFSET p_Offset
     ) AS pagina
         INNER JOIN FotografoProfessionista fp
                    ON fp.Email = pagina.Email
ORDER BY fp.Email ASC;
END //

DELIMITER ;


-- -----------------------------------------------------
-- Stored procedure CercaCredenzialiPasswordHidden
-- -----------------------------------------------------
-- Restituisce l'istanza Credenziali tale che NomeUtente = p_NomeUtente, senza restituirne la password.
DROP PROCEDURE IF EXISTS CercaCredenzialiPasswordHidden;

DELIMITER //

CREATE PROCEDURE CercaCredenzialiPasswordHidden(
    IN p_NomeUtente VARCHAR(20)
)
BEGIN
    SELECT
        NomeUtente,
        Ruolo
    FROM Credenziali
    WHERE NomeUtente = p_NomeUtente;
    END //

DELIMITER ;


-- -----------------------------------------------------
-- stored procedure AttivaNotifiche
-- -----------------------------------------------------
-- Inserisce una relazione tra fotografo amatoriale e fotografo professionista in ConNotificheAttive.
DROP PROCEDURE IF EXISTS AttivaNotifiche;

DELIMITER //

CREATE PROCEDURE AttivaNotifiche(
    IN p_EmailAmatoriale VARCHAR(254),
    IN p_EmailProfessionista VARCHAR(254)
)
BEGIN
    INSERT INTO ConNotificheAttive (
        FotografoAmatoriale,
        FotografoProfessionista
    )
    VALUES (
        p_EmailAmatoriale,
        p_EmailProfessionista
    );

END //

DELIMITER ;


-- -----------------------------------------------------
-- stored procedure DisattivaNotifiche
-- -----------------------------------------------------
-- Elimina la relazione tra fotografo amatoriale e fotografo professionista da ConNotificheAttive.
DROP PROCEDURE IF EXISTS DisattivaNotifiche;

DELIMITER //

CREATE PROCEDURE DisattivaNotifiche(
    IN p_EmailAmatoriale VARCHAR(254),
    IN p_EmailProfessionista VARCHAR(254)
)
    BEGIN
    DELETE FROM ConNotificheAttive
    WHERE FotografoAmatoriale = p_EmailAmatoriale
      AND FotografoProfessionista = p_EmailProfessionista;

END //

DELIMITER ;


-- -----------------------------------------------------
-- stored procedure CercaAmatorialiConNotificheAttive
-- -----------------------------------------------------
-- Restituisce le istanze di FotografoAmatoriale tali che cna.FotografoProfessionista = p_EmailProfessionista
DROP PROCEDURE IF EXISTS CercaAmatorialiConNotificheAttive;

DELIMITER //

CREATE PROCEDURE CercaAmatorialiConNotificheAttive(
    IN p_EmailProfessionista VARCHAR(254)
)
BEGIN

    SELECT
        fa.NomeUtente AS username
    FROM ConNotificheAttive cna
         INNER JOIN FotografoAmatoriale fa
                    ON cna.FotografoAmatoriale = fa.Email
    WHERE cna.FotografoProfessionista = p_EmailProfessionista;

END //

DELIMITER ;


-- -----------------------------------------------------
-- stored procedure CercaConversazione
-- -----------------------------------------------------
-- Restituisce l'istanza di Conversazione tale che
--  FotografoAmatoriale = p_FotografoAmatoriale && FotografoProfessionista = p_FotografoProfessionista;
DROP PROCEDURE IF EXISTS CercaConversazione;

DELIMITER //

CREATE PROCEDURE CercaConversazione(
    IN p_FotografoAmatoriale VARCHAR(254),
    IN p_FotografoProfessionista VARCHAR(254)
)
BEGIN
    SELECT DataCreazione
    FROM Conversazione
    WHERE FotografoAmatoriale = p_FotografoAmatoriale
      AND FotografoProfessionista = p_FotografoProfessionista;

END //

DELIMITER ;


-- -----------------------------------------------------
-- stored procedure CercaMessaggiConversazione
-- -----------------------------------------------------
-- Restituisce le istanze di Messaggio tali che
--  FotografoAmatoriale = p_FotografoAmatoriale && FotografoProfessionista = p_FotografoProfessionista
DROP PROCEDURE IF EXISTS CercaMessaggiConversazione;

DELIMITER $$

CREATE PROCEDURE CercaMessaggiConversazione(
    IN p_FotografoAmatoriale VARCHAR(254),
    IN p_FotografoProfessionista VARCHAR(254)
)
BEGIN
SELECT NumeroMessaggio, RuoloMittente, Contenuto, DataInvio
FROM Messaggio
WHERE FotografoAmatoriale = p_FotografoAmatoriale
  AND FotografoProfessionista = p_FotografoProfessionista
ORDER BY NumeroMessaggio ASC;
END $$

DELIMITER ;


-- -----------------------------------------------------
-- stored procedure RegistraConversazione
-- -----------------------------------------------------
-- Inserisce una nuova istanza di Conversazione nel database.
DROP PROCEDURE IF EXISTS RegistraConversazione;

DELIMITER //

CREATE PROCEDURE RegistraConversazione(
    IN p_FotografoAmatoriale VARCHAR(254),
    IN p_FotografoProfessionista VARCHAR(254),
    IN p_DataCreazione DATETIME
)
BEGIN
    INSERT INTO Conversazione (
        FotografoAmatoriale,
        FotografoProfessionista,
        DataCreazione
    )
    VALUES (
        p_FotografoAmatoriale,
        p_FotografoProfessionista,
        p_DataCreazione
    );

END//

DELIMITER ;


-- -----------------------------------------------------
-- stored procedure RegistraMessaggio
-- -----------------------------------------------------
-- Inserisce una nuova istanza di Messaggio nel database.
DROP PROCEDURE IF EXISTS RegistraMessaggio;

DELIMITER //

CREATE PROCEDURE RegistraMessaggio(
    IN p_FotografoAmatoriale VARCHAR(254),
    IN p_FotografoProfessionista VARCHAR(254),
    IN p_NumeroMessaggio INT UNSIGNED,
    IN p_RuoloMittente VARCHAR(32),
    IN p_Contenuto VARCHAR(250),
    IN p_DataInvio DATETIME
)
BEGIN

    INSERT INTO Messaggio (
        FotografoAmatoriale,
        FotografoProfessionista,
        NumeroMessaggio,
        RuoloMittente,
        Contenuto,
        DataInvio
    )
    VALUES (
        p_FotografoAmatoriale,
        p_FotografoProfessionista,
        p_NumeroMessaggio,
        p_RuoloMittente,
        p_Contenuto,
        p_DataInvio
    );

END//

DELIMITER ;


-- -----------------------------------------------------
-- stored procedure CercaConversazioniFotografoProfessionista
-- -----------------------------------------------------
-- Restituisce le istanze di Conversazione tali che c.FotografoProfessionista = p_FotografoProfessionista
DELIMITER //

CREATE PROCEDURE CercaConversazioniFotografoProfessionista(
    IN p_FotografoProfessionista VARCHAR(254)
)
BEGIN
    SELECT
        fa.NomeUtente,
        c.FotografoAmatoriale,
        c.DataCreazione
    FROM Conversazione c
         JOIN FotografoAmatoriale fa
              ON fa.Email = c.FotografoAmatoriale
    WHERE c.FotografoProfessionista = p_FotografoProfessionista
    ORDER BY c.DataCreazione DESC;

END//

DELIMITER ;