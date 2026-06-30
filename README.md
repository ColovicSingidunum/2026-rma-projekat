# Self Storage - Android klijent

Android aplikacija za Self Storage sistem - mobilni klijent kroz koji korisnik pregleda skladišne
jedinice, rezerviše ih i upravlja svojim zakupima. Projekat iz predmeta Razvoj mobilnih aplikacija
(RMA).

Aplikacija je samo klijent - sve podatke dobija sa REST backenda (Spring Boot servis iz
`2026-isa-projekat`).

## Funkcionalnosti

- Registracija, prijava i izmena lozinke (JWT se čuva lokalno)
- Pregled tipova jedinica i samog kataloga jedinica, sa detaljima
- Pravljenje i otkazivanje rezervacija
- Zakupi - kreiranje, produženje i raskidanje, uz pregled svojih aktivnih zakupa

## Tech stack

- Java, Android SDK (`minSdk 24`, `targetSdk 36`)
- Retrofit + OkHttp + Gson za komunikaciju sa API-jem
- Room za lokalni keš
- ViewModel / LiveData, Material Components
- Jedna `Activity` + fragmenti za navigaciju

## Podešavanje

Aplikacija očekuje da backend već radi. Adresa servera je u
`app/src/main/java/com/selfstorage/rma/data/remote/RetrofitClient.java`:

```java
private static final String BASE_URL = "http://192.168.0.12:8080/";
```

Promeniti `BASE_URL` na adresu na kojoj se vrti backend. Ako se testira na emulatoru a backend je
na istom računaru, koristiti `http://10.0.2.2:8080/`. Za fizički telefon staviti IP adresu računara
u lokalnoj mreži.

> Saobraćaj ide preko običnog HTTP-a. Cleartext je već dozvoljen u
> `res/xml/network_security_config.xml`, pa nema dodatnog podešavanja - dovoljno je promeniti `BASE_URL`.

## Pokretanje

Otvoriti projekat u Android Studiju i pokrenuti na emulatoru ili uređaju. Iz terminala:

```bash
./gradlew installDebug
```

## Struktura

```
app/src/main/java/com/selfstorage/rma/
  data/remote/    Retrofit klijent, API interfejs, interceptori
  ui/             ekrani po celinama (auth, catalog, rental, myrentals, account)
  util/           SessionManager i pomoćne klase
```
