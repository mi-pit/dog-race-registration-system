# Instalační příručka

---

## Balíček

Balíček obsahuje

* tuto příručku
* soubor `regsys.jar` -- soubor aplikace
* javafx knihovny pro Windows a OS X

---

## Nároky

### Hardware

* mít procesor
* mít monitor

### Software

* OS: Windows 11, OS X 12+
* [Java](https://www.oracle.com/cz/java/technologies/downloads/) verze 21+
* [JavaFX SDK](https://gluonhq.com/products/javafx/) (v tomto adresáři)

---

## Spuštění

Windows: spustit `run-Windows.bat`

Na MacOS: spustit `run-MacOS`

Na Linux:

stáhnout javafx do tohoto adresáře

```
# Změňte "javafx-sdk" na název stažené složky
java --module-path javafx-sdk/lib/ --add-modules javafx.controls -cp regsys.jar cz.muni.fi.pb175.regsys.Main
```
