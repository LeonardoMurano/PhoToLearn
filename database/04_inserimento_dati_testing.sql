-- *****************************************************
-- DB PhoToLearn: 04_inserimento_dati_testing
-- *****************************************************

USE PhoToLearn;

-- -----------------------------------------------------
-- 1. Credenziali
-- -----------------------------------------------------

INSERT INTO Credenziali (NomeUtente, Password, Ruolo) VALUES
    ('mario.rossi', 'test1234', 'FOTOGRAFOAMATORIALE'),
    ('anna.bianchi', 'test1234', 'FOTOGRAFOAMATORIALE'),
    ('luca.verdi', 'test1234', 'FOTOGRAFOPROFESSIONISTA'),
    ('giulia.neri', 'test1234', 'FOTOGRAFOPROFESSIONISTA');


-- -----------------------------------------------------
-- 2. Fotografi amatoriali
-- -----------------------------------------------------

INSERT INTO FotografoAmatoriale (Email, Nome, Cognome, DataNascita, NomeUtente)
VALUES
    ('mario.rossi@example.com', 'Mario', 'Rossi', '2000-05-12', 'mario.rossi'),
    ('anna.bianchi@example.com', 'Anna', 'Bianchi', '1998-09-23', 'anna.bianchi');


-- -----------------------------------------------------
-- 3. Fotografi professionisti
-- -----------------------------------------------------

INSERT INTO FotografoProfessionista (Email, Nome, Cognome, DataNascita, DescrizioneProfilo, NomeUtente)
VALUES
    (
        'luca.verdi@example.com',
        'Luca',
        'Verdi',
        '1985-03-17',
        'Fotografo specializzato in paesaggi e fotografia naturalistica.',
        'luca.verdi'
    ),
    (
        'giulia.neri@example.com',
        'Giulia',
        'Neri',
        '1990-11-08',
        'Fotografa specializzata in ritratti e fotografia urbana.',
        'giulia.neri'
    );


-- -----------------------------------------------------
-- 4. Tematiche
-- -----------------------------------------------------

INSERT INTO Tematica (NomeTematica) VALUES
    ('PAESAGGIO'),
    ('RITRATTO'),
    ('ARCHITETTURA'),
    ('NATURA'),
    ('STREET_PHOTOGRAPHY'),
    ('MACRO'),
    ('ASTROFOTOGRAFIA');


-- -----------------------------------------------------
-- 5. Tematiche trattate dai professionisti
-- -----------------------------------------------------

INSERT INTO Tratta (Tematica, FotografoProfessionista) VALUES
    ('PAESAGGIO', 'luca.verdi@example.com'),
    ('STREET_PHOTOGRAPHY', 'luca.verdi@example.com'),
    ('RITRATTO', 'giulia.neri@example.com'),
    ('STREET_PHOTOGRAPHY', 'giulia.neri@example.com');


-- -----------------------------------------------------
-- 6. Professionisti seguiti dagli amatoriali
-- -----------------------------------------------------

INSERT INTO ConNotificheAttive (FotografoAmatoriale, FotografoProfessionista)
VALUES
    ('mario.rossi@example.com', 'luca.verdi@example.com'),
    ('mario.rossi@example.com', 'giulia.neri@example.com'),
    ('anna.bianchi@example.com', 'luca.verdi@example.com');
