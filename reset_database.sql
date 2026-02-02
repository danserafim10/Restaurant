-- Script pentru resetarea bazei de date
-- Rulează în SQL Shell (psql) după ce te conectezi la baza restaurant_laandrei

-- Șterge toate tabelele
DROP TABLE IF EXISTS comandaitems CASCADE;
DROP TABLE IF EXISTS comenzi CASCADE;
DROP TABLE IF EXISTS users CASCADE;
DROP TABLE IF EXISTS mese CASCADE;
DROP TABLE IF EXISTS oferte CASCADE;
DROP TABLE IF EXISTS produs CASCADE;

-- Mesaj confirmare
SELECT 'Baza de date resetata! Acum porneste aplicatia pentru a recrea tabelele si utilizatorii.' as status;

