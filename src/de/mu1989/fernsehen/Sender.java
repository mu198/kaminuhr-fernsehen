package de.mu1989.fernsehen;

/** Senderliste. Jede Adresse ist die offizielle Live-Seite des Senders, nie die Adresse eines Videostroms. */
final class Sender {
    static final int LIVE = 0, THEMA = 1;
    final String id, name, info, adresse;
    final int farbe, art;
    final boolean anfangs; // nach der Installation sichtbar

    private Sender(String id, String name, String info, int farbe, int art, boolean anfangs, String adresse) {
        this.id = id; this.name = name; this.info = info; this.farbe = farbe; this.art = art; this.anfangs = anfangs; this.adresse = adresse;
    }

    /** Die App, zu der die Adresse gehoert. */
    SenderApp app() {
        for (SenderApp a : SenderApp.values()) if (adresse.startsWith(a.seite)) return a;
        throw new IllegalStateException("Keine App fuer " + id);
    }

    private static final String ARD = "https://www.ardmediathek.de/live/", ZDF = "https://www.zdf.de/play/live-tv/sender/", KANAL = "https://www.zdf.de/play/zapping/channel/";

    static final Sender[] ALLE = {
        new Sender("daserste", "Das Erste", "ARD", 0xFF1F4E8C, LIVE, true, ARD + "Y3JpZDovL2Rhc2Vyc3RlLmRlL2xpdmUvY2xpcC9hYmNhMDdhMy0zNDc2LTQ4NTEtYjE2Mi1mZGU4ZjY0NmQ0YzQ"),
        new Sender("zdf", "ZDF", "Zweites Programm", 0xFFA8481A, LIVE, true, ZDF + "zdf-live-beitrag-100"),
        new Sender("rbb", "rbb", "Brandenburg", 0xFF8A2B2B, LIVE, true, ARD + "Y3JpZDovL3JiYi1vbmxpbmUuZGUvcmJiZmVybnNlaGVuL2xpdmVfYnJhbmRlbmJ1cmcvc2VuZGVwbGF0ei0tLWxpdmVzdHJlYW0tLS1icmFuZGVuYnVyZy0tLWhsczE"),
        new Sender("3sat", "3sat", "Kultur und Natur", 0xFF8C2F39, LIVE, true, ARD + "Y3JpZDovLzNzYXQuZGUvTGl2ZXN0cmVhbS0zc2F0"),
        new Sender("arte", "arte", "Kultur und Filme", 0xFF9A4B12, LIVE, true, ARD + "Y3JpZDovL2FydGUuZGUvTGl2ZXN0cmVhbS1BUlRF"),
        new Sender("br", "BR", "Bayern", 0xFF2A6F97, LIVE, true, ARD + "Y3JpZDovL2JyLmRlL0xpdmVzdHJlYW0tQlItTm9yZA"),
        new Sender("hr", "hr", "Hessen", 0xFF35597A, LIVE, true, ARD + "Y3JpZDovL2hyLmRlL0xpdmVzdHJlYW0tSFI"),
        new Sender("mdr", "MDR", "Sachsen", 0xFF2D6A5B, LIVE, true, ARD + "Y3JpZDovL21kci5kZS9MaXZlc3RyZWFtLU1EUi1TYWNoc2Vu"),
        new Sender("ndr", "NDR", "Der Norden", 0xFF27507F, LIVE, true, ARD + "Y3JpZDovL25kci5kZS9MaXZlc3RyZWFtLU5EUi1OaWVkZXJzYWNoc2Vu"),
        new Sender("swr", "SWR", "Der Südwesten", 0xFF4A4E8C, LIVE, true, ARD + "Y3JpZDovL3N3ci5kZS8xMzQ4MTA0Mg"),
        new Sender("wdr", "WDR", "Nordrhein-Westfalen", 0xFF1D5C86, LIVE, true, ARD + "Y3JpZDovL3dkci5kZS9CZWl0cmFnLTNkYTY2NGRlLTE4YzItNDY1MC1hNGZmLTRmNjQxNDcyMDcyYg"),
        new Sender("phoenix", "phoenix", "Politik und Dokus", 0xFF2F6E73, LIVE, true, ARD + "Y3JpZDovL3dkci5kZS9CZWl0cmFnLTE3YTg4ZDdmLWI5NTAtNDcyNy05M2E0LWE3NzI3YjkxNjVkZQ"),
        new Sender("rbb_be", "rbb", "Berlin", 0xFF8A2B2B, LIVE, false, ARD + "Y3JpZDovL3JiYi1vbmxpbmUuZGUvcmJiZmVybnNlaGVuL2xpdmVfYmVybGluL3NlbmRlcGxhdHotLS1saXZlc3RyZWFtLS0tYmVybGluLS0taGxzMQ"),
        new Sender("mdr_st", "MDR", "Sachsen-Anhalt", 0xFF2D6A5B, LIVE, false, ARD + "Y3JpZDovL21kci5kZS9MaXZlc3RyZWFtLU1EUi1TYWNoc2VuLUFuaGFsdA"),
        new Sender("mdr_th", "MDR", "Thüringen", 0xFF2D6A5B, LIVE, false, ARD + "Y3JpZDovL21kci5kZS9MaXZlc3RyZWFtLU1EUi1UaMO8cmluZ2Vu"),
        new Sender("sr", "SR", "Saarland", 0xFF2B5D8A, LIVE, false, ARD + "Y3JpZDovL3NyLW9ubGluZS5kZS8yODQ4NjAvbGl2ZXN0cmVhbQ"),
        new Sender("tagesschau24", "tagesschau24", "Nachrichten", 0xFF1C3F70, LIVE, false, ARD + "Y3JpZDovL2Rhc2Vyc3RlLmRlL3RhZ2Vzc2NoYXUvbGl2ZXN0cmVhbQ"),
        new Sender("one", "ONE", "Serien und Filme", 0xFF7A3560, LIVE, false, ARD + "Y3JpZDovL3dkci5kZS9CZWl0cmFnLTFlNjA0YWFlLTViODctNGMzNC04ZDhmLTg4OWI1ZjE2ZDU3Mw"),
        new Sender("alpha", "ARD alpha", "Wissen", 0xFF3A6A3A, LIVE, false, ARD + "Y3JpZDovL2JyLmRlL0xpdmVzdHJlYW0tQVJELUFscGhh"),
        new Sender("zdfneo", "ZDFneo", "Serien und Krimis", 0xFF256B70, LIVE, false, ZDF + "zdfneo-live-beitrag-100"),

        new Sender("natur", "Schönheit der Natur", "ZDF, rund um die Uhr", 0xFF3B6B3A, THEMA, true, KANAL + "9c307777-7b44-403a-a111-839e93cca559"),
        new Sender("berge", "Bergwelten", "ZDF, rund um die Uhr", 0xFF4B6478, THEMA, true, KANAL + "90007cdb-7652-42bd-929a-b650e1184c2f"),
        new Sender("reise", "Traumhafte Reiseziele", "ZDF, rund um die Uhr", 0xFF1F6C86, THEMA, true, KANAL + "06657300-e8ee-4f17-be3f-ee91b9a19edb"),
        new Sender("rares", "Bares für Rares", "ZDF, rund um die Uhr", 0xFF8A5A1E, THEMA, true, KANAL + "00f7d5e1-27a7-4e27-96fa-9d1c98ffb0c8"),
        new Sender("herz", "Filme fürs Herz", "ZDF, rund um die Uhr", 0xFF93354A, THEMA, true, KANAL + "0fe64704-5882-4eb6-8b65-ce3e6b513ea1"),
        new Sender("terrax", "Terra X", "ZDF, rund um die Uhr", 0xFF7C4A22, THEMA, true, KANAL + "d2887b95-2839-4d14-8a0e-ae132e5e078a"),
    };
}
