# Varnostna politika (Security Policy)

Ta repozitorij vsebuje izobraževalno aplikacijo **AvtoKatalog (NavigationShowcaseApp)**, izdelano pri predmetu Razvoj mobilnih aplikacij. Aplikacija ni namenjena produkcijski uporabi.

## Podprte različice

| Različica | Podprta |
|-----------|---------|
| 1.0 (veja `main`) | ✅ |

## Prijava ranljivosti

Če ste našli varnostno ranljivost, jo prosim **ne objavljajte javno** (npr. kot javni Issue). Prijavite jo zasebno:

- prek zavihka **Security → Report a vulnerability** na tem repozitoriju (GitHub Private Vulnerability Reporting), ali
- po e-pošti: **rene.remskar@tscng.org**

V prijavi navedite:

- opis ranljivosti in njen vpliv,
- korake za ponovitev,
- različico aplikacije in napravo (različica Androida).

Na prijavo bom odgovoril v 7 dneh. Ko bo ranljivost odpravljena, bo popravek objavljen v veji `main`.

## Obravnava podatkov in dovoljenj

- Aplikacija **ne zahteva nobenih posebnih dovoljenj** in **ne dostopa do interneta**.
- Vsi podatki (avtomobili, priljubljeni elementi) so shranjeni lokalno na napravi v zbirki SQLite, nastavitve pa v `SharedPreferences`.
- Aplikacija ne zbira, ne pošilja in ne deli osebnih podatkov. Deljenje (`Intent.ACTION_SEND`) se izvede samo na izrecno zahtevo uporabnika.
- V repozitoriju ni gesel, API ključev ali podpisnih ključev (`keystore`). Datoteke s skrivnostmi se ne smejo objavljati.

## Opomba

Podatki o avtomobilih (moč, cena) so okvirni in namenjeni predstavitvi. Aplikacija je namenjena učenju in ne ponuja jamstev glede varnosti ali delovanja.
