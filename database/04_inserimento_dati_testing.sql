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


-- -----------------------------------------------------
-- 7. Conversazioni
-- -----------------------------------------------------

INSERT INTO Conversazione (
    FotografoAmatoriale,
    FotografoProfessionista,
    DataCreazione
)
VALUES
    -- Mario Rossi - Luca Verdi
    (
        'mario.rossi@example.com',
        'luca.verdi@example.com',
        '2026-12-18 10:30:00'
    ),

    -- Mario Rossi - Giulia Neri
    (
        'mario.rossi@example.com',
        'giulia.neri@example.com',
        '2026-12-19 14:15:00'
    ),

    -- Anna Bianchi - Luca Verdi
    (
        'anna.bianchi@example.com',
        'luca.verdi@example.com',
        '2026-12-20 09:00:00'
    ),

    -- Paolo Neri - Andrea Conti
    (
        'paolo.neri@example.com',
        'andrea.conti@example.com',
        '2026-12-20 16:45:00'
    ),

    -- Francesca Galli - Sara Romano
    (
        'francesca.galli@example.com',
        'sara.romano@example.com',
        '2026-12-21 11:20:00'
    ),

    -- Marco Ferrari - Matteo Russo
    -- Conversazione ancora priva di messaggi
    (
        'marco.ferrari@example.com',
        'matteo.russo@example.com',
        '2026-12-21 15:00:00'
    );


-- -----------------------------------------------------
-- 8. Messaggi
-- -----------------------------------------------------

INSERT INTO Messaggio (
    FotografoAmatoriale,
    FotografoProfessionista,
    NumeroMessaggio,
    RuoloMittente,
    Contenuto,
    DataInvio
)
VALUES

    -- =============================================
    -- Conversazione: Mario Rossi - Luca Verdi
    -- =============================================

    (
        'mario.rossi@example.com',
        'luca.verdi@example.com',
        1,
        'FOTOGRAFOAMATORIALE',
        'Buongiorno Luca, vorrei chiederti un consiglio sulla fotografia di paesaggio. Come posso ottenere una maggiore nitidezza nelle mie foto?',
        '2026-12-18 10:35:00'
    ),
    (
        'mario.rossi@example.com',
        'luca.verdi@example.com',
        2,
        'FOTOGRAFOPROFESSIONISTA',
        'Buongiorno Mario! Ti consiglio innanzitutto di utilizzare un treppiede e di prestare attenzione alla messa a fuoco. Anche la scelta del diaframma è importante.',
        '2026-12-18 11:10:00'
    ),
    (
        'mario.rossi@example.com',
        'luca.verdi@example.com',
        3,
        'FOTOGRAFOAMATORIALE',
        'Grazie per il consiglio! Proverò sicuramente a utilizzare un treppiede durante la mia prossima uscita fotografica.',
        '2026-12-18 11:25:00'
    ),

    -- =============================================
    -- Conversazione: Mario Rossi - Giulia Neri
    -- =============================================

    (
        'mario.rossi@example.com',
        'giulia.neri@example.com',
        1,
        'FOTOGRAFOAMATORIALE',
        'Ciao Giulia, sto iniziando a interessarmi alla street photography. Quali sono gli aspetti più importanti da considerare?',
        '2026-12-19 14:20:00'
    ),
    (
        'mario.rossi@example.com',
        'giulia.neri@example.com',
        2,
        'FOTOGRAFOPROFESSIONISTA',
        'Ciao Mario! Ti suggerisco di concentrarti sulla composizione e sulla capacità di cogliere momenti spontanei. Cerca di osservare attentamente ciò che accade intorno a te.',
        '2026-12-19 15:00:00'
    ),

    -- =============================================
    -- Conversazione: Anna Bianchi - Luca Verdi
    -- =============================================

    (
        'anna.bianchi@example.com',
        'luca.verdi@example.com',
        1,
        'FOTOGRAFOAMATORIALE',
        'Buongiorno, ho visto le tue fotografie naturalistiche e vorrei sapere come riesci a ottenere colori così equilibrati.',
        '2026-12-20 09:05:00'
    ),
    (
        'anna.bianchi@example.com',
        'luca.verdi@example.com',
        2,
        'FOTOGRAFOPROFESSIONISTA',
        'Buongiorno Anna! Cerco sempre di impostare correttamente il bilanciamento del bianco e di evitare un eccessivo intervento in post-produzione.',
        '2026-12-20 09:40:00'
    ),
    (
        'anna.bianchi@example.com',
        'luca.verdi@example.com',
        3,
        'FOTOGRAFOAMATORIALE',
        'Capisco, grazie! Cercherò di prestare maggiore attenzione al bilanciamento del bianco.',
        '2026-12-20 10:00:00'
    ),
    (
        'anna.bianchi@example.com',
        'luca.verdi@example.com',
        4,
        'FOTOGRAFOAMATORIALE',
        'Avrei anche un dubbio sulla scelta degli ISO quando fotografo in condizioni di scarsa illuminazione.',
        '2026-12-20 10:15:00'
    ),

    -- =============================================
    -- Conversazione: Paolo Neri - Andrea Conti
    -- =============================================

    (
        'paolo.neri@example.com',
        'andrea.conti@example.com',
        1,
        'FOTOGRAFOAMATORIALE',
        'Ciao Andrea, vorrei migliorare le mie fotografie di architettura. Come posso evitare le linee prospettiche troppo inclinate?',
        '2026-12-20 16:50:00'
    ),
    (
        'paolo.neri@example.com',
        'andrea.conti@example.com',
        2,
        'FOTOGRAFOPROFESSIONISTA',
        'Ciao Paolo! Puoi utilizzare un obiettivo decentrabile oppure correggere la prospettiva in post-produzione. Cerca comunque di mantenere la fotocamera il più possibile in bolla.',
        '2026-12-20 17:30:00'
    ),

    -- =============================================
    -- Conversazione: Francesca Galli - Sara Romano
    -- =============================================

    (
        'francesca.galli@example.com',
        'sara.romano@example.com',
        1,
        'FOTOGRAFOAMATORIALE',
        'Buongiorno Sara, mi piacerebbe iniziare a fotografare piccoli insetti. Quale attrezzatura mi consiglieresti?',
        '2026-12-21 11:25:00'
    ),
    (
        'francesca.galli@example.com',
        'sara.romano@example.com',
        2,
        'FOTOGRAFOPROFESSIONISTA',
        'Buongiorno Francesca! Per iniziare ti consiglierei un obiettivo macro e un buon sistema di illuminazione. Anche la stabilità della fotocamera è fondamentale.',
        '2026-12-21 12:00:00'
    ),
    (
        'francesca.galli@example.com',
        'sara.romano@example.com',
        3,
        'FOTOGRAFOAMATORIALE',
        'Grazie mille! Inizierò a informarmi sugli obiettivi macro.',
        '2026-12-21 12:15:00'
    );