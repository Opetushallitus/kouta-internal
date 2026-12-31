# Kouta-internal

[![Kouta-internal](https://github.com/Opetushallitus/kouta-internal/actions/workflows/build.yml/badge.svg)](https://github.com/Opetushallitus/kouta-internal/actions/workflows/build.yml)

Tarjoaa rajapinnan OPH:n sisäisille palveluille uuden koulutustarjonnan indeksoituun dataan.

## Ylläpitäjä

Opiskelijavalinnat

## Arkkitehtuuri

Kouta-internal on Scalatralla toteutettu HTTP API, joka tarjoilee kouta-indeksoijan Elasticsearchiin indeksoimaa kouta-backendin dataa. Kouta-internal tallentaa ainoastaan sisäisen session omaan postgresql-kantaan.

## Kehitysympäristö

### Esivaatimukset

Asenna haluamallasi tavalla koneellesi

1. [IntelliJ IDEA](https://www.jetbrains.com/idea/) + [scala plugin](https://plugins.jetbrains.com/plugin/1347-scala)
2. [Docker](https://www.docker.com/get-started) (postgresia ja elasticsearchia varten)
3. [Maven](https://maven.apache.org/) Jos haluat ajaa komentoriviltä Mavenia,
   mutta idean Mavenilla pärjää kyllä hyvin, joten tämä ei ole pakollinen

Lisäksi tarvitset Java SDK:n ja Scala SDK:n (Unix pohjaisissa käyttöjärjestelmissä auttaa esim. [SDKMAN!](https://sdkman.io/)).

PostgreSQL kontti-image buildataan komennnolla:

```shell
# projektin juuressa
cd postgresql/docker
docker build --tag koutainternal-postgres .
```

Riittää ajaa kerran, mutta image täytyy buildata uudelleen jos `postgresql/docker`-hakemiston tiedostot muuttuvat (esim. pg_cron-konfiguraatio).

Kopioi lokaalia kehitystä varten `src/test/resources/dev-vars.template.yml` -> `src/test/resources/dev-vars.yml`. `dev-vars.yml` on ignoroitu Gitissä, jotta salasanat eivät päädy repoon. Asetuksia voi muuttaa muokkaamalla `dev-vars.yml`-tiedostoa ja käynnistämällä sovelluksen uudelleen.

Lokaalin HTTP-palvelimen portti voi asettaa erikseen JVM-parametrilla `-Dkouta-internal.port` (oletus `8098`).

### Migraatiot

Migraatiot ajetaan automaattisesti testien alussa tai kun kouta-internal käynnistetään. Kirjoitushetkellä projektissa on ainoastaan yksi migraatio, jossa luodaan sessio-taulu kantaan.

### Kehitystyökalut

Suositeltava kehitysympäristö on [IntelliJ IDEA](https://www.jetbrains.com/idea/) +
[scala plugin](https://plugins.jetbrains.com/plugin/1347-scala)

## Ajaminen

### Ajaminen lokaalisti

Ennen lokaalia ajoa täytyy olla elasticsearch pyörimässä. Kontin saa pystyyn kirjautumalla ecr:n ja sitten ajamalla

```shell
aws ecr get-login-password --region eu-west-1 --profile oph-utility | docker login --username AWS --password-stdin 190073735177.dkr.ecr.eu-west-1.amazonaws.com
docker run --rm --name kouta-elastic --env "discovery.type=single-node" -p 127.0.0.1:9200:9200 -p 127.0.0.1:9300:9300 190073735177.dkr.ecr.eu-west-1.amazonaws.com/utility/elasticsearch-kouta:7.17.3
```

Jonkin testiympäristön Elasticsearchia voi hyödyntää helposti seuraavanlaisen ssh-tunnelin avulla:

```
-L9200:konfo.es.hahtuvaopintopolku.fi:80
```

Lokaalin postgres-kannan voi käynnistää dockerilla (sen jälkeen kun kouta-internalin oma kontti-image on buildattu):

```shell
docker run --rm --name koutainternal-db -p 5476:5432 -e POSTGRES_USER=postgres -e POSTGRES_PASSWORD=ophoph -d koutainternal-postgres
```

Tämän jälkeen käynnistä Ideassa embeddedJettyLauncher.scala (right-click -> Run). Tämä käynnistää samalla postgresql kontin. Sovellus käynnistyy porttiin 8098 ja Swagger löytyy osoitteesta `http://localhost:8098/kouta-internal/swagger`. Lokaalin HTTP-palvelimen portti voi asettaa erikseen JVM-parametrilla `-Dkouta-internal.port` (oletus `8098`).

Asetuksia voi muuttaa muokkaamalla `dev-vars.yml`-tiedostoa ja käynnistämällä sovelluksen uudelleen.

## Testien ajaminen

Testejä varten täytyy Docker daemon olla käynnissä.

Testit voi ajaa ideassa Maven ikkunasta valitsemalla test lifecycle phasen kouta-internalin kohdalta tai avaamalla Edit Configurations valikon ja luomalla uuden Maven run configurationin jolle laitetaan working directoryksi projektin juurikansio ja Command line komennoksi test. Tämän jälkeen konfiguraatio ajoon.

Yksittäisen testisuiten tai testin voi ajaa ottamalla right-click halutun testiclassin tai funktion päältä, run -> scalaTest.

Jos Maven on asennettuna, voi testit ajaa myös komentoriviltä `mvn test` komennolla tai rajaamalla ajettavien testejä `mvn test -Dsuites="<testiluokan nimet pilkulla erotettuna>"`. Esimerkiksi `mvn test -Dsuites="fi.oph.kouta.internal.integration.HakukohdeSpec"`

Testit käynnistävät Elasticsearchin ja postgresql:n docker-konteissa satunnaisiin vapaisiin portteihin.

### Testidata

Katso kouta-indeksoijan readme:stä kuinka saat lokaaliin elasticsearchiin indeksoitua dataa. Tämän jälkeen käynnistä kouta-internal tätä lokaalia elasticsearchia vasten.

## Ympäristöt

### Testiympäristöt

Testiympäristöjen swaggerit löytyvät seuraavista osoitteista:

- [untuva](https://virkailija.untuvaopintopolku.fi/kouta-internal/swagger)
- [hahtuva](https://virkailija.hahtuvaopintopolku.fi/kouta-internal/swagger)
- [QA eli pallero](https://virkailija.testiopintopolku.fi/kouta-internal/swagger)

### Asennus

Asennus hoituu samoilla työkaluilla kuin muidenkin OPH:n palvelujen. [Cloud-basen dokumentaatiosta](https://github.com/Opetushallitus/cloud-base/tree/master/docs) ja ylläpidolta löytyy apuja.

### Lokit

Lokit löytyvät AWS:n CloudWatchista. Log groupin nimemssä on etuliitteenä ympäristön nimi, esim. untuva-app-kouta-internal

## Koodin tyyli

Projekti käyttää [Scalafmt](https://scalameta.org/scalafmt/) formatteria ja mavenin [Spotless](https://github.com/diffplug/spotless/tree/master/plugin-maven) pluginia koodin formatoinnin tarkastamiseen. Koodin tyyli korjataan käännöksen yhteydessä ajamalla spotless:apply. Voit vaihtaa idean scalan code style asetuksista formatteriksi scalafmt ja laittaa vaikka päälle automaattisen formatoinnin tallennuksen yhteydessä. Spotlessin voi ajaa lokaalisti komennolla `mvn spotless:check` tai idean maven-valikosta.
