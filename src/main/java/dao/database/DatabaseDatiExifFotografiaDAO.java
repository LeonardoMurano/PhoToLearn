package dao.database;

import dao.interfacce.database.DatabaseDatiExifFotografiaDAOPersistence;
import model.DatiExifFotografia;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Objects;

public class DatabaseDatiExifFotografiaDAO extends DatabaseAbstractDAO implements DatabaseDatiExifFotografiaDAOPersistence {

    /** Non possiede una propria cache: è previsto il recupero di DatiExifFotografia composta da Fotografia sempre
     * all'interno di un'unica transazione: è sufficiente la cache di Fotografia per verificare se DatiExifFotografia
     * è presente o meno in memoria.
     */


    @Override
    public void registra(
            DatiExifFotografia datiExifFotografia,
            long idFotografia,
            Connection connection
    ) {
        // Verifica validità riferimenti passati come parametri attuali
        Objects.requireNonNull(datiExifFotografia);
        Objects.requireNonNull(connection);

        String procedura = "{CALL AggiornaDatiExifFotografia(?, ?, ?, ?, ?, ?, ?, ?)}";

        try (CallableStatement statement = connection.prepareCall(procedura)) {

            /** Controllo if su datiExifFotografia.getData(), datiExifFotografia.getOrario()
             *  dato che Date.ValueOf(), Time.ValueOf() restituiscono NullPointerException se
             *  il parametro attuale è ==null
             */

            if (datiExifFotografia.getData() != null) {
                statement.setDate(1, java.sql.Date.valueOf(datiExifFotografia.getData()));
            } else {
                statement.setNull(1, Types.DATE);
            }

            if (datiExifFotografia.getOrario() != null) {
                statement.setTime(2, java.sql.Time.valueOf(datiExifFotografia.getOrario()));
            } else {
                statement.setNull(2, Types.TIME);
            }

            statement.setString(3, datiExifFotografia.getModelloFotocamera());
            statement.setBigDecimal(4, datiExifFotografia.getDiaframma());
            statement.setString(5, datiExifFotografia.getTempoPosa());
            statement.setObject(6, datiExifFotografia.getIso());
            statement.setObject(7, datiExifFotografia.getOrientamento());
            statement.setLong(8, idFotografia);

            statement.execute();

        } catch (SQLException ex) {
            throw handleSQLException(
                    "Errore durante l'aggiornamento dei dati EXIF della fotografia.",
                    ex
            );
        }
    }


    @Override
    public DatiExifFotografia findByFotografia(
            long idFotografia,
            Connection connection
    ) {

        Objects.requireNonNull(connection);

        if (idFotografia <= 0) {
            throw new IllegalArgumentException(
                    "L'identificativo della fotografia deve essere positivo."
            );
        }

        String sql = "{CALL CercaDatiExifFotografia(?)}";

        LocalDate data;
        LocalTime orario;
        String modelloFotocamera;
        BigDecimal diaframma;
        String tempoPosa;
        Integer iso;
        Integer orientamento;

        try (CallableStatement statement = connection.prepareCall(sql)) {

            statement.setLong(1, idFotografia);

            try (ResultSet resultSet = statement.executeQuery()) {

                // Verifica se il resultSet possiede un risultato non nullo
                if (!resultSet.next()) {
                    return null;
                }

                Date dataSQL = resultSet.getDate("Data");
                Time orarioSQL = resultSet.getTime("Orario");

                // I controlli if servono a evitare NullPointerException sollevata da toLocalDate(), toLocalTime()


                if (dataSQL != null) {
                    data = dataSQL.toLocalDate();
                } else {
                    data = null;
                }


                if (orarioSQL != null) {
                    orario = orarioSQL.toLocalTime();
                } else {
                    orario = null;
                }

                modelloFotocamera = resultSet.getString("ModelloFotocamera");
                diaframma = resultSet.getBigDecimal("Diaframma");
                tempoPosa = resultSet.getString("TempoPosa");

                // Controllo if necessario perchè getInt() restituisce 0 se resultSet.wasNull()==true
                int valoreIso = resultSet.getInt("Iso");
                if (!resultSet.wasNull()) {
                    iso = valoreIso;
                } else {
                    iso = null;
                }

                // Controllo if necessario perché getInt() restituisce 0 se resultSet.wasNull()==true
                int valoreOrientamento = resultSet.getInt("Orientamento");

                if (!resultSet.wasNull()) {
                    orientamento = valoreOrientamento;
                } else {
                    orientamento = null;
                }
            }

        } catch (SQLException ex) {

            throw handleSQLException(
                    "Errore durante il recupero dei dati EXIF della fotografia.",
                    ex
            );
        }

        return new DatiExifFotografia(
                data,
                orario,
                modelloFotocamera,
                diaframma,
                tempoPosa,
                iso,
                orientamento
        );
    }
}
