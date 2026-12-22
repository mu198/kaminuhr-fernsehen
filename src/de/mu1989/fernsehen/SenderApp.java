package de.mu1989.fernsehen;

/** Die offiziellen, kostenlosen Apps, in denen die Sender laufen. Die Pakete stehen auch unter queries im Manifest. */
enum SenderApp {
    ARD("ARD Mediathek", "de.swr.avp.ard", "https://www.ardmediathek.de/"),
    ZDF("ZDF", "com.zdf.android.mediathek", "https://www.zdf.de/");

    final String name, paket, seite;
    SenderApp(String name, String paket, String seite) { this.name = name; this.paket = paket; this.seite = seite; }
}
