-- DB PhoToLearn: 03_creazione_stored_procedures


-- stored procedure CercaCredenziali
DELIMITER //

CREATE PROCEDURE CercaCredenziali(IN p_NomeUtente VARCHAR(20))
BEGIN
    SELECT NomeUtente, Password, Ruolo
    FROM Credenziali
    WHERE NomeUtente = p_NomeUtente;
END //

DELIMITER ;


-- stored procedure CercaFotografoAmatoriale
-- restituisce FotografoAmatoriale, in funzione di Credenziali.username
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