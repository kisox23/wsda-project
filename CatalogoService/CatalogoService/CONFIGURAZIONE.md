# Configurazione del servizio Catalogo

Il file reale `config.properties` non deve essere versionato.

## Configurazione locale per eseguire e consegnare il progetto

Dalla directory `CatalogoService/CatalogoService`:

```bash
cp config.properties.example src/main/resources/config.properties
```

Modificare poi username e password amministrativi nel file appena creato. Il file e ignorato da Git, ma resta dentro `src/main/resources` sul proprio computer e puo essere incluso nella cartella `src/main` condivisa con il docente, che richiede anche il file di configurazione.

## Configurazione esterna

Per tenere la configurazione fuori dal WAR, si puo invece creare un file `config.properties` esterno e indicarne il percorso assoluto con la variabile d'ambiente `CATALOGO_CONFIG`. In assenza di un file esterno, il servizio cerca `config.properties` tra le risorse applicative.

Le variabili d'ambiente `DB_URL`, `DB_USER`, `DB_PASSWORD`, `ADMIN_USERNAME` e `ADMIN_PASSWORD` hanno precedenza sui valori del file.
