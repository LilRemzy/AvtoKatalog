# AvtoKatalog (NavigationShowcaseApp)

V tej nalogi sem naredil demonstracijsko aplikacijo **AvtoKatalog**, ki prikazuje različne načine uporabniške navigacije in delo z meniji v Androidu. Aplikacija je katalog avtomobilov v treh kategorijah (Limuzine, SUV-ji, Električni). Ima štiri aktivnosti: `MainActivity` (predal, zavihki, seznami), `DetailActivity` (podrobnosti avtomobila), `FormActivity` (dodajanje in urejanje) ter `SettingsActivity` (nastavitve). Uporabnik avtomobile pregleduje po kategorijah, išče, razvršča, dodaja, ureja, briše, deli in označuje med priljubljene. Podatki se trajno shranjujejo na napravi, strežnik ni potreben.

## Cilji

- izdelati novo aplikacijo z imenom `NavigationShowcaseApp` s predlogo Empty Views Activity in programskim jezikom Java,
- v `MainActivity` pripraviti glavni zaslon z nazivom, opisom, slikovnimi gumbi za kategorije (Limuzine, SUV-ji, Električni) in horizontalnim vrtiljakom priporočenih avtomobilov (`RecyclerView`),
- izdelati navigacijski predal (`DrawerLayout` + `NavigationView`) z glavo (`nav_header_main.xml`) in menijem (`drawer_menu.xml`), ki se samodejno zapre ob izbiri,
- prikazati kategorije z zavihki (`TabLayout` + `ViewPager2` + `FragmentStateAdapter` + `TabLayoutMediator`), kjer vsak zavihek vsebuje svoj `Fragment`,
- elemente prikazati z `RecyclerView` v seznamskem (`LinearLayoutManager`) in mrežnem (`GridLayoutManager`) prikazu,
- ob kliku na element z `Intent` odpreti `DetailActivity`, v kateri so naslov, podnaslov, slika, kategorija, dodatni podatki in daljši opis v `ScrollView`,
- na podrejenih zaslonih omogočiti puščico Up z `android:parentActivityName` v `AndroidManifest.xml`,
- implementirati kontekstni meni (`registerForContextMenu`, `onCreateContextMenu`, `onContextItemSelected`) z možnostmi Uredi, Deli, Izbriši, Priljubljeno in Kopiraj,
- implementirati meni z možnostmi (iskanje s `SearchView`, dodajanje, razvrščanje, preklop seznam/mreža, nastavitve, o aplikaciji),
- dodati `FloatingActionButton`, ki odpre obrazec z `EditText`, `Spinner`, `RadioGroup`, `CheckBox` in `Button` ter preverjanjem obveznih polj,
- pri brisanju prikazati `AlertDialog` z gumboma **IZBRIŠI** in **PREKLIČI**,
- deliti z implicitnim `Intent` (`ACTION_SEND`) in kopirati v odložišče s `ClipboardManager`,
- podatke trajno shraniti v SQLite, nastavitve pa v `SharedPreferences`,
- uporabniku sporočati z `Toast` in `Snackbar`,
- vsa uporabniku vidna besedila zapisati v `strings.xml`,
- spremeniti privzeto ikono aplikacije,
- generirati datoteko `.apk` in aplikacijo namestiti na telefon z Androidom.

## Delovanje aplikacije

