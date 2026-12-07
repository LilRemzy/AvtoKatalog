package com.example.avtokatalog;

import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Color;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.style.ForegroundColorSpan;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.widget.SearchView;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.navigation.NavigationView;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

import java.util.List;

/**
 * Glavna aktivnost: navigacijski predal (DrawerLayout + NavigationView), glavni zaslon z vrtiljakom,
 * zavihki (TabLayout + ViewPager2), meni z možnostmi in FloatingActionButton.
 */
public class MainActivity extends BaseActivity implements NavigationView.OnNavigationItemSelectedListener {

    private static final int NACIN_DOMOV = 0;
    private static final int NACIN_ZAVIHKI = 1;
    private static final int NACIN_SEZNAM = 2;

    private DrawerLayout drawer;
    private NavigationView nav;
    private TabLayout tabLayout;
    private ViewPager2 viewPager;
    private View domovLayout;
    private View seznamContainer;
    private RecyclerView carousel;

    private Menu menu;
    private MenuItem iskanjeItem;

    private DbHelper db;
    private Prefs prefs;

    private int nacin = NACIN_DOMOV;
    private String iskanje = "";
    private boolean iskanjeIzDomov = false;

    private final int[] sortIds = {R.id.sort_naziv_asc, R.id.sort_naziv_desc, R.id.sort_cena_asc,
            R.id.sort_cena_desc, R.id.sort_letnik};
    private final int[] kategorijeNavIds = {R.id.nav_limuzine, R.id.nav_suv, R.id.nav_elektricni};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = DbHelper.get(this);
        prefs = new Prefs(this);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        drawer = findViewById(R.id.drawer_layout);
        nav = findViewById(R.id.nav_view);
        tabLayout = findViewById(R.id.tab_layout);
        viewPager = findViewById(R.id.view_pager);
        domovLayout = findViewById(R.id.home_layout);
        seznamContainer = findViewById(R.id.list_container);
        carousel = findViewById(R.id.rv_carousel);

        // Hamburger ikona v naslovni vrstici + odpiranje predala
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(this, drawer, toolbar,
                R.string.odpri_predal, R.string.zapri_predal);
        drawer.addDrawerListener(toggle);
        toggle.syncState();
        nav.setNavigationItemSelectedListener(this);

