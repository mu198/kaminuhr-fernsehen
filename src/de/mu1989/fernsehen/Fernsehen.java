package de.mu1989.fernsehen;

import android.app.Activity;
import android.app.KeyguardManager;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.media.AudioManager;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;

/** Grosse Senderkacheln. Ein Tipp oeffnet das offizielle Live-Angebot des Senders: dessen App, falls installiert, sonst den Browser. */
public class Fernsehen extends Activity {
    private static final int TABLET_PIN = 41;
    private static final int HOLZ = 0xFF1B110B, CREME = 0xFFFFF3E0, KNOPF = 0xFF4A3222;

    private SharedPreferences prefs;
    private FrameLayout wurzel;
    private int art = Sender.LIVE;
    private boolean einstellungen;
    private float px; // Bezugsgroesse: kuerzere Bildschirmseite in Pixeln
    private boolean oeffnetGerade, ausDemStore;
    private View hinweisBild;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        prefs = getSharedPreferences("fernsehen", MODE_PRIVATE);
        DisplayMetrics m = getResources().getDisplayMetrics();
        px = Math.min(m.widthPixels, m.heightPixels);
        if (b != null) art = b.getInt("art", Sender.LIVE);
        wurzel = new FrameLayout(this);
        wurzel.setBackgroundColor(HOLZ);
        wurzel.setFitsSystemWindows(true);
        setContentView(wurzel);
        kachelnZeigen();
    }

    @Override protected void onSaveInstanceState(Bundle b) { super.onSaveInstanceState(b); b.putInt("art", art); }

    @Override protected void onResume() { super.onResume(); oeffnetGerade = false;
        if (ausDemStore) { ausDemStore = false; if (einstellungen) einstellungenZeigen(); }
    }

    @SuppressWarnings("deprecation")
    @Override public void onBackPressed() {
        if (hinweisBild != null) { hinweisWeg(); return; }
        if (einstellungen || art != Sender.LIVE) { art = Sender.LIVE; kachelnZeigen(); } else super.onBackPressed();
    }

    boolean sichtbar(Sender s) { return prefs.getBoolean("an_" + s.id, s.anfangs); }

    // ---------- Senderkacheln ----------
    private void kachelnZeigen() {
        einstellungen = false;
        List<Sender> liste = new ArrayList<>();
        boolean themen = false;
        for (Sender s : Sender.ALLE) if (sichtbar(s)) { if (s.art == art) liste.add(s); if (s.art == Sender.THEMA) themen = true; }

        LinearLayout seite = new LinearLayout(this);
        seite.setOrientation(LinearLayout.VERTICAL);
        int r = (int) (px * .025f);
        seite.setPadding(r, r, r, r);

        LinearLayout kopf = new LinearLayout(this);
        kopf.setGravity(Gravity.CENTER_VERTICAL);
        TextView titel = text(art == Sender.LIVE ? "Fernsehen" : "Schöne Themen", .055f, true);
        kopf.addView(titel, new LinearLayout.LayoutParams(0, -2, 1));
        Button personal = knopf("Personal", .024f, HOLZ);
        personal.setAlpha(.7f);
        personal.setOnClickListener(v -> personalOeffnen());
        kopf.addView(personal);
        seite.addView(kopf, new LinearLayout.LayoutParams(-1, -2));

        boolean quer = querformat();
        int n = liste.size();
        int spalten = quer ? (n <= 6 ? 3 : n <= 12 ? 4 : 5) : (n <= 6 ? 2 : 3);
        LinearLayout raster = new LinearLayout(this);
        raster.setOrientation(LinearLayout.VERTICAL);
        for (int i = 0; i < n; i += spalten) {
            LinearLayout reihe = new LinearLayout(this);
            for (int j = i; j < i + spalten; j++) {
                LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -1, 1);
                int a = (int) (px * .009f); p.setMargins(a, a, a, a);
                reihe.addView(j < n ? kachel(liste.get(j), spalten) : new View(this), p);
            }
            raster.addView(reihe, new LinearLayout.LayoutParams(-1, 0, 1));
        }
        if (n == 0) { TextView t = text("Hier ist noch kein Sender ausgewählt.", .035f, false); t.setGravity(Gravity.CENTER); raster.addView(t, new LinearLayout.LayoutParams(-1, -1)); }
        seite.addView(raster, new LinearLayout.LayoutParams(-1, 0, 1));

        LinearLayout fuss = new LinearLayout(this);
        fuss.setGravity(Gravity.CENTER);
        Button wechsel = null;
        if (art == Sender.THEMA) { wechsel = knopf("Zurück", .034f, KNOPF); wechsel.setOnClickListener(v -> { art = Sender.LIVE; kachelnZeigen(); }); }
        else if (themen) { wechsel = knopf("Mehr Themen", .034f, KNOPF); wechsel.setOnClickListener(v -> { art = Sender.THEMA; kachelnZeigen(); }); }
        if (wechsel != null) fuss.addView(wechsel, fussPlatz());
        Button leiser = knopf("Leiser", .034f, KNOPF); leiser.setOnClickListener(v -> lautstaerke(false)); fuss.addView(leiser, fussPlatz());
        Button lauter = knopf("Lauter", .034f, KNOPF); lauter.setOnClickListener(v -> lautstaerke(true)); fuss.addView(lauter, fussPlatz());
        Button ende = knopf("Beenden", .034f, KNOPF); ende.setOnClickListener(v -> finish()); fuss.addView(ende, fussPlatz());
        seite.addView(fuss, new LinearLayout.LayoutParams(-1, -2));

        wurzel.removeAllViews();
        wurzel.addView(seite, new FrameLayout.LayoutParams(-1, -1));
    }

    private boolean querformat() {
        DisplayMetrics m = getResources().getDisplayMetrics();
        return m.widthPixels > m.heightPixels;
    }

    private LinearLayout.LayoutParams fussPlatz() {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -2, 1);
        int a = (int) (px * .009f); p.setMargins(a, a, a, 0);
        return p;
    }

    private View kachel(Sender s, int spalten) {
        LinearLayout k = new LinearLayout(this);
        k.setOrientation(LinearLayout.VERTICAL);
        k.setGravity(Gravity.CENTER);
        int r = (int) (px * .012f); k.setPadding(r, r, r, r);
        k.setBackground(flaeche(s.farbe));
        boolean lang = s.name.length() > 9;
        TextView name = text(s.name, !lang ? .066f : spalten == 3 && querformat() ? .048f : .042f, true);
        name.setGravity(Gravity.CENTER);
        name.setMaxLines(2);
        TextView info = text(s.info, .024f, false);
        info.setGravity(Gravity.CENTER);
        info.setMaxLines(2); info.setEllipsize(TextUtils.TruncateAt.END);
        k.addView(name, new LinearLayout.LayoutParams(-1, -2));
        k.addView(info, new LinearLayout.LayoutParams(-1, -2));
        k.setContentDescription(s.name + ", " + s.info);
        k.setFocusable(true);
        k.setOnClickListener(v -> oeffnen(s));
        return k;
    }

    /** Oeffnet den Sender in seiner offiziellen App, nie im Browser. Mehrfaches Antippen (zittrige Haende) oeffnet ihn nur einmal. */
    private void oeffnen(Sender s) {
        if (oeffnetGerade) return;
        SenderApp app = s.app();
        if (!installiert(app)) { appFehlt(s, app); return; }
        oeffnetGerade = true;
        Intent live = new Intent(Intent.ACTION_VIEW, Uri.parse(s.adresse)).addCategory(Intent.CATEGORY_BROWSABLE)
            .setPackage(app.paket).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        if (starten(live)) return;
        // Die App kennt diese Adresse nicht: wenigstens ihre Startseite zeigen
        Intent start = getPackageManager().getLaunchIntentForPackage(app.paket);
        if (start != null && starten(start)) return;
        oeffnetGerade = false;
        hinweis(s.name + " lässt sich gerade nicht öffnen. Bitte das Personal rufen.", null, null);
    }

    private boolean starten(Intent i) {
        try { startActivity(i); return true; } catch (Exception e) { return false; }
    }

    boolean installiert(SenderApp a) {
        try { return getPackageManager().getApplicationInfo(a.paket, 0).enabled; } catch (PackageManager.NameNotFoundException e) { return false; }
    }

    private void appFehlt(Sender s, SenderApp app) {
        hinweis("Für " + s.name + " fehlt noch die kostenlose App „" + app.name + "“.", "Im Play Store holen", () -> playStore(app));
    }

    private void playStore(SenderApp a) {
        ausDemStore = true;
        if (starten(new Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=" + a.paket)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))) return;
        hinweis("Auf diesem Gerät gibt es keinen Play Store. Bitte die App „" + a.name + "“ auf anderem Weg installieren.", null, null);
    }

    /** Hinweis ueber den ganzen Bildschirm, auf Wunsch mit einem zweiten Knopf. */
    private void hinweis(String t, String knopfText, Runnable aktion) {
        hinweisWeg();
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL); l.setGravity(Gravity.CENTER);
        l.setBackgroundColor(0xF51B110B); l.setClickable(true);
        int r = (int) (px * .08f); l.setPadding(r, r, r, r);
        TextView tv = text(t, .042f, false); tv.setGravity(Gravity.CENTER);
        l.addView(tv);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-2, -2); p.topMargin = (int) (px * .04f);
        if (knopfText != null) {
            Button b = knopf(knopfText, .04f, 0xFF2D6A5B); b.setOnClickListener(v -> { hinweisWeg(); aktion.run(); });
            l.addView(b, p);
        }
        Button ok = knopf("Zurück", .04f, KNOPF); ok.setOnClickListener(v -> hinweisWeg());
        l.addView(ok, p);
        hinweisBild = l;
        wurzel.addView(l, new FrameLayout.LayoutParams(-1, -1));
    }

    private void hinweisWeg() { if (hinweisBild != null) { wurzel.removeView(hinweisBild); hinweisBild = null; } }

    private void lautstaerke(boolean rauf) {
        ((AudioManager) getSystemService(AUDIO_SERVICE)).adjustStreamVolume(AudioManager.STREAM_MUSIC,
            rauf ? AudioManager.ADJUST_RAISE : AudioManager.ADJUST_LOWER, AudioManager.FLAG_SHOW_UI);
    }

    // ---------- Personal ----------
    /** Mit Bildschirmsperre fragt Android die PIN des Tablets ab. Ohne Sperre gibt es nichts abzufragen, dann geht es direkt hinein. */
    @SuppressWarnings("deprecation")
    private void personalOeffnen() {
        KeyguardManager km = (KeyguardManager) getSystemService(KEYGUARD_SERVICE);
        if (km != null && km.isDeviceSecure()) {
            Intent i = km.createConfirmDeviceCredentialIntent("Sender auswählen", "Bitte die PIN des Tablets eingeben.");
            if (i != null) { startActivityForResult(i, TABLET_PIN); return; }
        }
        einstellungenZeigen();
    }

    @Override protected void onActivityResult(int code, int ergebnis, Intent daten) {
        super.onActivityResult(code, ergebnis, daten);
        if (code == TABLET_PIN && ergebnis == RESULT_OK) einstellungenZeigen();
    }

    private void einstellungenZeigen() {
        einstellungen = true;
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        int r = (int) (px * .035f); l.setPadding(r, r, r, r);
        LinearLayout kopf = new LinearLayout(this); kopf.setGravity(Gravity.CENTER_VERTICAL);
        kopf.addView(text("Welche Sender sollen erscheinen?", .042f, true), new LinearLayout.LayoutParams(0, -2, 1));
        Button fertig = knopf("Fertig", .032f, KNOPF);
        fertig.setOnClickListener(v -> { art = Sender.LIVE; kachelnZeigen(); });
        kopf.addView(fertig);
        l.addView(kopf);
        l.addView(text("Die Sender laufen in ihren eigenen, kostenlosen Apps:", .028f, false));
        for (SenderApp a : SenderApp.values()) {
            boolean da = installiert(a);
            LinearLayout z = new LinearLayout(this); z.setGravity(Gravity.CENTER_VERTICAL);
            z.addView(text(a.name + (da ? "  ·  installiert" : "  ·  fehlt noch"), .03f, !da), new LinearLayout.LayoutParams(0, -2, 1));
            Button b = knopf(da ? "Play Store" : "Im Play Store holen", .024f, da ? KNOPF : 0xFF2D6A5B);
            b.setOnClickListener(v -> playStore(a));
            z.addView(b);
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.topMargin = (int) (px * .012f);
            l.addView(z, p);
        }
        TextView hilfe = text("„Testen“ öffnet den Sender. Fragt eine App beim ersten Mal nach dem Datenschutz, bitte einmal beantworten.", .024f, false);
        hilfe.setPadding(0, (int) (px * .03f), 0, 0);
        l.addView(hilfe);
        for (Sender s : Sender.ALLE) {
            LinearLayout z = new LinearLayout(this); z.setGravity(Gravity.CENTER_VERTICAL);
            CheckBox c = new CheckBox(this);
            c.setText(s.name + "  ·  " + s.info);
            c.setTextColor(CREME); c.setTextSize(TypedValue.COMPLEX_UNIT_PX, px * .03f);
            c.setButtonTintList(ColorStateList.valueOf(CREME));
            c.setChecked(sichtbar(s));
            c.setOnCheckedChangeListener((v, an) -> prefs.edit().putBoolean("an_" + s.id, an).apply());
            z.addView(c, new LinearLayout.LayoutParams(0, -2, 1));
            Button t = knopf("Testen", .024f, KNOPF); t.setOnClickListener(v -> oeffnen(s));
            z.addView(t);
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.topMargin = (int) (px * .012f);
            l.addView(z, p);
        }
        ScrollView sv = new ScrollView(this);
        sv.addView(l);
        wurzel.removeAllViews();
        wurzel.addView(sv, new FrameLayout.LayoutParams(-1, -1));
    }

    // ---------- Bausteine ----------
    private TextView text(String s, float gr, boolean fett) {
        TextView t = new TextView(this);
        t.setText(s); t.setTextColor(CREME);
        t.setTextSize(TypedValue.COMPLEX_UNIT_PX, px * gr);
        if (fett) t.setTypeface(Typeface.DEFAULT_BOLD);
        return t;
    }

    private Button knopf(String s, float gr, int farbe) {
        Button b = new Button(this);
        b.setText(s); b.setAllCaps(false); b.setTextColor(CREME);
        b.setTextSize(TypedValue.COMPLEX_UNIT_PX, px * gr);
        b.setBackground(flaeche(farbe));
        int h = (int) (px * gr * .8f), v = (int) (px * gr * .55f);
        b.setPadding(h, v, h, v);
        b.setStateListAnimator(null);
        return b;
    }

    private RippleDrawable flaeche(int farbe) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(farbe); g.setCornerRadius(px * .022f);
        return new RippleDrawable(ColorStateList.valueOf(0x55FFFFFF), g, null);
    }
}