| Element | Kaj naredi | Uporabljeno |
|---------|-----------|-------------|
| **Navigacijski predal** | odpre se s hamburger ikono ali potegom z levega roba, izbira kategorije odpre ustrezen zavihek | `DrawerLayout` + `NavigationView` + `ActionBarDrawerToggle` |
| **Gumbi kategorij** | s tem se z glavnega zaslona odpre seznam kategorije (Descendant Navigation) | `MaterialButton` + `TabLayout` |
| **Zavihki** | prehajanje s klikom ali potegom (Lateral Navigation), brez novih vnosov v Back Stack | `TabLayout` + `ViewPager2` + `FragmentStateAdapter` + `TabLayoutMediator` |
| **Vrtiljak** | horizontalni seznam priporočenih avtomobilov, klik odpre podrobnosti | `RecyclerView` (horizontalni `LinearLayoutManager`) |
| **Seznam / mreža** | preklop prikaza prek menija z možnostmi, izbira se shrani | `RecyclerView` + `LinearLayoutManager` / `GridLayoutManager` |
| **Podrobnosti** | prikaz izbranega avtomobila, puščica Up vrne na glavni zaslon (Ancestral Navigation) | `Intent` + `putExtra` + `ScrollView` + `android:parentActivityName` |
| **Kontekstni meni** | dolg dotik na element: Uredi, Deli, Izbriši, Priljubljeno, Kopiraj | `registerForContextMenu` + `onCreateContextMenu` + `onContextItemSelected` + `MenuInflater` |
| **Meni z možnostmi** | iskanje, dodajanje, preklop prikaza (ikone) ter razvrščanje, filter priljubljenih, nastavitve in o aplikaciji (Overflow) | `onCreateOptionsMenu` + `SearchView` |
| **FAB** | odpre obrazec za dodajanje avtomobila, podatki se pred shranjevanjem preverijo | `FloatingActionButton` + `TextInputLayout` + `Spinner` + `RadioGroup` + `CheckBox` |
| **Izbriši** | potrditveno okno, po potrditvi se element odstrani in prikazi se osvežijo | `AlertDialog.Builder` + `Snackbar` |
| **Deli** | pošlje podatke avtomobila v izbrano aplikacijo | `Intent.ACTION_SEND` |
| **Kopiraj** | naslov in opis se kopirata v odložišče | `ClipboardManager` |
| **Priljubljeno** | dodajanje/odstranjevanje med priljubljene, seznam v predalu | SQLite + `RecyclerView` |
| **Nastavitve** | tema (svetla/temna/sistemska), velikost pisave, privzet prikaz in razvrščanje | `SharedPreferences` + `AppCompatDelegate` |
| **O aplikaciji** | naziv, različica, avtor in opis aplikacije | `MaterialAlertDialogBuilder` |

## Zaslonske slike aplikacije
<img width="200" height="411" alt="Slika1" src="https://github.com/user-attachments/assets/7ad9b3d0-b1e2-4cb2-93cf-f8c44f9b4fd1" />
<img width="200" height="411" alt="Slika2" src="https://github.com/user-attachments/assets/27a1ed15-c7d8-4a91-80b8-0e05d4d63f2b" />
<img width="200" height="411" alt="Slika3" src="https://github.com/user-attachments/assets/185fb53d-1cd6-41a6-b292-7c1bdde3cd08" />
<img width="200" height="411" alt="Slika4" src="https://github.com/user-attachments/assets/2a7ae004-6cb6-4ee4-be0a-ddacaa9f103e" />
<img width="200" height="411" alt="Slika5" src="https://github.com/user-attachments/assets/97f67afb-e7ae-4ed4-8f4b-cbc17bc9243d" />
<img width="200" height="411" alt="Slika6" src="https://github.com/user-attachments/assets/f60e0d0c-5aed-44e9-a5da-93adfcc00ae5" />
<img width="200" height="411" alt="Slika7" src="https://github.com/user-attachments/assets/31d09c8b-9d0d-44a3-adcd-da5e832c46cf" />
<img width="200" height="411" alt="Slika8" src="https://github.com/user-attachments/assets/eeb3321c-5d5e-4cfe-823f-ebc003f18364" />

## Tehnologije

- Java, AndroidX (`AppCompatActivity`, `Fragment`, `RecyclerView`, `ViewPager2`)
- Material Components (`NavigationView`, `TabLayout`, `FloatingActionButton`, `TextInputLayout`, `MaterialAlertDialogBuilder`)
- XML postavitve (`DrawerLayout`, `CoordinatorLayout`, `ScrollView`, `LinearLayout`) in meniji v `res/menu`
- SQLite (`SQLiteOpenHelper`) in `SharedPreferences`
- Image Asset Studio za ikono aplikacije