        // Zavihki: ViewPager2 + FragmentStateAdapter + TabLayoutMediator
        String[] imena = Kategorije.imena(this);
        viewPager.setAdapter(new KategorijeAdapter(this));
        new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> tab.setText(imena[position])).attach();
        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                if (nacin == NACIN_ZAVIHKI) {
                    nav.setCheckedItem(kategorijeNavIds[position]);
                }
            }
        });

        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                if (nacin != NACIN_ZAVIHKI) {
                    prikaziZavihke(tab.getPosition());
                }
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {
                if (nacin != NACIN_ZAVIHKI) {
                    prikaziZavihke(tab.getPosition());
                }
            }
        });

        // Vrtiljak
        carousel.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));

        // Gumbi kategorij na glavnem zaslonu (Descendant Navigation)
        findViewById(R.id.btn_limuzine).setOnClickListener(v -> prikaziZavihke(0));
        findViewById(R.id.btn_suv).setOnClickListener(v -> prikaziZavihke(1));
        findViewById(R.id.btn_elektricni).setOnClickListener(v -> prikaziZavihke(2));

        // FloatingActionButton: dodajanje novega elementa
        findViewById(R.id.fab).setOnClickListener(v -> startActivity(FormActivity.intent(this, -1)));

        // Back Navigation
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawer.isDrawerOpen(GravityCompat.START)) {
                    drawer.closeDrawer(GravityCompat.START);
                } else if (iskanjeItem != null && iskanjeItem.isActionViewExpanded()) {
                    iskanjeItem.collapseActionView();
                } else if (nacin != NACIN_ZAVIHKI) {
                    prikaziZavihke(0);
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });

        // Obnovitev stanja (npr. po rotaciji)
        int shranjenNacin = savedInstanceState == null ? NACIN_ZAVIHKI : savedInstanceState.getInt("nacin", NACIN_ZAVIHKI);
        if (shranjenNacin == NACIN_DOMOV) {
            prikaziDomov();
        } else if (shranjenNacin == NACIN_SEZNAM && savedInstanceState.getBoolean("priljubljene")) {
            prikaziSeznam(true);
        } else {
            prikaziZavihke(savedInstanceState == null ? 0 : savedInstanceState.getInt("zavihek", 0));
        }
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt("nacin", nacin);
        outState.putInt("zavihek", viewPager.getCurrentItem());
        outState.putBoolean("priljubljene", nacin == NACIN_SEZNAM && !iskanjeIzDomov);
    }

    @Override
    protected void onResume() {
        super.onResume();
        osveziMenu();
        osvezi();
    }

    // ------------------------------------------------------------------ načini prikaza

    private void prikaziDomov() {
        ocistiSeznam();
        nacin = NACIN_DOMOV;
        domovLayout.setVisibility(View.VISIBLE);
        viewPager.setVisibility(View.GONE);
        tabLayout.setVisibility(View.VISIBLE);
        seznamContainer.setVisibility(View.GONE);
        nastaviNaslov(getString(R.string.app_name));
        nav.setCheckedItem(R.id.nav_domov);
        osveziKaruzel();
    }

    private void prikaziZavihke(int indeks) {
        ocistiSeznam();
        nacin = NACIN_ZAVIHKI;
        domovLayout.setVisibility(View.GONE);
        seznamContainer.setVisibility(View.GONE);
        viewPager.setVisibility(View.VISIBLE);
        tabLayout.setVisibility(View.VISIBLE);
        viewPager.setCurrentItem(indeks, false);
        nastaviNaslov(getString(R.string.kategorije_avtomobilov));
        nav.setCheckedItem(kategorijeNavIds[indeks]);
    }

    private void prikaziSeznam(boolean samoPriljubljene) {
        nacin = NACIN_SEZNAM;
        domovLayout.setVisibility(View.GONE);
        viewPager.setVisibility(View.GONE);
        tabLayout.setVisibility(View.VISIBLE);
        seznamContainer.setVisibility(View.VISIBLE);
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.list_container, AvtoListFragment.nov(null, samoPriljubljene))
                .commit();
        if (samoPriljubljene) {
            nastaviNaslov(getString(R.string.priljubljeno));
            nav.setCheckedItem(R.id.nav_priljubljeno);
        } else {
            nastaviNaslov(getString(R.string.rezultati_iskanja));
        }
    }

    private void ocistiSeznam() {
        FragmentManager fm = getSupportFragmentManager();
        Fragment f = fm.findFragmentById(R.id.list_container);
        if (f != null) {
            fm.beginTransaction().remove(f).commit();
        }
    }

    private void nastaviNaslov(String naslov) {
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(naslov);
        }
    }

    // ------------------------------------------------------------------ osveževanje

    /** Osveži vse prikazane sezname in vrtiljak. */
    public void osvezi() {
        for (Fragment f : getSupportFragmentManager().getFragments()) {
            if (f instanceof AvtoListFragment && f.isAdded()) {
                ((AvtoListFragment) f).reload();
            }
        }
        osveziKaruzel();
    }

    private void osveziKaruzel() {
        List<Avto> priporoceni = db.priporoceni();
        carousel.setAdapter(new CarouselAdapter(priporoceni,
                a -> startActivity(DetailActivity.intent(this, a.id))));
    }

    public String getIskanje() {
        return iskanje;
    }

    // ------------------------------------------------------------------ navigacijski predal

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        // Če je iskanje odprto, ga zapremo.
        iskanjeIzDomov = false;
        if (iskanjeItem != null && iskanjeItem.isActionViewExpanded()) {
            iskanjeItem.collapseActionView();
        }

        boolean oznaci = true;
        if (id == R.id.nav_domov) {
            prikaziDomov();
        } else if (id == R.id.nav_limuzine) {
            prikaziZavihke(0);
        } else if (id == R.id.nav_suv) {
            prikaziZavihke(1);
        } else if (id == R.id.nav_elektricni) {
            prikaziZavihke(2);
        } else if (id == R.id.nav_priljubljeno) {
            prikaziSeznam(true);
        } else if (id == R.id.nav_nastavitve) {
            startActivity(new Intent(this, SettingsActivity.class));
            oznaci = false;
        } else if (id == R.id.nav_deli) {
            AvtoActions.deliAplikacijo(this);
            oznaci = false;
        } else if (id == R.id.nav_o_aplikaciji) {
            AvtoActions.pokaziOAplikaciji(this);
            oznaci = false;
        }
        drawer.closeDrawer(GravityCompat.START);   // predal se samodejno zapre
        return oznaci;
    }

    // ------------------------------------------------------------------ meni z možnostmi

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        this.menu = menu;

        iskanjeItem = menu.findItem(R.id.action_search);
        SearchView sv = (SearchView) iskanjeItem.getActionView();
        if (sv != null) {
            sv.setQueryHint(getString(R.string.iskanje_namig));
            sv.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
                @Override
                public boolean onQueryTextSubmit(String query) {
                    sv.clearFocus();
                    return true;
                }

                @Override
                public boolean onQueryTextChange(String newText) {
                    spremeniIskanje(newText);
                    return true;
                }
            });
        }
        iskanjeItem.setOnActionExpandListener(new MenuItem.OnActionExpandListener() {
            @Override
            public boolean onMenuItemActionExpand(MenuItem item) {
                return true;
            }

            @Override
            public boolean onMenuItemActionCollapse(MenuItem item) {
                spremeniIskanje("");
                return true;
            }
        });

        osveziMenu();
        return true;
    }

    @Override
    public boolean onPrepareOptionsMenu(Menu menu) {
        obarvajMeni(menu);
        return super.onPrepareOptionsMenu(menu);
    }

    private void obarvajMeni(Menu menu) {
        if (menu == null) {
            return;
        }
        boolean jeTemna = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        int barva = jeTemna ? Color.WHITE : Color.BLACK;

        for (int i = 0; i < menu.size(); i++) {
            MenuItem item = menu.getItem(i);
            if (item.hasSubMenu()) {
                obarvajMeni(item.getSubMenu());
            }
            CharSequence title = item.getTitle();
            if (title != null && title.length() > 0) {
                SpannableString s = new SpannableString(title.toString());
                s.setSpan(new ForegroundColorSpan(barva), 0, s.length(), 0);
                item.setTitle(s);
            }
        }
    }

    private void spremeniIskanje(String besedilo) {
        iskanje = besedilo == null ? "" : besedilo.trim();
        if (nacin == NACIN_DOMOV && !iskanje.isEmpty()) {
            iskanjeIzDomov = true;
            prikaziSeznam(false);
        } else if (nacin == NACIN_SEZNAM && iskanje.isEmpty() && iskanjeIzDomov) {
            iskanjeIzDomov = false;
            prikaziDomov();
        } else {
            osvezi();
        }
    }

    /** Uskladi ikono, naslov in označene možnosti menija s shranjenimi nastavitvami. */
    private void osveziMenu() {
        if (menu == null) {
            return;
        }
        boolean mreza = prefs.mreza();
        MenuItem preklop = menu.findItem(R.id.action_toggle_view);
        preklop.setIcon(mreza ? R.drawable.ic_view_list : R.drawable.ic_view_grid);
        preklop.setTitle(mreza ? R.string.meni_seznam : R.string.meni_mreza);

        int r = Math.max(0, Math.min(prefs.razvrscanje(), sortIds.length - 1));
        menu.findItem(sortIds[r]).setChecked(true);
        menu.findItem(R.id.action_filter_priljubljene).setChecked(prefs.samoPriljubljene());

        obarvajMeni(menu);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_add) {
            startActivity(FormActivity.intent(this, -1));
            return true;
        } else if (id == R.id.action_toggle_view) {
            prefs.setMreza(!prefs.mreza());
            osveziMenu();
            osvezi();
            return true;
        } else if (id == R.id.action_filter_priljubljene) {
            prefs.setSamoPriljubljene(!prefs.samoPriljubljene());
            osveziMenu();
            osvezi();
            return true;
        } else if (id == R.id.action_settings) {
            startActivity(new Intent(this, SettingsActivity.class));
            return true;
        } else if (id == R.id.action_about) {
            AvtoActions.pokaziOAplikaciji(this);
            return true;
        }

        for (int i = 0; i < sortIds.length; i++) {
            if (id == sortIds[i]) {
                prefs.setRazvrscanje(i);
                item.setChecked(true);
                osvezi();
                return true;
            }
        }
        return super.onOptionsItemSelected(item);
    }
}
