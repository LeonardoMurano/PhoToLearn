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
    ('giulia.neri', 'test1234', 'FOTOGRAFOPROFESSIONISTA'),


    ('paolo.neri', 'test1234', 'FOTOGRAFOAMATORIALE'),
    ('francesca.galli', 'test1234', 'FOTOGRAFOAMATORIALE'),
    ('marco.ferrari', 'test1234', 'FOTOGRAFOAMATORIALE'),

    ('andrea.conti', 'test1234', 'FOTOGRAFOPROFESSIONISTA'),
    ('sara.romano', 'test1234', 'FOTOGRAFOPROFESSIONISTA'),
    ('matteo.russo', 'test1234', 'FOTOGRAFOPROFESSIONISTA');


-- -----------------------------------------------------
-- 2. Fotografi amatoriali
-- -----------------------------------------------------

INSERT INTO FotografoAmatoriale (Email, Nome, Cognome, DataNascita, NomeUtente)
VALUES
    ('mario.rossi@example.com', 'Mario', 'Rossi', '2000-05-12', 'mario.rossi'),
    ('anna.bianchi@example.com', 'Anna', 'Bianchi', '1998-09-23', 'anna.bianchi'),

    ('paolo.neri@example.com', 'Paolo', 'Neri', '2001-02-14', 'paolo.neri'),
    ('francesca.galli@example.com', 'Francesca', 'Galli', '1997-07-30', 'francesca.galli'),
    ('marco.ferrari@example.com', 'Marco', 'Ferrari', '1999-12-05', 'marco.ferrari');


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
    ),
    (
        'andrea.conti@example.com',
        'Andrea',
        'Conti',
        '1982-06-21',
        'Fotografo specializzato in architettura e fotografia urbana.',
        'andrea.conti'
    ),
    (
        'sara.romano@example.com',
        'Sara',
        'Romano',
        '1992-04-15',
        'Fotografa specializzata in macrofotografia e natura.',
        'sara.romano'
    ),
    (
        'matteo.russo@example.com',
        'Matteo',
        'Russo',
        '1988-09-03',
        'Fotografo specializzato in astrofotografia e paesaggi notturni.',
        'matteo.russo'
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
    ('STREET_PHOTOGRAPHY', 'giulia.neri@example.com'),

    ('ARCHITETTURA', 'andrea.conti@example.com'),
    ('STREET_PHOTOGRAPHY', 'andrea.conti@example.com'),

    ('MACRO', 'sara.romano@example.com'),
    ('NATURA', 'sara.romano@example.com'),

    ('ASTROFOTOGRAFIA', 'matteo.russo@example.com'),
    ('PAESAGGIO', 'matteo.russo@example.com');


-- -----------------------------------------------------
-- 6. Professionisti seguiti dagli amatoriali
-- -----------------------------------------------------

INSERT INTO ConNotificheAttive (FotografoAmatoriale, FotografoProfessionista)
VALUES

    -- Mario Rossi
    ('mario.rossi@example.com', 'luca.verdi@example.com'),
    ('mario.rossi@example.com', 'giulia.neri@example.com'),
    ('mario.rossi@example.com', 'matteo.russo@example.com'),

    -- Anna Bianchi
    ('anna.bianchi@example.com', 'luca.verdi@example.com'),
    ('anna.bianchi@example.com', 'sara.romano@example.com'),

    -- Paolo Neri
    ('paolo.neri@example.com', 'giulia.neri@example.com'),
    ('paolo.neri@example.com', 'andrea.conti@example.com'),

    -- Francesca Galli
    ('francesca.galli@example.com', 'giulia.neri@example.com'),
    ('francesca.galli@example.com', 'sara.romano@example.com'),
    ('francesca.galli@example.com', 'matteo.russo@example.com'),

    -- Marco Ferrari
    ('marco.ferrari@example.com', 'luca.verdi@example.com'),
    ('marco.ferrari@example.com', 'andrea.conti@example.com');
