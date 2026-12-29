# Configurazione del servizio Catalogo

Il file reale `config.properties` non deve essere versionato.

1. Copiare `config.properties.example` in `config.properties` nella directory di lavoro da cui viene avviato Tomcat (oppure indicare il percorso assoluto con la variabile d'ambiente `CATALOGO_CONFIG`).
2. Impostare uno username e una password amministrativi nuovi e non riutilizzati.
3. Verificare che il processo Tomcat possa leggere il file.

Il servizio legge anche le variabili d'ambiente `DB_URL`, `DB_USER`, `DB_PASSWORD`, `ADMIN_USERNAME` e `ADMIN_PASSWORD`; queste hanno precedenza sui valori del file.
