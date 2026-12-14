# 🏛️ Simulator Buget Biblioteci — Administrația Prezidențială a României

Aplicație desktop dezvoltată în Java (Swing + FlatLaf) pentru simularea, alocarea și optimizarea bugetului național destinat rețelei de biblioteci publice din România, la nivel de județ și localitate.

## ✨ Funcționalități Principale

* **Hartă Interactivă a României (42 de unități):** Vizualizare în timp real a statusului bugetar pentru toate județele și Municipiul București (Verde = Conform ≤ 10 lei/cititor/lună, Roșu = Neconform / Deficit).
* **Orașe Custom:** Posibilitatea de a adăuga localități personalizate cu populație, potențial de lectură și buget propriu.
* **Scenarii Economice Dinamice:** Simulare în 4 contexte macroeconomice (*Normal*, *Iarnă Severă +35% căldură*, *Creștere Salariu Minim +15%*, *Anul Lecturii +25% cititori*).
* **Optimizare Automată:** Algoritm de optimizare locală și națională care calculează configurația optimă de stocuri (cărți fizice și audio), suprafață, personal, salarii și buget Google Ads pentru a minimiza costul per cititor, respectând plafoanele maxime impuse.
* **Recuperare Excedent:** Redistribuirea automată a fondurilor necheltuite din portofoliu înapoi în Bugetul Național Rămas.
* **Modelare Matematică Avansată:**
  * Curbe de saturație cu randament descrescător ($1 - e^{-x/k}$) pentru impactul stocurilor de carte și al campaniilor PPC.
  * Funcții în trepte pentru numărul necesar de filiale și personal.
  * Sezonalitate lunară pentru consumul termic, iluminat și fluxul de cititori.
* **Grafice Interactive & Export:** 6 tipuri de grafice analitice, temă Light / Dark Mode, salvare/încărcare scenarii (`.sim`) și export rapoarte în format `.csv` (compatibil Excel).

## 🚀 Cum se rulează aplicația

### Varianta 1: Executabil Windows (Fără Java instalat)
1. Mergi în secțiunea **[Releases](../../releases)** din dreapta paginii.
2. Descarcă arhiva **`SimulatorBugetBiblioteci-Windows.zip`**.
3. Dezarhivează fișierul și rulează **`SimulatorBugetBiblioteci.exe`**.

### Varianta 2: Din codul sursă (JDK 17+)
Asigură-te că ai biblioteca [FlatLaf](https://www.formdev.com/flatlaf/) descărcată în același folder cu fișierul sursă, apoi rulează în terminal:

```bash
javac -cp "flatlaf-*.jar" -d out SimulatorBugetBiblioteca.java
java -cp "out;flatlaf-*.jar" biblioteca.SimulatorBugetBiblioteca
