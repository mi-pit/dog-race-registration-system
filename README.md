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

**Windows**: spustit `run-Windows.bat`

**MacOS** *(otestováno na procesorech M1 Pro a mid-2015 intel)*:

* spustit `run-MacOS`
* pokud nefunguje – následujte návod "Linux/MacOS" níže

**Linux / MacOS**:

1. Stáhnout JavaFX SDK do tohoto adresáře
    1. Stáhnout z internetu (link výše)
    2. Rozbalit
2. (v terminálu) spustit příkazem níže

```bash
# Změňte "javafx-sdk" na název stažené složky
# která obsahuje javafx lib
java --module-path javafx-sdk/lib/  \
    --add-modules javafx.controls   \
    -cp regsys.jar                  \
    cz.muni.fi.pb175.regsys.Main
```
