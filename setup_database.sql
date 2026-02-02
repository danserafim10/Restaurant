-- SQL Setup Script pentru Restaurant La Andrei - Iterația 6

-- Creare bază de date (rulează ca administrator PostgreSQL)
-- DROP DATABASE IF EXISTS restaurant_laandrei;
CREATE DATABASE restaurant_laandrei
    WITH
    ENCODING = 'UTF8'
    LC_COLLATE = 'Romanian_Romania.1250'
    LC_CTYPE = 'Romanian_Romania.1250'
    TEMPLATE = template0;

-- Conectează-te la baza de date nouă (comandă psql)
-- Rulează în SQL Shell: \c restaurant_laandrei
-- SAU în IntelliJ: selectează manual baza de date din dropdown

-- Tabelul va fi creat automat de Hibernate la prima rulare
-- Dar iată schema pentru referință:

/*
CREATE TABLE produse (
    id BIGSERIAL PRIMARY KEY,
    tip_produs VARCHAR(31) NOT NULL,  -- 'PRODUS', 'MANCARE', 'BAUTURA'
    nume VARCHAR(255) NOT NULL,
    pret DOUBLE PRECISION NOT NULL,
    categorie VARCHAR(255),
    gramaj_volum VARCHAR(50),
    gramaj INTEGER,     -- folosit doar pentru MANCARE
    volum INTEGER       -- folosit doar pentru BAUTURA
);

-- Index pentru căutare rapidă după tip
CREATE INDEX idx_produse_tip ON produse(tip_produs);

-- Index pentru căutare după categorie
CREATE INDEX idx_produse_categorie ON produse(categorie);
*/

-- Verificare tabel (după ce aplicația a rulat prima dată)
-- SELECT * FROM produse;

-- Query-uri utile pentru testare
-- SELECT tip_produs, COUNT(*) FROM produse GROUP BY tip_produs;
-- SELECT * FROM produse WHERE tip_produs = 'MANCARE';
-- SELECT * FROM produse WHERE tip_produs = 'BAUTURA';

