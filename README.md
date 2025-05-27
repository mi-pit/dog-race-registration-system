# Instalační příručka

---

## Balíček

Balíček obsahuje

* tuto příručku
* soubor `regsys.jar` -- soubor aplikace
* (případně) javafx knihovny pro windows/OS X

---

## Nároky

### Hardware

* mít procesor
* mít monitor

### Software

1. Nainstalujte [javafx](https://gluonhq.com/products/javafx/) do tohoto adresáře
2. Nainstalujte [Java](https://www.oracle.com/cz/java/technologies/downloads/) verze 21+

---

## Spuštění

Na Linux/MacOS X v terminálu, na Windows v příkazové řádce:

```
# Změňte "javafx-sdk" na název stažené složky
java --module-path javafx-sdk/lib/ --add-modules javafx.controls -cp regsys.jar cz.muni.fi.pb175.regsys.Main
```
